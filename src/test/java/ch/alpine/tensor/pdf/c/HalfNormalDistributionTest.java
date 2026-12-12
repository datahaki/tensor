// code by gemini
package ch.alpine.tensor.pdf.c;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Complex;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.mat.Tolerance;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.pdf.CDF;
import ch.alpine.tensor.pdf.Distribution;
import ch.alpine.tensor.pdf.Expectation;
import ch.alpine.tensor.pdf.InverseCDF;
import ch.alpine.tensor.pdf.PDF;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.TestMarkovChebyshev;
import ch.alpine.tensor.pdf.UnivariateDistribution;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.qty.QuantityMagnitude;
import ch.alpine.tensor.qty.Unit;
import ch.alpine.tensor.red.CentralMoment;
import ch.alpine.tensor.red.Kurtosis;
import ch.alpine.tensor.red.Mean;
import ch.alpine.tensor.red.StandardDeviation;
import ch.alpine.tensor.red.Variance;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.erf.Erf;
import ch.alpine.tensor.sca.pow.Sqrt;

class HalfNormalDistributionTest {
  private static Scalar expectedVariance(Scalar sigma) {
    Scalar factor = RealScalar.ONE.subtract(Pi.HALF.reciprocal());
    return factor.multiply(sigma.multiply(sigma));
  }

  @Test
  void testExpectationAndMoments() {
    Scalar sigma = Rational.of(2, 3);
    Distribution distribution = HalfNormalDistribution.of(sigma);
    Scalar expectedMean = Sqrt.FUNCTION.apply(Pi.HALF.reciprocal()).multiply(sigma);
    Scalar expectedVar = expectedVariance(sigma);
    Tolerance.CHOP.requireClose(Expectation.mean(distribution), expectedMean);
    Tolerance.CHOP.requireClose(Expectation.variance(distribution), expectedVar);
    Tolerance.CHOP.requireClose(Mean.of(distribution), expectedMean);
    Tolerance.CHOP.requireClose(Variance.of(distribution), expectedVar);
    Tolerance.CHOP.requireClose(StandardDeviation.of(distribution), Sqrt.FUNCTION.apply(expectedVar));
    assertEquals(CentralMoment.of(distribution, 0), RealScalar.ONE);
    Tolerance.CHOP.requireClose(CentralMoment.of(distribution, 2), expectedVar);
    Scalar piMinus2 = Pi.VALUE.subtract(RealScalar.TWO);
    Scalar expectedKurtosis = RealScalar.of(3).add(RealScalar.of(8).multiply(Pi.VALUE.subtract(RealScalar.of(3))).divide(piMinus2.multiply(piMinus2)));
    Tolerance.CHOP.requireClose(Kurtosis.of(distribution), expectedKurtosis);
  }

  @Test
  void testPDFAndCDF() {
    Scalar sigma = RealScalar.of(2.5);
    Distribution distribution = HalfNormalDistribution.of(sigma);
    PDF pdf = PDF.of(distribution);
    CDF cdf = CDF.of(distribution);
    assertEquals(pdf.at(RealScalar.of(-1.0)), RealScalar.ZERO);
    assertEquals(cdf.p_lessThan(RealScalar.of(-1.0)), RealScalar.ZERO);
    assertEquals(cdf.p_lessEquals(RealScalar.ZERO), RealScalar.ZERO);
    Scalar expectedAtZero = Sqrt.FUNCTION.apply(RealScalar.TWO.divide(Pi.VALUE)).divide(sigma);
    Tolerance.CHOP.requireClose(pdf.at(RealScalar.ZERO), expectedAtZero);
    Scalar x = RealScalar.of(1.5);
    Scalar expectedCdf = Erf.FUNCTION.apply(x.divide(sigma.multiply(Sqrt.FUNCTION.apply(RealScalar.TWO))));
    Tolerance.CHOP.requireClose(cdf.p_lessEquals(x), expectedCdf);
    assertEquals(cdf.p_lessThan(x), cdf.p_lessEquals(x));
    TestMarkovChebyshev.monotonous(distribution);
  }

  @Test
  void testCDFInverseCDF() {
    Distribution distribution = HalfNormalDistribution.of(3.2);
    CDF cdf = CDF.of(distribution);
    InverseCDF inverseCDF = InverseCDF.of(distribution);
    for (int count = 0; count < 10; ++count) {
      Scalar x = RandomVariate.of(distribution);
      Scalar q = inverseCDF.quantile(cdf.p_lessEquals(x));
      Tolerance.CHOP.requireClose(x, q);
    }
  }

  @Test
  void testQuantity() {
    Distribution distribution = HalfNormalDistribution.of(Quantity.of(3, "m"));
    Scalar variate = RandomVariate.of(distribution);
    assertInstanceOf(Quantity.class, variate);
    assertTrue(Scalars.lessThan(Quantity.of(0, "m").zero(), variate));
    assertInstanceOf(Quantity.class, Expectation.mean(distribution));
    Scalar var = Expectation.variance(distribution);
    assertInstanceOf(Quantity.class, var);
    Scalar expectedVarMag = expectedVariance(RealScalar.of(3));
    Tolerance.CHOP.requireClose(QuantityMagnitude.SI().in(Unit.of("m^2")).apply(var), expectedVarMag);
    assertEquals(PDF.of(distribution).at(Quantity.of(-1, "m")), Quantity.of(0, "m^-1"));
    UnivariateDistribution univariateDistribution = (UnivariateDistribution) distribution;
    Clip clip = univariateDistribution.support();
    assertEquals(clip.min(), Quantity.of(0, "m"));
    assertEquals(clip.max(), Quantity.of(Double.POSITIVE_INFINITY, "m"));
  }

  @Test
  void testToStringAndInvalidScale() {
    Distribution distribution = HalfNormalDistribution.of(Quantity.of(2, "m"));
    assertEquals(distribution.toString(), "HalfNormalDistribution[2[m]]");
    assertThrows(Exception.class, () -> HalfNormalDistribution.of(0));
    assertThrows(Exception.class, () -> HalfNormalDistribution.of(-2));
    assertThrows(ClassCastException.class, () -> HalfNormalDistribution.of(Complex.of(1, 2)));
  }
}

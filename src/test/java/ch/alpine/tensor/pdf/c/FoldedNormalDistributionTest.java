// code by gemini
package ch.alpine.tensor.pdf.c;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Disabled;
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
import ch.alpine.tensor.red.Kurtosis;
import ch.alpine.tensor.red.Mean;
import ch.alpine.tensor.red.StandardDeviation;
import ch.alpine.tensor.red.Variance;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Sign;
import ch.alpine.tensor.sca.erf.Erf;
import ch.alpine.tensor.sca.exp.Exp;
import ch.alpine.tensor.sca.pow.Sqrt;

class FoldedNormalDistributionTest {
  private static Scalar expectedMean(Scalar mu, Scalar sigma) {
    Scalar sqrt2 = Sqrt.FUNCTION.apply(RealScalar.TWO);
    Scalar sqrt2OverPi = Sqrt.FUNCTION.apply(RealScalar.TWO.divide(Pi.VALUE));
    Scalar ratio = mu.divide(sigma);
    Scalar expTerm = Exp.FUNCTION.apply(ratio.multiply(ratio).multiply(RealScalar.of(-0.5)));
    Scalar erfTerm = Erf.FUNCTION.apply(ratio.divide(sqrt2));
    return sigma.multiply(sqrt2OverPi).multiply(expTerm).add(mu.multiply(erfTerm));
  }

  @Disabled
  @Test
  void testPDFAndCDF() {
    Distribution distribution = FoldedNormalDistribution.of(1.5, 2.0);
    PDF pdf = PDF.of(distribution);
    CDF cdf = CDF.of(distribution);
    assertEquals(pdf.at(RealScalar.of(-0.5)), RealScalar.ZERO);
    assertEquals(cdf.p_lessThan(RealScalar.of(-0.5)), RealScalar.ZERO);
    assertEquals(cdf.p_lessEquals(RealScalar.ZERO), RealScalar.ZERO);
    IO.println(pdf.at(RealScalar.ZERO));
    assertTrue(Sign.isPositive(pdf.at(RealScalar.ZERO)));
    Scalar x = RealScalar.of(2.2);
    assertEquals(cdf.p_lessThan(x), cdf.p_lessEquals(x));
    TestMarkovChebyshev.monotonous(distribution);
  }

  @Test
  void testCDFInverseCDF() {
    Distribution distribution = FoldedNormalDistribution.of(-1.2, 1.8);
    CDF cdf = CDF.of(distribution);
    InverseCDF inverseCDF = InverseCDF.of(distribution);
    for (int count = 0; count < 10; ++count) {
      Scalar x = RandomVariate.of(distribution);
      Scalar q = inverseCDF.quantile(cdf.p_lessEquals(x));
      Tolerance.CHOP.requireClose(x, q);
    }
    assertEquals(inverseCDF.quantile(RealScalar.ZERO), RealScalar.ZERO);
    for (double p : new double[] { 0.1, 0.5, 0.9 })
      Tolerance.CHOP.requireClose(cdf.p_lessEquals(inverseCDF.quantile(RealScalar.of(p))), RealScalar.of(p));
  }

  @Test
  void testMeanVarianceAndKurtosis() {
    Scalar mu = Rational.of(3, 2);
    Scalar sigma = Rational.of(5, 2);
    Distribution distribution = FoldedNormalDistribution.of(mu, sigma);
    Scalar mean = expectedMean(mu, sigma);
    Scalar variance = mu.multiply(mu).add(sigma.multiply(sigma)).subtract(mean.multiply(mean));
    Tolerance.CHOP.requireClose(Expectation.mean(distribution), mean);
    Tolerance.CHOP.requireClose(Mean.of(distribution), mean);
    Tolerance.CHOP.requireClose(Expectation.variance(distribution), variance);
    Tolerance.CHOP.requireClose(Variance.of(distribution), variance);
    Tolerance.CHOP.requireClose(StandardDeviation.of(distribution), Sqrt.FUNCTION.apply(variance));
    assertTrue(Sign.isPositive(Kurtosis.of(distribution)));
  }

  @Test
  void testQuantity() {
    Scalar mu = Quantity.of(3, "m");
    Scalar sigma = Quantity.of(2, "m");
    Distribution distribution = FoldedNormalDistribution.of(mu, sigma);
    Scalar variate = RandomVariate.of(distribution);
    assertInstanceOf(Quantity.class, variate);
    assertTrue(Scalars.lessEquals(Quantity.of(0, "m").zero(), variate));
    assertInstanceOf(Quantity.class, Expectation.mean(distribution));
    Scalar var = Expectation.variance(distribution);
    assertInstanceOf(Quantity.class, var);
    assertEquals(PDF.of(distribution).at(Quantity.of(-1, "m")), Quantity.of(0, "m^-1"));
    assertEquals(InverseCDF.of(distribution).quantile(RealScalar.ZERO), Quantity.of(0, "m"));
    assertTrue(Sign.isPositive(QuantityMagnitude.SI().in(Unit.of("m^2")).apply(var)));
    UnivariateDistribution univariateDistribution = (UnivariateDistribution) distribution;
    Clip clip = univariateDistribution.support();
    assertEquals(clip.min(), Quantity.of(0, "m"));
    assertEquals(clip.max(), Quantity.of(Double.POSITIVE_INFINITY, "m"));
  }

  @Test
  void testToStringAndInvalidParameters() {
    Distribution distribution = FoldedNormalDistribution.of(Quantity.of(1, "m"), Quantity.of(2, "m"));
    assertEquals(distribution.toString(), "FoldedNormalDistribution[1[m], 2[m]]");
    assertThrows(Exception.class, () -> FoldedNormalDistribution.of(1, 0));
    assertThrows(Exception.class, () -> FoldedNormalDistribution.of(1, -2));
    assertThrows(ClassCastException.class, () -> FoldedNormalDistribution.of(Complex.of(1, 2), RealScalar.ONE));
    assertThrows(Exception.class, () -> FoldedNormalDistribution.of(Quantity.of(1, "m"), Quantity.of(2, "s")));
  }
}

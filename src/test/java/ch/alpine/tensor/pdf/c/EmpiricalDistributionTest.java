// code by jph
package ch.alpine.tensor.pdf.c;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.chq.ExactScalarQ;
import ch.alpine.tensor.ext.Serialization;
import ch.alpine.tensor.pdf.CDF;
import ch.alpine.tensor.pdf.Distribution;
import ch.alpine.tensor.pdf.InverseCDF;
import ch.alpine.tensor.pdf.PDF;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.red.Mean;
import ch.alpine.tensor.red.Variance;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.Round;

class EmpiricalDistributionTest {
  @Test
  void test() {
    Distribution d1 = NormalDistribution.standard();
    Tensor vector = RandomVariate.of(d1, 1000);
    EmpiricalDistribution distribution = (EmpiricalDistribution) EmpiricalDistribution.of(vector);
    Clip support = distribution.support();
    assertTrue(support.isInside(RealScalar.ZERO));
    {
      CDF cdf = CDF.of(distribution);
      Scalar p_lessThan = cdf.p_lessThan(RealScalar.ZERO);
      p_lessThan = Round._1.apply(p_lessThan);
      assertEquals(p_lessThan, Rational.HALF);
    }
    {
      InverseCDF inverseCDF = InverseCDF.of(distribution);
      Scalar quantile = inverseCDF.quantile(Rational.HALF);
      assertEquals(quantile, Clips.absolute(0.2).apply(quantile));
      inverseCDF.quantile(RealScalar.ZERO);
      inverseCDF.quantile(RealScalar.ONE);
      assertThrows(Exception.class, () -> inverseCDF.quantile(RealScalar.of(-0.0001)));
      assertThrows(Exception.class, () -> inverseCDF.quantile(RealScalar.of(1.0001)));
    }
    {
      Mean.of(distribution);
      Variance.of(distribution);
    }
    Serialization.copy(distribution);
    assertTrue(distribution.toString().startsWith("EmpiricalDistribution["));
  }

  @Test
  void testSurgery() {
    Distribution distribution = EmpiricalDistribution.of(Tensors.vector(3, 4));
    {
      PDF pdf = PDF.of(distribution);
      assertEquals(pdf.at(RealScalar.of(3)), Rational.HALF);
      assertEquals(pdf.at(RealScalar.of(4)), Rational.HALF);
    }
    {
      CDF cdf = CDF.of(distribution);
      assertEquals(cdf.p_lessThan(RealScalar.of(3)), RealScalar.of(0));
      assertEquals(cdf.p_lessThan(RealScalar.of(4)), Rational.HALF);
      assertEquals(cdf.p_lessThan(RealScalar.of(5)), RealScalar.of(1));
      assertEquals(cdf.p_lessEquals(RealScalar.of(2)), RealScalar.of(0));
      assertEquals(cdf.p_lessEquals(RealScalar.of(3)), Rational.HALF);
      assertEquals(cdf.p_lessEquals(RealScalar.of(4)), RealScalar.of(1));
      assertEquals(cdf.p_lessEquals(RealScalar.of(5)), RealScalar.of(1));
    }
    ExactScalarQ.require(Mean.of(distribution));
    ExactScalarQ.require(Variance.of(distribution));
  }
}

// code by jph
package ch.alpine.tensor.red;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.qty.DateTime;

class MeanSummaryStatisticsTest {
  @Test
  void test() {
    MeanSummaryStatistics mss = new MeanSummaryStatistics();
    assertNull(mss.getMeanScalar());
    mss.toString();
    Scalar in = DateTime.of(1234, 11, 3, 12, 23);
    mss.accept(in);
    assertEquals(in, mss.getMeanScalar());
    mss.toString();
    mss.accept(DateTime.of(1834, 10, 3, 12, 23));
    mss.toString();
    Tensor mean = mss.getMean().orElseThrow();
    assertInstanceOf(DateTime.class, mean);
    assertEquals(mss.getCount(), RealScalar.of(2));
  }

  @Test
  void testCombine() {
    MeanSummaryStatistics mss1 = new MeanSummaryStatistics();
    MeanSummaryStatistics mss2 = new MeanSummaryStatistics();
    assertTrue(Scalars.isZero(mss1.getCount()));
    mss1.combine(mss2);
    mss2.combine(mss1);
    mss1.accept(DateTime.of(1234, 11, 3, 12, 23));
    mss1.combine(mss2);
    mss2.combine(mss1);
    mss1.accept(DateTime.of(1834, 10, 3, 12, 23));
    Tensor mean = mss1.getMean().orElseThrow();
    assertInstanceOf(DateTime.class, mean);
  }

  @Test
  void testCombine2() {
    MeanSummaryStatistics mss1 = new MeanSummaryStatistics();
    MeanSummaryStatistics mss2 = new MeanSummaryStatistics();
    assertTrue(Scalars.isZero(mss1.getCount()));
    mss1.accept(DateTime.of(1234, 11, 3, 12, 23));
    mss2.accept(DateTime.of(1834, 10, 3, 12, 23));
    mss1.combine(mss2);
    mss2.combine(mss1);
    Tensor mean = mss1.getMean().orElseThrow();
    assertInstanceOf(DateTime.class, mean);
  }
}

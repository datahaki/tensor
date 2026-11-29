// code by jph
package ch.alpine.tensor.red;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Objects;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.chq.ExactTensorQ;
import ch.alpine.tensor.sca.Chop;

class AverageTrackerTest {
  @Test
  void testAverage() {
    AverageTracker avg = new AverageTracker();
    avg.digest(RealScalar.of(3));
    assertEquals(avg.Get(), RealScalar.of(3));
    avg.digest(RealScalar.of(1));
    assertEquals(avg.Get(), RealScalar.of(2));
    avg.digest(RealScalar.of(1));
    Chop._10.requireClose(avg.Get(), RealScalar.of(5. / 3));
  }

  @Test
  void testMean() {
    Tensor vec = Tensors.vector(3, 2, 9, 19, 99, 29, 30);
    AverageTracker avg = new AverageTracker();
    vec.forEach(avg::digest);
    assertEquals(avg.Get(), Mean.of(vec));
    Tensor mean = ExactTensorQ.require(avg.get());
    assertEquals(mean, Rational.of(191, 7));
  }

  @Test
  void testMean2() {
    Tensor vec = Tensors.vector(3, 2, 9, 19, 99, 29, 30);
    AverageTracker avg = new AverageTracker();
    vec.stream().map(Scalar.class::cast).forEach(avg::digest);
    assertEquals(avg.Get(), Mean.of(vec));
    avg.toString();
  }

  @Test
  void testEmpty() {
    AverageTracker avg = new AverageTracker();
    assertTrue(Objects.isNull(avg.get()));
  }
}

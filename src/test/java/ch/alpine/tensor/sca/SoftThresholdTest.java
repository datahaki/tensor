// code by jph
package ch.alpine.tensor.sca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import ch.alpine.extern.Serialization;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.api.ScalarUnaryOperator;

class SoftThresholdTest {
  @Test
  void testSimple() {
    ScalarUnaryOperator deadzone = Serialization.copy(SoftThreshold.of(Clips.interval(-2, 1)));
    assertEquals(deadzone.apply(RealScalar.of(3)), RealScalar.of(2));
    assertEquals(deadzone.apply(RealScalar.of(-3)), RealScalar.NEGATIVE_ONE);
    assertEquals(deadzone.apply(RealScalar.of(-2)), RealScalar.of(0));
    assertEquals(deadzone.apply(RealScalar.of(0)), RealScalar.of(0));
    assertEquals(deadzone.apply(RealScalar.of(0.5)), RealScalar.of(0));
    assertEquals(deadzone.apply(RealScalar.of(1.5)), RealScalar.of(0.5));
  }

  @Test
  void testRadius() {
    ScalarUnaryOperator deadzone = SoftThreshold.of(3);
    assertEquals(deadzone.apply(RealScalar.of(5)), RealScalar.of(2));
    assertEquals(deadzone.apply(RealScalar.of(-5)), RealScalar.of(-2));
  }

  @Test
  void testNullFail() {
    assertThrows(NullPointerException.class, () -> SoftThreshold.of((Scalar) null));
    assertThrows(NullPointerException.class, () -> SoftThreshold.of((Clip) null));
  }
}

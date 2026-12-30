// code by jph
package ch.alpine.tensor.chq;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Complex;
import ch.alpine.tensor.DoubleScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.qty.Quantity;

class DeterminateScalarQTest {
  @Test
  void testReal() {
    assertFalse(DeterminateScalarQ.of(DoubleScalar.INDETERMINATE));
    assertTrue(DeterminateScalarQ.of(DoubleScalar.POSITIVE_INFINITY));
    assertTrue(DeterminateScalarQ.of(DoubleScalar.NEGATIVE_INFINITY));
  }

  @Test
  void testComplex() {
    assertTrue(DeterminateScalarQ.of(Complex.of(3, Double.POSITIVE_INFINITY)));
    assertFalse(DeterminateScalarQ.of(Complex.of(3, Double.NaN)));
  }

  @Test
  void testQuantity() {
    assertTrue(DeterminateScalarQ.of(Quantity.of(Double.POSITIVE_INFINITY, "m")));
    assertFalse(DeterminateScalarQ.of(Quantity.of(Double.NaN, "m")));
    assertTrue(DeterminateScalarQ.of(Quantity.of(Complex.of(3, Double.POSITIVE_INFINITY), "m")));
    assertFalse(DeterminateScalarQ.of(Quantity.of(Complex.of(3, Double.NaN), "m")));
  }

  @Test
  void testNullFail() {
    assertThrows(Exception.class, () -> DeterminateScalarQ.of(null));
    assertThrows(Exception.class, () -> DeterminateScalarQ.require(DoubleScalar.INDETERMINATE));
    DeterminateScalarQ.require(DoubleScalar.POSITIVE_INFINITY);
  }

  @Test
  void testIsNaN() {
    assertFalse(DeterminateScalarQ.of(Complex.of(Double.NaN, Double.NaN)));
    assertFalse(DeterminateScalarQ.of(RealScalar.of(Double.NaN)));
    assertFalse(DeterminateScalarQ.of(Quantity.of(Double.NaN, "s")));
    assertTrue(DeterminateScalarQ.of(RealScalar.of(Double.POSITIVE_INFINITY)));
  }
}

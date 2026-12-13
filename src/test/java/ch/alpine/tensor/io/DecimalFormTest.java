// code by jph
package ch.alpine.tensor.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.alpine.tensor.Complex;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.qty.Quantity;

class DecimalFormTest {
  @ParameterizedTest
  @EnumSource
  void testAll(DecimalForm decimalForm) {
    Scalar q = RealScalar.of(234.456);
    Scalar scalar = decimalForm.apply(q);
    assertInstanceOf(StringScalar.class, scalar);
  }

  @Test
  void test() {
    Scalar q = RealScalar.of(234.456);
    Scalar scalar = DecimalForm._2.apply(q);
    assertEquals(scalar.toString(), "234.46");
  }

  @Test
  void testPi() {
    Scalar scalar = DecimalForm._4.apply(Pi.VALUE);
    assertEquals(scalar.toString(), "3.1416");
  }

  @Test
  void testQ() {
    Scalar q = Quantity.of(234.456, "s");
    Scalar scalar = DecimalForm._2.apply(q);
    assertEquals(scalar.toString(), "234.46[s]");
  }

  @Test
  void testC() {
    Scalar q = Complex.of(234.456, 23.798);
    Scalar scalar = DecimalForm._2.apply(q);
    assertEquals(scalar.toString(), "234.46+23.80*I");
  }

  @Test
  void testCN() {
    Scalar q = Complex.of(234.456, -23.798);
    Scalar scalar = DecimalForm._2.apply(q);
    assertEquals(scalar.toString(), "234.46-23.80*I");
  }
}

// code by jph
package ch.alpine.tensor.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Complex;
import ch.alpine.tensor.DoubleScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.chq.ExactScalarQ;

class StringScalarTest {
  @Test
  void testStrings() {
    Tensor a = StringScalar.of("asd");
    Tensor b = StringScalar.of("x");
    Tensor d = Tensors.of(a, b, a, b);
    assertEquals(d.length(), 4);
    assertEquals(d.toString(), "{asd, x, asd, x}");
  }

  @Test
  void testHashCode() {
    assertEquals( //
        StringScalar.of("asd").hashCode(), //
        StringScalar.of("asd").hashCode());
  }

  @Test
  void testEquals() {
    assertEquals(StringScalar.of("3.14"), StringScalar.of("3.14"));
    assertNotEquals(null, StringScalar.of("3.14"));
    assertNotEquals(StringScalar.of("3.14"), StringScalar.of("3.141"));
    assertNotEquals(StringScalar.of("3.14"), DoubleScalar.of(3.14));
  }

  @Test
  void testCurrentStandard() {
    String string = "{Hello, World}";
    assertEquals(string, Tensors.fromString(string).toString());
  }

  @Test
  void testEmpty() {
    assertEquals(StringScalar.of(""), StringScalar.empty());
    assertSame(StringScalar.empty(), StringScalar.empty());
  }

  @Test
  void testFailOp() {
    assertThrows(Exception.class, () -> StringScalar.of("asd").reciprocal());
    assertThrows(Exception.class, () -> StringScalar.of("asd").negate());
    assertThrows(Exception.class, () -> StringScalar.of("asd").number());
    assertThrows(Exception.class, () -> StringScalar.of("asd").multiply(RealScalar.ONE));
    assertThrows(Exception.class, () -> StringScalar.of("asd").add(RealScalar.ONE));
  }

  @Test
  void testMultiplyFail() {
    assertThrows(Exception.class, () -> Complex.I.multiply(StringScalar.of("asd")));
  }

  @Test
  void testNullFail() {
    assertThrows(NullPointerException.class, () -> StringScalar.of(null));
  }

  @Test
  void testZeroFail() {
    Scalar scalar = StringScalar.of("abc");
    assertThrows(Exception.class, scalar::zero);
  }

  @Test
  void testOneFail() {
    Scalar scalar = StringScalar.of("abc");
    assertThrows(Exception.class, scalar::one);
  }

  @Test
  void testExact() {
    assertTrue(ExactScalarQ.of(StringScalar.of("abc")));
  }

  @Test
  void testParseEmpty() {
    Tensor tensor = Tensors.fromString("");
    assertEquals(tensor, StringScalar.empty());
  }
}

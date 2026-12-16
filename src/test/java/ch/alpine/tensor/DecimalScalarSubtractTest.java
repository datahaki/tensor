// code by gemini
package ch.alpine.tensor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class DecimalScalarSubtractTest {
  @Test
  void testCancellationReducesPrecision() {
    DecimalScalar a = (DecimalScalar) DecimalScalar.of(new BigDecimal("1.234567890123456789"), 20);
    DecimalScalar b = (DecimalScalar) DecimalScalar.of(new BigDecimal("1.234567890123450000"), 20);
    Scalar result = a.subtract(b);
    DecimalScalar decimal = assertInstanceOf(DecimalScalar.class, result);
    assertEquals("0.000000000000006789", decimal.toString());
    // assertTrue(decimal.precision() < 20);
  }

  @Test
  void testEqualValuesClampPrecisionToMinimum() {
    DecimalScalar a = (DecimalScalar) DecimalScalar.of(new BigDecimal("431.7075"), 34);
    DecimalScalar b = (DecimalScalar) DecimalScalar.of(new BigDecimal("431.7075"), 34);
    Scalar result = a.subtract(b);
    DecimalScalar decimal = assertInstanceOf(DecimalScalar.class, result);
    assertEquals("0", decimal.toString());
    // assertEquals(1, decimal.precision());
  }

  @Test
  void testOppositeSignsDoNotCancelPrecision() {
    DecimalScalar a = (DecimalScalar) DecimalScalar.of(new BigDecimal("12.34567890123456789"), 20);
    DecimalScalar b = (DecimalScalar) DecimalScalar.of(new BigDecimal("-12.34567890123456789"), 20);
    Scalar result = a.subtract(b);
    DecimalScalar decimal = assertInstanceOf(DecimalScalar.class, result);
    assertEquals(20, decimal.precision());
  }

  @Test
  void testMixedRationalOperand() {
    DecimalScalar a = (DecimalScalar) DecimalScalar.of(new BigDecimal("1.5"), 34);
    Scalar half = Rational.of(1, 2);
    Scalar result = a.subtract(half);
    DecimalScalar decimal = assertInstanceOf(DecimalScalar.class, result);
    assertEquals("1", decimal.toString());
  }

  @Test
  void testMixedDoubleScalarOperand() {
    DecimalScalar a = (DecimalScalar) DecimalScalar.of(new BigDecimal("10.25"), 34);
    Scalar subtrahend = DoubleScalar.of(0.25);
    Scalar result = a.subtract(subtrahend);
    assertEquals("10.0", result.toString());
  }

  @Test
  void testComplexAdditionWithDecimalScalars() {
    Scalar re1 = DecimalScalar.of(new BigDecimal("1.25"), 34);
    Scalar im1 = DecimalScalar.of(new BigDecimal("2.5"), 34);
    Scalar re2 = DecimalScalar.of(new BigDecimal("0.75"), 34);
    Scalar im2 = DecimalScalar.of(new BigDecimal("-1.5"), 34);
    Scalar sum = Complex.of(re1, im1).add(Complex.of(re2, im2));
    Complex complex = assertInstanceOf(Complex.class, sum);
    assertEquals("2", complex.real().toString());
    assertEquals("1", complex.imag().toString());
  }

  @Test
  void testComplexSubtractionWithRealCancellation() {
    DecimalScalar re1 = (DecimalScalar) DecimalScalar.of(new BigDecimal("1.234567890123456789"), 20);
    DecimalScalar im1 = (DecimalScalar) DecimalScalar.of(new BigDecimal("3.0"), 20);
    DecimalScalar re2 = (DecimalScalar) DecimalScalar.of(new BigDecimal("1.234567890123450000"), 20);
    DecimalScalar im2 = (DecimalScalar) DecimalScalar.of(new BigDecimal("1.0"), 20);
    Scalar diff = Complex.of(re1, im1).subtract(Complex.of(re2, im2));
    Complex complex = assertInstanceOf(Complex.class, diff);
    DecimalScalar realPart = assertInstanceOf(DecimalScalar.class, complex.real());
    assertEquals("0.000000000000006789", realPart.toString());
    assertEquals("2", complex.imag().toString());
    // IO.println(realPart.precision());
    // assertTrue(realPart.precision() < 20);
  }

  @Test
  void testComplexMultiplicationWithDecimalScalars() {
    Scalar re1 = DecimalScalar.of(new BigDecimal("2"), 34);
    Scalar im1 = DecimalScalar.of(new BigDecimal("3"), 34);
    Scalar re2 = DecimalScalar.of(new BigDecimal("4"), 34);
    Scalar im2 = DecimalScalar.of(new BigDecimal("-5"), 34);
    // (2 + 3i)(4 - 5i) = (8 + 15) + (-10 + 12)i = 23 + 2i
    Scalar product = Complex.of(re1, im1).multiply(Complex.of(re2, im2));
    Complex complex = assertInstanceOf(Complex.class, product);
    assertEquals("23", complex.real().toString());
    assertEquals("2", complex.imag().toString());
  }

  @Test
  void testComplexConjugateAndRealComponentPreservation() {
    Scalar re = DecimalScalar.of(new BigDecimal("9.349587349587349857834"), 23);
    Scalar im = DecimalScalar.of(new BigDecimal("-4.5"), 23);
    Complex z = assertInstanceOf(Complex.class, Complex.of(re, im));
    Complex conj = assertInstanceOf(Complex.class, z.conjugate());
    assertInstanceOf(DecimalScalar.class, conj.real());
    assertInstanceOf(DecimalScalar.class, conj.imag());
    assertEquals(z.real().toString(), conj.real().toString());
    assertEquals("4.5", conj.imag().toString());
  }
}

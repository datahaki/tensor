// code by jph
package ch.alpine.tensor.sca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ch.alpine.tensor.Complex;
import ch.alpine.tensor.DecimalScalar;
import ch.alpine.tensor.DoubleScalar;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.chq.ExactScalarQ;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.qty.Unit;

class NTest {
  @Test
  void testZero() {
    Scalar result = N.DOUBLE.apply(RealScalar.ZERO);
    assertInstanceOf(DoubleScalar.class, result);
    assertEquals(result.toString(), "0.0");
  }

  @Test
  void testReal() {
    Scalar scalar = Rational.of(3, 5);
    assertEquals(scalar.toString(), "3/5");
    assertEquals(N.DOUBLE.apply(scalar).toString(), "" + (3 / 5.0));
  }

  @Test
  void testComplex() {
    Scalar scalar = Complex.of(3, 5);
    assertEquals(scalar.toString(), "3+5*I");
    assertEquals(N.DOUBLE.apply(scalar).toString(), "3.0+5.0*I");
  }

  @Test
  void testDoubleId() {
    assertInstanceOf(DoubleScalar.class, N.DOUBLE.apply(RealScalar.of(3.14)));
    assertInstanceOf(DoubleScalar.class, N.DECIMAL32.apply(RealScalar.of(3.14)));
  }

  @Test
  void testContext() {
    Scalar d = N.DECIMAL128.apply(RealScalar.of(3).reciprocal());
    assertEquals(d.toString(), "0.3333333333333333333333333333333333");
    Scalar d32 = N.DECIMAL32.apply(d);
    assertEquals(d32.toString(), "0.3333333");
  }

  @Test
  void testIndemp() {
    String string = "0.05172413793103448275862068965517241";
    Scalar a = Scalars.fromString(string);
    Scalar b = Scalars.fromString(a.toString());
    assertEquals(a, b);
  }

  @ParameterizedTest
  @ValueSource(strings = { "0.05172413793103448275862068965517241", "-0.120689655172413793103448275862069" })
  void testHere(String string) {
    Scalar scalar = Scalars.fromString(string);
    assertEquals(scalar.toString(), string);
    assertEquals(scalar, Scalars.fromString(scalar.toString()));
  }

  @Test
  void testComplexContext() {
    Scalar scalar = Complex.of(3, 7).reciprocal();
    ExactScalarQ.require(scalar);
    Scalar d = N.DECIMAL128.apply(scalar);
    IO.println(d);
    // mathematica gives ...... 0.05172413793103448275862068965517241...-0.12068965517241379310344827586206897 I
    assertEquals(d.toString(), "0.05172413793103448275862068965517241-0.120689655172413793103448275862069*I");
    Scalar e = Scalars.fromString(d.toString());
    // IO.println(d);
    // IO.println(e);
    // assertEquals(d, e);
  }

  @Test
  void testQuantity() {
    Quantity n = (Quantity) N.DECIMAL128.apply(Quantity.of(Rational.of(1, 7), "cd^-2*K"));
    assertInstanceOf(DecimalScalar.class, n.value());
    assertEquals(Unit.of("  K * cd  ^  -2"), n.unit());
  }
}

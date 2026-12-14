// code by jph
package ch.alpine.tensor.sca.exp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Objects;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Complex;
import ch.alpine.tensor.DecimalScalar;
import ch.alpine.tensor.DoubleScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.mat.Tolerance;
import ch.alpine.tensor.num.GaussScalar;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.sca.Chop;

class ExpTest {
  @Test
  void testEuler() {
    Scalar emi = Exp.FUNCTION.apply(Complex.of(RealScalar.ZERO, Pi.VALUE.negate()));
    Scalar tru = RealScalar.ONE.negate();
    Chop._15.requireClose(emi, tru);
  }

  @Test
  void testExpZero() {
    assertEquals(Exp.FUNCTION.apply(RealScalar.ZERO), RealScalar.ONE);
    assertEquals(Log.FUNCTION.apply(RealScalar.ONE), RealScalar.ZERO);
  }

  @Test
  void testDecimal() {
    Scalar scalar = Exp.FUNCTION.apply(DecimalScalar.of(new BigDecimal("1")));
    assertInstanceOf(DecimalScalar.class, scalar);
    assertTrue(scalar.toString().startsWith("2.71828182845904523536028747135266"));
  }

  @Test
  void testComplexDecimal() {
    Scalar scalar = Exp.FUNCTION.apply(Complex.of( //
        DecimalScalar.of(new BigDecimal("1")), //
        DecimalScalar.of(new BigDecimal("2.12"))));
    assertInstanceOf(Complex.class, scalar);
    IO.println(scalar);
    // mathematica gives -1.418965336830107244555625839338121 + 2.318532611762291024464362437539799*I
    Scalar m = Scalars.fromString("-1.418965336830107244555625839338121 +  2.318532611762291024464362437539799*I");
    // Chop._15.requireClose(scalar, m);
    Scalar dif = m.subtract(scalar);
    IO.println(dif);
    // FIXME
  }

  @Test
  void testSeries() {
    Scalar scalar = Exp.series(RealScalar.of(1.0));
    Tolerance.CHOP.requireClose(Exp.FUNCTION.apply(RealScalar.ONE), scalar);
  }

  @Test
  void testSeriesZero() {
    assertEquals(Exp.series(RealScalar.ZERO), RealScalar.ONE);
  }

  @Test
  void testBigDecimal() {
    String mathematica = "2.7182818284590452353602874713526624977572470936999595749669676277";
    Scalar x = DecimalScalar.of(BigDecimal.ONE);
    Scalar s0 = Exp.FUNCTION.apply(x);
    assertTrue(Objects.toString(s0).startsWith(mathematica.substring(0, 30)));
  }

  @Test
  void testInfty() {
    assertEquals(Exp.FUNCTION.apply(DoubleScalar.POSITIVE_INFINITY), DoubleScalar.POSITIVE_INFINITY);
    assertEquals(Exp.FUNCTION.apply(DoubleScalar.NEGATIVE_INFINITY), RealScalar.ZERO);
  }

  @Test
  void testEmpty() {
    assertEquals(Tensors.empty().maps(Exp.FUNCTION), Tensors.empty());
  }

  @Test
  void testFailQuantity() {
    Scalar scalar = Quantity.of(2, "m");
    assertThrows(Exception.class, () -> Exp.FUNCTION.apply(scalar));
  }

  @Test
  void testFail() {
    Scalar scalar = GaussScalar.of(6, 7);
    assertThrows(Exception.class, () -> Exp.FUNCTION.apply(scalar));
  }
}

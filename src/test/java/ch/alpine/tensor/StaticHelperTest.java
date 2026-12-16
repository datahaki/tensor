// code by jph
package ch.alpine.tensor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Modifier;
import java.math.BigInteger;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.mat.Tolerance;

class StaticHelperTest {
  @Test
  void testSome() {
    Scalar scalar = Scalars.fromString("1e-3");
    assertInstanceOf(DoubleScalar.class, scalar);
  }

  @Test
  void testLowerCaseE() {
    double double1 = 2 - Double.parseDouble("1e-3");
    Scalar fromString = Scalars.fromString("2-1e-3");
    assertInstanceOf(DoubleScalar.class, fromString);
    Tolerance.CHOP.requireClose(fromString, RealScalar.of(1.999));
    assertEquals(RealScalar.of(double1), fromString);
  }

  @Test
  void testZeroOne() {
    assertEquals(StaticHelper.sqrt(BigInteger.ZERO).orElseThrow(), BigInteger.ZERO);
    assertEquals(StaticHelper.sqrt(BigInteger.ONE).orElseThrow(), BigInteger.ONE);
  }

  @Test
  void testBigInteger() {
    Optional<BigInteger> sqrt = StaticHelper.sqrt(new BigInteger("21065681101554527729739161805139578084"));
    assertEquals(sqrt.orElseThrow(), new BigInteger("4589736495873649578"));
  }

  @Test
  void testBigIntegerFail1() {
    Optional<BigInteger> optional = StaticHelper.sqrt(new BigInteger("21065681101554527729739161805139578083"));
    assertFalse(optional.isPresent());
  }

  @Test
  void testBigIntegerFail2() {
    Optional<BigInteger> optional = StaticHelper.sqrt(new BigInteger("21065681101554527729739161805139578085"));
    assertFalse(optional.isPresent());
  }

  @Test
  void testNegativeFail() {
    assertThrows(Exception.class, () -> StaticHelper.sqrt(new BigInteger("-16")));
  }

  @Test
  void testStringLastIndex() {
    String string = "{ { } } ";
    assertEquals(string.lastIndexOf(Tensor.CLOSING_BRACKET, 2), -1);
  }

  @Test
  void testPackageVisibility() {
    assertFalse(Modifier.isPublic(StaticHelper.class.getModifiers()));
  }

  @Test
  void testDoubleCompareEq() {
    assertEquals(StaticHelper.compare(0.0, -0.0), 0);
    assertEquals(StaticHelper.compare(-0.0, 0.0), 0);
    assertEquals(StaticHelper.compare(0.0, 0.0), 0);
    assertEquals(StaticHelper.compare(-0.0, -0.0), 0);
  }

  @Test
  void testDoubleCompareLt() {
    assertEquals(StaticHelper.compare(0, 1), Double.compare(0, 1));
    assertEquals(StaticHelper.compare(1, 0), Double.compare(1, 0));
  }

  @Test
  void testDoubleCompareThrows() {
    assertThrows(Exception.class, () -> StaticHelper.compare(0.2, Double.NaN));
    assertThrows(Exception.class, () -> StaticHelper.compare(Double.NaN, 0.2));
  }
}

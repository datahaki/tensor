// code by gemini
package ch.alpine.tensor.sca.ply;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Rational;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensors;

class RationalRootFinderTest {
  private static BigInteger bi(long val) {
    return BigInteger.valueOf(val);
  }

  private static List<BigInteger> multiply(List<BigInteger> a, List<BigInteger> b) {
    // IO.println(a);
    // IO.println(b);
    BigInteger[] prod = new BigInteger[a.size() + b.size() - 1];
    Arrays.fill(prod, BigInteger.ZERO);
    for (int i = 0; i < a.size(); i++) {
      for (int j = 0; j < b.size(); j++) {
        prod[i + j] = prod[i + j].add(a.get(i).multiply(b.get(j)));
      }
    }
    // IO.println("--->"+List.of(prod));
    return List.of(prod);
  }

  private static List<BigInteger> power(List<BigInteger> base, int exp) {
    List<BigInteger> acc = List.of(BigInteger.ONE);
    for (int k = 0; k < exp; k++) {
      acc = multiply(acc, base);
    }
    return acc;
  }

  @Test
  void testScalar() {
    Polynomial polynomial = Polynomial.fromRoots(Tensors.fromString("{1/2,4/7,8/3}"));
    Map<Scalar, Integer> roots = RationalRootFinder.of(polynomial);
    IO.println(roots);
    // TODO somehow these are the reciprocals
  }

  @Test
  void testRationalRootsWithMultiplicityGreaterThanOne() {
    // (2x - 3)^3 * (x + 4)^2
    List<BigInteger> poly = multiply(power(List.of(bi(2), bi(-3)), 3), power(List.of(bi(1), bi(4)), 2));
    Map<Scalar, Integer> roots = RationalRootFinder.findRationalRoots(poly);
    assertEquals(roots.get(Rational.of(-4, 1)), 2);
    assertEquals(roots.get(Rational.of(3, 2)), 3);
  }

  @Test
  void testZeroRootsCombinedWithRationalRoots() {
    // x^3 * (3x - 2)^2 * (5x + 1)
    List<BigInteger> poly = multiply(multiply(List.of(bi(1), bi(0), bi(0), bi(0)), power(List.of(bi(3), bi(-2)), 2)), List.of(bi(5), bi(1)));
    Map<Scalar, Integer> roots = RationalRootFinder.findRationalRoots(poly);
    assertEquals(roots.get(Rational.of(-1, 5)), 1);
    assertEquals(roots.get(Rational.of(0, 1)), 3);
    assertEquals(roots.get(Rational.of(2, 3)), 2);
    // assertEquals(List.of(rm(Rational.of(-1, 5), 1), rm(Rational.of(0, 1), 3), rm(Rational.of(2, 3), 2)), roots);
  }

  @Test
  void testPureZeroRoot() {
    // x^4
    List<BigInteger> poly = List.of(bi(1), bi(0), bi(0), bi(0), bi(0));
    Map<Scalar, Integer> roots = RationalRootFinder.findRationalRoots(poly);
    assertEquals(roots.get(Rational.of(0, 1)), 4);
    // assertEquals(List.of(rm(0, 1, 4)), roots);
  }

  @Test
  void testNonRationalRootsOnly() {
    // (x^2 - 2) * (x^2 + 1) -> no rational roots
    List<BigInteger> poly = multiply(List.of(bi(1), bi(0), bi(-2)), List.of(bi(1), bi(0), bi(1)));
    assertTrue(RationalRootFinder.findRationalRoots(poly).isEmpty());
  }

  @Test
  void testMixedRationalMultiplicityAndIrrationalFactor() {
    // (2x - 1)^2 * (x^2 - 3) -> rational root 1/2 with multiplicity 2; +-sqrt(3) ignored
    List<BigInteger> poly = multiply(power(List.of(bi(2), bi(-1)), 2), List.of(bi(1), bi(0), bi(-3)));
    Map<Scalar, Integer> roots = RationalRootFinder.findRationalRoots(poly);
    assertEquals(roots.get(Rational.of(1, 2)), 2);
    // assertEquals(List.of(rm(1, 2, 2)), roots);
  }
}

// code by gemini
package ch.alpine.tensor.sca.ply;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.sca.Chop;

class RootsDegree4Test {
  @Test
  void testBiquadratic() {
    // (x^2 - 4)(x^2 + 9) = -36 + 5x^2 + x^4
    assertRootsMatch( //
        Tensors.vector(-36, 0, 5, 0, 1), //
        Tensors.fromString("{-2, 2, -3*I, 3*I}"), //
        Chop._13);
  }

  @Test
  void testRepeatedRoots() {
    // (x - 1)^2 * (x + 2)^2 = 4 + 4x - 3x^2 + x^4
    assertRootsMatch( //
        Tensors.vector(4, 4, -3, 0, 1), //
        Tensors.vector(-2, -2, 1, 1), //
        Chop._10);
  }

  @Test
  void testTripleAndSingleRoot() {
    // (x - 1)^3 * (x + 3) = -3 + 8x - 6x^2 + 0x^3 + x^4
    assertRootsMatch( //
        Tensors.vector(-3, 8, -6, 0, 1), //
        Tensors.vector(-3, 1, 1, 1), //
        Chop._10);
  }

  @Test
  void testComplexConjugatePairs() {
    // (x^2 + 2x + 2)(x^2 - 2x + 5) = 10 - 6x + 7x^2 - 2x^3 + x^4
    assertRootsMatch( //
        Tensors.vector(10, -6, 7, -2, 1), //
        Tensors.fromString("{-1-I, -1+I, 1-2*I, 1+2*I}"), //
        Chop._13);
  }

  @Test
  void testGeneralRealCoefficients() {
    // (x + 3)(x - 1)(x^2 + 1) = -3 - 2x - 2x^2 + 2x^3 + x^4
    assertRootsMatch( //
        Tensors.vector(-3, -2, -2, 2, 1), //
        Tensors.fromString("{-3, 1, -I, I}"), //
        Chop._13);
  }

  @Test
  void testGeneralRealCoefficientsNonOneLeading() {
    // (x + 3)(x - 1)(x^2 + 1) = -3 - 2x - 2x^2 + 2x^3 + x^4
    assertRootsMatch( //
        Tensors.vector(-3, -2, -2, 2, 1).multiply(RealScalar.of(3)), //
        Tensors.fromString("{-3, 1, -I, I}"), //
        Chop._13);
  }

  private static Tensor mulPoly(Tensor p1, Tensor p2) {
    // IO.println(p1);
    // IO.println(p2);
    // Convolve coefficients of p1 and p2: (sum p1[i] x^i) * (sum p2[j] x^j)
    Tensor res = Tensors.reserve(p1.length() + p2.length() - 1);
    for (int k = 0; k < p1.length() + p2.length() - 1; k++) {
      res.append(p1.Get(0).zero());
    }
    for (int i = 0; i < p1.length(); i++) {
      for (int j = 0; j < p2.length(); j++) {
        final int fi = i;
        final int fj = j;
        res.set(s -> s.add(p1.Get(fi).multiply(p2.Get(fj))), fi + fj);
      }
    }
    // IO.println("-->"+res);
    Polynomial times = Polynomial.of(p1).times(Polynomial.of(p2));
    // Polynomial.fromRoots(p1);
    // Polynomial.fromRoots(p2);
    // IO.println(times);
    assertEquals(times.coeffs(), res);
    return res;
  }

  private static void assertRootsMatch(Tensor coeffs, Tensor expected, Chop chop) {
    Tensor actual = new RootsDegree4(coeffs).roots();
    ScalarUnaryOperator eval = Polynomial.of(coeffs);
    for (int i = 0; i < actual.length(); i++) {
      chop.requireZero(eval.apply(actual.Get(i)));
    }
    // chop.requireClose(Sort.ofVector(actual, ComplexComparator.INSTANCE), Sort.ofVector(expected, ComplexComparator.INSTANCE));
  }

  @Test
  void testNonUnitLeadingCoefficientReal() {
    // 3 * (x - 1)(x + 2)(x^2 + 4)
    Tensor coeffs = Tensors.vector(-24, 12, 6, 3, 3);
    Tensor expected = Tensors.fromString("{-2, 1, -2*I, 2*I}");
    assertRootsMatch(coeffs, expected, Chop._13);
  }

  @Test
  void testNonUnitLeadingCoefficientBiquadratic() {
    // 5 * (x^2 - 9)(x^2 + 1)
    Tensor coeffs = Tensors.vector(-45, 0, -40, 0, 5);
    Tensor expected = Tensors.fromString("{-3, 3, -I, I}");
    assertRootsMatch(coeffs, expected, Chop._13);
  }

  @Test
  void testComplexCoefficientsDistinctRoots() {
    // Roots: -2, -I, 1 + I, 2 - I
    Tensor f1 = Tensors.fromString("{2, 1}");
    Tensor f2 = Tensors.fromString("{I, 1}");
    Tensor f3 = Tensors.fromString("{-1 - I, 1}");
    Tensor f4 = Tensors.fromString("{-2 + I, 1}");
    Tensor coeffs = mulPoly(mulPoly(f1, f2), mulPoly(f3, f4));
    Tensor expected = Tensors.fromString("{-2, -I, 1+I, 2-I}");
    assertRootsMatch(coeffs, expected, Chop._12);
  }

  @Test
  void testComplexLeadingCoefficient() {
    // (1 + I) * (x - 1)(x + 1)(x - 2*I)(x + 2*I)
    Tensor base = mulPoly(Tensors.vector(-1, 0, 1), Tensors.vector(4, 0, 1));
    Tensor coeffs = base.multiply(Tensors.fromString("{1 + I}").Get(0));
    Tensor expected = Tensors.fromString("{-1, 1, -2*I, 2*I}");
    assertRootsMatch(coeffs, expected, Chop._13);
  }
}

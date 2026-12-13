// code by jph
package ch.alpine.tensor.mat.pi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;
import java.util.Random;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ch.alpine.tensor.Complex;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.Unprotect;
import ch.alpine.tensor.alg.Array;
import ch.alpine.tensor.alg.Transpose;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.io.Import;
import ch.alpine.tensor.mat.ConjugateTranspose;
import ch.alpine.tensor.mat.IdentityMatrix;
import ch.alpine.tensor.mat.MatrixQ;
import ch.alpine.tensor.mat.Tolerance;
import ch.alpine.tensor.mat.gr.InfluenceMatrixQ;
import ch.alpine.tensor.mat.re.Inverse;
import ch.alpine.tensor.mat.sv.SingularValueDecomposition;
import ch.alpine.tensor.mat.sv.SingularValueDecompositionWrap;
import ch.alpine.tensor.pdf.Distribution;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.LogisticDistribution;
import ch.alpine.tensor.pdf.c.TrapezoidalDistribution;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.qty.QuantityMagnitude;
import ch.alpine.tensor.red.Entrywise;
import ch.alpine.tensor.red.Trace;
import ch.alpine.tensor.sca.Chop;

class BenIsraelCohenTest {
  @ParameterizedTest
  @ValueSource(ints = { 1, 2, 3, 4 })
  void testQuantity(int r) {
    Random random = new Random(2);
    Distribution distribution = LogisticDistribution.of(1, 5);
    ScalarUnaryOperator suo = QuantityMagnitude.singleton("K^1/2*m^-1");
    Tensor p1 = RandomVariate.of(distribution, random, 8, r);
    Tensor p2 = RandomVariate.of(distribution, random, r, 4).maps(s -> Quantity.of(s, "m*K^-1/2"));
    Tensor design = p1.dot(p2);
    Tensor pinv = BenIsraelCohen.of(design);
    suo.apply(pinv.Get(0, 0));
    new InfluenceMatrixQ(Chop._10).require(design.dot(pinv)); // 1e-12 does not always work
  }

  @Test
  void testMathematica() {
    Tensor matrix = Import.of("ch/alpine/tensor/mat/pi/bic1.csv");
    Tensor mathem = Import.of("ch/alpine/tensor/mat/pi/bic1pinv.csv");
    Tensor pinv = BenIsraelCohen.of(matrix);
    Tolerance.CHOP.requireClose(pinv, mathem);
    SingularValueDecomposition svd = SingularValueDecompositionWrap.of(matrix);
    Chop._08.requireClose(pinv, PseudoInverse.of(svd));
  }

  @Test
  void testMixedUnitsSquare() {
    Tensor matrix = Tensors.fromString( //
        "{{-4/5[m^-2], 3/10[m^-1*rad^-1]}, {3/10[m^-1*rad^-1], -1/20[rad^-2]}}");
    Tensor inv1 = Inverse.of(matrix);
    Tensor pinv = BenIsraelCohen.of(matrix);
    Tolerance.CHOP.requireClose(inv1, pinv);
  }

  @Test
  void testMixedUnitsGeneral() {
    Tensor matrix = Tensors.fromString( //
        "{{-4/5[m], 3/10[m], 1/2[m]}, {3[s], -2[s], 1[s]}}");
    Tensor pinv1 = BenIsraelCohen.of(matrix);
    Tensor pinv2 = BenIsraelCohen.of(Transpose.of(matrix));
    Tolerance.CHOP.requireClose(Transpose.of(pinv1), pinv2);
    InfluenceMatrixQ.INSTANCE.require(pinv1.dot(matrix));
  }

  @Test
  void testMixedUnitsFail() {
    Tensor matrix = Tensors.fromString( //
        "{{-4/5[kg], 3/10[m], 1/2[m]}, {3[s], -2[s], 1[s]}}");
    assertThrows(Exception.class, () -> BenIsraelCohen.of(matrix));
  }

  @Test
  void testZeros() {
    Tensor refine = BenIsraelCohen.of(Array.zeros(4, 3));
    assertEquals(refine, Array.zeros(3, 4));
  }

  @Test
  void testEpsilonNonFail() {
    BenIsraelCohen.of(Tensors.fromString("{{1E-300}}"));
  }

  @ParameterizedTest
  @ValueSource(ints = { 1, 2, 3, 4 })
  void testReal(int r) {
    Random random = new Random(3);
    Distribution distribution = TrapezoidalDistribution.of(-3, -1, 1, 3);
    Tensor p1 = RandomVariate.of(distribution, random, 8, r);
    Tensor p2 = RandomVariate.of(distribution, random, r, 4);
    Tensor matrix = p1.dot(p2);
    Tensor refine = BenIsraelCohen.of(matrix);
    Chop._09.requireClose(PseudoInverse.of(matrix), refine);
    InfluenceMatrixQ.INSTANCE.require(refine.dot(matrix));
  }

  @Test
  void testExceedIters() {
    Tensor matrix = Import.of("ch/alpine/tensor/mat/pi/bic_fail.csv");
    MatrixQ.require(matrix);
    assertThrows(Exception.class, () -> BenIsraelCohen.of(matrix));
  }

  @ParameterizedTest
  @ValueSource(ints = { 1, 2, 3, 4 })
  void testComplexFullRank(int r) {
    Distribution distribution = TrapezoidalDistribution.of(-3, -1, 1, 3);
    Tensor re = RandomVariate.of(distribution, 5, r);
    Tensor im = RandomVariate.of(distribution, 5, r);
    Tensor matrix = Entrywise.with(Complex::of).apply(re, im);
    Tensor refine = BenIsraelCohen.of(matrix);
    Tolerance.CHOP.requireClose(refine.dot(matrix), IdentityMatrix.of(r));
    Tensor pinvtr = BenIsraelCohen.of(Transpose.of(matrix));
    Tolerance.CHOP.requireClose(Transpose.of(pinvtr), refine);
  }

  @ParameterizedTest
  @ValueSource(ints = { 1, 2, 3, 4 })
  void testComplexRankDeficient(int r) {
    Distribution distribution = TrapezoidalDistribution.of(-3, -1, 1, 3);
    Tensor p1 = Entrywise.with(Complex::of).apply( //
        RandomVariate.of(distribution, 5, r), //
        RandomVariate.of(distribution, 5, r));
    Tensor p2 = Entrywise.with(Complex::of).apply( //
        RandomVariate.of(distribution, r, 4), //
        RandomVariate.of(distribution, r, 4));
    Tensor matrix = p1.dot(p2);
    Tensor refine = BenIsraelCohen.of(matrix);
    Scalar rank = Trace.of(matrix.dot(refine));
    Tolerance.CHOP.requireClose(rank, RealScalar.of(r));
  }

  @Test
  void testThreadLocal() {
    ThreadLocal<Integer> threadLocal = ThreadLocal.withInitial(() -> 128);
    assertEquals(threadLocal.get(), 128);
    threadLocal.remove();
    assertEquals(threadLocal.get(), 128);
    threadLocal.set(12);
    threadLocal.remove();
    threadLocal.remove();
    assertEquals(threadLocal.get(), 128);
  }

  @Test
  void testBIC() {
    Tensor tensor = BenIsraelCohen.of(Tensors.fromString("{{1.7976931348623157E+308}}"));
    assertEquals(tensor, Tensors.fromString("{{0}}"));
  }

  @Test
  void testAbsurd() {
    assertThrows(Exception.class, () -> BenIsraelCohen.of(Tensors.fromString("{{NaN}}")));
    assertThrows(Exception.class, () -> BenIsraelCohen.of(Tensors.fromString("{{Infinity}}")));
  }

  @Test
  void testVisibility() {
    assertFalse(Modifier.isPublic(BenIsraelCohen.class.getModifiers()));
  }
  // by gemini:

  private static void assertPseudoInverseIdentities(Tensor a, Tensor pinv) {
    Tensor aPinv = a.dot(pinv);
    Tensor pinvA = pinv.dot(a);
    // 1. A * A+ * A = A
    assertTrue(Tolerance.CHOP.isClose(aPinv.dot(a), a));
    // 2. A+ * A * A+ = A+
    assertTrue(Tolerance.CHOP.isClose(pinvA.dot(pinv), pinv));
    // 3. (A * A+)* = A * A+
    // IO.println(aPinv);
    assertTrue(Tolerance.CHOP.isClose(ConjugateTranspose.of(aPinv), aPinv));
    // 4. (A+ * A)* = A+ * A
    assertTrue(Tolerance.CHOP.isClose(ConjugateTranspose.of(pinvA), pinvA));
  }

  // TODO
  @Disabled
  @Test
  void testMixedUnitsSquare1() {
    Tensor matrix = Tensors.fromString("{{-4/5[m^-2], 3/10[m^-1*rad^-1]}, {3/10[m^-1*rad^-1], -1/20[rad^-2]}}");
    Tensor pinv = BenIsraelCohen.of(matrix);
    assertPseudoInverseIdentities(matrix, pinv);
  }

  @Test
  void testComplexEntries() {
    Tensor matrix = Tensors.fromString("{{1 + 2*I, 3 - I, 0.5 + 0.5*I}, {-2*I, 4 + 0.5*I, -1 + 3*I}}");
    Tensor pinv = BenIsraelCohen.of(matrix);
    assertPseudoInverseIdentities(matrix, pinv);
  }

  @Test
  void testZeroMatrixWithUnits() {
    Tensor matrix = Tensors.fromString("{{0[m], 0[s]}, {0[m], 0[s]}}");
    Tensor pinv = BenIsraelCohen.of(matrix);
    Tensor expected = ConjugateTranspose.of(matrix.maps(Unprotect::negateUnit));
    assertTrue(Tolerance.CHOP.isClose(pinv, expected));
  }

  @Test
  void testComplexZeroMatrix() {
    Tensor matrix = Tensors.fromString("{{0 + 0*I, 0 + 0*I}, {0 + 0*I, 0 + 0*I}}");
    Tensor pinv = BenIsraelCohen.of(matrix);
    Tensor expected = ConjugateTranspose.of(matrix);
    assertTrue(Tolerance.CHOP.isClose(pinv, expected));
  }
}

// code by jph
package ch.alpine.tensor.mat.cd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;
import java.util.Random;
import java.util.random.RandomGenerator;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.DecimalScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.Throw;
import ch.alpine.tensor.alg.Dot;
import ch.alpine.tensor.alg.Transpose;
import ch.alpine.tensor.ext.Serialization;
import ch.alpine.tensor.mat.DiagonalMatrix;
import ch.alpine.tensor.mat.HermitianMatrixQ;
import ch.alpine.tensor.mat.HilbertMatrix;
import ch.alpine.tensor.mat.MatrixDotTranspose;
import ch.alpine.tensor.mat.SymmetricMatrixQ;
import ch.alpine.tensor.mat.Tolerance;
import ch.alpine.tensor.mat.re.Inverse;
import ch.alpine.tensor.mat.re.Pivots;
import ch.alpine.tensor.num.GaussScalar;
import ch.alpine.tensor.sca.Chop;
import ch.alpine.tensor.sca.N;

class LDLDecompositionImplTest {
  @Test
  void testSolveQuantity() {
    Tensor matrix = Tensors.fromString( //
        "{{60[m^2], 30[m*rad], 20[kg*m]}, {30[m*rad], 20[rad^2], 15[kg*rad]}, {20[kg*m], 15[kg*rad], 12[kg^2]}}");
    LDLDecomposition ldlDecomposition = //
        Serialization.copy(LDLDecompositionWrap.of(matrix));
    assertTrue(ldlDecomposition.toString().startsWith("LDLDecomposition["));
  }

  @Test
  void testGaussScalar() {
    int n = 7;
    int prime = 7879;
    RandomGenerator randomGenerator = new Random(1);
    Tensor matrix = Tensors.matrix((_, _) -> GaussScalar.of(randomGenerator.nextInt(), prime), n, n);
    // Symmetrize
    matrix = Transpose.of(matrix).add(matrix).divide(GaussScalar.of(2, prime));
    SymmetricMatrixQ.INSTANCE.require(matrix);
    HermitianMatrixQ.INSTANCE.require(matrix);
    LDLDecomposition ldlDecomposition = //
        Serialization.copy(LDLDecompositionWrap.of(matrix));
    Tensor result = MatrixDotTranspose.of(Dot.of( //
        ldlDecomposition.getL(), //
        DiagonalMatrix.sparse(ldlDecomposition.diagonal())), //
        ldlDecomposition.getL());
    assertEquals(result, matrix);
    Scalar one = GaussScalar.of(1, prime);
    Tensor id = DiagonalMatrix.of(n, one);
    Tensor res1 = ldlDecomposition.solve(id);
    Tensor res2 = Inverse.of(matrix, Pivots.FIRST_NON_ZERO);
    assertEquals(res1, res2);
  }

  @Test
  void testDecimalScalar() {
    Tensor matrix = HilbertMatrix.of(5).maps(N.DECIMAL128);
    LDLDecomposition ldlDecomposition = LDLDecompositionWrap.of(matrix);
    Tensor result = MatrixDotTranspose.of(Dot.of( //
        ldlDecomposition.getL(), //
        DiagonalMatrix.sparse(ldlDecomposition.diagonal())), //
        ldlDecomposition.getL());
    assertInstanceOf(DecimalScalar.class, result.Get(3, 3));
    Tolerance.CHOP.requireClose(matrix, result);
  }

  @Test
  void testPackageVisibility() {
    assertTrue(Modifier.isPublic(LDLDecomposition.class.getModifiers()));
    assertFalse(Modifier.isPublic(LDLDecompositionImpl.class.getModifiers()));
  }

  /* tests by gemini */
  @Test
  void testChopZeroesNearZeroDiagonalEntry() {
    Tensor matrix = Tensors.fromString("{{1.0, 2.0}, {2.0, 4.0}}");
    LDLDecomposition ldl = new LDLDecompositionImpl(matrix, Chop._12);
    assertEquals(RealScalar.ZERO, ldl.diagonal().Get(1));
    assertThrows(Throw.class, () -> ldl.solve(Tensors.vector(1.0, 2.0)));
  }

  @Test
  void testChopThresholdBoundaryOnPivot() {
    Tensor above = Tensors.fromString("{{2.0, 0.0}, {0.0, 1e-11}}");
    LDLDecomposition ldlAbove = new LDLDecompositionImpl(above, Chop._12);
    assertEquals(RealScalar.of(1e-11), ldlAbove.diagonal().Get(1));
    assertTrue(Chop._08.isClose(above.dot(ldlAbove.solve(Tensors.vector(4.0, 1e-11))), Tensors.vector(4.0, 1e-11)));
    Tensor below = Tensors.fromString("{{2.0, 0.0}, {0.0, 1e-13}}");
    LDLDecomposition ldlBelow = new LDLDecompositionImpl(below, Chop._12);
    assertEquals(RealScalar.ZERO, ldlBelow.diagonal().Get(1));
    assertThrows(Throw.class, () -> ldlBelow.solve(Tensors.vector(4.0, 1e-13)));
  }

  @Test
  void testNegativeResidualSnappedByChop() {
    Tensor matrix = Tensors.fromString("{{4.0, 2.0}, {2.0, 1.0 - 5e-14}}");
    LDLDecomposition ldl = new LDLDecompositionImpl(matrix, Chop._12);
    assertEquals(RealScalar.ZERO, ldl.diagonal().Get(1));
    assertThrows(Throw.class, () -> ldl.solve(Tensors.vector(1.0, 1.0)));
  }
}

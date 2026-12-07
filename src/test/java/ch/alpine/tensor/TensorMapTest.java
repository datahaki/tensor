// code by jph
package ch.alpine.tensor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.alg.Accumulate;
import ch.alpine.tensor.alg.Array;
import ch.alpine.tensor.alg.ConstantArray;
import ch.alpine.tensor.alg.Dimensions;
import ch.alpine.tensor.api.TensorScalarFunction;
import ch.alpine.tensor.api.TensorUnaryOperator;
import ch.alpine.tensor.io.Import;
import ch.alpine.tensor.mat.IdentityMatrix;
import ch.alpine.tensor.red.Total;

class TensorMapTest {
  @Test
  void testAcc() {
    Tensor tensor = TensorMap.of(Accumulate::of, IdentityMatrix.of(4));
    assertEquals(tensor, Tensors.fromString("{{1, 1, 1, 1}, {0, 1, 1, 1}, {0, 0, 1, 1}, {0, 0, 0, 1}}"));
  }

  @Test
  void testUnmodifiable() {
    Tensor matrix = Array.zeros(3, 1).unmodifiable();
    assertThrows(Exception.class, () -> TensorMap.of(s -> {
      s.set(RealScalar.ONE, 0);
      return s;
    }, matrix, 1));
    assertEquals(matrix, Array.zeros(3, 1));
  }

  @Test
  void testTotal() {
    Tensor tensor = Tensors.fromString("{{1, 2, 3}, {4, 5}}");
    Tensor result = TensorMap.of(Total::of, tensor, 1);
    assertEquals(result, Tensors.vector(6, 9));
    Tensor altern = TensorMap.of(Total::of, tensor);
    assertEquals(result, altern);
  }

  @Test
  void testIrregular() {
    Tensor array = Tensors.fromString("{{1, 2, 3}, {8, 9}}");
    Tensor result = TensorMap.of(Total::of, array, 1);
    assertEquals(array, Tensors.fromString("{{1, 2, 3}, {8, 9}}"));
    assertEquals(result, Tensors.vector(6, 17));
  }

  @Test
  void testModifiable() {
    Tensor matrix = Array.zeros(3, 1);
    Tensor blub = TensorMap.of(s -> {
      s.set(RealScalar.ONE, 0);
      return s;
    }, matrix, 1);
    assertEquals(matrix, ConstantArray.of(RealScalar.ONE, 3, 1));
    assertEquals(matrix, blub);
    assertNotSame(matrix, blub);
  }

  @Test
  void testImageTUO() {
    TensorUnaryOperator tensorUnaryOperator = rgba -> {
      if (Scalars.isZero(rgba.Get(0)))
        return Tensors.vector(255, 248, 198, 255);
      return rgba;
    };
    Tensor tensor = Import.of("ch/alpine/tensor/img/rgba15x33.png");
    assertEquals(Dimensions.of(tensor), Arrays.asList(33, 15, 4));
    Tensor result = TensorMap.of(tensorUnaryOperator, tensor, 2);
    assertEquals(Dimensions.of(result), Arrays.asList(33, 15, 4));
  }

  @Test
  void testImageTSF() {
    TensorScalarFunction tensorScalarFunction = rgba -> {
      if (Scalars.isZero(rgba.Get(0)))
        return RealScalar.ONE;
      return RealScalar.ZERO;
    };
    Tensor tensor = Import.of("ch/alpine/tensor/img/rgba15x33.png");
    assertEquals(Dimensions.of(tensor), Arrays.asList(33, 15, 4));
    Tensor result = TensorMap.of(tensorScalarFunction, tensor, 2);
    assertEquals(Dimensions.of(result), Arrays.asList(33, 15));
  }

  @Test
  void testScalar() {
    Tensor result = TensorMap.of(RealScalar.ONE::add, RealScalar.ONE, 0);
    assertEquals(result, RealScalar.of(2));
  }

  @Test
  void testNegativeFail() {
    Tensor tensor = Tensors.fromString("{{1, 2, 3}, {4, 5, 6}}");
    assertThrows(Exception.class, () -> TensorMap.of(Total::of, tensor, -1));
  }
}

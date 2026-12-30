// code by jph
package ch.alpine.tensor.red;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import ch.alpine.extern.Serialization;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorZip;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Flatten;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.io.StringScalar;
import ch.alpine.tensor.num.GaussScalar;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.UniformDistribution;

class MinTest {
  @RepeatedTest(10)
  void testOverall() {
    Tensor tensor = RandomVariate.of(UniformDistribution.unit(), 10);
    Scalar min = Flatten.scalars(tensor).reduce(Min::of).orElseThrow();
    Tensor result = Min.of(tensor);
    assertEquals(min, result);
  }

  @Test
  void testSingle() {
    assertEquals(Min.of(Tensors.vector(3)), RealScalar.of(3));
  }

  @Test
  void testEmptyFail() {
    assertThrows(Exception.class, () -> Min.of(Tensors.empty()));
  }

  @Test
  void testIntegers() {
    assertEquals(2, Min.of(2, 3));
    assertEquals(2, Min.of(3, 2));
  }

  static Tensor min(List<Tensor> col) {
    return col.stream().reduce(Min::of).get();
  }

  @Test
  void testColumnwise() {
    Tensor matrix = Tensors.matrixInt(new int[][] { { 1, 3, 3 }, { 2, 2, 7 } });
    Tensor res = matrix.stream().reduce(Entrywise.min()).get();
    Tensor map = TensorZip.of(MinTest::min, matrix.stream().collect(Collectors.toList()), 1);
    assertEquals(map, Tensors.vector(1, 2, 3));
    assertEquals(map, res);
  }

  @Test
  void testRowwise() {
    Tensor matrix = Tensors.matrixInt(new int[][] { { 8, 3, 3 }, { 2, 2, 7 } });
    Tensor map = Tensor.of(matrix.stream().map( //
        row -> row.stream().reduce(Min::of).get()));
    assertEquals(map, Tensors.vector(3, 2));
  }

  @Test
  void testElementWise() {
    Tensor tensor = Tensors.matrixInt(new int[][] { { -8, 3, -3 }, { 2, -2, 7 } });
    Tensor capped = tensor.maps(Min.function(RealScalar.ZERO));
    Tensor blub = Tensors.matrixInt(new int[][] { { -8, 0, -3 }, { 0, -2, 0 } });
    assertEquals(capped, blub);
  }

  @Test
  void testSet() {
    Tensor matrix = Tensors.matrixInt(new int[][] { { -8, 3, -3 }, { 2, -2, 7 } });
    ScalarUnaryOperator _op = Min.function(RealScalar.ZERO);
    ScalarUnaryOperator scalarUnaryOperator = Serialization.copy(_op);
    matrix.set(scalarUnaryOperator, Tensor.ALL, 0);
    Tensor blub = Tensors.matrixInt(new int[][] { { -8, 3, -3 }, { 0, -2, 7 } });
    assertEquals(matrix, blub);
  }

  @Test
  void testGenericInteger() {
    UnaryOperator<Integer> function = Min.function(100);
    assertEquals(function.apply(50), Integer.valueOf(50));
    assertEquals(function.apply(200), Integer.valueOf(100));
  }

  @Test
  void testGenericString() {
    UnaryOperator<String> function = Min.function("math");
    assertEquals(function.apply("library"), "library");
    assertEquals(function.apply("tensor"), "math");
  }

  @Test
  void testFail() {
    Scalar string = StringScalar.of("string");
    Scalar gauss = GaussScalar.of(1, 3);
    assertThrows(Exception.class, () -> Min.of(string, gauss));
    assertThrows(Exception.class, () -> Min.of(gauss, string));
  }
}

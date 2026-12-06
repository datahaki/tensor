// code by jph
package ch.alpine.tensor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.mat.HilbertMatrix;

class TensorZipTest {
  @Test
  void testEmptyPositive() {
    assertEquals(TensorZip.of(l -> l.get(0), Collections.emptyList(), 1), Tensors.empty());
    assertEquals(TensorZip.of(l -> l.get(0), Collections.emptyList(), 2), Tensors.empty());
    assertThrows(Exception.class, () -> TensorZip.of(l -> l.get(0), Collections.emptyList(), 0));
  }

  @Test
  void testEmptyZero() {
    Tensor result = TensorZip.of(_ -> Complex.I, Collections.emptyList(), 0);
    assertEquals(Complex.I, result);
  }

  @Test
  void testNegFail() {
    assertThrows(Exception.class, () -> TensorZip.of(_ -> Complex.I, Collections.emptyList(), -1));
  }

  @Test
  void testFail() {
    List<Tensor> list = Arrays.asList(HilbertMatrix.of(2, 3), HilbertMatrix.of(3, 3));
    TensorZip.of(_ -> Complex.I, list, 0);
    assertThrows(Exception.class, () -> TensorZip.of(_ -> Complex.I, list, 1));
  }
}

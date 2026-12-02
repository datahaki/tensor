// code by jph
package ch.alpine.tensor.alg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.mat.HilbertMatrix;
import ch.alpine.tensor.num.Pi;

class DropTest {
  @Test
  void testHead() {
    assertEquals(Drop.HEAD.of(Tensors.empty(), 0), Tensors.empty());
    assertEquals(Drop.HEAD.of(Tensors.vector(9, 8, 3), 1), Tensors.vector(8, 3));
  }

  @Test
  void testMatrix() {
    assertEquals(Drop.TAIL.of(HilbertMatrix.of(10, 10), 2), HilbertMatrix.of(8, 10));
    assertEquals(Drop.HEAD.of(HilbertMatrix.of(10, 10), 2), HilbertMatrix.of(10, 10).extract(2, 10));
  }

  @Test
  void testIndex() {
    Tensor v = Tensors.vector(0, 1, 2, 3, 4);
    assertEquals(Drop.index(v, 0), Tensors.vector(1, 2, 3, 4));
    assertEquals(Drop.index(v, 1), Tensors.vector(0, 2, 3, 4));
    assertEquals(Drop.index(v, 4), Tensors.vector(0, 1, 2, 3));
    assertThrows(Exception.class, () -> Drop.index(v, -1));
    assertThrows(Exception.class, () -> Drop.index(v, 5));
  }

  @ParameterizedTest
  @EnumSource
  void testTailFail(Drop drop) {
    Tensor tensor = Tensors.vector(1, 2);
    drop.of(tensor, 0);
    drop.of(tensor, 2);
    assertThrows(Exception.class, () -> drop.of(tensor, 3)); // insufficient elements
    assertThrows(Exception.class, () -> drop.of(tensor, -1));
    assertThrows(Exception.class, () -> drop.of(Pi.VALUE, -1));
    assertThrows(Exception.class, () -> drop.of(Pi.VALUE, 0));
    assertThrows(Exception.class, () -> drop.of(Pi.VALUE, 1));
    assumeFalse(drop.equals(Drop.H__T));
    drop.of(tensor, 1);
  }
}

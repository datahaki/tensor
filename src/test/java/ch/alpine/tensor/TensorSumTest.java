// code by jph
package ch.alpine.tensor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TensorSumTest {
  @Test
  void test() {
    Tensor res = TensorSum.of((a, b) -> a.add(a).add(b), Tensors.vector(1, 10, 3), Tensors.vector(-3, -4, -5));
    assertEquals(res, RealScalar.of(16));
  }
}

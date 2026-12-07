// code by jph
package ch.alpine.tensor.mat.pi;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Tensors;

class LinearSubspaceLineTest {
  @Test
  void test() {
    assertEquals(LinearSubspaceLine.INSTANCE.basis(), Tensors.vector(1));
    String string = LinearSubspaceLine.INSTANCE.toString();
    assertEquals(string, "LinearSubspace[{1}]");
  }
}

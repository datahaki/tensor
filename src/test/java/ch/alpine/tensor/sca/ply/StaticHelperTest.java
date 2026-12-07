// code by jph
package ch.alpine.tensor.sca.ply;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Tensors;

class StaticHelperTest {
  @Test
  void testFails() {
    Polynomial polynomial = Polynomial.of(Tensors.vector(1, 2, 3, 4));
    assertEquals(polynomial.power(1), polynomial);
    assertThrows(Exception.class, () -> polynomial.power(0));
    assertThrows(Exception.class, () -> polynomial.power(-1));
  }
}

// code by gemini
package ch.alpine.tensor.sca.ply;

import java.util.Map;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensors;

class RationalRootFinderTest {
  // TODO more tests
  @Test
  void testScalar() {
    Polynomial polynomial = Polynomial.fromRoots(Tensors.fromString("{1/2,4/7,8/3,8/3}"));
    Map<Scalar, Integer> roots = RationalRootFinder.of(polynomial);
    IO.println(roots);
  }
}

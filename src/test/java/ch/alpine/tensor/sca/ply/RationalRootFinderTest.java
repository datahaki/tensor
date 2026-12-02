// code by jph
package ch.alpine.tensor.sca.ply;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

import ch.alpine.tensor.Rational;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;

class RationalRootFinderTest {
  @RepeatedTest(12)
  void testScalarS(RepetitionInfo repetitionInfo) {
    RandomGenerator random = ThreadLocalRandom.current();
    Tensor vector = Tensors.empty();
    int max = repetitionInfo.getCurrentRepetition();
    Map<Scalar, Integer> map1 = new HashMap<>();
    while (vector.length() < max) {
      Scalar root = Rational.of(random.nextInt(13) - 6, 1 + random.nextInt(10));
      if (!map1.containsKey(root)) {
        int c = 1 + random.nextInt(5);
        map1.put(root, c);
        for (int i = 0; i < c; ++i)
          vector.append(root);
      }
    }
    Polynomial polynomial = Polynomial.fromRoots(vector);
    // IO.println(polynomial.degree());
    Map<Scalar, Integer> map2 = RationalRootFinder.of(polynomial);
    assertEquals(map1, map2);
  }
}

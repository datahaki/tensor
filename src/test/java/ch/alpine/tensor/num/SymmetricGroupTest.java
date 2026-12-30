// code by jph
package ch.alpine.tensor.num;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.sca.gam.Factorial;

class SymmetricGroupTest {
  @RepeatedTest(6)
  void test(RepetitionInfo repetitionInfo) {
    int n = repetitionInfo.getCurrentRepetition() - 1;
    PermutationGroup permutationGroup = SymmetricGroup.of(n);
    assertEquals(permutationGroup.order(), Factorial.FUNCTION.apply(RealScalar.of(n)).number().intValue());
  }
}

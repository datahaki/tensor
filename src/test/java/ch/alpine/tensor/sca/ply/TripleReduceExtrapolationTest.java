// code by jph
package ch.alpine.tensor.sca.ply;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.List;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Dimensions;
import ch.alpine.tensor.mat.HilbertMatrix;
import ch.alpine.tensor.num.Pi;

class TripleReduceExtrapolationTest {
  @RepeatedTest(8)
  void test(RepetitionInfo repetitionInfo) {
    Tret tret = new Tret();
    int n = repetitionInfo.getCurrentRepetition();
    Tensor tensor = tret.apply(HilbertMatrix.of(n, 3));
    assumeTrue(2 < n);
    assertEquals(Dimensions.of(tensor), List.of(n, 3));
  }

  @Test
  void testEmpty() {
    Tret tret = new Tret();
    tret.apply(Tensors.empty());
  }

  static class Tret extends TripleReduceExtrapolation {
    @Override
    protected Tensor reduce(Tensor p, Tensor q, Tensor r) {
      return r.subtract(p);
    }

    @Override
    protected Tensor petite(Tensor sequence) {
      return Pi.VALUE;
    }
  }
}

// code by jph
package ch.alpine.tensor.num;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Range;
import ch.alpine.tensor.alg.TensorComparator;
import ch.alpine.tensor.alg.Tuples;
import ch.alpine.tensor.api.TensorUnaryOperator;

class PermutationGroupTest {
  @Test
  void test() {
    final int[] ROTATE = { 2, 5, 8, 1, 4, 7, 0, 3, 6 };
    final int[] MIRROR = { 2, 1, 0, 5, 4, 3, 8, 7, 6 };
    Cycles c1 = PermutationCycles.of(ROTATE);
    Cycles c2 = PermutationCycles.of(MIRROR);
    PermutationGroup permutationGroup = PermutationGroup.of(c1, c2);
    Set<Cycles> set = permutationGroup.set();
    assertEquals(set.size(), 8);
    TensorUnaryOperator permutation = permutationGroup.minimum(9, TensorComparator.INSTANCE);
    {
      Tensor board = Tensors.vector(0, 0, 1, 0, 0, 0, 0, 0, 0);
      Tensor normf = permutation.apply(board);
      assertEquals(normf, Tensors.vector(0, 0, 0, 0, 0, 0, 0, 0, 1));
    }
    {
      Tensor board = Tensors.vector(0, 1, 0, 0, 0, 0, 0, 0, 0);
      Tensor normf = permutation.apply(board);
      assertEquals(normf, Tensors.vector(0, 0, 0, 0, 0, 0, 0, 1, 0));
    }
    {
      Tensor board = Tensors.vector(0, 1, 0, 0, 0, 1, 0, 0, 0);
      Tensor normf = permutation.apply(board);
      assertEquals(normf, Tensors.vector(0, 0, 0, 0, 0, 1, 0, 1, 0));
    }
    Tensor tensor = Tuples.of(Range.of(0, 3), 9);
    assertEquals(tensor.length(), 19683);
    long count = tensor.stream().map(permutation).distinct().count();
    assertEquals(count, 2862);
  }
}

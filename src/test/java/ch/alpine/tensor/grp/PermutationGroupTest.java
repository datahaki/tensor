// code by jph
package ch.alpine.tensor.grp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import ch.alpine.extern.Serialization;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Range;
import ch.alpine.tensor.alg.TensorComparator;
import ch.alpine.tensor.alg.Tuples;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.api.TensorUnaryOperator;
import ch.alpine.tensor.lie.Permutations;
import ch.alpine.tensor.red.Tally;

class PermutationGroupTest {
  @Test
  void test() {
    final int[] ROTATE = { 2, 5, 8, 1, 4, 7, 0, 3, 6 };
    final int[] MIRROR = { 2, 1, 0, 5, 4, 3, 8, 7, 6 };
    Cycles c1 = PermutationCycles.of(ROTATE);
    Cycles c2 = PermutationCycles.of(MIRROR);
    // IO.println(c1);
    // IO.println(c2);
    PermutationGroup permutationGroup = PermutationGroup.of(c1, c2);
    assertTrue(permutationGroup.contains(c2));
    Set<Cycles> set = permutationGroup.set();
    assertEquals(set.size(), 8);
    assertEquals(permutationGroup.order(), 8);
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
    assertThrows(Exception.class, () -> permutationGroup.set().clear());
  }

  private static final ScalarUnaryOperator M1 = s -> s.subtract(RealScalar.ONE);

  @Test
  void testMathematica1() {
    Cycles c1 = Cycles.of(Tensors.fromString("{{2, 10}, {4, 11}, {5, 7}}").maps(M1));
    Cycles c2 = Cycles.of(Tensors.fromString("{{1, 4, 3}, {2, 5, 6}}").maps(M1));
    PermutationGroup permutationGroup = PermutationGroup.of(c1, c2);
    Set<Cycles> set = permutationGroup.set();
    assertEquals(set.size(), 1440);
  }

  @Test
  void testMathematica2() {
    Cycles c1 = Cycles.of(Tensors.fromString("{{2, 10}, {4, 11}, {5, 7}, {8, 9}}").maps(M1));
    Cycles c2 = Cycles.of(Tensors.fromString("{{1, 4, 3, 8}, {2, 5, 6, 7}}").maps(M1));
    PermutationGroup permutationGroup = PermutationGroup.of(c1, c2);
    Set<Cycles> set = permutationGroup.set();
    assertEquals(set.size(), 2880);
  }

  @Test
  void testComplete2() {
    Cycles c2 = Cycles.of(Tensors.fromString("{{0,1}}"));
    PermutationGroup permutationGroup = PermutationGroup.of(c2, c2);
    Set<Cycles> set = permutationGroup.set();
    assertEquals(set.size(), 2);
    TensorUnaryOperator minimum = permutationGroup.minimum(2, TensorComparator.INSTANCE);
    Tensor tensor = TensorMap.of(minimum, Permutations.of(Range.of(0, 2)));
    Map<Tensor, Long> map = Tally.of(tensor);
    assertEquals(map.get(Range.of(0, 2)), 2);
  }

  @Test
  void testComplete3() {
    Cycles c1 = Cycles.of(Tensors.fromString("{{0,1,2}}"));
    Cycles c2 = Cycles.of(Tensors.fromString("{{0,1}}"));
    PermutationGroup permutationGroup = PermutationGroup.of(c1, c2, c2);
    Set<Cycles> set = permutationGroup.set();
    assertEquals(set.size(), 6);
    TensorUnaryOperator minimum = permutationGroup.minimum(3, TensorComparator.INSTANCE);
    Tensor tensor = TensorMap.of(minimum, Permutations.of(Range.of(0, 3)));
    Map<Tensor, Long> map = Tally.of(tensor);
    assertEquals(map.get(Range.of(0, 3)), 6);
  }

  @Test
  void testComplete3b() {
    Cycles c1 = Cycles.of(Tensors.fromString("{{0,1,2}}"));
    PermutationGroup permutationGroup = PermutationGroup.of(c1, c1);
    Set<Cycles> set = permutationGroup.set();
    assertEquals(set.size(), 3);
    TensorUnaryOperator minimum = permutationGroup.minimum(3, TensorComparator.INSTANCE);
    Tensor tensor = TensorMap.of(minimum, Permutations.of(Range.of(0, 3)));
    Map<Tensor, Long> map = Tally.of(tensor);
    assertEquals(map.get(Range.of(0, 3)), 3);
    // {0, 2, 1}
    assertEquals(map.get(Tensors.vector(0, 2, 1)), 3);
    assertThrows(Exception.class, () -> permutationGroup.set().clear());
  }

  @Test
  void testComplete4() {
    Cycles c1 = Cycles.of(Tensors.fromString("{{0,1,2,3}}"));
    Cycles c2 = Cycles.of(Tensors.fromString("{{0,1}}"));
    PermutationGroup permutationGroup = PermutationGroup.of(c1, c2);
    Serialization.copy(permutationGroup);
    Set<Cycles> set = permutationGroup.set();
    assertEquals(set.size(), 6 * 4);
    TensorUnaryOperator minimum = permutationGroup.minimum(4, TensorComparator.INSTANCE);
    Tensor tensor = TensorMap.of(minimum, Permutations.of(Range.of(0, 4)));
    Map<Tensor, Long> map = Tally.of(tensor);
    assertEquals(map.get(Range.of(0, 4)), 24);
  }

  @Test
  void testEmpty() {
    PermutationGroup permutationGroup = PermutationGroup.of();
    int order = permutationGroup.order();
    assertEquals(order, 1);
    assertThrows(Exception.class, () -> permutationGroup.set().clear());
  }
}

// code by jph, gemini
package ch.alpine.tensor.num;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import ch.alpine.extern.Cache;
import ch.alpine.extern.DequeSet;
import ch.alpine.extern.Integers;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.api.TensorUnaryOperator;

public class PermutationGroup implements Serializable {
  public static PermutationGroup of(Cycles... cycles) {
    return of(Stream.of(cycles).collect(Collectors.toSet()));
  }

  public static PermutationGroup of(Set<Cycles> generators) {
    DequeSet<Cycles> dequeSet = new DequeSet<>(generators);
    while (!dequeSet.isEmpty()) {
      Cycles current = dequeSet.poll();
      for (Cycles cycles : generators)
        for (Cycles next : List.of(cycles.combine(current), current.combine(cycles)))
          dequeSet.digest(next);
    }
    return new PermutationGroup(dequeSet.set());
  }

  private final Set<Cycles> set;

  private PermutationGroup(Set<Cycles> set) {
    this.set = set;
  }

  /** Hint: possibly use in combination with {@link Cache}
   * 
   * @param length
   * @param comparator for instance TensorComparator.INSTANCE
   * @return */
  public TensorUnaryOperator minimum(int length, Comparator<Tensor> comparator) {
    return new Permutation(length, comparator);
  }

  /** @return unmodifiable set of all group elements */
  public Set<Cycles> set() {
    return set;
  }

  /** @return number of elements in group */
  public int order() {
    return set.size();
  }

  private class Permutation implements TensorUnaryOperator {
    private final int length;
    private final Comparator<Tensor> comparator;
    private final int[][] arrays;
    private final int[] identity;

    private Permutation(int length, Comparator<Tensor> comparator) {
      this.length = length;
      this.comparator = comparator;
      this.identity = IntStream.range(0, length).toArray();
      this.arrays = new int[set.size()][];
      int index = 0;
      for (Cycles cycles : set)
        arrays[index++] = PermutationList.of(cycles, length);
    }

    @Override
    public Tensor apply(Tensor tensor) {
      Integers.requireEquals(length, tensor.length());
      Tensor[] items = new Tensor[length];
      for (int i = 0; i < length; ++i)
        items[i] = tensor.ref(i);
      int[] best = identity;
      for (int[] array : arrays)
        if (isSmaller(items, best, array))
          best = array;
      return best == identity //
          ? tensor.copy()
          : TensorMap.of(tensor::ref, best).copy();
    }

    private boolean isSmaller(Tensor[] items, int[] best, int[] candidate) {
      for (int i = 0; i < length; ++i) {
        int cmp = comparator.compare(items[candidate[i]], items[best[i]]);
        if (cmp != 0)
          return cmp < 0;
      }
      return false;
    }
  }
}

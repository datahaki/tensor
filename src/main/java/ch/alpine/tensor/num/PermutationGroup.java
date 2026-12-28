// code by jph, gemini
package ch.alpine.tensor.num;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import ch.alpine.extern.Integers;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;

public class PermutationGroup implements Serializable {
  public static PermutationGroup of(Cycles... cycles) {
    List<Cycles> generators = new ArrayList<>(cycles.length);
    Set<Cycles> seen = new HashSet<>();
    for (Cycles gen : cycles)
      if (seen.add(gen))
        generators.add(gen);
    Deque<Cycles> queue = new ArrayDeque<>(seen);
    while (!queue.isEmpty()) {
      Cycles current = queue.poll();
      for (Cycles gen : generators)
        for (Cycles next : List.of(gen.combine(current), current.combine(gen)))
          if (seen.add(next))
            queue.add(next);
    }
    return new PermutationGroup(seen);
  }

  private final Set<Cycles> set;

  public PermutationGroup(Set<Cycles> set) {
    this.set = Collections.unmodifiableSet(set);
  }

  public Set<Cycles> set() {
    return set;
  }

  public class Permutation {
    private final int length;
    private final Comparator<Tensor> comparator;
    private final int[][] arrays;

    public Permutation(int length, Comparator<Tensor> comparator) {
      this.length = length;
      this.comparator = comparator;
      this.arrays = new int[set.size()][];
      int index = 0;
      for (Cycles cycles : set)
        arrays[index++] = PermutationList.of(cycles, length);
    }

    public Tensor min(Tensor tensor) {
      Integers.requireEquals(length, tensor.length());
      Tensor[] items = new Tensor[length];
      for (int i = 0; i < length; ++i)
        items[i] = tensor.ref(i);
      int[] best = null;
      for (int[] array : arrays)
        if (isSmaller(items, best, array))
          best = array;
      return best == null ? tensor.copy() : TensorMap.of(tensor::ref, best).copy();
    }

    private boolean isSmaller(Tensor[] items, int[] best, int[] candidate) {
      for (int i = 0; i < length; ++i) {
        Tensor current = best == null ? items[i] : items[best[i]];
        int cmp = comparator.compare(items[candidate[i]], current);
        if (cmp != 0)
          return cmp < 0;
      }
      return false;
    }
  }
  // public class Permutation {
  // private record CInd(Cycles cycles, int[] array) {
  // }
  //
  // private final int length;
  // private final Comparator<Tensor> comparator;
  // private final List<CInd> list = new ArrayList<>(set.size());
  //
  // public Permutation(int length, Comparator<Tensor> comparator) {
  // this.length = length;
  // this.comparator = comparator;
  // for (Cycles cycles : set) {
  // int[] array = PermutationList.of(cycles, length);
  // list.add(new CInd(cycles, array));
  // }
  // }
  //
  // public Tensor min(Tensor tensor) {
  // Integers.requireEquals(length, tensor.length());
  // Tensor min = tensor;
  // for (CInd cInd : list) {
  // Tensor cmp = TensorMap.of(tensor::ref, cInd.array);
  // if (0 < comparator.compare(min, cmp))
  // min = cmp;
  // }
  // return min.copy();
  // }
  // }
}

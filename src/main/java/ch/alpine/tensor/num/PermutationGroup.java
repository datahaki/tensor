// code by jph
package ch.alpine.tensor.num;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import ch.alpine.extern.Integers;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;

public class PermutationGroup implements Serializable {
  public static PermutationGroup of(Cycles... cycles) {
    Set<Cycles> next = new HashSet<>();
    next.addAll(Arrays.asList(cycles));
    Set<Cycles> prev;
    do {
      prev = next;
      next = new HashSet<>(prev); // copy
      for (Cycles a : prev)
        for (Cycles b : cycles) {
          next.add(a.combine(b));
          next.add(b.combine(a));
        }
    } while (prev.size() != next.size());
    return new PermutationGroup(next);
  }

  private final Set<Cycles> set;

  public PermutationGroup(Set<Cycles> set) {
    this.set = Collections.unmodifiableSet(set);
  }

  public Set<Cycles> set() {
    return set;
  }

  public class Permutation {
    private record CInd(Cycles cycles, int[] array) {
    }

    private final int length;
    private final Comparator<Tensor> comparator;
    private final List<CInd> list = new ArrayList<>(set.size());

    public Permutation(int length, Comparator<Tensor> comparator) {
      this.length = length;
      this.comparator = comparator;
      for (Cycles cycles : set) {
        int[] array = PermutationList.of(cycles, length);
        list.add(new CInd(cycles, array));
      }
    }

    public Tensor min(Tensor tensor) {
      Integers.requireEquals(length, tensor.length());
      Tensor min = tensor;
      for (CInd cInd : list) {
        Tensor cmp = TensorMap.of(tensor::ref, cInd.array);
        if (0 < comparator.compare(min, cmp))
          min = cmp;
      }
      return min.copy();
    }
  }
}

// code by jph
package ch.alpine.tensor.grp;

import ch.alpine.extern.Integers;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Range;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/SymmetricGroup.html">SymmetricGroup</a> */
public enum SymmetricGroup {
  ;
  public static PermutationGroup of(int n) {
    Integers.requirePositiveOrZero(n);
    return n < 2 //
        ? PermutationGroup.of()
        : PermutationGroup.of( //
            Cycles.of(Tensors.of(Range.of(0, 2))), //
            Cycles.of(Tensors.of(Range.of(0, n))));
  }
}

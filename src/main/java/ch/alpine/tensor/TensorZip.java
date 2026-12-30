// code by jph
package ch.alpine.tensor;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

import ch.alpine.extern.Integers;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/MapThread.html">MapThread</a> */
public enum TensorZip {
  ;
  /** @param combiner
   * @param a
   * @param b
   * @return */
  public static <T> Tensor of(BiFunction<Tensor, T, Tensor> combiner, Tensor a, Iterable<T> b) {
    Iterator<Tensor> ia = a.iterator();
    Iterator<T> ib = b.iterator();
    List<Tensor> list = new ArrayList<>(a.length());
    while (ia.hasNext())
      list.add(combiner.apply(ia.next(), ib.next()));
    if (ib.hasNext())
      throw new Throw();
    return Tensor.wrap(list);
  }

  /** @param combiner
   * @param a
   * @param b
   * @return */
  // TODO function is not used
  public static <T> Tensor of(BiFunction<Tensor, T, Tensor> combiner, List<Tensor> a, Iterable<T> b) {
    Iterator<Tensor> ia = a.iterator();
    Iterator<T> ib = b.iterator();
    List<Tensor> list = new ArrayList<>(a.size());
    while (ia.hasNext())
      list.add(combiner.apply(ia.next(), ib.next()));
    if (ib.hasNext())
      throw new Throw();
    return Tensor.wrap(list);
  }

  /** MapThread[f, List[{a1, a2, a3}, {b1, b2, b3}, ...], 1]
   * gives {f[a1, b1, ...], f[a2, b2, ...], ...}
   * 
   * Implementation consistent with Mathematica.
   * In the special case that list is empty
   * <pre>
   * MapThread[f, {}, 0] == f[]
   * MapThread[f, {}, 1] == {}
   * </pre>
   * 
   * @param function
   * @param list
   * @param level
   * @return */
  public static Tensor of(Function<List<Tensor>, ? extends Tensor> function, List<Tensor> list, int level) {
    if (Integers.requirePositiveOrZero(level) == 0)
      return function.apply(list);
    if (list.stream().map(Tensor::length).distinct().skip(1).findAny().isPresent())
      throw new Throw(list.toArray(Object[]::new));
    return list.isEmpty() //
        ? Tensors.empty()
        : Tensors.vector(index -> of(function, extract(index, list), level - 1), list.getFirst().length());
  }

  // helper function
  private static List<Tensor> extract(int index, List<Tensor> list) {
    return list.stream().map(tensor -> tensor.get(index)).toList();
  }
}

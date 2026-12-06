// code by jph
package ch.alpine.tensor;

import java.util.Iterator;
import java.util.function.BiFunction;
import java.util.function.Function;

import ch.alpine.tensor.ext.Integers;

public enum TensorSum {
  ;
  /** @param combiner
   * @param a
   * @param b
   * @return */
  public static Tensor of(BiFunction<Tensor, Scalar, Tensor> combiner, Tensor a, Tensor b) {
    return with(combiner, Scalar.class::cast, a, b);
  }

  /** @param combiner
   * @param a
   * @param b
   * @return */
  public static Tensor sum(BiFunction<Tensor, Tensor, Tensor> combiner, Tensor a, Tensor b) {
    return with(combiner, t -> t, a, b);
  }

  private static <S> Tensor with( //
      BiFunction<Tensor, S, Tensor> combiner, //
      Function<Tensor, S> rightAdapter, //
      Tensor a, Tensor b) {
    Integers.requireEquals(a.length(), b.length());
    if (a.length() == 0)
      throw new Throw();
    Iterator<Tensor> ia = a.iterator();
    Iterator<Tensor> ib = b.iterator();
    Tensor total = combiner.apply(ia.next(), rightAdapter.apply(ib.next()));
    while (ia.hasNext())
      total = total.add(combiner.apply(ia.next(), rightAdapter.apply(ib.next())));
    return total;
  }
}

// code by jph
package ch.alpine.tensor.red;

import java.util.Iterator;
import java.util.function.BinaryOperator;
import java.util.function.UnaryOperator;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.api.ScalarUnaryOperator;

/** Example use:
 * <pre>
 * vector.stream().reduce(Min::of).get();
 * matrix.set(Min.function(RealScalar.ONE), Tensor.ALL, 2);
 * tensor.map(Min.function(RealScalar.ZERO));
 * </pre>
 * 
 * <p>inspired by
 * <a href="https://reference.wolfram.com/language/ref/Min.html">Min</a> */
public enum Min {
  ;
  /** Min.of({3, 7, 2, 5}) == 2
   * 
   * @param iterable
   * @return */
  public static <T> T of(Iterable<T> iterable) {
    Iterator<T> iterator = iterable.iterator();
    T value = iterator.next();
    while (iterator.hasNext())
      value = of(value, iterator.next());
    return value;
  }

  /** function is a {@link BinaryOperator} that can be used in reduce()
   * 
   * Symmetry shall be guaranteed
   * <pre>
   * Min[a, b] == Min[b, a]
   * </pre>
   * 
   * @param a
   * @param b
   * @return the smaller one among a and b
   * @throws Exception if a cannot be compared to b */
  public static <T> T of(T a, T b) {
    @SuppressWarnings("unchecked")
    Comparable<T> comparable = (Comparable<T>) a;
    return comparable.compareTo(b) < 0 ? a : b;
  }

  /** @param a
   * @param b
   * @return the smaller one among a and b */
  public static <T extends Comparable<? super T>> T of(T a, T b) {
    return a.compareTo(b) < 0 ? a : b;
  }

  /** @param a
   * @return function that maps input to the smaller one of input and a */
  public static ScalarUnaryOperator function(Scalar a) {
    return b -> of(a, b);
  }

  /** @param a
   * @return function that maps input to the smaller one of input and a */
  public static <T> UnaryOperator<T> function(T a) {
    return b -> of(a, b);
  }
}

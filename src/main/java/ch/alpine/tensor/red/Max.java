// code by jph
package ch.alpine.tensor.red;

import java.util.Iterator;
import java.util.function.BinaryOperator;
import java.util.function.UnaryOperator;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.api.ScalarUnaryOperator;

/** Example use:
 * <pre>
 * vector.stream().reduce(Max::of).get();
 * matrix.set(Max.function(RealScalar.ONE), Tensor.ALL, 2);
 * tensor.map(Max.function(RealScalar.ZERO));
 * </pre>
 * 
 * Comparator.naturalOrder()
 * 
 * <p>inspired by
 * <a href="https://reference.wolfram.com/language/ref/Max.html">Max</a> */
public enum Max {
  ;
  /** Max.of({3, 7, 2, 5}) == 7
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
   * Max[a, b] == Max[b, a]
   * </pre>
   * 
   * @param a
   * @param b
   * @return the greater one among a and b
   * @throws Exception if a cannot be compared to b */
  public static <T> T of(T a, T b) {
    @SuppressWarnings("unchecked")
    Comparable<T> comparable = (Comparable<T>) a;
    return comparable.compareTo(b) > 0 ? a : b;
  }

  /** @param a
   * @param b
   * @return the greater one among a and b */
  public static <T extends Comparable<? super T>> T of(T a, T b) {
    return a.compareTo(b) > 0 ? a : b;
  }

  /** @param a
   * @return function that maps input to the greater one among input and a */
  public static ScalarUnaryOperator function(Scalar a) {
    return b -> of(a, b);
  }

  /** @param a
   * @return function that maps input to the greater one among input and a */
  public static <T> UnaryOperator<T> function(T a) {
    return b -> of(a, b);
  }
}

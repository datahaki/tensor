// code by jph
package ch.alpine.tensor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntFunction;

/** TensorMap is equivalent to Mathematica::Map but was given a different name
 * in order not to conflict with {@link Map}.
 * 
 * <p>inspired by
 * <a href="https://reference.wolfram.com/language/ref/Map.html">Map</a> */
public enum TensorMap {
  ;
  /** slash corresponds to Mathematica's
   * <pre>
   * /@
   * </pre>
   * 
   * @param tensor
   *
   * @return {tuo(tensor.get(0)), tuo(tensor.get(1)), ..., tuo(tensor.get(length-1)))} */
  public static Tensor of(Function<Tensor, ? extends Tensor> mapper, Tensor tensor) {
    return collect(mapper, tensor, tensor.length());
  }

  public static <T> Tensor of(Function<T, ? extends Tensor> mapper, Iterable<T> iterable, int length) {
    return collect(mapper, iterable, length);
  }

  public static Tensor vector(Function<Scalar, ? extends Tensor> mapper, Tensor vector) {
    List<Tensor> list = new ArrayList<>(vector.length());
    for (Tensor elem : vector)
      list.add(mapper.apply((Scalar) elem));
    return Tensor.wrap(list);
  }

  public static Tensor of(IntFunction<? extends Tensor> mapper, int[] array) {
    List<Tensor> list = new ArrayList<>(array.length);
    for (int value : array)
      list.add(mapper.apply(value));
    return Tensor.wrap(list);
  }

  public static <T> Tensor of(Function<T, ? extends Tensor> mapper, T[] array) {
    return collect(mapper, Arrays.asList(array), array.length);
  }

  private static <E> Tensor collect(Function<E, ? extends Tensor> mapper, Iterable<E> iterable, int length) {
    List<Tensor> list = new ArrayList<>(length);
    for (E elem : iterable)
      list.add(mapper.apply(elem));
    return Tensor.wrap(list);
  }

  /** applies function to all entries of tensor at given level
   * 
   * <p>function obtains references to entries of tensor.
   * Modifications to the references are reflected in the input tensor!
   * 
   * @param function
   * @param tensor
   * @param level non-negative
   * @return */
  public static Tensor of(Function<Tensor, ? extends Tensor> function, Tensor tensor, int level) {
    return 0 == level //
        ? function.apply(tensor)
        : _of(function, tensor, level);
  }

  // helper function
  private static Tensor _of(Function<Tensor, ? extends Tensor> function, Tensor tensor, int level) {
    return 1 == level //
        ? TensorMap.of(function, tensor)
        : TensorMap.of(entry -> _of(function, entry, level - 1), tensor);
  }

  /** @param collection
   * @return tensor with references to elements from collection.stream() */
  public static Tensor id(Collection<? extends Tensor> collection) {
    return Tensor.of(collection.stream(), collection.size());
  }
}

// code by jph
package ch.alpine.tensor.alg;

import java.util.Arrays;

import ch.alpine.tensor.Tensor;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/ArrayFlatten.html">ArrayFlatten</a>
 * 
 * @see Join */
public enum ArrayFlatten {
  ;
  /** Example:
   * For matrices A, B, C, D with appropriate dimensions
   * <pre>
   * ArrayFlatten[{{A, B}, {C, D}}]
   * </pre>
   * gives the matrix consisting of the blocks
   * <pre>
   * A B
   * C D
   * </pre>
   * 
   * @param tensors
   * @return */
  public static Tensor of(Tensor[][] tensors) {
    int length = Arrays.stream(tensors) //
        .mapToInt(array -> array[0].length()) //
        .reduce(Math::addExact) //
        .orElse(0);
    return Tensor.of(Arrays.stream(tensors) //
        .map(array -> Join.of(1, array)) //
        .flatMap(Tensor::stream), length);
  }
}

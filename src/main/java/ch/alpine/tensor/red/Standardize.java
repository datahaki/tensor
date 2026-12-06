// code by jph
package ch.alpine.tensor.red;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/Standardize.html">Standardize</a> */
public enum Standardize {
  ;
  /** @param vector
   * @return result with Mean[result] == 0 and Variance[result] == 1
   * @throws Exception if input does not have sufficient elements, or is not a vector */
  public static Tensor ofVector(Tensor vector) {
    return TensorMap.of(Mean.of(vector).negate()::add, vector) //
        .divide(StandardDeviation.ofVector(vector)); // StandardDeviation subtracts the mean internally
  }
}

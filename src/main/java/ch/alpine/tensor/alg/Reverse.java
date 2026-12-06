// code by jph
package ch.alpine.tensor.alg;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.chq.ScalarQ;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/Reverse.html">Reverse</a>
 * 
 * @see Transpose
 * @see Rotate
 * @see RotateRight */
public enum Reverse {
  ;
  /** Reverse[{a, b, c}] == {c, b, a}
   * 
   * Implementation consistent with Mathematica:
   * Reverse of a scalar is not defined
   * Reverse[ 3.14 ] throws an exception
   * 
   * @param tensor
   * @return tensor with entries on first level reversed
   * @throws Exception if tensor is a scalar */
  public static Tensor of(Tensor tensor) {
    ScalarQ.thenThrow(tensor);
    int last = tensor.length() - 1;
    return Tensors.vector(index -> tensor.get(last - index), tensor.length());
  }

  /** @param tensor
   * @return tensor with entries on all levels reversed */
  public static Tensor all(Tensor tensor) {
    return tensor instanceof Scalar //
        ? tensor
        : of(TensorMap.of(Reverse::all, tensor));
  }
}

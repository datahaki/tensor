// code by jph
package ch.alpine.tensor.alg;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.api.TensorBinaryOperator;
import ch.alpine.tensor.chq.ScalarQ;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/FoldList.html">FoldList</a> */
public enum FoldList {
  ;
  /** consistent with Mathematica
   * 
   * <pre>
   * FoldList[f, {a, b, c, ...}] gives {a, f[a, b], f[f[a, b], c], ...}
   * </pre>
   * 
   * used in {@link Accumulate}
   * 
   * @param binaryOperator
   * @param tensor must not be a {@link Scalar}
   * @return see description above */
  public static Tensor of(TensorBinaryOperator binaryOperator, Tensor tensor) {
    List<Tensor> list = new ArrayList<>(tensor.length());
    Iterator<Tensor> iterator = tensor.iterator();
    if (iterator.hasNext()) {
      Tensor x = iterator.next();
      list.add(x.copy());
      while (iterator.hasNext())
        list.add(x = binaryOperator.apply(x, iterator.next()));
    }
    return Tensor.wrap(list);
  }

  /** consistent with Mathematica
   * 
   * <pre>
   * FoldList[f, x, {a, b, ...}] gives {x, f[x, a], f[f[x, a], b], ...}
   * </pre>
   * 
   * used in DubinsGenerator
   * 
   * @param binaryOperator
   * @param x
   * @param tensor
   * @return */
  public static Tensor of(TensorBinaryOperator binaryOperator, Tensor x, Tensor tensor) {
    ScalarQ.thenThrow(tensor);
    List<Tensor> list = new ArrayList<>(tensor.length());
    list.add(x.copy());
    for (Tensor y : tensor)
      list.add(x = binaryOperator.apply(x, y));
    return Tensor.wrap(list);
  }

  /** in this variant, the single x is not included in the output
   * 
   * <pre>
   * FoldList[f, x, {a, b, ...}] gives {f[x, a], f[f[x, a], b], ...}
   * </pre>
   * 
   * used in GRULayer
   * 
   * @param binaryOperator
   * @param x
   * @param tensor
   * @return list of pairwise reductions */
  public static Tensor digest(TensorBinaryOperator binaryOperator, Tensor x, Tensor tensor) {
    List<Tensor> list = new ArrayList<>(tensor.length());
    for (Tensor y : tensor)
      list.add(x = binaryOperator.apply(x, y));
    return Tensor.wrap(list);
  }
}

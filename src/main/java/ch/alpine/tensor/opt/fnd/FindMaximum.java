// code by jph
package ch.alpine.tensor.opt.fnd;

import ch.alpine.tensor.api.ScalarUnaryOperator;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/FindMaximum.html">FindMaximum</a> */
public class FindMaximum extends FindBase {
  public static FindMaximum of(ScalarUnaryOperator function) {
    return new FindMaximum(function);
  }
  // ---

  private FindMaximum(ScalarUnaryOperator function) {
    super(function, true);
  }
}

// code by jph
package ch.alpine.tensor.opt.fnd;

import ch.alpine.tensor.api.ScalarUnaryOperator;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/FindMinimum.html">FindMinimum</a> */
public class FindMinimum extends FindBase {
  public static FindMinimum of(ScalarUnaryOperator function) {
    return new FindMinimum(function);
  }
  // ---

  private FindMinimum(ScalarUnaryOperator function) {
    super(function, false);
  }
}

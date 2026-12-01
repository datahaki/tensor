// code by jph
package ch.alpine.tensor.itp;

import java.io.Serializable;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Dimensions;
import ch.alpine.tensor.alg.Drop;
import ch.alpine.tensor.alg.Range;
import ch.alpine.tensor.alg.Transpose;
import ch.alpine.tensor.api.ScalarTensorFunction;
import ch.alpine.tensor.mat.IdentityMatrix;
import ch.alpine.tensor.mat.re.LinearSolve;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clips;

/** BSplineInterpolation defines a parametric curve that interpolates
 * the given control points at integer values.
 * 
 * <p>The input to {@link #get(Tensor)} is required to be non-empty. */
public class BSplineInterpolation extends AbstractInterpolation implements Serializable {
  /** @param degree of b-spline basis functions: 1 for linear, 2 for quadratic, etc.
   * @param control points with at least one element
   * @return */
  public static Interpolation of(int degree, Tensor control) {
    return new BSplineInterpolation(degree, control);
  }

  /** @param degree of b-spline basis functions: 1 for linear, 2 for quadratic, etc.
   * @param n number of control points
   * @return n x n matrix */
  public static Tensor matrix(int degree, int n) {
    Tensor domain = Range.of(0, n);
    return Transpose.of(Tensor.of(IdentityMatrix.stream(n) //
        .map(unit -> domain.maps(BSplineFunctionString.of(degree, unit)))));
  }

  /** @param degree
   * @param control
   * @return control points that define a limit that interpolates the points in the given tensor */
  public static Tensor solve(int degree, Tensor control) {
    return LinearSolve.of(matrix(degree, control.length()), control);
  }

  // ---
  private final int degree;
  private final ScalarTensorFunction scalarTensorFunction;
  private CoordinateBoundingBox cbb;

  private BSplineInterpolation(int degree, Tensor control) {
    this.degree = degree;
    scalarTensorFunction = BSplineFunctionString.of(degree, solve(degree, control));
    cbb = CoordinateBoundingBox.of(Dimensions.of(control).stream() //
        .map(i -> i - 1) //
        .map(Clips::positive));
  }

  @Override // from Interpolation
  public Tensor get(Tensor index) {
    Tensor interp = at(index.Get(0));
    // TODO IMPL SERIOUS can be improved by truncating data to a neighborhood
    return index.length() == 1 //
        ? interp
        : of(degree, interp).get(Drop.HEAD.of(index, 1));
  }

  @Override // from Interpolation
  public Tensor at(Scalar index) {
    return scalarTensorFunction.apply(index);
  }

  @Override
  public CoordinateBoundingBox domain() {
    return cbb;
  }
}

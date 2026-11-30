// code by jph
package ch.alpine.tensor.img;

import java.io.Serializable;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import ch.alpine.tensor.Rational;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Slash;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Unprotect;
import ch.alpine.tensor.alg.ConstantArray;
import ch.alpine.tensor.alg.Flatten;
import ch.alpine.tensor.alg.TensorRank;
import ch.alpine.tensor.alg.Transpose;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.api.TensorUnaryOperator;
import ch.alpine.tensor.itp.LinearInterpolation;
import ch.alpine.tensor.red.MinMax;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.ply.TripleReduceExtrapolation;

public record MatrixGradient(Tensor dx, Tensor dy) implements Serializable {
  private static final TensorUnaryOperator INSTANCE = new TripleReduceExtrapolation() {
    @Override
    protected Tensor reduce(Tensor p, Tensor q, Tensor r) {
      return r.subtract(p).multiply(Rational.HALF);
    }

    @Override
    protected Tensor petite(Tensor matrix) {
      // function invoked if matrix has length 0, 1, or 2
      return matrix.length() == 2 //
          ? ConstantArray.of(matrix.get(1).subtract(matrix.get(0)), 2)
          : matrix.maps(Scalar::zero);
    }
  };

  /** @param matrix
   * @return dx differences */
  public static MatrixGradient of(Tensor matrix) {
    return new MatrixGradient(INSTANCE.apply(matrix), Slash.of(matrix, INSTANCE));
  }

  private int[] sigma() {
    int rank = TensorRank.of(dx) + 1;
    return IntStream.range(0, rank).map(i -> (i + rank - 1) % rank).toArray();
  }

  public Tensor array() {
    return Transpose.of(Unprotect.byRef(dx, dy), sigma());
  }

  public Tensor cross() {
    return Transpose.of(Unprotect.byRef(dy.negate(), dx), sigma());
  }

  public Tensor Get(int i, int j) {
    return Unprotect.byRef(dx.Get(i, j), dy.Get(i, j));
  }

  public Tensor Cross(int i, int j) {
    return Unprotect.byRef(dy.Get(i, j).negate(), dx.Get(i, j));
  }

  public MatrixGradient rescale(Scalar h0, Scalar h1) {
    return new MatrixGradient(dx.multiply(h0), dy.multiply(h1));
  }

  public Clip range() {
    return Stream.concat(Flatten.scalars(dx), Flatten.scalars(dy)).collect(MinMax.toClip());
  }

  public MatrixGradient rescale() {
    Clip clip = Clips.symmetrize(range());
    ScalarUnaryOperator suo = clip::rescale;
    ScalarUnaryOperator fin = suo.andThen(LinearInterpolation.of(Clips.absoluteOne()));
    return new MatrixGradient(dx.maps(fin), dy.maps(fin));
  }
}

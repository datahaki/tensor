// code by jph
package ch.alpine.tensor.mat.gr;

import java.io.Serializable;
import java.util.Objects;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.alg.Transpose;
import ch.alpine.tensor.ext.Int;
import ch.alpine.tensor.ext.PackageTestAccess;
import ch.alpine.tensor.io.MathematicaFormat;
import ch.alpine.tensor.mat.UpperEvaluation;
import ch.alpine.tensor.red.Diagonal;
import ch.alpine.tensor.sca.Conjugate;
import ch.alpine.tensor.sca.pow.Sqrt;

/** base for a class that implements the {@link InfluenceMatrix} interface
 * 
 * the square influece matrix is is computed lazily and is triggered only
 * when either {@link #matrix} or {@link #residualMaker()} are invoked.
 * Another exception is, if the design matrix is close to being square.
 * 
 * {@link #leverages()} are obtained by dotting each rows of the design matrix
 * with the corresponding column in the pseudoinverse design^+. */
class InfluenceMatrixImpl implements InfluenceMatrix, Serializable {
  private final Tensor design;
  private final Tensor d_pinv;
  private final boolean dotMatrix;
  private volatile Tensor matrix = null;

  public InfluenceMatrixImpl(Tensor design, Tensor d_pinv) {
    this.design = design;
    this.d_pinv = d_pinv;
    dotMatrix = design.length() < 2 * d_pinv.length();
  }

  @Override // from InfluenceMatrix
  public Tensor matrix() {
    Tensor result = matrix;
    if (Objects.isNull(result))
      synchronized (this) {
        result = matrix;
        if (Objects.isNull(result))
          result = matrix = UpperEvaluation.of( //
              design, Transpose.of(d_pinv), (p, q) -> (Scalar) p.dot(q), Conjugate.FUNCTION);
      }
    return result;
  }

  @Override // from InfluenceMatrix
  public Tensor image(Tensor vector) {
    return dotMatrix() //
        ? vector.dot(matrix())
        : vector.dot(design).dot(d_pinv);
  }

  @Override // from InfluenceMatrix
  public Tensor leverages() {
    Tensor cached = matrix;
    if (Objects.nonNull(cached))
      return Diagonal.of(cached);
    // compute diagonal of dot product: design . d_pinv
    Int i = new Int();
    return TensorMap.of(row -> row.dot(d_pinv.get(Tensor.ALL, i.getAndIncrement())), design);
  }

  @Override // from InfluenceMatrix
  public Tensor leverages_sqrt() {
    return leverages().maps(Sqrt.FUNCTION);
  }

  @Override // from InfluenceMatrix
  public Tensor kernel(Tensor vector) {
    return vector.subtract(image(vector));
  }

  @Override // from Object
  public String toString() {
    return MathematicaFormat.concise("InfluenceMatrix", design);
  }

  /** @return whether image(vector) is computed as the product vector . design . d_pinv,
   * or vector . matrix() in order to maximize efficiency */
  @PackageTestAccess
  boolean dotMatrix() {
    return dotMatrix;
  }
}

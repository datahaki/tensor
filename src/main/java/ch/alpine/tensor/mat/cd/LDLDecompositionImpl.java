// code by jph
// adapted from wikipedia - Cholesky decomposition
package ch.alpine.tensor.mat.cd;

import java.io.Serializable;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Unprotect;
import ch.alpine.tensor.alg.Array;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.ext.Integers;
import ch.alpine.tensor.io.MathematicaFormat;
import ch.alpine.tensor.mat.IdentityMatrix;
import ch.alpine.tensor.qty.LenientAdd;
import ch.alpine.tensor.sca.Chop;
import ch.alpine.tensor.sca.Conjugate;
import ch.alpine.tensor.sca.Sign;

class LDLDecompositionImpl implements LDLDecomposition, Serializable {
  private final Chop chop;
  private final Tensor l;
  private final Tensor d;

  /** @param matrix hermitian and positive semi-definite matrix
   * @param chop for checking symmetry and pivot non-zero tolerance
   * @throws Exception if given matrix is not hermitian */
  public LDLDecompositionImpl(Tensor matrix, Chop chop) {
    this(matrix, chop, RealScalar.ZERO);
  }

  /** @param matrix hermitian and positive semi-definite matrix
   * @param chop for checking symmetry and pivot non-zero tolerance
   * @param relJitter non-negative dimensionless factor scaling each diagonal entry:
   * M_ii -> M_ii + relJitter * M_ii
   * @throws Exception if given matrix is not hermitian or relJitter is negative */
  public LDLDecompositionImpl(Tensor matrix, Chop chop, Scalar relJitter) {
    this.chop = chop;
    int n = Integers.requirePositive(matrix.length());
    Sign.requirePositiveOrZero(relJitter);
    l = IdentityMatrix.of(matrix);
    d = Array.same(matrix.Get(0, 0).one().zero(), n);
    ScalarUnaryOperator conjugate = Conjugate.FUNCTION;
    for (int i = 0; i < n; ++i) {
      for (int j = 0; j < i; ++j) {
        Scalar mij = matrix.Get(i, j);
        chop.requireClose(conjugate.apply(mij), matrix.Get(j, i));
        for (int k = 0; k < j; ++k)
          mij = mij.subtract(l.Get(i, k).multiply(d.Get(k)).multiply(conjugate.apply(l.Get(j, k))));
        if (!chop.isZero(mij))
          l.set(mij.divide(chop.requireNonZero(d.Get(j))), i, j);
      }
      Scalar mii = matrix.Get(i, i);
      if (Scalars.nonZero(relJitter))
        mii = Scalars.isZero(mii) ? mii.one().multiply(relJitter) : mii.add(mii.multiply(relJitter));
      for (int k = 0; k < i; ++k) {
        Scalar lik = l.Get(i, k);
        mii = mii.subtract(lik.multiply(d.Get(k)).multiply(conjugate.apply(lik)));
      }
      d.set(chop.apply(mii), i);
    }
  }

  @Override // from LDLDecomposition
  public Tensor getL() {
    return l;
  }

  @Override // from LDLDecomposition
  public Tensor diagonal() {
    return d;
  }

  @Override // from LDLDecomposition
  public Scalar det() {
    return d.stream().map(Scalar.class::cast).reduce(Scalar::multiply).orElseThrow();
  }

  @Override // from LDLDecomposition
  public Tensor solve(Tensor b) {
    d.stream().map(Scalar.class::cast).forEach(chop::requireNonZero);
    int n = Integers.requireEquals(l.length(), b.length());
    Tensor[] x = b.stream().toArray(Tensor[]::new);
    ScalarUnaryOperator conjugate = Conjugate.FUNCTION;
    for (int i = 0; i < n; ++i)
      for (int k = i - 1; 0 <= k; --k)
        x[i] = LenientAdd.of(x[i], x[k].multiply(l.Get(i, k)).negate());
    for (int i = 0; i < n; ++i)
      x[i] = x[i].divide(d.Get(i));
    for (int i = n - 1; 0 <= i; --i)
      for (int k = i + 1; k < n; ++k)
        x[i] = LenientAdd.of(x[i], x[k].multiply(conjugate.apply(l.Get(k, i))).negate());
    return Unprotect.byRef(x);
  }

  @Override // from Object
  public String toString() {
    return MathematicaFormat.concise("LDLDecomposition", diagonal(), getL());
  }
}

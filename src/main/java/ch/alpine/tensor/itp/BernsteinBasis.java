// code by jph
package ch.alpine.tensor.itp;

import ch.alpine.extern.Integers;
import ch.alpine.extern.PackageTestAccess;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Reverse;
import ch.alpine.tensor.pdf.d.BinomialDistribution;
import ch.alpine.tensor.sca.pow.Power;

/** evaluation of Bernstein basis is used in binomial distribution and Bezier curves
 * 
 * <p>the implementation makes use of the relation
 * ((1 - k + n) p) / (k - k p) == ((1 - k + n)/k) * (p/(1 - p))
 * 
 * <p>inspired by
 * <a href="https://reference.wolfram.com/language/ref/BernsteinBasis.html">BernsteinBasis</a>
 * 
 * @see BinomialDistribution */
public enum BernsteinBasis {
  ;
  /** @param n degree of polynomials, non-negative
   * @param p typically in the unit interval [0, 1] but the evaluation is not
   * restricted to any range
   * @return vector of length n + 1
   * @throws Exception if n is negative
   * @throws Exception if p is not an instance of {@link RealScalar} */
  public static Tensor of(int n, Scalar p) {
    Integers.requirePositiveOrZero(n);
    Scalar _1_p = p.one().subtract(p);
    return Scalars.lessEquals(p, _1_p) //
        ? vector(n, p, _1_p)
        : Reverse.of(vector(n, _1_p, p));
  }

  @PackageTestAccess
  static Tensor vector(int n, Scalar p, Scalar _1_p) {
    Tensor list = Tensors.reserve(n + 1);
    Scalar prev = Power.of(_1_p, n);
    list.append(prev);
    Scalar pratio = p.divide(_1_p);
    for (int k = 1; k <= n; ++k)
      list.append(prev = prev.multiply(Rational.of(n - k + 1, k).multiply(pratio)));
    return list;
  }
}

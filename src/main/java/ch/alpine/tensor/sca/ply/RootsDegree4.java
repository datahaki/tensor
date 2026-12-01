// code by gemini
package ch.alpine.tensor.sca.ply;

import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.sca.Abs;
import ch.alpine.tensor.sca.Chop;
import ch.alpine.tensor.sca.Im;
import ch.alpine.tensor.sca.Re;
import ch.alpine.tensor.sca.pow.Sqrt;

class RootsDegree4 {
  private static final Scalar _1_4 = Rational.of(1, 4);
  private static final Scalar _3_4 = Rational.of(3, 4);
  private static final Scalar _3_2 = Rational.of(3, 2);
  private static final Scalar _2 = RealScalar.of(2);
  private static final Scalar _4 = RealScalar.of(4);
  private static final Scalar N1_2 = Rational.of(-1, 2);
  // ---
  private final Scalar r;
  private final Scalar q;
  private final Scalar p;
  private final Scalar a;
  private final Scalar shift;

  public RootsDegree4(Tensor _coeffs) {
    Scalar _e = _coeffs.Get(0);
    Scalar _d = _coeffs.Get(1);
    Scalar _c = _coeffs.Get(2);
    Scalar _b = _coeffs.Get(3);
    Scalar _a = _coeffs.Get(4);
    shift = _b.divide(_a).multiply(_1_4).negate();
    Scalar bs = _b.multiply(shift);
    p = _c.add(bs.multiply(_3_2));
    q = _d.add(_c.add(bs).multiply(shift).multiply(_2));
    r = _e.add(shift.multiply(_d.add(shift.multiply(_c.add(bs.multiply(_3_4))))));
    a = _a;
  }

  private static Scalar normalizeRoot(Scalar root) {
    return Chop._13.isZero(Im.FUNCTION.apply(root)) //
        ? Re.FUNCTION.apply(root)
        : root;
  }

  Tensor roots() {
    return _roots().maps(shift::add).maps(RootsDegree4::normalizeRoot);
  }

  /** @return vector of length 4 */
  private Tensor _roots() {
    Scalar pn = p.divide(a);
    Scalar qn = q.divide(a);
    Scalar rn = r.divide(a);
    if (Chop._13.isZero(qn)) {
      Scalar[] z = solveQuadratic(pn, rn);
      Scalar s0 = Sqrt.FUNCTION.apply(z[0]);
      Scalar s1 = Sqrt.FUNCTION.apply(z[1]);
      return Tensors.of(s0, s0.negate(), s1, s1.negate());
    }
    Scalar qn2_4 = qn.multiply(qn).multiply(_1_4);
    Tensor resolvent = Tensors.of( //
        pn.multiply(rn).subtract(qn2_4), //
        rn.multiply(_2).negate(), //
        pn.negate(), //
        _2);
    Scalar u = bestResolventRoot(new RootsDegree3(resolvent).roots(), pn);
    Scalar v = Sqrt.FUNCTION.apply(_2.multiply(u).subtract(pn));
    Scalar w = qn.multiply(N1_2).divide(v);
    Scalar[] f1 = solveQuadratic(v, u.add(w));
    Scalar[] f2 = solveQuadratic(v.negate(), u.subtract(w));
    return Tensors.of(f1[0], f1[1], f2[0], f2[1]);
  }

  private static Scalar bestResolventRoot(Tensor uRoots, Scalar pn) {
    Scalar best = uRoots.Get(0);
    Scalar bestMag = Abs.between(_2.multiply(best), pn);
    for (int i = 1; i < uRoots.length(); i++) {
      Scalar cand = uRoots.Get(i);
      Scalar mag = Abs.between(_2.multiply(cand), pn);
      if (Scalars.lessThan(bestMag, mag)) {
        best = cand;
        bestMag = mag;
      }
    }
    return best;
  }

  private static Scalar[] solveQuadratic(Scalar b1, Scalar c1) {
    Scalar disc = Sqrt.FUNCTION.apply(b1.multiply(b1).subtract(_4.multiply(c1))).multiply(Rational.HALF);
    Scalar halfB = b1.multiply(N1_2);
    return new Scalar[] { halfB.add(disc), halfB.subtract(disc) };
  }
}

// code by jph
package ch.alpine.tensor.sca.pow;

import ch.alpine.tensor.Complex;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.ext.PackageTestAccess;
import ch.alpine.tensor.sca.Sign;

/** <pre>
 * Sqrt[NaN] == NaN
 * </pre>
 * 
 * inspired by
 * <a href="https://reference.wolfram.com/language/ref/Sqrt.html">Sqrt</a> */
public enum Sqrt implements ScalarUnaryOperator {
  FUNCTION;

  @Override
  public Scalar apply(Scalar scalar) {
    if (scalar instanceof SqrtInterface sqrtInterface)
      return sqrtInterface.sqrt();
    if (scalar instanceof RealScalar)
      return Sign.isPositiveOrZero(scalar) //
          ? series(scalar)
          : Complex.of(scalar.zero(), series(scalar.negate()));
    return series(scalar);
  }

  /** computation of square-root using Newton iteration
   * 
   * @param scalar
   * @return root of given scalar */
  // implementation inspired by Luciano Culacciatti
  // http://www.codeproject.com/Tips/257031/Implementing-SqrtRoot-in-BigDecimal
  // TODO could be improved, ask gemini: Binomial Series expansion
  // @PackageTestAccess
  // static Scalar series(Scalar scalar) {
  // if (Scalars.isZero(scalar))
  // return scalar;
  // Scalar xn0 = scalar.zero();
  // Scalar xn1 = scalar.one();
  // while (true) {
  // Scalar xn2 = xn1.subtract(xn1.multiply(xn1).subtract(scalar).divide(xn1.add(xn1)));
  // if (xn0.equals(xn2) || xn1.equals(xn2))
  // return xn2;
  // xn0 = xn1;
  // xn1 = xn2;
  // }
  // }
  /** Computes square root using Newton iteration seeded from a first-order binomial approximation. */
  @PackageTestAccess
  static Scalar series(Scalar scalar) {
    if (Scalars.isZero(scalar))
      return scalar;
    Scalar one = scalar.one();
    Scalar two = one.add(one);
    Scalar prev = scalar.add(one).divide(two);
    Scalar older = scalar.zero();
    while (true) {
      Scalar current = prev.add(scalar.divide(prev)).divide(two);
      if (older.equals(current) || prev.equals(current))
        return current;
      older = prev;
      prev = current;
    }
  }
  // /** Computes square root using range reduction into [1, 4), a piecewise seed, and Newton iteration. */
  // @PackageTestAccess
  // static Scalar series(Scalar scalar) {
  // if (Scalars.isZero(scalar))
  // return scalar;
  // Scalar one = scalar.one();
  // Scalar two = one.add(one);
  // Scalar four = two.multiply(two);
  // Scalar reduced = scalar;
  // int shifts = 0;
  // if (scalar instanceof RealScalar) {
  // while (!Scalars.lessThan(reduced, four)) {
  // reduced = reduced.divide(four);
  // ++shifts;
  // }
  // while (Scalars.lessThan(reduced, one)) {
  // reduced = reduced.multiply(four);
  // --shifts;
  // }
  // }
  // Scalar prev = initialSeed(reduced, one, two);
  // Scalar older = reduced.zero();
  // while (true) {
  // Scalar current = prev.add(reduced.divide(prev)).divide(two);
  // if (older.equals(current) || prev.equals(current))
  // return rescale(current, two, shifts);
  // older = prev;
  // prev = current;
  // }
  // }
  //
  // private static Scalar initialSeed(Scalar reduced, Scalar one, Scalar two) {
  // Scalar three = two.add(one);
  // if (reduced instanceof RealScalar && Scalars.lessThan(reduced, two))
  // return two.multiply(reduced).add(three).divide(three.add(two));
  // return reduced.add(two).divide(three);
  // }
  //
  // private static Scalar rescale(Scalar root, Scalar base, int shifts) {
  // if (shifts == 0)
  // return root;
  // int exp = Math.abs(shifts);
  // Scalar factor = root.one();
  // Scalar power = base;
  // while (exp > 0) {
  // if ((exp & 1) != 0)
  // factor = factor.multiply(power);
  // exp >>>= 1;
  // if (exp > 0)
  // power = power.multiply(power);
  // }
  // return shifts > 0 ? root.multiply(factor) : root.divide(factor);
  // }
}

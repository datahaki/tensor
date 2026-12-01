// code by jph
package ch.alpine.tensor.sca.ply;

import java.util.Arrays;
import java.util.Comparator;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Last;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.sca.Im;
import ch.alpine.tensor.sca.Re;

/** Not entirely consistent with Mathematica for the case
 * Mathematica::Roots[a == 0, x] == false
 * Tensor::Roots[a == 0, x] == {}
 * 
 * <p>inspired by
 * <a href="https://reference.wolfram.com/language/ref/Roots.html">Roots</a>
 * 
 * @see Polynomial */
// TODO can be enhanced since one could check for exact rational solutions
public enum Roots {
  ;
  /** these work for polynomials with coefficients of type Quantity */
  private static final RootsBounds[] QUANTITY_ROOTS_BOUNDS = { //
      RootsBounds.KOJIMA, //
      RootsBounds.LAGRANGE2, //
      RootsBounds.FUJIWARA };

  /** attempts to find all roots of a polynomial
   * 
   * <pre>
   * Roots.of(coeffs).map(Polynomial.of(coeffs)) == {0, 0, ...}
   * </pre>
   * 
   * @param coeffs of polynomial, for instance {a, b, c, d} represents
   * cubic polynomial a + b*x + c*x^2 + d*x^3
   * @return roots of polynomial as vector with length of that of coeffs minus one.
   * if the roots do not have imaginary part, the roots vector is sorted.
   * @throws Exception given coeffs vector is empty
   * @throws Exception if roots cannot be determined */
  public static Tensor of(Tensor coeffs) {
    Tensor roots = unsorted(coeffs);
    try {
      return Tensor.of(roots.stream() //
          .map(Scalar.class::cast) //
          .sorted(ComplexComparator.INSTANCE));
    } catch (Exception exception) {
      // in the case of quaternions
    }
    return roots;
  }

  /** @param coeffs vector of length at least 2, coefficients of polynomial,
   * for instance {a, b, c, d} represents the cubic polynomial a + b*x + c*x^2 + d*x^3
   * @return upper bound on absolute value of any root of given polynomial
   * @throws Exception if coeffs has not length at least 2 */
  public static Scalar bound(Tensor coeffs) {
    Polynomial polynomial = Polynomial.of(coeffs);
    Scalar zero = polynomial.getZeroDomain();
    return Arrays.stream(zero instanceof Quantity //
        ? QUANTITY_ROOTS_BOUNDS
        : RootsBounds.values()) //
        .map(rootsBounds -> rootsBounds.of(coeffs)) //
        .min(Scalars::compare) //
        .orElseThrow();
  }

  /** @param coeffs of polynomial
   * @return roots of polynomial as vector with length of that of coeffs minus one */
  private static Tensor unsorted(Tensor coeffs) {
    while (Scalars.isZero(Last.of(coeffs)))
      coeffs = coeffs.extract(0, coeffs.length() - 1);
    int degree = coeffs.length() - 1;
    switch (degree) {
    case 0:
      return Tensors.empty();
    case 1: // a + b ** x == 0
      return RootsExplicit.DEGREE_1.apply(coeffs);
    default:
    }
    if (Scalars.isZero(coeffs.Get(0))) {
      Tensor roots = unsorted(coeffs.extract(1, coeffs.length()));
      return roots.append(roots.Get(0).zero());
    }
    return switch (degree) {
    case 2 -> RootsExplicit.DEGREE_2.apply(coeffs);
    case 3 -> RootsExplicit.DEGREE_3.apply(coeffs);
    case 4 -> RootsExplicit.DEGREE_4.apply(coeffs);
    default -> AberthEhrlich.of(Polynomial.of(coeffs));
    };
  }

  enum ComplexComparator implements Comparator<Scalar> {
    INSTANCE;

    @Override // from Comparator
    public int compare(Scalar scalar1, Scalar scalar2) {
      int cmp = Scalars.compare(Re.FUNCTION.apply(scalar1), Re.FUNCTION.apply(scalar2));
      return cmp == 0 //
          ? Scalars.compare(Im.FUNCTION.apply(scalar1), Im.FUNCTION.apply(scalar2))
          : cmp;
    }
  }
}

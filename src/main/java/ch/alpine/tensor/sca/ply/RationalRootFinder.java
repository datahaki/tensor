// code by gemini
// adapted by jph
package ch.alpine.tensor.sca.ply;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Flatten;
import ch.alpine.tensor.alg.Reverse;
import ch.alpine.tensor.num.LCM;

class RationalRootFinder {
  private record DivisionOutcome(List<Scalar> quotient, boolean exactRoot) {
  }

  public static Map<Scalar, Integer> of(Polynomial polynomial) {
    Tensor coeffs = Reverse.of(polynomial.coeffs());
    Scalar gcd = coeffs.stream() //
        .map(Rational.class::cast) //
        .map(Rational::denominator) //
        .map(RealScalar::of) //
        .reduce(LCM::of).orElseThrow();
    Tensor whole = coeffs.multiply(gcd);
    List<BigInteger> list = Flatten.scalars(whole).map(Scalars::bigIntegerValueExact).toList();
    return findRationalRoots(list);
  }

  public static Map<Scalar, Integer> findRationalRoots(List<BigInteger> coeffs) {
    int end = coeffs.size();
    while (end > 0 && coeffs.get(end - 1).signum() == 0) {
      end--;
    }
    if (end == 0 || coeffs.get(0).signum() == 0) {
      return Map.of();
    }
    List<Scalar> current = new ArrayList<>(end);
    for (int i = 0; i < end; i++) {
      current.add(RealScalar.of(coeffs.get(i)));
    }
    Map<Scalar, Integer> multiplicities = new TreeMap<>();
    int zeroCount = coeffs.size() - end;
    if (zeroCount > 0) {
      multiplicities.put(RealScalar.ZERO, zeroCount);
    }
    List<BigInteger> pDivisors = positiveDivisors(coeffs.get(end - 1).abs());
    List<BigInteger> qDivisors = positiveDivisors(coeffs.get(0).abs());
    for (BigInteger p : pDivisors) {
      for (BigInteger q : qDivisors) {
        if (!p.gcd(q).equals(BigInteger.ONE) || current.size() <= 1) {
          continue;
        }
        current = deflateRoot(current, Rational.of(p, q), multiplicities);
        if (current.size() > 1) {
          current = deflateRoot(current, Rational.of(p.negate(), q), multiplicities);
        }
      }
    }
    Map<Scalar, Integer> result = new HashMap<>();
    multiplicities.forEach((root, mult) -> result.put(root, mult));
    return result;
  }

  private static List<Scalar> deflateRoot(List<Scalar> poly, Scalar candidate, Map<Scalar, Integer> multiplicities) {
    List<Scalar> current = poly;
    int mult = 0;
    while (current.size() > 1) {
      DivisionOutcome outcome = syntheticStep(current, candidate);
      if (!outcome.exactRoot()) {
        break;
      }
      current = outcome.quotient();
      mult++;
    }
    if (mult > 0) {
      multiplicities.put(candidate, mult);
    }
    return current;
  }

  private static DivisionOutcome syntheticStep(List<Scalar> poly, Scalar root) {
    int last = poly.size() - 1;
    List<Scalar> quotient = new ArrayList<>(last);
    Scalar acc = poly.get(0);
    quotient.add(acc);
    for (int i = 1; i < last; i++) {
      acc = poly.get(i).add(acc.multiply(root));
      quotient.add(acc);
    }
    Scalar remainder = poly.get(last).add(acc.multiply(root));
    return new DivisionOutcome(quotient, Scalars.isZero(remainder));
  }

  private static List<BigInteger> positiveDivisors(BigInteger n) {
    List<BigInteger> small = new ArrayList<>();
    List<BigInteger> large = new ArrayList<>();
    for (BigInteger d = BigInteger.ONE; d.multiply(d).compareTo(n) <= 0; d = d.add(BigInteger.ONE)) {
      BigInteger[] qr = n.divideAndRemainder(d);
      if (qr[1].signum() == 0) {
        small.add(d);
        if (!d.equals(qr[0])) {
          large.add(qr[0]);
        }
      }
    }
    for (int i = large.size() - 1; i >= 0; i--) {
      small.add(large.get(i));
    }
    return small;
  }
}

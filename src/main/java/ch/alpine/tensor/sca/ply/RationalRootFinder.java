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
import ch.alpine.tensor.num.LCM;

public class RationalRootFinder {
  /** @param polynomial
   * @return */
  public static Map<Scalar, Integer> of(Polynomial polynomial) {
    Tensor coeffs = polynomial.coeffs();
    Scalar lcm = coeffs.stream() //
        .map(Rational.class::cast) //
        .map(Rational::denominator) //
        .map(RealScalar::of) //
        .reduce(LCM::of).orElseThrow();
    Tensor whole = coeffs.multiply(lcm);
    List<BigInteger> list = Flatten.scalars(whole) //
        .map(Scalars::bigIntegerValueExact) //
        .toList();
    return of(list);
  }

  private static Map<Scalar, Integer> of(List<BigInteger> coeffs) {
    int end = coeffs.size();
    while (end > 0 && coeffs.get(end - 1).signum() == 0) {
      end--;
    }
    int start = 0;
    while (start < end && coeffs.get(start).signum() == 0) {
      start++;
    }
    if (start >= end) {
      return Map.of();
    }
    List<Scalar> current = new ArrayList<>(end - start);
    for (int i = start; i < end; i++) {
      current.add(RealScalar.of(coeffs.get(i)));
    }
    Map<Scalar, Integer> multiplicities = new TreeMap<>();
    if (start > 0) {
      multiplicities.put(RealScalar.ZERO, start);
    }
    while (current.size() > 1) {
      BigInteger pMax = Scalars.bigIntegerValueExact(current.get(0)).abs();
      BigInteger qMax = Scalars.bigIntegerValueExact(current.get(current.size() - 1)).abs();
      List<BigInteger> pDivisors = positiveDivisors(pMax);
      List<BigInteger> qDivisors = positiveDivisors(qMax);
      boolean deflated = false;
      for (BigInteger p : pDivisors) {
        for (BigInteger q : qDivisors) {
          if (!p.gcd(q).equals(BigInteger.ONE) || current.size() <= 1) {
            continue;
          }
          int sizeBefore = current.size();
          current = deflateRoot(current, Rational.of(p, q), multiplicities);
          if (current.size() > 1) {
            current = deflateRoot(current, Rational.of(p.negate(), q), multiplicities);
          }
          if (current.size() < sizeBefore) {
            deflated = true;
            break;
          }
        }
        if (deflated || current.size() <= 1) {
          break;
        }
      }
      if (!deflated) {
        break;
      }
    }
    return new HashMap<>(multiplicities);
  }

  private record DivisionOutcome(List<Scalar> quotient, boolean exactRoot) {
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
    Scalar acc = poly.get(last);
    List<Scalar> quotient = new ArrayList<>(last);
    quotient.add(acc);
    for (int i = last - 1; i > 0; i--) {
      acc = poly.get(i).add(acc.multiply(root));
      quotient.add(acc);
    }
    Scalar remainder = poly.get(0).add(acc.multiply(root));
    if (!Scalars.isZero(remainder)) {
      return new DivisionOutcome(List.of(), false);
    }
    return new DivisionOutcome(quotient.reversed(), true);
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

// code by gemini
package ch.alpine.tensor.sca.ply;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

class RationalRootFinder {
  public record Rational(BigInteger numerator, BigInteger denominator) implements Comparable<Rational> {
    public static final Rational ZERO = new Rational(BigInteger.ZERO, BigInteger.ONE);

    public Rational {
      if (denominator.signum() == 0) {
        throw new IllegalArgumentException("Denominator cannot be zero");
      }
      if (denominator.signum() < 0) {
        numerator = numerator.negate();
        denominator = denominator.negate();
      }
      if (numerator.signum() == 0) {
        denominator = BigInteger.ONE;
      } else {
        BigInteger gcd = numerator.abs().gcd(denominator);
        numerator = numerator.divide(gcd);
        denominator = denominator.divide(gcd);
      }
    }

    public static Rational of(BigInteger n) {
      return new Rational(n, BigInteger.ONE);
    }

    public Rational add(Rational other) {
      return new Rational(this.numerator.multiply(other.denominator).add(other.numerator.multiply(this.denominator)),
          this.denominator.multiply(other.denominator));
    }

    public Rational multiply(Rational other) {
      return new Rational(this.numerator.multiply(other.numerator), this.denominator.multiply(other.denominator));
    }

    public boolean isZero() {
      return numerator.signum() == 0;
    }

    @Override
    public int compareTo(Rational other) {
      return this.numerator.multiply(other.denominator).compareTo(other.numerator.multiply(this.denominator));
    }
  }

  public record RootMultiplicity(Rational root, int multiplicity) {
  }

  private record DivisionOutcome(List<Rational> quotient, boolean exactRoot) {
  }

  public static List<RootMultiplicity> findRationalRoots(List<BigInteger> coeffs) {
    int end = coeffs.size();
    while (end > 0 && coeffs.get(end - 1).signum() == 0) {
      end--;
    }
    if (end == 0 || coeffs.get(0).signum() == 0) {
      return List.of();
    }
    List<Rational> current = new ArrayList<>(end);
    for (int i = 0; i < end; i++) {
      current.add(Rational.of(coeffs.get(i)));
    }
    TreeMap<Rational, Integer> multiplicities = new TreeMap<>();
    int zeroCount = coeffs.size() - end;
    if (zeroCount > 0) {
      multiplicities.put(Rational.ZERO, zeroCount);
    }
    List<BigInteger> pDivisors = positiveDivisors(coeffs.get(end - 1).abs());
    List<BigInteger> qDivisors = positiveDivisors(coeffs.get(0).abs());
    for (BigInteger p : pDivisors) {
      for (BigInteger q : qDivisors) {
        if (!p.gcd(q).equals(BigInteger.ONE) || current.size() <= 1) {
          continue;
        }
        current = deflateRoot(current, new Rational(p, q), multiplicities);
        if (current.size() > 1) {
          current = deflateRoot(current, new Rational(p.negate(), q), multiplicities);
        }
      }
    }
    List<RootMultiplicity> result = new ArrayList<>(multiplicities.size());
    multiplicities.forEach((root, mult) -> result.add(new RootMultiplicity(root, mult)));
    return result;
  }

  private static List<Rational> deflateRoot(List<Rational> poly, Rational candidate, TreeMap<Rational, Integer> multiplicities) {
    List<Rational> current = poly;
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

  private static DivisionOutcome syntheticStep(List<Rational> poly, Rational root) {
    int last = poly.size() - 1;
    List<Rational> quotient = new ArrayList<>(last);
    Rational acc = poly.get(0);
    quotient.add(acc);
    for (int i = 1; i < last; i++) {
      acc = poly.get(i).add(acc.multiply(root));
      quotient.add(acc);
    }
    Rational remainder = poly.get(last).add(acc.multiply(root));
    return new DivisionOutcome(quotient, remainder.isZero());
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

// code by gemini
package ch.alpine.tensor.pdf.c;

import java.io.Serializable;
import java.util.random.RandomGenerator;

import ch.alpine.tensor.DoubleScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Unprotect;
import ch.alpine.tensor.ext.Integers;
import ch.alpine.tensor.io.MathematicaFormat;
import ch.alpine.tensor.num.Binomial;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.pdf.CentralMomentInterface;
import ch.alpine.tensor.pdf.Distribution;
import ch.alpine.tensor.pdf.KurtosisInterface;
import ch.alpine.tensor.pdf.StandardDeviationInterface;
import ch.alpine.tensor.pdf.UnivariateDistribution;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.qty.QuantityUnit;
import ch.alpine.tensor.qty.Unit;
import ch.alpine.tensor.sca.Abs;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.Sign;
import ch.alpine.tensor.sca.erf.Erfc;
import ch.alpine.tensor.sca.erf.InverseErfc;
import ch.alpine.tensor.sca.exp.Exp;
import ch.alpine.tensor.sca.gam.Factorial2;
import ch.alpine.tensor.sca.pow.Power;
import ch.alpine.tensor.sca.pow.Sqrt;

public class HalfNormalDistribution implements UnivariateDistribution, //
    CentralMomentInterface, KurtosisInterface, StandardDeviationInterface, Serializable {
  private static final Scalar HALF = RealScalar.of(-0.5);
  private static final Scalar SQRT2 = Sqrt.FUNCTION.apply(RealScalar.TWO);
  private static final Scalar SQRT_TWO_OVER_PI = Sqrt.FUNCTION.apply(RealScalar.TWO.divide(Pi.VALUE));
  private static final Scalar VARIANCE_FACTOR = RealScalar.ONE.subtract(RealScalar.TWO.divide(Pi.VALUE));
  private static final Scalar KURTOSIS = computeKurtosis();

  private static Scalar computeKurtosis() {
    Scalar num = RealScalar.of(8).multiply(Pi.VALUE.subtract(RealScalar.of(3)));
    Scalar den = Power.of(Pi.VALUE.subtract(RealScalar.TWO), 2);
    return RealScalar.of(3).add(num.divide(den));
  }

  public static Distribution of(Scalar sigma) {
    return new HalfNormalDistribution(Sign.requirePositive(sigma));
  }

  public static Distribution of(Number sigma) {
    return of(RealScalar.of(sigma));
  }

  // ---
  private final Scalar sigma;

  private HalfNormalDistribution(Scalar sigma) {
    this.sigma = sigma;
  }

  @Override // from UnivariateDistribution
  public Clip support() {
    Unit unit = QuantityUnit.of(sigma);
    return Clips.interval(Quantity.of(0, unit), Quantity.of(DoubleScalar.POSITIVE_INFINITY, unit));
  }

  @Override // from PDF
  public Scalar at(Scalar x) {
    if (Scalars.lessThan(x, sigma.zero()))
      return Unprotect.zero_negateUnit(sigma);
    Scalar z = x.divide(sigma);
    return SQRT_TWO_OVER_PI.multiply(Exp.FUNCTION.apply(z.multiply(z).multiply(HALF))).divide(sigma);
  }

  @Override // from CDF
  public Scalar p_lessThan(Scalar x) {
    if (Scalars.lessEquals(x, sigma.zero()))
      return RealScalar.ZERO;
    return RealScalar.ONE.subtract(Erfc.FUNCTION.apply(x.divide(sigma.multiply(SQRT2))));
  }

  @Override // from CDF
  public Scalar p_lessEquals(Scalar x) {
    return p_lessThan(x);
  }

  @Override // from InverseCDF
  public Scalar quantile(Scalar p) {
    return InverseErfc.FUNCTION.apply(RealScalar.ONE.subtract(p)).multiply(SQRT2).multiply(sigma);
  }

  @Override // from Distribution
  public Scalar randomVariate(RandomGenerator randomGenerator) {
    Scalar variate = StandardNormalDistribution.INSTANCE.randomVariate(randomGenerator);
    return sigma.multiply(Abs.FUNCTION.apply(variate));
  }

  @Override // from MeanInterface
  public Scalar mean() {
    return sigma.multiply(SQRT_TWO_OVER_PI);
  }

  @Override // from VarianceInterface
  public Scalar variance() {
    return Power.of(sigma, 2).multiply(VARIANCE_FACTOR);
  }

  @Override // from StandardDeviationInterface
  public Scalar standardDeviation() {
    return Sqrt.FUNCTION.apply(variance());
  }

  @Override // from KurtosisInterface
  public Scalar kurtosis() {
    return KURTOSIS;
  }

  @Override // from CentralMomentInterface
  public Scalar centralMoment(int order) {
    Integers.requirePositiveOrZero(order);
    Scalar mu = mean();
    Scalar sum = mu.zero();
    for (int j = 0; j <= order; ++j)
      sum = sum.add(Binomial.of(order, j).multiply(Power.of(mu.negate(), order - j)).multiply(rawMoment(j)));
    return sum;
  }

  private Scalar rawMoment(int k) {
    Scalar scale = k % 2 == 0 ? Factorial2.of(k - 1) : SQRT_TWO_OVER_PI.multiply(Factorial2.of(k - 1));
    return scale.multiply(Power.of(sigma, k));
  }

  @Override // from Object
  public String toString() {
    return MathematicaFormat.concise("HalfNormalDistribution", sigma);
  }
}

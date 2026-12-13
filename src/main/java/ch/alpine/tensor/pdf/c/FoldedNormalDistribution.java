// code by gemini
package ch.alpine.tensor.pdf.c;

import java.io.Serializable;
import java.util.random.RandomGenerator;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Unprotect;
import ch.alpine.tensor.io.MathematicaFormat;
import ch.alpine.tensor.num.Pi;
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
import ch.alpine.tensor.sca.erf.Erf;
import ch.alpine.tensor.sca.exp.Exp;
import ch.alpine.tensor.sca.pow.Sqrt;

public class FoldedNormalDistribution implements UnivariateDistribution, //
    KurtosisInterface, StandardDeviationInterface, Serializable {
  private static final Scalar NEG_HALF = RealScalar.of(-0.5);
  private static final Scalar SQRT2 = Sqrt.FUNCTION.apply(RealScalar.TWO);
  private static final Scalar SQRT_TWO_OVER_PI = Sqrt.FUNCTION.apply(RealScalar.TWO.divide(Pi.VALUE));

  public static Distribution of(Scalar mu, Scalar sigma) {
    Scalars.compare(mu, mu.add(sigma));
    return new FoldedNormalDistribution(mu, Sign.requirePositive(sigma));
  }

  public static Distribution of(Number mu, Number sigma) {
    return of(RealScalar.of(mu), RealScalar.of(sigma));
  }

  // ---
  private final Scalar mu;
  private final Scalar sigma;

  private FoldedNormalDistribution(Scalar mu, Scalar sigma) {
    this.mu = mu;
    this.sigma = sigma;
  }

  @Override // from UnivariateDistribution
  public Clip support() {
    Unit unit = QuantityUnit.of(mu);
    return Clips.interval(Quantity.of(0, unit), Quantity.of(Double.POSITIVE_INFINITY, unit));
  }

  private Scalar normalPdf(Scalar x) {
    Scalar z = x.subtract(mu).divide(sigma);
    return Exp.FUNCTION.apply(z.multiply(z).multiply(NEG_HALF)).divide(Sqrt.FUNCTION.apply(Pi.TWO).multiply(sigma));
  }

  private Scalar normalCdf(Scalar x) {
    return StandardNormalDistribution.INSTANCE.p_lessThan(x.subtract(mu).divide(sigma));
  }

  @Override // from PDF
  public Scalar at(Scalar y) {
    if (Scalars.lessEquals(y, sigma.zero()))
      return Unprotect.zero_negateUnit(sigma);
    return normalPdf(y).add(normalPdf(y.negate()));
  }

  @Override // from CDF
  public Scalar p_lessThan(Scalar y) {
    if (Scalars.lessEquals(y, sigma.zero()))
      return RealScalar.ZERO;
    return normalCdf(y).subtract(normalCdf(y.negate()));
  }

  @Override // from CDF
  public Scalar p_lessEquals(Scalar y) {
    return p_lessThan(y);
  }

  @Override // from Distribution
  public Scalar randomVariate(RandomGenerator randomGenerator) {
    Scalar z = RealScalar.of(randomGenerator.nextGaussian());
    return Abs.FUNCTION.apply(mu.add(sigma.multiply(z)));
  }

  @Override // from MeanInterface
  public Scalar mean() {
    Scalar ratio = mu.divide(sigma);
    Scalar expTerm = Exp.FUNCTION.apply(ratio.multiply(ratio).multiply(NEG_HALF));
    Scalar erfTerm = Erf.FUNCTION.apply(ratio.divide(SQRT2));
    return sigma.multiply(SQRT_TWO_OVER_PI).multiply(expTerm).add(mu.multiply(erfTerm));
  }

  @Override // from VarianceInterface
  public Scalar variance() {
    Scalar m = mean();
    return mu.multiply(mu).add(sigma.multiply(sigma)).subtract(m.multiply(m));
  }

  @Override // from StandardDeviationInterface
  public Scalar standardDeviation() {
    return Sqrt.FUNCTION.apply(variance());
  }

  @Override // from KurtosisInterface
  public Scalar kurtosis() {
    Scalar m = mean();
    Scalar v = variance();
    Scalar mu2 = mu.multiply(mu);
    Scalar sigma2 = sigma.multiply(sigma);
    Scalar ratio = mu.divide(sigma);
    Scalar expTerm = Exp.FUNCTION.apply(ratio.multiply(ratio).multiply(NEG_HALF));
    Scalar erfTerm = Erf.FUNCTION.apply(ratio.divide(SQRT2));
    Scalar raw4 = mu2.multiply(mu2).add(RealScalar.of(6).multiply(mu2).multiply(sigma2)).add(RealScalar.of(3).multiply(sigma2.multiply(sigma2)));
    Scalar raw3 = mu2.add(RealScalar.of(2).multiply(sigma2)).multiply(sigma).multiply(SQRT_TWO_OVER_PI).multiply(expTerm)
        .add(mu.multiply(mu2.add(RealScalar.of(3).multiply(sigma2))).multiply(erfTerm));
    Scalar raw2 = mu2.add(sigma2);
    Scalar m2 = m.multiply(m);
    Scalar central4 = raw4.subtract(RealScalar.of(4).multiply(m).multiply(raw3)).add(RealScalar.of(6).multiply(m2).multiply(raw2))
        .subtract(RealScalar.of(3).multiply(m2).multiply(m2));
    return central4.divide(v.multiply(v));
  }

  @Override // from Object
  public String toString() {
    return MathematicaFormat.concise("FoldedNormalDistribution", mu, sigma);
  }

  @Override // from InverseCDF
  public Scalar quantile(Scalar p) {
    Clips.unit().requireInside(p);
    if (Scalars.isZero(p))
      return sigma.zero();
    if (p.equals(RealScalar.ONE))
      return Quantity.of(Double.POSITIVE_INFINITY, QuantityUnit.of(sigma));
    Scalar lo = sigma.zero();
    Scalar hi = Abs.FUNCTION.apply(mu).add(sigma.multiply(RealScalar.of(8)));
    while (Scalars.lessThan(p_lessEquals(hi), p))
      hi = hi.multiply(RealScalar.TWO);
    for (int i = 0; i < 80; ++i) {
      Scalar mid = lo.add(hi).multiply(RealScalar.of(0.5));
      if (Scalars.lessThan(p_lessEquals(mid), p))
        lo = mid;
      else
        hi = mid;
    }
    return lo.add(hi).multiply(RealScalar.of(0.5));
  }
}

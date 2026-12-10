// code by gemini
package ch.alpine.tensor.pdf.c;

import java.io.Serializable;
import java.util.NavigableMap;
import java.util.random.RandomGenerator;

import ch.alpine.tensor.DoubleScalar;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Last;
import ch.alpine.tensor.io.MathematicaFormat;
import ch.alpine.tensor.pdf.Distribution;
import ch.alpine.tensor.pdf.UnivariateDistribution;
import ch.alpine.tensor.pdf.d.CategoricalDistribution;
import ch.alpine.tensor.red.Tally;
import ch.alpine.tensor.sca.AbsSquared;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

/** <p>inspired by
 * <a href="https://reference.wolfram.com/language/ref/EmpiricalDistribution.html">EmpiricalDistribution</a> */
public class EmpiricalDistribution implements UnivariateDistribution, Serializable {
  /** @param samples non-empty vector of real scalars or quantities with compatible units
   * @return empirical distribution placing equal probability mass 1/n at each sample */
  public static Distribution of(Tensor samples) {
    return new EmpiricalDistribution(samples);
  }

  // ---
  private final Tensor values;
  private final CategoricalDistribution categoricalDistribution;
  private final Clip clip;

  private EmpiricalDistribution(Tensor samples) {
    NavigableMap<Scalar, Long> tally = Tally.sorted(samples.stream().map(Scalar.class::cast));
    values = Tensor.of(tally.keySet().stream(), tally.size());
    Tensor counts = Tensors.vectorLong(tally.values().stream().mapToLong(Long::longValue).toArray());
    categoricalDistribution = CategoricalDistribution.fromUnscaledPDF(counts);
    clip = Clips.interval(values.Get(0), Last.of(values));
  }

  /** @param x query scalar with unit compatible to sorted {@link #values}
   * @return index if present in {@link #values}, otherwise {@code -(insertionPoint + 1)} */
  private int indexOf(Scalar x) {
    int lo = 0;
    int hi = values.length() - 1;
    while (lo <= hi) {
      int mid = (lo + hi) >>> 1;
      int cmp = Scalars.compare(values.Get(mid), x);
      if (cmp < 0) {
        lo = mid + 1;
      } else if (cmp > 0) {
        hi = mid - 1;
      } else {
        return mid;
      }
    }
    return -lo - 1;
  }

  @Override // from UnivariateDistribution
  public Clip support() {
    return clip;
  }

  @Override // from PDF
  public Scalar at(Scalar x) {
    int index = indexOf(x);
    return 0 <= index ? categoricalDistribution.at(RealScalar.of(index)) : RealScalar.ZERO;
  }

  @Override // from CDF
  public Scalar p_lessThan(Scalar x) {
    int index = indexOf(x);
    int pos = 0 <= index ? index : -index - 1;
    return categoricalDistribution.p_lessThan(RealScalar.of(pos));
  }

  @Override // from CDF
  public Scalar p_lessEquals(Scalar x) {
    int index = indexOf(x);
    int pos = 0 <= index ? index : -index - 2;
    return 0 <= pos ? categoricalDistribution.p_lessEquals(RealScalar.of(pos)) : RealScalar.ZERO;
  }

  @Override // from InverseCDF
  public Scalar quantile(Scalar p) {
    return values.Get(Scalars.intValueExact(categoricalDistribution.quantile(p)));
  }

  @Override // from Distribution
  public Scalar randomVariate(RandomGenerator randomGenerator) {
    return quantile(DoubleScalar.of(randomGenerator.nextDouble()));
  }

  @Override // from MeanInterface
  public Scalar mean() {
    return (Scalar) values.dot(categoricalDistribution.pdf());
  }

  @Override // from VarianceInterface
  public Scalar variance() {
    Scalar mean = mean();
    return (Scalar) values.maps(s -> AbsSquared.between(s, mean)).dot(categoricalDistribution.pdf());
  }

  @Override // from Object
  public String toString() {
    return MathematicaFormat.concise("EmpiricalDistribution", clip, values.length());
  }
}

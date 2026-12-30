// code by jph, gemini
package ch.alpine.tensor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.OptionalInt;
import java.util.function.Function;

import ch.alpine.tensor.api.ChopInterface;
import ch.alpine.tensor.api.InexactScalarMarker;
import ch.alpine.tensor.api.NInterface;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.sca.Chop;
import ch.alpine.tensor.sca.N;
import ch.alpine.tensor.sca.pow.SqrtInterface;

/** a decimal scalar encodes a number as {@link BigDecimal}.
 * Unless the precision is explicitly specified, MathContext.DECIMAL128 is used.
 * In particular, {@link DecimalScalar} offers increased precision over {@link DoubleScalar}.
 * 
 * <p>The string representation of a {@link DecimalScalar} is of the form
 * {@code [decimal]`[precision]}. Examples are
 * <pre>
 * 220255.6579480671651695790064528423
 * 1.414213562373095048801688724209698
 * -0.37840124765396412568631954725591454706
 * </pre>
 * [precision] denotes how many digits from left to right are correct.
 * The pattern is consistent with Mathematica.
 * 
 * <p>A division by zero throws an ArithmeticException.
 * 
 * @implSpec
 * This class is immutable and thread-safe.
 * 
 * @see N
 * @see Pi */
// TODO check that DecimalScalar + - / . Rational does not fallback to double precision
public class DecimalScalar extends AbstractRealScalar implements ChopInterface, //
    InexactScalarMarker, NInterface, SqrtInterface, Serializable {
  private static final int DEFAULT_CONTEXT = 34;

  @FunctionalInterface
  private interface BinaryBigDecimalOp {
    BigDecimal apply(BigDecimal lhs, BigDecimal rhs, MathContext context);
  }

  public static Scalar of(BigDecimal value, int precision) {
    return new DecimalScalar(value, precision);
  }

  public static Scalar of(BigDecimal value) {
    return new DecimalScalar(value, Math.max(value.precision(), DEFAULT_CONTEXT));
  }

  // ---
  private final BigDecimal value;
  private final int precision;

  DecimalScalar(BigDecimal value, int precision) {
    this.value = value;
    this.precision = Math.max(1, precision);
  }

  @Override // from Scalar
  public DecimalScalar negate() {
    return new DecimalScalar(value.negate(), precision);
  }

  @Override // from Scalar
  public DecimalScalar reciprocal() {
    return new DecimalScalar(BigDecimal.ONE.divide(value, context(precision)), precision);
  }

  @Override // from AbstractScalar
  protected Scalar plus(Scalar scalar) {
    return dispatch(scalar, false, BigDecimal::add, s -> s.add(this));
  }

  @Override // from Scalar
  public Scalar multiply(Scalar scalar) {
    return dispatch(scalar, false, BigDecimal::multiply, s -> s.multiply(this));
  }

  @Override // from Scalar
  public Scalar divide(Scalar scalar) {
    return dispatch(scalar, false, BigDecimal::divide, s -> s.under(this));
  }

  @Override // from Scalar
  public Scalar under(Scalar scalar) {
    return dispatch(scalar, true, BigDecimal::divide, s -> s.divide(this));
  }

  @Override // from Scalar
  public BigDecimal number() {
    return value;
  }

  public int precision() {
    return precision;
  }

  // ---
  @Override // from AbstractRealScalar
  public Scalar arg() {
    return isNonNegative() ? ZERO : Pi.in(precision);
  }

  @Override // from ChopInterface
  public Scalar chop(Chop chop) {
    return Math.abs(value.doubleValue()) < chop.threshold() ? ZERO : this;
  }

  @Override // from RoundingInterface
  public Scalar ceiling() {
    return StaticHelper.ceiling(value);
  }

  @Override // from Comparable<Scalar>
  public int compareTo(Scalar scalar) {
    if (scalar instanceof DecimalScalar other)
      return value.compareTo(other.value);
    @SuppressWarnings("unchecked")
    Comparable<Scalar> comparable = (Comparable<Scalar>) N.in(precision).apply(scalar);
    return -comparable.compareTo(this);
  }

  @Override // from RoundingInterface
  public Scalar floor() {
    return StaticHelper.floor(value);
  }

  @Override // from NInterface
  public Scalar n() {
    return DoubleScalar.of(number().doubleValue());
  }

  @Override // from NInterface
  public Scalar n(MathContext mathContext) {
    return new DecimalScalar(value.round(mathContext), mathContext.getPrecision());
  }

  @Override // from PowerInterface
  public Scalar power(Scalar exponent) {
    OptionalInt optionalInt = Scalars.optionalInt(exponent);
    if (optionalInt.isPresent()) {
      MathContext mc = context(precision);
      return new DecimalScalar(value.pow(optionalInt.orElseThrow(), mc), precision);
    }
    return super.power(exponent);
  }

  @Override // from RoundingInterface
  public Scalar round() {
    return StaticHelper.round(value);
  }

  @Override // from AbstractRealScalar
  protected int signum() {
    return value.signum();
  }

  @Override
  public Scalar sqrt() {
    if (signum() < 0)
      return Complex.of(zero(), new DecimalScalar(value.negate().sqrt(context(precision)), precision));
    return new DecimalScalar(value.sqrt(context(precision)), precision);
  }

  @Override // from InexactScalarMarker
  public boolean isFinite() {
    return true;
  }

  // ---
  private static MathContext context(int p) {
    return new MathContext(Math.max(1, p), RoundingMode.HALF_EVEN);
  }

  private Scalar dispatch(Scalar scalar, boolean swapOperands, BinaryBigDecimalOp op, Function<Scalar, Scalar> fallback) {
    if (scalar instanceof DecimalScalar other) {
      int p = Math.min(precision, other.precision);
      BigDecimal lhs = swapOperands ? other.value : value;
      BigDecimal rhs = swapOperands ? value : other.value;
      return new DecimalScalar(op.apply(lhs, rhs, context(p)), p);
    }
    if (scalar instanceof Rational rational) {
      MathContext mc = context(precision);
      BigDecimal converted = rational.toBigDecimal(mc);
      BigDecimal lhs = swapOperands ? converted : value;
      BigDecimal rhs = swapOperands ? value : converted;
      return new DecimalScalar(op.apply(lhs, rhs, mc), precision);
    }
    return fallback.apply(scalar);
  }

  // ---
  @Override // from AbstractScalar
  public int hashCode() {
    return value.compareTo(BigDecimal.ZERO) == 0 //
        ? BigDecimal.ZERO.hashCode()
        : value.stripTrailingZeros().hashCode();
  }

  @Override // from AbstractScalar
  public boolean equals(Object object) {
    if (object instanceof DecimalScalar other)
      return value.compareTo(other.value) == 0;
    if (object instanceof Rational rational)
      return value.compareTo(rational.toBigDecimal(context(precision))) == 0;
    if (object instanceof RealScalar realScalar)
      return Double.compare(value.doubleValue(), realScalar.number().doubleValue()) == 0;
    return object != null && object.equals(this);
  }

  @Override // from AbstractScalar
  public String toString() {
    BigDecimal normalized = value.compareTo(BigDecimal.ZERO) == 0 //
        ? BigDecimal.ZERO
        : value.stripTrailingZeros();
    return normalized.toPlainString();
  }
}

// code by jph
// https://docs.oracle.com/javase/7/docs/api/java/lang/Double.html#valueOf(java.lang.String)
package ch.alpine.tensor;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Optional;

import ch.alpine.tensor.api.ComplexEmbedding;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.sca.Sign;
import ch.alpine.tensor.sca.tri.ArcTan;

enum StaticHelper {
  ;
  /** code from java.lang.Double */
  private static final String Digits = "(\\p{Digit}+)";
  private static final String HexDigits = "(\\p{XDigit}+)";
  // an exponent is 'e' or 'E' followed by an optionally
  // signed decimal integer.
  private static final String Exp = "[eE][+-]?" + Digits;
  // optional leading and trailing whitespace and sign is obsolete
  public static final String fpRegex = ("(" + //
      "NaN|" + // "NaN" string
      "Infinity|" + // "Infinity" string
      // A decimal floating-point string representing a finite positive
      // number without a leading sign has at most five basic pieces:
      // Digits . Digits ExponentPart FloatTypeSuffix
      //
      // Since this method allows integer-only strings as input
      // in addition to strings of floating-point literals, the
      // two sub-patterns below are simplifications of the grammar
      // productions from section 3.10.2 of
      // The Java Language Specification.
      // Digits ._opt Digits_opt ExponentPart_opt FloatTypeSuffix_opt
      "(((" + Digits + "(\\.)?(" + Digits + "?)(" + Exp + ")?)|" +
      // . Digits ExponentPart_opt FloatTypeSuffix_opt
      "(\\.(" + Digits + ")(" + Exp + ")?)|" +
      // Hexadecimal strings
      "((" +
      // 0[xX] HexDigits ._opt BinaryExponent FloatTypeSuffix_opt
      "(0[xX]" + HexDigits + "(\\.)?)|" +
      // 0[xX] HexDigits_opt . HexDigits BinaryExponent FloatTypeSuffix_opt
      "(0[xX]" + HexDigits + "?(\\.)" + HexDigits + ")" + ")[pP][+-]?" + Digits + "))" + "[fFdD]?))" //
  );

  // ---
  /** @param value
   * @return exact root of value, or Optional.empty()
   * @throws IllegalArgumentException if value is negative */
  public static Optional<BigInteger> sqrt(BigInteger value) {
    BigInteger[] sar = value.sqrtAndRemainder();
    return sar[1].signum() == 0 ? Optional.of(sar[0]) : Optional.empty();
  }

  // ---
  /** @param x complex scalar
   * @param y complex scalar
   * @return Mathematica::ArcTan[x, y] */
  public static Scalar arcTan(Scalar x, Scalar y) {
    if (Scalars.isZero(x)) { // prevent division by zero
      ComplexEmbedding complexEmbedding = (ComplexEmbedding) y;
      return Sign.FUNCTION.apply(complexEmbedding.real()).multiply(Pi.HALF);
    }
    return ArcTan.FUNCTION.apply(y.divide(x));
  }

  public static final Scalar[] SIGN = { //
      RealScalar.ONE.negate(), // -1
      RealScalar.ZERO, // 0
      RealScalar.ONE }; // +1
  // ---

  /** @param bigDecimal
   * @return
   * @throws Exception if value is Infinity */
  public static Scalar floor(BigDecimal bigDecimal) {
    return Rational.integer(bigDecimal.setScale(0, RoundingMode.FLOOR).toBigInteger());
  }

  /** @param bigDecimal
   * @return
   * @throws Exception if value is Infinity */
  public static Scalar ceiling(BigDecimal bigDecimal) {
    return Rational.integer(bigDecimal.setScale(0, RoundingMode.CEILING).toBigInteger());
  }

  /** @param bigDecimal
   * @return */
  public static Scalar round(BigDecimal bigDecimal) {
    return Rational.integer(bigDecimal.setScale(0, RoundingMode.HALF_EVEN).toBigInteger());
  }

  private static final int DOUBLE_PRECISION = 17;

  // TODO use or don't use
  public static Scalar roundToDecimalScalar(double value, int decimals) {
    BigDecimal scaled = BigDecimal.valueOf(value).setScale(decimals, RoundingMode.HALF_EVEN);
    BigDecimal cleaned = scaled.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : scaled.stripTrailingZeros();
    int precision = Math.min(DOUBLE_PRECISION, Math.max(1, cleaned.precision()));
    return DecimalScalar.of(cleaned, precision);
  }

  /** code by gemini
   * 
   * similar to Double.compare(...)
   * but returns 0 if x == 0.0 and y == -0.0
   * and throws Exception if either argument is NaN
   * 
   * @param x
   * @param y
   * @return
   * @throws Exception if either argument is NaN */
  public static int compare(double x, double y) {
    if (x == y)
      return 0;
    if (x < y)
      return -1;
    if (x > y)
      return 1;
    throw new IllegalArgumentException("Arguments must not be NaN");
  }
}

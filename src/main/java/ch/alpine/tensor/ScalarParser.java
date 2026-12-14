// code by jph
package ch.alpine.tensor;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.regex.Pattern;

enum ScalarParser {
  ;
  private static final char OPENING_BRACKET = '(';
  private static final char CLOSING_BRACKET = ')';
  private static final char ADD = '+';
  private static final char SUBTRACT = '-';
  private static final char MULTIPLY = '*';
  private static final char DIVIDE = '/';
  private static final int MAX_DOUBLE_DIGITS = 15;
  private static final String I_SYMBOL = "I";
  private static final Predicate<String> PREDICATE_INTEGER = Pattern.compile("\\d+").asMatchPredicate();
  private static final Predicate<String> PREDICATE_DOUBLE = Pattern.compile(StaticHelper.fpRegex).asMatchPredicate();

  private static boolean isNotE(char c) {
    return c != 'e' && c != 'E';
  }

  private static boolean isPlusOrMinus(char c) {
    return c == ADD || c == SUBTRACT;
  }

  private static boolean isBinaryMulDiv(char c) {
    return c == MULTIPLY || c == DIVIDE;
  }

  private static boolean isOperatorOrOpen(char c) {
    return isPlusOrMinus(c) || isBinaryMulDiv(c) || c == OPENING_BRACKET;
  }

  private static String requireNonEmptySlice(String original, String slice) {
    if (slice.isEmpty())
      throw new IllegalArgumentException(original);
    return slice;
  }

  /** @param _string
   * @return scalar of instance {@link RealScalar} or {@link Complex}
   * @throws IllegalArgumentException if given string cannot be parsed */
  public static Scalar of(final String _string) {
    final String string = _string.strip();
    if (string.isEmpty())
      throw new IllegalArgumentException(_string);
    final char[] chars = string.toCharArray();
    final List<Integer> plusMinus = new ArrayList<>();
    Integer lastMulDiv = null;
    int level = 0;
    for (int index = 0; index < chars.length; ++index) {
      char c = chars[index];
      if (c == OPENING_BRACKET)
        ++level;
      if (level == 0) {
        if (isPlusOrMinus(c)) {
          if (index > 0 && isPlusOrMinus(chars[index - 1]))
            throw new IllegalArgumentException(_string);
          if (index == 0 || (isNotE(chars[index - 1]) && !isOperatorOrOpen(chars[index - 1])))
            plusMinus.add(index);
        } else if (isBinaryMulDiv(c)) {
          if (index == 0 || index == chars.length - 1 || isOperatorOrOpen(chars[index - 1]))
            throw new IllegalArgumentException(_string);
          lastMulDiv = index;
        }
      }
      if (c == CLOSING_BRACKET) {
        --level;
        if (level < 0)
          throw new IllegalArgumentException(_string);
      }
    }
    if (level != 0)
      throw new IllegalArgumentException(_string);
    if (!plusMinus.isEmpty()) {
      int first = plusMinus.getFirst();
      Scalar sum = first == 0 ? RealScalar.ZERO : of(requireNonEmptySlice(_string, string.substring(0, first)));
      for (int index = 0; index < plusMinus.size(); ++index) {
        int curr = plusMinus.get(index);
        char c = chars[curr];
        int next = index + 1 < plusMinus.size() ? plusMinus.get(index + 1) : string.length();
        Scalar rhs = of(requireNonEmptySlice(_string, string.substring(curr + 1, next)));
        sum = c == ADD ? sum.add(rhs) : sum.subtract(rhs);
      }
      return sum;
    }
    if (Objects.nonNull(lastMulDiv)) {
      String lhsStr = requireNonEmptySlice(_string, string.substring(0, lastMulDiv));
      String rhsStr = requireNonEmptySlice(_string, string.substring(lastMulDiv + 1));
      Scalar lhs = of(lhsStr);
      Scalar rhs = of(rhsStr);
      return chars[lastMulDiv] == MULTIPLY ? lhs.multiply(rhs) : lhs.divide(rhs);
    }
    int last = string.length() - 1;
    if (chars[0] == OPENING_BRACKET && chars[last] == CLOSING_BRACKET)
      return of(requireNonEmptySlice(_string, string.substring(1, last)));
    if (string.equals(I_SYMBOL))
      return Complex.I;
    if (PREDICATE_INTEGER.test(string))
      return Rational.integer(new BigInteger(string));
    if (PREDICATE_DOUBLE.test(string))
      return parseDecimal(string);
    throw new IllegalArgumentException(_string);
  }

  static Scalar parseDecimal(String string) {
    if (string.equals("NaN") || string.equals("Infinity") || string.equals("+Infinity") || string.equals("-Infinity"))
      return DoubleScalar.of(Double.parseDouble(string));
    BigDecimal bd = new BigDecimal(string);
    int precision = Math.max(1, bd.precision());
    if (precision <= MAX_DOUBLE_DIGITS) {
      double d = Double.parseDouble(string);
      if (Double.isFinite(d) && bd.compareTo(BigDecimal.valueOf(d)) == 0)
        return DoubleScalar.of(d);
    }
    return new DecimalScalar(bd, precision);
  }

  /** helper function that formats imaginary part to a String
   * 
   * @param im
   * @return */
  public static String imagToString(Scalar im) {
    if (im instanceof Rational rational) {
      BigInteger num = rational.numerator();
      BigInteger den = rational.denominator();
      if (num.equals(BigInteger.ONE))
        return fractionOfI(den);
      if (num.equals(BigInteger.ONE.negate()))
        return "-" + fractionOfI(den);
    }
    String imag = im.toString();
    if (imag.equals("1"))
      return I_SYMBOL;
    if (imag.equals("-1"))
      return '-' + I_SYMBOL;
    return imag + '*' + I_SYMBOL;
  }

  private static String fractionOfI(BigInteger den) {
    return I_SYMBOL + (den.equals(BigInteger.ONE) ? "" : "/" + den);
  }
}

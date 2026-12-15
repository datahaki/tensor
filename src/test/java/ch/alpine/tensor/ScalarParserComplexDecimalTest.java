// code by gemini
package ch.alpine.tensor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

import org.junit.jupiter.api.Test;

class ScalarParserComplexDecimalTest {
  private static final String HIGH_RE = "0.05172413793103448275862068965517241";
  private static final String HIGH_IM = "0.120689655172413793103448275862069";
  private static final int PREFIX_DIGITS = 30;

  private static String prefixDigits(String decimalText, int maxDigits) {
    String s = decimalText.strip();
    String sign = "";
    if (s.startsWith("-") || s.startsWith("+")) {
      sign = s.substring(0, 1);
      s = s.substring(1);
    }
    String digitsOnly = s.replace(".", "");
    int end = Math.min(digitsOnly.length(), maxDigits);
    return sign + digitsOnly.substring(0, end);
  }

  private static void assertPrefixEquals(String expected, String actual, int maxDigits) {
    assertEquals(prefixDigits(expected, maxDigits), prefixDigits(actual, maxDigits));
  }

  private static void assertRoundedEquals(String expected, Scalar actual, int precision) {
    BigDecimal expBd = new BigDecimal(expected).round(new MathContext(precision, RoundingMode.HALF_EVEN));
    BigDecimal actBd = new BigDecimal(actual.toString()).round(new MathContext(precision, RoundingMode.HALF_EVEN));
    assertEquals(0, expBd.compareTo(actBd));
  }

  @Test
  void testParenthesizedHighPrecisionComplexIgnoringTail() {
    String expr = "  (" + HIGH_RE + " - " + HIGH_IM + "*I)  ";
    Scalar parsed = ScalarParser.of(expr);
    Complex complex = assertInstanceOf(Complex.class, parsed);
    assertInstanceOf(DecimalScalar.class, complex.real());
    assertInstanceOf(DecimalScalar.class, complex.imag());
    assertPrefixEquals(HIGH_RE, complex.real().toString(), PREFIX_DIGITS);
    assertPrefixEquals("-" + HIGH_IM, complex.imag().toString(), PREFIX_DIGITS);
  }

  @Test
  void testNegativeAndPositiveImaginaryIgnoringTail() {
    Complex neg = assertInstanceOf(Complex.class, ScalarParser.of(HIGH_RE + "-" + HIGH_IM + "*I"));
    Complex pos = assertInstanceOf(Complex.class, ScalarParser.of(HIGH_RE + "+" + HIGH_IM + "*I"));
    assertRoundedEquals(HIGH_RE, neg.real(), 30);
    assertRoundedEquals("-" + HIGH_IM, neg.imag(), 30);
    assertRoundedEquals(HIGH_RE, pos.real(), 30);
    assertRoundedEquals(HIGH_IM, pos.imag(), 30);
  }

  @Test
  void testPureImaginaryIgnoringTail() {
    Complex pureIm = assertInstanceOf(Complex.class, ScalarParser.of(HIGH_IM + "*I"));
    assertEquals("0", pureIm.real().toString());
    assertPrefixEquals(HIGH_IM, pureIm.imag().toString(), PREFIX_DIGITS);
  }
}

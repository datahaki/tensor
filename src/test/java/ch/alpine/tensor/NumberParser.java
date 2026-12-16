// code by gemini
package ch.alpine.tensor;

import java.math.BigDecimal;

enum NumberParser {
  ;
  public static Object parseNumber(String input) throws Exception {
    double d;
    try {
      d = Double.parseDouble(input);
    } catch (NumberFormatException ex) {
      return parseBigDecimalOrThrow(input, ex);
    }
    if (!Double.isFinite(d))
      return d;
    BigDecimal exact = new BigDecimal(input);
    return new BigDecimal(Double.toString(d)).compareTo(exact) == 0 ? d : exact;
  }

  private static BigDecimal parseBigDecimalOrThrow(String input, Throwable cause) throws Exception {
    try {
      return new BigDecimal(input);
    } catch (NumberFormatException ex) {
      throw new Exception("Invalid number string: " + input, cause);
    }
  }
}

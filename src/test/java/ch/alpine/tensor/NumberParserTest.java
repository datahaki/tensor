// code by gemini
package ch.alpine.tensor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class NumberParserTest {
  static Stream<String> doubleInputs() {
    return Stream.of("5.", "1e-3", "1.2", "0.1", "0.3", "0", "-0.0", "1e20", "NaN", "Infinity", "-Infinity", "+Infinity", "1e500");
  }

  static Stream<String> bigDecimalInputs() {
    return Stream.of("9007199254740993", "1.234567890123456789012345", "1e-500");
  }

  @ParameterizedTest
  @MethodSource("doubleInputs")
  void parsesDouble(String input) throws Exception {
    Object result = NumberParser.parseNumber(input);
    assertInstanceOf(Double.class, result);
    assertEquals(Double.parseDouble(input), (Double) result);
  }

  @ParameterizedTest
  @MethodSource("bigDecimalInputs")
  void parsesBigDecimal(String input) throws Exception {
    Object result = NumberParser.parseNumber(input);
    assertInstanceOf(BigDecimal.class, result);
    assertEquals(0, new BigDecimal(input).compareTo((BigDecimal) result));
  }

  @ParameterizedTest
  @ValueSource(strings = { "1abc4", "", ".", "-", "+", "1e", "NaN1", "Infinityx", "--1", "1..2" })
  void throwsOnInvalidInput(String input) {
    assertThrows(Exception.class, () -> NumberParser.parseNumber(input));
  }
}

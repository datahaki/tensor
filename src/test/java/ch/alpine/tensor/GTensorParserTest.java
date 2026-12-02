// code by gemini
package ch.alpine.tensor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.function.Function;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;

import ch.alpine.tensor.io.StringScalar;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.sca.Chop;

class GTensorParserTest {
  private static final Function<String, Scalar> PARSER = Scalars::fromString;

  @Test
  void testScalarAndWhitespaceHandling() {
    Tensor scalar = TensorParser.of("42", PARSER);
    assertEquals(RealScalar.of(42), scalar);
    Tensor negative = TensorParser.of("-3.5", PARSER);
    assertEquals(RealScalar.of(-3.5), negative);
  }

  @Test
  void testValidNestedTensorsAndUnits() {
    Tensor nested = TensorParser.of("{1, 2[m], {3+4*I, 5.67}}", PARSER);
    assertEquals(3, nested.length());
    assertEquals(RealScalar.of(1), nested.Get(0));
    assertEquals(Quantity.of(2, "m"), nested.Get(1));
    Tensor inner = nested.get(2);
    assertEquals(Complex.of(3, 4), inner.Get(0));
    assertTrue(Chop._12.isClose(RealScalar.of(5.67), inner.Get(1)));
    Tensor trailingSpace = TensorParser.of("{1, 2} ", PARSER);
    assertEquals(Tensors.of(RealScalar.of(1), RealScalar.of(2)), trailingSpace);
  }

  @Test
  void testEmptyBraces() {
    Tensor empty = TensorParser.of("{}", PARSER);
    assertEquals(Tensors.empty(), empty);
    Tensor nestedEmpty = TensorParser.of("{{}, {}}", PARSER);
    assertEquals(2, nestedEmpty.length());
    assertEquals(Tensors.empty(), nestedEmpty.get(0));
    assertEquals(Tensors.empty(), nestedEmpty.get(1));
  }

  @ParameterizedTest(name = "[{index}] {1}: {0}")
  @org.junit.jupiter.params.provider.CsvSource(delimiter = '|', value = { //
      "{1, 2|unclosed opening bracket", //
      "1, 2}|unexpected closing bracket", //
      "{{1, 2}|missing inner closing bracket", //
      "a{1, 2}|leading non-blank text before bracket", //
      "{1, 2} extra|trailing non-blank text after bracket", //
      "{{}a, 1}|non-blank text after closed subtensor before comma", //
      "{{0}1}|non-blank text after closed subtensor before closing bracket", //
      ",1|leading comma with empty stack", //
      "}|closing bracket with empty stack" //
  })
  void testMalformedBracketsFallbackToStringScalarWithReason(String input, String reason) {
    Tensor result = TensorParser.of(input, PARSER);
    assertInstanceOf(StringScalar.class, result, reason + " for input: " + input);
    assertEquals(input, result.toString());
  }
}

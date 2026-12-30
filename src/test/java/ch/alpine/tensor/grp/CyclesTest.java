// code by jph
package ch.alpine.tensor.grp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ch.alpine.extern.Serialization;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Range;
import ch.alpine.tensor.num.Pi;

class CyclesTest {
  @Test
  void testZeroAllowed() {
    Cycles cycles = Serialization.copy(Cycles.of(Tensors.fromString("{{0}}")));
    assertEquals(cycles.min(), -1);
    assertEquals(cycles.max(), -1);
    assertEquals(cycles.length(), 0);
  }

  @Test
  void testZeroOne() {
    Cycles cycles = Serialization.copy(Cycles.of(Tensors.fromString("{{0, 1}}")));
    assertEquals(cycles.min(), 0);
    assertEquals(cycles.max(), 1);
    assertEquals(cycles.length(), 2);
  }

  @Test
  void testSingle() {
    Cycles c1 = Cycles.single(new int[] { 2, 4, 5 });
    Cycles c2 = Cycles.of("{{2,4,5}}");
    assertEquals(c1, c2);
  }

  @Test
  void testSingleSimple() {
    Cycles c1 = Cycles.single(new int[] { 5 });
    assertEquals(c1, Cycles.identity());
  }

  @Test
  void testSingleton() {
    Cycles cycles = Serialization.copy(Cycles.of(Tensors.fromString("{{5, 9}, {7}, {}}")));
    assertEquals(cycles.toTensor(), Tensors.of(Tensors.vector(5, 9)));
    assertEquals(cycles.min(), 5);
    assertEquals(cycles.max(), 9);
  }

  @Test
  void testReplaceS() {
    Tensor _input = Tensors.fromString("{{5, 9}, {7, 14, 13}, {18, 4, 10, 19, 6}, {20, 1}, {}}");
    Cycles cycles = Cycles.of(_input);
    Tensor result = Range.of(3, 30).maps(cycles::replace);
    Tensor expect = Tensors.vector( //
        3, 10, 9, 18, 14, 8, 5, 19, 11, 12, 7, 13, 15, 16, 17, 4, 6, 1, 21, 22, 23, 24, 25, 26, 27, 28, 29);
    assertEquals(result, expect);
  }

  @Test
  void testSimple() {
    Tensor _input = Tensors.fromString("{{5, 9}, {7, 14, 13}, {18, 4, 10, 19, 6}, {20, 1}, {}}");
    Cycles cycles = Cycles.of(_input);
    Tensor tensor = cycles.toTensor();
    assertEquals(tensor, Tensors.fromString("{{1, 20}, {4, 10, 19, 6, 18}, {5, 9}, {7, 14, 13}}"));
    assertEquals(cycles, tensor.stream().map(Tensors::of).map(Cycles::of).reduce(Cycles::combine).get());
    assertEquals(cycles, _input.stream().map(Tensors::of).map(Cycles::of).reduce(Cycles::combine).get());
  }

  @Test
  void testInverse() {
    Cycles cycles = Cycles.of(Tensors.fromString("{{1, 20}, {4, 10, 19, 6, 18}, {5, 9}, {7, 14, 13}}"));
    assertEquals(cycles.inverse().toTensor(), //
        Tensors.fromString("{{1, 20}, {4, 18, 6, 19, 10}, {5, 9}, {7, 13, 14}}"));
  }

  private static String _combo(String a, String b) {
    Cycles ca = Cycles.of(a);
    assertTrue(1 < ca.navigableMap().size());
    Cycles ci = ca.inverse();
    assertEquals(ca.navigableMap().size(), ci.navigableMap().size());
    assertEquals(ca.toTensor().length(), ci.toTensor().length());
    assertEquals(ca.combine(ci), Cycles.identity());
    assertEquals(ci.combine(ca), Cycles.identity());
    Cycles cb = Cycles.of(b);
    assertTrue(1 < cb.navigableMap().size());
    assertEquals(cb.combine(cb.inverse()), Cycles.identity());
    assertEquals(cb.inverse().combine(cb), Cycles.identity());
    assertEquals(ca.combine_previous(cb), ca.combine(cb));
    return ca.combine(cb).toString();
  }

  @Test
  void testCombine() {
    assertEquals(_combo("{{1, 2, 3}}", "{{3, 4}}"), "{{1, 2, 4, 3}}");
    assertEquals(_combo("{{1, 2}, {4, 5}}", "{{3, 4}}"), "{{1, 2}, {3, 4, 5}}");
    assertEquals(_combo("{{1, 2}, {4, 5}}", "{{3, 4, 5}}"), "{{1, 2}, {3, 4}}");
    assertEquals(_combo("{{1, 2, 3}, {4, 5}}", "{{3, 4, 5}}"), "{{1, 2, 4, 3}}");
    assertEquals(_combo("{{2, 3}, {4, 5}}", "{{3, 4, 1}}"), "{{1, 3, 2, 4, 5}}");
    assertEquals(_combo("{{2, 3}}", "{{1, 2, 3}}"), "{{1, 2}}");
    assertEquals(_combo("{{2, 7, 3}, {4, 5}}", "{{1, 2, 3}, {7, 4, 5, 6}}"), "{{1, 2, 4, 6, 7}}");
    assertEquals(_combo("{{2, 7, 3}, {1, 6}, {4, 5}}", "{{1, 2, 3}, {7, 4, 5, 6}}"), "{{1, 7}, {2, 4, 6}}");
  }

  @Test
  void testEmpty() {
    assertEquals(Cycles.of(Tensors.empty()).toTensor(), Tensors.empty());
    assertEquals(Cycles.of(Tensors.empty()), Cycles.identity());
  }

  @Test
  void testNonEquals() {
    Object cycles = Serialization.copy(Cycles.of(Tensors.fromString("{{5, 9}, {7}, {}}")));
    assertNotEquals(cycles, Pi.VALUE);
  }

  @Test
  void testReplace() {
    assertEquals(Cycles.of(Tensors.fromString("{{2, 3, 4, 6}}")).replace(4), 6);
    assertEquals(Cycles.of(Tensors.fromString("{{2, 3, 4, 6}}")).replace(1), 1);
  }

  @Test
  void testReplaceFail() {
    Cycles cycles = Cycles.of(Tensors.fromString("{{2, 3, 4, 6}}"));
    assertEquals(cycles.replace(0), 0);
    assertThrows(Exception.class, () -> cycles.replace(-1));
  }

  @Test
  void testScalarFail() {
    assertThrows(Exception.class, () -> Cycles.of(Tensors.fromString("{3}")));
  }

  @Test
  void testDuplicateFail() {
    assertThrows(Exception.class, () -> Cycles.of(Tensors.fromString("{{5, 5}, {3}, {2, 2, 2}}")));
  }

  @Test
  void testNegativeFail() {
    assertThrows(Exception.class, () -> Cycles.of(Tensors.fromString("{{-3}}")));
    assertThrows(Exception.class, () -> Cycles.of(Tensors.fromString("{{3, -0.1}}")));
  }

  @Test
  void testPowerFail() {
    Cycles cycles = Cycles.of(Tensors.fromString("{{1, 20}, {4, 10, 19, 6, 18}, {5, 9}, {7, 14, 13}}"));
    assertThrows(Exception.class, () -> cycles.power(Pi.HALF));
  }
}

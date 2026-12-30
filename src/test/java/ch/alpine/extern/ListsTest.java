// code by jph
package ch.alpine.extern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ListsTest {
  @Test
  void testWithoutHead() {
    assertEquals(Lists.rest(Arrays.asList(3, 2, 8)), Arrays.asList(2, 8));
  }

  @Test
  void testWithoutHeadFail() {
    assertThrows(Exception.class, () -> Lists.rest(new LinkedList<>()));
  }

  @Test
  void testReverseList() {
    assertEquals(List.of(3, 2, 1), List.of(1, 2, 3).reversed().stream().toList());
    assertEquals(List.of(3, 2, 1), Arrays.asList(1, 2, 3).reversed().stream().toList());
    List<Integer> list = new ArrayList<>();
    list.add(1);
    list.add(2);
    list.add(3);
    assertEquals(List.of(3, 2, 1), list.reversed().stream().toList());
  }

  @Test
  void testRem() {
    List<Integer> list = List.of(2, 2, 3, 4, 4, 3, 4, 4, 5, 6, 6, 2, 4, 5, 7);
    List<Integer> result = RemoveAdjacentDuplicates.of(list.stream());
    List<Integer> expect = List.of(2, 3, 4, 3, 4, 5, 6, 2, 4, 5, 7);
    assertEquals(result, expect);
  }

  @Test
  void testRemReserve() {
    List<Integer> list = List.of(2, 2, 3, 4, 4, 3, 4, 4, 5, 6, 6, 2, 4, 5, 7);
    List<Integer> result = RemoveAdjacentDuplicates.of(list.stream(), 20);
    List<Integer> expect = List.of(2, 3, 4, 3, 4, 5, 6, 2, 4, 5, 7);
    assertEquals(result, expect);
  }

  @Test
  void testRemS() {
    List<Integer> list = List.of(2);
    List<Integer> result = RemoveAdjacentDuplicates.of(list.stream());
    List<Integer> expect = List.of(2);
    assertEquals(result, expect);
  }

  @Test
  void testRemE() {
    List<Integer> list = List.of();
    List<Integer> result = RemoveAdjacentDuplicates.of(list.stream());
    List<Integer> expect = List.of();
    assertEquals(result, expect);
  }

  @Test
  void testSome() {
    List<Integer> l1 = List.of(1, 2, 3, 4, 5);
    List<Integer> l2 = List.of(9, 2, 3, 0, 5);
    assertEquals(Lists.hammingDistance(l1, l2), 2);
  }

  @Test
  void testEmpty() {
    List<Integer> l1 = List.of();
    List<Integer> l2 = List.of();
    assertEquals(Lists.hammingDistance(l1, l2), 0);
  }

  @Test
  void testFail() {
    List<Integer> l1 = List.of(1, 2, 3);
    List<Integer> l2 = List.of(9, 2, 3, 0, 5);
    assertThrows(Exception.class, () -> Lists.hammingDistance(l1, l2));
    assertThrows(Exception.class, () -> Lists.hammingDistance(l2, l1));
  }
}

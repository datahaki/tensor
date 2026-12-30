// code by jph
package ch.alpine.extern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class SwapRemoveListTest {
  @Test
  void test() {
    SwapRemoveList<String> swapRemoveList = new SwapRemoveList<>();
    swapRemoveList.add("asd");
    swapRemoveList.add("123");
    swapRemoveList.add("hello");
    swapRemoveList.removeByIndex(1);
    assertEquals(swapRemoveList.get(1), "hello");
    assertTrue(!swapRemoveList.isEmpty());
    assertEquals(swapRemoveList.size(), 2);
    swapRemoveList.clear();
    assertEquals(swapRemoveList.size(), 0);
  }

  @Test
  void testColl() {
    SwapRemoveList<Integer> swapRemoveList = new SwapRemoveList<>(List.of(99, 97, 90, 17));
    swapRemoveList.removeByIndex(1);
    assertEquals(swapRemoveList.get(1), 17);
    swapRemoveList.removeByIndex(2);
  }
}

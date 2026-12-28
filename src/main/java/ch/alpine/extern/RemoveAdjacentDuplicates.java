// code by gemini
package ch.alpine.extern;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public enum RemoveAdjacentDuplicates {
  ;
  /** @param stream
   * @param reserve
   * @return */
  public static <T> List<T> of(Stream<T> stream, int reserve) {
    return stream.reduce(new ArrayList<T>(reserve), (acc, val) -> {
      if (acc.isEmpty() || !acc.get(acc.size() - 1).equals(val))
        acc.add(val);
      return acc;
    }, (a, _) -> a);
  }

  public static <T> List<T> of(Stream<T> stream) {
    return stream.reduce(new ArrayList<T>(), (acc, val) -> {
      if (acc.isEmpty() || !acc.get(acc.size() - 1).equals(val))
        acc.add(val);
      return acc;
    }, (a, _) -> a);
  }
}

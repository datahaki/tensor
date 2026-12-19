// code by jph
package ch.alpine.extern;

import java.util.Iterator;
import java.util.List;

/** API is inspired by Mathematica */
public enum Lists {
  ;
  /** "Rest[expr] gives expr with the first element removed."
   * <p>inspired by
   * <a href="https://reference.wolfram.com/language/ref/Rest.html">Rest</a>
   * 
   * @param list
   * @return sublist of given list from element at position 1 to last element
   * @throws Exception if given list is empty */
  public static <T> List<T> rest(List<T> list) {
    return list.subList(1, list.size());
  }

  public static <T> int hammingDistance(Iterable<T> iterable1, Iterable<T> iterable2) {
    Iterator<T> iterator1 = iterable1.iterator();
    Iterator<T> iterator2 = iterable2.iterator();
    int distance = 0;
    while (iterator1.hasNext() && iterator2.hasNext()) {
      T element1 = iterator1.next();
      T element2 = iterator2.next();
      if (!element1.equals(element2))
        ++distance;
    }
    if (iterator1.hasNext() || iterator2.hasNext())
      throw new IllegalArgumentException("Iterables must be of the same length");
    return distance;
  }
}

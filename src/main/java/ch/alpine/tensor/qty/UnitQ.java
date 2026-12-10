// code by jph
package ch.alpine.tensor.qty;

import java.util.function.Predicate;
import java.util.regex.Pattern;

/** auxiliary functions and operators for {@link Unit} */
public enum UnitQ {
  ;
  /** atomic unit may consist of roman letters in lower case a-z,
   * upper case A-Z, as well as the underscore character '_',
   * the percent character `%`, or the permille character ‰ */
  public static final Predicate<String> ATOMIC = //
      Pattern.compile("[%A-Z_a-z‰]+").asMatchPredicate();

  /** Remark: equivalent to check
   * <pre>
   * unit.map().isEmpty()
   * </pre>
   * 
   * @param unit
   * @return true if given unit is dimension-less
   * @throws Exception if given unit is null */
  public static boolean isOne(Unit unit) {
    return unit.equals(Unit.ONE);
  }
}

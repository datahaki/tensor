// code by jph
package ch.alpine.tensor.sca;

import ch.alpine.tensor.Rational;
import ch.alpine.tensor.Scalar;

/** reviewed */
enum StaticHelper {
  ;
  // public static final Scalar _1 = DecimalScalar.of(new BigDecimal("0.1"));
  // public static final Scalar _2 = DecimalScalar.of(new BigDecimal("0.01"));
  // public static final Scalar _3 = DecimalScalar.of(new BigDecimal("0.001"));
  // public static final Scalar _4 = DecimalScalar.of(new BigDecimal("0.0001"));
  // public static final Scalar _5 = DecimalScalar.of(new BigDecimal("0.00001"));
  // public static final Scalar _6 = DecimalScalar.of(new BigDecimal("0.000001"));
  // public static final Scalar _7 = DecimalScalar.of(new BigDecimal("0.0000001"));
  // public static final Scalar _8 = DecimalScalar.of(new BigDecimal("0.00000001"));
  // public static final Scalar _9 = DecimalScalar.of(new BigDecimal("0.000000001"));
  public static final Scalar _1 = Rational.of(1, 10);
  public static final Scalar _2 = Rational.of(1, 100);
  public static final Scalar _3 = Rational.of(1, 1000);
  public static final Scalar _4 = Rational.of(1, 10000);
  public static final Scalar _5 = Rational.of(1, 100000);
  public static final Scalar _6 = Rational.of(1, 1000000);
  public static final Scalar _7 = Rational.of(1, 10000000);
  public static final Scalar _8 = Rational.of(1, 100000000);
  public static final Scalar _9 = Rational.of(1, 1000000000);
}

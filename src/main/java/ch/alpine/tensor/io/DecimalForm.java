// code by jph
package ch.alpine.tensor.io;

import ch.alpine.tensor.Complex;
import ch.alpine.tensor.MultiplexScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.api.ScalarUnaryOperator;

/** <p>inspired by
 * <a href="https://reference.wolfram.com/language/ref/DecimalForm.html">DecimalForm</a> */
public enum DecimalForm implements ScalarUnaryOperator {
  _0,
  _1,
  _2,
  _3,
  _4,
  _5,
  _6,
  _7,
  _8,
  _9;

  private final String format;

  private DecimalForm() {
    format = "%." + ordinal() + "f";
  }

  private Scalar point(Scalar scalar) {
    return StringScalar.of(String.format(format, scalar.number().doubleValue()));
  }

  @Override
  public Scalar apply(Scalar scalar) {
    if (scalar instanceof Complex complex) {
      String im = point(complex.imag()) + "*I";
      if (!im.startsWith("-"))
        im = "+" + im;
      return StringScalar.of(point(complex.real()) + im);
    }
    if (scalar instanceof MultiplexScalar multiplexScalar)
      return multiplexScalar.eachMap(this::point);
    return point(scalar);
  }
}

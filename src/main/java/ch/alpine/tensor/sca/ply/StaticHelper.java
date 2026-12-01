// code by jph
package ch.alpine.tensor.sca.ply;

import ch.alpine.tensor.api.GroupInterface;
import ch.alpine.tensor.num.BinaryPower;

enum StaticHelper {
  ;
  public static final BinaryPower<Polynomial> BINARY_POWER = new BinaryPower<>(new GroupInterface<Polynomial>() {
    @Override
    public Polynomial neutral(Polynomial element) {
      throw new UnsupportedOperationException();
    }

    @Override
    public Polynomial invert(Polynomial element) {
      throw new UnsupportedOperationException();
    }

    @Override
    public Polynomial combine(Polynomial element1, Polynomial element2) {
      return element1.times(element2);
    }
  });
}

// code by jph
package ch.alpine.tensor.red;

import java.util.Optional;
import java.util.stream.Stream;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Flatten;
import ch.alpine.tensor.api.TensorScalarFunction;

// TODO name is not ideal
// TODO make code similar to AffineAppend
public enum EqualsReduce implements TensorScalarFunction {
  M0 {
    @Override
    protected Optional<Scalar> redux(Stream<Scalar> stream) {
      return stream.map(Scalar::one).map(Scalar::zero).reduce(Scalar::multiply);
    }
  },
  M1 {
    @Override
    protected Optional<Scalar> redux(Stream<Scalar> stream) {
      return stream.map(Scalar::one).reduce(Scalar::multiply);
    }
  },
  A0 {
    @Override
    protected Optional<Scalar> redux(Stream<Scalar> stream) {
      return stream.map(Scalar::zero).reduce(Scalar::add);
    }
  };

  @Override
  public final Scalar apply(Tensor tensor) {
    return redux(Flatten.scalars(tensor)).orElseThrow();
  }

  protected abstract Optional<Scalar> redux(Stream<Scalar> stream);
}

// code by jph
package ch.alpine.tensor.alg;

import java.util.Objects;
import java.util.stream.Stream;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.ext.Integers;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/Drop.html">Drop</a> */
public enum Drop {
  /** gives tensor with its first n elements dropped */
  HEAD {
    @Override
    public Tensor of(Tensor tensor, int n) {
      return tensor.extract(n, tensor.length());
    }
  },
  /** gives tensor with its last n elements dropped */
  TAIL {
    @Override
    public Tensor of(Tensor tensor, int n) {
      return tensor.extract(0, tensor.length() - n);
    }
  },
  /** gives tensor with first and last n/2 elements dropped
   * 
   * @throws Exception if n is odd */
  H__T {
    @Override
    public Tensor of(Tensor tensor, int n) {
      Integers.requireEven(n);
      n /= 2;
      return tensor.extract(n, tensor.length() - n);
    }
  };

  /** @param tensor
   * @param n
   * @return tensor of length tensor.length() - n
   * @throws Exception if given tensor is a {@link Scalar}
   * or has fewer elements than n */
  public abstract Tensor of(Tensor tensor, int n);

  /** corresponds to Mathematica::Delete
   * 
   * Careful: this is <em>not</em> an inplace operation
   * 
   * @param tensor
   * @param i index of element to leave out
   * @return copy of tensor without the i-th element */
  public static Tensor index(Tensor tensor, int i) {
    Objects.checkIndex(i, tensor.length());
    return Tensor.of(Stream.concat( //
        tensor.stream().limit(i), //
        tensor.stream().skip(i + 1)) //
        .map(Tensor::copy), tensor.length() - 1);
  }
}

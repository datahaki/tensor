// code by jph
package ch.alpine.tensor.alg;

import java.util.stream.Gatherers;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import ch.alpine.extern.Integers;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.chq.ScalarQ;

/** The tensor library implementation is consistent with Mathematica,
 * also when there are insufficient elements:
 * <pre>
 * Mathematica::Partition[{1, 2, 3, 4}, 3] == {{1, 2, 3}}
 * Tensor-Lib.::Partition[{1, 2, 3, 4}, 3] == {{1, 2, 3}}
 * </pre>
 * 
 * <p>Partition is used in {@link Transpose} and SpectrogramArray.
 * 
 * <p>inspired by
 * <a href="https://reference.wolfram.com/language/ref/Partition.html">Partition</a> */
public enum Partition {
  ;
  /** Partition[{a, b, c, d, e, f, g}, 2] == {{a, b}, {c, d}, {e, f}}
   * 
   * Partition[{a, b, c, d, e, f, g}, 4] == {{a, b, c, d}}
   * 
   * Partition[{a, b, c, d, e, f, g}, 10] == {}
   * 
   * @param tensor
   * @param size positive
   * @return tensor of rank one higher than input tensor
   * @throws Exception if given tensor is a scalar */
  public static Tensor of(Tensor tensor, int size) {
    return of(tensor, size, size);
  }

  /** Examples:
   * Partition.gather[{a, b, c, d, e, f, g}, 2] == {{a, b}, {c, d}, {e, f}, {g}}
   * Partition.gather[{a, b, c, d, e, f, g}, 4] == {{a, b, c, d}, {e, f, g}}
   * Partition.gather[{a, b, c, d, e, f, g}, 10] == {{a, b, c, d, e, f, g}}
   * 
   * @param tensor
   * @param size non-negative
   * @return tensor grouped by adjacent entries of size */
  public static Tensor gather(Tensor tensor, int size) {
    return Tensor.of(tensor.stream() //
        .gather(Gatherers.windowFixed(size)) //
        .map(Tensor::wrap) //
        .map(Tensor::copy));
  }

  /** Partition[{a, b, c, d, e, f, g}, 3, 2] == {{a, b, c}, {c, d, e}, {e, f, g}}
   * 
   * @param tensor
   * @param size not smaller than offset
   * @param stride positive
   * @return tensor of rank one higher than input tensor
   * @throws Exception if given tensor is a scalar */
  public static Tensor of(Tensor tensor, int size, int stride) {
    Integers.requirePositive(stride);
    int ceilDiv = Math.ceilDiv(tensor.length() - size + 1, stride);
    return Tensor.of(stream(tensor, size, stride), ceilDiv);
  }

  /** Partition.stream[{a, b, c, d, e, f, g}, 3, 2] == stream {a, b, c}, {c, d, e}, {e, f, g}
   * 
   * <p>Hint: function is used in SpectrogramArray
   * 
   * @param tensor
   * @param size not smaller than offset
   * @param stride positive
   * @return stream of tensors
   * @throws Exception if given tensor is a scalar */
  public static Stream<Tensor> stream(Tensor tensor, int size, int stride) {
    ScalarQ.thenThrow(tensor);
    Integers.requirePositive(stride);
    Integers.requireLessEquals(stride, size);
    return IntStream.iterate(0, index -> index + stride) //
        .limit((tensor.length() + stride - size) / stride) //
        .mapToObj(index -> tensor.extract(index, index + size));
  }

  /** @param tensor
   * @param size
   * @return */
  public static Stream<Tensor> stream(Tensor tensor, int size) {
    return stream(tensor, size, size);
  }
}

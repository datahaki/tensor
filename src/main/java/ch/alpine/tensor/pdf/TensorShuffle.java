// code by jph
package ch.alpine.tensor.pdf;

import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;
import java.util.stream.Stream;

import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.num.RandomPermutation;

public enum TensorShuffle {
  ;
  public static Tensor of(Tensor tensor, RandomGenerator randomGenerator) {
    return Tensor.of(stream(tensor, randomGenerator), tensor.length());
  }

  /** @param tensor
   * @return random permutation of entries of tensor */
  public static Tensor of(Tensor tensor) {
    return of(tensor, ThreadLocalRandom.current());
  }

  /** @param tensor
   * @return stream of entries of tensor in random order */
  public static Stream<Tensor> stream(Tensor tensor, RandomGenerator randomGenerator) {
    return Arrays.stream(RandomPermutation.of(tensor.length(), randomGenerator)).mapToObj(tensor::get);
  }

  /** @param tensor
   * @return stream of entries of tensor in random order */
  public static Stream<Tensor> stream(Tensor tensor) {
    return stream(tensor, ThreadLocalRandom.current());
  }
}

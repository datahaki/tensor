// code by jph
package ch.alpine.tensor.io;

import java.nio.ByteBuffer;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Dimensions;
import ch.alpine.tensor.alg.Flatten;

/** the extraction of primitive data types from a {@link Tensor}
 * only works for tensors with {@link Scalar} entries
 * that all support the operation {@link Scalar#number()} */
public enum Primitives {
  ;
  /** @param vector
   * @return stream of all scalars in vector mapped to {@link Number} */
  public static Stream<Number> toNumberStream(Tensor vector) {
    return vector.stream() //
        .map(Scalar.class::cast) //
        .map(Scalar::number);
  }
  // ---

  /** @param vector
   * @return */
  public static DoubleStream toDoubleStream(Tensor vector) {
    return toNumberStream(vector).mapToDouble(Number::doubleValue);
  }

  /** @param vector
   * @return list of double values of all scalars in given vector */
  public static List<Double> toListDouble(Tensor vector) {
    return toNumberStream(vector).map(Number::doubleValue).collect(Collectors.toList());
  }

  /** @param vector
   * @return array of double values of all scalars in given vector */
  public static double[] toDoubleArray(Tensor vector) {
    return toDoubleStream(vector).toArray();
  }

  /** @param tensor
   * @return 2-dimensional array of double's with first dimension equal to tensor.length() */
  public static double[][] toDoubleArray2D(Tensor tensor) {
    double[][] array = new double[tensor.length()][];
    int index = -1;
    for (Tensor entry : tensor)
      array[++index] = toDoubleArray(entry);
    return array;
  }

  /** @param vector
   * @return */
  public static DoubleBuffer toDoubleBuffer(Tensor vector) {
    DoubleBuffer doubleBuffer = DoubleBuffer.allocate(vector.length());
    toDoubleStream(vector).forEach(doubleBuffer::put);
    doubleBuffer.flip();
    return doubleBuffer;
  }

  // ---
  /** @param vector
   * @return list of double values of all scalars in tensor */
  public static List<Float> toListFloat(Tensor vector) {
    return toNumberStream(vector).map(Number::floatValue).collect(Collectors.toList());
  }

  /** @param vector
   * @return array of double values of all scalars in tensor */
  public static float[] toFloatArray(Tensor vector) {
    return toFloatBuffer(vector).array();
  }

  /** @param tensor
   * @return 2-dimensional array of float's with first dimension equal to tensor.length() */
  public static float[][] toFloatArray2D(Tensor tensor) {
    float[][] array = new float[tensor.length()][];
    int index = -1;
    for (Tensor entry : tensor)
      array[++index] = toFloatArray(entry);
    return array;
  }

  /** @param vector
   * @return */
  public static FloatBuffer toFloatBuffer(Tensor vector) {
    FloatBuffer floatBuffer = FloatBuffer.allocate(vector.length());
    toNumberStream(vector).map(Number::floatValue).forEach(floatBuffer::put);
    floatBuffer.flip();
    return floatBuffer;
  }

  // ---
  public static LongStream toLongStream(Tensor vector) {
    return toNumberStream(vector).mapToLong(Number::longValue);
  }

  /** does not perform rounding, but uses Scalar::number().longValue()
   * 
   * @param vector
   * @return list of long values of all scalars in given vector */
  public static List<Long> toListLong(Tensor vector) {
    return toNumberStream(vector).map(Number::longValue).collect(Collectors.toList());
  }

  /** does not perform rounding, but uses Scalar::number().longValue()
   * 
   * @param vector
   * @return array of long values of all scalars in tensor */
  public static long[] toLongArray(Tensor vector) {
    return toLongStream(vector).toArray();
  }

  /** @param vector
   * @return */
  public static LongBuffer toLongBuffer(Tensor vector) {
    LongBuffer longBuffer = LongBuffer.allocate(vector.length());
    toLongStream(vector).forEach(longBuffer::put);
    longBuffer.flip();
    return longBuffer;
  }

  // ---
  public static IntStream toIntStream(Tensor vector) {
    return toNumberStream(vector).mapToInt(Number::intValue);
  }

  /** does not perform rounding, but uses Scalar::number().intValue()
   * 
   * @param vector
   * @return list of int values of all scalars in tensor */
  public static List<Integer> toListInteger(Tensor vector) {
    return toNumberStream(vector).map(Number::intValue).collect(Collectors.toList());
  }

  /** does not perform rounding, but uses Scalar::number().intValue()
   * 
   * @param vector
   * @return array of int values of all scalars in tensor */
  public static int[] toIntArray(Tensor vector) {
    return toIntStream(vector).toArray();
  }

  /** does not perform rounding, but uses Scalar::number().intValue()
   * 
   * @param tensor
   * @return 2-dimensional array of int's with first dimension equal to tensor.length() */
  public static int[][] toIntArray2D(Tensor tensor) {
    int[][] array = new int[tensor.length()][];
    int index = -1;
    for (Tensor entry : tensor)
      array[++index] = toIntArray(entry);
    return array;
  }

  /** @param vector
   * @return */
  public static IntBuffer toIntBuffer(Tensor vector) {
    IntBuffer intBuffer = IntBuffer.allocate(vector.length());
    toIntStream(vector).forEach(intBuffer::put);
    intBuffer.flip();
    return intBuffer;
  }

  // ---
  /** @param vector
   * @return array of byte values of all scalars in given vector */
  public static byte[] toByteArray(Tensor vector) {
    return toByteBuffer(vector).array();
  }

  /** @param vector
   * @return byte buffer containing byte values of all scalars in given tensor */
  public static ByteBuffer toByteBuffer(Tensor vector) {
    ByteBuffer byteBuffer = ByteBuffer.allocate(vector.length());
    toNumberStream(vector).forEach(number -> byteBuffer.put(number.byteValue()));
    byteBuffer.flip();
    return byteBuffer;
  }

  // ---
  /** @param tensor
   * @param dimensions
   * @return floats with alignment identical to NDArray */
  public static FloatBuffer toFloatBuffer(Tensor tensor, Dimensions dimensions) {
    int numel = dimensions.numel().orElseThrow();
    FloatBuffer floatBuffer = FloatBuffer.allocate(numel);
    Flatten.scalars(tensor).map(Scalar::number).map(Number::floatValue).forEach(floatBuffer::put);
    floatBuffer.flip();
    return floatBuffer;
  }
}

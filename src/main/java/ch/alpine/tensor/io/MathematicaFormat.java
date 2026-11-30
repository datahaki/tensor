// code by jph
package ch.alpine.tensor.io;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Dimensions;
import ch.alpine.tensor.alg.Numel;
import ch.alpine.tensor.ext.ReadLine;
import ch.alpine.tensor.spa.SparseArray;

/** utility to exchange data with Wolfram Mathematica
 * 
 * <p>Mathematica::Put stores an expression to a file
 * <code>Put[{1, 2, 3}, "filePath"]</code>
 * 
 * <p>Mathematica::Get retrieves an expression from a file
 * <code>expr = Get["filePath"]</code>
 * 
 * <p>String expressions may also be compatible with Java,
 * 
 * Careful: does not work for general unicode, for example mathematica
 * exports a string consisting of the 2 Chinese characters hanzi as:
 * "\:6c49\:5b57"
 * 
 * <p>The following string notation is incompatible with Java
 * <pre>
 * 1.2630135948105083*^17
 * 3.5849905564258352*^-18
 * </pre>
 * and are converted to
 * <pre>
 * 1.2630135948105083E17
 * 3.5849905564258352E-18
 * </pre> */
public enum MathematicaFormat {
  ;
  /** The file format is intended for data exchange between
   * Mathematica and the tensor library.
   * 
   * <p>Get imports an expression that was created by Mathematica::Put
   * <pre>
   * Put[expression, file, CharacterEncoding -> "UTF8"]
   * </pre>
   * as well as the tensor libraries' {@link Put}.
   * 
   * The format is similar to Object::toString and readable in any text editor.
   * 
   * <p>example content
   * <pre>
   * {{2 + 9*I, 3 - I, 3 - 2.423*I},
   * {(23 + I) / 4, 3.1415}, {}}
   * </pre>
   * 
   * <p>the format does not specify or require any particular
   * file extension. Mathematica also does not define an extension
   * for this format.
   * 
   * <p>Careful:
   * the import of {@link SparseArray} is not supported.
   * 
   * <p>inspired by
   * <a href="https://reference.wolfram.com/language/ref/Get.html">Get</a> */
  public enum Get {
    ;
    /** @param path source
     * @return
     * @throws IOException */
    public static Tensor of(Path path) throws IOException {
      try (InputStream inputStream = Files.newInputStream(path)) {
        return of(inputStream);
      }
    }

    /** @param inputStream source
     * @return */
    public static Tensor of(InputStream inputStream) {
      return MathematicaFormat.parse(ReadLine.of(inputStream));
    }
  }

  /** export of tensor to file, or a string compatible with Mathematica.
   * The output is similar to Object::toString and readable in any text editor.
   * 
   * <p>The file format is intended for data exchange between
   * Mathematica and the tensor library.
   * 
   * <p>file is readable in Mathematica where the file is
   * imported using Mathematica::Get
   * <pre>
   * Get[file, CharacterEncoding -> "UTF8"]
   * </pre>
   * 
   * <p>the format does not specify or require any particular
   * file extension. Mathematica also does not define an extension
   * for this format.
   * 
   * <p>Quote from Mathematica:
   * "Put by default uses the character encoding "PrintableASCII" when
   * creating a file."
   * 
   * <p>inspired by
   * <a href="https://reference.wolfram.com/language/ref/Put.html">Put</a> */
  public enum Put {
    ;
    /** @param path destination of write
     * @param tensor
     * @throws IOException */
    public static void of(Path path, Tensor tensor) throws IOException {
      Objects.requireNonNull(tensor);
      try (OutputStream outputStream = Files.newOutputStream(path)) {
        of(outputStream, tensor);
      }
    }

    /** @param outputStream
     * @param tensor */
    public static void of(OutputStream outputStream, Tensor tensor) {
      ExportHelper.lines(MathematicaFormat.of(tensor), outputStream);
    }

    /** @param tensor
     * @return string expression of tensor compatible with Mathematica
     * @see Pretty#of(Tensor) */
    public static String string(Tensor tensor) {
      return MathematicaFormat.of(tensor).collect(Collectors.joining("\n"));
    }
  }

  private static final String OPENING_BRACKET_STRING = Character.toString(Tensor.OPENING_BRACKET);
  private static final String CLOSING_BRACKET_STRING = Character.toString(Tensor.CLOSING_BRACKET);
  public static final Collector<CharSequence, ?, String> EMBRACE = //
      Collectors.joining(", ", OPENING_BRACKET_STRING, CLOSING_BRACKET_STRING);
  // ---
  private static final String EXPONENT_JAVA = "E";
  private static final String EXPONENT_MATH = "*^";

  private static String recur(Tensor tensor) {
    if (tensor instanceof Scalar)
      return tensor.toString();
    if (tensor instanceof SparseArray sparseArray)
      return sparseArray.toString(1);
    return tensor.stream().map(MathematicaFormat::recur).collect(EMBRACE);
  }

  /** @param tensor
   * @return strings parsed by Mathematica as given tensor */
  public static Stream<String> of(Tensor tensor) {
    return Arrays.stream(recur(tensor) //
        .replace(EXPONENT_JAVA, EXPONENT_MATH) //
        .replace(", {", ",\n{") // <- introduce new line
        .split("\n"));
  }

  /** @param stream of strings of Mathematica encoded tensor
   * @return tensor */
  public static Tensor parse(Stream<String> stream) {
    return Tensors.fromString(stream //
        .map(string -> string.replace(EXPONENT_MATH, EXPONENT_JAVA)) //
        .map(MathematicaFormat::join) //
        .collect(Collectors.joining("")));
  }

  // helper function
  private static String join(String string) {
    return string.endsWith("\\") //
        ? string.substring(0, string.length() - 1)
        : string;
  }

  /** @param string non-null
   * @param objects
   * @return */
  public static String concise(String string, Object... objects) {
    // TODO also truncate other string
    return Arrays.stream(objects) //
        .map(object -> object instanceof Tensor tensor //
            ? MathematicaFormat.format(tensor)
            : String.valueOf(object)) //
        .collect(Collectors.joining(", ", Objects.requireNonNull(string) + "[", "]"));
  }

  // ---
  private static final int MAX_NUMEL = 12;
  private static final int MAX_LENGTH = 64;

  /** @param tensor non-null
   * @return */
  private static String format(Tensor tensor) {
    return Numel.of(tensor) <= MAX_NUMEL //
        ? formatContent(tensor)
        : "T" + Dimensions.of(tensor);
  }

  /** function causes out of memory exception for large tensors
   * and therefore should only be invoked for small tensors.
   * 
   * @param tensor
   * @return */
  private static String formatContent(Tensor tensor) {
    String string = tensor.toString();
    int length = string.length();
    return MAX_LENGTH < length //
        ? "T" + Dimensions.of(tensor) + "=" + string.substring(0, MAX_LENGTH) + " ..."
        : string;
  }
}

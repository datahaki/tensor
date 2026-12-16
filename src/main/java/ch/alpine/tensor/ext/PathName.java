// code by jph
package ch.alpine.tensor.ext;

import java.nio.file.Path;
import java.util.Objects;

/** inspired by
 * <a href="https://reference.wolfram.com/language/ref/FileBaseName.html">FileBaseName</a>
 * <a href="https://reference.wolfram.com/language/ref/FileExtension.html">FileExtension</a>
 * 
 * @param path original path
 * @param parent may be null
 * @param title without DOT and extension
 * @param extension */
public record PathName(Path path, Path parent, String title, String extension, boolean hasDot) {
  private static final char DOT = '.';

  /** @param path
   * @return */
  public static PathName of(Path path) {
    Path parent = path.getParent();
    Path fileName = path.getFileName();
    // fileName may be null for instance when path == "/"
    if (Objects.isNull(fileName))
      return new PathName(path, parent, "", "", false);
    String string = fileName.toString();
    int index = string.lastIndexOf(DOT);
    return 0 < index //
        ? new PathName(path, parent, string.substring(0, index), string.substring(index + 1), true)
        : new PathName(path, parent, string, "", false);
  }

  /** @return */
  public PathName truncate() {
    return of(parent.resolve(title));
  }

  /** @param string
   * @return */
  public Path withExtension(String string) {
    String concat = title + (string.isEmpty() ? "" : DOT + string);
    return Objects.isNull(parent) //
        ? Path.of(concat)
        : parent.resolve(concat);
  }

  /** @param string
   * @return */
  public boolean hasExtension(String string) {
    return string.equalsIgnoreCase(extension);
  }

  /** @return */
  public String name() {
    return path.getFileName().toString();
  }
}

// code by jph
package ch.alpine.tensor.img;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Dimension;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.NavigableMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.Unprotect;
import ch.alpine.tensor.alg.Array;
import ch.alpine.tensor.alg.Dimensions;
import ch.alpine.tensor.alg.Flatten;
import ch.alpine.tensor.chq.ExactTensorQ;
import ch.alpine.tensor.ext.ResourceData;
import ch.alpine.tensor.io.ImageFormat;
import ch.alpine.tensor.io.Import;
import ch.alpine.tensor.mat.HilbertMatrix;
import ch.alpine.tensor.nrm.Vector1Norm;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.d.DiscreteUniformDistribution;
import ch.alpine.tensor.red.Tally;
import ch.alpine.tensor.sca.Abs;
import ch.alpine.tensor.sca.Chop;

class ImageResizeTest {
  @Test
  void testImage1() throws Exception {
    Path path = Unprotect.resourcePath("ch/alpine/tensor/img/rgba15x33.png");
    Tensor tensor = Import.of(path);
    assertEquals(Dimensions.of(tensor), Arrays.asList(33, 15, 4));
    Tensor image = ImageResize.nearest(tensor, 2, 2);
    assertEquals(Dimensions.of(image), Arrays.asList(66, 30, 4));
  }

  @Test
  void testImage2Dir() throws Exception {
    Path path = Unprotect.resourcePath("ch/alpine/tensor/img");
    assertTrue(Files.isDirectory(path));
  }

  @Test
  void testImage2() throws Exception {
    Path path = Unprotect.resourcePath("ch/alpine/tensor/img/rgba15x33.png");
    Tensor tensor = Import.of(path);
    assertEquals(Dimensions.of(tensor), Arrays.asList(33, 15, 4));
    Tensor image = ImageResize.nearest(tensor, 2, 3);
    assertEquals(Dimensions.of(image), Arrays.asList(66, 45, 4));
  }

  @ParameterizedTest
  @EnumSource
  void testImage3(ImageResize imageResize) throws IOException {
    Path path = Unprotect.resourcePath("ch/alpine/tensor/img/rgba15x33.png");
    Tensor tensor = Import.of(path);
    Tensor resize = imageResize.of(tensor, new Dimension(40, 60));
    assertEquals(Dimensions.of(resize), Arrays.asList(60, 40, 4));
  }

  @ParameterizedTest
  @EnumSource
  void testBufferedImageColorNoResize(ImageResize imageResize) {
    BufferedImage original = ResourceData.bufferedImage("ch/alpine/tensor/img/rgba15x33.png");
    BufferedImage bufferedImage = imageResize.of(original, original.getWidth(), original.getHeight());
    Tensor t1 = ImageFormat.from(original);
    Tensor t2 = ImageFormat.from(bufferedImage);
    Tensor diff = t1.subtract(t2).maps(Abs.FUNCTION);
    NavigableMap<Scalar, Long> navigableMap = Tally.sorted(Flatten.scalars(diff));
    assertEquals(navigableMap.size(), 1);
    assertEquals(navigableMap.get(RealScalar.ZERO), 1980);
  }

  @ParameterizedTest
  @EnumSource
  void testFactor(ImageResize imageResize) {
    Tensor tensor = Import.of("ch/alpine/tensor/img/album_au_gray.jpg");
    Tensor dimens = imageResize.of(tensor, Pi.VALUE);
    assertEquals(Dimensions.of(dimens), Arrays.asList(314, 418));
    imageResize.of(tensor, Pi.HALF);
    imageResize.of(tensor, Pi.HALF.reciprocal());
  }

  @ParameterizedTest
  @EnumSource
  void testFactorNegativeFail(ImageResize imageResize) {
    Tensor tensor = Import.of("ch/alpine/tensor/img/album_au_gray.jpg");
    assertThrows(IllegalArgumentException.class, () -> imageResize.of(tensor, Pi.VALUE.negate()));
    assertNotNull(imageResize.interpolationHint());
  }

  @ParameterizedTest
  @EnumSource
  void testBufferedImage(ImageResize imageResize) {
    BufferedImage original = ResourceData.bufferedImage("ch/alpine/tensor/img/album_au_gray.jpg");
    BufferedImage bufferedImage = imageResize.of(original, 12, 3);
    assertEquals(bufferedImage.getWidth(), 12);
    assertEquals(bufferedImage.getHeight(), 3);
    assertEquals(bufferedImage.getType(), BufferedImage.TYPE_BYTE_GRAY);
  }

  @ParameterizedTest
  @EnumSource
  void testBufferedImageGrayscaleNoResize(ImageResize imageResize) {
    BufferedImage original = ResourceData.bufferedImage("ch/alpine/tensor/img/album_au_gray.jpg");
    BufferedImage bufferedImage = imageResize.of(original, original.getWidth(), original.getHeight());
    Tensor t1 = ImageFormat.from(original);
    Tensor t2 = ImageFormat.from(bufferedImage);
    Tensor diff = t1.subtract(t2);
    Scalar norm = Vector1Norm.of(Flatten.scalars(diff));
    Scalars.requireZero(norm);
  }

  @ParameterizedTest
  @EnumSource
  void testImageResizeGray(ImageResize imageResize) {
    Tensor tensor = RandomVariate.of(DiscreteUniformDistribution.forArray(256), 10, 20);
    Tensor resize = imageResize.of(tensor, new Dimension(50, 20));
    assertEquals(Dimensions.of(resize), Arrays.asList(20, 50));
  }

  @Test
  void testBlub1() {
    Tensor tensor = Tensors.fromString("{{0, 1}, {0, 0}}");
    Tensor resize = ImageResize.nearest(tensor, 3, 3);
    assertEquals(resize.get(1), Tensors.vector(0, 0, 0, 1, 1, 1));
    Chop.NONE.requireAllZero(resize.get(Tensor.ALL, 2));
    assertEquals(resize.get(Tensor.ALL, 3), Tensors.vector(1, 1, 1, 0, 0, 0));
    assertEquals(resize.get(Tensor.ALL, 4), Tensors.vector(1, 1, 1, 0, 0, 0));
    assertEquals(resize.get(Tensor.ALL, 5), Tensors.vector(1, 1, 1, 0, 0, 0));
  }

  @Test
  void testBlub2() {
    Tensor tensor = Tensors.fromString("{{0, 1}, {0, 0}}"); // dims=[2, 2]
    Tensor resize = ImageResize.nearest(tensor, 2, 3); // dims=[4, 6]
    assertEquals(resize.get(1), Tensors.vector(0, 0, 0, 1, 1, 1));
    assertEquals(resize.get(Tensor.ALL, 1), Tensors.vector(0, 0, 0, 0));
    Chop.NONE.requireAllZero(resize.get(Tensor.ALL, 2));
    assertEquals(resize.get(Tensor.ALL, 3), Tensors.vector(1, 1, 0, 0));
    assertEquals(resize.get(Tensor.ALL, 4), Tensors.vector(1, 1, 0, 0));
    assertEquals(resize.get(Tensor.ALL, 5), Tensors.vector(1, 1, 0, 0));
  }

  @Test
  void testRank4() {
    Tensor image = Array.zeros(2, 3, 2, 3);
    Tensor tensor = ImageResize.nearest(image, 2, 2);
    assertEquals(tensor, Array.zeros(4, 6, 2, 3));
    ExactTensorQ.require(tensor);
  }

  @Test
  void testFail() {
    Tensor image = Array.zeros(10, 10, 4);
    ImageResize.nearest(image, 2, 2);
    assertThrows(IllegalArgumentException.class, () -> ImageResize.nearest(image, 0, 1));
    assertThrows(IllegalArgumentException.class, () -> ImageResize.nearest(image, -1, -1));
    assertThrows(IllegalArgumentException.class, () -> ImageResize.nearest(image, -1, 2));
    assertThrows(IllegalArgumentException.class, () -> ImageResize.nearest(image, 2, -1));
  }

  @ParameterizedTest
  @EnumSource
  void testImageResizeFail(ImageResize imageResize) {
    assertThrows(IndexOutOfBoundsException.class, () -> imageResize.of(Pi.TWO, new Dimension(50, 20)));
    assertThrows(IndexOutOfBoundsException.class, () -> imageResize.of(Tensors.vector(1, 2, 3, 4), new Dimension(50, 20)));
  }

  @ParameterizedTest
  @EnumSource
  void testImageResizeNegative1Fail(ImageResize imageResize) {
    Tensor tensor = HilbertMatrix.of(3);
    assertThrows(IllegalArgumentException.class, () -> imageResize.of(tensor, new Dimension(50, -20)));
    assertThrows(IllegalArgumentException.class, () -> imageResize.of(tensor, new Dimension(-50, 20)));
  }

  @ParameterizedTest
  @EnumSource
  void testImageResizeNegative2Fail(ImageResize imageResize) {
    Tensor tensor = HilbertMatrix.of(3);
    imageResize.of(tensor, 10, 10);
    assertThrows(IllegalArgumentException.class, () -> imageResize.of(tensor, 50, -20));
    assertThrows(IllegalArgumentException.class, () -> imageResize.of(tensor, -50, 20));
  }

  @Test
  void testSync() {
    assertEquals(ImageResize.DEGREE_0.affineTransformType(), AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
    assertEquals(ImageResize.DEGREE_1.affineTransformType(), AffineTransformOp.TYPE_BILINEAR);
    assertEquals(ImageResize.DEGREE_3.affineTransformType(), AffineTransformOp.TYPE_BICUBIC);
  }
}

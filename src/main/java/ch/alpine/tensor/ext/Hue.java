// code from Computer Graphics, by Donald Hearn and Pauline Baker
// adapted by jph
package ch.alpine.tensor.ext;

import java.awt.Color;

/** standalone hsv to rgb conversion
 * 
 * <p>inspired by
 * <a href="https://reference.wolfram.com/language/ref/Hue.html">Hue</a> */
public enum Hue {
  ;
  /** when saturation is close or equal to zero, the rgb values equate to input val
   * 
   * @param hue is periodically mapped to [0, 1)
   * @param sat in [0, 1] as "saturation"
   * @param bri in [0, 1] as "brightness"
   * @param alpha in [0, 1]
   * @return same as Color.HSBtoRGB but with alpha
   * @see Color#HSBtoRGB(float, float, float) */
  public static Color of(double hue, double sat, double bri, double alpha) {
    if (!Double.isFinite(hue))
      throw new IllegalArgumentException("hue=" + hue);
    final double r;
    final double g;
    final double b;
    hue %= 1;
    if (hue < 0)
      hue += 1;
    hue *= 6;
    int i = (int) hue; // if isNaN(h) then i == 0
    double f = hue - i;
    double aa = bri * (1 - sat); // if s==0 then aa=v
    double bb = bri * (1 - sat * f); // if s==0 then bb=v
    double cc = bri * (1 - sat * (1 - f)); // if s==0 then cc=v
    switch (i) {
    case 0:
      r = bri;
      g = cc;
      b = aa;
      break;
    case 1:
      r = bb;
      g = bri;
      b = aa;
      break;
    case 2:
      r = aa;
      g = bri;
      b = cc;
      break;
    case 3:
      r = aa;
      g = bb;
      b = bri;
      break;
    case 4:
      r = cc;
      g = aa;
      b = bri;
      break;
    case 5:
    default:
      r = bri;
      g = aa;
      b = bb;
      break;
    }
    return new Color((float) r, (float) g, (float) b, (float) alpha);
  }
}

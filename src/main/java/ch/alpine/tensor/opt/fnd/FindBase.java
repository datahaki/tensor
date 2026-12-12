// code by jph, gemini
package ch.alpine.tensor.opt.fnd;

import java.io.Serializable;

import ch.alpine.tensor.DoubleScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.sca.Clip;

abstract class FindBase implements Serializable {
  private static final double RESPHI = 2.0 - 0.5 * (1.0 + Math.sqrt(5.0));
  private static final int MAX_ULP_RADIUS = 32;
  // ---
  private final ScalarUnaryOperator function;
  private final boolean max;

  protected FindBase(ScalarUnaryOperator function, boolean max) {
    this.function = function;
    this.max = max;
  }

  /** @param clip search interval
   * @return x inside clip so that function(x) == 0 with given chop accuracy
   * @throws Exception if function(clip.min()) and function(clip.max()) have the same sign unequal to zero */
  public Scalar inside(Clip clip) {
    return inside(clip.min().number().doubleValue(), clip.max().number().doubleValue());
  }

  private double eval(double x) {
    double raw = function.apply(DoubleScalar.of(x)).number().doubleValue();
    if (!Double.isFinite(raw))
      throw new ArithmeticException("Non-finite function value at x=" + x + ": " + raw);
    return max ? -raw : raw;
  }

  /** @param clip search interval
   * @param y0 == function(clip.min())
   * @param y1 == function(clip.max())
   * @return x inside clip so that function(x) == 0 with given chop accuracy
   * @throws Exception if function(clip.min()) and function(clip.max()) have the same sign unequal to zero */
  final Scalar inside(double lo, double hi) {
    double a = Math.min(lo, hi);
    double b = Math.max(lo, hi);
    if (!Double.isFinite(a) || !Double.isFinite(b))
      throw new IllegalArgumentException("Bounds must be finite: [" + lo + ", " + hi + "]");
    double minStep = 1e-16 * (b - a);
    double x = a + RESPHI * (b - a);
    double w = x;
    double v = x;
    double fx = eval(x);
    double fw = fx;
    double fv = fx;
    double d = 0.0;
    double e = 0.0;
    // Brent's method combines golden-section shrinkage (~0.618x/step, ~75 steps for
    // 53-bit IEEE double precision) with superlinear parabolic steps; 200 iterations is
    // well above typical convergence (~15-80 evaluations) while bounding worst-case
    // non-parabolic or oscillating inputs before refineUlp inspects local neighbors.
    for (int iter = 0; iter < 200; iter++) {
      double mid = 0.5 * (a + b);
      double tol1 = Math.max(4.0 * Math.ulp(x), minStep);
      double tol2 = 2.0 * tol1;
      if (Math.abs(x - mid) <= tol2 - 0.5 * (b - a))
        break;
      double p = 0.0;
      double q = 0.0;
      double r = 0.0;
      if (Math.abs(e) > tol1) {
        r = (x - w) * (fx - fv);
        q = (x - v) * (fx - fw);
        p = (x - v) * q - (x - w) * r;
        q = 2.0 * (q - r);
        if (q > 0.0)
          p = -p;
        else
          q = -q;
        r = e;
        e = d;
      }
      double u;
      if (Math.abs(p) < Math.abs(0.5 * q * r) && p > q * (a - x) && p < q * (b - x)) {
        d = p / q;
        u = x + d;
        if ((u - a) < tol2 || (b - u) < tol2)
          d = (x < mid) ? tol1 : -tol1;
      } else {
        e = (x >= mid) ? a - x : b - x;
        d = RESPHI * e;
      }
      u = Math.abs(d) >= tol1 ? x + d : x + (d >= 0.0 ? tol1 : -tol1);
      double fu = eval(u);
      if (fu <= fx) {
        if (u >= x)
          a = x;
        else
          b = x;
        v = w;
        fv = fw;
        w = x;
        fw = fx;
        x = u;
        fx = fu;
      } else {
        if (u < x)
          a = u;
        else
          b = u;
        if (fu <= fw || w == x) {
          v = w;
          fv = fw;
          w = u;
          fw = fu;
        } else if (fu <= fv || v == x || v == w) {
          v = u;
          fv = fu;
        }
      }
    }
    return refineUlp(x, fx, a, b);
  }

  // Sweeps at most 2 * MAX_ULP_RADIUS + 1 = 65 doubles around x, reusing fx at x
  // for at most 2 * MAX_ULP_RADIUS = 64 eval calls in the worst case.
  private Scalar refineUlp(double x, double fx, double a, double b) {
    double left = x;
    for (int i = 0; i < MAX_ULP_RADIUS && left > a; i++)
      left = Math.nextDown(left);
    double right = x;
    for (int i = 0; i < MAX_ULP_RADIUS && right < b; i++)
      right = Math.nextUp(right);
    double bestX = x;
    double bestF = fx;
    int tieCount = 0;
    for (double cur = left; cur <= right; cur = Math.nextUp(cur)) {
      double candF = cur == x ? fx : eval(cur);
      if (candF == bestF) {
        tieCount++;
        if (tieCount % 2 == 1)
          bestX = cur;
      } else if (candF < bestF) {
        bestX = cur;
        bestF = candF;
        tieCount = 1;
      }
      if (cur == Double.POSITIVE_INFINITY)
        break;
    }
    return DoubleScalar.of(bestX);
  }
}

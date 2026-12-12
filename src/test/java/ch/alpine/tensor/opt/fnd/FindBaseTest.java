// code by jph, gemini
package ch.alpine.tensor.opt.fnd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.DoubleScalar;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.tri.Cos;
import ch.alpine.tensor.sca.tri.Sin;
import test.wrap.SerializableQ;

class FindBaseTest {
  @Test
  void test() {
    SerializableQ.require(FindMaximum.of(Sin.FUNCTION));
    SerializableQ.require(FindMinimum.of(Cos.FUNCTION));
  }

  @Test
  void testVis() {
    assertFalse(Modifier.isPublic(FindBase.class.getModifiers()));
  }

  private static final class ConcreteFind extends FindBase {
    ConcreteFind(ScalarUnaryOperator function, boolean max) {
      super(function, max);
    }
  }

  @Test
  void testSharpVertexMinimumTightUlpAccuracy() {
    double target = 1.23456789;
    ScalarUnaryOperator f = x -> DoubleScalar.of(Math.abs(x.number().doubleValue() - target));
    FindBase finder = new ConcreteFind(f, false);
    double actual = finder.inside(Clips.interval(-5.0, 10.0)).number().doubleValue();
    assertEquals(target, actual, 16.0 * Math.ulp(target));
  }

  @Test
  void testSharpVertexMaximumTightUlpAccuracy() {
    double target = -4.5;
    ScalarUnaryOperator f = x -> DoubleScalar.of(-Math.abs(x.number().doubleValue() - target));
    FindBase finder = new ConcreteFind(f, true);
    double actual = finder.inside(-10.0, 0.0).number().doubleValue();
    assertEquals(target, actual, 16.0 * Math.ulp(target));
  }

  @Test
  void testAsymmetricQuarticMinimum() {
    ScalarUnaryOperator f = x -> {
      double d = x.number().doubleValue() + 1.5;
      return DoubleScalar.of(Math.pow(d, 4) + 0.5 * d * d + 2.0);
    };
    FindBase finder = new ConcreteFind(f, false);
    double actual = finder.inside(-5.0, 2.0).number().doubleValue();
    assertEquals(-1.5, actual, 1e-6);
  }

  @Test
  void testResultStaysStrictlyInsideClipBounds() {
    ScalarUnaryOperator f = x -> {
      double d = x.number().doubleValue() - 2.0;
      return DoubleScalar.of(d * d);
    };
    FindBase finder = new ConcreteFind(f, false);
    double lo = 1.0;
    double hi = 3.0;
    double actual = finder.inside(Clips.interval(lo, hi)).number().doubleValue();
    assertTrue(actual >= lo && actual <= hi);
  }

  @Test
  void testNaNThrows() {
    ScalarUnaryOperator f = x -> {
      double d = x.number().doubleValue();
      return DoubleScalar.of(d > 1.0 ? Double.NaN : d * d);
    };
    FindBase finder = new ConcreteFind(f, false);
    assertThrows(ArithmeticException.class, () -> finder.inside(-2.0, 5.0));
  }

  @Test
  void testPositiveInfinityThrows() {
    ScalarUnaryOperator f = x -> {
      double d = x.number().doubleValue();
      return DoubleScalar.of(d > 2.5 ? Double.POSITIVE_INFINITY : d * d);
    };
    FindBase finder = new ConcreteFind(f, false);
    assertThrows(ArithmeticException.class, () -> finder.inside(0.0, 10.0));
  }

  @Test
  void testNegativeInfinityThrows() {
    ScalarUnaryOperator f = x -> {
      double d = x.number().doubleValue();
      return DoubleScalar.of(d < -1.0 ? Double.NEGATIVE_INFINITY : -d * d);
    };
    FindBase finder = new ConcreteFind(f, true);
    assertThrows(ArithmeticException.class, () -> finder.inside(-5.0, 2.0));
  }

  @Test
  void testNonFiniteBoundsThrowIllegalArgument() {
    ScalarUnaryOperator f = x -> DoubleScalar.of(Math.pow(x.number().doubleValue(), 2));
    FindBase finder = new ConcreteFind(f, false);
    assertThrows(IllegalArgumentException.class, () -> finder.inside(Double.NEGATIVE_INFINITY, 1.0));
    assertThrows(IllegalArgumentException.class, () -> finder.inside(0.0, Double.POSITIVE_INFINITY));
    assertThrows(IllegalArgumentException.class, () -> finder.inside(Double.NaN, 1.0));
  }
}

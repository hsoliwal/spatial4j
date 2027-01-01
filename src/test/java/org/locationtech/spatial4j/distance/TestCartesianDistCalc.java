// SPDX-License-Identifier: Apache-2.0
package org.locationtech.spatial4j.distance;

import org.junit.Test;
import org.locationtech.spatial4j.shape.Point;
import org.locationtech.spatial4j.shape.impl.PointImpl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TestCartesianDistCalc {
  private final Point origin = new PointImpl(0, 0, null);

  @Test
  public void testDistanceAtExtremeScales() {
    for (int exponent : new int[] {600, -600, -538}) {
      double scale = Math.scalb(1.0, exponent);
      Point to = new PointImpl(3 * scale, -4 * scale, null);
      assertEquals(5 * scale, CartesianDistCalc.INSTANCE.distance(origin, to), 0.0);
      assertEquals(5 * scale, CartesianDistCalc.INSTANCE.distance(to, 0, 0), 0.0);
    }
  }

  @Test
  public void testWithinAtExtremeScales() {
    for (CartesianDistCalc calc : new CartesianDistCalc[] {
        CartesianDistCalc.INSTANCE, CartesianDistCalc.INSTANCE_SQUARED}) {
      for (int exponent : new int[] {600, -600, -538}) {
        double scale = Math.scalb(1.0, exponent);
        double x = 3 * scale, y = 4 * scale;
        assertFalse(calc.within(origin, x, y, Math.nextDown(5 * scale)));
        assertTrue(calc.within(origin, x, y, 5 * scale));
      }
    }
  }

  @Test
  public void testSquaredDistanceAndSegmentProjection() {
    CartesianDistCalc squared = CartesianDistCalc.INSTANCE_SQUARED;
    assertEquals(25, squared.distance(origin, 3, 4), 0.0);
    assertEquals(Double.POSITIVE_INFINITY, squared.distance(origin, 1e200, 0), 0.0);
    assertEquals(0, squared.distance(origin, 1e-200, 0), 0.0);
    assertEquals(9, squared.distanceToLineSegment(origin, -2, 3, 2, 3), 0.0);
    assertEquals(3, CartesianDistCalc.INSTANCE.distanceToLineSegment(origin, -2, 3, 2, 3), 0.0);
  }

  @Test
  public void testNonFiniteCoordinates() {
    CartesianDistCalc calc = CartesianDistCalc.INSTANCE;
    assertTrue(Double.isNaN(calc.distance(origin, Double.NaN, Double.POSITIVE_INFINITY)));
    assertFalse(calc.within(origin, Double.NaN, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY));
  }
}

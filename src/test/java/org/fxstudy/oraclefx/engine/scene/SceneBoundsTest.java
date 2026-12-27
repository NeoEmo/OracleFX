package org.fxstudy.oraclefx.engine.scene;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SceneBoundsTest {
    @Test
    void derivesEdgesAndCenterFromTopLeftSize() {
        SceneBounds bounds = new SceneBounds(10.0, 20.0, 80.0, 40.0);

        Assertions.assertEquals(90.0, bounds.right(), 1.0e-9);
        Assertions.assertEquals(60.0, bounds.bottom(), 1.0e-9);
        Assertions.assertEquals(50.0, bounds.centerX(), 1.0e-9);
        Assertions.assertEquals(40.0, bounds.centerY(), 1.0e-9);
    }

    @Test
    void buildsBoundsFromCenter() {
        SceneBounds bounds = SceneBounds.fromCenter(100.0, 50.0, 40.0, 20.0);

        Assertions.assertEquals(new SceneBounds(80.0, 40.0, 40.0, 20.0), bounds);
    }

    @Test
    void detectsPointsInsideAndOnBoundary() {
        SceneBounds bounds = new SceneBounds(10.0, 20.0, 80.0, 40.0);

        Assertions.assertTrue(bounds.contains(10.0, 20.0));
        Assertions.assertTrue(bounds.contains(90.0, 60.0));
        Assertions.assertTrue(bounds.contains(50.0, 40.0));
        Assertions.assertFalse(bounds.contains(9.99, 40.0));
        Assertions.assertFalse(bounds.contains(90.01, 40.0));
        Assertions.assertFalse(bounds.contains(50.0, 19.99));
        Assertions.assertFalse(bounds.contains(50.0, 60.01));
    }

    @Test
    void insetsAndTranslatesBounds() {
        SceneBounds bounds = new SceneBounds(10.0, 20.0, 80.0, 40.0);

        Assertions.assertEquals(new SceneBounds(14.0, 23.0, 72.0, 34.0), bounds.inset(4.0, 3.0));
        Assertions.assertEquals(new SceneBounds(15.0, 12.0, 80.0, 40.0), bounds.translated(5.0, -8.0));
    }

    @Test
    void rejectsNegativeOrNonFiniteGeometry() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneBounds(0.0, 0.0, -1.0, 10.0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneBounds(0.0, 0.0, 10.0, -1.0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneBounds(Double.NaN, 0.0, 10.0, 10.0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneBounds(
                0.0,
                0.0,
                Double.POSITIVE_INFINITY,
                10.0
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneBounds(10.0, 10.0, 20.0, 20.0)
            .inset(11.0, 0.0));
    }
}

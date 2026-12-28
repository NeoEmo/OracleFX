package org.fxstudy.oraclefx.engine.scene;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SceneGeometryTest {
    @Test
    void clampsValuesToClosedRange() {
        Assertions.assertEquals(0.0, SceneGeometry.clamp01(-0.5), 1.0e-9);
        Assertions.assertEquals(0.5, SceneGeometry.clamp01(0.5), 1.0e-9);
        Assertions.assertEquals(1.0, SceneGeometry.clamp01(2.0), 1.0e-9);
        Assertions.assertEquals(-10.0, SceneGeometry.clamp(-50.0, -10.0, 10.0), 1.0e-9);
        Assertions.assertEquals(7.0, SceneGeometry.clamp(7.0, -10.0, 10.0), 1.0e-9);
        Assertions.assertEquals(10.0, SceneGeometry.clamp(50.0, -10.0, 10.0), 1.0e-9);
        Assertions.assertThrows(IllegalArgumentException.class, () -> SceneGeometry.clamp(0.0, 1.0, -1.0));
    }

    @Test
    void interpolatesWithBoundedProgress() {
        Assertions.assertEquals(10.0, SceneGeometry.lerp(10.0, 20.0, 0.0), 1.0e-9);
        Assertions.assertEquals(15.0, SceneGeometry.lerp(10.0, 20.0, 0.5), 1.0e-9);
        Assertions.assertEquals(20.0, SceneGeometry.lerp(10.0, 20.0, 1.0), 1.0e-9);
        Assertions.assertEquals(10.0, SceneGeometry.lerp(10.0, 20.0, -1.0), 1.0e-9);
        Assertions.assertEquals(20.0, SceneGeometry.lerp(10.0, 20.0, 2.0), 1.0e-9);
    }

    @Test
    void computesBoundedInverseInterpolation() {
        Assertions.assertEquals(0.0, SceneGeometry.inverseLerp(10.0, 20.0, 0.0), 1.0e-9);
        Assertions.assertEquals(0.25, SceneGeometry.inverseLerp(10.0, 20.0, 12.5), 1.0e-9);
        Assertions.assertEquals(1.0, SceneGeometry.inverseLerp(10.0, 20.0, 40.0), 1.0e-9);
        Assertions.assertEquals(1.0, SceneGeometry.inverseLerp(20.0, 20.0, 20.0), 1.0e-9);
        Assertions.assertEquals(0.0, SceneGeometry.inverseLerp(20.0, 20.0, 19.9), 1.0e-9);
    }

    @Test
    void smoothStepIsMonotonicAndSymmetric() {
        Assertions.assertEquals(0.0, SceneGeometry.smoothStep(-1.0), 1.0e-9);
        Assertions.assertEquals(0.0, SceneGeometry.smoothStep(0.0), 1.0e-9);
        Assertions.assertEquals(0.5, SceneGeometry.smoothStep(0.5), 1.0e-9);
        Assertions.assertEquals(1.0, SceneGeometry.smoothStep(1.0), 1.0e-9);
        Assertions.assertEquals(1.0, SceneGeometry.smoothStep(2.0), 1.0e-9);
        Assertions.assertTrue(SceneGeometry.smoothStep(0.25) < SceneGeometry.smoothStep(0.5));
        Assertions.assertEquals(1.0, SceneGeometry.smoothStep(0.25) + SceneGeometry.smoothStep(1.0 - 0.25), 1.0e-9);
    }

    @Test
    void smoothStepAcrossEdgesMatchesExistingSceneMathContract() {
        Assertions.assertEquals(0.0, SceneGeometry.smoothStep(0.0, 1.0, -1.0), 1.0e-9);
        Assertions.assertEquals(0.0, SceneGeometry.smoothStep(0.0, 1.0, 0.0), 1.0e-9);
        Assertions.assertEquals(0.5, SceneGeometry.smoothStep(0.0, 1.0, 0.5), 1.0e-9);
        Assertions.assertEquals(1.0, SceneGeometry.smoothStep(0.0, 1.0, 1.0), 1.0e-9);
        Assertions.assertEquals(1.0, SceneGeometry.smoothStep(0.0, 1.0, 2.0), 1.0e-9);
        Assertions.assertEquals(1.0, SceneGeometry.smoothStep(1.0, 1.0, 1.0), 1.0e-9);
        Assertions.assertEquals(0.0, SceneGeometry.smoothStep(1.0, 1.0, 0.9), 1.0e-9);
    }

    @Test
    void placesPointsOnCircleByDegrees() {
        ScenePoint right = SceneGeometry.pointOnCircle(10.0, 20.0, 5.0, 0.0);
        ScenePoint down = SceneGeometry.pointOnCircle(10.0, 20.0, 5.0, 90.0);
        ScenePoint left = SceneGeometry.pointOnCircle(10.0, 20.0, 5.0, 180.0);
        ScenePoint up = SceneGeometry.pointOnCircle(10.0, 20.0, 5.0, 270.0);

        Assertions.assertEquals(15.0, right.pointX(), 1.0e-9);
        Assertions.assertEquals(20.0, right.pointY(), 1.0e-9);
        Assertions.assertEquals(10.0, down.pointX(), 1.0e-9);
        Assertions.assertEquals(25.0, down.pointY(), 1.0e-9);
        Assertions.assertEquals(5.0, left.pointX(), 1.0e-9);
        Assertions.assertEquals(20.0, left.pointY(), 1.0e-9);
        Assertions.assertEquals(10.0, up.pointX(), 1.0e-9);
        Assertions.assertEquals(15.0, up.pointY(), 1.0e-9);
    }
}

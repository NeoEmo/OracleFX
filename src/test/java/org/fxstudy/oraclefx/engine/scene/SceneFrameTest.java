package org.fxstudy.oraclefx.engine.scene;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SceneFrameTest {
    @Test
    void holdsCanvasSizeAndElapsedTime() {
        SceneFrame frame = new SceneFrame(320.0, 180.0, 1.25);

        Assertions.assertEquals(320.0, frame.width(), 1.0e-9);
        Assertions.assertEquals(180.0, frame.height(), 1.0e-9);
        Assertions.assertEquals(1.25, frame.elapsedSeconds(), 1.0e-9);
        Assertions.assertTrue(frame.hasArea());
    }

    @Test
    void createsStaticFrameAtZeroTime() {
        SceneFrame frame = SceneFrame.of(640.0, 480.0);

        Assertions.assertEquals(new SceneFrame(640.0, 480.0, 0.0), frame);
        Assertions.assertTrue(frame.hasArea());
        Assertions.assertFalse(SceneFrame.of(0.0, 480.0).hasArea());
        Assertions.assertFalse(SceneFrame.of(640.0, 0.0).hasArea());
    }

    @Test
    void rejectsInvalidFrameValues() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneFrame(-1.0, 10.0, 0.0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneFrame(10.0, -1.0, 0.0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneFrame(10.0, 10.0, -0.1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneFrame(Double.NaN, 10.0, 0.0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneFrame(10.0, 10.0, Double.NaN));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneFrame(
                Double.POSITIVE_INFINITY,
                10.0,
                0.0
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneFrame(
                10.0,
                Double.POSITIVE_INFINITY,
                0.0
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SceneFrame(
                10.0,
                10.0,
                Double.POSITIVE_INFINITY
        ));
    }
}

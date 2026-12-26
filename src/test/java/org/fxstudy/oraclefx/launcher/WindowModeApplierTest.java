package org.fxstudy.oraclefx.launcher;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class WindowModeApplierTest {
    private static final double MIN_WIDTH = 1180.0;
    private static final double MIN_HEIGHT = 720.0;

    @Test
    void centersPresetInsideVisualBounds() {
        WindowModeApplier.WindowBounds bounds =
                WindowModeApplier.computeWindowBounds(1280.0, 720.0, MIN_WIDTH, MIN_HEIGHT, 0.0, 0.0, 1920.0, 1080.0);

        Assertions.assertEquals(1280.0, bounds.width());
        Assertions.assertEquals(720.0, bounds.height());
        Assertions.assertEquals(320.0, bounds.x());
        Assertions.assertEquals(180.0, bounds.y());
    }

    @Test
    void clampsPresetToVisualBoundsWhenScreenIsSmaller() {
        WindowModeApplier.WindowBounds bounds =
                WindowModeApplier.computeWindowBounds(1920.0, 1080.0, MIN_WIDTH, MIN_HEIGHT, 0.0, 0.0, 1366.0, 728.0);

        Assertions.assertEquals(1366.0, bounds.width());
        Assertions.assertEquals(728.0, bounds.height());
        Assertions.assertEquals(0.0, bounds.x());
        Assertions.assertEquals(0.0, bounds.y());
    }

    @Test
    void clampsMinimumSizeToVisualBoundsWhenWorkAreaIsTiny() {
        WindowModeApplier.WindowBounds bounds =
                WindowModeApplier.computeWindowBounds(1920.0, 1080.0, MIN_WIDTH, MIN_HEIGHT, 0.0, 0.0, 1024.0, 600.0);

        Assertions.assertEquals(1024.0, bounds.width());
        Assertions.assertEquals(600.0, bounds.height());
        Assertions.assertEquals(0.0, bounds.x());
        Assertions.assertEquals(0.0, bounds.y());
    }

    @Test
    void enforcesMinimumWindowSizeWhenPresetIsSmaller() {
        WindowModeApplier.WindowBounds bounds =
                WindowModeApplier.computeWindowBounds(800.0, 500.0, MIN_WIDTH, MIN_HEIGHT, 0.0, 0.0, 1920.0, 1080.0);

        Assertions.assertEquals(MIN_WIDTH, bounds.width());
        Assertions.assertEquals(MIN_HEIGHT, bounds.height());
        Assertions.assertEquals(370.0, bounds.x());
        Assertions.assertEquals(180.0, bounds.y());
    }

    @Test
    void centersRelativeToSecondaryScreenVisualBounds() {
        WindowModeApplier.WindowBounds bounds =
                WindowModeApplier.computeWindowBounds(
                        1280.0,
                        720.0,
                        MIN_WIDTH,
                        MIN_HEIGHT,
                        1920.0,
                        40.0,
                        1920.0,
                        1040.0
        );

        Assertions.assertEquals(1280.0, bounds.width());
        Assertions.assertEquals(720.0, bounds.height());
        Assertions.assertEquals(2240.0, bounds.x());
        Assertions.assertEquals(200.0, bounds.y());
    }

    @Test
    void rejectsNullStage() {
        Assertions.assertThrows(NullPointerException.class, () -> new WindowModeApplier(null));
    }
}

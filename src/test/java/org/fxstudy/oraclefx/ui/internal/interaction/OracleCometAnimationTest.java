package org.fxstudy.oraclefx.ui.internal.interaction;

import java.util.random.RandomGenerator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OracleCometAnimationTest {
    @Test
    void followsConfiguredTrajectoryAndFinishesAfterDuration() {
        OracleCometAnimation comet = new OracleCometAnimation(2.0);

        Assertions.assertFalse(comet.isActive());
        comet.launch(10.0, 0.1, 0.2, 0.7, 0.5);

        Assertions.assertTrue(comet.isActive());
        Assertions.assertEquals(0.0, comet.progress(10.0), 1.0e-9);
        Assertions.assertEquals(0.1 * 1000.0, comet.positionX(10.0, 1000.0), 1.0e-9);
        Assertions.assertEquals(0.2 * 500.0, comet.positionY(10.0, 500.0), 1.0e-9);

        Assertions.assertTrue(comet.update(11.0));
        Assertions.assertEquals(0.5, comet.progress(11.0), 1.0e-9);
        Assertions.assertEquals(0.4 * 1000.0, comet.positionX(11.0, 1000.0), 1.0e-9);
        Assertions.assertEquals(0.35 * 500.0, comet.positionY(11.0, 500.0), 1.0e-9);
        Assertions.assertTrue(comet.opacity(11.0) > 0.0);

        Assertions.assertFalse(comet.update(12.0));
        Assertions.assertFalse(comet.isActive());
        Assertions.assertEquals(0.0, comet.opacity(12.0), 1.0e-9);
    }

    @Test
    void randomLaunchStaysWithinSceneBoundsAndCanBeCancelled() {
        OracleCometAnimation comet = new OracleCometAnimation();
        comet.launch(3.0, new FixedRandom(0));

        Assertions.assertTrue(comet.isActive());
        Assertions.assertTrue(comet.startX() >= 0.0 && comet.startX() <= 1.0);
        Assertions.assertTrue(comet.startY() >= 0.0 && comet.startY() <= 1.0);
        Assertions.assertTrue(comet.endX() >= 0.0 && comet.endX() <= 1.0);
        Assertions.assertTrue(comet.endY() >= 0.0 && comet.endY() <= 1.0);
        Assertions.assertTrue(comet.endX() > comet.startX());
        Assertions.assertTrue(comet.opacity(3.0) >= 0.0 && comet.opacity(3.0) <= 1.0);

        comet.cancel();
        Assertions.assertFalse(comet.isActive());
        Assertions.assertEquals(0.0, comet.opacity(3.0), 1.0e-9);
    }

    @Test
    void validatesConstructionAndLaunchArguments() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new OracleCometAnimation(0.0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new OracleCometAnimation(-1.0));
        OracleCometAnimation comet = new OracleCometAnimation();
        Assertions.assertThrows(NullPointerException.class, () -> comet.launch(0.0, null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> comet.launch(0.0, Double.NaN, 0.1, 0.5, 0.5));
        Assertions.assertThrows(IllegalArgumentException.class, () -> comet.launch(0.0, 0.9, 0.5, 0.1, 0.5));
    }

    private static final class FixedRandom implements RandomGenerator {
        private final int value;

        private FixedRandom(int value) {
            this.value = value;
        }

        @Override
        public long nextLong() {
            return value;
        }

        @Override
        public double nextDouble() {
            return 0.25;
        }

        @Override
        public int nextInt(int bound) {
            return Math.floorMod(value, bound);
        }
    }
}

package org.fxstudy.oraclefx.ui.internal.interaction;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.random.RandomGenerator;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OracleSpiderLogicTest {
    @Test
    void appearsInDetailedAfterRandomIntervalAndStaysSingle() {
        ManualClock clock = new ManualClock(1_000L);
        ControlledRandom random = new ControlledRandom(0.0, 0.25, 0.5, 0.5);
        OracleSpiderLogic spider = new OracleSpiderLogic(clock::millis, random);

        Assertions.assertEquals(31_000L, spider.nextAppearanceMillis());
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertFalse(spider.isVisible());

        clock.advance(29_999L);
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertFalse(spider.isVisible());

        clock.advance(1L);
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertTrue(spider.isVisible());
        Assertions.assertFalse(spider.isRunningAway());
        double spiderX = spider.x();
        double spiderY = spider.y();
        Assertions.assertTrue(spiderX >= 80.0 && spiderX <= 706.0);
        Assertions.assertTrue(spiderY >= 230.0 && spiderY <= 580.0);

        clock.advance(10_000L);
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertTrue(spider.isVisible());
        Assertions.assertEquals(spiderX, spider.x(), 1.0e-9);
        Assertions.assertEquals(spiderY, spider.y(), 1.0e-9);

        clock.advance(240L);
        Assertions.assertEquals(1.0, spider.opacity(), 1.0e-9);
    }

    @Test
    void randomIntervalStaysWithinThirtyToNinetySeconds() {
        ManualClock clock = new ManualClock(0L);
        OracleSpiderLogic minimum = new OracleSpiderLogic(clock::millis, new ControlledRandom(0.0));
        OracleSpiderLogic maximum = new OracleSpiderLogic(clock::millis, new ControlledRandom(0.999_999));

        Assertions.assertEquals(30_000L, minimum.nextAppearanceMillis());
        Assertions.assertEquals(90_000L, maximum.nextAppearanceMillis());
        Assertions.assertEquals(OracleSpiderLogic.MIN_APPEARANCE_INTERVAL_MILLIS, minimum.appearanceIntervalMillis());
        Assertions.assertEquals(OracleSpiderLogic.MAX_APPEARANCE_INTERVAL_MILLIS, maximum.appearanceIntervalMillis());
    }

    @Test
    void fastVariantAndDisabledBackgroundEventsNeverShowSpider() {
        ManualClock clock = new ManualClock(0L);
        OracleSpiderLogic spider = new OracleSpiderLogic(clock::millis, new ControlledRandom(0.0));

        clock.advance(120_000L);
        spider.update(OracleVariant.FAST, true, false);
        Assertions.assertFalse(spider.isVisible());

        spider.update(OracleVariant.DETAILED, false, false);
        clock.advance(120_000L);
        spider.update(OracleVariant.DETAILED, false, false);
        Assertions.assertFalse(spider.isVisible());

        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertFalse(spider.isVisible());
        clock.advance(30_000L);
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertTrue(spider.isVisible());
    }

    @Test
    void disablingBackgroundEventsOrSwitchingToFastHidesVisibleSpider() {
        ManualClock clock = new ManualClock(0L);
        OracleSpiderLogic spider = new OracleSpiderLogic(clock::millis, new ControlledRandom(0.0, 0.25, 0.5, 0.5));
        clock.advance(30_000L);
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertTrue(spider.isVisible());

        spider.update(OracleVariant.DETAILED, false, false);
        Assertions.assertFalse(spider.isVisible());
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertFalse(spider.isVisible());
        clock.advance(29_999L);
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertFalse(spider.isVisible());
        clock.advance(1L);
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertTrue(spider.isVisible());

        spider.update(OracleVariant.FAST, true, false);
        Assertions.assertFalse(spider.isVisible());
    }

    @Test
    void blockedScenePreventsAppearanceAndHidesVisibleSpider() {
        ManualClock clock = new ManualClock(0L);
        OracleSpiderLogic spider = new OracleSpiderLogic(clock::millis, new ControlledRandom(0.0));
        clock.advance(30_000L);
        spider.update(OracleVariant.DETAILED, true, true);
        Assertions.assertFalse(spider.isVisible());

        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertFalse(spider.isVisible());
        clock.advance(29_999L);
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertFalse(spider.isVisible());
        clock.advance(1L);
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertTrue(spider.isVisible());

        spider.update(OracleVariant.DETAILED, true, true);
        Assertions.assertFalse(spider.isVisible());
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertFalse(spider.isVisible());
        clock.advance(30_000L);
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertTrue(spider.isVisible());
    }

    @Test
    void clickInsideHitAreaStartsRunAwayAndOutsideDoesNotIntercept() {
        ManualClock clock = new ManualClock(0L);
        OracleSpiderLogic spider = new OracleSpiderLogic(clock::millis, new ControlledRandom(0.0, 0.25, 0.5, 0.5));
        clock.advance(30_000L);
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertTrue(spider.isVisible());
        double spiderX = spider.x();
        double spiderY = spider.y();

        Assertions.assertFalse(spider.tryRunAway(spiderX + OracleSpiderLogic.HIT_RADIUS_LOGICAL + 10.0, spiderY));
        Assertions.assertFalse(spider.tryRunAway(50.0, 50.0));
        Assertions.assertFalse(spider.isRunningAway());
        Assertions.assertTrue(spider.isVisible());

        Assertions.assertTrue(spider.tryRunAway(spiderX, spiderY));
        Assertions.assertTrue(spider.isRunningAway());
        Assertions.assertTrue(spider.isVisible());
        clock.advance(600L);
        Assertions.assertTrue(spider.x() < spiderX);
        Assertions.assertTrue(spider.y() < spiderY);
        Assertions.assertTrue(spider.opacity() > 0.0);
        Assertions.assertFalse(spider.tryRunAway(spider.x(), spider.y()));

        clock.advance(300L);
        Assertions.assertEquals(1.0, spider.runAwayProgress(), 1.0e-9);
        Assertions.assertEquals(0.0, spider.opacity(), 1.0e-9);
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertFalse(spider.isVisible());
        Assertions.assertFalse(spider.isRunningAway());
        long nextAfterEscape =
                30_000L
                + OracleSpiderLogic.RUN_AWAY_DURATION_MILLIS
                + OracleSpiderLogic.MIN_APPEARANCE_INTERVAL_MILLIS;
        Assertions.assertEquals(nextAfterEscape, spider.nextAppearanceMillis());
    }

    @Test
    void cancelHidesSpiderAndReschedulesFromCurrentTime() {
        ManualClock clock = new ManualClock(0L);
        OracleSpiderLogic spider = new OracleSpiderLogic(clock::millis, new ControlledRandom(0.0, 0.25, 0.5, 0.5));
        clock.advance(30_000L);
        spider.update(OracleVariant.DETAILED, true, false);
        Assertions.assertTrue(spider.isVisible());

        clock.advance(5_000L);
        spider.cancel();
        Assertions.assertFalse(spider.isVisible());
        Assertions.assertFalse(spider.isRunningAway());
        Assertions.assertEquals(65_000L, spider.nextAppearanceMillis());
    }

    @Test
    void validatesDependenciesAndCoordinates() {
        ManualClock clock = new ManualClock(0L);
        ControlledRandom random = new ControlledRandom(0.5);
        OracleSpiderLogic spider = new OracleSpiderLogic(clock::millis, random);

        Assertions.assertThrows(NullPointerException.class, () -> new OracleSpiderLogic(null, random));
        Assertions.assertThrows(NullPointerException.class, () -> new OracleSpiderLogic(clock::millis, null));
        Assertions.assertThrows(NullPointerException.class, () -> spider.update(null, true, false));
        Assertions.assertFalse(spider.tryRunAway(Double.NaN, 300.0));
        Assertions.assertFalse(spider.tryRunAway(100.0, Double.NaN));
    }

    private static final class ManualClock {
        private long millis;

        private ManualClock(long millis) {
            this.millis = millis;
        }

        long millis() {
            return millis;
        }

        void advance(long deltaMillis) {
            millis += deltaMillis;
        }
    }

    private static final class ControlledRandom implements RandomGenerator {
        private final Deque<Double> values = new ArrayDeque<>();
        private double currentValue;

        private ControlledRandom(double... doubles) {
            for (double value : doubles) {
                values.addLast(value);
            }
        }

        @Override
        public long nextLong() {
            return Double.doubleToLongBits(currentValue);
        }

        @Override
        public double nextDouble() {
            currentValue = values.isEmpty() ? 0.0 : values.removeFirst();
            return currentValue;
        }

        @Override
        public int nextInt(int bound) {
            return Math.floorMod((int) (currentValue * bound), bound);
        }
    }
}

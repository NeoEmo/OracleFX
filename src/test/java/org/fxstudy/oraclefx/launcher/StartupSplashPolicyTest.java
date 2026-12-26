package org.fxstudy.oraclefx.launcher;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class StartupSplashPolicyTest {
    private static final long STARTED_AT_NANOS = 10_000_000_000L;

    @Test
    void thresholdIsExactly300Milliseconds() {
        Assertions.assertEquals(TimeUnit.MILLISECONDS.toNanos(300L), StartupSplashPolicy.DEFAULT_THRESHOLD_NANOS);
    }

    @Test
    void fastStartupNeverShowsSplashEvenAfterThreshold() {
        StartupSplashPolicy policy = new StartupSplashPolicy(STARTED_AT_NANOS);
        policy.markFinished(STARTED_AT_NANOS + TimeUnit.MILLISECONDS.toNanos(50L));

        Assertions.assertFalse(policy.shouldShowNow(STARTED_AT_NANOS + TimeUnit.MILLISECONDS.toNanos(400L)));
        Assertions.assertFalse(policy.shouldShowNow(STARTED_AT_NANOS + TimeUnit.SECONDS.toNanos(5L)));
        Assertions.assertFalse(policy.isShown());
        Assertions.assertTrue(policy.isFinished());
    }

    @Test
    void splashShowsOnlyStrictlyAfter300Milliseconds() {
        StartupSplashPolicy policy = new StartupSplashPolicy(STARTED_AT_NANOS);

        Assertions.assertFalse(policy.shouldShowNow(STARTED_AT_NANOS));
        Assertions.assertFalse(policy.shouldShowNow(STARTED_AT_NANOS + TimeUnit.MILLISECONDS.toNanos(299L)));
        Assertions.assertFalse(policy.shouldShowNow(STARTED_AT_NANOS + TimeUnit.MILLISECONDS.toNanos(300L)));
        Assertions.assertFalse(policy.isShown());

        Assertions.assertTrue(policy.shouldShowNow(STARTED_AT_NANOS + TimeUnit.MILLISECONDS.toNanos(300L) + 1L));
        Assertions.assertTrue(policy.isShown());
        Assertions.assertFalse(
                policy.shouldShowNow(STARTED_AT_NANOS + TimeUnit.SECONDS.toNanos(1L)),
                "решение о показе принимается один раз"
        );
    }

    @Test
    void remainingDelayCountsDownToThresholdWithoutWaiting() {
        StartupSplashPolicy policy = new StartupSplashPolicy(STARTED_AT_NANOS);
        long thresholdNanos = StartupSplashPolicy.DEFAULT_THRESHOLD_NANOS;

        Assertions.assertEquals(thresholdNanos + 1L, policy.remainingDelayNanos(STARTED_AT_NANOS));
        Assertions.assertEquals(
                TimeUnit.MILLISECONDS.toNanos(150L) + 1L,
                policy.remainingDelayNanos(STARTED_AT_NANOS + TimeUnit.MILLISECONDS.toNanos(150L))
        );
        Assertions.assertEquals(
                0L,
                policy.remainingDelayNanos(STARTED_AT_NANOS + TimeUnit.MILLISECONDS.toNanos(300L) + 1L)
        );
        Assertions.assertFalse(policy.shouldShowNow(STARTED_AT_NANOS + TimeUnit.MILLISECONDS.toNanos(150L)));
        Assertions.assertTrue(policy.shouldShowNow(STARTED_AT_NANOS + TimeUnit.MILLISECONDS.toNanos(300L) + 1L));
        policy.markFinished(STARTED_AT_NANOS + TimeUnit.MILLISECONDS.toNanos(400L));
        Assertions.assertEquals(0L, policy.remainingDelayNanos(STARTED_AT_NANOS + TimeUnit.MILLISECONDS.toNanos(500L)));
    }

    @Test
    void rejectsNegativeThreshold() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new StartupSplashPolicy(STARTED_AT_NANOS, -1L));
    }
}

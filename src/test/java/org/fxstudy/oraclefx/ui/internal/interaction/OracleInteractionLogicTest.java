package org.fxstudy.oraclefx.ui.internal.interaction;

import java.util.Optional;
import java.util.random.RandomGenerator;
import org.fxstudy.oraclefx.logic.service.i18n.OracleInteractionSubject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OracleInteractionLogicTest {
    @Test
    void respectsReactionCooldownBetweenClicks() {
        ManualClock clock = new ManualClock(1_000L);
        OracleInteractionLogic logic = new OracleInteractionLogic(clock::millis, new FixedRandom(2));

        Optional<OracleReaction> first =
                logic.tryReaction(OracleInteractionSubject.ORACLE, true, false, MessagesTestSupport.VARIANT_COUNT);
        Assertions.assertEquals(Optional.of(new OracleReaction(OracleInteractionSubject.ORACLE, 2)), first);
        Assertions.assertTrue(logic.isReactionOnCooldown());

        clock.advance(1_499L);
        Assertions.assertEquals(
                Optional.empty(),
                logic.tryReaction(OracleInteractionSubject.CRYSTAL_BALL, true, false, 3)
        );

        clock.advance(1L);
        Optional<OracleReaction> afterCooldown =
                logic.tryReaction(OracleInteractionSubject.CRYSTAL_BALL, true, false, 3);
        Assertions.assertEquals(
                Optional.of(new OracleReaction(OracleInteractionSubject.CRYSTAL_BALL, 2)),
                afterCooldown
        );
        Assertions.assertEquals(OracleInteractionLogic.DEFAULT_REACTION_COOLDOWN_MILLIS, 1_500L);
    }

    @Test
    void disabledOrBlockedReactionDoesNotStartCooldown() {
        ManualClock clock = new ManualClock(5_000L);
        OracleInteractionLogic logic = new OracleInteractionLogic(clock::millis, new FixedRandom(0));

        Assertions.assertEquals(Optional.empty(), logic.tryReaction(OracleInteractionSubject.ORACLE, false, false, 3));
        Assertions.assertEquals(Optional.empty(), logic.tryReaction(OracleInteractionSubject.ORACLE, true, true, 3));
        Assertions.assertFalse(logic.isReactionOnCooldown());
        Assertions.assertEquals(
                Optional.of(new OracleReaction(OracleInteractionSubject.ORACLE, 0)),
                logic.tryReaction(OracleInteractionSubject.ORACLE, true, false, 3)
        );
    }

    @Test
    void cometRequiresEnabledBackgroundEventsAndUnblockedScene() {
        OracleInteractionLogic logic = new OracleInteractionLogic(() -> 0L, new FixedRandom(1));

        Assertions.assertTrue(logic.tryComet(true, false));
        Assertions.assertFalse(logic.tryComet(false, false));
        Assertions.assertFalse(logic.tryComet(true, true));
        Assertions.assertFalse(logic.tryComet(false, true));
    }

    @Test
    void validatesVariantsCooldownAndNullSubject() {
        OracleInteractionLogic logic = new OracleInteractionLogic(() -> 0L, new FixedRandom(0));

        Assertions.assertThrows(NullPointerException.class, () -> logic.tryReaction(null, true, false, 3));
        Assertions.assertThrows(IllegalArgumentException.class, () -> logic.tryReaction(
                OracleInteractionSubject.ORACLE,
                true,
                false,
                0
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new OracleInteractionLogic(
                () -> 0L,
                new FixedRandom(0),
                0L
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new OracleInteractionLogic(null, new FixedRandom(0)));
        Assertions.assertThrows(NullPointerException.class, () -> new OracleInteractionLogic(() -> 0L, null));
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
        public int nextInt(int bound) {
            return Math.floorMod(value, bound);
        }
    }

    private static final class MessagesTestSupport {
        private static final int VARIANT_COUNT = 3;

        private MessagesTestSupport() {
        }
    }
}

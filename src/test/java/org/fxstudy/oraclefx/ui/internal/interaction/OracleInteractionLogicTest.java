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

        Optional<OracleReaction> first = logic.tryReaction(OracleInteractionSubject.ORACLE, true);
        Assertions.assertEquals(Optional.of(new OracleReaction(OracleInteractionSubject.ORACLE, 2)), first);
        Assertions.assertTrue(logic.isReactionOnCooldown());

        clock.advance(1_499L);
        Assertions.assertEquals(Optional.empty(), logic.tryReaction(OracleInteractionSubject.CRYSTAL_BALL, true));

        clock.advance(1L);
        Optional<OracleReaction> afterCooldown = logic.tryReaction(OracleInteractionSubject.CRYSTAL_BALL, true);
        Assertions.assertEquals(
                Optional.of(new OracleReaction(OracleInteractionSubject.CRYSTAL_BALL, 2)),
                afterCooldown
        );
        Assertions.assertEquals(OracleInteractionLogic.DEFAULT_REACTION_COOLDOWN_MILLIS, 1_500L);
    }

    @Test
    void disabledReactionDoesNotStartCooldown() {
        ManualClock clock = new ManualClock(5_000L);
        OracleInteractionLogic logic = new OracleInteractionLogic(clock::millis, new FixedRandom(0));

        Assertions.assertEquals(Optional.empty(), logic.tryReaction(OracleInteractionSubject.ORACLE, false));
        Assertions.assertFalse(logic.isReactionOnCooldown());
        Assertions.assertEquals(
                Optional.of(new OracleReaction(OracleInteractionSubject.ORACLE, 0)),
                logic.tryReaction(OracleInteractionSubject.ORACLE, true)
        );
    }

    @Test
    void cometRequiresEnabledBackgroundEvents() {
        OracleInteractionLogic logic = new OracleInteractionLogic(() -> 0L, new FixedRandom(1));

        Assertions.assertTrue(logic.tryComet(true));
        Assertions.assertFalse(logic.tryComet(false));
    }

    @Test
    void validatesCooldownNullSubjectAndReactionVariantRange() {
        OracleInteractionLogic logic = new OracleInteractionLogic(() -> 0L, new FixedRandom(0));

        Assertions.assertThrows(NullPointerException.class, () -> logic.tryReaction(null, true));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new OracleInteractionLogic(
                () -> 0L,
                new FixedRandom(0),
                0L
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new OracleInteractionLogic(null, new FixedRandom(0)));
        Assertions.assertThrows(NullPointerException.class, () -> new OracleInteractionLogic(() -> 0L, null));
        Assertions.assertThrows(NullPointerException.class, () -> new OracleReaction(null, 0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new OracleReaction(
                OracleInteractionSubject.ORACLE,
                -1
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new OracleReaction(
                OracleInteractionSubject.ORACLE,
                OracleInteractionSubject.VARIANT_COUNT
        ));
        Assertions.assertEquals(
                OracleInteractionSubject.VARIANT_COUNT - 1,
                new OracleReaction(OracleInteractionSubject.ORACLE, OracleInteractionSubject.VARIANT_COUNT - 1).variantIndex()
        );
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
}

package org.fxstudy.oraclefx.controller;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class RevealCoordinatorTest {
    @Test
    void completesOnlyAfterFlipAndNameFinishInEitherOrder() {
        AtomicInteger completionCount = new AtomicInteger();
        RevealCoordinator flipFirst = new RevealCoordinator(completionCount::incrementAndGet);

        flipFirst.markFlipFinished();
        Assertions.assertEquals(0, completionCount.get());
        flipFirst.markNameFinished();
        Assertions.assertEquals(1, completionCount.get());

        RevealCoordinator nameFirst = new RevealCoordinator(completionCount::incrementAndGet);
        nameFirst.markNameFinished();
        Assertions.assertEquals(1, completionCount.get());
        nameFirst.markFlipFinished();
        Assertions.assertEquals(2, completionCount.get());
    }

    @Test
    void completesOnlyOnceEvenWhenCallbacksRepeat() {
        AtomicInteger completionCount = new AtomicInteger();
        RevealCoordinator coordinator = new RevealCoordinator(completionCount::incrementAndGet);

        coordinator.markFlipFinished();
        coordinator.markFlipFinished();
        coordinator.markNameFinished();
        coordinator.markFlipFinished();
        coordinator.markNameFinished();

        Assertions.assertEquals(1, completionCount.get());
    }

    @Test
    void rejectsNullCompletion() {
        Assertions.assertThrows(NullPointerException.class, () -> new RevealCoordinator(null));
    }
}

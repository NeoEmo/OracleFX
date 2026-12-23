package org.fxstudy.oraclefx.controller;

import java.util.Objects;

/**
 * Барьер завершения раскрытия карты: ждёт завершения переворота и печати
 * названия, после чего один раз запускает завершающее действие.
 */
final class RevealCoordinator {
    private final Runnable onBothFinished;
    private boolean isFlipFinished;
    private boolean isNameFinished;
    private boolean isCompleted;

    RevealCoordinator(Runnable onBothFinished) {
        this.onBothFinished = Objects.requireNonNull(onBothFinished, "onBothFinished");
    }

    void markFlipFinished() {
        isFlipFinished = true;
        completeIfReady();
    }

    void markNameFinished() {
        isNameFinished = true;
        completeIfReady();
    }

    private void completeIfReady() {
        if (isCompleted || !isFlipFinished || !isNameFinished) {
            return;
        }
        isCompleted = true;
        onBothFinished.run();
    }
}

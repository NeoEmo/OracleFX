package org.fxstudy.oraclefx.ui.internal.interaction;

/**
 * Управляемые часы для модульных тестов интерактивного слоя Оракула.
 */
final class ManualClock {
    private long millis;

    ManualClock(long millis) {
        this.millis = millis;
    }

    long millis() {
        return millis;
    }

    void advance(long deltaMillis) {
        millis += deltaMillis;
    }
}

package org.fxstudy.oraclefx.audio;

import java.util.function.DoubleConsumer;

/**
 * Планировщик плавного затухания звука перемешивания; в приложении работает
 * на JavaFX {@code Timeline}, в тестах подменяется ручным управлением.
 */
interface ShuffleFadeScheduler {
    void startFade(double durationSeconds, DoubleConsumer onProgress, Runnable onFinished);

    void cancelFade();
}

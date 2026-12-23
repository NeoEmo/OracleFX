package org.fxstudy.oraclefx.audio;

import java.util.function.DoubleConsumer;

/**
 * Планировщик плавного появления и crossfade музыки; в приложении работает
 * на JavaFX {@code Timeline}, в тестах подменяется ручным управлением.
 */
interface MusicFadeScheduler {
    void startFade(double durationSeconds, DoubleConsumer onProgress, Runnable onFinished);

    void cancelFade();
}

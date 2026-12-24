package org.fxstudy.oraclefx.audio.internal;

import java.util.function.DoubleConsumer;

/**
 * Общий планировщик плавных переходов громкости (появление и crossfade музыки,
 * затухание звука перемешивания); в приложении работает на JavaFX
 * {@code Timeline}, в тестах подменяется ручным управлением.
 */
public interface FadeScheduler {
    void startFade(double durationSeconds, DoubleConsumer onProgress, Runnable onFinished);

    void cancelFade();
}

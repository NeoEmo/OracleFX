package org.fxstudy.oraclefx.audio;

import java.util.function.DoubleConsumer;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

/**
 * Планировщик затухания на JavaFX {@link Timeline}: раз в несколько кадров
 * сообщает прогресс анимации перемешивания и завершает затухание точно к её концу.
 */
final class FxShuffleFadeScheduler implements ShuffleFadeScheduler {
    private static final long FADE_TICK_MILLIS = 30L;
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;
    private Timeline timeline;

    @Override
    public void startFade(double durationSeconds, DoubleConsumer onProgress, Runnable onFinished) {
        cancelFade();
        if (durationSeconds <= 0.0) {
            onProgress.accept(1.0);
            onFinished.run();
            return;
        }
        long startNanos = System.nanoTime();
        Timeline fadeTimeline = new Timeline(new KeyFrame(Duration.millis(FADE_TICK_MILLIS), event -> {
            double elapsedSeconds = (System.nanoTime() - startNanos) / NANOS_PER_SECOND;
            double progress = Math.clamp(elapsedSeconds / durationSeconds, 0.0, 1.0);
            onProgress.accept(progress);
            if (progress >= 1.0) {
                cancelFade();
                onFinished.run();
            }
        }));
        fadeTimeline.setCycleCount(Animation.INDEFINITE);
        timeline = fadeTimeline;
        fadeTimeline.play();
    }

    @Override
    public void cancelFade() {
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
    }
}

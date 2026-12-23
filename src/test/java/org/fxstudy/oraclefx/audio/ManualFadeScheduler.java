package org.fxstudy.oraclefx.audio;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;
import org.fxstudy.oraclefx.audio.internal.FadeScheduler;

final class ManualFadeScheduler implements FadeScheduler {
    private final List<DoubleConsumer> progressHandlers = new ArrayList<>();
    private final List<Runnable> finishedHandlers = new ArrayList<>();
    private int startCount;
    private int cancelCount;
    private double lastDurationSeconds;
    private DoubleConsumer onProgress;
    private Runnable onFinished;
    private boolean active;
    private boolean shouldThrowOnStart;

    @Override
    public void startFade(double durationSeconds, DoubleConsumer progressHandler, Runnable finishedHandler) {
        if (shouldThrowOnStart) {
            throw new IllegalStateException("Нет JavaFX-потока");
        }
        cancelFade();
        startCount++;
        lastDurationSeconds = durationSeconds;
        onProgress = progressHandler;
        onFinished = finishedHandler;
        progressHandlers.add(progressHandler);
        finishedHandlers.add(finishedHandler);
        active = true;
    }

    @Override
    public void cancelFade() {
        if (active) {
            active = false;
            cancelCount++;
        }
    }

    void progress(double progress) {
        if (active && onProgress != null) {
            onProgress.accept(progress);
        }
    }

    void complete() {
        if (!active) {
            return;
        }
        DoubleConsumer progressHandler = onProgress;
        Runnable finishedHandler = onFinished;
        active = false;
        onProgress = null;
        onFinished = null;
        progressHandler.accept(1.0);
        finishedHandler.run();
    }

    void forceProgress(int handlerIndex, double progress) {
        progressHandlers.get(handlerIndex).accept(progress);
    }

    void forceFinished(int handlerIndex) {
        finishedHandlers.get(handlerIndex).run();
    }

    void shouldThrowOnStart(boolean shouldThrow) {
        this.shouldThrowOnStart = shouldThrow;
    }

    int startCount() {
        return startCount;
    }

    int cancelCount() {
        return cancelCount;
    }

    double lastDurationSeconds() {
        return lastDurationSeconds;
    }

    boolean isActive() {
        return active;
    }
}

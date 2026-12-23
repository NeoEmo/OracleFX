package org.fxstudy.oraclefx.audio;

import java.util.function.DoubleConsumer;

final class ManualShuffleFadeScheduler implements ShuffleFadeScheduler {
    private int startCount;
    private int cancelCount;
    private double lastDurationSeconds;
    private boolean active;
    private DoubleConsumer onProgress;
    private Runnable onFinished;

    @Override
    public void startFade(double durationSeconds, DoubleConsumer onProgress, Runnable onFinished) {
        cancelFade();
        startCount++;
        lastDurationSeconds = durationSeconds;
        this.onProgress = onProgress;
        this.onFinished = onFinished;
        active = true;
    }

    @Override
    public void cancelFade() {
        if (active) {
            active = false;
            cancelCount++;
            onProgress = null;
            onFinished = null;
        }
    }

    void progress(double progress) {
        if (onProgress != null) {
            onProgress.accept(progress);
        }
    }

    void complete() {
        if (!active) {
            return;
        }
        DoubleConsumer progressHandler = onProgress;
        Runnable completionHandler = onFinished;
        active = false;
        onProgress = null;
        onFinished = null;
        progressHandler.accept(1.0);
        completionHandler.run();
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

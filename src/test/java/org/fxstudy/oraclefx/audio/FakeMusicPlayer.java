package org.fxstudy.oraclefx.audio;

import java.util.ArrayList;
import java.util.List;
import org.fxstudy.oraclefx.audio.internal.MusicPlayerHandle;

final class FakeMusicPlayer implements MusicPlayerHandle {
    private final List<Double> volumes = new ArrayList<>();
    private int playCount;
    private int pauseCount;
    private int disposeCount;
    private Runnable endOfMediaAction;
    private Runnable approachingEndAction;
    private Runnable errorAction;
    private double approachingEndLeadSeconds;
    private boolean shouldThrowOnConfigure;
    private boolean shouldThrowOnPlayback;
    private boolean shouldThrowOnVolume;
    private boolean shouldThrowOnDispose;

    @Override
    public void setVolume(double volume) {
        failIfConfigured(shouldThrowOnVolume);
        volumes.add(volume);
    }

    @Override
    public void play() {
        failIfConfigured(shouldThrowOnPlayback);
        playCount++;
    }

    @Override
    public void pause() {
        failIfConfigured(shouldThrowOnPlayback);
        pauseCount++;
    }

    @Override
    public void dispose() {
        failIfConfigured(shouldThrowOnDispose);
        disposeCount++;
    }

    @Override
    public void setOnEndOfMedia(Runnable action) {
        failIfConfigured(shouldThrowOnConfigure);
        this.endOfMediaAction = action;
    }

    @Override
    public void setOnApproachingEnd(double leadSeconds, Runnable action) {
        failIfConfigured(shouldThrowOnConfigure);
        this.approachingEndLeadSeconds = leadSeconds;
        this.approachingEndAction = action;
    }

    @Override
    public void setOnError(Runnable action) {
        failIfConfigured(shouldThrowOnConfigure);
        this.errorAction = action;
    }

    void triggerApproachingEnd() {
        if (approachingEndAction != null) {
            approachingEndAction.run();
        }
    }

    void triggerEndOfMedia() {
        if (endOfMediaAction != null) {
            endOfMediaAction.run();
        }
    }

    void triggerError() {
        if (errorAction != null) {
            errorAction.run();
        }
    }

    void shouldThrowOnConfigure(boolean shouldThrow) {
        this.shouldThrowOnConfigure = shouldThrow;
    }

    void shouldThrowOnPlayback(boolean shouldThrow) {
        this.shouldThrowOnPlayback = shouldThrow;
    }

    void shouldThrowOnVolume(boolean shouldThrow) {
        this.shouldThrowOnVolume = shouldThrow;
    }

    void shouldThrowOnDispose(boolean shouldThrow) {
        this.shouldThrowOnDispose = shouldThrow;
    }

    List<Double> volumes() {
        return volumes;
    }

    double lastVolume() {
        return volumes.get(volumes.size() - 1);
    }

    int playCount() {
        return playCount;
    }

    int pauseCount() {
        return pauseCount;
    }

    int disposeCount() {
        return disposeCount;
    }

    double approachingEndLeadSeconds() {
        return approachingEndLeadSeconds;
    }

    private static void failIfConfigured(boolean shouldThrow) {
        if (shouldThrow) {
            throw new IllegalStateException("Аудиоподсистема недоступна");
        }
    }
}

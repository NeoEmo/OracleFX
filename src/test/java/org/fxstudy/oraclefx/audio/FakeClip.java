package org.fxstudy.oraclefx.audio;

import java.util.ArrayList;
import java.util.List;
import org.fxstudy.oraclefx.audio.internal.ClipHandle;

abstract class FakeClip implements ClipHandle {
    private final List<Double> playedVolumes = new ArrayList<>();
    private final List<Double> volumeSettings = new ArrayList<>();
    private int stopCount;
    private boolean shouldThrow;

    void shouldThrow(boolean shouldThrow) {
        this.shouldThrow = shouldThrow;
    }

    @Override
    public void stop() {
        failIfConfigured();
        stopCount++;
    }

    @Override
    public void setVolume(double volume) {
        failIfConfigured();
        volumeSettings.add(volume);
    }

    List<Double> playedVolumes() {
        return playedVolumes;
    }

    List<Double> volumeSettings() {
        return volumeSettings;
    }

    int stopCount() {
        return stopCount;
    }

    double lastVolume() {
        return volumeSettings.get(volumeSettings.size() - 1);
    }

    protected void recordPlay(double volume) {
        failIfConfigured();
        playedVolumes.add(volume);
    }

    private void failIfConfigured() {
        if (shouldThrow) {
            throw new IllegalStateException("Аудиоподсистема недоступна");
        }
    }
}

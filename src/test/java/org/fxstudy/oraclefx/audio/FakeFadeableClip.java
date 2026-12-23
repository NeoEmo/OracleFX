package org.fxstudy.oraclefx.audio;

import java.util.ArrayList;
import java.util.List;

final class FakeFadeableClip implements FadeableClipHandle {
    private final List<Double> playedVolumes = new ArrayList<>();
    private final List<Double> volumeSettings = new ArrayList<>();
    private int stopCount;
    private boolean shouldThrow;

    @Override
    public void play(double volume) {
        failIfConfigured();
        playedVolumes.add(volume);
    }

    @Override
    public void setVolume(double volume) {
        failIfConfigured();
        volumeSettings.add(volume);
    }

    @Override
    public void stop() {
        failIfConfigured();
        stopCount++;
    }

    void shouldThrow(boolean shouldThrow) {
        this.shouldThrow = shouldThrow;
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

    private void failIfConfigured() {
        if (shouldThrow) {
            throw new IllegalStateException("Аудиоподсистема недоступна");
        }
    }
}

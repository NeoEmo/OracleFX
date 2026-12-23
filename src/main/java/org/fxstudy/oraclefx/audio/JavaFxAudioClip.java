package org.fxstudy.oraclefx.audio;

import javafx.scene.media.AudioClip;

/**
 * Адаптер JavaFX {@link AudioClip} к внутреннему управлению клипами движка.
 */
final class JavaFxAudioClip implements AudioClipHandle {
    private static final double CENTER_BALANCE = 0.0;
    private static final double CENTER_PAN = 0.0;
    private static final int DEFAULT_PRIORITY = 0;
    private final AudioClip clip;

    JavaFxAudioClip(String source) {
        this.clip = new AudioClip(source);
    }

    @Override
    public void play(double volume, double rate) {
        clip.play(volume, CENTER_BALANCE, rate, CENTER_PAN, DEFAULT_PRIORITY);
    }

    @Override
    public void stop() {
        clip.stop();
    }

    @Override
    public void setVolume(double volume) {
        clip.setVolume(volume);
    }
}

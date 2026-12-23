package org.fxstudy.oraclefx.audio.internal;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * Адаптер JavaFX {@link MediaPlayer} для звука с изменяемой во время
 * воспроизведения громкостью: в отличие от {@code AudioClip}, он позволяет
 * плавно гасить звук перемешивания вместе с анимацией.
 */
public final class JavaFxFadeableClip implements FadeableClipHandle {
    private final MediaPlayer player;
    private boolean disposed;

    public JavaFxFadeableClip(String source) {
        this.player = new MediaPlayer(new Media(source));
    }

    @Override
    public void play(double volume) {
        player.setVolume(volume);
        player.play();
    }

    @Override
    public void setVolume(double volume) {
        player.setVolume(volume);
    }

    @Override
    public void stop() {
        if (disposed) {
            return;
        }
        disposed = true;
        try {
            player.stop();
        } finally {
            player.dispose();
        }
    }
}

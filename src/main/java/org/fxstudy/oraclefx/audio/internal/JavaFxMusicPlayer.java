package org.fxstudy.oraclefx.audio.internal;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

/**
 * Адаптер JavaFX {@link MediaPlayer} к внутреннему управлению музыкальными плеерами движка.
 */
public final class JavaFxMusicPlayer implements MusicPlayerHandle {
    private final MediaPlayer player;

    public JavaFxMusicPlayer(String source) {
        this.player = new MediaPlayer(new Media(source));
    }

    @Override
    public void setVolume(double volume) {
        player.setVolume(volume);
    }

    @Override
    public void play() {
        player.play();
    }

    @Override
    public void pause() {
        player.pause();
    }

    @Override
    public void dispose() {
        try {
            player.stop();
        } finally {
            player.dispose();
        }
    }

    @Override
    public void setOnEndOfMedia(Runnable action) {
        player.setOnEndOfMedia(action);
    }

    @Override
    public void setOnApproachingEnd(double leadSeconds, Runnable action) {
        player
            .currentTimeProperty()
            .addListener((observable, previousTime, currentTime) -> {
                Duration totalDuration = player.getTotalDuration();
                if (totalDuration == null
                        || totalDuration.isUnknown()
                        || totalDuration.lessThanOrEqualTo(Duration.ZERO)) {
                    return;
                }
                if (currentTime == null || currentTime.isUnknown()) {
                    return;
                }
                Duration remaining = totalDuration.subtract(currentTime);
                if (!remaining.isUnknown() && remaining.lessThanOrEqualTo(Duration.seconds(leadSeconds))) {
                    action.run();
                }
            });
    }

    @Override
    public void setOnError(Runnable action) {
        player.setOnError(action);
    }
}

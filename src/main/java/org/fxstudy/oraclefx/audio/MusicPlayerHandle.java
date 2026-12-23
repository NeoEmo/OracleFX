package org.fxstudy.oraclefx.audio;

/**
 * Управление одним музыкальным плеером. Позволяет подменять
 * {@code MediaPlayer} в модульных тестах без JavaFX и аудиоустройства.
 */
interface MusicPlayerHandle {
    void setVolume(double volume);

    void play();

    void pause();

    void dispose();

    void setOnEndOfMedia(Runnable action);

    void setOnApproachingEnd(double leadSeconds, Runnable action);

    void setOnError(Runnable action);
}

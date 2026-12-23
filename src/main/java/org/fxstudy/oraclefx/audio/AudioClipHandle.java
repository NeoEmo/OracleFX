package org.fxstudy.oraclefx.audio;

/**
 * Управление одним загруженным звуковым клипом. Позволяет подменять
 * {@code AudioClip} в модульных тестах без JavaFX и аудиоустройства.
 */
interface AudioClipHandle {
    void play(double volume, double rate);

    void stop();

    void setVolume(double volume);
}

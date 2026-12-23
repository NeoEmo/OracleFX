package org.fxstudy.oraclefx.audio.internal;

/**
 * Общий контракт управления загруженным звуком: громкость и остановка.
 * Наследуется короткими клипами и клипами с изменяемой в полёте громкостью.
 */
public interface ClipHandle {
    void setVolume(double volume);

    void stop();
}

package org.fxstudy.oraclefx.audio;

/**
 * Управление звуком, громкость которого можно менять во время воспроизведения.
 * Используется для затухания перемешивания; подменяется в модульных тестах.
 */
interface FadeableClipHandle {
    void play(double volume);

    void setVolume(double volume);

    void stop();
}

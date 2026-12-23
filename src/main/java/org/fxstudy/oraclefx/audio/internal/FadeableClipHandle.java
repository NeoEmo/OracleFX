package org.fxstudy.oraclefx.audio.internal;

/**
 * Управление звуком, громкость которого можно менять во время воспроизведения.
 * Используется для затухания перемешивания; подменяется в модульных тестах.
 */
public interface FadeableClipHandle extends ClipHandle {
    void play(double volume);
}

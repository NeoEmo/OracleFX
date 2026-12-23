package org.fxstudy.oraclefx.logic.service;

/**
 * Пустая реализация музыкального движка: не требует аудиоустройства и ничего не воспроизводит.
 */
public final class SilentMusicEngine implements MusicEngine {
    public static final SilentMusicEngine INSTANCE = new SilentMusicEngine();

    private SilentMusicEngine() {
    }

    @Override
    public void start(SoundSettings settings) {
        // Тишина не требует запуска.
    }

    @Override
    public void applySettings(SoundSettings settings) {
        // Тишина не зависит от настроек.
    }

    @Override
    public void stop() {
        // Останавливать нечего.
    }
}

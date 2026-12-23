package org.fxstudy.oraclefx.logic.service.audio;

import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;

/**
 * Абстракция фоновой музыки для контроллера и приложения. В приложении
 * реализуется движком на {@code javafx-media}, в UI-smoke — тишиной или
 * записывающей реализацией.
 */
public interface MusicEngine {
    /**
     * Запускает музыку с учётом переданных настроек; повторный вызов применяет настройки.
     */
    void start(SoundSettings settings);

    /**
     * Немедленно применяет громкость, mute и музыкальную тему.
     */
    void applySettings(SoundSettings settings);

    /**
     * Останавливает и освобождает всех плееров.
     */
    void stop();
}

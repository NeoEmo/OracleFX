package org.fxstudy.oraclefx.logic.service.settings;

/**
 * Неизменяемые настройки приложения: скорость печати текста в миллисекундах
 * на один символ. Хранится отдельно от звука, графики и управления.
 */
public record ApplicationSettings(int typingFrameMillis) {
    public static final int MIN_TYPING_FRAME_MILLIS = 10;
    public static final int MAX_TYPING_FRAME_MILLIS = 100;
    public static final int DEFAULT_TYPING_FRAME_MILLIS = 50;

    public ApplicationSettings {
        if (typingFrameMillis < MIN_TYPING_FRAME_MILLIS || typingFrameMillis > MAX_TYPING_FRAME_MILLIS) {
            throw new IllegalArgumentException(
                    "typingFrameMillis must be between "
                    + MIN_TYPING_FRAME_MILLIS
                    + " and "
                    + MAX_TYPING_FRAME_MILLIS
                    + ": "
                    + typingFrameMillis
            );
        }
    }

    public static ApplicationSettings defaults() {
        return new ApplicationSettings(DEFAULT_TYPING_FRAME_MILLIS);
    }

    /**
     * Возвращает копию с другим интервалом печати в допустимом диапазоне.
     */
    public ApplicationSettings withTypingFrameMillis(int updatedTypingFrameMillis) {
        return new ApplicationSettings(updatedTypingFrameMillis);
    }
}

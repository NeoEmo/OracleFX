package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Objects;

/**
 * Неизменяемые настройки приложения: скорость печати текста в миллисекундах
 * на один символ и привязки четырёх кнопок гаданий. Хранятся отдельно от
 * звука, графики и управления.
 */
public record ApplicationSettings(int typingFrameMillis, ReadingButtonBindings buttonBindings) {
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
        Objects.requireNonNull(buttonBindings, "buttonBindings");
    }

    public ApplicationSettings(int typingFrameMillis) {
        this(typingFrameMillis, ReadingButtonBindings.defaults());
    }

    public static ApplicationSettings defaults() {
        return new ApplicationSettings(DEFAULT_TYPING_FRAME_MILLIS, ReadingButtonBindings.defaults());
    }

    /**
     * Возвращает копию с другим интервалом печати в допустимом диапазоне.
     */
    public ApplicationSettings withTypingFrameMillis(int updatedTypingFrameMillis) {
        return new ApplicationSettings(updatedTypingFrameMillis, buttonBindings);
    }

    /**
     * Возвращает копию с другой привязкой одного из четырёх слотов кнопок.
     */
    public ApplicationSettings withButtonBinding(int slotIndex, ReadingButtonBinding binding) {
        return new ApplicationSettings(typingFrameMillis, buttonBindings.withBinding(slotIndex, binding));
    }
}

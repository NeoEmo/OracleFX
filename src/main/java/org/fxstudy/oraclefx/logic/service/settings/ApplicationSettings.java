package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Objects;
import java.util.Optional;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;

/**
 * Неизменяемые настройки приложения: скорость печати текста в миллисекундах
 * на один символ, привязки четырёх кнопок гаданий, имя пользователя и
 * последняя активная колода. Хранятся отдельно от звука, графики и управления.
 */
public record ApplicationSettings(
        int typingFrameMillis,
        ReadingButtonBindings buttonBindings,
        Optional<String> userName,
        DeckKind activeDeck
) {
    public static final int MIN_TYPING_FRAME_MILLIS = 10;
    public static final int MAX_TYPING_FRAME_MILLIS = 100;
    public static final int DEFAULT_TYPING_FRAME_MILLIS = 50;
    public static final int MAX_USER_NAME_LENGTH = UserName.MAX_LENGTH;
    public static final DeckKind DEFAULT_ACTIVE_DECK = DeckKind.FULL;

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
        userName = UserName.normalizeOptional(Objects.requireNonNull(userName, "userName"));
        activeDeck = Objects.requireNonNull(activeDeck, "activeDeck");
    }

    public ApplicationSettings(int typingFrameMillis, ReadingButtonBindings buttonBindings, Optional<String> userName) {
        this(typingFrameMillis, buttonBindings, userName, DEFAULT_ACTIVE_DECK);
    }

    public ApplicationSettings(int typingFrameMillis, ReadingButtonBindings buttonBindings) {
        this(typingFrameMillis, buttonBindings, Optional.empty(), DEFAULT_ACTIVE_DECK);
    }

    public ApplicationSettings(int typingFrameMillis) {
        this(typingFrameMillis, ReadingButtonBindings.defaults(), Optional.empty(), DEFAULT_ACTIVE_DECK);
    }

    public static ApplicationSettings defaults() {
        return new ApplicationSettings(
                DEFAULT_TYPING_FRAME_MILLIS,
                ReadingButtonBindings.defaults(),
                Optional.empty(),
                DEFAULT_ACTIVE_DECK
        );
    }

    public static String normalizeUserName(String value) {
        return UserName.normalize(value);
    }

    public boolean hasUserName() {
        return userName.isPresent();
    }

    /**
     * Возвращает копию с другим интервалом печати в допустимом диапазоне.
     */
    public ApplicationSettings withTypingFrameMillis(int updatedTypingFrameMillis) {
        return new ApplicationSettings(updatedTypingFrameMillis, buttonBindings, userName, activeDeck);
    }

    /**
     * Возвращает копию с другой привязкой одного из четырёх слотов кнопок.
     */
    public ApplicationSettings withButtonBinding(int slotIndex, ReadingButtonBinding binding) {
        return new ApplicationSettings(
                typingFrameMillis,
                buttonBindings.withBinding(slotIndex, binding),
                userName,
                activeDeck
        );
    }

    /**
     * Возвращает копию с нормализованным именем пользователя.
     */
    public ApplicationSettings withUserName(String updatedUserName) {
        return new ApplicationSettings(typingFrameMillis, buttonBindings, Optional.of(updatedUserName), activeDeck);
    }

    /**
     * Возвращает копию с другим видом активной колоды.
     */
    public ApplicationSettings withActiveDeck(DeckKind updatedActiveDeck) {
        return new ApplicationSettings(typingFrameMillis, buttonBindings, userName, updatedActiveDeck);
    }
}

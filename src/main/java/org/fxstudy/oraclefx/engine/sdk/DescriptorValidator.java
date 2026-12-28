package org.fxstudy.oraclefx.engine.sdk;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Валидатор неизменяемых описаний колод и гаданий. Проверяет обязательные поля,
 * уникальность идентификаторов карт и позиций, корректность ссылок и диапазонов,
 * а также совместимость расклада с колодой.
 */
public final class DescriptorValidator {
    private DescriptorValidator() {
    }

    /**
     * Проверяет описание колоды и выбрасывает {@link DescriptorValidationException}
     * со списком понятных ошибок при нарушении контракта.
     */
    public static void validateDeck(DeckDescriptor deck) {
        List<String> errors = new ArrayList<>();
        collectDeckErrors("deck", deck, errors);
        failIfAny(errors);
    }

    /**
     * Проверяет описание гадания и выбрасывает {@link DescriptorValidationException}
     * со списком понятных ошибок при нарушении контракта.
     */
    public static void validateReading(ReadingDescriptor reading) {
        List<String> errors = new ArrayList<>();
        collectReadingErrors("reading", reading, errors);
        failIfAny(errors);
    }

    /**
     * Проверяет оба описания и их совместимость: расклад поддерживает колоду,
     * а карт в колоде достаточно для всех позиций.
     */
    public static void validateCompatibility(DeckDescriptor deck, ReadingDescriptor reading) {
        List<String> errors = new ArrayList<>();
        collectDeckErrors("deck", deck, errors);
        collectReadingErrors("reading", reading, errors);
        if (deck != null && reading != null) {
            collectCompatibilityErrors(deck, reading, errors);
        }
        failIfAny(errors);
    }

    private static void collectDeckErrors(String prefix, DeckDescriptor deck, List<String> errors) {
        if (deck == null) {
            errors.add(prefix + ": описание колоды отсутствует");
            return;
        }
        validateIdentifier(prefix + ".id", deck.id(), errors);
        validateNonBlank(prefix + ".name", deck.name(), errors);
        validateVersion(prefix + ".contentVersion", deck.contentVersion(), errors);
        validateAsset(prefix + ".backAsset", deck.backAsset(), errors);
        if (deck.cards().isEmpty()) {
            errors.add(prefix + ".cards: список карт не должен быть пустым");
        }
        Set<String> cardIds = new HashSet<>();
        for (int cardIndex = 0; cardIndex < deck.cards().size(); cardIndex++) {
            CardDescriptor card = deck.cards().get(cardIndex);
            String location = prefix + ".cards[" + cardIndex + "]";
            validateIdentifier(location + ".id", card.id(), errors);
            if (!card.id().isBlank() && !cardIds.add(card.id())) {
                errors.add(location + ".id: повторяющийся идентификатор карты \"" + card.id() + "\"");
            }
            validateNonBlank(location + ".name", card.name(), errors);
            validateAsset(location + ".faceAsset", card.faceAsset(), errors);
        }
    }

    private static void collectReadingErrors(String prefix, ReadingDescriptor reading, List<String> errors) {
        if (reading == null) {
            errors.add(prefix + ": описание гадания отсутствует");
            return;
        }
        validateIdentifier(prefix + ".id", reading.id(), errors);
        validateNonBlank(prefix + ".name", reading.name(), errors);
        validateVersion(prefix + ".contentVersion", reading.contentVersion(), errors);
        validateVersion(prefix + ".layoutVersion", reading.layoutVersion(), errors);
        if (reading.supportedDeckIds().isEmpty()) {
            errors.add(prefix + ".supportedDeckIds: список поддерживаемых колод не должен быть пустым");
        }
        Set<String> deckIds = new HashSet<>();
        for (int deckIndex = 0; deckIndex < reading.supportedDeckIds().size(); deckIndex++) {
            String deckId = reading.supportedDeckIds().get(deckIndex);
            String location = prefix + ".supportedDeckIds[" + deckIndex + "]";
            validateIdentifier(location, deckId, errors);
            if (!deckId.isBlank() && !deckIds.add(deckId)) {
                errors.add(location + ": повторяющийся идентификатор колоды \"" + deckId + "\"");
            }
        }
        int positionCount = reading.positions().size();
        if (positionCount == 0) {
            errors.add(prefix + ".positions: список позиций не должен быть пустым");
        }
        Set<String> positionIds = new HashSet<>();
        Set<Integer> positionIndexes = new HashSet<>();
        for (int positionIndex = 0; positionIndex < positionCount; positionIndex++) {
            ReadingPositionDescriptor position = reading.positions().get(positionIndex);
            String location = prefix + ".positions[" + positionIndex + "]";
            validateIdentifier(location + ".id", position.id(), errors);
            if (!position.id().isBlank() && !positionIds.add(position.id())) {
                errors.add(location + ".id: повторяющийся идентификатор позиции \"" + position.id() + "\"");
            }
            validateNonBlank(location + ".name", position.name(), errors);
            int index = position.index();
            if (index < 0 || index >= positionCount) {
                errors.add(
                        location + ".index: индекс позиции должен быть в диапазоне от 0 до " + (positionCount - 1) + ", получено " + index
                );
            } else if (!positionIndexes.add(index)) {
                errors.add(location + ".index: повторяющийся индекс позиции " + index);
            }
        }
    }

    private static void collectCompatibilityErrors(DeckDescriptor deck, ReadingDescriptor reading, List<String> errors) {
        if (!deck.id().isBlank()
                && !reading.supportedDeckIds().isEmpty()
                && !reading.supportedDeckIds().contains(deck.id())) {
            errors.add(
                    "reading.supportedDeckIds: расклад \"" + reading.id() + "\" не поддерживает колоду \"" + deck.id() + "\""
            );
        }
        if (!reading.positions().isEmpty() && !deck.cards().isEmpty() && deck.cards().size() < reading.cardCount()) {
            errors.add(
                    "reading.positions: для расклада \""
                    + reading.id()
                    + "\" нужно карт: "
                    + reading.cardCount()
                    + ", а в колоде \""
                    + deck.id()
                    + "\" доступно: "
                    + deck.cards().size()
            );
        }
    }

    private static void validateIdentifier(String location, String value, List<String> errors) {
        if (value.isBlank()) {
            errors.add(location + ": обязательное поле не должно быть пустым");
            return;
        }
        if (!isValidIdentifier(value)) {
            errors.add(
                    location
                    + ": идентификатор должен начинаться с буквы или цифры и содержать "
                    + "только буквы, цифры, точку, дефис и подчёркивание, получено \""
                    + value
                    + "\""
            );
        }
    }

    private static boolean isValidIdentifier(String value) {
        char first = value.charAt(0);
        if (!isAsciiLetterOrDigit(first)) {
            return false;
        }
        for (int index = 1; index < value.length(); index++) {
            char character = value.charAt(index);
            if (!isAsciiLetterOrDigit(character) && character != '.' && character != '_' && character != '-') {
                return false;
            }
        }
        return true;
    }

    private static boolean isAsciiLetterOrDigit(char character) {
        return (character >= 'A' && character <= 'Z')
                || (character >= 'a' && character <= 'z')
                || (character >= '0' && character <= '9');
    }

    private static void validateNonBlank(String location, String value, List<String> errors) {
        if (value.isBlank()) {
            errors.add(location + ": обязательное поле не должно быть пустым");
        }
    }

    private static void validateVersion(String location, String value, List<String> errors) {
        if (value.isBlank()) {
            errors.add(location + ": обязательное поле не должно быть пустым");
            return;
        }
        if (!isValidVersion(value)) {
            errors.add(location
                    + ": версия должна состоять из чисел, разделённых точками, получено \""
                    + value
                    + "\"");
        }
    }

    private static boolean isValidVersion(String value) {
        boolean segmentHasDigit = false;
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (character == '.') {
                if (!segmentHasDigit) {
                    return false;
                }
                segmentHasDigit = false;
            } else if (character >= '0' && character <= '9') {
                segmentHasDigit = true;
            } else {
                return false;
            }
        }
        return segmentHasDigit;
    }

    private static void validateAsset(String location, AssetReference asset, List<String> errors) {
        String path = asset.path();
        if (path.isBlank()) {
            errors.add(location + ": путь к ассету не должен быть пустым");
            return;
        }
        if (path.startsWith("/") || path.startsWith("\\") || path.contains("\\") || path.contains(":")) {
            errors.add(
                    location + ": путь к ассету должен быть относительным путём с разделителем '/', получено \"" + path + "\""
            );
            return;
        }
        String[] segments = path.split("/", -1);
        for (String segment : segments) {
            if (segment.isEmpty() || ".".equals(segment) || "..".equals(segment)) {
                errors.add(
                        location + ": путь к ассету не должен содержать пустых сегментов, '.' или '..', получено \"" + path + "\""
                );
                return;
            }
        }
    }

    private static void failIfAny(List<String> errors) {
        if (!errors.isEmpty()) {
            throw new DescriptorValidationException(errors);
        }
    }
}

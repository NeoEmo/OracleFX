package org.fxstudy.oraclefx.logic.service.content;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingDefinition;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;

/**
 * Расширяемый реестр гаданий: описания идентификаторов, совместимых колод и
 * числа карт. Новый вид гадания добавляется описанием в реестре и
 * маршрутизацией в сервисе, без изменения слотов кнопок.
 */
public final class ReadingRegistry {
    private static final ReadingRegistry STANDARD = new ReadingRegistry(List.of(
            new ReadingDefinition(ReadingId.DAILY, 1, List.of(DeckKind.FULL, DeckKind.MAJOR_ARCANA)),
            new ReadingDefinition(ReadingId.THREE_CARD, 3, List.of(DeckKind.FULL, DeckKind.MAJOR_ARCANA)),
            new ReadingDefinition(ReadingId.YES_NO, 3, List.of(DeckKind.FULL, DeckKind.MAJOR_ARCANA))
    ));
    private final List<ReadingDefinition> definitions;
    private final Map<ReadingId, ReadingDefinition> definitionsById;

    public ReadingRegistry(List<ReadingDefinition> definitions) {
        Objects.requireNonNull(definitions, "definitions");
        if (definitions.isEmpty()) {
            throw new IllegalArgumentException("Реестр гаданий не должен быть пустым");
        }
        EnumMap<ReadingId, ReadingDefinition> indexed = new EnumMap<>(ReadingId.class);
        List<ReadingDefinition> ordered = new ArrayList<>(definitions.size());
        for (ReadingDefinition definition : definitions) {
            Objects.requireNonNull(definition, "definition");
            ReadingId readingId = definition.readingId();
            if (indexed.put(readingId, definition) != null) {
                throw new IllegalArgumentException("Дублируется гадание в реестре: " + readingId);
            }
            ordered.add(definition);
        }
        this.definitions = List.copyOf(ordered);
        this.definitionsById = Map.copyOf(indexed);
    }

    public static ReadingRegistry standard() {
        return STANDARD;
    }

    public List<ReadingDefinition> definitions() {
        return definitions;
    }

    public ReadingDefinition require(ReadingId readingId) {
        Objects.requireNonNull(readingId, "readingId");
        ReadingDefinition definition = definitionsById.get(readingId);
        if (definition == null) {
            throw new IllegalArgumentException("Неизвестное гадание в реестре: " + readingId);
        }
        return definition;
    }

    public List<DeckKind> supportedDecks(ReadingId readingId) {
        return require(readingId).supportedDecks();
    }

    public boolean isCompatible(ReadingId readingId, DeckKind deckKind) {
        Objects.requireNonNull(deckKind, "deckKind");
        return require(readingId).isDeckSupported(deckKind);
    }

    public void requireCompatible(ReadingId readingId, DeckKind deckKind) {
        Objects.requireNonNull(deckKind, "deckKind");
        ReadingDefinition definition = require(readingId);
        if (!definition.isDeckSupported(deckKind)) {
            throw new IllegalArgumentException("Гадание " + readingId.code() + " не поддерживает колоду " + deckKind);
        }
    }
}

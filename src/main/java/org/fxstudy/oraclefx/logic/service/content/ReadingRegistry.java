package org.fxstudy.oraclefx.logic.service.content;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingContentSource;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingDefinition;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;

/**
 * Расширяемый реестр гаданий: описания идентификаторов, совместимых колод,
 * числа карт и источника контента. Новый вид гадания добавляется описанием
 * в реестре и маршрутизацией в сервисе, без изменения слотов кнопок.
 */
public final class ReadingRegistry {
    private static final ReadingRegistry STANDARD = new ReadingRegistry(List.of(
            new ReadingDefinition(
                    ReadingId.DAILY,
                    1,
                    List.of(DeckKind.FULL, DeckKind.MAJOR_ARCANA),
                    ReadingContentSource.JSON_FIXTURES
            ),
            new ReadingDefinition(
                    ReadingId.THREE_CARD,
                    3,
                    List.of(DeckKind.FULL, DeckKind.MAJOR_ARCANA),
                    ReadingContentSource.JSON_FIXTURES
            ),
            new ReadingDefinition(
                    ReadingId.YES_NO,
                    3,
                    List.of(DeckKind.FULL, DeckKind.MAJOR_ARCANA),
                    ReadingContentSource.EMBEDDED_H2
            )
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
            if (indexed.put(definition.id(), definition) != null) {
                throw new IllegalArgumentException("Дублируется гадание в реестре: " + definition.id());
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

    public ReadingDefinition require(ReadingId id) {
        Objects.requireNonNull(id, "id");
        ReadingDefinition definition = definitionsById.get(id);
        if (definition == null) {
            throw new IllegalArgumentException("Неизвестное гадание в реестре: " + id);
        }
        return definition;
    }

    public List<DeckKind> supportedDecks(ReadingId id) {
        return require(id).supportedDecks();
    }

    public boolean supports(ReadingId id, DeckKind deckKind) {
        Objects.requireNonNull(deckKind, "deckKind");
        return require(id).supports(deckKind);
    }

    public void requireCompatible(ReadingId id, DeckKind deckKind) {
        Objects.requireNonNull(deckKind, "deckKind");
        ReadingDefinition definition = require(id);
        if (!definition.supports(deckKind)) {
            throw new IllegalArgumentException("Гадание " + id.code() + " не поддерживает колоду " + deckKind);
        }
    }

    public Optional<ReadingId> findIdByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        try {
            ReadingId candidate = ReadingId.fromCode(code);
            return definitionsById.containsKey(candidate) ? Optional.of(candidate) : Optional.empty();
        } catch (IllegalArgumentException _) {
            return Optional.empty();
        }
    }
}

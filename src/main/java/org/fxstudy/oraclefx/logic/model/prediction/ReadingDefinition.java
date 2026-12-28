package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;

/**
 * Описание гадания в реестре: идентификатор, число карт/позиций и
 * совместимые колоды.
 */
public record ReadingDefinition(ReadingId readingId, int cardCount, List<DeckKind> supportedDecks) {
    public ReadingDefinition {
        Objects.requireNonNull(readingId, "readingId");
        if (cardCount <= 0) {
            throw new IllegalArgumentException("Число карт гадания должно быть положительным: " + cardCount);
        }
        Objects.requireNonNull(supportedDecks, "supportedDecks");
        supportedDecks = List.copyOf(supportedDecks);
        if (supportedDecks.isEmpty()) {
            throw new IllegalArgumentException("Гадание должно поддерживать хотя бы одну колоду: " + readingId);
        }
        if (new HashSet<>(supportedDecks).size() != supportedDecks.size()) {
            throw new IllegalArgumentException("Колоды гадания не должны повторяться: " + readingId);
        }
    }

    public boolean isDeckSupported(DeckKind deckKind) {
        Objects.requireNonNull(deckKind, "deckKind");
        return supportedDecks.contains(deckKind);
    }
}

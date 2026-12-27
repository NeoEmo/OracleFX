package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Objects;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.service.content.ReadingRegistry;

/**
 * Привязка кнопки гадания: выбранное гадание и совместимая с ним колода.
 */
public record ReadingButtonBinding(ReadingId readingId, DeckKind deckKind) {
    public ReadingButtonBinding {
        Objects.requireNonNull(readingId, "readingId");
        Objects.requireNonNull(deckKind, "deckKind");
        ReadingRegistry.standard().requireCompatible(readingId, deckKind);
    }
}

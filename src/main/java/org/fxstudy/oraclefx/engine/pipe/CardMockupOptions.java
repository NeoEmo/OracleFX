package org.fxstudy.oraclefx.engine.pipe;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;

/**
 * Разобранные параметры запуска генератора mockup-карт.
 */
record CardMockupOptions(
        Path inputDirectory,
        Path outputDirectory,
        boolean overwrite,
        boolean textless,
        boolean renderOverview,
        List<Integer> cardIds
) {
    static final Path DEFAULT_ROOT = Path.of("tarot-preview", "cards-pilot");

    CardMockupOptions withOutputDirectory(Path outputDirectory) {
        return new CardMockupOptions(inputDirectory, outputDirectory, overwrite, textless, renderOverview, cardIds);
    }

    static CardMockupOptions defaults() {
        Path root = DEFAULT_ROOT;
        List<Integer> cardIds = new ArrayList<>();
        for (int cardId = 0; cardId < DeckKind.FULL.size(); cardId++) {
            cardIds.add(cardId);
        }
        return new CardMockupOptions(root.resolve("generated"), root.resolve("mockups"), false, false, true, cardIds);
    }
}

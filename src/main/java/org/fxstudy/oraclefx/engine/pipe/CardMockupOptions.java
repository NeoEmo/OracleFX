package org.fxstudy.oraclefx.engine.pipe;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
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

    CardMockupOptions {
        Objects.requireNonNull(inputDirectory, "inputDirectory");
        Objects.requireNonNull(outputDirectory, "outputDirectory");
        cardIds = List.copyOf(Objects.requireNonNull(cardIds, "cardIds"));
    }

    CardMockupOptions withOutputDirectory(Path outputDirectory) {
        return new CardMockupOptions(inputDirectory, outputDirectory, overwrite, textless, renderOverview, cardIds);
    }

    static CardMockupOptions defaults() {
        Path root = DEFAULT_ROOT;
        return new CardMockupOptions(
                root.resolve("generated"),
                root.resolve("mockups"),
                false,
                false,
                true,
                fullDeckCardIds()
        );
    }

    static List<Integer> fullDeckCardIds() {
        return IntStream.range(0, DeckKind.FULL.size()).boxed().toList();
    }
}

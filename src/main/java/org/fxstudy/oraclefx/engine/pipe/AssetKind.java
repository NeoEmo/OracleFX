package org.fxstudy.oraclefx.engine.pipe;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * Наборы ассетов, которые умеет генерировать единый пайплайн.
 */
final class AssetKind {
    private static final List<AssetKind> ALL_KINDS = new ArrayList<>();
    static final AssetKind PREVIEW = new AssetKind("preview", options -> new PreviewGenerator(), root -> PreviewGenerator.DEFAULT_OUTPUT_DIRECTORY);
    static final AssetKind CURSORS = new AssetKind("cursors", options -> new CursorAssetGenerator(), root -> CursorAssetGenerator.DEFAULT_OUTPUT_DIRECTORY);
    static final AssetKind MOCKUPS = new AssetKind("mockups", CardMockupGenerator::new, root -> root.resolve("mockups"));
    private final String cliName;
    private final Function<CardMockupOptions, AssetGenerator> generatorFactory;
    private final UnaryOperator<Path> defaultOutputDirectory;

    private AssetKind(
            String cliName,
            Function<CardMockupOptions, AssetGenerator> generatorFactory,
            UnaryOperator<Path> defaultOutputDirectory
    ) {
        this.cliName = cliName;
        this.generatorFactory = generatorFactory;
        this.defaultOutputDirectory = defaultOutputDirectory;
        ALL_KINDS.add(this);
    }

    AssetGenerator createGenerator(CardMockupOptions options) {
        return generatorFactory.apply(options);
    }

    Path resolveDefaultOutputDirectory(Path root) {
        return defaultOutputDirectory.apply(root);
    }

    static List<AssetKind> values() {
        return List.copyOf(ALL_KINDS);
    }

    static AssetKind fromCliName(String value) {
        for (AssetKind kind : ALL_KINDS) {
            if (kind.cliName.equals(value)) {
                return kind;
            }
        }
        return null;
    }
}

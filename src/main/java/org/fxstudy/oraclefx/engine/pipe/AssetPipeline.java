package org.fxstudy.oraclefx.engine.pipe;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Последовательно запускает выбранные генераторы в одном каталоге вывода
 * внутри общего JavaFX-цикла.
 */
public final class AssetPipeline {
    private final List<AssetGenerator> generators;

    public AssetPipeline(List<AssetGenerator> generators) {
        this.generators = List.copyOf(Objects.requireNonNull(generators, "generators"));
    }

    public void generate(Path outputDirectory) throws Exception {
        Path directory = Objects.requireNonNull(outputDirectory, "outputDirectory");
        Files.createDirectories(directory);
        JavaFxToolkit.run(() -> {
            for (AssetGenerator generator : generators) {
                generator.generate(directory);
            }
            return null;
        });
    }
}

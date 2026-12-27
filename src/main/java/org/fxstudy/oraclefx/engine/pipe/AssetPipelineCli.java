package org.fxstudy.oraclefx.engine.pipe;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;

/**
 * Единая CLI-точка входа генерации ассетов.
 *
 * <p>Форматы запуска:
 * <pre>
 * AssetPipelineCli [preview|cursors|mockups|all] [output-directory] [options]
 * AssetPipelineCli --assets=preview,cursors --output=DIR [options]
 * AssetPipelineCli --output=DIR [options]
 * </pre>
 *
 * <p>Без аргументов генерирует превью в {@code tarot-preview} (совместимо с
 * {@code make preview}). Режим можно указать только первым аргументом или
 * через {@code --assets=}; позиционный выходной каталог допустим только после
 * явно указанного режима, иначе для каталога вывода нужен {@code --output=DIR}.
 * Для режима {@code mockups} поддерживаются прежние флаги {@code --root=},
 * {@code --input=}, {@code --ids=}, {@code --overwrite}, {@code --textless},
 * {@code --overview}, {@code --no-overview}.
 */
public final class AssetPipelineCli {
    private static final System.Logger LOGGER = System.getLogger(AssetPipelineCli.class.getName());
    private static final Path DEFAULT_MULTI_ASSET_OUTPUT = Path.of("target", "generated-assets");

    private AssetPipelineCli() {
    }

    public static void main(String[] arguments) {
        int exitCode;
        try {
            run(arguments);
            exitCode = 0;
        } catch (Exception exception) {
            LOGGER.log(System.Logger.Level.ERROR, "Генерация ассетов не завершена", exception);
            exitCode = 1;
        } finally {
            JavaFxToolkit.shutdownIfStarted();
        }
        System.exit(exitCode);
    }

    public static void run(String[] arguments) throws Exception {
        CliOptions options = parseOptions(arguments);
        List<AssetGenerator> generators = new ArrayList<>();
        for (AssetKind kind : options.assets()) {
            generators.add(kind.createGenerator(options.mockupOptions()));
        }
        LOGGER.log(System.Logger.Level.INFO, "Генерация ассетов {0} в {1}", options.assets(), options.outputDirectory());
        new AssetPipeline(generators).generate(options.outputDirectory());
    }

    static CliOptions parseOptions(String[] arguments) {
        Set<AssetKind> selectedAssets = new LinkedHashSet<>();
        boolean assetsExplicit = false;
        boolean positionalOutputAllowed = false;
        Path output = null;
        Path root = CardMockupOptions.DEFAULT_ROOT;
        Path input = null;
        boolean overwrite = false;
        boolean textless = false;
        Boolean explicitOverview = null;
        List<Integer> ids = null;
        for (int argumentIndex = 0; argumentIndex < arguments.length; argumentIndex++) {
            String argument = arguments[argumentIndex];
            if (argumentIndex == 0 && !argument.startsWith("--")) {
                AssetKind subcommand = AssetKind.fromCliName(argument);
                if (subcommand != null) {
                    selectedAssets.add(subcommand);
                    assetsExplicit = true;
                    positionalOutputAllowed = true;
                    continue;
                }
                if ("all".equals(argument)) {
                    selectedAssets.addAll(AssetKind.values());
                    assetsExplicit = true;
                    positionalOutputAllowed = true;
                    continue;
                }
                throw new IllegalArgumentException("Неизвестный режим: " + argument);
            }
            if (argument.startsWith("--root=")) {
                root = Path.of(argument.substring("--root=".length()));
            } else if (argument.startsWith("--input=")) {
                input = Path.of(argument.substring("--input=".length()));
            } else if (argument.startsWith("--output=")) {
                if (output != null) {
                    throw new IllegalArgumentException("Повторно указан выходной каталог");
                }
                output = Path.of(argument.substring("--output=".length()));
            } else if (argument.startsWith("--ids=")) {
                ids = parseIds(argument.substring("--ids=".length()));
            } else if (argument.startsWith("--assets=")) {
                if (assetsExplicit) {
                    throw new IllegalArgumentException("Повторно указан выбор ассетов");
                }
                parseAssetSelection(argument.substring("--assets=".length()), selectedAssets);
                assetsExplicit = true;
            } else if ("--overwrite".equals(argument)) {
                overwrite = true;
            } else if ("--textless".equals(argument)) {
                textless = true;
            } else if ("--no-overview".equals(argument)) {
                if (Boolean.TRUE.equals(explicitOverview)) {
                    throw new IllegalArgumentException("Конфликт флагов: --overview и --no-overview");
                }
                explicitOverview = false;
            } else if ("--overview".equals(argument)) {
                if (Boolean.FALSE.equals(explicitOverview)) {
                    throw new IllegalArgumentException("Конфликт флагов: --overview и --no-overview");
                }
                explicitOverview = true;
            } else if (!argument.startsWith("--")) {
                if (AssetKind.fromCliName(argument) != null || "all".equals(argument)) {
                    throw new IllegalArgumentException("Режим должен быть первым аргументом: " + argument);
                }
                if (!positionalOutputAllowed) {
                    throw new IllegalArgumentException("Лишний аргумент: " + argument);
                }
                if (output != null) {
                    throw new IllegalArgumentException("Лишний аргумент: " + argument);
                }
                output = Path.of(argument);
            } else {
                throw new IllegalArgumentException("Неизвестный аргумент: " + argument);
            }
        }
        if (!assetsExplicit) {
            selectedAssets.add(AssetKind.PREVIEW);
        }
        Path resolvedOutput = resolveOutputDirectory(output, selectedAssets, root);
        if (ids == null) {
            ids = CardMockupOptions.fullDeckCardIds();
        }
        Path resolvedInput = input != null ? input : root.resolve("generated");
        boolean renderOverview = explicitOverview != null ? explicitOverview : !textless;
        CardMockupOptions mockupOptions =
                new CardMockupOptions(resolvedInput, resolvedOutput, overwrite, textless, renderOverview, ids);
        return new CliOptions(List.copyOf(selectedAssets), resolvedOutput, mockupOptions);
    }

    private static void parseAssetSelection(String value, Set<AssetKind> selectedAssets) {
        for (String rawPart : value.split(",", -1)) {
            String part = rawPart.trim();
            if (part.isEmpty()) {
                throw new IllegalArgumentException("Пустой набор ассетов в --assets: " + value);
            }
            if ("all".equals(part)) {
                selectedAssets.addAll(AssetKind.values());
                continue;
            }
            AssetKind kind = AssetKind.fromCliName(part);
            if (kind == null) {
                throw new IllegalArgumentException("Неизвестный набор ассетов: " + part);
            }
            selectedAssets.add(kind);
        }
    }

    private static Path resolveOutputDirectory(Path output, Set<AssetKind> selectedAssets, Path root) {
        if (output != null) {
            return output;
        }
        if (selectedAssets.size() == 1) {
            AssetKind onlyAsset = selectedAssets.iterator().next();
            return onlyAsset.resolveDefaultOutputDirectory(root);
        }
        return DEFAULT_MULTI_ASSET_OUTPUT;
    }

    private static List<Integer> parseIds(String value) {
        List<Integer> ids = new ArrayList<>();
        Set<Integer> seenIds = new HashSet<>();
        for (String part : value.split(",", -1)) {
            String trimmedPart = part.trim();
            if (trimmedPart.isEmpty()) {
                throw new IllegalArgumentException("Пустой id карты в --ids: " + value);
            }
            int cardId;
            try {
                cardId = Integer.parseInt(trimmedPart);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Некорректный id карты в --ids: " + trimmedPart, exception);
            }
            if (cardId < 0 || cardId >= DeckKind.FULL.size()) {
                throw new IllegalArgumentException(
                        "id карты вне диапазона 0.." + (DeckKind.FULL.size() - 1) + ": " + cardId
                );
            }
            if (!seenIds.add(cardId)) {
                throw new IllegalArgumentException("Дублируется id карты в --ids: " + cardId);
            }
            ids.add(cardId);
        }
        return ids;
    }
}

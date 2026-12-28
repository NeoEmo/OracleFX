package org.fxstudy.oraclefx.utils;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.jar.JarFile;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.DailyPredictionVariant;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoCardMeaning;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoComposition;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.content.TarotContentLoader;
import org.fxstudy.oraclefx.logic.service.content.YesNoComposer;
import org.fxstudy.oraclefx.logic.service.content.YesNoContent;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.content.YesNoSeed;
import org.fxstudy.oraclefx.logic.service.content.YesNoSeedLoader;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.resources.ResourcePaths;

/**
 * Проверяет, что собранный JAR содержит ресурсы и модуль, а каталог читает
 * контент из JAR.
 */
public final class DistributionSmoke {
    private static final System.Logger LOGGER = System.getLogger(DistributionSmoke.class.getName());
    private static final int CARD_COUNT = DeckKind.FULL.size();
    private static final int MAJOR_ARCANA_COUNT = 22;
    private static final int THREE_CARD_POSITION_COUNT = 3;
    private static final int VARIANT_COUNT = 3;
    private static final List<String> FIXTURE_FILES = List.of(
            "cards.json",
            "predictions/daily.json",
            "predictions/question.json",
            "predictions/three-card.json",
            "text/oracle.json"
    );
    private static final List<String> REQUIRED_ENTRIES = requiredEntries();

    private DistributionSmoke() {
    }

    private static List<String> requiredEntries() {
        List<String> entries = new ArrayList<>();
        entries.add("module-info.class");
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            for (String fixture : FIXTURE_FILES) {
                entries.add(classpathEntry(ResourcePaths.fixture(language.code(), fixture)));
            }
        }
        entries.addAll(List.of(
                classpathEntry(ResourcePaths.YES_NO_SEED),
                messagesEntry(""),
                messagesEntry("_en"),
                classpathEntry(ResourcePaths.font("PT_Serif-Web-Regular.ttf")),
                classpathEntry(ResourcePaths.font("PT_Serif-Web-Bold.ttf")),
                classpathEntry(ResourcePaths.font("PT_Serif-Web-Italic.ttf")),
                classpathEntry(ResourcePaths.font("PT_Serif-Web-BoldItalic.ttf")),
                classpathEntry(ResourcePaths.font("OFL.txt")),
                classpathEntry(ResourcePaths.FXML_VIEW),
                classpathEntry(ResourcePaths.STYLES_CSS),
                classpathEntry(ResourcePaths.THEME_CSS),
                classpathEntry(ResourcePaths.music("AUTHORS.md")),
                classpathEntry(ResourcePaths.music("Nocturnal-Ritual.mp3")),
                classpathEntry(ResourcePaths.music("Nocturnal-Ritual-2.mp3")),
                classpathEntry(ResourcePaths.music("Fortune-Tellers-Chamber.mp3")),
                classpathEntry(ResourcePaths.music("Fortune-Tellers-Chamber-2.mp3")),
                classpathEntry(ResourcePaths.sfx("AUTHORS.md")),
                classpathEntry(ResourcePaths.sfx("ui/ui-click.wav")),
                classpathEntry(ResourcePaths.sfx("ui/reset.wav")),
                classpathEntry(ResourcePaths.sfx("cardSound/card-drop.wav")),
                classpathEntry(ResourcePaths.sfx("cardSound/card-pick.wav")),
                classpathEntry(ResourcePaths.sfx("cardSound/card-flip.wav")),
                classpathEntry(ResourcePaths.sfx("cardSound/card-flip-2.wav")),
                classpathEntry(ResourcePaths.sfx("cardSound/card-shuffle.wav")),
                classpathEntry(ResourcePaths.sfx("prediction/prediction-reveal.wav")),
                classpathEntry(ResourcePaths.sfx("oracle/oracle-voice.wav")),
                classpathEntry(ResourcePaths.sfx("oracle/oracle-blip.wav")),
                classpathEntry(ResourcePaths.DEFAULT_CURSOR),
                classpathEntry(ResourcePaths.INTERACTIVE_CURSOR),
                classpathEntry(ResourcePaths.TEXT_CURSOR),
                classpathEntry(ResourcePaths.CARDS_DIRECTORY + "README.md")
        ));
        return List.copyOf(entries);
    }

    private static String classpathEntry(String resourcePath) {
        return resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
    }

    private static String messagesEntry(String languageSuffix) {
        return ResourcePaths.MESSAGES_BUNDLE.replace('.', '/') + languageSuffix + ".properties";
    }

    @SuppressWarnings("java:S1172")
    public static void main(String[] arguments) throws Exception {
        checkResourcesPresent();
        Class.forName("com.google.gson.Gson");
        URL codeLocation = DistributionSmoke.class.getProtectionDomain().getCodeSource().getLocation();
        Path codeLocationPath = Path.of(codeLocation.toURI());
        if (Files.isRegularFile(codeLocationPath) && codeLocationPath.getFileName().toString().endsWith(".jar")) {
            checkJarEntries(codeLocationPath);
        }
        checkCatalogContent();
        checkYesNoContent();
        LOGGER.log(System.Logger.Level.INFO, "Distribution smoke OK: {0}", codeLocation);
    }

    private static void checkResourcesPresent() {
        for (String entry : REQUIRED_ENTRIES) {
            if (DistributionSmoke.class.getResource("/" + entry) == null) {
                throw new IllegalStateException("В classpath нет ресурса: " + entry);
            }
        }
        for (int cardId = 0; cardId < CARD_COUNT; cardId++) {
            String entry = classpathEntry(ResourcePaths.cardFace(cardId));
            if (DistributionSmoke.class.getResource("/" + entry) == null) {
                throw new IllegalStateException("В classpath нет PNG-ассета карты: " + entry);
            }
        }
    }

    private static void checkJarEntries(Path jarPath) throws IOException {
        try (JarFile jarFile = new JarFile(jarPath.toFile())) {
            for (String entry : REQUIRED_ENTRIES) {
                if (jarFile.getEntry(entry) == null) {
                    throw new IllegalStateException("В JAR нет записи: " + entry);
                }
            }
            for (int cardId = 0; cardId < CARD_COUNT; cardId++) {
                String entry = classpathEntry(ResourcePaths.cardFace(cardId));
                if (jarFile.getEntry(entry) == null) {
                    throw new IllegalStateException("В JAR нет PNG-ассета карты: " + entry);
                }
            }
        }
    }

    private static void checkCatalogContent() {
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            checkCatalogContent(TarotCatalog.standard(language));
            TarotContentLoader.loadOracleText(language);
        }
    }

    private static void checkCatalogContent(TarotCatalog catalog) {
        for (int cardId = 0; cardId < CARD_COUNT; cardId++) {
            if (catalog.cardName(cardId).isBlank()) {
                throw new IllegalStateException("Пустое название карты " + cardId);
            }
            checkDailyContent(catalog, cardId);
            checkVariants(catalog.userPredictionVariants(cardId), "Пустое толкование вопроса карты " + cardId);
            checkThreeCardContent(catalog, cardId);
        }
        for (int cardId = 0; cardId < MAJOR_ARCANA_COUNT; cardId++) {
            checkDailyContent(catalog, cardId);
        }
    }

    private static void checkDailyContent(TarotCatalog catalog, int cardId) {
        List<DailyPredictionVariant> variants = catalog.dailyPredictionVariants(cardId);
        if (variants.size() != VARIANT_COUNT) {
            throw new IllegalStateException("Неверное число дневных вариантов карты " + cardId);
        }
        if (new HashSet<>(variants).size() != VARIANT_COUNT) {
            throw new IllegalStateException("Дневные варианты карты должны различаться: " + cardId);
        }
        for (int variantIndex = 0; variantIndex < variants.size(); variantIndex++) {
            DailyPredictionVariant variant = variants.get(variantIndex);
            if (variant == null) {
                throw new IllegalStateException("Пустой дневной вариант карты " + cardId + " вариант " + variantIndex);
            }
            checkDailyField(variant.energy(), cardId, variantIndex, "energy");
            checkDailyField(variant.attention(), cardId, variantIndex, "attention");
            checkDailyField(variant.advice(), cardId, variantIndex, "advice");
            checkDailyField(variant.possibilities(), cardId, variantIndex, "possibilities");
            checkDailyField(variant.lesson(), cardId, variantIndex, "lesson");
        }
    }

    private static void checkDailyField(String value, int cardId, int variantIndex, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Пустое дневное поле " + field + " карты " + cardId + " вариант " + variantIndex
            );
        }
    }

    private static void checkThreeCardContent(TarotCatalog catalog, int cardId) {
        for (int position = 0; position < THREE_CARD_POSITION_COUNT; position++) {
            checkVariants(
                    catalog.predictionX3Variants(cardId, position),
                    "Пустой трёхкарточный текст для карты " + cardId + " позиция " + position
            );
        }
    }

    private static void checkVariants(List<String> variants, String message) {
        if (variants.size() != VARIANT_COUNT) {
            throw new IllegalStateException(message + ": ожидалось вариантов " + VARIANT_COUNT);
        }
        for (String variant : variants) {
            if (variant.isBlank()) {
                throw new IllegalStateException(message);
            }
        }
    }

    private static void checkYesNoContent() throws IOException {
        YesNoSeed seed = YesNoSeedLoader.loadStandard();
        YesNoComposer composer = new YesNoComposer();
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            YesNoContent content = seed.content(language);
            if (content.cardMeanings().size() != YesNoContent.CARD_COUNT) {
                throw new IllegalStateException("Неполный глоссарий «Да или Нет»: " + language);
            }
            for (YesNoCardMeaning meaning : content.cardMeanings().values()) {
                checkVariants(meaning.yesVariants(), "Пустой вариант «Да» карты " + meaning.cardId());
                checkVariants(meaning.noVariants(), "Пустой вариант «Нет» карты " + meaning.cardId());
                checkVariants(meaning.recommendationVariants(), "Пустой вариант рекомендации карты "
                        + meaning.cardId());
            }
            YesNoComposition composition = composer.compose(content, List.of(0, 1, 2), 0);
            if (composition.fullText().isBlank() || !composition.fullText().contains(composition.outcomeLine())) {
                throw new IllegalStateException("Пустая композиция «Да или Нет»: " + language);
            }
        }
        Path temporaryDirectory = Path.of("target", "distribution-smoke-" + UUID.randomUUID());
        Files.createDirectories(temporaryDirectory);
        try {
            Path databaseFile = temporaryDirectory.resolve("content.mv.db");
            YesNoContentRepository repository = YesNoContentRepository.embedded(databaseFile);
            for (InterfaceLanguage language : InterfaceLanguage.values()) {
                if (!seed.content(language).equals(repository.content(language))) {
                    throw new IllegalStateException("H2-репозиторий вернул неполный контент «Да или Нет»: "
                            + language);
                }
            }
            if (!Files.isRegularFile(databaseFile)) {
                throw new IllegalStateException("H2-база контента не создана: " + databaseFile);
            }
        } finally {
            deleteRecursively(temporaryDirectory);
        }
    }

    private static void deleteRecursively(Path root) {
        try (var paths = Files.walk(root)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        } catch (IOException ignored) {
            // Временный каталог distribution-smoke мог остаться занятым на Windows.
        }
    }
}

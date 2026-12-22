package org.fxstudy.oraclefx.utils;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.jar.JarFile;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.service.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.TarotContentLoader;

/**
 * Проверяет, что собранный JAR содержит ресурсы и модуль, а каталог читает
 * контент из JAR.
 */
public final class DistributionSmoke {
    private static final System.Logger LOGGER = System.getLogger(DistributionSmoke.class.getName());
    private static final int CARD_COUNT = 78;
    private static final int MAJOR_ARCANA_COUNT = 22;
    private static final int THREE_CARD_POSITION_COUNT = 3;
    private static final List<String> REQUIRED_ENTRIES = List.of(
            "module-info.class",
            "org/fxstudy/oraclefx/fixtures/cards.json",
            "org/fxstudy/oraclefx/fixtures/predictions/question.json",
            "org/fxstudy/oraclefx/fixtures/predictions/full-one.json",
            "org/fxstudy/oraclefx/fixtures/predictions/major-one.json",
            "org/fxstudy/oraclefx/fixtures/predictions/three-card.json",
            "org/fxstudy/oraclefx/fixtures/text/oracle.json",
            "org/fxstudy/oraclefx/messages.properties",
            "org/fxstudy/oraclefx/messages_en.properties",
            "org/fxstudy/oraclefx/fonts/PT_Serif-Web-Regular.ttf",
            "org/fxstudy/oraclefx/fonts/PT_Serif-Web-Bold.ttf",
            "org/fxstudy/oraclefx/fonts/PT_Serif-Web-Italic.ttf",
            "org/fxstudy/oraclefx/fonts/PT_Serif-Web-BoldItalic.ttf",
            "org/fxstudy/oraclefx/fonts/OFL.txt",
            "org/fxstudy/oraclefx/hello-view.fxml",
            "org/fxstudy/oraclefx/styles/Styles.css",
            "org/fxstudy/oraclefx/styles/Theme.css"
    );

    private DistributionSmoke() {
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
        LOGGER.log(System.Logger.Level.INFO, "Distribution smoke OK: {0}", codeLocation);
    }

    private static void checkResourcesPresent() {
        for (String entry : REQUIRED_ENTRIES) {
            if (DistributionSmoke.class.getResource("/" + entry) == null) {
                throw new IllegalStateException("В classpath нет ресурса: " + entry);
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
        }
    }

    private static void checkCatalogContent() {
        TarotCatalog catalog = TarotCatalog.standard();
        for (int cardId = 0; cardId < CARD_COUNT; cardId++) {
            if (catalog.cardName(cardId).isBlank()
                    || catalog.prediction(cardId).isBlank()
                    || catalog.userPrediction(cardId).isBlank()) {
                throw new IllegalStateException("Пустой контент для карты " + cardId);
            }
            checkThreeCardContent(catalog, cardId);
        }
        for (int cardId = 0; cardId < MAJOR_ARCANA_COUNT; cardId++) {
            if (catalog.majorPrediction(cardId).isBlank()) {
                throw new IllegalStateException("Пустое предсказание старшего аркана " + cardId);
            }
        }
        OracleText oracle = TarotContentLoader.loadOracleText();
        if (oracle.welcome().isBlank()
                || oracle.intro().isBlank()
                || oracle.drawPrompt().isBlank()
                || oracle.pastPrompt().isBlank()
                || oracle.presentPrompt().isBlank()
                || oracle.futurePrompt().isBlank()
                || oracle.pastLabel().isBlank()
                || oracle.presentLabel().isBlank()
                || oracle.futureLabel().isBlank()
                || oracle.reshufflePhrase().isBlank()) {
            throw new IllegalStateException("Пустой текст Оракула");
        }
    }

    private static void checkThreeCardContent(TarotCatalog catalog, int cardId) {
        for (int position = 0; position < THREE_CARD_POSITION_COUNT; position++) {
            if (catalog.predictionX3(cardId, position).isBlank()) {
                throw new IllegalStateException("Пустой трёхкарточный текст для карты " + cardId);
            }
        }
    }
}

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
    private static final List<String> REQUIRED_ENTRIES = List.of(
            "module-info.class",
            "org/fxstudy/oraclefx/fixtures/cards.json",
            "org/fxstudy/oraclefx/fixtures/predictions/question.json",
            "org/fxstudy/oraclefx/fixtures/predictions/full-one.json",
            "org/fxstudy/oraclefx/fixtures/predictions/major-one.json",
            "org/fxstudy/oraclefx/fixtures/predictions/three-card.json",
            "org/fxstudy/oraclefx/fixtures/text/oracle.json",
            "org/fxstudy/oraclefx/messages.properties",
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
    public static void main(String[] args) throws Exception {
        checkResourcesPresent();
        Class.forName("com.google.gson.Gson");
        URL location = DistributionSmoke.class.getProtectionDomain().getCodeSource().getLocation();
        Path locationPath = Path.of(location.toURI());
        if (Files.isRegularFile(locationPath) && locationPath.getFileName().toString().endsWith(".jar")) {
            checkJarEntries(locationPath);
        }
        checkCatalogContent();
        LOGGER.log(System.Logger.Level.INFO, "Distribution smoke OK: {0}", location);
    }

    private static void checkResourcesPresent() {
        for (String entry : REQUIRED_ENTRIES) {
            if (DistributionSmoke.class.getResource("/" + entry) == null) {
                throw new IllegalStateException("В classpath нет ресурса: " + entry);
            }
        }
    }

    private static void checkJarEntries(Path jarPath) throws IOException {
        try (JarFile jar = new JarFile(jarPath.toFile())) {
            for (String entry : REQUIRED_ENTRIES) {
                if (jar.getEntry(entry) == null) {
                    throw new IllegalStateException("В JAR нет записи: " + entry);
                }
            }
        }
    }

    private static void checkCatalogContent() {
        TarotCatalog catalog = TarotCatalog.standard();
        for (int id = 0; id < 78; id++) {
            if (catalog.cardName(id).isBlank()
                    || catalog.prediction(id).isBlank()
                    || catalog.userPrediction(id).isBlank()) {
                throw new IllegalStateException("Пустой контент для карты " + id);
            }
            checkThreeCardContent(catalog, id);
        }
        for (int id = 0; id < 22; id++) {
            if (catalog.majorPrediction(id).isBlank()) {
                throw new IllegalStateException("Пустое предсказание старшего аркана " + id);
            }
        }
        OracleText oracle = TarotContentLoader.loadOracleText();
        if (oracle.welcome().isBlank() || oracle.intro().isBlank()) {
            throw new IllegalStateException("Пустой текст Оракула");
        }
    }

    private static void checkThreeCardContent(TarotCatalog catalog, int id) {
        for (int position = 0; position < 3; position++) {
            if (catalog.predictionX3(id, position).isBlank()) {
                throw new IllegalStateException("Пустой трёхкарточный текст для карты " + id);
            }
        }
    }
}

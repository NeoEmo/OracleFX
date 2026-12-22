package org.fxstudy.oraclefx.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.service.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.Messages;
import org.fxstudy.oraclefx.logic.service.OracleTextService;

/**
 * Прогоняет основные сценарии интерфейса и сохраняет контрольные кадры.
 */
public final class UiSmoke {
    private static final int SCENE_WIDTH = 1400;
    private static final int SCENE_HEIGHT = 800;
    private static final String QUESTION = "Будет ли успех?";
    private static final System.Logger LOGGER = System.getLogger(UiSmoke.class.getName());
    private static final AtomicReference<Throwable> UNCAUGHT_ERROR = new AtomicReference<>();
    private static final int PIXEL_SAMPLE_STEP = 4;
    private static final int MIN_DISTINCT_PIXEL_COUNT = 200;
    private static final int MIN_CHANGED_PIXEL_COUNT = 20;
    private static final long STARTUP_TIMEOUT_MS = 15_000L;
    private static final long SCENARIO_TIMEOUT_MS = 30_000L;
    private static final long POLL_INTERVAL_MS = 50L;
    private static final long TEXT_STABLE_DURATION_MS = 600L;
    private static final int INITIAL_ANIMATION_DELAY_MS = 250;
    private static final int DEAL_ANIMATION_START_DELAY_MS = 80;
    private static final int DEAL_ANIMATION_STEP_DELAY_MS = 350;
    private static final int RESET_DELAY_MS = 150;

    private UiSmoke() {
    }

    public static void main(String[] arguments) throws Exception {
        Path outputDirectory = Path.of(arguments.length > 0 ? arguments[0] : "target/ui-smoke");
        Files.createDirectories(outputDirectory);
        Thread.setDefaultUncaughtExceptionHandler((thread, uncaughtError) -> UNCAUGHT_ERROR.compareAndSet(
                null,
                uncaughtError
        ));
        AtomicReference<Exception> failure = new AtomicReference<>();
        AtomicReference<Scene> sceneReference = new AtomicReference<>();
        AtomicReference<TarotController> controllerReference = new AtomicReference<>();
        CountDownLatch startupCompleted = new CountDownLatch(1);
        Platform.startup(() -> {
            Thread
                .currentThread()
                .setUncaughtExceptionHandler((thread, uncaughtError) -> UNCAUGHT_ERROR.compareAndSet(
                        null,
                        uncaughtError
                ));
            try {
                FXMLLoader loader = new FXMLLoader(UiSmoke.class.getResource("/org/fxstudy/oraclefx/hello-view.fxml"));
                Parent root = loader.load();
                TarotController controller = loader.getController();
                Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
                scene.getStylesheets().add(UiSmoke.class
                    .getResource("/org/fxstudy/oraclefx/styles/Styles.css")
                    .toExternalForm()
                );
                scene.getStylesheets().add(UiSmoke.class
                    .getResource("/org/fxstudy/oraclefx/styles/Theme.css")
                    .toExternalForm()
                );
                Stage stage = new Stage();
                stage.setTitle("OracleFX UI smoke");
                stage.setScene(scene);
                stage.show();
                sceneReference.set(scene);
                controllerReference.set(controller);
            } catch (Exception exception) {
                failure.set(exception);
            } finally {
                startupCompleted.countDown();
            }
        });
        startupCompleted.await();
        if (failure.get() != null) {
            throw new IllegalStateException("Не удалось открыть сцену", failure.get());
        }
        Exception scenarioFailure = null;
        try {
            runScenario(outputDirectory, sceneReference.get(), controllerReference.get());
        } catch (Exception exception) {
            scenarioFailure = exception;
        }
        if (failure.get() != null && scenarioFailure == null) {
            scenarioFailure = failure.get();
        }
        if (UNCAUGHT_ERROR.get() != null && scenarioFailure == null) {
            scenarioFailure = new IllegalStateException("Необработанное исключение FX", UNCAUGHT_ERROR.get());
        }
        Platform.exit();
        if (scenarioFailure != null) {
            throw new IllegalStateException("UI smoke failed", scenarioFailure);
        }
        System.exit(0);
    }

    private static void runScenario(Path outputDirectory, Scene scene, TarotController controller) throws Exception {
        OracleText oracleText = OracleTextService.load(new Messages(InterfaceLanguage.RU));
        waitUntil(
                "приветствие в chat",
                () -> onFxThread(() -> controller.chat.getText()).equals(oracleText.welcome()),
                STARTUP_TIMEOUT_MS
        );
        WritableImage initialFrame = snapshot(scene);
        save(initialFrame, outputDirectory.resolve("01-start-a.png"));
        Thread.sleep(INITIAL_ANIMATION_DELAY_MS);
        WritableImage initialFrameLater = snapshot(scene);
        save(initialFrameLater, outputDirectory.resolve("01-start-b.png"));
        assertHasContent(initialFrame, "стартовая сцена");
        assertFramesDiffer(initialFrame, initialFrameLater, "анимация стартовой сцены");

        String previousCardText = onFxThread(() -> controller.card.getText());
        String previousPredictionText = onFxThread(() -> controller.prediction.getText());
        onFxThread(() -> {
            findButton(scene, "Полная колода").fire();
            return null;
        });
        waitUntil(
                "вступление перед одной картой",
                () -> onFxThread(() -> controller.chat.getText()).equals(oracleText.intro()),
                STARTUP_TIMEOUT_MS
        );
        Thread.sleep(DEAL_ANIMATION_START_DELAY_MS);
        WritableImage firstDealFrame = snapshot(scene);
        save(firstDealFrame, outputDirectory.resolve("02-deal-start.png"));
        Thread.sleep(DEAL_ANIMATION_STEP_DELAY_MS);
        WritableImage secondDealFrame = snapshot(scene);
        save(secondDealFrame, outputDirectory.resolve("02-deal-mid.png"));
        assertFramesDiffer(firstDealFrame, secondDealFrame, "анимация раздачи карты");
        waitUntilAllTextAreasNonBlank(controller, previousCardText, previousPredictionText, SCENARIO_TIMEOUT_MS);
        waitUntilTextStable(
                controller,
                tarotController -> tarotController.prediction.getText(),
                previousPredictionText,
                SCENARIO_TIMEOUT_MS
        );
        assertNonBlank(onFxThread(() -> controller.card.getText()), "название карты после расклада на одну карту");
        assertNonBlank(onFxThread(() -> controller.prediction.getText()), "предсказание после расклада на одну карту");
        WritableImage oneCardFrame = snapshot(scene);
        save(oneCardFrame, outputDirectory.resolve("03-one-card.png"));
        assertHasContent(oneCardFrame, "расклад на одну карту");

        previousCardText = onFxThread(() -> controller.card.getText());
        previousPredictionText = onFxThread(() -> controller.prediction.getText());
        onFxThread(() -> {
            findButton(scene, "Полная · 3 карты").fire();
            return null;
        });
        waitUntil(
                "вступление перед тремя картами",
                () -> onFxThread(() -> controller.chat.getText()).equals(oracleText.intro()),
                STARTUP_TIMEOUT_MS
        );
        waitUntilAllTextAreasNonBlank(controller, previousCardText, previousPredictionText, SCENARIO_TIMEOUT_MS);
        waitUntilTextStable(
                controller,
                tarotController -> tarotController.prediction.getText(),
                previousPredictionText,
                SCENARIO_TIMEOUT_MS
        );
        String threeCardsText = onFxThread(() -> controller.card.getText());
        assertEquals(3, threeCardsText.split("\n\n").length, "количество карт в раскладе на три карты");
        assertNonBlank(onFxThread(() -> controller.prediction.getText()), "предсказание расклада на три карты");
        WritableImage threeCardsFrame = snapshot(scene);
        save(threeCardsFrame, outputDirectory.resolve("04-three-cards.png"));
        assertHasContent(threeCardsFrame, "расклад на три карты");

        previousCardText = onFxThread(() -> controller.card.getText());
        previousPredictionText = onFxThread(() -> controller.prediction.getText());
        onFxThread(() -> {
            controller.questionField.setText(QUESTION);
            controller.handleQuestion(new ActionEvent());
            return null;
        });
        waitUntil(
                "вступление перед предсказанием на вопрос",
                () -> onFxThread(() -> controller.chat.getText()).equals(oracleText.intro()),
                STARTUP_TIMEOUT_MS
        );
        waitUntilAllTextAreasNonBlank(controller, previousCardText, previousPredictionText, SCENARIO_TIMEOUT_MS);
        waitUntilTextStable(
                controller,
                tarotController -> tarotController.prediction.getText(),
                previousPredictionText,
                SCENARIO_TIMEOUT_MS
        );
        String questionPrediction = onFxThread(() -> controller.prediction.getText());
        if (!questionPrediction.contains(QUESTION)) {
            throw new IllegalStateException("Текст предсказания не содержит заданный вопрос: " + questionPrediction);
        }
        assertNonBlank(onFxThread(() -> controller.card.getText()), "карта для предсказания на вопрос");
        WritableImage questionFrame = snapshot(scene);
        save(questionFrame, outputDirectory.resolve("05-question.png"));
        assertHasContent(questionFrame, "предсказание на вопрос");

        onFxThread(() -> {
            findButton(scene, "Сброс колоды").fire();
            return null;
        });
        Thread.sleep(RESET_DELAY_MS);
        WritableImage resetFrame = snapshot(scene);
        save(resetFrame, outputDirectory.resolve("06-after-reset.png"));
        assertHasContent(resetFrame, "сцена после сброса колоды");
        LOGGER.log(System.Logger.Level.INFO, "UI smoke OK; кадры сохранены в {0}", outputDirectory.toAbsolutePath());
    }

    private static Button findButton(Scene scene, String buttonText) {
        for (Node node : scene.getRoot().lookupAll(".button")) {
            if (node instanceof Button button && buttonText.equals(button.getText())) {
                return button;
            }
        }
        throw new IllegalStateException("Не найдена кнопка: " + buttonText);
    }

    private static void waitUntilAllTextAreasNonBlank(
            TarotController controller,
            String previousCardText,
            String previousPredictionText,
            long timeoutMs
    ) throws Exception {
        waitUntil("непустой текст во всех трёх TextArea", () -> {
            String chatText = onFxThread(() -> controller.chat.getText());
            String cardText = onFxThread(() -> controller.card.getText());
            String predictionText = onFxThread(() -> controller.prediction.getText());
            return !chatText.isBlank()
                    && !cardText.isBlank()
                    && !cardText.equals(previousCardText)
                    && !predictionText.isBlank()
                    && !predictionText.equals(previousPredictionText);
        }, timeoutMs);
    }

    private static void waitUntilTextStable(
            TarotController controller,
            Function<TarotController, String> textGetter,
            String previousText,
            long timeoutMs
    ) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        String lastText = previousText;
        long stableSince = System.currentTimeMillis();
        while (System.currentTimeMillis() < deadline) {
            checkUncaughtError();
            String currentText = onFxThread(() -> textGetter.apply(controller));
            if (!currentText.equals(lastText)) {
                lastText = currentText;
                stableSince = System.currentTimeMillis();
            } else if (!currentText.isBlank()
                    && !currentText.equals(previousText)
                    && System.currentTimeMillis() - stableSince >= TEXT_STABLE_DURATION_MS) {
                return;
            }
            Thread.sleep(POLL_INTERVAL_MS);
        }
        throw new IllegalStateException("????? ?? ???????????????? ?? " + timeoutMs + " ??");
    }

    private static void waitUntil(String description, Callable<Boolean> condition, long timeoutMs) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            checkUncaughtError();
            if (Boolean.TRUE.equals(condition.call())) {
                return;
            }
            Thread.sleep(POLL_INTERVAL_MS);
        }
        throw new IllegalStateException("?? ?????????: " + description);
    }

    private static void checkUncaughtError() {
        Throwable uncaughtError = UNCAUGHT_ERROR.get();
        if (uncaughtError != null) {
            throw new IllegalStateException("?????????????? ?????????? FX", uncaughtError);
        }
    }

    private static <T> T onFxThread(Callable<T> action) throws Exception {
        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Exception> capturedException = new AtomicReference<>();
        CountDownLatch completionLatch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                result.set(action.call());
            } catch (Exception exception) {
                capturedException.set(exception);
            } finally {
                completionLatch.countDown();
            }
        });
        completionLatch.await();
        if (capturedException.get() != null) {
            throw capturedException.get();
        }
        return result.get();
    }

    private static WritableImage snapshot(Scene scene) throws Exception {
        return onFxThread(() -> scene.snapshot(null));
    }

    private static void save(WritableImage image, Path path) throws IOException {
        PngWriter.write(path, image);
    }

    private static void assertHasContent(WritableImage image, String frameName) {
        PixelReader pixelReader = image.getPixelReader();
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        int referencePixel = pixelReader.getArgb(0, 0);
        int distinctPixelCount = 0;
        for (int rowIndex = 0; rowIndex < height; rowIndex += PIXEL_SAMPLE_STEP) {
            for (int column = 0; column < width; column += PIXEL_SAMPLE_STEP) {
                int pixel = pixelReader.getArgb(column, rowIndex);
                if (pixel != referencePixel && pixel != 0) {
                    distinctPixelCount++;
                    if (distinctPixelCount > MIN_DISTINCT_PIXEL_COUNT) {
                        return;
                    }
                }
            }
        }
        throw new IllegalStateException("???? ???????? ??????: " + frameName);
    }

    private static void assertFramesDiffer(WritableImage first, WritableImage second, String frameName) {
        if (first.getWidth() != second.getWidth() || first.getHeight() != second.getHeight()) {
            throw new IllegalStateException("??????? ?????? ?? ?????????: " + frameName);
        }
        PixelReader firstReader = first.getPixelReader();
        PixelReader secondReader = second.getPixelReader();
        int changedPixelCount = 0;
        for (int rowIndex = 0; rowIndex < (int) first.getHeight(); rowIndex += PIXEL_SAMPLE_STEP) {
            for (int column = 0; column < (int) first.getWidth(); column += PIXEL_SAMPLE_STEP) {
                if (firstReader.getArgb(column, rowIndex) != secondReader.getArgb(column, rowIndex)) {
                    changedPixelCount++;
                    if (changedPixelCount > MIN_CHANGED_PIXEL_COUNT) {
                        return;
                    }
                }
            }
        }
        throw new IllegalStateException("????? ?? ??????????: " + frameName);
    }

    private static void assertNonBlank(String text, String description) {
        if (text == null || text.isBlank()) {
            throw new IllegalStateException("???????? ???????? ?????: " + description);
        }
    }

    private static void assertEquals(int expected, int actual, String description) {
        if (expected != actual) {
            throw new IllegalStateException(description + ": ????????? " + expected + ", ???????? " + actual);
        }
    }
}

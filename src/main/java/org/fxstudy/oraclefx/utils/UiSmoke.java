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

    private UiSmoke() {
    }

    public static void main(String[] args) throws Exception {
        Path outputDirectory = Path.of(args.length > 0 ? args[0] : "target/ui-smoke");
        Files.createDirectories(outputDirectory);
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> UNCAUGHT_ERROR.compareAndSet(null, error));
        AtomicReference<Exception> failure = new AtomicReference<>();
        AtomicReference<Scene> sceneReference = new AtomicReference<>();
        AtomicReference<TarotController> controllerReference = new AtomicReference<>();
        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(() -> {
            Thread
                .currentThread()
                .setUncaughtExceptionHandler((thread, error) -> UNCAUGHT_ERROR.compareAndSet(null, error));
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
            } catch (Exception e) {
                failure.set(e);
            } finally {
                started.countDown();
            }
        });
        started.await();
        if (failure.get() != null) {
            throw new IllegalStateException("Не удалось открыть сцену", failure.get());
        }
        Exception scenarioFailure = null;
        try {
            runScenario(outputDirectory, sceneReference.get(), controllerReference.get());
        } catch (Exception e) {
            scenarioFailure = e;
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
        OracleText oracleText = OracleTextService.load();
        waitUntil(
                "приветствие в chat",
                () -> onFxThread(() -> controller.chat.getText()).equals(oracleText.welcome()),
                15_000
        );
        WritableImage startA = snapshot(scene);
        save(startA, outputDirectory.resolve("01-start-a.png"));
        Thread.sleep(250);
        WritableImage startB = snapshot(scene);
        save(startB, outputDirectory.resolve("01-start-b.png"));
        assertHasContent(startA, "стартовая сцена");
        assertFramesDiffer(startA, startB, "анимация стартовой сцены");

        String previousCard = onFxThread(() -> controller.card.getText());
        String previousPrediction = onFxThread(() -> controller.prediction.getText());
        onFxThread(() -> {
            findButton(scene, "Полная колода").fire();
            return null;
        });
        waitUntil(
                "вступление перед одной картой",
                () -> onFxThread(() -> controller.chat.getText()).equals(oracleText.intro()),
                15_000
        );
        Thread.sleep(80);
        WritableImage dealA = snapshot(scene);
        save(dealA, outputDirectory.resolve("02-deal-start.png"));
        Thread.sleep(350);
        WritableImage dealB = snapshot(scene);
        save(dealB, outputDirectory.resolve("02-deal-mid.png"));
        assertFramesDiffer(dealA, dealB, "анимация раздачи карты");
        waitUntilAllTextAreasNonBlank(controller, previousCard, previousPrediction, 30_000);
        waitUntilTextStable(controller, c -> c.prediction.getText(), previousPrediction, 30_000);
        assertNonBlank(onFxThread(() -> controller.card.getText()), "название карты после расклада на одну карту");
        assertNonBlank(onFxThread(() -> controller.prediction.getText()), "предсказание после расклада на одну карту");
        WritableImage oneCard = snapshot(scene);
        save(oneCard, outputDirectory.resolve("03-one-card.png"));
        assertHasContent(oneCard, "расклад на одну карту");

        previousCard = onFxThread(() -> controller.card.getText());
        previousPrediction = onFxThread(() -> controller.prediction.getText());
        onFxThread(() -> {
            findButton(scene, "Полная · 3 карты").fire();
            return null;
        });
        waitUntil(
                "вступление перед тремя картами",
                () -> onFxThread(() -> controller.chat.getText()).equals(oracleText.intro()),
                15_000
        );
        waitUntilAllTextAreasNonBlank(controller, previousCard, previousPrediction, 30_000);
        waitUntilTextStable(controller, c -> c.prediction.getText(), previousPrediction, 30_000);
        String threeCardsText = onFxThread(() -> controller.card.getText());
        assertEquals(3, threeCardsText.split("\n\n").length, "количество карт в раскладе на три карты");
        assertNonBlank(onFxThread(() -> controller.prediction.getText()), "предсказание расклада на три карты");
        WritableImage threeCards = snapshot(scene);
        save(threeCards, outputDirectory.resolve("04-three-cards.png"));
        assertHasContent(threeCards, "расклад на три карты");

        previousCard = onFxThread(() -> controller.card.getText());
        previousPrediction = onFxThread(() -> controller.prediction.getText());
        onFxThread(() -> {
            controller.questionField.setText(QUESTION);
            controller.handleQuestion(new ActionEvent());
            return null;
        });
        waitUntil(
                "вступление перед предсказанием на вопрос",
                () -> onFxThread(() -> controller.chat.getText()).equals(oracleText.intro()),
                15_000
        );
        waitUntilAllTextAreasNonBlank(controller, previousCard, previousPrediction, 30_000);
        waitUntilTextStable(controller, c -> c.prediction.getText(), previousPrediction, 30_000);
        String questionAnswer = onFxThread(() -> controller.prediction.getText());
        if (!questionAnswer.contains(QUESTION)) {
            throw new IllegalStateException("Текст предсказания не содержит заданный вопрос: " + questionAnswer);
        }
        assertNonBlank(onFxThread(() -> controller.card.getText()), "карта для предсказания на вопрос");
        WritableImage question = snapshot(scene);
        save(question, outputDirectory.resolve("05-question.png"));
        assertHasContent(question, "предсказание на вопрос");

        onFxThread(() -> {
            findButton(scene, "Сброс колоды").fire();
            return null;
        });
        Thread.sleep(150);
        WritableImage reset = snapshot(scene);
        save(reset, outputDirectory.resolve("06-after-reset.png"));
        assertHasContent(reset, "сцена после сброса колоды");
        LOGGER.log(System.Logger.Level.INFO, "UI smoke OK; кадры сохранены в {0}", outputDirectory.toAbsolutePath());
    }

    private static Button findButton(Scene scene, String text) {
        for (Node node : scene.getRoot().lookupAll(".button")) {
            if (node instanceof Button button && text.equals(button.getText())) {
                return button;
            }
        }
        throw new IllegalStateException("Не найдена кнопка: " + text);
    }

    private static void waitUntilAllTextAreasNonBlank(
            TarotController controller,
            String previousCard,
            String previousPrediction,
            long timeoutMs
    ) throws Exception {
        waitUntil("непустой текст во всех трёх TextArea", () -> {
            String chat = onFxThread(() -> controller.chat.getText());
            String card = onFxThread(() -> controller.card.getText());
            String prediction = onFxThread(() -> controller.prediction.getText());
            return !chat.isBlank()
                    && !card.isBlank()
                    && !card.equals(previousCard)
                    && !prediction.isBlank()
                    && !prediction.equals(previousPrediction);
        }, timeoutMs);
    }

    private static void waitUntilTextStable(
            TarotController controller,
            Function<TarotController, String> getter,
            String previous,
            long timeoutMs
    ) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        String last = previous;
        long stableSince = System.currentTimeMillis();
        while (System.currentTimeMillis() < deadline) {
            checkUncaughtError();
            String current = onFxThread(() -> getter.apply(controller));
            if (!current.equals(last)) {
                last = current;
                stableSince = System.currentTimeMillis();
            } else if (!current.isBlank()
                    && !current.equals(previous)
                    && System.currentTimeMillis() - stableSince >= 600) {
                return;
            }
            Thread.sleep(50);
        }
        throw new IllegalStateException("Текст не стабилизировался за " + timeoutMs + " мс");
    }

    private static void waitUntil(String name, Callable<Boolean> condition, long timeoutMs) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            checkUncaughtError();
            if (Boolean.TRUE.equals(condition.call())) {
                return;
            }
            Thread.sleep(50);
        }
        throw new IllegalStateException("Не дождались: " + name);
    }

    private static void checkUncaughtError() {
        Throwable error = UNCAUGHT_ERROR.get();
        if (error != null) {
            throw new IllegalStateException("Необработанное исключение FX", error);
        }
    }

    private static <T> T onFxThread(Callable<T> action) throws Exception {
        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Exception> error = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                result.set(action.call());
            } catch (Exception e) {
                error.set(e);
            } finally {
                latch.countDown();
            }
        });
        latch.await();
        if (error.get() != null) {
            throw error.get();
        }
        return result.get();
    }

    private static WritableImage snapshot(Scene scene) throws Exception {
        return onFxThread(() -> scene.snapshot(null));
    }

    private static void save(WritableImage image, Path path) throws IOException {
        PngWriter.write(path, image);
    }

    private static void assertHasContent(WritableImage image, String name) {
        PixelReader reader = image.getPixelReader();
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        int first = reader.getArgb(0, 0);
        int distinct = 0;
        for (int y = 0; y < height; y += 4) {
            for (int x = 0; x < width; x += 4) {
                int argb = reader.getArgb(x, y);
                if (argb != first && argb != 0) {
                    distinct++;
                    if (distinct > 200) {
                        return;
                    }
                }
            }
        }
        throw new IllegalStateException("Кадр выглядит пустым: " + name);
    }

    private static void assertFramesDiffer(WritableImage first, WritableImage second, String name) {
        if (first.getWidth() != second.getWidth() || first.getHeight() != second.getHeight()) {
            throw new IllegalStateException("Размеры кадров не совпадают: " + name);
        }
        PixelReader firstReader = first.getPixelReader();
        PixelReader secondReader = second.getPixelReader();
        int changed = 0;
        for (int y = 0; y < (int) first.getHeight(); y += 4) {
            for (int x = 0; x < (int) first.getWidth(); x += 4) {
                if (firstReader.getArgb(x, y) != secondReader.getArgb(x, y)) {
                    changed++;
                    if (changed > 20) {
                        return;
                    }
                }
            }
        }
        throw new IllegalStateException("Кадры не изменились: " + name);
    }

    private static void assertNonBlank(String text, String name) {
        if (text == null || text.isBlank()) {
            throw new IllegalStateException("Ожидался непустой текст: " + name);
        }
    }

    private static void assertEquals(int expected, int actual, String name) {
        if (expected != actual) {
            throw new IllegalStateException(name + ": ожидалось " + expected + ", получено " + actual);
        }
    }
}

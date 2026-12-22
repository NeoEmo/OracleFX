package org.fxstudy.oraclefx.tools;

import java.awt.image.BufferedImage;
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
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javax.imageio.ImageIO;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.service.OracleTextService;

/**
 * Прогоняет основные сценарии интерфейса и сохраняет контрольные кадры.
 */
public final class UiSmoke {
    private static final int SCENE_W = 1400;
    private static final int SCENE_H = 800;
    private static final String QUESTION = "Будет ли успех?";
    private static final System.Logger LOGGER = System.getLogger(UiSmoke.class.getName());

    private UiSmoke() {
    }

    public static void main(String[] args) throws Exception {
        Path outDir = Path.of(args.length > 0 ? args[0] : "target/ui-smoke");
        Files.createDirectories(outDir);
        AtomicReference<Exception> failure = new AtomicReference<>();
        AtomicReference<Scene> sceneRef = new AtomicReference<>();
        AtomicReference<TarotController> controllerRef = new AtomicReference<>();
        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(UiSmoke.class.getResource("/org/fxstudy/oraclefx/hello-view.fxml"));
                Parent root = loader.load();
                TarotController controller = loader.getController();
                Scene scene = new Scene(root, SCENE_W, SCENE_H);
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
                sceneRef.set(scene);
                controllerRef.set(controller);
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
            runScenario(outDir, sceneRef.get(), controllerRef.get());
        } catch (Exception e) {
            scenarioFailure = e;
        }
        if (failure.get() != null && scenarioFailure == null) {
            scenarioFailure = failure.get();
        }
        Platform.exit();
        if (scenarioFailure != null) {
            throw new IllegalStateException("UI smoke failed", scenarioFailure);
        }
        System.exit(0);
    }

    private static void runScenario(Path outDir, Scene scene, TarotController controller) throws Exception {
        OracleText oracleText = OracleTextService.load();
        waitFor("приветствие", () -> fx(() -> controller.chat.getText()).equals(oracleText.welcome()), 15_000);
        BufferedImage startA = snapshot(scene);
        save(startA, outDir.resolve("01-start-a.png"));
        Thread.sleep(250);
        BufferedImage startB = snapshot(scene);
        save(startB, outDir.resolve("01-start-b.png"));
        assertHasContent(startA, "стартовая сцена");
        assertFramesDiffer(startA, startB, "анимация стартовой сцены");

        fx(() -> {
            button(scene, "Полная колода").fire();
            return null;
        });
        waitFor(
                "вступление перед одной картой",
                () -> fx(() -> controller.chat.getText()).equals(oracleText.intro()),
                15_000
        );
        Thread.sleep(80);
        BufferedImage dealA = snapshot(scene);
        save(dealA, outDir.resolve("02-deal-start.png"));
        Thread.sleep(350);
        BufferedImage dealB = snapshot(scene);
        save(dealB, outDir.resolve("02-deal-mid.png"));
        assertFramesDiffer(dealA, dealB, "анимация раздачи карты");
        waitForStableText(controller, c -> c.prediction.getText(), "", 30_000);
        assertNonBlank(fx(() -> controller.card.getText()), "название карты после расклада на одну карту");
        assertNonBlank(fx(() -> controller.prediction.getText()), "предсказание после расклада на одну карту");
        BufferedImage oneCard = snapshot(scene);
        save(oneCard, outDir.resolve("03-one-card.png"));
        assertHasContent(oneCard, "расклад на одну карту");

        String previousPrediction = fx(() -> controller.prediction.getText());
        fx(() -> {
            button(scene, "Полная · 3 карты").fire();
            return null;
        });
        waitFor(
                "вступление перед тремя картами",
                () -> fx(() -> controller.chat.getText()).equals(oracleText.intro()),
                15_000
        );
        waitForStableText(controller, c -> c.prediction.getText(), previousPrediction, 30_000);
        String threeCardsText = fx(() -> controller.card.getText());
        assertEquals(3, threeCardsText.split("\n\n").length, "количество карт в раскладе на три карты");
        assertNonBlank(fx(() -> controller.prediction.getText()), "предсказание расклада на три карты");
        BufferedImage threeCards = snapshot(scene);
        save(threeCards, outDir.resolve("04-three-cards.png"));
        assertHasContent(threeCards, "расклад на три карты");

        String beforeQuestion = fx(() -> controller.prediction.getText());
        fx(() -> {
            controller.questionField.setText(QUESTION);
            controller.handleQuestion(new ActionEvent());
            return null;
        });
        waitFor(
                "вступление перед ответом на вопрос",
                () -> fx(() -> controller.chat.getText()).equals(oracleText.intro()),
                15_000
        );
        waitForStableText(controller, c -> c.prediction.getText(), beforeQuestion, 30_000);
        String questionAnswer = fx(() -> controller.prediction.getText());
        if (!questionAnswer.contains(QUESTION)) {
            throw new IllegalStateException("Ответ не содержит заданный вопрос: " + questionAnswer);
        }
        assertNonBlank(fx(() -> controller.card.getText()), "карта ответа на вопрос");
        BufferedImage question = snapshot(scene);
        save(question, outDir.resolve("05-question.png"));
        assertHasContent(question, "ответ на вопрос");

        fx(() -> {
            button(scene, "Сброс колоды").fire();
            return null;
        });
        Thread.sleep(150);
        BufferedImage reset = snapshot(scene);
        save(reset, outDir.resolve("06-after-reset.png"));
        assertHasContent(reset, "сцена после сброса колоды");
        LOGGER.log(System.Logger.Level.INFO, "UI smoke OK; кадры сохранены в {0}", outDir.toAbsolutePath());
    }

    private static Button button(Scene scene, String text) {
        for (Node node : scene.getRoot().lookupAll(".button")) {
            if (node instanceof Button button && text.equals(button.getText())) {
                return button;
            }
        }
        throw new IllegalStateException("Не найдена кнопка: " + text);
    }

    private static void waitForStableText(
            TarotController controller,
            Function<TarotController, String> getter,
            String previous,
            long timeoutMs
    ) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        String last = previous;
        long stableSince = System.currentTimeMillis();
        while (System.currentTimeMillis() < deadline) {
            String current = fx(() -> getter.apply(controller));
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

    private static void waitFor(String name, Callable<Boolean> condition, long timeoutMs) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            if (Boolean.TRUE.equals(condition.call())) {
                return;
            }
            Thread.sleep(50);
        }
        throw new IllegalStateException("Не дождались: " + name);
    }

    private static <T> T fx(Callable<T> action) throws Exception {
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

    private static BufferedImage snapshot(Scene scene) throws Exception {
        return fx(() -> {
            WritableImage image = scene.snapshot(null);
            int w = (int) image.getWidth();
            int h = (int) image.getHeight();
            int[] pixels = new int[w * h];
            image.getPixelReader().getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), pixels, 0, w);
            BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            result.setRGB(0, 0, w, h, pixels, 0, w);
            return result;
        });
    }

    private static void save(BufferedImage image, Path path) throws IOException {
        ImageIO.write(image, "png", path.toFile());
    }

    private static void assertHasContent(BufferedImage image, String name) {
        int distinct = 0;
        int w = image.getWidth();
        int h = image.getHeight();
        int first = image.getRGB(0, 0);
        for (int y = 0; y < h; y += 4) {
            for (int x = 0; x < w; x += 4) {
                int rgb = image.getRGB(x, y);
                if (rgb != first && rgb != 0) {
                    distinct++;
                    if (distinct > 200) {
                        return;
                    }
                }
            }
        }
        throw new IllegalStateException("Кадр выглядит пустым: " + name);
    }

    private static void assertFramesDiffer(BufferedImage a, BufferedImage b, String name) {
        if (a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) {
            throw new IllegalStateException("Размеры кадров не совпадают: " + name);
        }
        int changed = 0;
        for (int y = 0; y < a.getHeight(); y += 4) {
            for (int x = 0; x < a.getWidth(); x += 4) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) {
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

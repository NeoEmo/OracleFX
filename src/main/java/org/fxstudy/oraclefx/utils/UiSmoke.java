package org.fxstudy.oraclefx.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ScrollPane.ScrollBarPolicy;
import javafx.scene.control.TextArea;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.service.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.Messages;
import org.fxstudy.oraclefx.logic.service.OracleTextService;

/**
 * Прогоняет основные сценарии интерфейса и сохраняет контрольные кадры.
 */
public final class UiSmoke {
    private static final int SCENE_WIDTH = 1400;
    private static final int SCENE_HEIGHT = 800;
    private static final String QUESTION = "Будет ли успех?";
    private static final String EMPTY_QUESTION_INPUT = "      ";
    private static final int EMPTY_QUESTION_SETTLE_DELAY_MS = 180;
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
    private static final double FIT_TOLERANCE_PIXELS = 0.5;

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
        Preferences isolatedPreferencesNode = Preferences.userRoot().node("oraclefx-ui-smoke-" + UUID.randomUUID());
        InterfaceLanguagePreferences languagePreferences = new InterfaceLanguagePreferences(isolatedPreferencesNode);
        Platform.startup(() -> {
            Thread
                .currentThread()
                .setUncaughtExceptionHandler((thread, uncaughtError) -> UNCAUGHT_ERROR.compareAndSet(
                        null,
                        uncaughtError
                ));
            try {
                FXMLLoader loader = new FXMLLoader(UiSmoke.class.getResource("/org/fxstudy/oraclefx/hello-view.fxml"));
                loader.setControllerFactory(controllerType -> {
                    if (controllerType == TarotController.class) {
                        return new TarotController(languagePreferences);
                    }
                    throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
                });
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
        Exception scenarioFailure = null;
        try {
            if (failure.get() != null) {
                throw new IllegalStateException("Не удалось открыть сцену", failure.get());
            }
            try {
                runScenario(outputDirectory, sceneReference.get(), controllerReference.get(), languagePreferences);
            } catch (Exception exception) {
                scenarioFailure = exception;
            }
            if (failure.get() != null && scenarioFailure == null) {
                scenarioFailure = failure.get();
            }
            if (UNCAUGHT_ERROR.get() != null && scenarioFailure == null) {
                scenarioFailure = new IllegalStateException("Необработанное исключение FX", UNCAUGHT_ERROR.get());
            }
        } finally {
            try {
                isolatedPreferencesNode.removeNode();
            } catch (BackingStoreException exception) {
                if (scenarioFailure == null) {
                    scenarioFailure = exception;
                }
            }
        }
        Exception finalFailure = scenarioFailure;
        Platform.exit();
        if (finalFailure != null) {
            finalFailure.printStackTrace();
            throw new IllegalStateException("UI smoke failed", finalFailure);
        }
        System.exit(0);
    }

    private static void runScenario(
            Path outputDirectory,
            Scene scene,
            TarotController controller,
            InterfaceLanguagePreferences isolatedLanguagePreferences
    ) throws Exception {
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);
        OracleText oracleText = OracleTextService.load(russian);
        String realPreferenceBefore = Preferences
            .userNodeForPackage(InterfaceLanguagePreferences.class)
            .get(InterfaceLanguagePreferences.LANGUAGE_KEY, null);
        waitUntil(
                "приветствие в chat",
                () -> onFxThread(() -> controller.chat.getText()).equals(oracleText.welcome()),
                STARTUP_TIMEOUT_MS
        );
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, 78, 78),
                "стартовый русский интерфейс"
        );
        assertSelectedLanguage(controller, InterfaceLanguage.RU);
        assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "язык по умолчанию в изолированном хранилище"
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
        double oneCardHeight = onFxThread(() -> controller.card.getHeight());
        WritableImage oneCardFrame = snapshot(scene);
        save(oneCardFrame, outputDirectory.resolve("03-one-card.png"));
        assertHasContent(oneCardFrame, "расклад на одну карту");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, 77, 78),
                "счётчик после расклада на одну карту полной колоды"
        );

        String cardTextBeforeSwitch = onFxThread(() -> controller.card.getText());
        String chatTextBeforeSwitch = onFxThread(() -> controller.chat.getText());
        String predictionTextBeforeSwitch = onFxThread(() -> controller.prediction.getText());
        selectLanguage(controller, InterfaceLanguage.EN);
        assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.FULL, 77, 78),
                "английский интерфейс"
        );
        assertSelectedLanguage(controller, InterfaceLanguage.EN);
        assertEquals(InterfaceLanguage.EN, isolatedLanguagePreferences.load(), "сохранённый английский язык");
        assertEquals(
                realPreferenceBefore,
                Preferences
                    .userNodeForPackage(InterfaceLanguagePreferences.class)
                    .get(InterfaceLanguagePreferences.LANGUAGE_KEY, null),
                "реальные пользовательские настройки не изменены"
        );
        assertEquals(
                cardTextBeforeSwitch,
                onFxThread(() -> controller.card.getText()),
                "карта не очищена при смене языка"
        );
        assertEquals(chatTextBeforeSwitch, onFxThread(() -> controller.chat.getText()), "чат не очищен при смене языка");
        assertEquals(
                predictionTextBeforeSwitch,
                onFxThread(() -> controller.prediction.getText()),
                "предсказание не очищено при смене языка"
        );
        WritableImage englishFrame = snapshot(scene);
        save(englishFrame, outputDirectory.resolve("03b-one-card-english.png"));
        assertHasContent(englishFrame, "английский интерфейс расклада на одну карту");
        selectLanguage(controller, InterfaceLanguage.RU);
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, 77, 78),
                "возврат к русскому интерфейсу"
        );
        assertSelectedLanguage(controller, InterfaceLanguage.RU);
        assertEquals(InterfaceLanguage.RU, isolatedLanguagePreferences.load(), "сохранённый русский язык");
        assertEquals(
                cardTextBeforeSwitch,
                onFxThread(() -> controller.card.getText()),
                "карта сохранена после возврата языка"
        );
        assertEquals(
                predictionTextBeforeSwitch,
                onFxThread(() -> controller.prediction.getText()),
                "предсказание сохранено после возврата языка"
        );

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
        double threeCardHeight = onFxThread(() -> controller.card.getHeight());
        if (threeCardHeight <= oneCardHeight) {
            throw new IllegalStateException(
                    "Высота области карт не выросла после трёх карт: " + oneCardHeight + " -> " + threeCardHeight
            );
        }
        assertCardTextFitsWithoutVerticalScrollBar(controller, "расклад на три карты");
        assertPredictionRemainsScrollable(controller);
        WritableImage threeCardsFrame = snapshot(scene);
        save(threeCardsFrame, outputDirectory.resolve("04-three-cards.png"));
        assertHasContent(threeCardsFrame, "расклад на три карты");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, 74, 78),
                "счётчик после расклада на три карты полной колоды"
        );

        onFxThread(() -> {
            controller.card.clear();
            return null;
        });
        forceLayout(scene);
        double clearedCardHeight = onFxThread(() -> controller.card.getHeight());
        if (clearedCardHeight >= threeCardHeight) {
            throw new IllegalStateException(
                    "Высота области карт не уменьшилась после очистки: " + threeCardHeight + " -> " + clearedCardHeight
            );
        }
        onFxThread(() -> {
            controller.card.setText(threeCardsText);
            return null;
        });
        forceLayout(scene);
        assertCardTextFitsWithoutVerticalScrollBar(controller, "расклад на три карты после восстановления текста");

        double fullWidthHeight = onFxThread(() -> controller.card.getHeight());
        double originalMinWidth = onFxThread(() -> controller.card.getMinWidth());
        double originalMaxWidth = onFxThread(() -> controller.card.getMaxWidth());
        double originalPrefWidth = onFxThread(() -> controller.card.getPrefWidth());
        onFxThread(() -> {
            controller.card.setMinWidth(0.0);
            controller.card.setMaxWidth(100.0);
            controller.card.setPrefWidth(100.0);
            return null;
        });
        forceLayout(scene);
        double narrowCardHeight = onFxThread(() -> controller.card.getHeight());
        if (narrowCardHeight <= fullWidthHeight) {
            throw new IllegalStateException(
                    "Высота области карт не пересчиталась при уменьшении ширины: " + fullWidthHeight + " -> " + narrowCardHeight
            );
        }
        assertCardTextFitsWithoutVerticalScrollBar(controller, "расклад на три карты при узкой области");
        onFxThread(() -> {
            controller.card.setMinWidth(originalMinWidth);
            controller.card.setMaxWidth(originalMaxWidth);
            controller.card.setPrefWidth(originalPrefWidth);
            return null;
        });
        forceLayout(scene);
        assertCardTextFitsWithoutVerticalScrollBar(controller, "расклад на три карты после восстановления ширины");

        String majorCardTextBefore = onFxThread(() -> controller.card.getText());
        String majorPredictionTextBefore = onFxThread(() -> controller.prediction.getText());
        onFxThread(() -> {
            findButton(scene, "Старшие арканы").fire();
            return null;
        });
        waitUntil(
                "вступление перед старшими арканами",
                () -> onFxThread(() -> controller.chat.getText()).equals(oracleText.intro()),
                STARTUP_TIMEOUT_MS
        );
        waitUntilAllTextAreasNonBlank(controller, majorCardTextBefore, majorPredictionTextBefore, SCENARIO_TIMEOUT_MS);
        waitUntilTextStable(
                controller,
                tarotController -> tarotController.prediction.getText(),
                majorPredictionTextBefore,
                SCENARIO_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, 21, 22),
                "счётчик после выбора старших арканов"
        );

        previousCardText = onFxThread(() -> controller.card.getText());
        previousPredictionText = onFxThread(() -> controller.prediction.getText());
        selectLanguage(controller, InterfaceLanguage.EN);
        assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.MAJOR_ARCANA, 21, 22),
                "английский перед вопросом"
        );
        String questionCardTextBefore = onFxThread(() -> controller.card.getText());
        String questionChatTextBefore = onFxThread(() -> controller.chat.getText());
        String questionPredictionTextBefore = onFxThread(() -> controller.prediction.getText());
        onFxThread(() -> {
            controller.questionField.setText(EMPTY_QUESTION_INPUT);
            controller.questionField.requestFocus();
            controller.handleQuestion(new ActionEvent());
            return null;
        });
        Thread.sleep(EMPTY_QUESTION_SETTLE_DELAY_MS);
        assertQuestionFieldKeepsFocus(scene, controller);
        assertEquals(
                EMPTY_QUESTION_INPUT,
                onFxThread(() -> controller.questionField.getText()),
                "поле вопроса не очищено после пустого ввода"
        );
        assertEquals(
                questionChatTextBefore,
                onFxThread(() -> controller.chat.getText()),
                "чат не изменён пустым вопросом"
        );
        assertEquals(
                questionCardTextBefore,
                onFxThread(() -> controller.card.getText()),
                "область карт не изменена пустым вопросом"
        );
        assertEquals(
                questionPredictionTextBefore,
                onFxThread(() -> controller.prediction.getText()),
                "предсказание не изменено пустым вопросом"
        );
        assertDeckCounter(
                scene,
                english.deckCounter(DeckKind.MAJOR_ARCANA, 21, 22),
                "пустой вопрос не меняет активную колоду"
        );
        onFxThread(() -> {
            controller.questionField.setText("в".repeat(QuestionText.MAX_LENGTH + 50));
            return null;
        });
        assertEquals(
                QuestionText.MAX_LENGTH,
                onFxThread(() -> controller.questionField.getText().length()),
                "длина поля вопроса ограничена 200 символами"
        );
        onFxThread(() -> {
            controller.questionField.setText("  " + QUESTION + "  ");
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
        String expectedEnglishQuestionLead = "For the question \"" + QUESTION + "\" the cards answer: ";
        if (!questionPrediction.startsWith(expectedEnglishQuestionLead)) {
            throw new IllegalStateException("Ответ на вопрос не на активном английском языке: " + questionPrediction);
        }
        assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPrompt(),
                english.deckCounter(DeckKind.FULL, 73, 78),
                "английский после вопроса"
        );
        assertEquals("", onFxThread(() -> controller.questionField.getText()), "поле вопроса очищено после запуска");
        assertNonBlank(onFxThread(() -> controller.card.getText()), "карта для предсказания на вопрос");

        String questionChatText = onFxThread(() -> controller.chat.getText());
        String questionCardText = onFxThread(() -> controller.card.getText());
        selectLanguage(controller, InterfaceLanguage.RU);
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPrompt(),
                russian.deckCounter(DeckKind.FULL, 73, 78),
                "русский после вопроса"
        );
        assertEquals(
                questionChatText,
                onFxThread(() -> controller.chat.getText()),
                "чат сохранён при смене языка после вопроса"
        );
        assertEquals(
                questionCardText,
                onFxThread(() -> controller.card.getText()),
                "карта сохранена при смене языка после вопроса"
        );
        assertEquals(
                questionPrediction,
                onFxThread(() -> controller.prediction.getText()),
                "предсказание сохранено при смене языка после вопроса"
        );
        WritableImage questionFrame = snapshot(scene);
        save(questionFrame, outputDirectory.resolve("05-question.png"));
        assertHasContent(questionFrame, "предсказание на вопрос");

        onFxThread(() -> {
            findButton(scene, "Сброс колоды").fire();
            return null;
        });
        Thread.sleep(RESET_DELAY_MS);
        assertDeckCounter(scene, russian.deckCounter(DeckKind.FULL, 78, 78), "счётчик после сброса колоды");
        WritableImage resetFrame = snapshot(scene);
        save(resetFrame, outputDirectory.resolve("06-after-reset.png"));
        assertHasContent(resetFrame, "сцена после сброса колоды");

        onFxThread(() -> {
            findButton(scene, "Старшие арканы").fire();
            return null;
        });
        waitUntil(
                "счётчик старших арканов после сброса обеих колод",
                () -> deckCounterText(scene).equals(russian.deckCounter(DeckKind.MAJOR_ARCANA, 21, 22)),
                SCENARIO_TIMEOUT_MS
        );
        onFxThread(() -> {
            findButton(scene, "Сброс колоды").fire();
            return null;
        });
        Thread.sleep(RESET_DELAY_MS);
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, 22, 22),
                "сброс сохранил активную колоду старших арканов"
        );
        selectLanguage(controller, InterfaceLanguage.EN);
        assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPrompt(),
                english.deckCounter(DeckKind.MAJOR_ARCANA, 22, 22),
                "смена языка сохранила старшие арканы"
        );
        selectLanguage(controller, InterfaceLanguage.RU);
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPrompt(),
                russian.deckCounter(DeckKind.MAJOR_ARCANA, 22, 22),
                "возврат языка сохранил старшие арканы"
        );
        WritableImage finalFrame = snapshot(scene);
        save(finalFrame, outputDirectory.resolve("07-major-after-reset.png"));
        assertHasContent(finalFrame, "сцена со старшими арканами после сброса");
        LOGGER.log(System.Logger.Level.INFO, "UI smoke OK; кадры сохранены в {0}", outputDirectory.toAbsolutePath());
    }

    private static void assertQuestionFieldKeepsFocus(Scene scene, TarotController controller) throws Exception {
        boolean hasFocus =
                onFxThread(() -> scene.getFocusOwner() == controller.questionField
                || controller.questionField.isFocused());
        if (!hasFocus) {
            throw new IllegalStateException("Пустой вопрос не вернул фокус в поле вопроса");
        }
    }

    private static String deckCounterText(Scene scene) throws Exception {
        Node counterNode = onFxThread(() -> scene.lookup("#deckCounter"));
        if (!(counterNode instanceof Label counterLabel)) {
            throw new IllegalStateException("Не найден счётчик активной колоды #deckCounter");
        }
        return onFxThread(counterLabel::getText);
    }

    private static void assertDeckCounter(Scene scene, String expectedText, String description) throws Exception {
        Node counterNode = onFxThread(() -> scene.lookup("#deckCounter"));
        if (!(counterNode instanceof Label counterLabel)) {
            throw new IllegalStateException("Не найден счётчик активной колоды #deckCounter: " + description);
        }
        boolean isCounterVisible = onFxThread(() -> counterLabel.isVisible() && !counterLabel.getText().isBlank());
        if (!isCounterVisible) {
            throw new IllegalStateException("Счётчик активной колоды не виден: " + description);
        }
        assertEquals(expectedText, onFxThread(counterLabel::getText), description);
    }

    private static void assertPredictionRemainsScrollable(TarotController controller) throws Exception {
        onFxThread(() -> {
            Node scrollPaneNode = controller.prediction.lookup(".scroll-pane");
            if (!(scrollPaneNode instanceof ScrollPane scrollPane)
                    || scrollPane.getVbarPolicy() == ScrollBarPolicy.NEVER) {
                throw new IllegalStateException("Область предсказания перестала быть прокручиваемой");
            }
            return null;
        });
    }

    private static void forceLayout(Scene scene) throws Exception {
        onFxThread(() -> {
            scene.getRoot().applyCss();
            scene.getRoot().layout();
            scene.getRoot().layout();
            return null;
        });
    }

    private static void assertCardTextFitsWithoutVerticalScrollBar(TarotController controller, String description)
            throws Exception {
        onFxThread(() -> {
            TextArea card = controller.card;
            for (Node node : card.lookupAll(".scroll-bar")) {
                if (node instanceof ScrollBar scrollBar && scrollBar.getOrientation() == Orientation.VERTICAL) {
                    boolean isVisible = scrollBar.isVisible()
                            && scrollBar.getOpacity() > 0.0
                            && scrollBar.getWidth() > 0.0
                            && scrollBar.getHeight() > 0.0;
                    if (isVisible) {
                        throw new IllegalStateException("В области карт виден вертикальный скроллбар: " + description);
                    }
                }
            }
            Node contentNode = card.lookup(".content");
            Node viewportNode = card.lookup(".scroll-pane .viewport");
            if (!(contentNode instanceof Region content) || !(viewportNode instanceof Region viewport)) {
                throw new IllegalStateException("Не найдены узлы содержимого области карт: " + description);
            }
            double contentHeight = content.getLayoutBounds().getHeight();
            double viewportHeight = viewport.getLayoutBounds().getHeight();
            if (contentHeight > viewportHeight + FIT_TOLERANCE_PIXELS) {
                throw new IllegalStateException(
                        "Текст области карт обрезан ("
                        + description
                        + "): содержимое "
                        + contentHeight
                        + " больше видимой области "
                        + viewportHeight
                );
            }
            if (card.getScrollTop() != 0.0) {
                throw new IllegalStateException("Область карт прокручена вниз: " + description);
            }
            return null;
        });
    }

    private static Button findButton(Scene scene, String buttonText) {
        for (Node node : scene.getRoot().lookupAll(".button")) {
            if (node instanceof Button button && buttonText.equals(button.getText())) {
                return button;
            }
        }
        throw new IllegalStateException("Не найдена кнопка: " + buttonText);
    }

    private static void assertLanguageUi(
            Scene scene,
            TarotController controller,
            Messages expectedMessages,
            String expectedQuestionPrompt,
            String expectedDeckCounter,
            String description
    ) throws Exception {
        assertDeckCounter(scene, expectedDeckCounter, description);
        assertEquals(
                expectedMessages.fullDeckOneLabel(),
                buttonText(scene, controller, "#fullDeckOneButton"),
                description
        );
        assertEquals(
                expectedMessages.majorArcanaOneLabel(),
                buttonText(scene, controller, "#majorArcanaOneButton"),
                description
        );
        assertEquals(
                expectedMessages.fullDeckThreeLabel(),
                buttonText(scene, controller, "#fullDeckThreeButton"),
                description
        );
        assertEquals(
                expectedMessages.majorArcanaThreeLabel(),
                buttonText(scene, controller, "#majorArcanaThreeButton"),
                description
        );
        assertEquals(expectedMessages.resetDeckLabel(), buttonText(scene, controller, "#resetDeckButton"), description);
        assertEquals(
                expectedMessages.languageMenuLabel(),
                onFxThread(() -> controller.languageMenu.getText()),
                description
        );
        assertEquals(expectedQuestionPrompt, onFxThread(() -> controller.questionField.getPromptText()), description);
        int languageItemCount = onFxThread(() -> controller.languageMenu.getItems().size());
        assertEquals(2, languageItemCount, description);
        assertEquals(
                InterfaceLanguage.RU.nativeName(),
                onFxThread(() -> controller.languageMenu.getItems().get(0).getText()),
                description
        );
        assertEquals(
                InterfaceLanguage.EN.nativeName(),
                onFxThread(() -> controller.languageMenu.getItems().get(1).getText()),
                description
        );
    }

    private static String buttonText(Scene scene, TarotController controller, String selector) throws Exception {
        Node node = onFxThread(() -> scene.lookup(selector));
        if (!(node instanceof Button button)) {
            throw new IllegalStateException("Не найдена кнопка: " + selector);
        }
        return onFxThread(button::getText);
    }

    private static void assertSelectedLanguage(TarotController controller, InterfaceLanguage expectedLanguage)
            throws Exception {
        for (MenuItem item : onFxThread(() -> controller.languageMenu.getItems())) {
            RadioMenuItem radioItem = (RadioMenuItem) item;
            boolean shouldBeSelected = expectedLanguage.nativeName().equals(radioItem.getText());
            assertEquals(shouldBeSelected, radioItem.isSelected(), "отметка активного языка " + expectedLanguage);
        }
    }

    private static void selectLanguage(TarotController controller, InterfaceLanguage language) throws Exception {
        onFxThread(() -> {
            for (MenuItem item : controller.languageMenu.getItems()) {
                if (language.nativeName().equals(item.getText())) {
                    ((RadioMenuItem) item).fire();
                    return null;
                }
            }
            throw new IllegalStateException("Не найден пункт меню языка: " + language.nativeName());
        });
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

    private static void assertEquals(Object expected, Object actual, String description) {
        if (!Objects.equals(expected, actual)) {
            throw new IllegalStateException(description + ": ожидалось " + expected + ", получено " + actual);
        }
    }
}

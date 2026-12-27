package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.shape.SVGPath;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import org.fxstudy.oraclefx.controller.HistoryWindow;
import org.fxstudy.oraclefx.controller.SettingsTab;
import org.fxstudy.oraclefx.controller.SettingsWindow;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.controller.TarotControllerDependencies;
import org.fxstudy.oraclefx.launcher.StartupProgress;
import org.fxstudy.oraclefx.launcher.StartupSplashPolicy;
import org.fxstudy.oraclefx.launcher.StartupStage;
import org.fxstudy.oraclefx.launcher.TarotApplication;
import org.fxstudy.oraclefx.launcher.WindowModeApplier;
import org.fxstudy.oraclefx.logic.model.prediction.DailyPredictionVariant;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryEntry;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.history.ReadingKind;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettings;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettings;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.WindowMode;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.ui.internal.magic.MagicButtonOverlay;
import org.fxstudy.oraclefx.utils.LinkOpenerRecorder;
import org.fxstudy.oraclefx.utils.uismoke.ClipboardWriterRecorder;
import org.fxstudy.oraclefx.utils.uismoke.ExportChooserRecorder;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeContext;

/**
 * Группа сценариев UI-smoke.
 */
public final class Stage8IntegrationScenario {
    private static void runStage8IntegrationFlow(Path outputDirectory) throws Exception {
        assertStartupModelSafe();
        Messages russian = new Messages(InterfaceLanguage.RU, Optional.of(ScenarioSupport.SMOKE_USER_NAME));
        Messages english = new Messages(InterfaceLanguage.EN, Optional.of(ScenarioSupport.SMOKE_USER_NAME));
        OracleTextService oracleService = ScenarioSupport.deterministicOracleService();
        OracleTextVariants russianOracle = oracleService.variants(InterfaceLanguage.RU);
        Path stageDirectory = Files.createDirectories(outputDirectory.resolve("stage8-" + UUID.randomUUID()));
        Path historyFile = stageDirectory.resolve("history.json");
        Path exportDirectory = Files.createDirectories(stageDirectory.resolve("export"));
        Preferences node = Preferences.userRoot().node("oraclefx-ui-smoke-stage8-" + UUID.randomUUID());
        InterfaceLanguagePreferences languagePreferences = new InterfaceLanguagePreferences(node);
        SoundSettingsPreferences soundPreferences = new SoundSettingsPreferences(node);
        KeyBindingsPreferences keyBindingsPreferences = new KeyBindingsPreferences(node);
        GraphicsSettingsPreferences graphicsPreferences = new GraphicsSettingsPreferences(node);
        ApplicationSettingsPreferences applicationPreferences = new ApplicationSettingsPreferences(node);
        applicationPreferences.save(ApplicationSettings.defaults().withUserName(ScenarioSupport.SMOKE_USER_NAME));
        ClipboardWriterRecorder clipboardWriter = new ClipboardWriterRecorder();
        ExportChooserRecorder exportChooser = new ExportChooserRecorder();
        Instant exportTimestamp = Instant.parse("2026-12-26T10:15:30Z");
        ZoneId exportZone = ZoneOffset.UTC;
        Clock clock = Clock.fixed(exportTimestamp, exportZone);
        LinkOpenerRecorder linkOpenerRecorder = new LinkOpenerRecorder();
        AtomicReference<Scene> sceneReference = new AtomicReference<>();
        AtomicReference<TarotController> controllerReference = new AtomicReference<>();
        String previousHistoryFile = System.getProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY);
        Stage stage;
        try {
            System.setProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, historyFile.toString());
            stage = FxDriver.onFxThread(() -> {
                FXMLLoader loader = new FXMLLoader(ScenarioSupport.class.getResource(ResourcePaths.FXML_VIEW));
                loader.setControllerFactory(controllerType -> {
                    if (controllerType == TarotController.class) {
                        TarotControllerDependencies dependencies = new TarotControllerDependencies(
                                languagePreferences,
                                soundPreferences,
                                keyBindingsPreferences,
                                graphicsPreferences,
                                new TarotService(new Random(ScenarioSupport.RANDOM_SEED)),
                                oracleService,
                                ApplicationSettings.DEFAULT_TYPING_FRAME_MILLIS,
                                linkOpenerRecorder,
                                linkOpenerRecorder,
                                SilentSoundEffects.INSTANCE,
                                SilentMusicEngine.INSTANCE,
                                    () -> {},
                                applicationPreferences,
                                clipboardWriter,
                                exportChooser,
                                clock
                        );
                        return new TarotController(dependencies);
                    }
                    throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
                });
                Parent root = loader.load();
                TarotController controller = loader.getController();
                Scene scene = new Scene(root, ScenarioSupport.SCENE_WIDTH, ScenarioSupport.SCENE_HEIGHT);
                scene.getStylesheets().add(ScenarioSupport.class
                    .getResource(ResourcePaths.STYLES_CSS)
                    .toExternalForm());
                scene.getStylesheets().add(ScenarioSupport.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
                AppCursors.applyDefaultCursor(scene);
                Stage flowStage = new Stage();
                flowStage.setTitle("OracleFX UI smoke — этап 8");
                flowStage.setScene(scene);
                flowStage.setMinWidth(TarotApplication.MIN_WIDTH);
                flowStage.setMinHeight(TarotApplication.MIN_HEIGHT);
                flowStage.show();
                for (Window window : List.copyOf(Window.getWindows())) {
                    if (window instanceof Stage otherStage && otherStage != flowStage) {
                        otherStage.setScene(null);
                        otherStage.close();
                    }
                }
                sceneReference.set(scene);
                controllerReference.set(controller);
                return flowStage;
            });
        } finally {
            ScenarioSupport.restoreHistoryFileProperty(previousHistoryFile);
        }
        try {
            Scene scene = sceneReference.get();
            TarotController controller = controllerReference.get();
            UiSmokeAssert.assertEquals(
                    ApplicationSettings.defaults().withUserName(ScenarioSupport.SMOKE_USER_NAME),
                    applicationPreferences.load(),
                    "настройки приложения по умолчанию"
            );
            UiSmokeAssert.assertEquals(
                    GraphicsSettings.defaults(),
                    graphicsPreferences.load(),
                    "настройки графики по умолчанию"
            );
            UiSmokeAssert.assertEquals(InterfaceLanguage.RU, languagePreferences.load(), "язык этапа 8 по умолчанию");
            UiSmokeAssert.assertEquals(
                    KeyBindings.defaults(),
                    keyBindingsPreferences.load(),
                    "управление этапа 8 по умолчанию"
            );
            UiSmokeAssert.assertEquals(
                    historyFile.toAbsolutePath().normalize(),
                    FxDriver.onFxThread(() -> controller.historyService().filePath().toAbsolutePath().normalize()),
                    "история этапа 8 использует изолированный файл"
            );
            UiSmokeAssert.assertEquals(
                    0,
                    FxDriver.onFxThread(() -> controller.historyService().size()),
                    "изолированная история пуста"
            );
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        russian.predictionCopyLabel(),
                        controller.copyPredictionButton.getText(),
                        "подпись копирования"
                );
                UiSmokeAssert.assertEquals(
                        russian.predictionExportLabel(),
                        controller.exportPredictionButton.getText(),
                        "подпись экспорта"
                );
                UiSmokeAssert.assertEquals(
                        true,
                        controller.copyPredictionButton.isDisabled(),
                        "копирование недоступно до гадания"
                );
                UiSmokeAssert.assertEquals(
                        true,
                        controller.exportPredictionButton.isDisabled(),
                        "экспорт недоступен до гадания"
                );
                return null;
            });

            FxDriver.waitUntil("приветствие этапа 8 печатается", () -> {
                String chatText = FxDriver.onFxThread(() -> controller.chat.getText());
                return ScenarioSupport.isPartialOracleVariant(
                        chatText,
                        ScenarioSupport.personalizedVariants(russian, russianOracle.welcome())
                );
            }, FxDriver.SCENARIO_TIMEOUT_MS);
            ScenarioSupport.openSettingsWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                SettingsWindow settingsWindow = controller.settingsWindow();
                settingsWindow.selectTab(SettingsTab.APPLICATION);
                FxDriver.forceSettingsLayoutInFx(settingsWindow);
                UiSmokeAssert.assertEquals(
                        russian.typingSpeedLabel(),
                        ScenarioSupport.labelInFx(controller, SettingsWindow.TYPING_SPEED_CAPTION_ID).getText(),
                        "подпись скорости печати"
                );
                UiSmokeAssert.assertEquals(
                        (double) ApplicationSettings.DEFAULT_TYPING_FRAME_MILLIS,
                        ScenarioSupport.sliderInFx(controller, SettingsWindow.TYPING_SPEED_SLIDER_ID).getValue(),
                        "скорость печати по умолчанию"
                );
                UiSmokeAssert.assertEquals(
                        russian.typingSpeedValue(ApplicationSettings.DEFAULT_TYPING_FRAME_MILLIS),
                        ScenarioSupport.labelInFx(controller, SettingsWindow.TYPING_SPEED_VALUE_ID).getText(),
                        "значение скорости печати по умолчанию"
                );
                UiSmokeAssert.assertEquals(
                        russian.clearHistoryLabel(),
                        ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_BUTTON_ID).getText(),
                        "подпись очистки истории"
                );
                return null;
            });
            String chatBeforeSpeedChange = FxDriver.onFxThread(() -> controller.chat.getText());
            FxDriver.onFxThread(() -> {
                ScenarioSupport
                    .sliderInFx(controller, SettingsWindow.TYPING_SPEED_SLIDER_ID)
                    .setValue(ApplicationSettings.MIN_TYPING_FRAME_MILLIS);
                String chatAfterChange = controller.chat.getText();
                if (!chatAfterChange.startsWith(chatBeforeSpeedChange)) {
                    throw new IllegalStateException("Смена скорости печати сбросила идущую печать: "
                            + chatAfterChange);
                }
                return null;
            });
            ApplicationSettings fasterTyping = ApplicationSettings
                .defaults()
                .withUserName(ScenarioSupport.SMOKE_USER_NAME)
                .withTypingFrameMillis(ApplicationSettings.MIN_TYPING_FRAME_MILLIS);
            UiSmokeAssert.assertEquals(
                    fasterTyping,
                    FxDriver.onFxThread(controller::applicationSettings),
                    "скорость печати применена сразу"
            );
            UiSmokeAssert.assertEquals(
                    fasterTyping,
                    applicationPreferences.load(),
                    "скорость печати сохранена в изолированном хранилище"
            );
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        russian.typingSpeedValue(ApplicationSettings.MIN_TYPING_FRAME_MILLIS),
                        ScenarioSupport.labelInFx(controller, SettingsWindow.TYPING_SPEED_VALUE_ID).getText(),
                        "значение скорости печати обновилось"
                );
                return null;
            });
            ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто после настройки скорости печати",
                    () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            ScenarioSupport.waitForWelcomeText(controller, russianOracle, russian);

            openHistoryWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                assertHistoryEmptyInFx(controller, russian, "пустая история в начале этапа 8");
                return null;
            });
            FxDriver.fireSceneKey(controller.historyWindow().scene(), KeyCode.ESCAPE, false);
            FxDriver.waitUntil(
                    "окно истории закрыто по ESC",
                    () -> FxDriver.onFxThread(() -> !controller.historyWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.waitForFocus(
                    scene,
                    controller.settingsMenu,
                    "фокус вернулся на кнопку Меню после ESC окна истории"
            );
            openHistoryWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                assertHistoryEmptyInFx(controller, russian, "пустая история перед закрытием кнопкой");
                historyButtonInFx(controller, HistoryWindow.CLOSE_BUTTON_ID).fire();
                return null;
            });
            FxDriver.waitUntil(
                    "окно истории закрыто кнопкой",
                    () -> FxDriver.onFxThread(() -> !controller.historyWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.waitForFocus(
                    scene,
                    controller.settingsMenu,
                    "фокус вернулся на кнопку Меню после кнопки закрытия истории"
            );

            FxDriver.onFxThread(() -> {
                controller.questionField.setText(ScenarioSupport.QUESTION);
                controller.handleQuestion(new ActionEvent());
                return null;
            });
            ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
            FxDriver.fireSlotClick(scene, controller, 0);
            ScenarioSupport.waitForCompletedSpread(controller, russianOracle, "");
            String questionCardRu = FxDriver.onFxThread(() -> controller.card.getText());
            String questionPredictionRu = FxDriver.onFxThread(() -> controller.prediction.getText());
            String questionChatRu = FxDriver.onFxThread(() -> controller.chat.getText());
            String questionDeckCounterRu = FxDriver.onFxThread(() -> controller.deckCounter.getText());
            UiSmokeAssert.assertNonBlank(questionCardRu, "карта ответа на вопрос");
            UiSmokeAssert.assertNonBlank(questionPredictionRu, "предсказание ответа на вопрос");
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        false,
                        controller.copyPredictionButton.isDisabled(),
                        "копирование доступно после вопроса"
                );
                UiSmokeAssert.assertEquals(
                        false,
                        controller.exportPredictionButton.isDisabled(),
                        "экспорт доступен после вопроса"
                );
                return null;
            });
            int questionCardId = ScenarioSupport.cardIdByName(ScenarioSupport.RUSSIAN_CATALOG, questionCardRu);
            int questionVariant = ScenarioSupport.questionVariantIndex(
                    ScenarioSupport.RUSSIAN_CATALOG,
                    russian,
                    ScenarioSupport.QUESTION,
                    questionCardId,
                    questionPredictionRu
            );
            UiSmokeAssert.assertEquals(
                    1,
                    FxDriver.onFxThread(() -> controller.historyService().size()),
                    "завершённый вопрос добавил одну запись истории"
            );
            if (!Files.isRegularFile(historyFile)) {
                throw new IllegalStateException("Файл истории не создан: " + historyFile);
            }
            ReadingHistoryEntry questionEntry =
                    FxDriver.onFxThread(() -> controller.historyService().entries().getFirst());
            UiSmokeAssert.assertEquals(ReadingKind.QUESTION, questionEntry.kind(), "вид записи вопроса");
            UiSmokeAssert.assertEquals(
                    Optional.of(ScenarioSupport.QUESTION),
                    questionEntry.question(),
                    "вопрос в записи истории"
            );
            UiSmokeAssert.assertEquals(
                    InterfaceLanguage.RU,
                    questionEntry.snapshotLanguage(),
                    "язык снимка записи вопроса"
            );

            String expectedRu = expectedExportText(
                    russian,
                    exportTimestamp,
                    exportZone,
                    ScenarioSupport.QUESTION,
                    questionCardRu,
                    questionPredictionRu
            );
            FxDriver.onFxThread(() -> {
                controller.copyPredictionButton.fire();
                return null;
            });
            UiSmokeAssert.assertEquals(1, clipboardWriter.texts().size(), "копирование записало один текст");
            UiSmokeAssert.assertEquals(expectedRu, clipboardWriter.texts().getFirst(), "текст копирования по шаблону");
            FxDriver.onFxThread(() -> {
                assertPredictionStatusInFx(controller, russian.predictionCopySuccess(), false, "успешное копирование");
                return null;
            });
            clipboardWriter.setShouldFail(true);
            FxDriver.onFxThread(() -> {
                controller.copyPredictionButton.fire();
                return null;
            });
            FxDriver.onFxThread(() -> {
                assertPredictionStatusInFx(controller, russian.predictionCopyError(), true, "ошибка копирования");
                return null;
            });
            clipboardWriter.setShouldFail(false);
            ScenarioSupport.assertReadingPreserved(
                    controller,
                    questionCardRu,
                    questionPredictionRu,
                    questionChatRu,
                    TarotPhase.COMPLETE,
                    ScenarioSupport.ONE_CARD_COUNT,
                    questionDeckCounterRu,
                    "ошибка копирования не сломала гадание"
            );

            exportChooser.setCancel();
            FxDriver.onFxThread(() -> {
                controller.exportPredictionButton.fire();
                return null;
            });
            ExportChooserRecorder.Request exportRequest = exportChooser.lastRequest();
            UiSmokeAssert.assertEquals(
                    russian.predictionExportDialogTitle(),
                    exportRequest.title(),
                    "заголовок диалога экспорта"
            );
            UiSmokeAssert.assertEquals(
                    "oraclefx-reading-2026-12-26-1015.txt",
                    exportRequest.suggestedFileName(),
                    "имя файла экспорта по умолчанию"
            );
            UiSmokeAssert.assertEquals(
                    russian.predictionExportFilterLabel(),
                    exportRequest.filterDescription(),
                    "фильтр диалога экспорта"
            );
            UiSmokeAssert.assertEquals(stage, exportRequest.owner(), "владелец диалога экспорта — главное окно");
            Path savedExport = exportDirectory.resolve("saved-reading.txt");
            if (Files.exists(savedExport)) {
                throw new IllegalStateException("Отмена диалога экспорта не должна создавать файл");
            }
            exportChooser.setTarget(exportDirectory.resolve("saved-reading"));
            FxDriver.onFxThread(() -> {
                controller.exportPredictionButton.fire();
                return null;
            });
            if (!Files.isRegularFile(savedExport)) {
                throw new IllegalStateException("Экспорт не добавил расширение .txt и не создал файл: " + savedExport);
            }
            UiSmokeAssert.assertEquals(
                    expectedRu,
                    Files.readString(savedExport, StandardCharsets.UTF_8),
                    "содержимое экспортированного файла"
            );
            FxDriver.onFxThread(() -> {
                assertPredictionStatusInFx(controller, russian.predictionExportSuccess(), false, "успешный экспорт");
                return null;
            });
            Path blocker = exportDirectory.resolve("blocker");
            Files.writeString(blocker, "blocker", StandardCharsets.UTF_8);
            exportChooser.setTarget(blocker.resolve("nested").resolve("reading.txt"));
            FxDriver.onFxThread(() -> {
                controller.exportPredictionButton.fire();
                return null;
            });
            FxDriver.onFxThread(() -> {
                assertPredictionStatusInFx(controller, russian.predictionExportError(), true, "ошибка записи экспорта");
                return null;
            });
            ScenarioSupport.assertReadingPreserved(
                    controller,
                    questionCardRu,
                    questionPredictionRu,
                    questionChatRu,
                    TarotPhase.COMPLETE,
                    ScenarioSupport.ONE_CARD_COUNT,
                    questionDeckCounterRu,
                    "ошибка экспорта не сломала гадание"
            );

            FxDriver.onFxThread(() -> {
                controller.questionField.requestFocus();
                return null;
            });
            FxDriver.waitForFocus(
                    scene,
                    controller.questionField,
                    "фокус в поле вопроса перед клавиатурным копированием"
            );
            FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
            FxDriver.waitForFocus(
                    scene,
                    controller.copyPredictionButton,
                    "TAB перевёл фокус на кнопку Копировать после гадания"
            );
            int clipboardCountBeforeKeyboard = clipboardWriter.texts().size();
            FxDriver.fireSceneKey(scene, KeyCode.ENTER, false);
            UiSmokeAssert.assertEquals(
                    clipboardCountBeforeKeyboard + 1,
                    clipboardWriter.texts().size(),
                    "ENTER на кнопке Копировать записал предсказание"
            );
            UiSmokeAssert.assertEquals(expectedRu, clipboardWriter.texts().getLast(), "текст копирования по ENTER");
            FxDriver.onFxThread(() -> {
                assertPredictionStatusInFx(controller, russian.predictionCopySuccess(), false, "копирование по ENTER");
                return null;
            });
            FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
            FxDriver.waitForFocus(
                    scene,
                    controller.exportPredictionButton,
                    "TAB перевёл фокус на кнопку Экспорт после гадания"
            );
            exportChooser.setTarget(exportDirectory.resolve("saved-keyboard"));
            FxDriver.fireSceneKey(scene, KeyCode.ENTER, false);
            Path savedKeyboardExport = exportDirectory.resolve("saved-keyboard.txt");
            if (!Files.isRegularFile(savedKeyboardExport)) {
                throw new IllegalStateException("Экспорт по ENTER не создал файл: " + savedKeyboardExport);
            }
            UiSmokeAssert.assertEquals(
                    expectedRu,
                    Files.readString(savedKeyboardExport, StandardCharsets.UTF_8),
                    "содержимое файла, экспортированного по ENTER"
            );
            FxDriver.onFxThread(() -> {
                assertPredictionStatusInFx(controller, russian.predictionExportSuccess(), false, "экспорт по ENTER");
                return null;
            });
            FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
            FxDriver.waitForFocus(scene, controller.copyPredictionButton, "SHIFT+TAB вернул фокус на кнопку Копировать");
            FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
            FxDriver.waitForFocus(scene, controller.questionField, "SHIFT+TAB вернул фокус в поле вопроса");

            FxDriver.onFxThread(() -> {
                controller.menuTrigger().requestFocus();
                return null;
            });
            FxDriver.waitForFocus(
                    scene,
                    controller.settingsMenu,
                    "фокус на кнопке Меню перед магическими кнопками экспорта"
            );
            ScenarioSupport.waitForMagicTargets(
                    controller,
                    9,
                    ScenarioSupport.COMPLETED_READING_MAGIC_SLOTS,
                    "магические кнопки копирования и экспорта после завершения гадания"
            );
            FxDriver.onFxThread(() -> {
                ScenarioSupport.assertExportMagicSlotsInFx(controller);
                return null;
            });
            int clipboardBeforeMagicCopy = clipboardWriter.texts().size();
            FxDriver.fireSceneKey(scene, KeyCode.DIGIT8, false);
            UiSmokeAssert.assertEquals(
                    clipboardBeforeMagicCopy + 1,
                    clipboardWriter.texts().size(),
                    "магическая клавиша слота 8 скопировала предсказание"
            );
            UiSmokeAssert.assertEquals(
                    expectedRu,
                    clipboardWriter.texts().getLast(),
                    "текст копирования магической клавишей слота 8"
            );
            exportChooser.setTarget(exportDirectory.resolve("saved-magic"));
            FxDriver.fireSceneKey(scene, KeyCode.DIGIT9, false);
            Path savedMagicExport = exportDirectory.resolve("saved-magic.txt");
            if (!Files.isRegularFile(savedMagicExport)) {
                throw new IllegalStateException(
                        "Магическая клавиша слота 9 не создала файл экспорта: " + savedMagicExport
                );
            }
            UiSmokeAssert.assertEquals(
                    expectedRu,
                    Files.readString(savedMagicExport, StandardCharsets.UTF_8),
                    "содержимое файла, экспортированного магической клавишей слота 9"
            );
            FxDriver.waitForFocus(
                    scene,
                    controller.settingsMenu,
                    "фокус остался на кнопке Меню после магических кнопок копирования и экспорта"
            );

            openHistoryWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                assertHistoryWindowChromeInFx(controller, russian, "история с вопросом");
                UiSmokeAssert.assertEquals(
                        1,
                        controller.historyWindow().entryButtons().size(),
                        "в истории одна запись вопроса"
                );
                assertHistoryDetailsInFx(
                        controller,
                        questionEntry,
                        questionCardRu,
                        questionPredictionRu,
                        "детали вопроса"
                );
                return null;
            });
            FxDriver.fireSceneKey(controller.historyWindow().scene(), KeyCode.ESCAPE, false);
            FxDriver.waitUntil(
                    "окно истории с вопросом закрыто по ESC",
                    () -> FxDriver.onFxThread(() -> !controller.historyWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            ScenarioSupport.assertReadingPreserved(
                    controller,
                    questionCardRu,
                    questionPredictionRu,
                    questionChatRu,
                    TarotPhase.COMPLETE,
                    ScenarioSupport.ONE_CARD_COUNT,
                    questionDeckCounterRu,
                    "открытие истории не прервало завершённое гадание"
            );

            ScenarioSupport.openSettingsWindowViaMenu(controller);
            ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
            ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто перед английской историей",
                    () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            String questionCardEn = ScenarioSupport.ENGLISH_CATALOG.cardName(questionCardId);
            String questionPredictionEn = english.questionAnswer(
                    ScenarioSupport.QUESTION,
                    ScenarioSupport.ENGLISH_CATALOG.userPredictionVariants(questionCardId).get(questionVariant)
            );
            UiSmokeAssert.assertEquals(
                    questionCardEn,
                    FxDriver.onFxThread(() -> controller.card.getText()),
                    "карта вопроса переведена на английский"
            );
            UiSmokeAssert.assertEquals(
                    questionPredictionEn,
                    FxDriver.onFxThread(() -> controller.prediction.getText()),
                    "предсказание вопроса переведено"
            );
            UiSmokeAssert.assertEquals(
                    1,
                    FxDriver.onFxThread(() -> controller.historyService().size()),
                    "смена языка не создала дубль истории"
            );
            String expectedEn = expectedExportText(
                    english,
                    exportTimestamp,
                    exportZone,
                    ScenarioSupport.QUESTION,
                    questionCardEn,
                    questionPredictionEn
            );
            FxDriver.onFxThread(() -> {
                controller.copyPredictionButton.fire();
                return null;
            });
            UiSmokeAssert.assertEquals(expectedEn, clipboardWriter.texts().getLast(), "текст копирования на английском");
            openHistoryWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                assertHistoryWindowChromeInFx(controller, english, "английская история");
                assertHistoryDetailsInFx(
                        controller,
                        questionEntry,
                        questionCardEn,
                        questionPredictionEn,
                        "детали вопроса на английском"
                );
                historyButtonInFx(controller, HistoryWindow.CLOSE_BUTTON_ID).fire();
                return null;
            });
            FxDriver.waitUntil(
                    "английское окно истории закрыто кнопкой",
                    () -> FxDriver.onFxThread(() -> !controller.historyWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            ScenarioSupport.openSettingsWindowViaMenu(controller);
            ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
            ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто после возврата русского",
                    () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            UiSmokeAssert.assertEquals(
                    questionCardRu,
                    FxDriver.onFxThread(() -> controller.card.getText()),
                    "карта вопроса возвращена на русский"
            );
            UiSmokeAssert.assertEquals(
                    questionPredictionRu,
                    FxDriver.onFxThread(() -> controller.prediction.getText()),
                    "предсказание вопроса возвращено"
            );

            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_THREE_BUTTON_SELECTOR).fire();
                return null;
            });
            ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);
            String activeDeckCounter = FxDriver.onFxThread(() -> controller.deckCounter.getText());
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        true,
                        controller.copyPredictionButton.isDisabled(),
                        "копирование недоступно при активном раскладе"
                );
                UiSmokeAssert.assertEquals(
                        true,
                        controller.exportPredictionButton.isDisabled(),
                        "экспорт недоступен при активном раскладе"
                );
                return null;
            });
            openHistoryWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(true, controller.hasActiveReading(), "история не отменила активный расклад");
                UiSmokeAssert.assertEquals(
                        TarotPhase.AWAITING_CHOICE,
                        controller.tarot.phase(),
                        "фаза активного расклада сохранена"
                );
                UiSmokeAssert.assertEquals(
                        ScenarioSupport.THREE_CARD_COUNT,
                        controller.tarot.slotCount(),
                        "три обложки сохранены"
                );
                assertHistoryWindowChromeInFx(controller, russian, "история при активном раскладе");
                UiSmokeAssert.assertEquals(
                        1,
                        controller.historyWindow().entryButtons().size(),
                        "в истории только завершённый вопрос"
                );
                return null;
            });
            FxDriver.fireSceneKey(controller.historyWindow().scene(), KeyCode.ESCAPE, false);
            FxDriver.waitUntil(
                    "окно истории при активном раскладе закрыто",
                    () -> FxDriver.onFxThread(() -> !controller.historyWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        true,
                        controller.hasActiveReading(),
                        "закрытие истории сохранило активный расклад"
                );
                UiSmokeAssert.assertEquals(
                        TarotPhase.AWAITING_CHOICE,
                        controller.tarot.phase(),
                        "выбор обложек продолжается"
                );
                UiSmokeAssert.assertEquals(
                        ScenarioSupport.THREE_CARD_COUNT,
                        controller.tarot.slotCount(),
                        "число обложек не изменилось"
                );
                UiSmokeAssert.assertEquals(
                        activeDeckCounter,
                        controller.deckCounter.getText(),
                        "счётчик колоды не изменился"
                );
                return null;
            });
            FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
            FxDriver.waitUntil(
                    "активное гадание отменено по ESC",
                    () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()
                    && controller.tarot.phase() == TarotPhase.EMPTY),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            UiSmokeAssert.assertEquals(
                    1,
                    FxDriver.onFxThread(() -> controller.historyService().size()),
                    "отмена гадания не создала запись истории"
            );
            assertReadingExportUnavailable(controller, "после отмены активного гадания");

            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_THREE_BUTTON_SELECTOR).fire();
                return null;
            });
            ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);
            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(scene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.waitUntil(
                    "сброс колоды во время выбора",
                    () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()
                    && controller.tarot.phase() == TarotPhase.EMPTY),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            UiSmokeAssert.assertEquals(
                    1,
                    FxDriver.onFxThread(() -> controller.historyService().size()),
                    "сброс колоды не создал запись истории"
            );
            assertReadingExportUnavailable(controller, "после сброса колоды");

            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_THREE_BUTTON_SELECTOR).fire();
                return null;
            });
            ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);
            for (int slotIndex = 0; slotIndex < ScenarioSupport.THREE_CARD_COUNT; slotIndex++) {
                FxDriver.fireSlotClick(scene, controller, slotIndex);
                if (slotIndex < ScenarioSupport.THREE_CARD_COUNT - 1) {
                    ScenarioSupport.waitForRevealedAndAwaiting(controller, slotIndex);
                }
            }
            ScenarioSupport.waitForCompletedSpread(controller, russianOracle, "");
            String spreadCardRu = FxDriver.onFxThread(() -> controller.card.getText());
            String spreadPredictionRu = FxDriver.onFxThread(() -> controller.prediction.getText());
            String spreadChatRu = FxDriver.onFxThread(() -> controller.chat.getText());
            String spreadDeckCounterRu = FxDriver.onFxThread(() -> controller.deckCounter.getText());
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        false,
                        controller.copyPredictionButton.isDisabled(),
                        "копирование доступно после расклада"
                );
                UiSmokeAssert.assertEquals(
                        false,
                        controller.exportPredictionButton.isDisabled(),
                        "экспорт доступен после расклада"
                );
                return null;
            });
            UiSmokeAssert.assertEquals(
                    2,
                    FxDriver.onFxThread(() -> controller.historyService().size()),
                    "завершённый расклад добавил вторую запись"
            );
            ReadingHistoryEntry spreadEntry =
                    FxDriver.onFxThread(() -> controller.historyService().entries().getFirst());
            UiSmokeAssert.assertEquals(ReadingKind.SPREAD, spreadEntry.kind(), "вид записи расклада");
            UiSmokeAssert.assertEquals(SpreadSize.THREE, spreadEntry.spreadSize(), "размер расклада в записи");
            UiSmokeAssert.assertEquals(
                    ScenarioSupport.THREE_CARD_COUNT,
                    spreadEntry.cardIds().size(),
                    "три карты в записи расклада"
            );
            UiSmokeAssert.assertEquals(Optional.empty(), spreadEntry.question(), "у расклада нет вопроса");
            UiSmokeAssert.assertEquals(
                    questionEntry,
                    FxDriver.onFxThread(() -> controller.historyService().entries().get(1)),
                    "старая запись вопроса сохранена"
            );

            openHistoryWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                HistoryWindow historyWindow = controller.historyWindow();
                assertHistoryWindowChromeInFx(controller, russian, "история с двумя записями");
                UiSmokeAssert.assertEquals(2, historyWindow.entryButtons().size(), "две записи в истории");
                UiSmokeAssert.assertEquals(
                        spreadEntry,
                        historyWindow.selectedEntry(),
                        "по умолчанию выбрана новая запись"
                );
                assertHistoryDetailsInFx(
                        controller,
                        spreadEntry,
                        spreadCardRu,
                        spreadPredictionRu,
                        "детали нового расклада"
                );
                historyWindow.entryButtons().get(1).fire();
                UiSmokeAssert.assertEquals(questionEntry, historyWindow.selectedEntry(), "клик выбрал старую запись");
                assertHistoryDetailsInFx(
                        controller,
                        questionEntry,
                        questionCardRu,
                        questionPredictionRu,
                        "детали старой записи"
                );
                historyWindow.entryButtons().get(0).requestFocus();
                return null;
            });
            FxDriver.waitForFocus(
                    controller.historyWindow().scene(),
                    controller.historyWindow().entryButtons().get(0),
                    "фокус на новой записи истории"
            );
            FxDriver.fireSceneKey(controller.historyWindow().scene(), KeyCode.TAB, false);
            FxDriver.waitForFocus(
                    controller.historyWindow().scene(),
                    controller.historyWindow().entryButtons().get(1),
                    "TAB перевёл фокус на старую запись истории"
            );
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        questionEntry,
                        controller.historyWindow().selectedEntry(),
                        "фокус выбрал старую запись"
                );
                return null;
            });
            FxDriver.fireSceneKey(controller.historyWindow().scene(), KeyCode.ESCAPE, false);
            FxDriver.waitUntil(
                    "окно истории с двумя записями закрыто",
                    () -> FxDriver.onFxThread(() -> !controller.historyWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );

            ScenarioSupport.openSettingsWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                controller.settingsWindow().selectTab(SettingsTab.APPLICATION);
                FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
                ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_BUTTON_ID).fire();
                assertClearHistoryConfirmationInFx(controller, russian, true);
                return null;
            });
            ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        true,
                        controller.settingsWindow().isShowing(),
                        "ESC отменил подтверждение, не закрыв настройки"
                );
                assertClearHistoryConfirmationInFx(controller, russian, false);
                UiSmokeAssert.assertEquals(
                        2,
                        controller.historyService().size(),
                        "отмена подтверждения сохранила историю"
                );
                ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_BUTTON_ID).fire();
                ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CANCEL_BUTTON_ID).fire();
                assertClearHistoryConfirmationInFx(controller, russian, false);
                UiSmokeAssert.assertEquals(2, controller.historyService().size(), "кнопка отмены сохранила историю");
                ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_BUTTON_ID).fire();
                ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_BUTTON_ID).fire();
                assertClearHistoryConfirmationInFx(controller, russian, false);
                UiSmokeAssert.assertEquals(
                        true,
                        controller.settingsWindow().isShowing(),
                        "окно настроек осталось открытым после очистки"
                );
                UiSmokeAssert.assertEquals(0, controller.historyService().size(), "подтверждение очистило историю");
                return null;
            });
            ScenarioSupport.assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    ScenarioSupport.THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "очистка истории не сбросила текущее гадание"
            );
            ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто после очистки истории",
                    () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            openHistoryWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                assertHistoryEmptyInFx(controller, russian, "история пуста после очистки");
                return null;
            });
            FxDriver.fireSceneKey(controller.historyWindow().scene(), KeyCode.ESCAPE, false);
            FxDriver.waitUntil(
                    "пустое окно истории закрыто",
                    () -> FxDriver.onFxThread(() -> !controller.historyWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );

            ScenarioSupport.openSettingsWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                SettingsWindow settingsWindow = controller.settingsWindow();
                settingsWindow.selectTab(SettingsTab.GRAPHICS);
                FxDriver.forceSettingsLayoutInFx(settingsWindow);
                assertGraphicsFocusTargetsInFx(controller);
                return null;
            });
            FxDriver.onFxThread(() -> {
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID).fire();
                return null;
            });
            GraphicsSettings noCardAnimations = GraphicsSettings.defaults().withCardAnimationsEnabled(false);
            UiSmokeAssert.assertEquals(noCardAnimations, controller.graphicsSettings(), "анимации карт выключены сразу");
            UiSmokeAssert.assertEquals(noCardAnimations, graphicsPreferences.load(), "анимации карт сохранены");
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        false,
                        controller.tarot.isCardAnimationsEnabled(),
                        "флаг анимаций карт применён"
                );
                return null;
            });
            ScenarioSupport.assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    ScenarioSupport.THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "выключение анимаций карт не сбросило гадание"
            );
            FxDriver.onFxThread(() -> {
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.ORACLE_ANIMATIONS_TOGGLE_ID).fire();
                return null;
            });
            GraphicsSettings noOracleAnimations = noCardAnimations.withOracleAnimationsEnabled(false);
            UiSmokeAssert.assertEquals(
                    noOracleAnimations,
                    controller.graphicsSettings(),
                    "анимация Оракула выключена сразу"
            );
            UiSmokeAssert.assertEquals(noOracleAnimations, graphicsPreferences.load(), "анимация Оракула сохранена");
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        false,
                        controller.oracle.isOracleAnimationsEnabled(),
                        "флаг анимации Оракула применён"
                );
                return null;
            });
            ScenarioSupport.assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    ScenarioSupport.THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "выключение анимации Оракула не сбросило гадание"
            );
            FxDriver.onFxThread(() -> {
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTON_FLOAT_TOGGLE_ID).fire();
                return null;
            });
            GraphicsSettings noMagicFloat = noOracleAnimations.withMagicButtonFloatEnabled(false);
            UiSmokeAssert.assertEquals(
                    noMagicFloat,
                    controller.graphicsSettings(),
                    "левитация магических кнопок выключена сразу"
            );
            UiSmokeAssert.assertEquals(
                    noMagicFloat,
                    graphicsPreferences.load(),
                    "левитация магических кнопок сохранена"
            );
            ScenarioSupport.assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    ScenarioSupport.THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "выключение левитации не сбросило гадание"
            );
            FxDriver.onFxThread(() -> {
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.SMOOTH_SCROLL_TOGGLE_ID).fire();
                return null;
            });
            GraphicsSettings noSmoothScroll = noMagicFloat.withSmoothScrollEnabled(false);
            UiSmokeAssert.assertEquals(
                    noSmoothScroll,
                    controller.graphicsSettings(),
                    "плавная прокрутка выключена сразу"
            );
            UiSmokeAssert.assertEquals(noSmoothScroll, graphicsPreferences.load(), "плавная прокрутка сохранена");
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        false,
                        controller.appMenu().isSmoothScrollEnabled(),
                        "плавная прокрутка меню выключена"
                );
                return null;
            });
            ScenarioSupport.setSettingsStageHeight(controller, 480.0);
            FxDriver.onFxThread(() -> {
                controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
                ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS).setVvalue(0.0);
                return null;
            });
            FxDriver.waitUntil(
                    "содержимое вкладки Графика прокручивается при выключенной плавной прокрутке",
                    () -> FxDriver.onFxThread(() -> ScenarioSupport.isScrollableInFx(ScenarioSupport.settingsTabScrollPaneInFx(
                            controller,
                            SettingsTab.GRAPHICS
                    ))),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            ScenarioSupport.pressSettingsKey(controller, KeyCode.PAGE_DOWN);
            FxDriver.onFxThread(() -> {
                ScrollPane graphicsScroll = ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
                double vvalue = graphicsScroll.getVvalue();
                if (vvalue <= 0.05) {
                    throw new IllegalStateException(
                            "Page Down при выключенной плавной прокрутке не прокрутил вкладку Графика сразу: vvalue=" + vvalue
                    );
                }
                return null;
            });
            for (int pageIndex = 0; pageIndex < 3; pageIndex++) {
                ScenarioSupport.pressSettingsKey(controller, KeyCode.PAGE_DOWN);
            }
            FxDriver.waitUntil(
                    "нижняя секция видна после мгновенного Page Down",
                    () -> FxDriver.onFxThread(() -> ScenarioSupport.isNodeVisibleInScrollPaneInFx(
                            ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS),
                            ScenarioSupport.labelInFx(controller, SettingsWindow.MAGIC_BUTTONS_SECTION_CAPTION_ID)
                    )),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            for (int pageIndex = 0; pageIndex < 3; pageIndex++) {
                ScenarioSupport.pressSettingsKey(controller, KeyCode.PAGE_UP);
            }
            FxDriver.onFxThread(() -> {
                ScrollPane graphicsScroll = ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
                if (graphicsScroll.getVvalue() > 0.05) {
                    throw new IllegalStateException(
                            "Page Up при выключенной плавной прокрутке не вернул вкладку Графика к началу: vvalue=" + graphicsScroll.getVvalue()
                    );
                }
                return null;
            });
            FxDriver.waitUntil(
                    "секция Окно видна после мгновенного Page Up",
                    () -> FxDriver.onFxThread(() -> ScenarioSupport.isNodeVisibleInScrollPaneInFx(
                            ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS),
                            ScenarioSupport.labelInFx(controller, SettingsWindow.WINDOW_SECTION_CAPTION_ID)
                    )),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.onFxThread(() -> {
                ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_MAXIMIZED_ID).requestFocus();
                return null;
            });
            FxDriver.onFxThread(() -> {
                ScenarioSupport.sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID).requestFocus();
                return null;
            });
            FxDriver.waitUntil(
                    "программный фокус на нижнем контроле сразу прокрутил вкладку Графика без анимации",
                    () -> FxDriver.onFxThread(() -> {
                        ScrollPane graphicsScroll =
                        ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
                        return graphicsScroll.getVvalue() > 0.5
                        && ScenarioSupport.isNodeVisibleInScrollPaneInFx(
                                        graphicsScroll,
                                        ScenarioSupport.sliderInFx(
                                                controller,
                                                SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID
                                        )
                                );
                    }),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.onFxThread(() -> {
                ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_MAXIMIZED_ID).requestFocus();
                return null;
            });
            FxDriver.waitUntil(
                    "программный фокус вернул вкладку Графика к секции Окно без анимации",
                    () -> FxDriver.onFxThread(() -> {
                        ScrollPane graphicsScroll =
                        ScenarioSupport.settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
                        return graphicsScroll.getVvalue() <= 0.05
                        && ScenarioSupport.isNodeVisibleInScrollPaneInFx(
                                        graphicsScroll,
                                        ScenarioSupport.labelInFx(controller, SettingsWindow.WINDOW_SECTION_CAPTION_ID)
                                );
                    }),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            ScenarioSupport.setSettingsStageHeight(controller, 680.0);
            ScenarioSupport.assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    ScenarioSupport.THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "выключение плавной прокрутки не сбросило гадание"
            );
            FxDriver.onFxThread(() -> {
                ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_DETAILED_ID).fire();
                return null;
            });
            GraphicsSettings detailedOracle = noSmoothScroll.withOracleVariant(OracleVariant.DETAILED);
            UiSmokeAssert.assertEquals(detailedOracle, controller.graphicsSettings(), "детальный Оракул выбран сразу");
            UiSmokeAssert.assertEquals(detailedOracle, graphicsPreferences.load(), "вариант Оракула сохранён");
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        OracleVariant.DETAILED,
                        controller.oracle.oracleVariant(),
                        "Оракул переключён на детальный"
                );
                UiSmokeAssert.assertEquals(
                        true,
                        ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_DETAILED_ID).isSelected(),
                        "радиокнопка детального выбрана"
                );
                return null;
            });
            ScenarioSupport.assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    ScenarioSupport.THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "переключение варианта Оракула не сбросило гадание"
            );
            ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
            FxDriver.onFxThread(() -> {
                controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
                FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
                UiSmokeAssert.assertEquals(
                        ScenarioSupport.resourceText(InterfaceLanguage.EN, "settings.graphics.section.animations"),
                        ScenarioSupport.labelInFx(controller, SettingsWindow.ANIMATIONS_SECTION_CAPTION_ID).getText(),
                        "английский заголовок раздела анимаций"
                );
                UiSmokeAssert.assertEquals(
                        ScenarioSupport.resourceText(InterfaceLanguage.EN, "settings.graphics.cardAnimations"),
                        ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID).getText(),
                        "английская подпись анимаций карт"
                );
                UiSmokeAssert.assertEquals(
                        false,
                        ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID).isSelected(),
                        "выбор анимаций сохранён при смене языка"
                );
                UiSmokeAssert.assertEquals(
                        true,
                        ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_DETAILED_ID).isSelected(),
                        "вариант Оракула сохранён при смене языка"
                );
                return null;
            });
            ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
            FxDriver.onFxThread(() -> {
                controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
                FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
                UiSmokeAssert.assertEquals(
                        ScenarioSupport.resourceText(InterfaceLanguage.RU, "settings.graphics.section.animations"),
                        ScenarioSupport.labelInFx(controller, SettingsWindow.ANIMATIONS_SECTION_CAPTION_ID).getText(),
                        "русский заголовок раздела анимаций"
                );
                return null;
            });
            ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто после тумблеров",
                    () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.waitUntil(
                    "магические кнопки главного окна видны после настроек",
                    () -> FxDriver.onFxThread(() -> controller.magicButtonCenter(0).isPresent()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            Thread.sleep(ScenarioSupport.INITIAL_ANIMATION_DELAY_MS);
            Point2D magicBeforeWait = FxDriver.onFxThread(() -> controller.magicButtonCenter(0).orElseThrow());
            Thread.sleep(ScenarioSupport.MAGIC_BOB_DELAY_MS);
            Point2D magicAfterWait = FxDriver.onFxThread(() -> controller.magicButtonCenter(0).orElseThrow());
            if (magicBeforeWait.distance(magicAfterWait) > 0.05) {
                throw new IllegalStateException(
                        "Выключенная левитация магических кнопок не удержала позицию: " + magicBeforeWait + " -> " + magicAfterWait
                );
            }

            ScenarioSupport.openSettingsWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                SettingsWindow settingsWindow = controller.settingsWindow();
                settingsWindow.selectTab(SettingsTab.GRAPHICS);
                FxDriver.forceSettingsLayoutInFx(settingsWindow);
                ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_1280X720_ID).fire();
                return null;
            });
            GraphicsSettings windowed = detailedOracle.withWindowMode(WindowMode.WINDOW_1280x720);
            UiSmokeAssert.assertEquals(windowed, controller.graphicsSettings(), "режим окна 1280x720 выбран сразу");
            UiSmokeAssert.assertEquals(windowed, graphicsPreferences.load(), "режим окна сохранён");
            Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
            WindowModeApplier.WindowBounds expectedBounds = WindowModeApplier.computeWindowBounds(
                    WindowMode.WINDOW_1280x720.width(),
                    WindowMode.WINDOW_1280x720.height(),
                    stage.getMinWidth(),
                    stage.getMinHeight(),
                    visualBounds.getMinX(),
                    visualBounds.getMinY(),
                    visualBounds.getWidth(),
                    visualBounds.getHeight()
            );
            FxDriver.waitUntil(
                    "применён оконный режим 1280x720",
                    () -> FxDriver.onFxThread(() -> !stage.isMaximized()
                    && Math.abs(stage.getWidth() - expectedBounds.width()) <= ScenarioSupport.LAYOUT_TOLERANCE_PIXELS
                    && Math.abs(stage.getHeight() - expectedBounds.height()) <= ScenarioSupport.LAYOUT_TOLERANCE_PIXELS),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            ScenarioSupport.assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    ScenarioSupport.THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "смена режима окна не сбросила гадание"
            );
            ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто после режима окна",
                    () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            runDailyHistoryAndExportFlow(
                    scene,
                    controller,
                    russian,
                    english,
                    russianOracle,
                    clipboardWriter,
                    exportChooser,
                    exportDirectory,
                    exportTimestamp,
                    exportZone
            );
        } finally {
            FxDriver.onFxThread(() -> {
                Platform.setImplicitExit(false);
                stage.setScene(null);
                stage.close();
                return null;
            });
            try {
                node.removeNode();
            } catch (BackingStoreException ignored) {
                // Изолированный узел настроек мог не успеть создаться.
            }
            UiSmokeContext.deleteRecursively(stageDirectory);
        }
    }

    private static void runDailyHistoryAndExportFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            OracleTextVariants russianOracle,
            ClipboardWriterRecorder clipboardWriter,
            ExportChooserRecorder exportChooser,
            Path exportDirectory,
            Instant exportTimestamp,
            ZoneId exportZone
    ) throws Exception {
        UiSmokeAssert.assertEquals(
                0,
                FxDriver.onFxThread(() -> controller.historyService().size()),
                "история пуста перед дневным гаданием"
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        FxDriver.fireSlotClick(scene, controller, 0);
        ScenarioSupport.waitForCompletedSpread(controller, russianOracle, "");

        String dailyCardRu = FxDriver.onFxThread(() -> controller.card.getText());
        String dailyPredictionRu = FxDriver.onFxThread(() -> controller.prediction.getText());
        UiSmokeAssert.assertEquals(
                1,
                FxDriver.onFxThread(() -> controller.historyService().size()),
                "дневное гадание добавило одну запись истории"
        );
        ReadingHistoryEntry dailyEntry = FxDriver.onFxThread(() -> controller.historyService().entries().getFirst());
        UiSmokeAssert.assertEquals(Optional.of(ReadingId.DAILY), dailyEntry.readingId(), "readingId дневной записи");
        UiSmokeAssert.assertEquals(SpreadSize.ONE, dailyEntry.spreadSize(), "размер дневной записи");
        int dailyCardId = ScenarioSupport.cardIdByName(ScenarioSupport.RUSSIAN_CATALOG, dailyCardRu);
        int dailyVariantIndex = ScenarioSupport.dailyVariantIndex(
                ScenarioSupport.RUSSIAN_CATALOG,
                russian,
                dailyCardId,
                dailyPredictionRu,
                "дневное предсказание полной колоды"
        );
        ScenarioSupport.assertDailySections(
                dailyPredictionRu,
                russian,
                ScenarioSupport.RUSSIAN_CATALOG.dailyPrediction(dailyCardId, dailyVariantIndex),
                "дневное предсказание полной колоды в интерфейсе"
        );

        String expectedRu =
                expectedExportText(russian, exportTimestamp, exportZone, null, dailyCardRu, dailyPredictionRu);
        FxDriver.onFxThread(() -> {
            controller.copyPredictionButton.fire();
            return null;
        });
        UiSmokeAssert.assertEquals(expectedRu, clipboardWriter.texts().getLast(), "копирование дневного предсказания");
        Path dailyExport = exportDirectory.resolve("daily-reading");
        exportChooser.setTarget(dailyExport);
        FxDriver.onFxThread(() -> {
            controller.exportPredictionButton.fire();
            return null;
        });
        Path savedDailyExport = exportDirectory.resolve("daily-reading.txt");
        if (!Files.isRegularFile(savedDailyExport)) {
            throw new IllegalStateException("Экспорт дневного предсказания не создал файл: " + savedDailyExport);
        }
        UiSmokeAssert.assertEquals(
                expectedRu,
                Files.readString(savedDailyExport, StandardCharsets.UTF_8),
                "экспорт дневного предсказания с пятью секциями"
        );

        ScenarioSupport.openSettingsWindowViaMenu(controller);
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто после переключения языка дневного гадания",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        String dailyCardEn = ScenarioSupport.ENGLISH_CATALOG.cardName(dailyCardId);
        String dailyPredictionEn = ScenarioSupport.formatDailyPrediction(
                ScenarioSupport.ENGLISH_CATALOG,
                english,
                dailyCardId,
                dailyVariantIndex
        );
        UiSmokeAssert.assertEquals(
                dailyCardEn,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "дневная карта переведена на английский"
        );
        UiSmokeAssert.assertEquals(
                dailyPredictionEn,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "дневное предсказание переведено с сохранением варианта"
        );
        DailyPredictionVariant englishVariant =
                ScenarioSupport.ENGLISH_CATALOG.dailyPrediction(dailyCardId, dailyVariantIndex);
        ScenarioSupport.assertDailySections(
                dailyPredictionEn,
                english,
                englishVariant,
                "дневное предсказание на английском"
        );
        UiSmokeAssert.assertEquals(
                1,
                FxDriver.onFxThread(() -> controller.historyService().size()),
                "смена языка не создала дубль дневной истории"
        );

        openHistoryWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            HistoryWindow historyWindow = controller.historyWindow();
            UiSmokeAssert.assertEquals(1, historyWindow.entryButtons().size(), "дневная запись в окне истории");
            assertHistoryDetailsInFx(
                    controller,
                    dailyEntry,
                    dailyCardEn,
                    dailyPredictionEn,
                    "дневная запись истории на английском"
            );
            UiSmokeAssert.assertEquals(
                    Optional.of(ReadingId.DAILY),
                    historyWindow.selectedEntry().readingId(),
                    "readingId выбранной дневной записи истории"
            );
            return null;
        });
        FxDriver.fireSceneKey(controller.historyWindow().scene(), KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "окно истории с дневной записью закрыто",
                () -> FxDriver.onFxThread(() -> !controller.historyWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void assertStartupModelSafe() {
        List<StartupStage> expectedStages = List.of(
                StartupStage.SETTINGS_AND_LANGUAGE,
                StartupStage.CONTENT_CATALOGS,
                StartupStage.READING_HISTORY,
                StartupStage.FONTS_AND_CURSORS,
                StartupStage.CARD_CACHES,
                StartupStage.ORACLE_STATIC_LAYERS
        );
        UiSmokeAssert.assertEquals(expectedStages, StartupStage.orderedStages(), "этапы загрузочного экрана");
        UiSmokeAssert.assertEquals(
                0.0,
                new StartupProgress(0, StartupStage.orderedStages().size(), StartupStage.SETTINGS_AND_LANGUAGE).fraction(),
                "начальный прогресс загрузки"
        );
        StartupSplashPolicy fastPolicy = new StartupSplashPolicy(0L);
        UiSmokeAssert.assertEquals(
                false,
                fastPolicy.shouldShowNow(StartupSplashPolicy.DEFAULT_THRESHOLD_NANOS),
                "splash не показывается на пороге 300 мс"
        );
        UiSmokeAssert.assertEquals(false, fastPolicy.isShown(), "быстрый запуск не показал splash");
        StartupSplashPolicy slowPolicy = new StartupSplashPolicy(0L);
        UiSmokeAssert.assertEquals(
                true,
                slowPolicy.shouldShowNow(StartupSplashPolicy.DEFAULT_THRESHOLD_NANOS + 1L),
                "splash показывается после 300 мс"
        );
        slowPolicy.markFinished(StartupSplashPolicy.DEFAULT_THRESHOLD_NANOS + 2L);
        UiSmokeAssert.assertEquals(true, slowPolicy.isFinished(), "загрузочный экран помечен завершённым");
    }

    private static void openHistoryWindowViaMenu(TarotController controller) throws Exception {
        ScenarioSupport.openAppMenu(controller);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.appMenuButtonInFx(controller, ScenarioSupport.MENU_HISTORY_ITEM_ID).fire();
            return null;
        });
        FxDriver.waitUntil(
                "окно истории открыто",
                () -> FxDriver.onFxThread(() -> controller.historyWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitUntil(
                "меню закрыто перед окном истории",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void assertHistoryWindowChromeInFx(TarotController controller, Messages messages, String description) {
        HistoryWindow historyWindow = controller.historyWindow();
        Stage historyStage = historyWindow.stage();
        UiSmokeAssert.assertEquals(Modality.WINDOW_MODAL, historyStage.getModality(), description + ": модальность");
        UiSmokeAssert.assertEquals(StageStyle.TRANSPARENT, historyStage.getStyle(), description + ": стиль окна");
        UiSmokeAssert.assertEquals(
                controller.settingsMenu.getScene().getWindow(),
                historyStage.getOwner(),
                description + ": владелец — главное окно"
        );
        UiSmokeAssert.assertEquals(messages.historyWindowTitle(), historyStage.getTitle(), description
                + ": заголовок");
        Node header = historyWindow.findNodeById(HistoryWindow.HEADER_ID);
        if (!(header instanceof Label headerLabel)) {
            throw new IllegalStateException(description + ": не найден заголовок окна истории");
        }
        UiSmokeAssert.assertEquals(
                messages.historyWindowTitle(),
                headerLabel.getText(),
                description + ": заголовок внутри окна"
        );
        Node closeNode = historyWindow.findNodeById(HistoryWindow.CLOSE_BUTTON_ID);
        if (!(closeNode instanceof Button closeButton)) {
            throw new IllegalStateException(description + ": не найдена кнопка закрытия истории");
        }
        UiSmokeAssert.assertEquals(
                messages.historyCloseLabel(),
                closeButton.getAccessibleText(),
                description + ": подпись кнопки закрытия"
        );
        if (!(closeButton.getGraphic() instanceof SVGPath)) {
            throw new IllegalStateException(description + ": кнопка закрытия истории без SVG-крестика");
        }
        if (historyWindow.scene().getRoot().lookup("#" + MagicButtonOverlay.CANVAS_ID) != null) {
            throw new IllegalStateException(description + ": в окне истории не должно быть Canvas магических кнопок");
        }
        ScenarioSupport.assertNoShowingPopupWindowInFx(description + ": окно истории");
    }

    private static void assertHistoryEmptyInFx(TarotController controller, Messages messages, String description) {
        assertHistoryWindowChromeInFx(controller, messages, description);
        HistoryWindow historyWindow = controller.historyWindow();
        Node empty = historyWindow.findNodeById(HistoryWindow.EMPTY_ID);
        if (empty == null || !empty.isVisible()) {
            throw new IllegalStateException(description + ": пустое состояние истории не видно");
        }
        Node emptyLabelNode = historyWindow.findNodeById(HistoryWindow.EMPTY_LABEL_ID);
        if (!(emptyLabelNode instanceof Label emptyLabel)) {
            throw new IllegalStateException(description + ": не найдена подпись пустого состояния истории");
        }
        UiSmokeAssert.assertEquals(
                messages.historyEmptyLabel(),
                emptyLabel.getText(),
                description + ": текст пустого состояния"
        );
        UiSmokeAssert.assertEquals(0, historyWindow.entryButtons().size(), description + ": записей истории нет");
        UiSmokeAssert.assertEquals(null, historyWindow.selectedEntry(), description
                + ": выбранная запись отсутствует");
    }

    private static void assertHistoryDetailsInFx(
            TarotController controller,
            ReadingHistoryEntry entry,
            String expectedCards,
            String expectedPrediction,
            String description
    ) {
        HistoryWindow historyWindow = controller.historyWindow();
        UiSmokeAssert.assertEquals(entry, historyWindow.selectedEntry(), description + ": выбранная запись");
        Node dateNode = historyWindow.findNodeById(HistoryWindow.DETAILS_DATE_ID);
        if (!(dateNode instanceof Label dateLabel)) {
            throw new IllegalStateException(description + ": не найдена дата записи истории");
        }
        UiSmokeAssert.assertNonBlank(dateLabel.getText(), description + ": дата");
        Node questionNode = historyWindow.findNodeById(HistoryWindow.DETAILS_QUESTION_ID);
        if (!(questionNode instanceof Label questionLabel)) {
            throw new IllegalStateException(description + ": не найден вопрос записи истории");
        }
        boolean hasQuestion = entry.question().isPresent();
        if (questionLabel.getParent() != null && questionLabel.getParent().isVisible() != hasQuestion) {
            throw new IllegalStateException(description + ": видимость блока вопроса не соответствует записи");
        }
        UiSmokeAssert.assertEquals(
                entry.question().orElse(""),
                questionLabel.getText(),
                description + ": текст вопроса"
        );
        Node cardsNode = historyWindow.findNodeById(HistoryWindow.DETAILS_CARDS_ID);
        if (!(cardsNode instanceof Label cardsLabel)) {
            throw new IllegalStateException(description + ": не найдены карты записи истории");
        }
        UiSmokeAssert.assertEquals(expectedCards, cardsLabel.getText(), description + ": карты");
        Node predictionNode = historyWindow.findNodeById(HistoryWindow.DETAILS_PREDICTION_ID);
        if (!(predictionNode instanceof Label predictionLabel)) {
            throw new IllegalStateException(description + ": не найдено предсказание записи истории");
        }
        UiSmokeAssert.assertEquals(expectedPrediction, predictionLabel.getText(), description + ": предсказание");
    }

    private static void assertClearHistoryConfirmationInFx(
            TarotController controller,
            Messages messages,
            boolean expectedVisible
    ) {
        Node overlay = ScenarioSupport.settingsNodeInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_OVERLAY_ID);
        UiSmokeAssert.assertEquals(expectedVisible, overlay.isVisible(), "видимость подтверждения очистки истории");
        if (!expectedVisible) {
            return;
        }
        UiSmokeAssert.assertEquals(true, overlay.isManaged(), "подтверждение очистки участвует в раскладке");
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmTitle(),
                ScenarioSupport.labelInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_TITLE_ID).getText(),
                "заголовок подтверждения очистки"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmMessage(),
                ScenarioSupport.labelInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_MESSAGE_ID).getText(),
                "сообщение подтверждения очистки"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmAcceptLabel(),
                ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_BUTTON_ID).getText(),
                "кнопка подтверждения очистки"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmCancelLabel(),
                ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CANCEL_BUTTON_ID).getText(),
                "кнопка отмены очистки"
        );
    }

    private static void assertGraphicsFocusTargetsInFx(TarotController controller) {
        SettingsWindow settingsWindow = controller.settingsWindow();
        List<Node> expectedTargets = List.of(
                ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_MAXIMIZED_ID),
                ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_1280X720_ID),
                ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_1600X900_ID),
                ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_1920X1080_ID),
                ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_FULLSCREEN_ID),
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.PARTICLES_TOGGLE_ID),
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID),
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.ORACLE_ANIMATIONS_TOGGLE_ID),
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTON_FLOAT_TOGGLE_ID),
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.SMOOTH_SCROLL_TOGGLE_ID),
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.INTERACTIVE_OBJECTS_TOGGLE_ID),
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.BACKGROUND_EVENTS_TOGGLE_ID),
                ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_FAST_ID),
                ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_DETAILED_ID),
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID),
                ScenarioSupport.sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID)
        );
        settingsWindow.tabPane().requestFocus();
        List<Node> visited = new ArrayList<>();
        for (int step = 0; step < 40 && !visited.containsAll(expectedTargets); step++) {
            Event.fireEvent(
                    settingsWindow.scene().getRoot(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.TAB, false, false, false, false)
            );
            Node focusOwner = settingsWindow.scene().getFocusOwner();
            if (focusOwner != null) {
                visited.add(focusOwner);
            }
        }
        for (Node target : expectedTargets) {
            if (!visited.contains(target)) {
                throw new IllegalStateException("Элемент вкладки Графика недоступен классическим TAB: " + target);
            }
        }
    }

    private static void assertPredictionStatusInFx(
            TarotController controller,
            String expectedText,
            boolean expectedError,
            String description
    ) {
        UiSmokeAssert.assertEquals(
                expectedText,
                controller.predictionExportStatus.getText(),
                description + ": текст статуса"
        );
        UiSmokeAssert.assertEquals(true, controller.predictionExportStatus.isVisible(), description
                + ": статус видим");
        UiSmokeAssert.assertEquals(
                expectedError,
                controller.predictionExportStatus.getStyleClass().contains("prediction-status-error"),
                description + ": стиль ошибки"
        );
    }

    private static void assertReadingExportUnavailable(TarotController controller, String description) throws Exception {
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    true,
                    controller.copyPredictionButton.isDisabled(),
                    description + ": копирование недоступно"
            );
            UiSmokeAssert.assertEquals(
                    true,
                    controller.exportPredictionButton.isDisabled(),
                    description + ": экспорт недоступен"
            );
            UiSmokeAssert.assertEquals(
                    false,
                    controller.predictionExportStatus.isVisible(),
                    description + ": статус скрыт"
            );
            UiSmokeAssert.assertEquals(
                    false,
                    controller.predictionExportStatus.isManaged(),
                    description + ": статус не занимает место"
            );
            return null;
        });
    }

    private static String expectedExportText(
            Messages messages,
            Instant timestamp,
            ZoneId zone,
            String question,
            String cardsText,
            String prediction
    ) {
        String formattedTimestamp =
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.ROOT).withZone(zone).format(timestamp);
        StringBuilder text = new StringBuilder("OracleFX — ").append(formattedTimestamp);
        if (question != null && !question.isBlank()) {
            text.append('\n').append(messages.exportQuestionLabel()).append(": ").append(question.strip());
        }
        String cards = cardsText.strip().replaceAll("\\R+", ", ");
        text.append('\n').append(messages.exportCardsLabel()).append(": ").append(cards);
        text.append('\n').append(messages.exportPredictionLabel()).append(":\n").append(prediction);
        return text.toString();
    }

    private static Button historyButtonInFx(TarotController controller, String buttonId) {
        Node node = controller.historyWindow().findNodeById(buttonId);
        if (!(node instanceof Button button)) {
            throw new IllegalStateException("Не найдена кнопка окна истории: #" + buttonId);
        }
        return button;
    }

    public static void run(ScenarioFixture fixture) throws Exception {
        runStage8IntegrationFlow(fixture.outputDirectory());
    }

    private Stage8IntegrationScenario() {
    }
}

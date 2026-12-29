package org.fxstudy.oraclefx.utils.uismoke;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.controller.TarotControllerDependencies;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.service.audio.OracleBlipRhythm;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettings;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.utils.LinkOpenerRecorder;
import org.fxstudy.oraclefx.utils.RecordingMusicEngine;
import org.fxstudy.oraclefx.utils.RecordingSoundEffects;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.ActiveDeckPersistenceScenario;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.EngineSceneScenario;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.GameFlowScenario;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.GraphicsParticlesScenario;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.InteractionScenario;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.MagicKeyboardScenario;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.ReadingButtonBindingsScenario;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.ScenarioFixture;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.ScenarioSupport;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.SpeechBubbleScenario;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.Stage8IntegrationScenario;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.StartupMenuSettingsScenario;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.TypingShuffleScenario;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.UserNameScenario;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.WindowMinimumScenario;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.YesNoScenario;

/**
 * Оркестратор UI-smoke: подготовка runtime, порядок групп сценариев и финальные проверки.
 */
public final class UiSmokeRunner {
    private UiSmokeRunner() {
    }

    public static void main(String[] arguments) throws Exception {
        Path outputDirectory = Path.of(arguments.length > 0 ? arguments[0] : "target/ui-smoke");
        Files.createDirectories(outputDirectory);
        Thread.setDefaultUncaughtExceptionHandler((thread, uncaughtError) -> FxDriver.recordUncaughtError(uncaughtError));
        AtomicReference<Exception> failure = new AtomicReference<>();
        UiSmokeContext context = UiSmokeContext.open(outputDirectory);
        context
            .applicationPreferences()
            .save(ApplicationSettings.defaults().withTypingFrameMillis(ApplicationSettings.MIN_TYPING_FRAME_MILLIS));
        CountDownLatch startupCompleted = new CountDownLatch(1);
        Exception scenarioFailure = null;
        try {
            startFxRuntime(context, failure, startupCompleted);
            startupCompleted.await();
            scenarioFailure = collectScenarioFailure(context, failure);
            if (scenarioFailure == null) {
                try {
                    assertSoundEventsRecorded(context.soundEffects());
                    assertMusicEventsRecorded(context.musicEngine());
                } catch (Exception exception) {
                    scenarioFailure = exception;
                }
            }
        } finally {
            context.restoreLogging();
            context.restoreHistoryFileProperty();
            context.restoreContentFileProperty();
            context.deleteIsolatedHistoryDirectory();
        }
        Platform.exit();
        if (scenarioFailure != null) {
            ScenarioSupport.LOGGER.log(System.Logger.Level.ERROR, "UI smoke failed", scenarioFailure);
            throw new IllegalStateException("UI smoke failed", scenarioFailure);
        }
        System.exit(0);
    }

    private static void startFxRuntime(
            UiSmokeContext context,
            AtomicReference<Exception> failure,
            CountDownLatch startupCompleted
    ) {
        Platform.startup(() -> {
            Platform.setImplicitExit(false);
            Thread
                .currentThread()
                .setUncaughtExceptionHandler((thread, uncaughtError) -> FxDriver.recordUncaughtError(uncaughtError));
            try {
                FXMLLoader loader = new FXMLLoader(UiSmokeRunner.class.getResource(ResourcePaths.FXML_VIEW));
                loader.setControllerFactory(controllerType -> {
                    if (controllerType == TarotController.class) {
                        TarotService tarotService =
                                new TarotService(
                                        new Random(ScenarioSupport.RANDOM_SEED),
                                        InterfaceLanguage.RU,
                                        context.contentRepository()
                        );
                        TarotControllerDependencies dependencies = new TarotControllerDependencies(
                                context.languagePreferences(),
                                context.soundPreferences(),
                                context.keyBindingsPreferences(),
                                context.graphicsPreferences(),
                                tarotService,
                                ScenarioSupport.deterministicOracleService(),
                                ScenarioSupport.TYPING_FRAME_MILLIS,
                                context.linkOpenerRecorder(),
                                context.linkOpenerRecorder(),
                                context.soundEffects(),
                                context.musicEngine(),
                                () -> context.exitRequests().incrementAndGet(),
                                context.applicationPreferences()
                        );
                        return new TarotController(dependencies);
                    }
                    throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
                });
                Parent root = loader.load();
                TarotController controller = loader.getController();
                Scene scene = new Scene(root, ScenarioSupport.SCENE_WIDTH, ScenarioSupport.SCENE_HEIGHT);
                scene.getStylesheets().add(UiSmokeRunner.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
                scene.getStylesheets().add(UiSmokeRunner.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
                AppCursors.applyDefaultCursor(scene);
                Stage stage = new Stage();
                stage.setTitle("OracleFX UI smoke");
                stage.setScene(scene);
                stage.show();
                context.sceneReference().set(scene);
                context.controllerReference().set(controller);
            } catch (Exception exception) {
                failure.set(exception);
            } finally {
                startupCompleted.countDown();
            }
        });
    }

    private static Exception collectScenarioFailure(UiSmokeContext context, AtomicReference<Exception> failure)
            throws Exception {
        Exception scenarioFailure = null;
        try {
            if (failure.get() != null) {
                throw new IllegalStateException("Не удалось открыть сцену", failure.get());
            }
            try {
                runScenario(context);
            } catch (Exception exception) {
                scenarioFailure = exception;
            }
            if (failure.get() != null && scenarioFailure == null) {
                scenarioFailure = failure.get();
            }
            if (FxDriver.uncaughtError() != null && scenarioFailure == null) {
                scenarioFailure = new IllegalStateException("Необработанное исключение FX", FxDriver.uncaughtError());
            }
        } finally {
            try {
                context.removeIsolatedPreferences();
            } catch (BackingStoreException exception) {
                if (scenarioFailure == null) {
                    scenarioFailure = exception;
                }
            }
        }
        return scenarioFailure;
    }

    private static void runScenario(UiSmokeContext context) throws Exception {
        Path outputDirectory = context.outputDirectory();
        Scene scene = context.sceneReference().get();
        TarotController controller = context.controllerReference().get();
        InterfaceLanguagePreferences isolatedLanguagePreferences = context.languagePreferences();
        SoundSettingsPreferences isolatedSoundPreferences = context.soundPreferences();
        KeyBindingsPreferences isolatedKeyBindingsPreferences = context.keyBindingsPreferences();
        GraphicsSettingsPreferences isolatedGraphicsPreferences = context.graphicsPreferences();
        LinkOpenerRecorder linkOpenerRecorder = context.linkOpenerRecorder();
        RecordingSoundEffects soundEffects = context.soundEffects();
        AtomicInteger exitRequests = context.exitRequests();
        Messages russian = new Messages(InterfaceLanguage.RU, Optional.of(ScenarioSupport.SMOKE_USER_NAME));
        Messages english = new Messages(InterfaceLanguage.EN, Optional.of(ScenarioSupport.SMOKE_USER_NAME));
        OracleTextService oracleService = ScenarioSupport.deterministicOracleService();
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        Preferences realPreferences = Preferences.userNodeForPackage(SoundSettingsPreferences.class);
        String realPreferenceBefore = realPreferences.get(InterfaceLanguagePreferences.LANGUAGE_KEY, null);
        String realMusicVolumeBefore = realPreferences.get(SoundSettingsPreferences.MUSIC_VOLUME_KEY, null);
        String realSfxVolumeBefore = realPreferences.get(SoundSettingsPreferences.SFX_VOLUME_KEY, null);
        String realMutedBefore = realPreferences.get(SoundSettingsPreferences.MUTED_KEY, null);
        String realMusicThemeBefore = realPreferences.get(SoundSettingsPreferences.MUSIC_THEME_KEY, null);
        String realParticlesBefore = realPreferences.get(GraphicsSettingsPreferences.PARTICLES_ENABLED_KEY, null);
        List<String> realKeyBindingPreferenceKeys = keyBindingPreferenceKeys();
        List<String> realKeyBindingsBefore =
                ScenarioSupport.preferenceValues(realPreferences, realKeyBindingPreferenceKeys);
        ScenarioFixture fixture =
                new ScenarioFixture(scene, controller, outputDirectory, russian, english, oracleService, context);

        UserNameScenario.runFirstRun(fixture);

        FxDriver.waitUntil(
                "приветствие в облаке Оракула",
                () -> ScenarioSupport
                    .personalizedVariants(russian, oracleText.welcome())
                    .contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.STARTUP_TIMEOUT_MS
        );
        int welcomeLength = FxDriver.onFxThread(() -> controller.chat.getText().length());
        assertOracleBlipRhythm(soundEffects, welcomeLength, "blip-речь стартового приветствия");
        ScenarioSupport.assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE, ScenarioSupport.FULL_DECK_SIZE),
                "стартовый русский интерфейс"
        );
        assertGlobalCursorPolicy(scene, controller);
        ScenarioSupport.assertSelectedLanguage(controller, InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "язык по умолчанию в изолированном хранилище"
        );
        WritableImage initialFrame = FxDriver.snapshot(scene);
        FxDriver.save(initialFrame, outputDirectory.resolve("01-start-a.png"));
        Thread.sleep(ScenarioSupport.INITIAL_ANIMATION_DELAY_MS);
        WritableImage initialFrameLater = FxDriver.snapshot(scene);
        FxDriver.save(initialFrameLater, outputDirectory.resolve("01-start-b.png"));
        UiSmokeAssert.assertHasContent(initialFrame, "стартовая сцена");
        UiSmokeAssert.assertFramesDiffer(initialFrame, initialFrameLater, "анимация стартовой сцены");

        StartupMenuSettingsScenario.runSettingsMenu(fixture, realPreferenceBefore);
        UiSmokeAssert.assertEquals(
                realMusicVolumeBefore,
                realPreferences.get(SoundSettingsPreferences.MUSIC_VOLUME_KEY, null),
                "реальная громкость музыки не изменена"
        );
        UiSmokeAssert.assertEquals(
                realSfxVolumeBefore,
                realPreferences.get(SoundSettingsPreferences.SFX_VOLUME_KEY, null),
                "реальная громкость эффектов не изменена"
        );
        UiSmokeAssert.assertEquals(
                realMutedBefore,
                realPreferences.get(SoundSettingsPreferences.MUTED_KEY, null),
                "реальный mute не изменён"
        );
        UiSmokeAssert.assertEquals(
                realMusicThemeBefore,
                realPreferences.get(SoundSettingsPreferences.MUSIC_THEME_KEY, null),
                "реальная музыкальная тема не изменена"
        );

        StartupMenuSettingsScenario.runSettingsControls(fixture);
        UiSmokeAssert.assertEquals(
                realKeyBindingsBefore,
                ScenarioSupport.preferenceValues(realPreferences, realKeyBindingPreferenceKeys),
                "реальные настройки клавиш не изменены"
        );

        StartupMenuSettingsScenario.runReadingButtons(fixture);
        ReadingButtonBindingsScenario.runLegacyDuplicateFallback();

        UserNameScenario.runSettingsEdit(fixture);

        GraphicsParticlesScenario.run(fixture);
        UiSmokeAssert.assertEquals(
                realParticlesBefore,
                realPreferences.get(GraphicsSettingsPreferences.PARTICLES_ENABLED_KEY, null),
                "реальная настройка частиц не изменена"
        );

        GameFlowScenario.runOneCard(fixture, realPreferenceBefore);
        double oneCardHeight = FxDriver.onFxThread(() -> controller.card.getHeight());

        double threeCardHeight = GameFlowScenario.runThreeCard(fixture, oneCardHeight);
        assertCardTextLayout(scene, controller, threeCardHeight);

        GameFlowScenario.runMajorAndQuestion(fixture, oneCardHeight);
        GameFlowScenario.runNewSpreadCancellation(fixture);
        GameFlowScenario.runReset(fixture);
        TypingShuffleScenario.runTypingSkip(fixture);
        TypingShuffleScenario.runAutoShuffle(fixture);
        TypingShuffleScenario.runShuffleCancellation(fixture);
        TypingShuffleScenario.runChainedSkip(fixture);
        TypingShuffleScenario.runLanguageSwitchDuringTyping(fixture);
        WindowMinimumScenario.runMinimumWindow(fixture);
        WindowMinimumScenario.runSettingsWindowClosePreservesReading(fixture);
        MagicKeyboardScenario.runMagicButtonsAndKeyboard(fixture);
        MagicKeyboardScenario.runSettingsMagicAndKeyboard(fixture);
        TypingShuffleScenario.runOracleSpeechToggle(fixture);
        YesNoScenario.run(fixture);
        ActiveDeckPersistenceScenario.run(fixture);
        Stage8IntegrationScenario.run(fixture);
        SpeechBubbleScenario.run(fixture);
        EngineSceneScenario.run(outputDirectory);
        InteractionScenario.run(fixture);
        ScenarioSupport.LOGGER.log(
                System.Logger.Level.INFO,
                "UI smoke OK; кадры сохранены в {0}",
                outputDirectory.toAbsolutePath()
        );
    }

    private static void assertSoundEventsRecorded(RecordingSoundEffects soundEffects) {
        List<String> recordedEvents = soundEffects.events();
        List<String> requiredEvents = List.of(
                RecordingSoundEffects.UI_CLICK_EVENT,
                RecordingSoundEffects.CARD_DROP_EVENT,
                RecordingSoundEffects.CARD_PICK_EVENT,
                RecordingSoundEffects.CARD_FLIP_EVENT,
                RecordingSoundEffects.CARD_SHUFFLE_EVENT,
                RecordingSoundEffects.CARD_SHUFFLE_STOP_EVENT,
                RecordingSoundEffects.RESET_EVENT,
                RecordingSoundEffects.PREDICTION_REVEAL_EVENT,
                RecordingSoundEffects.ORACLE_BLIP_EVENT,
                RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT
        );
        for (String requiredEvent : requiredEvents) {
            if (!recordedEvents.contains(requiredEvent)) {
                throw new IllegalStateException(
                        "UI smoke не записал звуковое событие " + requiredEvent + ": " + recordedEvents
                );
            }
        }
    }

    private static void assertMusicEventsRecorded(RecordingMusicEngine musicEngine) {
        List<String> events = musicEngine.events();
        long startEventCount = events.stream().filter(RecordingMusicEngine.START_EVENT::equals).count();
        UiSmokeAssert.assertEquals(1L, startEventCount, "музыкальный движок запущен один раз");
        List<SoundSettings> expectedSettings = List.of(
                SoundSettings.defaults(),
                new SoundSettings(35, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER),
                new SoundSettings(72, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER),
                new SoundSettings(72, 48, false, MusicTheme.FORTUNE_TELLERS_CHAMBER),
                new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER)
        );
        List<SoundSettings> appliedSettings = musicEngine.appliedSettings();
        int matchedIndex = 0;
        for (SoundSettings appliedSetting : appliedSettings) {
            if (matchedIndex < expectedSettings.size() && expectedSettings.get(matchedIndex).equals(appliedSetting)) {
                matchedIndex++;
            }
        }
        if (matchedIndex != expectedSettings.size()) {
            throw new IllegalStateException(
                    "UI smoke не применил обязательные настройки музыки в ожидаемом порядке: events="
                    + events
                    + ", applied="
                    + appliedSettings
            );
        }
    }

    private static void assertOracleBlipRhythm(
            RecordingSoundEffects soundEffects,
            int typedCharacters,
            String description
    ) {
        long blipCount = ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
        long minimumBlips = typedCharacters / OracleBlipRhythm.MAX_CHARACTERS_PER_BLIP;
        long maximumBlips = typedCharacters / OracleBlipRhythm.MIN_CHARACTERS_PER_BLIP;
        if (blipCount < minimumBlips || blipCount > maximumBlips) {
            throw new IllegalStateException(
                    description
                    + ": ожидалось от "
                    + minimumBlips
                    + " до "
                    + maximumBlips
                    + " blip на "
                    + typedCharacters
                    + " символов, записано "
                    + blipCount
            );
        }
    }

    private static List<String> keyBindingPreferenceKeys() {
        List<String> keys = new ArrayList<>();
        for (KeyBindingAction action : KeyBindingAction.values()) {
            keys.add(KeyBindingsPreferences.preferenceKey(action));
        }
        return keys;
    }

    private static void assertCardTextLayout(Scene scene, TarotController controller, double threeCardHeight)
            throws Exception {
        String threeCardsText = FxDriver.onFxThread(() -> controller.card.getText());
        FxDriver.onFxThread(() -> {
            controller.card.clear();
            return null;
        });
        Thread.sleep(FxDriver.POLL_INTERVAL_MS * 2);
        FxDriver.forceLayout(scene);
        double clearedCardHeight = FxDriver.onFxThread(() -> controller.card.getHeight());
        if (clearedCardHeight >= threeCardHeight) {
            throw new IllegalStateException(
                    "Высота области карт не уменьшилась после очистки: " + threeCardHeight + " -> " + clearedCardHeight
            );
        }
        FxDriver.onFxThread(() -> {
            controller.card.setText(threeCardsText);
            return null;
        });
        Thread.sleep(FxDriver.POLL_INTERVAL_MS * 2);
        FxDriver.forceLayout(scene);
        ScenarioSupport.assertCardTextFitsWithoutVerticalScrollBar(
                controller,
                "расклад на три карты после восстановления текста"
        );

        double fullWidthHeight = FxDriver.onFxThread(() -> controller.card.getHeight());
        double originalMinWidth = FxDriver.onFxThread(() -> controller.card.getMinWidth());
        double originalMaxWidth = FxDriver.onFxThread(() -> controller.card.getMaxWidth());
        double originalPrefWidth = FxDriver.onFxThread(() -> controller.card.getPrefWidth());
        FxDriver.onFxThread(() -> {
            controller.card.setMinWidth(0.0);
            controller.card.setMaxWidth(100.0);
            controller.card.setPrefWidth(100.0);
            return null;
        });
        FxDriver.forceLayout(scene);
        double narrowCardHeight = FxDriver.onFxThread(() -> controller.card.getHeight());
        if (narrowCardHeight <= fullWidthHeight) {
            throw new IllegalStateException(
                    "Высота области карт не пересчиталась при уменьшении ширины: " + fullWidthHeight + " -> " + narrowCardHeight
            );
        }
        ScenarioSupport.assertCardTextFitsWithoutVerticalScrollBar(controller, "расклад на три карты при узкой области");
        FxDriver.onFxThread(() -> {
            controller.card.setMinWidth(originalMinWidth);
            controller.card.setMaxWidth(originalMaxWidth);
            controller.card.setPrefWidth(originalPrefWidth);
            return null;
        });
        FxDriver.forceLayout(scene);
        ScenarioSupport.assertCardTextFitsWithoutVerticalScrollBar(
                controller,
                "расклад на три карты после восстановления ширины"
        );
    }

    private static void assertGlobalCursorPolicy(Scene scene, TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            ScenarioSupport.assertDefaultMagicCursorValueInFx(scene.getCursor(), "курсор сцены по умолчанию");
            ScenarioSupport.assertDefaultMagicCursorValueInFx(
                    scene.getRoot().getCursor(),
                    "курсор корня сцены по умолчанию"
            );
            ScenarioSupport.assertDefaultMagicCursorValueInFx(
                    FxDriver.canvasNodeInFx(scene).getCursor(),
                    "курсор Canvas в покое"
            );
            List<Button> buttons = List.of(
                    controller.fullDeckOneButton,
                    controller.majorArcanaOneButton,
                    controller.fullDeckThreeButton,
                    controller.majorArcanaThreeButton,
                    controller.resetDeckButton
            );
            for (Button button : buttons) {
                ScenarioSupport.assertInteractiveCursorValueInFx(button.getCursor(), "курсор кнопки #"
                        + button.getId());
            }
            ScenarioSupport.assertInteractiveCursorValueInFx(controller.settingsMenu.getCursor(), "курсор кнопки меню");
            ScenarioSupport.assertAppMenuCursorsInFx(controller, "меню приложения");
            ScenarioSupport.assertInteractiveCursorValueInFx(
                    ScenarioSupport.sliderInFx(controller, ScenarioSupport.MUSIC_VOLUME_SLIDER_ID).getCursor(),
                    "курсор ползунка громкости музыки"
            );
            ScenarioSupport.assertInteractiveCursorValueInFx(
                    ScenarioSupport.sliderInFx(controller, ScenarioSupport.SFX_VOLUME_SLIDER_ID).getCursor(),
                    "курсор ползунка громкости эффектов"
            );
            ScenarioSupport.assertInteractiveCursorValueInFx(
                    ScenarioSupport.settingsCheckBoxInFx(controller, ScenarioSupport.MUTE_ITEM_ID).getCursor(),
                    "курсор mute в окне настроек"
            );
            ScenarioSupport.assertInteractiveCursorValueInFx(
                    ScenarioSupport.settingsButtonInFx(controller, ScenarioSupport.SETTINGS_EXIT_BUTTON_ID).getCursor(),
                    "курсор кнопки Выход в окне настроек"
            );
            assertTextCursorValueInFx(controller.questionField.getCursor(), "курсор выделения поля вопроса");
            UiSmokeAssert.assertEquals(null, scene.lookup("#chat"), "старый TextArea chat удалён из сцены");
            UiSmokeAssert.assertEquals(
                    controller.chat,
                    scene.lookup("#oracleSpeechBubble"),
                    "речевое облако Оракула встроено в сцену"
            );
            UiSmokeAssert.assertEquals(
                    true,
                    controller.chat.isMouseTransparent(),
                    "облако Оракула не перехватывает клики"
            );
            UiSmokeAssert.assertEquals(false, controller.chat.isFocusTraversable(), "облако Оракула не получает фокус");
            assertReadOnlyTextAreaPolicyInFx(controller.card, "read-only область карт");
            assertReadOnlyTextAreaPolicyInFx(controller.prediction, "read-only область предсказания");
            assertDistinctDefaultAndInteractiveCursorsInFx("глобальные курсоры приложения");
            assertDistinctTextCursorInFx("глобальные курсоры приложения");
            return null;
        });
    }

    private static void assertTextCursorValueInFx(Cursor cursor, String description) {
        Cursor expectedCursor = AppCursors.textCursor();
        if (!Objects.equals(expectedCursor, cursor)) {
            throw new IllegalStateException(
                    "Неожиданный курсор: " + description + ": ожидался " + expectedCursor + ", получен " + cursor
            );
        }
        if (cursor instanceof ImageCursor imageCursor) {
            ScenarioSupport.assertMagicCursorImageInFx(
                    imageCursor,
                    description,
                    AppCursors.TEXT_HOTSPOT_X_PIXELS,
                    AppCursors.TEXT_HOTSPOT_Y_PIXELS
            );
        } else if (!Cursor.TEXT.equals(cursor)) {
            throw new IllegalStateException(
                    "Курсор выделения должен быть магическим ImageCursor или fallback-текстом: " + description + ", получен " + cursor
            );
        }
    }

    private static void assertReadOnlyTextAreaPolicyInFx(TextArea textArea, String description) {
        ScenarioSupport.assertDefaultMagicCursorValueInFx(textArea.getCursor(), description + ": курсор");
        if (textArea.isEditable()) {
            throw new IllegalStateException(description + ": область должна быть не редактируемой");
        }
        String originalText = textArea.getText();
        textArea.selectAll();
        if (!textArea.getSelectedText().isEmpty()) {
            throw new IllegalStateException(description + ": выделение всей области не запрещено");
        }
        textArea.selectRange(0, Math.min(3, originalText.length()));
        if (!textArea.getSelectedText().isEmpty()) {
            throw new IllegalStateException(description + ": выделение диапазона не запрещено");
        }
        Event.fireEvent(textArea, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.DOWN, true, false, false, false));
        if (!textArea.getSelectedText().isEmpty()) {
            throw new IllegalStateException(description + ": выделение с клавиатуры не запрещено");
        }
        if (!originalText.equals(textArea.getText())) {
            throw new IllegalStateException(description + ": текст read-only области изменился");
        }
    }

    private static void assertDistinctDefaultAndInteractiveCursorsInFx(String description) {
        Cursor defaultCursor = AppCursors.defaultCursor();
        Cursor interactiveCursor = AppCursors.interactiveCursor();
        if (Objects.equals(defaultCursor, interactiveCursor)) {
            throw new IllegalStateException(description + ": курсоры по умолчанию и интерактивный совпадают");
        }
        if (defaultCursor instanceof ImageCursor defaultImageCursor && interactiveCursor instanceof ImageCursor interactiveImageCursor) {
            Image defaultImage = defaultImageCursor.getImage();
            Image interactiveImage = interactiveImageCursor.getImage();
            if (defaultImage == interactiveImage) {
                throw new IllegalStateException(description + ": изображения курсоров совпадают по ссылке");
            }
            if (!cursorImagesDiffer(defaultImage, interactiveImage)) {
                throw new IllegalStateException(description + ": изображения курсоров визуально не отличаются");
            }
        }
    }

    private static void assertDistinctTextCursorInFx(String description) {
        Cursor defaultCursor = AppCursors.defaultCursor();
        Cursor interactiveCursor = AppCursors.interactiveCursor();
        Cursor textCursor = AppCursors.textCursor();
        if (Objects.equals(defaultCursor, textCursor) || Objects.equals(interactiveCursor, textCursor)) {
            throw new IllegalStateException(description + ": курсор выделения совпадает с другим курсором");
        }
        if (!(textCursor instanceof ImageCursor textImageCursor)) {
            return;
        }
        Image textImage = textImageCursor.getImage();
        if (defaultCursor instanceof ImageCursor defaultImageCursor && !cursorImagesDiffer(
                defaultImageCursor.getImage(),
                textImage
        )) {
            throw new IllegalStateException(description + ": изображение text-курсора совпадает с default");
        }
        if (interactiveCursor instanceof ImageCursor interactiveImageCursor
                && !cursorImagesDiffer(interactiveImageCursor.getImage(), textImage)) {
            throw new IllegalStateException(description + ": изображение text-курсора совпадает с interactive");
        }
    }

    private static boolean cursorImagesDiffer(Image defaultImage, Image interactiveImage) {
        if (defaultImage.getWidth() != interactiveImage.getWidth()
                || defaultImage.getHeight() != interactiveImage.getHeight()) {
            return true;
        }
        PixelReader defaultPixels = defaultImage.getPixelReader();
        PixelReader interactivePixels = interactiveImage.getPixelReader();
        if (defaultPixels == null || interactivePixels == null) {
            return true;
        }
        int width = (int) defaultImage.getWidth();
        int height = (int) defaultImage.getHeight();
        for (int rowIndex = 0; rowIndex < height; rowIndex++) {
            for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                if (defaultPixels.getArgb(columnIndex, rowIndex) != interactivePixels.getArgb(columnIndex, rowIndex)) {
                    return true;
                }
            }
        }
        return false;
    }
}

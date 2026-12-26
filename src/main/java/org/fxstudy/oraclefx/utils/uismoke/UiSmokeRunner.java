package org.fxstudy.oraclefx.utils.uismoke;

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
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Orientation;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ScrollPane.ScrollBarPolicy;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Modality;
import javafx.stage.PopupWindow;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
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
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.MajorPredictionVariant;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.service.audio.OracleBlipRhythm;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryEntry;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.history.ReadingKind;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettings;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettings;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.WindowMode;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.KeySymbol;
import org.fxstudy.oraclefx.ui.internal.SlotRevealState;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.ui.internal.magic.MagicButtonLayout;
import org.fxstudy.oraclefx.ui.internal.magic.MagicButtonOverlay;
import org.fxstudy.oraclefx.utils.LinkOpenerRecorder;
import org.fxstudy.oraclefx.utils.RecordingMusicEngine;
import org.fxstudy.oraclefx.utils.RecordingSoundEffects;
import org.fxstudy.oraclefx.utils.UiSmoke;

/**
 * Легаси-прогон основных интерактивных сценариев интерфейса через harness пакета {@code utils.uismoke}.
 * Сценарии пока остаются в одном классе и будут разнесены по группам отдельным шагом (T-131).
 */
public final class UiSmokeRunner {
    private static final int SCENE_WIDTH = 1400;
    private static final int SCENE_HEIGHT = 800;
    private static final long RANDOM_SEED = 42L;
    private static final long TYPING_FRAME_MILLIS = 8L;
    private static final String QUESTION = "Будет ли успех?";
    private static final String EMPTY_QUESTION_INPUT = "      ";
    private static final int EMPTY_QUESTION_SETTLE_DELAY_MS = 180;
    private static final System.Logger LOGGER = System.getLogger(UiSmoke.class.getName());
    private static final int INITIAL_ANIMATION_DELAY_MS = 250;
    private static final int DEAL_ANIMATION_START_DELAY_MS = 80;
    private static final int DEAL_ANIMATION_STEP_DELAY_MS = 250;
    private static final int RESET_DELAY_MS = 150;
    private static final int CANCEL_STALE_CALLBACK_DELAY_MS = 700;
    private static final double FIT_TOLERANCE_PIXELS = 0.5;
    private static final double LAYOUT_TOLERANCE_PIXELS = 1.0;
    private static final double LABEL_VISIBLE_OPACITY = 0.99;
    private static final int ONE_CARD_COUNT = 1;
    private static final int THREE_CARD_COUNT = 3;
    private static final int FULL_DECK_SIZE = 78;
    private static final int MAJOR_DECK_SIZE = 22;
    private static final double LABEL_OVER_SLOT_TOLERANCE_PIXELS = 80.0;
    private static final double FREE_SPACE_POINT_INSET_PIXELS = 4.0;
    private static final long TYPING_PROGRESS_DELAY_MS = 100L;
    private static final long SKIP_STABILITY_DELAY_MS = 250L;
    private static final long SLOW_TYPING_FRAME_MILLIS = 200L;
    private static final long SLOW_REVEAL_SETTLE_DELAY_MS = 800L;
    private static final long SLOW_SKIP_STABILITY_DELAY_MS = 350L;
    private static final long LANGUAGE_SWITCH_TYPING_FRAME_MILLIS = 150L;
    private static final long ORACLE_SPEECH_TYPING_FRAME_MILLIS = 200L;
    private static final long LANGUAGE_SWITCH_FLIP_SETTLE_DELAY_MS = 700L;
    private static final long LANGUAGE_SWITCH_STABILITY_DELAY_MS = 450L;
    private static final long SHUFFLE_MID_DELAY_MS = 220L;
    private static final long SHUFFLE_CANCEL_SETTLE_DELAY_MS = 1400L;
    private static final long HOVER_SETTLE_DELAY_MS = 240L;
    private static final long PRESS_SETTLE_DELAY_MS = 90L;
    private static final long MAGIC_BOB_DELAY_MS = 320L;
    private static final List<Integer> MAIN_MAGIC_SLOTS = List.of(0, 1, 2, 3, 4, 5, 6);
    private static final List<Integer> COMPLETED_READING_MAGIC_SLOTS = List.of(0, 1, 2, 3, 4, 5, 6, 7, 8);
    private static final List<Integer> THREE_CARD_MAGIC_SLOTS = List.of(0, 1, 2);
    private static final int SETTINGS_TAB_TARGET_COUNT = 4;
    private static final String RESHUFFLE_PROMPT_SEPARATOR = " ";
    private static final String FULL_DECK_ONE_BUTTON_SELECTOR = "#fullDeckOneButton";
    private static final String MAJOR_ARCANA_ONE_BUTTON_SELECTOR = "#majorArcanaOneButton";
    private static final String FULL_DECK_THREE_BUTTON_SELECTOR = "#fullDeckThreeButton";
    private static final String MAJOR_ARCANA_THREE_BUTTON_SELECTOR = "#majorArcanaThreeButton";
    private static final String RESET_DECK_BUTTON_SELECTOR = "#resetDeckButton";
    private static final String APP_MENU_PANEL_ID = "app-menu-panel";
    private static final String MENU_SETTINGS_ITEM_ID = "menu-settings";
    private static final String MENU_HISTORY_ITEM_ID = "menu-history";
    private static final String MENU_EXIT_ITEM_ID = "menu-exit";
    private static final String MENU_SEPARATOR_ID = "menu-separator";
    private static final String LANGUAGE_ITEM_ID_PREFIX = "language-";
    private static final String THEME_ITEM_ID_PREFIX = "theme-";
    private static final String LINK_ITEM_ID_PREFIX = "link-";
    private static final String MUTE_ITEM_ID = "mute-toggle";
    private static final String ORACLE_SPEECH_ITEM_ID = "oracleSpeechToggle";
    private static final String MUSIC_THEME_CAPTION_ID = "musicThemeCaption";
    private static final String MUSIC_VOLUME_SLIDER_ID = "musicVolumeSlider";
    private static final String SFX_VOLUME_SLIDER_ID = "sfxVolumeSlider";
    private static final String MUSIC_VOLUME_CAPTION_ID = "musicVolumeCaption";
    private static final String SFX_VOLUME_CAPTION_ID = "sfxVolumeCaption";
    private static final String MUSIC_VOLUME_VALUE_ID = "musicVolumeValue";
    private static final String SFX_VOLUME_VALUE_ID = "sfxVolumeValue";
    private static final String SETTINGS_WINDOW_TITLE_ID = "settings-window-title";
    private static final String SETTINGS_TABS_ID = "settings-tabs";
    private static final String SETTINGS_EXIT_BUTTON_ID = "settings-exit-button";
    private static final String SETTINGS_CLOSE_BUTTON_ID = "settings-close-button";
    private static final String LANGUAGE_CAPTION_ID = "settings-language-caption";
    private static final String PARTICLES_TOGGLE_ID = "particlesToggle";
    private static final int APP_MENU_ENTRY_COUNT = 7;
    private static final TarotCatalog RUSSIAN_CATALOG = TarotCatalog.standard(InterfaceLanguage.RU);
    private static final TarotCatalog ENGLISH_CATALOG = TarotCatalog.standard(InterfaceLanguage.EN);

    private UiSmokeRunner() {
    }

    public static void main(String[] arguments) throws Exception {
        Path outputDirectory = Path.of(arguments.length > 0 ? arguments[0] : "target/ui-smoke");
        Files.createDirectories(outputDirectory);
        Thread.setDefaultUncaughtExceptionHandler((thread, uncaughtError) -> FxDriver.recordUncaughtError(uncaughtError));
        AtomicReference<Exception> failure = new AtomicReference<>();
        UiSmokeContext context = UiSmokeContext.open(outputDirectory);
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
            context.restoreHistoryFileProperty();
            context.deleteIsolatedHistoryDirectory();
        }
        Platform.exit();
        if (scenarioFailure != null) {
            LOGGER.log(System.Logger.Level.ERROR, "UI smoke failed", scenarioFailure);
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
            Thread
                .currentThread()
                .setUncaughtExceptionHandler((thread, uncaughtError) -> FxDriver.recordUncaughtError(uncaughtError));
            try {
                FXMLLoader loader = new FXMLLoader(UiSmokeRunner.class.getResource(ResourcePaths.FXML_VIEW));
                loader.setControllerFactory(controllerType -> {
                    if (controllerType == TarotController.class) {
                        TarotService tarotService = new TarotService(new Random(RANDOM_SEED));
                        TarotControllerDependencies dependencies = new TarotControllerDependencies(context.languagePreferences(), context.soundPreferences(), context.keyBindingsPreferences(), context.graphicsPreferences(), tarotService, deterministicOracleService(), TYPING_FRAME_MILLIS, context.linkOpenerRecorder(), context.linkOpenerRecorder(), context.soundEffects(), context.musicEngine(), () -> context
                            .exitRequests()
                            .incrementAndGet());
                        return new TarotController(dependencies);
                    }
                    throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
                });
                Parent root = loader.load();
                TarotController controller = loader.getController();
                Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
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
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);
        OracleTextService oracleService = deterministicOracleService();
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        Preferences realPreferences = Preferences.userNodeForPackage(SoundSettingsPreferences.class);
        String realPreferenceBefore = realPreferences.get(InterfaceLanguagePreferences.LANGUAGE_KEY, null);
        String realMusicVolumeBefore = realPreferences.get(SoundSettingsPreferences.MUSIC_VOLUME_KEY, null);
        String realSfxVolumeBefore = realPreferences.get(SoundSettingsPreferences.SFX_VOLUME_KEY, null);
        String realMutedBefore = realPreferences.get(SoundSettingsPreferences.MUTED_KEY, null);
        String realMusicThemeBefore = realPreferences.get(SoundSettingsPreferences.MUSIC_THEME_KEY, null);
        String realParticlesBefore = realPreferences.get(GraphicsSettingsPreferences.PARTICLES_ENABLED_KEY, null);
        List<String> realKeyBindingPreferenceKeys = keyBindingPreferenceKeys();
        List<String> realKeyBindingsBefore = preferenceValues(realPreferences, realKeyBindingPreferenceKeys);

        FxDriver.waitUntil(
                "приветствие в chat",
                () -> oracleText.welcome().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.STARTUP_TIMEOUT_MS
        );
        int welcomeLength = FxDriver.onFxThread(() -> controller.chat.getText().length());
        assertOracleBlipRhythm(soundEffects, welcomeLength, "blip-речь стартового приветствия");
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                "стартовый русский интерфейс"
        );
        assertGlobalCursorPolicy(scene, controller);
        assertSelectedLanguage(controller, InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "язык по умолчанию в изолированном хранилище"
        );
        WritableImage initialFrame = FxDriver.snapshot(scene);
        FxDriver.save(initialFrame, outputDirectory.resolve("01-start-a.png"));
        Thread.sleep(INITIAL_ANIMATION_DELAY_MS);
        WritableImage initialFrameLater = FxDriver.snapshot(scene);
        FxDriver.save(initialFrameLater, outputDirectory.resolve("01-start-b.png"));
        UiSmokeAssert.assertHasContent(initialFrame, "стартовая сцена");
        UiSmokeAssert.assertFramesDiffer(initialFrame, initialFrameLater, "анимация стартовой сцены");

        runSettingsMenuFlow(
                scene,
                controller,
                russian,
                english,
                isolatedLanguagePreferences,
                isolatedSoundPreferences,
                linkOpenerRecorder,
                realPreferenceBefore,
                exitRequests
        );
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

        runSettingsControlsFlow(
                scene,
                controller,
                russian,
                english,
                isolatedLanguagePreferences,
                isolatedKeyBindingsPreferences
        );
        UiSmokeAssert.assertEquals(
                realKeyBindingsBefore,
                preferenceValues(realPreferences, realKeyBindingPreferenceKeys),
                "реальные настройки клавиш не изменены"
        );

        runGraphicsParticlesFlow(scene, controller, russian, english, isolatedGraphicsPreferences, outputDirectory);
        UiSmokeAssert.assertEquals(
                realParticlesBefore,
                realPreferences.get(GraphicsSettingsPreferences.PARTICLES_ENABLED_KEY, null),
                "реальная настройка частиц не изменена"
        );

        runOneCardFlow(
                scene,
                controller,
                russian,
                oracleService,
                outputDirectory,
                isolatedLanguagePreferences,
                realPreferenceBefore,
                soundEffects
        );
        double oneCardHeight = FxDriver.onFxThread(() -> controller.card.getHeight());

        double threeCardHeight =
                runThreeCardFlow(
                        scene,
                        controller,
                        russian,
                        oracleService,
                        outputDirectory,
                        oneCardHeight,
                        soundEffects
        );
        assertCardTextLayout(scene, controller, threeCardHeight);

        runMajorAndQuestionFlow(scene, controller, russian, english, oracleService, outputDirectory, oneCardHeight);
        runNewSpreadCancellationFlow(scene, controller, russian, english, oracleService, outputDirectory, soundEffects);
        runResetFlow(
                scene,
                controller,
                russian,
                english,
                oracleService,
                outputDirectory,
                isolatedLanguagePreferences,
                isolatedSoundPreferences,
                soundEffects
        );
        runTypingSkipFlow(scene, controller, russian, oracleService, outputDirectory, soundEffects);
        runAutoShuffleFlow(scene, controller, russian, oracleService, outputDirectory);
        runShuffleCancellationFlow(
                isolatedLanguagePreferences,
                isolatedSoundPreferences,
                isolatedKeyBindingsPreferences,
                linkOpenerRecorder,
                oracleService,
                outputDirectory
        );
        runChainedSkipFlow(
                isolatedLanguagePreferences,
                isolatedSoundPreferences,
                isolatedKeyBindingsPreferences,
                linkOpenerRecorder,
                oracleService,
                outputDirectory
        );
        runLanguageSwitchDuringTypingFlow(
                isolatedLanguagePreferences,
                isolatedSoundPreferences,
                isolatedKeyBindingsPreferences,
                linkOpenerRecorder,
                outputDirectory
        );
        runMinimumWindowFlow(scene, controller, oracleService, outputDirectory);
        runSettingsWindowClosePreservesReadingFlow(scene, controller);
        runMagicButtonsAndKeyboardFlow(
                scene,
                controller,
                russian,
                oracleService,
                isolatedKeyBindingsPreferences,
                linkOpenerRecorder,
                soundEffects,
                outputDirectory
        );
        runSettingsMagicAndKeyboardFlow(
                scene,
                controller,
                russian,
                english,
                isolatedLanguagePreferences,
                isolatedKeyBindingsPreferences,
                isolatedGraphicsPreferences
        );
        runOracleSpeechToggleFlow(linkOpenerRecorder);
        runStage8IntegrationFlow(outputDirectory);
        LOGGER.log(System.Logger.Level.INFO, "UI smoke OK; кадры сохранены в {0}", outputDirectory.toAbsolutePath());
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
        long blipCount = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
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

    private static long countEvents(RecordingSoundEffects soundEffects, String eventName) {
        return soundEffects.events().stream().filter(eventName::equals).count();
    }

    private static void assertNoOracleBlipsBeforeLatestEvent(
            RecordingSoundEffects soundEffects,
            String markerEventName,
            long expectedBlipCount,
            String description
    ) {
        List<String> events = soundEffects.events();
        int markerIndex = events.lastIndexOf(markerEventName);
        if (markerIndex < 0) {
            throw new IllegalStateException("Не найдено звуковое событие " + markerEventName + ": " + events);
        }
        long blipCountBeforeMarker =
                events
            .subList(0, markerIndex + 1)
            .stream()
            .filter(RecordingSoundEffects.ORACLE_BLIP_EVENT::equals)
            .count();
        UiSmokeAssert.assertEquals(expectedBlipCount, blipCountBeforeMarker, description);
    }

    private static void runSettingsMenuFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            SoundSettingsPreferences isolatedSoundPreferences,
            LinkOpenerRecorder linkOpenerRecorder,
            String realLanguagePreferenceBefore,
            AtomicInteger exitRequests
    ) throws Exception {
        SoundSettings defaults = SoundSettings.defaults();
        UiSmokeAssert.assertEquals(defaults, isolatedSoundPreferences.load(), "звуковые настройки по умолчанию");
        assertSoundControls(controller, defaults, "стартовые настройки звука");
        UiSmokeAssert.assertEquals(
                controller.settingsMenu,
                FxDriver.onFxThread(() -> scene.lookup(".settings-menu")),
                "кнопка меню в верхней панели"
        );
        UiSmokeAssert.assertEquals(
                null,
                FxDriver.onFxThread(() -> scene.lookup(".language-menu")),
                "старое меню языка отсутствует"
        );
        FxDriver.onFxThread(() -> {
            assertAppMenuStructureInFx(controller, russian);
            return null;
        });
        openAppMenu(controller);
        FxDriver.onFxThread(() -> {
            Node menuPanel = controller.appMenu().panel();
            UiSmokeAssert.assertEquals(scene.getRoot(), menuPanel.getParent(), "панель меню находится в главной сцене");
            UiSmokeAssert.assertEquals(true, menuPanel.isVisible(), "панель меню видима после открытия");
            assertNoShowingPopupWindowInFx("открытое меню приложения");
            return null;
        });
        Node settingsMenuItem = FxDriver.onFxThread(() -> appMenuButtonInFx(controller, MENU_SETTINGS_ITEM_ID));
        Node historyMenuItem = FxDriver.onFxThread(() -> appMenuButtonInFx(controller, MENU_HISTORY_ITEM_ID));
        Node exitMenuItem = FxDriver.onFxThread(() -> appMenuButtonInFx(controller, MENU_EXIT_ITEM_ID));
        FxDriver.waitForFocus(scene, settingsMenuItem, "фокус на первом пункте открытого меню");
        FxDriver.fireSceneKey(scene, KeyCode.DOWN, false);
        FxDriver.waitForFocus(scene, historyMenuItem, "стрелка вниз перевела фокус на пункт История");
        FxDriver.fireSceneKey(scene, KeyCode.DOWN, false);
        FxDriver.waitForFocus(scene, exitMenuItem, "вторая стрелка вниз перевела фокус на пункт Выход");
        FxDriver.fireSceneKey(scene, KeyCode.UP, false);
        FxDriver.waitForFocus(scene, historyMenuItem, "стрелка вверх перевела фокус на пункт История");
        FxDriver.fireSceneKey(scene, KeyCode.UP, false);
        FxDriver.waitForFocus(scene, settingsMenuItem, "стрелка вверх вернула фокус на пункт Настройки");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, historyMenuItem, "TAB перевёл фокус на пункт История");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, exitMenuItem, "TAB перевёл фокус на пункт Выход");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(scene, historyMenuItem, "SHIFT+TAB вернул фокус на пункт История");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(scene, settingsMenuItem, "SHIFT+TAB вернул фокус на пункт Настройки");
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "меню закрыто по ESC",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после ESC");
        FxDriver.fireSceneKey(scene, KeyCode.ENTER, false);
        FxDriver.waitUntil(
                "меню открыто клавишей подтверждения",
                () -> FxDriver.onFxThread(() -> controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, settingsMenuItem, "фокус на первом пункте меню после открытия с клавиатуры");
        FxDriver.fireSceneKey(scene, KeyCode.DOWN, false);
        FxDriver.waitForFocus(scene, historyMenuItem, "стрелка вниз в меню работает и после открытия с клавиатуры");
        FxDriver.fireSceneKey(scene, KeyCode.UP, false);
        FxDriver.waitForFocus(scene, settingsMenuItem, "стрелка вверх вернула фокус на первый пункт меню");
        FxDriver.onFxThread(() -> {
            ScrollPane scrollPane = controller.appMenu().scrollPane();
            scrollPane.setMaxHeight(80.0);
            scrollPane.setPrefViewportHeight(80.0);
            scrollPane.setVvalue(0.0);
            return null;
        });
        FxDriver.forceLayout(scene);
        FxDriver.waitUntil(
                "меню стало прокручиваемым для проверки Page Down",
                () -> FxDriver.onFxThread(() -> {
                    ScrollPane scrollPane = controller.appMenu().scrollPane();
                    return scrollPane.getViewportBounds().getHeight() > 0.0
                    && controller.appMenu().content().getBoundsInLocal().getHeight() > scrollPane
                                .getViewportBounds()
                                .getHeight()
                    + 5.0;
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.fireSceneKey(scene, KeyCode.PAGE_DOWN, false);
        Thread.sleep(60);
        double middleScroll = FxDriver.onFxThread(() -> controller.appMenu().scrollPane().getVvalue());
        FxDriver.waitUntil(
                "меню плавно прокрутилось вниз по Page Down",
                () -> FxDriver.onFxThread(() -> controller.appMenu().scrollPane().getVvalue() > 0.35),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        Thread.sleep(160);
        double bottomScroll = FxDriver.onFxThread(() -> controller.appMenu().scrollPane().getVvalue());
        if (middleScroll <= 0.0 || middleScroll >= bottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Down прокрутил меню не плавно: middle=" + middleScroll + ", end=" + bottomScroll
            );
        }
        FxDriver.fireSceneKey(scene, KeyCode.PAGE_UP, false);
        Thread.sleep(60);
        double middleScrollUp = FxDriver.onFxThread(() -> controller.appMenu().scrollPane().getVvalue());
        FxDriver.waitUntil(
                "меню плавно прокрутилось вверх по Page Up",
                () -> FxDriver.onFxThread(() -> controller.appMenu().scrollPane().getVvalue() < 0.05),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        if (middleScrollUp <= 0.0 || middleScrollUp >= bottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Up прокрутил меню не плавно: middle=" + middleScrollUp + ", start=" + bottomScroll
            );
        }
        FxDriver.onFxThread(() -> {
            ScrollPane scrollPane = controller.appMenu().scrollPane();
            scrollPane.setMaxHeight(Region.USE_COMPUTED_SIZE);
            scrollPane.setPrefViewportHeight(Region.USE_COMPUTED_SIZE);
            return null;
        });
        FxDriver.forceLayout(scene);
        FxDriver.waitForFocus(scene, settingsMenuItem, "фокус остался на пункте меню после Page Up/Page Down");
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    scene.getRoot(),
                    FxDriver.createMouseEvent(
                            scene.getRoot(),
                            MouseEvent.MOUSE_PRESSED,
                            FREE_SPACE_POINT_INSET_PIXELS,
                            FREE_SPACE_POINT_INSET_PIXELS,
                            MouseButton.PRIMARY,
                            true
                    )
            );
            return null;
        });
        FxDriver.waitUntil(
                "меню закрыто кликом вне панели",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после клика вне панели");
        openAppMenu(controller);
        FxDriver.waitForFocus(scene, settingsMenuItem, "фокус на пункте Настройки перед ENTER");
        FxDriver.fireSceneKey(scene, KeyCode.ENTER, false);
        FxDriver.waitUntil(
                "окно настроек открыто по ENTER из меню",
                () -> FxDriver.onFxThread(() -> controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitUntil(
                "меню закрыто после выбора пункта Настройки",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            assertSettingsWindowShellInFx(controller, russian);
            return null;
        });

        selectMusicTheme(controller, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        SoundSettings chamberDefaults = new SoundSettings(35, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        UiSmokeAssert.assertEquals(
                chamberDefaults,
                isolatedSoundPreferences.load(),
                "выбранная музыкальная тема сохранена"
        );
        assertSoundControls(controller, chamberDefaults, "смена музыкальной темы");

        setMusicVolume(controller, 72);
        SoundSettings musicChanged = new SoundSettings(72, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        UiSmokeAssert.assertEquals(musicChanged, isolatedSoundPreferences.load(), "громкость музыки сохранена");
        assertSoundControls(controller, musicChanged, "изменение громкости музыки");

        setSfxVolume(controller, 48);
        SoundSettings selected = new SoundSettings(72, 48, false, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        UiSmokeAssert.assertEquals(selected, isolatedSoundPreferences.load(), "громкость эффектов сохранена");
        assertSoundControls(controller, selected, "изменение громкости эффектов");

        toggleMute(controller);
        SoundSettings muted = new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        UiSmokeAssert.assertEquals(muted, isolatedSoundPreferences.load(), "mute сохранён");
        assertSoundControls(controller, muted, "включение mute");

        selectLanguage(controller, InterfaceLanguage.EN);
        assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                "английский в окне настроек"
        );
        assertSelectedLanguage(controller, InterfaceLanguage.EN);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.EN,
                isolatedLanguagePreferences.load(),
                "английский сохранён из окна настроек"
        );
        UiSmokeAssert.assertEquals(muted, isolatedSoundPreferences.load(), "смена языка не изменила настройки звука");
        assertSoundControls(controller, muted, "настройки звука после переключения на английский");
        UiSmokeAssert.assertEquals(
                true,
                FxDriver.onFxThread(() -> controller.settingsWindow().isShowing()),
                "окно настроек осталось открытым после смены языка"
        );
        UiSmokeAssert.assertEquals(
                realLanguagePreferenceBefore,
                Preferences
                    .userNodeForPackage(InterfaceLanguagePreferences.class)
                    .get(InterfaceLanguagePreferences.LANGUAGE_KEY, null),
                "реальные настройки языка не изменены окном настроек"
        );

        selectLanguage(controller, InterfaceLanguage.RU);
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                "русский в окне настроек"
        );
        assertSelectedLanguage(controller, InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "русский сохранён из окна настроек"
        );
        UiSmokeAssert.assertEquals(muted, isolatedSoundPreferences.load(), "возврат языка не изменил настройки звука");
        assertSoundControls(controller, muted, "настройки звука после возврата русского");

        int exitsBeforeSettingsButton = exitRequests.get();
        FxDriver.onFxThread(() -> {
            settingsButtonInFx(controller, SETTINGS_EXIT_BUTTON_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                exitsBeforeSettingsButton + 1,
                exitRequests.get(),
                "кнопка Выход в окне настроек вызывает действие завершения"
        );
        FxDriver.waitUntil(
                "окно настроек закрыто после выхода",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );

        openSettingsWindowViaMenu(controller);
        int exitsBeforeCloseButton = exitRequests.get();
        FxDriver.onFxThread(() -> {
            settingsButtonInFx(controller, SETTINGS_CLOSE_BUTTON_ID).fire();
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек закрыто внутренней кнопкой закрытия",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                exitsBeforeCloseButton,
                exitRequests.get(),
                "внутренняя кнопка закрытия окна настроек не завершает приложение"
        );

        openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    controller.settingsWindow().scene().getRoot(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false)
            );
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек закрыто по ESC",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );

        openLink(controller, ExternalLink.GITHUB);
        openLink(controller, ExternalLink.TELEGRAM);
        openLink(controller, ExternalLink.EMAIL);
        UiSmokeAssert.assertEquals(
                List.of(ExternalLink.GITHUB.url(), ExternalLink.TELEGRAM.url(), ExternalLink.EMAIL.url()),
                linkOpenerRecorder.openedLocations(),
                "opener получил точные URL ссылок"
        );
        UiSmokeAssert.assertEquals(
                List.of(),
                linkOpenerRecorder.fallbackLocations(),
                "успешные ссылки не уходят в fallback"
        );

        linkOpenerRecorder.setShouldFail(true);
        openLink(controller, ExternalLink.TELEGRAM);
        UiSmokeAssert.assertEquals(
                List.of(
                        ExternalLink.GITHUB.url(),
                        ExternalLink.TELEGRAM.url(),
                        ExternalLink.EMAIL.url(),
                        ExternalLink.TELEGRAM.url()
                ),
                linkOpenerRecorder.openedLocations(),
                "сбой opener получил точный URL"
        );
        UiSmokeAssert.assertEquals(
                List.of(ExternalLink.TELEGRAM.url()),
                linkOpenerRecorder.fallbackLocations(),
                "сбой opener передал точный URL в fallback"
        );
        linkOpenerRecorder.setShouldFail(false);

        openAppMenu(controller);
        int exitsBeforeMenuExit = exitRequests.get();
        FxDriver.onFxThread(() -> {
            appMenuButtonInFx(controller, MENU_EXIT_ITEM_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                exitsBeforeMenuExit + 1,
                exitRequests.get(),
                "пункт Выход меню вызывает действие завершения"
        );
        FxDriver.waitUntil(
                "меню закрыто после выхода",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void runSettingsControlsFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            KeyBindingsPreferences isolatedKeyBindingsPreferences
    ) throws Exception {
        KeyBindings defaults = KeyBindings.defaults();
        AtomicInteger keyBindingChanges = new AtomicInteger();
        Consumer<KeyBindings> keyBindingsListener = bindings -> keyBindingChanges.incrementAndGet();
        FxDriver.onFxThread(() -> {
            controller.addKeyBindingsListener(keyBindingsListener);
            return null;
        });
        UiSmokeAssert.assertEquals(
                defaults,
                isolatedKeyBindingsPreferences.load(),
                "раскладка клавиш по умолчанию в изолированном хранилище"
        );
        openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.CONTROLS);
            settingsWindow.scene().getRoot().applyCss();
            settingsWindow.scene().getRoot().layout();
            assertKeyBindingsControlsInFx(controller, russian, defaults, "вкладка Управление по умолчанию");
            return null;
        });

        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    true,
                    controller.settingsWindow().isShowing(),
                    "окно настроек остаётся открытым при захвате"
            );
            UiSmokeAssert.assertEquals(
                    russian.keyBindingCapturePrompt(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_1).getText(),
                    "кнопка захватываемого действия показывает подсказку"
            );
            Label captureStatus = labelInFx(controller, SettingsWindow.CONTROLS_CAPTURE_STATUS_ID);
            UiSmokeAssert.assertEquals(true, captureStatus.isVisible(), "статус захвата видим");
            UiSmokeAssert.assertEquals(russian.keyBindingCapturePrompt(), captureStatus.getText(), "статус захвата");
            UiSmokeAssert.assertEquals(defaults, controller.keyBindings(), "захват ещё не изменил раскладку");
            return null;
        });
        pressSettingsKey(controller, KeyCode.SHIFT);
        pressSettingsKey(controller, KeyCode.UNDEFINED);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    russian.keyBindingCapturePrompt(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_1).getText(),
                    "модификатор и UNDEFINED игнорируются при захвате"
            );
            UiSmokeAssert.assertEquals(defaults, controller.keyBindings(), "игнорируемые клавиши не меняют раскладку");
            return null;
        });
        pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    true,
                    controller.settingsWindow().isShowing(),
                    "ESC отменяет захват, не закрывая окно"
            );
            assertKeyBindingsControlsInFx(controller, russian, defaults, "отмена захвата по ESC");
            UiSmokeAssert.assertEquals(defaults, controller.keyBindings(), "отмена захвата сохранила раскладку");
            return null;
        });
        UiSmokeAssert.assertEquals(defaults, isolatedKeyBindingsPreferences.load(), "отмена захвата ничего не записала");
        UiSmokeAssert.assertEquals(0, keyBindingChanges.get(), "отмена захвата не уведомляет слушателей раскладки");

        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        pressSettingsKey(controller, KeyCode.Q);
        KeyBindings slotOneRebound = defaults.withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        UiSmokeAssert.assertEquals(slotOneRebound, isolatedKeyBindingsPreferences.load(), "свободная клавиша сохранена");
        UiSmokeAssert.assertEquals(1, keyBindingChanges.get(), "назначение клавиши уведомило слушателя");
        FxDriver.onFxThread(() -> {
            assertKeyBindingsControlsInFx(controller, russian, slotOneRebound, "назначение свободной клавиши");
            UiSmokeAssert.assertEquals(slotOneRebound, controller.keyBindings(), "свободная клавиша применена сразу");
            return null;
        });

        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_2);
        pressSettingsKey(controller, KeyCode.TAB);
        FxDriver.onFxThread(() -> {
            assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.TAB,
                    KeyBindingAction.FOCUS_TRAVERSAL,
                    "конфликт с переходом фокуса"
            );
            UiSmokeAssert.assertEquals(
                    true,
                    controller.settingsWindow().isShowing(),
                    "окно настроек открыто при конфликте"
            );
            UiSmokeAssert.assertEquals(slotOneRebound, controller.keyBindings(), "конфликт не изменил раскладку");
            return null;
        });
        pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    true,
                    controller.settingsWindow().isShowing(),
                    "ESC отменяет конфликт, не закрывая окно"
            );
            assertKeyBindingsControlsInFx(controller, russian, slotOneRebound, "ESC отменил конфликт");
            UiSmokeAssert.assertEquals(slotOneRebound, controller.keyBindings(), "отмена конфликта сохранила раскладку");
            return null;
        });

        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_2);
        pressSettingsKey(controller, KeyCode.TAB);
        FxDriver.onFxThread(() -> {
            assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.TAB,
                    KeyBindingAction.FOCUS_TRAVERSAL,
                    "конфликт перед отменой кнопкой"
            );
            settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_CANCEL_ID).fire();
            return null;
        });
        FxDriver.onFxThread(() -> {
            assertKeyBindingsControlsInFx(controller, russian, slotOneRebound, "кнопка Отмена сохранила раскладку");
            UiSmokeAssert.assertEquals(slotOneRebound, controller.keyBindings(), "Отмена не изменила раскладку");
            return null;
        });
        UiSmokeAssert.assertEquals(1, keyBindingChanges.get(), "отмена конфликта не уведомляет слушателей раскладки");

        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_2);
        pressSettingsKey(controller, KeyCode.TAB);
        FxDriver.onFxThread(() -> {
            assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.TAB,
                    KeyBindingAction.FOCUS_TRAVERSAL,
                    "конфликт перед заменой"
            );
            settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_REPLACE_ID).fire();
            return null;
        });
        KeyBindings replaced = slotOneRebound.withReplacedKey(KeyBindingAction.MAGIC_SLOT_2, KeyCode.TAB);
        UiSmokeAssert.assertEquals(replaced, isolatedKeyBindingsPreferences.load(), "замена конфликта сохранена");
        UiSmokeAssert.assertEquals(2, keyBindingChanges.get(), "замена конфликта уведомила слушателя");
        FxDriver.onFxThread(() -> {
            assertKeyBindingsControlsInFx(controller, russian, replaced, "замена конфликта");
            UiSmokeAssert.assertEquals(replaced, controller.keyBindings(), "замена конфликта применена сразу");
            UiSmokeAssert.assertEquals(
                    russian.keyBindingUnassigned(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.FOCUS_TRAVERSAL).getText(),
                    "конфликтующее действие осталось без клавиши"
            );
            return null;
        });

        selectLanguage(controller, InterfaceLanguage.EN);
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            assertKeyBindingsControlsInFx(controller, english, replaced, "английская вкладка Управление");
            UiSmokeAssert.assertEquals(
                    english.keyBindingUnassigned(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.FOCUS_TRAVERSAL).getText(),
                    "английская подпись Не назначено"
            );
            return null;
        });
        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    english.keyBindingCapturePrompt(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_1).getText(),
                    "английская подсказка захвата"
            );
            return null;
        });
        pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(true, controller.settingsWindow().isShowing(), "ESC отменяет английский захват");
            assertKeyBindingsControlsInFx(controller, english, replaced, "английская отмена захвата");
            return null;
        });

        selectLanguage(controller, InterfaceLanguage.RU);
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            assertKeyBindingsControlsInFx(controller, russian, replaced, "русская вкладка Управление после смены языка");
            settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                defaults,
                isolatedKeyBindingsPreferences.load(),
                "сброс раскладки по умолчанию сохранён"
        );
        UiSmokeAssert.assertEquals(3, keyBindingChanges.get(), "сброс раскладки уведомил слушателя");
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    true,
                    controller.settingsWindow().isShowing(),
                    "окно настроек открыто после сброса"
            );
            assertKeyBindingsControlsInFx(controller, russian, defaults, "сброс к раскладке по умолчанию");
            UiSmokeAssert.assertEquals(defaults, controller.keyBindings(), "сброс применён сразу");
            controller.removeKeyBindingsListener(keyBindingsListener);
            return null;
        });
        pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто обычным ESC после сброса раскладки",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "сценарий управления вернул русский язык"
        );
    }

    private static void runGraphicsParticlesFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            GraphicsSettingsPreferences isolatedGraphicsPreferences,
            Path outputDirectory
    ) throws Exception {
        UiSmokeAssert.assertEquals(
                GraphicsSettings.defaults(),
                isolatedGraphicsPreferences.load(),
                "настройки графики по умолчанию в изолированном хранилище"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    GraphicsSettings.defaults(),
                    controller.graphicsSettings(),
                    "графика по умолчанию"
            );
            UiSmokeAssert.assertEquals(
                    true,
                    controller.oracle.isParticlesEnabled(),
                    "частицы Оракула включены по умолчанию"
            );
            UiSmokeAssert.assertEquals(
                    true,
                    controller.tarot.isParticlesEnabled(),
                    "частицы карт включены по умолчанию"
            );
            return null;
        });

        openSettingsWindowViaMenu(controller);
        WritableImage[] disabledFrames = new WritableImage[2];
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.GRAPHICS);
            settingsWindow.scene().getRoot().applyCss();
            settingsWindow.scene().getRoot().layout();
            CheckBox particlesToggle = settingsCheckBoxInFx(controller, PARTICLES_TOGGLE_ID);
            UiSmokeAssert.assertEquals(
                    russian.particlesLabel(),
                    particlesToggle.getText(),
                    "русская подпись тумблера частиц"
            );
            UiSmokeAssert.assertEquals(true, particlesToggle.isSelected(), "тумблер частиц включён по умолчанию");
            disabledFrames[0] = scene.snapshot(null);
            particlesToggle.fire();
            UiSmokeAssert.assertEquals(false, particlesToggle.isSelected(), "тумблер частиц снят");
            disabledFrames[1] = scene.snapshot(null);
            return null;
        });
        FxDriver.save(disabledFrames[0], outputDirectory.resolve("15-particles-enabled.png"));
        FxDriver.save(disabledFrames[1], outputDirectory.resolve("15-particles-disabled.png"));
        UiSmokeAssert.assertHasContent(disabledFrames[0], "сцена с включёнными частицами");
        UiSmokeAssert.assertHasContent(disabledFrames[1], "сцена с выключенными частицами");
        UiSmokeAssert.assertFramesDiffer(disabledFrames[0], disabledFrames[1], "отключение частиц меняет кадр");
        UiSmokeAssert.assertEquals(
                GraphicsSettings.defaults().withParticlesEnabled(false),
                isolatedGraphicsPreferences.load(),
                "выключение частиц сохранено в изолированном хранилище"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    GraphicsSettings.defaults().withParticlesEnabled(false),
                    controller.graphicsSettings(),
                    "выключение частиц применено сразу"
            );
            UiSmokeAssert.assertEquals(false, controller.oracle.isParticlesEnabled(), "частицы Оракула выключены сразу");
            UiSmokeAssert.assertEquals(false, controller.tarot.isParticlesEnabled(), "искры карт выключены сразу");
            UiSmokeAssert.assertEquals(true, controller.settingsWindow().isShowing(), "окно настроек осталось открытым");
            return null;
        });

        selectLanguage(controller, InterfaceLanguage.EN);
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
            CheckBox particlesToggle = settingsCheckBoxInFx(controller, PARTICLES_TOGGLE_ID);
            UiSmokeAssert.assertEquals(english.particlesLabel(), particlesToggle.getText(), "английская подпись частиц");
            UiSmokeAssert.assertEquals(false, particlesToggle.isSelected(), "смена языка не сбросила тумблер частиц");
            return null;
        });
        selectLanguage(controller, InterfaceLanguage.RU);
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
            CheckBox particlesToggle = settingsCheckBoxInFx(controller, PARTICLES_TOGGLE_ID);
            UiSmokeAssert.assertEquals(
                    russian.particlesLabel(),
                    particlesToggle.getText(),
                    "русская подпись частиц после смены языка"
            );
            UiSmokeAssert.assertEquals(false, particlesToggle.isSelected(), "возврат языка не сбросил тумблер частиц");
            return null;
        });

        WritableImage[] restoredFrames = new WritableImage[2];
        FxDriver.onFxThread(() -> {
            CheckBox particlesToggle = settingsCheckBoxInFx(controller, PARTICLES_TOGGLE_ID);
            restoredFrames[0] = scene.snapshot(null);
            particlesToggle.fire();
            UiSmokeAssert.assertEquals(true, particlesToggle.isSelected(), "тумблер частиц включён повторно");
            restoredFrames[1] = scene.snapshot(null);
            return null;
        });
        FxDriver.save(restoredFrames[1], outputDirectory.resolve("15-particles-enabled-again.png"));
        UiSmokeAssert.assertFramesDiffer(restoredFrames[0], restoredFrames[1], "возврат частиц меняет кадр");
        UiSmokeAssert.assertEquals(
                GraphicsSettings.defaults(),
                isolatedGraphicsPreferences.load(),
                "возврат частиц сохранён в изолированном хранилище"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    GraphicsSettings.defaults(),
                    controller.graphicsSettings(),
                    "частицы снова включены"
            );
            UiSmokeAssert.assertEquals(true, controller.oracle.isParticlesEnabled(), "частицы Оракула вернулись");
            UiSmokeAssert.assertEquals(true, controller.tarot.isParticlesEnabled(), "искры карт вернулись");
            return null;
        });

        pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто после сценария частиц",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        restoreDefaultWindowSize(scene);
    }

    private static void startKeyBindingCapture(TarotController controller, KeyBindingAction action) throws Exception {
        FxDriver.onFxThread(() -> {
            controlsKeyButtonInFx(controller, action).fire();
            return null;
        });
    }

    private static void pressSettingsKey(TarotController controller, KeyCode keyCode) throws Exception {
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    controller.settingsWindow().scene().getRoot(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", keyCode, false, false, false, false)
            );
            return null;
        });
    }

    private static void assertConflictOverlayInFx(
            TarotController controller,
            Messages messages,
            KeyCode conflictingKey,
            KeyBindingAction conflictingAction,
            String description
    ) {
        Node overlay = settingsNodeInFx(controller, SettingsWindow.CONTROLS_CONFLICT_OVERLAY_ID);
        UiSmokeAssert.assertEquals(true, overlay.isVisible(), description + ": подтверждение видимо");
        UiSmokeAssert.assertEquals(true, overlay.isManaged(), description + ": подтверждение участвует в раскладке");
        UiSmokeAssert.assertEquals(
                messages.keyBindingConflictTitle(),
                labelInFx(controller, SettingsWindow.CONTROLS_CONFLICT_TITLE_ID).getText(),
                description + ": заголовок"
        );
        UiSmokeAssert.assertEquals(
                messages.keyBindingConflictMessage(
                        KeySymbol.symbolFor(conflictingKey),
                        messages.keyBindingActionLabel(conflictingAction)
                ),
                labelInFx(controller, SettingsWindow.CONTROLS_CONFLICT_MESSAGE_ID).getText(),
                description + ": текст"
        );
        Button replaceButton = settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_REPLACE_ID);
        Button cancelButton = settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_CANCEL_ID);
        UiSmokeAssert.assertEquals(
                true,
                replaceButton.isFocusTraversable(),
                description + ": Заменить доступна с клавиатуры"
        );
        UiSmokeAssert.assertEquals(
                true,
                cancelButton.isFocusTraversable(),
                description + ": Отмена доступна с клавиатуры"
        );
        UiSmokeAssert.assertEquals(
                true,
                replaceButton.isDefaultButton(),
                description + ": Заменить — кнопка по умолчанию"
        );
        UiSmokeAssert.assertEquals(
                messages.keyBindingReplaceLabel(),
                replaceButton.getText(),
                description + ": Заменить"
        );
        UiSmokeAssert.assertEquals(messages.keyBindingCancelLabel(), cancelButton.getText(), description + ": Отмена");
    }

    private static void assertKeyBindingsControlsInFx(
            TarotController controller,
            Messages messages,
            KeyBindings keyBindings,
            String description
    ) {
        UiSmokeAssert.assertEquals(
                14,
                KeyBindingAction.values().length,
                description + ": число переназначаемых действий"
        );
        for (KeyBindingAction action : KeyBindingAction.values()) {
            String actionLabelId = SettingsWindow.CONTROLS_ACTION_LABEL_ID_PREFIX + action.code();
            UiSmokeAssert.assertEquals(
                    messages.keyBindingActionLabel(action),
                    labelInFx(controller, actionLabelId).getText(),
                    description + ": действие " + action.code()
            );
            Button keyButton =
                    settingsButtonInFx(controller, SettingsWindow.CONTROLS_KEY_BUTTON_ID_PREFIX + action.code());
            String expectedKeyText =
                    keyBindings.keyFor(action).map(KeySymbol::symbolFor).orElse(messages.keyBindingUnassigned());
            UiSmokeAssert.assertEquals(expectedKeyText, keyButton.getText(), description
                    + ": клавиша "
                    + action.code());
            UiSmokeAssert.assertEquals(true, keyButton.isFocusTraversable(), description + ": фокус " + action.code());
        }
        UiSmokeAssert.assertEquals(
                messages.keyBindingResetDefaultsLabel(),
                settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).getText(),
                description + ": кнопка сброса по умолчанию"
        );
        Node overlay = settingsNodeInFx(controller, SettingsWindow.CONTROLS_CONFLICT_OVERLAY_ID);
        UiSmokeAssert.assertEquals(false, overlay.isVisible(), description + ": подтверждение конфликта скрыто");
        Node captureStatus = settingsNodeInFx(controller, SettingsWindow.CONTROLS_CAPTURE_STATUS_ID);
        UiSmokeAssert.assertEquals(false, captureStatus.isVisible(), description + ": статус захвата скрыт");
        UiSmokeAssert.assertEquals(false, captureStatus.isManaged(), description
                + ": статус захвата не занимает место");
    }

    private static Button controlsKeyButtonInFx(TarotController controller, KeyBindingAction action) {
        return settingsButtonInFx(controller, SettingsWindow.CONTROLS_KEY_BUTTON_ID_PREFIX + action.code());
    }

    private static List<String> keyBindingPreferenceKeys() {
        List<String> keys = new ArrayList<>();
        for (KeyBindingAction action : KeyBindingAction.values()) {
            keys.add(KeyBindingsPreferences.preferenceKey(action));
        }
        return keys;
    }

    private static List<String> preferenceValues(Preferences preferences, List<String> keys) {
        List<String> values = new ArrayList<>();
        for (String key : keys) {
            values.add(preferences.get(key, null));
        }
        return values;
    }

    private static void assertAppMenuStructureInFx(TarotController controller, Messages messages) {
        UiSmokeAssert.assertEquals(messages.menuButtonLabel(), controller.settingsMenu.getText(), "подпись кнопки меню");
        if (!controller.settingsMenu.getItems().isEmpty()) {
            throw new IllegalStateException("У MenuButton остались стандартные пункты popup-меню");
        }
        VBox menuPanel = controller.appMenu().panel();
        UiSmokeAssert.assertEquals(APP_MENU_PANEL_ID, menuPanel.getId(), "идентификатор панели меню");
        UiSmokeAssert.assertEquals(
                1,
                menuPanel.getChildrenUnmodifiable().size(),
                "панель меню содержит прокручиваемую область"
        );
        if (!(menuPanel.getChildrenUnmodifiable().get(0) instanceof ScrollPane scrollPane)) {
            throw new IllegalStateException("Панель меню должна содержать ScrollPane");
        }
        UiSmokeAssert.assertEquals(
                ScrollPane.ScrollBarPolicy.NEVER,
                scrollPane.getHbarPolicy(),
                "горизонтальная полоса меню скрыта"
        );
        UiSmokeAssert.assertEquals(
                ScrollPane.ScrollBarPolicy.NEVER,
                scrollPane.getVbarPolicy(),
                "вертикальная полоса меню скрыта"
        );
        VBox menuContent = controller.appMenu().content();
        int entryCount = menuContent.getChildrenUnmodifiable().size();
        UiSmokeAssert.assertEquals(APP_MENU_ENTRY_COUNT, entryCount, "состав панели меню");
        Node settingsEntry = menuContent.getChildrenUnmodifiable().get(0);
        assertMenuItemInFx(settingsEntry, MENU_SETTINGS_ITEM_ID, messages.menuSettingsLabel(), "Настройки");
        Node historyEntry = menuContent.getChildrenUnmodifiable().get(1);
        assertMenuItemInFx(historyEntry, MENU_HISTORY_ITEM_ID, messages.menuHistoryLabel(), "История");
        Node exitEntry = menuContent.getChildrenUnmodifiable().get(2);
        assertMenuItemInFx(exitEntry, MENU_EXIT_ITEM_ID, messages.exitLabel(), "Выход");
        Node separatorEntry = menuContent.getChildrenUnmodifiable().get(3);
        if (!(separatorEntry instanceof Separator separator) || !MENU_SEPARATOR_ID.equals(separator.getId())) {
            throw new IllegalStateException("Четвёртый элемент меню должен быть разделителем #" + MENU_SEPARATOR_ID);
        }
        ExternalLink[] links = ExternalLink.values();
        for (int linkIndex = 0; linkIndex < links.length; linkIndex++) {
            ExternalLink link = links[linkIndex];
            Node linkEntry = menuContent.getChildrenUnmodifiable().get(4 + linkIndex);
            assertMenuItemInFx(linkEntry, LINK_ITEM_ID_PREFIX + link.code(), messages.linkLabel(link), link.code());
        }
    }

    private static void assertMenuItemInFx(Node entry, String expectedId, String expectedText, String description) {
        if (!(entry instanceof Button button)) {
            throw new IllegalStateException("Пункт меню " + description + " должен быть кнопкой");
        }
        UiSmokeAssert.assertEquals(expectedId, button.getId(), "идентификатор пункта меню " + description);
        UiSmokeAssert.assertEquals(expectedText, button.getText(), "подпись пункта меню " + description);
    }

    private static void assertSettingsWindowShellInFx(TarotController controller, Messages messages) {
        SettingsWindow settingsWindow = controller.settingsWindow();
        FxDriver.forceSettingsLayoutInFx(settingsWindow);
        Stage settingsStage = settingsWindow.stage();
        UiSmokeAssert.assertEquals(Modality.WINDOW_MODAL, settingsStage.getModality(), "модальность окна настроек");
        UiSmokeAssert.assertEquals(
                StageStyle.TRANSPARENT,
                settingsStage.getStyle(),
                "окно настроек без системной обёртки Windows"
        );
        UiSmokeAssert.assertEquals(
                controller.settingsMenu.getScene().getWindow(),
                settingsStage.getOwner(),
                "владелец окна настроек — главное окно"
        );
        UiSmokeAssert.assertEquals(messages.settingsWindowTitle(), settingsStage.getTitle(), "заголовок окна настроек");
        if (settingsStage.getWidth() < 680.0 - LAYOUT_TOLERANCE_PIXELS
                || settingsStage.getHeight() < 680.0 - LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    "Окно настроек меньше ожидаемого размера 680x680: " + settingsStage.getWidth() + "x" + settingsStage.getHeight()
            );
        }
        UiSmokeAssert.assertEquals(
                messages.settingsWindowTitle(),
                labelInFx(controller, SETTINGS_WINDOW_TITLE_ID).getText(),
                "заголовок внутри окна настроек"
        );
        Button closeButton = settingsButtonInFx(controller, SETTINGS_CLOSE_BUTTON_ID);
        UiSmokeAssert.assertEquals(
                "",
                closeButton.getText(),
                "кнопка закрытия окна настроек использует векторную иконку"
        );
        Node closeIcon = closeButton.getGraphic();
        if (!(closeIcon instanceof SVGPath)) {
            throw new IllegalStateException("Кнопка закрытия должна иметь SVG-иконку крестика");
        }
        Bounds closeButtonBounds = boundsInScene(closeButton);
        Bounds closeIconBounds = boundsInScene(closeIcon);
        double closeButtonCenterX = closeButtonBounds.getMinX() + closeButtonBounds.getWidth() * 0.5;
        double closeButtonCenterY = closeButtonBounds.getMinY() + closeButtonBounds.getHeight() * 0.5;
        double closeIconCenterX = closeIconBounds.getMinX() + closeIconBounds.getWidth() * 0.5;
        double closeIconCenterY = closeIconBounds.getMinY() + closeIconBounds.getHeight() * 0.5;
        if (Math.abs(closeButtonCenterX - closeIconCenterX) > 0.5
                || Math.abs(closeButtonCenterY - closeIconCenterY) > 0.5) {
            throw new IllegalStateException(
                    "Крестик закрытия не отцентрирован относительно круглой кнопки: button="
                    + closeButtonBounds
                    + ", icon="
                    + closeIconBounds
            );
        }
        UiSmokeAssert.assertEquals(
                messages.settingsCloseLabel(),
                closeButton.getAccessibleText(),
                "доступная подпись кнопки закрытия окна настроек"
        );
        Button exitButton = settingsButtonInFx(controller, SETTINGS_EXIT_BUTTON_ID);
        UiSmokeAssert.assertEquals(
                Double.MAX_VALUE,
                exitButton.getMaxWidth(),
                "кнопка Выход растянута на всю ширину окна"
        );
        if (exitButton.getWidth() <= 0.0) {
            throw new IllegalStateException("Кнопка Выход ещё не разложена для проверки ширины");
        }
        Node footer = exitButton.getParent();
        if (footer == null || exitButton.getWidth() < footer.getLayoutBounds().getWidth() - LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException("Кнопка Выход не занимает всю ширину футера окна настроек");
        }
        Node controlButtonsTab = settingsWindow.scene().getRoot().lookup(".control-buttons-tab");
        if (controlButtonsTab != null && controlButtonsTab.getOpacity() > 0.0) {
            throw new IllegalStateException("Стрелка overflow-меню вкладок должна быть скрыта");
        }
        for (SettingsTab tab : SettingsTab.values()) {
            Node tabHeader = settingsWindow.tabHeader(tab);
            if (tabHeader == null || !tabHeader.isVisible()) {
                throw new IllegalStateException("Заголовок вкладки настроек не виден: " + tab);
            }
            Bounds tabHeaderBounds = boundsInScene(tabHeader);
            Bounds tabPaneBounds = boundsInScene(settingsWindow.tabPane());
            if (tabHeaderBounds.getMinX() < tabPaneBounds.getMinX() - LAYOUT_TOLERANCE_PIXELS
                    || tabHeaderBounds.getMaxX() > tabPaneBounds.getMaxX() + LAYOUT_TOLERANCE_PIXELS) {
                throw new IllegalStateException("Заголовок вкладки настроек обрезан: " + tab);
            }
        }
        Node tabHeaderArea = settingsWindow.scene().getRoot().lookup(".tab-header-area");
        Node tabContentArea = settingsWindow.scene().getRoot().lookup(".tab-content-area");
        if (tabHeaderArea != null && tabContentArea != null) {
            double gap = boundsInScene(tabContentArea).getMinY() - boundsInScene(tabHeaderArea).getMaxY();
            if (gap > 1.5) {
                throw new IllegalStateException("Между вкладками и панелью контента остался зазор: " + gap + "px");
            }
        }
        TabPane tabPane = settingsWindow.tabPane();
        UiSmokeAssert.assertEquals(SETTINGS_TABS_ID, tabPane.getId(), "идентификатор вкладок настроек");
        List<String> tabTexts = new ArrayList<>();
        for (Tab tab : tabPane.getTabs()) {
            tabTexts.add(tab.getText());
        }
        UiSmokeAssert.assertEquals(
                List.of(
                        messages.settingsSoundTabLabel(),
                        messages.settingsGraphicsTabLabel(),
                        messages.settingsControlsTabLabel(),
                        messages.settingsApplicationTabLabel()
                ),
                tabTexts,
                "вкладки окна настроек слева направо"
        );
        UiSmokeAssert.assertEquals(
                0,
                tabPane.getSelectionModel().getSelectedIndex(),
                "вкладка Звук открыта по умолчанию"
        );
        if (settingsWindow.soundTabContent().lookup("#" + MUSIC_VOLUME_SLIDER_ID) == null
                || settingsWindow.soundTabContent().lookup("#" + SFX_VOLUME_SLIDER_ID) == null
                || settingsWindow.soundTabContent().lookup("#" + MUTE_ITEM_ID) == null
                || settingsWindow.soundTabContent().lookup("#" + ORACLE_SPEECH_ITEM_ID) == null
                || settingsWindow.soundTabContent().lookup("#" + MUSIC_THEME_CAPTION_ID) == null) {
            throw new IllegalStateException("Во вкладке Звук отсутствуют обязательные элементы звука");
        }
        if (settingsWindow.graphicsTabContent().lookup("#" + PARTICLES_TOGGLE_ID) == null
                || settingsWindow.graphicsTabContent().lookup("#" + SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID) == null
                || settingsWindow.graphicsTabContent().lookup("#" + SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID) == null
                || settingsWindow.graphicsTabContent().lookup("#" + SettingsWindow.MAGIC_BUTTONS_SIZE_CAPTION_ID) == null
                || settingsWindow.graphicsTabContent().lookup("#" + SettingsWindow.MAGIC_BUTTONS_SIZE_VALUE_ID) == null) {
            throw new IllegalStateException("Во вкладке Графика отсутствуют элементы частиц или магических кнопок");
        }
        List<String> graphicsElementIds = List.of(
                SettingsWindow.ANIMATIONS_SECTION_CAPTION_ID,
                SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID,
                SettingsWindow.ORACLE_ANIMATIONS_TOGGLE_ID,
                SettingsWindow.MAGIC_BUTTON_FLOAT_TOGGLE_ID,
                SettingsWindow.SMOOTH_SCROLL_TOGGLE_ID,
                SettingsWindow.ORACLE_SECTION_CAPTION_ID,
                SettingsWindow.ORACLE_VARIANT_FAST_ID,
                SettingsWindow.ORACLE_VARIANT_DETAILED_ID,
                SettingsWindow.MAGIC_BUTTONS_SECTION_CAPTION_ID,
                SettingsWindow.WINDOW_SECTION_CAPTION_ID,
                SettingsWindow.WINDOW_MODE_MAXIMIZED_ID,
                SettingsWindow.WINDOW_MODE_1280X720_ID,
                SettingsWindow.WINDOW_MODE_1600X900_ID,
                SettingsWindow.WINDOW_MODE_1920X1080_ID,
                SettingsWindow.WINDOW_MODE_FULLSCREEN_ID
        );
        for (String elementId : graphicsElementIds) {
            settingsNodeInFx(controller, elementId);
        }
        assertGraphicsSectionOrderInFx(controller);
        assertSettingsTabScrollPaneInFx(
                settingsWindow.tabScrollPane(SettingsTab.SOUND),
                settingsWindow.soundTabContent(),
                "Звук"
        );
        assertSettingsTabScrollPaneInFx(
                settingsWindow.tabScrollPane(SettingsTab.GRAPHICS),
                settingsWindow.graphicsTabContent(),
                "Графика"
        );
        assertSettingsTabScrollPaneInFx(
                settingsWindow.tabScrollPane(SettingsTab.APPLICATION),
                settingsWindow.applicationTabContent(),
                "Приложение"
        );
        UiSmokeAssert.assertEquals(
                null,
                settingsWindow.tabScrollPane(SettingsTab.CONTROLS),
                "вкладка Управление сохраняет собственный список прокрутки"
        );
        if (settingsWindow.controlsTabContent().lookup("#" + SettingsWindow.CONTROLS_PANEL_ID) == null
                || settingsWindow.controlsTabContent().lookup("#" + SettingsWindow.CONTROLS_ACTION_LIST_ID) == null
                || settingsWindow.controlsTabContent().lookup("#" + SettingsWindow.CONTROLS_RESET_BUTTON_ID) == null) {
            throw new IllegalStateException("Во вкладке Управление отсутствуют элементы раскладки клавиш");
        }
        for (KeyBindingAction action : KeyBindingAction.values()) {
            if (settingsWindow
                .controlsTabContent()
                .lookup("#" + SettingsWindow.CONTROLS_ACTION_LABEL_ID_PREFIX + action.code()) == null
                    || settingsWindow
                .controlsTabContent()
                .lookup("#" + SettingsWindow.CONTROLS_KEY_BUTTON_ID_PREFIX + action.code()) == null) {
                throw new IllegalStateException("Во вкладке Управление отсутствует действие " + action);
            }
        }
        if (settingsWindow.applicationTabContent().lookup("#" + LANGUAGE_CAPTION_ID) == null
                || settingsWindow.applicationTabContent().lookup("#" + LANGUAGE_ITEM_ID_PREFIX + "ru") == null
                || settingsWindow.applicationTabContent().lookup("#" + LANGUAGE_ITEM_ID_PREFIX + "en") == null) {
            throw new IllegalStateException("Во вкладке Приложение отсутствует выбор языка");
        }
        for (String elementId :
                List.of(
                        SettingsWindow.TYPING_SPEED_CAPTION_ID,
                        SettingsWindow.TYPING_SPEED_SLIDER_ID,
                        SettingsWindow.TYPING_SPEED_VALUE_ID,
                        SettingsWindow.CLEAR_HISTORY_BUTTON_ID,
                        SettingsWindow.CLEAR_HISTORY_CONFIRM_OVERLAY_ID,
                        SettingsWindow.CLEAR_HISTORY_CONFIRM_TITLE_ID,
                        SettingsWindow.CLEAR_HISTORY_CONFIRM_MESSAGE_ID,
                        SettingsWindow.CLEAR_HISTORY_CONFIRM_BUTTON_ID,
                        SettingsWindow.CLEAR_HISTORY_CANCEL_BUTTON_ID
        )) {
            settingsNodeInFx(controller, elementId);
        }
        UiSmokeAssert.assertEquals(
                controller.settingsMenu.getScene().getStylesheets(),
                settingsWindow.scene().getStylesheets(),
                "окно настроек использует стили главного окна"
        );
        assertSettingsWindowLabelsInFx(controller, messages, "оболочка окна настроек");
    }

    private static void assertSettingsWindowLabelsInFx(
            TarotController controller,
            Messages messages,
            String description
    ) {
        SettingsWindow settingsWindow = controller.settingsWindow();
        UiSmokeAssert.assertEquals(
                messages.settingsWindowTitle(),
                settingsWindow.stage().getTitle(),
                description + ": заголовок"
        );
        UiSmokeAssert.assertEquals(
                messages.settingsWindowTitle(),
                labelInFx(controller, SETTINGS_WINDOW_TITLE_ID).getText(),
                description + ": заголовок окна"
        );
        List<String> tabTexts = new ArrayList<>();
        for (Tab tab : settingsWindow.tabPane().getTabs()) {
            tabTexts.add(tab.getText());
        }
        UiSmokeAssert.assertEquals(
                List.of(
                        messages.settingsSoundTabLabel(),
                        messages.settingsGraphicsTabLabel(),
                        messages.settingsControlsTabLabel(),
                        messages.settingsApplicationTabLabel()
                ),
                tabTexts,
                description + ": вкладки окна настроек"
        );
        UiSmokeAssert.assertEquals(
                messages.musicThemeLabel(),
                labelInFx(controller, MUSIC_THEME_CAPTION_ID).getText(),
                description + ": подпись музыкальной темы"
        );
        UiSmokeAssert.assertEquals(
                messages.musicVolumeLabel(),
                labelInFx(controller, MUSIC_VOLUME_CAPTION_ID).getText(),
                description + ": подпись громкости музыки"
        );
        UiSmokeAssert.assertEquals(
                messages.sfxVolumeLabel(),
                labelInFx(controller, SFX_VOLUME_CAPTION_ID).getText(),
                description + ": подпись громкости эффектов"
        );
        UiSmokeAssert.assertEquals(
                messages.muteLabel(),
                settingsCheckBoxInFx(controller, MUTE_ITEM_ID).getText(),
                description + ": подпись mute"
        );
        UiSmokeAssert.assertEquals(
                messages.oracleSpeechLabel(),
                settingsCheckBoxInFx(controller, ORACLE_SPEECH_ITEM_ID).getText(),
                description + ": подпись речи Оракула"
        );
        UiSmokeAssert.assertEquals(
                messages.languageLabel(),
                labelInFx(controller, LANGUAGE_CAPTION_ID).getText(),
                description + ": подпись выбора языка"
        );
        UiSmokeAssert.assertEquals(
                messages.particlesLabel(),
                settingsCheckBoxInFx(controller, PARTICLES_TOGGLE_ID).getText(),
                description + ": подпись тумблера частиц"
        );
        UiSmokeAssert.assertEquals(
                messages.magicButtonsLabel(),
                settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID).getText(),
                description + ": подпись магических кнопок"
        );
        UiSmokeAssert.assertEquals(
                messages.magicButtonsSizeLabel(),
                labelInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_CAPTION_ID).getText(),
                description + ": подпись размера магических кнопок"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.section.animations"),
                labelInFx(controller, SettingsWindow.ANIMATIONS_SECTION_CAPTION_ID).getText(),
                description + ": заголовок раздела анимаций"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.cardAnimations"),
                settingsCheckBoxInFx(controller, SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID).getText(),
                description + ": подпись анимаций карт"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.oracleAnimations"),
                settingsCheckBoxInFx(controller, SettingsWindow.ORACLE_ANIMATIONS_TOGGLE_ID).getText(),
                description + ": подпись анимации Оракула"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.magicButtonFloat"),
                settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTON_FLOAT_TOGGLE_ID).getText(),
                description + ": подпись левитации магических кнопок"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.smoothScroll"),
                settingsCheckBoxInFx(controller, SettingsWindow.SMOOTH_SCROLL_TOGGLE_ID).getText(),
                description + ": подпись плавной прокрутки"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.oracleVariant.fast"),
                settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_FAST_ID).getText(),
                description + ": вариант Оракула Быстрая"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.oracleVariant.detailed"),
                settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_DETAILED_ID).getText(),
                description + ": вариант Оракула Детальная"
        );
        for (WindowMode windowMode : WindowMode.values()) {
            String radioId = switch (windowMode) {
                case MAXIMIZED -> SettingsWindow.WINDOW_MODE_MAXIMIZED_ID;
                case WINDOW_1280x720 -> SettingsWindow.WINDOW_MODE_1280X720_ID;
                case WINDOW_1600x900 -> SettingsWindow.WINDOW_MODE_1600X900_ID;
                case WINDOW_1920x1080 -> SettingsWindow.WINDOW_MODE_1920X1080_ID;
                case FULLSCREEN -> SettingsWindow.WINDOW_MODE_FULLSCREEN_ID;
            };
            UiSmokeAssert.assertEquals(
                    messages.windowModeLabel(windowMode),
                    settingsRadioButtonInFx(controller, radioId).getText(),
                    description + ": режим окна " + windowMode
            );
        }
        UiSmokeAssert.assertEquals(
                messages.typingSpeedLabel(),
                labelInFx(controller, SettingsWindow.TYPING_SPEED_CAPTION_ID).getText(),
                description + ": подпись скорости печати"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryLabel(),
                settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_BUTTON_ID).getText(),
                description + ": кнопка очистки истории"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmTitle(),
                labelInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_TITLE_ID).getText(),
                description + ": заголовок подтверждения очистки истории"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmMessage(),
                labelInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_MESSAGE_ID).getText(),
                description + ": текст подтверждения очистки истории"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmAcceptLabel(),
                settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_BUTTON_ID).getText(),
                description + ": кнопка подтверждения очистки истории"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmCancelLabel(),
                settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CANCEL_BUTTON_ID).getText(),
                description + ": кнопка отмены очистки истории"
        );
        assertKeyBindingsControlsInFx(
                controller,
                messages,
                controller.keyBindings(),
                description + ": вкладка Управление"
        );
        UiSmokeAssert.assertEquals(
                messages.exitLabel(),
                settingsButtonInFx(controller, SETTINGS_EXIT_BUTTON_ID).getText(),
                description + ": кнопка Выход"
        );
        for (MusicTheme musicTheme : MusicTheme.values()) {
            UiSmokeAssert.assertEquals(
                    messages.musicThemeName(musicTheme),
                    settingsRadioButtonInFx(controller, THEME_ITEM_ID_PREFIX + musicTheme.code()).getText(),
                    description + ": музыкальная тема " + musicTheme
            );
        }
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            UiSmokeAssert.assertEquals(
                    language.nativeName(),
                    settingsRadioButtonInFx(controller, LANGUAGE_ITEM_ID_PREFIX + language.code()).getText(),
                    description + ": язык " + language
            );
        }
    }

    private static void openAppMenu(TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            if (!controller.appMenu().isOpen()) {
                clickMenuTriggerInFx(controller);
            }
            return null;
        });
        FxDriver.waitUntil(
                "открытое меню приложения",
                () -> FxDriver.onFxThread(() -> controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void clickMenuTriggerInFx(TarotController controller) {
        Node trigger = controller.settingsMenu;
        double centerX = trigger.getLayoutBounds().getWidth() * 0.5;
        double centerY = trigger.getLayoutBounds().getHeight() * 0.5;
        Event.fireEvent(
                trigger,
                FxDriver.createMouseEvent(
                        trigger,
                        MouseEvent.MOUSE_PRESSED,
                        centerX,
                        centerY,
                        MouseButton.PRIMARY,
                        false
                )
        );
        Event.fireEvent(
                trigger,
                FxDriver.createMouseEvent(
                        trigger,
                        MouseEvent.MOUSE_RELEASED,
                        centerX,
                        centerY,
                        MouseButton.PRIMARY,
                        false
                )
        );
        Event.fireEvent(trigger, FxDriver.createMouseClick(trigger, centerX, centerY));
    }

    private static void openSettingsWindowFromOpenMenu(TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            if (!controller.appMenu().isOpen()) {
                clickMenuTriggerInFx(controller);
            }
            return null;
        });
        FxDriver.onFxThread(() -> {
            appMenuButtonInFx(controller, MENU_SETTINGS_ITEM_ID).fire();
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек открыто",
                () -> FxDriver.onFxThread(() -> controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void openSettingsWindowViaMenu(TarotController controller) throws Exception {
        openAppMenu(controller);
        openSettingsWindowFromOpenMenu(controller);
    }

    private static void assertNoShowingPopupWindowInFx(String description) {
        for (Window window : Window.getWindows()) {
            if (window instanceof PopupWindow popupWindow && popupWindow.isShowing()) {
                throw new IllegalStateException(description + ": открыт отдельный popup-window " + popupWindow);
            }
        }
    }

    private static void runOneCardFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            OracleTextService oracleService,
            Path outputDirectory,
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            String realPreferenceBefore,
            RecordingSoundEffects soundEffects
    ) throws Exception {
        Messages english = new Messages(InterfaceLanguage.EN);
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        FxDriver.onFxThread(() -> {
            findButton(scene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        FxDriver.waitUntil(
                "раздача одной карты обложкой вверх",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.DEALING,
                FxDriver.STARTUP_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                "счётчик до вытягивания карты"
        );
        Node oneCardCanvasNode = FxDriver.canvasNode(scene);
        Point2D dealingSlotCenter = FxDriver.onFxThread(() -> controller.tarot.slotCenter(0));
        FxDriver.movePointerTo(scene, dealingSlotCenter.getX(), dealingSlotCenter.getY());
        assertDefaultMagicCursor(oneCardCanvasNode, "курсор во время раздачи");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover во время раздачи отсутствует"
        );
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::pressedSlotIndex),
                "нажатие во время раздачи отсутствует"
        );
        FxDriver.movePointerTo(scene, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS);
        FxDriver.fireSlotClick(scene, controller, 0);
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                "клик во время раздачи игнорируется"
        );
        Thread.sleep(DEAL_ANIMATION_START_DELAY_MS);
        WritableImage firstDealFrame = FxDriver.snapshot(scene);
        FxDriver.save(firstDealFrame, outputDirectory.resolve("02-deal-start.png"));
        Thread.sleep(DEAL_ANIMATION_STEP_DELAY_MS);
        WritableImage secondDealFrame = FxDriver.snapshot(scene);
        FxDriver.save(secondDealFrame, outputDirectory.resolve("02-deal-mid.png"));
        UiSmokeAssert.assertFramesDiffer(firstDealFrame, secondDealFrame, "анимация раздачи обложкой");
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "общий призыв вытянуть карту",
                () -> oracleText.drawPrompt().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.card.getText()),
                "область карт пуста до клика"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание пусто до клика"
        );
        UiSmokeAssert.assertEquals(0, positionLabels(scene).size(), "для одной карты нет подписей позиций");
        WritableImage oneCardFaceDown = FxDriver.snapshot(scene);
        FxDriver.save(oneCardFaceDown, outputDirectory.resolve("03-one-card-face-down.png"));
        UiSmokeAssert.assertHasContent(oneCardFaceDown, "одна карта обложкой вверх");
        Point2D coveredSlotCenter = FxDriver.onFxThread(() -> controller.tarot.slotCenter(0));
        FxDriver.movePointerTo(scene, coveredSlotCenter.getX(), coveredSlotCenter.getY());
        UiSmokeAssert.assertEquals(
                0,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover по интерактивной обложке"
        );
        assertInteractiveCursor(oneCardCanvasNode, "над интерактивной обложкой");
        Thread.sleep(HOVER_SETTLE_DELAY_MS);
        WritableImage hoverFrame = FxDriver.snapshot(scene);
        FxDriver.save(hoverFrame, outputDirectory.resolve("03a-one-card-hover.png"));
        UiSmokeAssert.assertHasContent(hoverFrame, "наведение на обложку");
        FxDriver.fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_PRESSED,
                coveredSlotCenter.getX(),
                coveredSlotCenter.getY(),
                MouseButton.SECONDARY,
                false
        );
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::pressedSlotIndex),
                "вторичная кнопка не нажимает карту"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.AWAITING_CHOICE,
                FxDriver.onFxThread(controller.tarot::phase),
                "вторичная кнопка не меняет фазу"
        );
        FxDriver.fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_RELEASED,
                coveredSlotCenter.getX(),
                coveredSlotCenter.getY(),
                MouseButton.SECONDARY,
                false
        );
        FxDriver.fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_PRESSED,
                coveredSlotCenter.getX(),
                coveredSlotCenter.getY(),
                MouseButton.PRIMARY,
                true
        );
        UiSmokeAssert.assertEquals(
                0,
                FxDriver.onFxThread(controller.tarot::pressedSlotIndex),
                "основная кнопка нажала обложку"
        );
        UiSmokeAssert.assertEquals(
                0,
                FxDriver.onFxThread(() -> controller.tarot.hitTest(coveredSlotCenter.getX(), coveredSlotCenter.getY())),
                "нажатая сжатая карта остаётся целью hit-testing"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.AWAITING_CHOICE,
                FxDriver.onFxThread(controller.tarot::phase),
                "нажатие не запускает переворот"
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                "нажатие не вытягивает карту"
        );
        Thread.sleep(PRESS_SETTLE_DELAY_MS);
        WritableImage pressFrame = FxDriver.snapshot(scene);
        FxDriver.save(pressFrame, outputDirectory.resolve("03b-one-card-press.png"));
        UiSmokeAssert.assertHasContent(pressFrame, "нажатие на обложку");
        UiSmokeAssert.assertFramesDiffer(hoverFrame, pressFrame, "визуальный отклик нажатия на обложку");
        FxDriver.fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_RELEASED,
                coveredSlotCenter.getX(),
                coveredSlotCenter.getY(),
                MouseButton.PRIMARY,
                false
        );
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::pressedSlotIndex),
                "отпускание сняло отклик нажатия"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.AWAITING_CHOICE,
                FxDriver.onFxThread(controller.tarot::phase),
                "отпускание без клика не переворачивает карту"
        );
        FxDriver.movePointerTo(scene, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS);
        assertDefaultMagicCursor(oneCardCanvasNode, "курсор над пустым местом");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover снят при уходе с карты"
        );
        Thread.sleep(HOVER_SETTLE_DELAY_MS);
        WritableImage hoverExitFrame = FxDriver.snapshot(scene);
        FxDriver.save(hoverExitFrame, outputDirectory.resolve("03c-one-card-hover-exit.png"));
        UiSmokeAssert.assertHasContent(hoverExitFrame, "снятие наведения с обложки");
        FxDriver.movePointerTo(scene, coveredSlotCenter.getX(), coveredSlotCenter.getY());
        assertInteractiveCursor(oneCardCanvasNode, "возврат курсора на обложку");
        FxDriver.fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_EXITED,
                FREE_SPACE_POINT_INSET_PIXELS,
                FREE_SPACE_POINT_INSET_PIXELS,
                MouseButton.NONE,
                false
        );
        assertDefaultMagicCursor(oneCardCanvasNode, "курсор после выхода мыши из сцены карт");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover снят при выходе мыши"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.AWAITING_CHOICE,
                FxDriver.onFxThread(controller.tarot::phase),
                "проверки наведения не изменили фазу"
        );

        FxDriver.fireSlotClick(scene, controller, 0);
        long blipsBeforeCardName = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
        long predictionRevealsBeforeCardName = countEvents(soundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT);
        assertDefaultMagicCursor(oneCardCanvasNode, "курсор во время переворота");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover снят во время переворота"
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "счётчик уменьшился на 1 после клика"
        );
        FxDriver.waitUntil(
                "переворот выбранной карты",
                () -> FxDriver.onFxThread(() -> controller.tarot.slotState(0)) == SlotRevealState.REVEALING
                || FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.COMPLETE,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitUntil(
                "показ предсказания после печати названия карты",
                () -> countEvents(soundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT) > predictionRevealsBeforeCardName,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertNoOracleBlipsBeforeLatestEvent(
                soundEffects,
                RecordingSoundEffects.PREDICTION_REVEAL_EVENT,
                blipsBeforeCardName,
                "blip не звучит при печати названия карты"
        );
        waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "название карты после расклада на одну карту"
        );
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание после расклада на одну карту"
        );
        UiSmokeAssert.assertEquals(0, positionLabels(scene).size(), "после одной карты подписей позиций нет");
        WritableImage oneCardFrame = FxDriver.snapshot(scene);
        FxDriver.save(oneCardFrame, outputDirectory.resolve("03-one-card.png"));
        UiSmokeAssert.assertHasContent(oneCardFrame, "расклад на одну карту");
        FxDriver.movePointerTo(scene, coveredSlotCenter.getX(), coveredSlotCenter.getY());
        assertDefaultMagicCursor(oneCardCanvasNode, "курсор над раскрытой картой");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover над раскрытой картой отсутствует"
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "счётчик после расклада на одну карту полной колоды"
        );

        String cardTextBeforeSwitch = FxDriver.onFxThread(() -> controller.card.getText());
        String chatTextBeforeSwitch = FxDriver.onFxThread(() -> controller.chat.getText());
        String predictionTextBeforeSwitch = FxDriver.onFxThread(() -> controller.prediction.getText());
        int singleCardId = cardIdByName(RUSSIAN_CATALOG, cardTextBeforeSwitch);
        int fullOneVariantIndex = variantIndex(
                RUSSIAN_CATALOG.predictionVariants(singleCardId),
                predictionTextBeforeSwitch,
                "вариант предсказания одной карты"
        );
        String expectedEnglishCardText = ENGLISH_CATALOG.cardName(singleCardId);
        String expectedEnglishPrediction = ENGLISH_CATALOG.predictionVariants(singleCardId).get(fullOneVariantIndex);
        OracleTextVariants englishOracle = oracleService.variants(InterfaceLanguage.EN);
        String expectedEnglishChat = englishOracle
            .intro()
            .get(variantIndex(oracleText.intro(), chatTextBeforeSwitch, "вступление Оракула на одной карте"));
        selectLanguage(controller, InterfaceLanguage.EN);
        assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "английский интерфейс"
        );
        assertSelectedLanguage(controller, InterfaceLanguage.EN);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.EN,
                isolatedLanguagePreferences.load(),
                "сохранённый английский язык"
        );
        UiSmokeAssert.assertEquals(
                realPreferenceBefore,
                Preferences
                    .userNodeForPackage(InterfaceLanguagePreferences.class)
                    .get(InterfaceLanguagePreferences.LANGUAGE_KEY, null),
                "реальные пользовательские настройки не изменены"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishCardText,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта переведена на английский без смены вытянутой карты"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishPrediction,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание переведено на английский с сохранением варианта"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishChat,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "реплика Оракула переведена на английский с сохранением варианта"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.COMPLETE,
                FxDriver.onFxThread(controller.tarot::phase),
                "расклад остался завершённым"
        );
        UiSmokeAssert.assertEquals(
                ONE_CARD_COUNT,
                FxDriver.onFxThread(controller.tarot::slotCount),
                "карта осталась на сцене"
        );
        UiSmokeAssert.assertEquals(
                SlotRevealState.REVEALED,
                FxDriver.onFxThread(() -> controller.tarot.slotState(0)),
                "карта осталась раскрытой"
        );
        WritableImage englishFrame = FxDriver.snapshot(scene);
        FxDriver.save(englishFrame, outputDirectory.resolve("03b-one-card-english.png"));
        UiSmokeAssert.assertHasContent(englishFrame, "английский интерфейс расклада на одну карту");
        selectLanguage(controller, InterfaceLanguage.RU);
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "возврат к русскому интерфейсу"
        );
        assertSelectedLanguage(controller, InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(InterfaceLanguage.RU, isolatedLanguagePreferences.load(), "сохранённый русский язык");
        UiSmokeAssert.assertEquals(
                cardTextBeforeSwitch,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта восстановлена после возврата языка"
        );
        UiSmokeAssert.assertEquals(
                predictionTextBeforeSwitch,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание восстановлено после возврата языка"
        );
        UiSmokeAssert.assertEquals(
                chatTextBeforeSwitch,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "реплика Оракула восстановлена после возврата языка"
        );
        UiSmokeAssert.assertEquals(
                SlotRevealState.REVEALED,
                FxDriver.onFxThread(() -> controller.tarot.slotState(0)),
                "карта осталась раскрытой после возврата языка"
        );
    }

    private static double runThreeCardFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            OracleTextService oracleService,
            Path outputDirectory,
            double oneCardHeight,
            RecordingSoundEffects soundEffects
    ) throws Exception {
        Messages english = new Messages(InterfaceLanguage.EN);
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        OracleTextVariants englishOracle = oracleService.variants(InterfaceLanguage.EN);
        FxDriver.onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.card.getText()),
                "область карт очищена новым раскладом"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание очищено новым раскладом"
        );
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        FxDriver.waitUntil(
                "призыв выбрать карту прошлого",
                () -> oracleText
                    .promptsForPosition(SpreadPosition.PAST)
                    .contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(0, positionLabels(scene).size(), "до выбора карт подписей нет");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "счётчик до кликов по трём картам"
        );
        WritableImage threeFaceDown = FxDriver.snapshot(scene);
        FxDriver.save(threeFaceDown, outputDirectory.resolve("04-three-face-down.png"));
        UiSmokeAssert.assertHasContent(threeFaceDown, "три карты обложкой вверх");
        // Первый клик — правый слот (2), сразу же пробуем кликнуть по другому слоту во время переворота.
        FxDriver.onFxThread(() -> {
            FxDriver.fireSlotClickInFx(scene, controller, 2);
            FxDriver.fireSlotClickInFx(scene, controller, 0);
            return null;
        });
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 2, FULL_DECK_SIZE),
                "первый клик вытянул одну карту, второй во время переворота заблокирован"
        );
        Node threeCardCanvasNode = FxDriver.canvasNode(scene);
        Point2D otherCoveredCenter = FxDriver.onFxThread(() -> controller.tarot.slotCenter(1));
        FxDriver.movePointerTo(scene, otherCoveredCenter.getX(), otherCoveredCenter.getY());
        assertDefaultMagicCursor(threeCardCanvasNode, "курсор над обложкой во время переворота");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover во время переворота отсутствует"
        );
        waitForRevealedAndAwaiting(controller, 2);
        FxDriver.waitUntil(
                "призыв выбрать карту настоящего",
                () -> oracleText
                    .promptsForPosition(SpreadPosition.PRESENT)
                    .contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        String firstCardName = FxDriver.onFxThread(() -> controller.card.getText());
        UiSmokeAssert.assertNonBlank(firstCardName, "имя первой выбранной карты");
        UiSmokeAssert.assertEquals(1, positionLabels(scene).size(), "одна подпись после первой карты");
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 2);
        String presentPromptBeforeSwitch = FxDriver.onFxThread(() -> controller.chat.getText());
        String expectedEnglishPresentPrompt = englishOracle
            .promptsForPosition(SpreadPosition.PRESENT)
            .get(
                    variantIndex(
                            oracleText.promptsForPosition(SpreadPosition.PRESENT),
                            presentPromptBeforeSwitch,
                            "призыв выбрать карту настоящего"
                    )
            );
        int firstCardId = cardIdByName(RUSSIAN_CATALOG, firstCardName);
        String expectedEnglishFirstCard = ENGLISH_CATALOG.cardName(firstCardId);
        selectLanguage(controller, InterfaceLanguage.EN);
        assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 2, FULL_DECK_SIZE),
                "английский во время незавершённого расклада на три карты"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishFirstCard,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "уже открытая карта переведена на английский без сброса расклада"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание остаётся пустым до завершения расклада"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishPresentPrompt,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "текущий призыв Оракула переведён на английский с сохранением варианта"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.AWAITING_CHOICE,
                FxDriver.onFxThread(controller.tarot::phase),
                "незавершённый расклад сохранил фазу ожидания выбора"
        );
        UiSmokeAssert.assertEquals(
                THREE_CARD_COUNT,
                FxDriver.onFxThread(controller.tarot::slotCount),
                "три слота сохранены при смене языка"
        );
        UiSmokeAssert.assertEquals(
                SlotRevealState.REVEALED,
                FxDriver.onFxThread(() -> controller.tarot.slotState(2)),
                "раскрытая карта осталась раскрытой"
        );
        UiSmokeAssert.assertEquals(
                SlotRevealState.COVERED,
                FxDriver.onFxThread(() -> controller.tarot.slotState(0)),
                "закрытая карта осталась закрытой"
        );
        UiSmokeAssert.assertEquals(1, positionLabels(scene).size(), "подпись позиции сохранена при смене языка");
        assertPositionLabel(scene, controller, englishOracle.labelForPosition(SpreadPosition.PAST), 2);
        WritableImage englishPartialFrame = FxDriver.snapshot(scene);
        FxDriver.save(englishPartialFrame, outputDirectory.resolve("04a-three-after-first-english.png"));
        UiSmokeAssert.assertHasContent(englishPartialFrame, "незавершённый расклад на английском");

        selectLanguage(controller, InterfaceLanguage.RU);
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 2, FULL_DECK_SIZE),
                "русский во время незавершённого расклада на три карты"
        );
        UiSmokeAssert.assertEquals(
                firstCardName,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "имя первой карты восстановлено на русском"
        );
        UiSmokeAssert.assertEquals(
                presentPromptBeforeSwitch,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "текущий призыв Оракула восстановлен на русском"
        );
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 2);
        WritableImage afterFirstLabelFrame = FxDriver.snapshot(scene);
        FxDriver.save(afterFirstLabelFrame, outputDirectory.resolve("04a-three-after-first.png"));
        UiSmokeAssert.assertHasContent(afterFirstLabelFrame, "подпись «Прошлое» над выбранной картой");
        // Второй клик — левый слот (0), ещё один клик по оставшейся обложке во время переворота.
        FxDriver.onFxThread(() -> {
            FxDriver.fireSlotClickInFx(scene, controller, 0);
            FxDriver.fireSlotClickInFx(scene, controller, 1);
            return null;
        });
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 3, FULL_DECK_SIZE),
                "второй клик вытянул одну карту, третий во время переворота заблокирован"
        );
        waitForRevealedAndAwaiting(controller, 0);
        FxDriver.waitUntil(
                "призыв выбрать карту будущего",
                () -> oracleText
                    .promptsForPosition(SpreadPosition.FUTURE)
                    .contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        String twoCardsText = FxDriver.onFxThread(() -> controller.card.getText());
        UiSmokeAssert.assertEquals(
                firstCardName + "\n\n",
                twoCardsText.substring(0, Math.min(firstCardName.length() + 2, twoCardsText.length())),
                "имена карт накапливаются в порядке кликов"
        );
        UiSmokeAssert.assertEquals(2, twoCardsText.split("\n\n").length, "две карты в области карт");
        UiSmokeAssert.assertEquals(2, positionLabels(scene).size(), "две подписи после второй карты");
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PRESENT), 0);
        // Третий клик — центральный слот (1).
        FxDriver.onFxThread(() -> {
            FxDriver.fireSlotClickInFx(scene, controller, 1);
            return null;
        });
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 4, FULL_DECK_SIZE),
                "третий клик уменьшил счётчик ещё на 1"
        );
        FxDriver.waitUntil(
                "завершение выбора третьей карты",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.COMPLETE,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForSimultaneousIntroAndPrediction(controller, oracleText);
        FxDriver.waitUntil(
                "вступление Оракула завершено во время печати предсказания",
                () -> oracleText.intro().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        long blipsBeforePredictionTail = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
        String predictionBeforeTail = FxDriver.onFxThread(() -> controller.prediction.getText());
        Thread.sleep(TYPING_PROGRESS_DELAY_MS);
        String predictionAfterTail = FxDriver.onFxThread(() -> controller.prediction.getText());
        if (predictionAfterTail.length() <= predictionBeforeTail.length()) {
            throw new IllegalStateException("Предсказание завершилось до проверки отсутствия blip-речи");
        }
        UiSmokeAssert.assertEquals(
                blipsBeforePredictionTail,
                countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT),
                "blip не звучит при печати предсказания"
        );
        String threeCardsText = FxDriver.onFxThread(() -> controller.card.getText());
        UiSmokeAssert.assertEquals(3, threeCardsText.split("\n\n").length, "три карты в области карт");
        UiSmokeAssert.assertEquals(3, positionLabels(scene).size(), "три подписи после третьей карты");
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 2);
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PRESENT), 0);
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.FUTURE), 1);
        waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertEquals(
                threeCardsText,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "область карт сохраняет три названия"
        );
        UiSmokeAssert.assertEquals(3, positionLabels(scene).size(), "подписи позиций остаются после завершения");
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание расклада на три карты"
        );
        assertCardTextFitsWithoutVerticalScrollBar(controller, "расклад на три карты");
        assertPredictionRemainsScrollable(controller);
        double threeCardHeight = FxDriver.onFxThread(() -> controller.card.getHeight());
        if (threeCardHeight <= oneCardHeight) {
            throw new IllegalStateException(
                    "Высота области карт не выросла после трёх карт: " + oneCardHeight + " -> " + threeCardHeight
            );
        }
        WritableImage threeCardsFrame = FxDriver.snapshot(scene);
        FxDriver.save(threeCardsFrame, outputDirectory.resolve("05-three-cards.png"));
        UiSmokeAssert.assertHasContent(threeCardsFrame, "расклад на три карты");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 4, FULL_DECK_SIZE),
                "счётчик после расклада на три карты полной колоды"
        );

        String threeCardChatBeforeSwitch = FxDriver.onFxThread(() -> controller.chat.getText());
        String threeCardPredictionBeforeSwitch = FxDriver.onFxThread(() -> controller.prediction.getText());
        String[] threeCardNames = threeCardsText.split("\n\n", -1);
        String[] threeCardPredictionLines = threeCardPredictionBeforeSwitch.split("\n\n", -1);
        if (threeCardNames.length != THREE_CARD_COUNT || threeCardPredictionLines.length != THREE_CARD_COUNT) {
            throw new IllegalStateException(
                    "Ожидались три карты и три строки предсказания: " + threeCardsText + " / " + threeCardPredictionBeforeSwitch
            );
        }
        int[] threeCardIds = new int[THREE_CARD_COUNT];
        int[] threeCardVariantIndices = new int[THREE_CARD_COUNT];
        StringBuilder expectedEnglishCardsText = new StringBuilder();
        StringBuilder expectedEnglishPredictionText = new StringBuilder();
        for (int positionIndex = 0; positionIndex < THREE_CARD_COUNT; positionIndex++) {
            threeCardIds[positionIndex] = cardIdByName(RUSSIAN_CATALOG, threeCardNames[positionIndex]);
            threeCardVariantIndices[positionIndex] = variantIndex(
                    RUSSIAN_CATALOG.predictionX3Variants(threeCardIds[positionIndex], positionIndex),
                    threeCardPredictionLines[positionIndex],
                    "вариант предсказания позиции " + positionIndex
            );
            if (positionIndex > 0) {
                expectedEnglishCardsText.append("\n\n");
                expectedEnglishPredictionText.append("\n\n");
            }
            expectedEnglishCardsText.append(ENGLISH_CATALOG.cardName(threeCardIds[positionIndex]));
            expectedEnglishPredictionText.append(ENGLISH_CATALOG
                .predictionX3Variants(threeCardIds[positionIndex], positionIndex)
                .get(threeCardVariantIndices[positionIndex])
            );
        }
        String expectedEnglishThreeCardChat = englishOracle
            .intro()
            .get(variantIndex(oracleText.intro(), threeCardChatBeforeSwitch, "вступление Оракула на трёх картах"));

        selectLanguage(controller, InterfaceLanguage.EN);
        assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 4, FULL_DECK_SIZE),
                "английский интерфейс расклада на три карты"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishCardsText.toString(),
                FxDriver.onFxThread(() -> controller.card.getText()),
                "три карты переведены на английский без потери порядка"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishPredictionText.toString(),
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание трёх карт переведено с сохранением независимых вариантов"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishThreeCardChat,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "реплика Оракула на трёх картах переведена с сохранением варианта"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.COMPLETE,
                FxDriver.onFxThread(controller.tarot::phase),
                "расклад на три карты остался завершённым"
        );
        UiSmokeAssert.assertEquals(
                THREE_CARD_COUNT,
                FxDriver.onFxThread(controller.tarot::slotCount),
                "все три карты остались на сцене"
        );
        for (int slotIndex = 0; slotIndex < THREE_CARD_COUNT; slotIndex++) {
            int currentSlotIndex = slotIndex;
            UiSmokeAssert.assertEquals(
                    SlotRevealState.REVEALED,
                    FxDriver.onFxThread(() -> controller.tarot.slotState(currentSlotIndex)),
                    "карта " + slotIndex + " осталась раскрытой"
            );
        }
        UiSmokeAssert.assertEquals(
                THREE_CARD_COUNT,
                positionLabels(scene).size(),
                "три подписи позиций сохранены при смене языка"
        );
        assertPositionLabel(scene, controller, englishOracle.labelForPosition(SpreadPosition.PAST), 2);
        assertPositionLabel(scene, controller, englishOracle.labelForPosition(SpreadPosition.PRESENT), 0);
        assertPositionLabel(scene, controller, englishOracle.labelForPosition(SpreadPosition.FUTURE), 1);
        WritableImage threeCardsEnglishFrame = FxDriver.snapshot(scene);
        FxDriver.save(threeCardsEnglishFrame, outputDirectory.resolve("05a-three-cards-english.png"));
        UiSmokeAssert.assertHasContent(threeCardsEnglishFrame, "расклад на три карты на английском");

        selectLanguage(controller, InterfaceLanguage.RU);
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 4, FULL_DECK_SIZE),
                "русский интерфейс расклада на три карты после возврата"
        );
        UiSmokeAssert.assertEquals(
                threeCardsText,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "названия трёх карт восстановлены на русском"
        );
        UiSmokeAssert.assertEquals(
                threeCardPredictionBeforeSwitch,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание трёх карт восстановлено на русском с теми же вариантами"
        );
        UiSmokeAssert.assertEquals(
                threeCardChatBeforeSwitch,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "реплика Оракула восстановлена на русском"
        );
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 2);
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PRESENT), 0);
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.FUTURE), 1);
        return threeCardHeight;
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
        assertCardTextFitsWithoutVerticalScrollBar(controller, "расклад на три карты после восстановления текста");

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
        assertCardTextFitsWithoutVerticalScrollBar(controller, "расклад на три карты при узкой области");
        FxDriver.onFxThread(() -> {
            controller.card.setMinWidth(originalMinWidth);
            controller.card.setMaxWidth(originalMaxWidth);
            controller.card.setPrefWidth(originalPrefWidth);
            return null;
        });
        FxDriver.forceLayout(scene);
        assertCardTextFitsWithoutVerticalScrollBar(controller, "расклад на три карты после восстановления ширины");
    }

    private static void runMajorAndQuestionFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            OracleTextService oracleService,
            Path outputDirectory,
            double oneCardHeight
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        OracleTextVariants englishOracle = oracleService.variants(InterfaceLanguage.EN);
        FxDriver.onFxThread(() -> {
            findButton(scene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "общий призыв для старшего аркана",
                () -> oracleText.drawPrompt().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE, MAJOR_DECK_SIZE),
                "счётчик старших арканов до вытягивания"
        );
        FxDriver.fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertNonBlank(FxDriver.onFxThread(() -> controller.card.getText()), "карта старшего аркана");
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание старшего аркана"
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE - 1, MAJOR_DECK_SIZE),
                "счётчик после расклада на старших арканах"
        );
        if (FxDriver.onFxThread(() -> controller.card.getHeight()) > oneCardHeight + FIT_TOLERANCE_PIXELS) {
            throw new IllegalStateException("Высота области карт одной карты неожиданно выросла");
        }

        String majorCardBeforeSwitch = FxDriver.onFxThread(() -> controller.card.getText());
        String majorChatBeforeSwitch = FxDriver.onFxThread(() -> controller.chat.getText());
        String majorPredictionBeforeSwitch = FxDriver.onFxThread(() -> controller.prediction.getText());
        int majorCardId = cardIdByName(RUSSIAN_CATALOG, majorCardBeforeSwitch);
        int majorVariantIndex = majorVariantIndex(RUSSIAN_CATALOG, majorCardId, majorPredictionBeforeSwitch);
        String expectedEnglishMajorCard = ENGLISH_CATALOG.cardName(majorCardId);
        String expectedEnglishMajorPrediction = formatMajorPrediction(ENGLISH_CATALOG, majorCardId, majorVariantIndex);
        String expectedEnglishMajorChat = englishOracle
            .intro()
            .get(variantIndex(oracleText.intro(), majorChatBeforeSwitch, "вступление Оракула на старшем аркане"));
        selectLanguage(controller, InterfaceLanguage.EN);
        assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE - 1, MAJOR_DECK_SIZE),
                "английский перед вопросом"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishMajorCard,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта старшего аркана переведена на английский"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishMajorPrediction,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "пара энергия/совет старшего аркана переведена с сохранением варианта"
        );
        UiSmokeAssert.assertEquals(
                expectedEnglishMajorChat,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "реплика Оракула после старшего аркана переведена"
        );
        UiSmokeAssert.assertEquals(
                SlotRevealState.REVEALED,
                FxDriver.onFxThread(() -> controller.tarot.slotState(0)),
                "карта старшего аркана осталась раскрытой"
        );
        String questionCardTextBefore = FxDriver.onFxThread(() -> controller.card.getText());
        String questionChatTextBefore = FxDriver.onFxThread(() -> controller.chat.getText());
        String questionPredictionTextBefore = FxDriver.onFxThread(() -> controller.prediction.getText());
        FxDriver.onFxThread(() -> {
            controller.questionField.setText(EMPTY_QUESTION_INPUT);
            controller.questionField.requestFocus();
            controller.handleQuestion(new ActionEvent());
            return null;
        });
        Thread.sleep(EMPTY_QUESTION_SETTLE_DELAY_MS);
        assertQuestionFieldKeepsFocus(scene, controller);
        UiSmokeAssert.assertEquals(
                EMPTY_QUESTION_INPUT,
                FxDriver.onFxThread(() -> controller.questionField.getText()),
                "поле вопроса не очищено после пустого ввода"
        );
        UiSmokeAssert.assertEquals(
                questionChatTextBefore,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "чат не изменён пустым вопросом"
        );
        UiSmokeAssert.assertEquals(
                questionCardTextBefore,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "область карт не изменена пустым вопросом"
        );
        UiSmokeAssert.assertEquals(
                questionPredictionTextBefore,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание не изменено пустым вопросом"
        );
        assertDeckCounter(
                scene,
                english.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE - 1, MAJOR_DECK_SIZE),
                "пустой вопрос не меняет активную колоду"
        );
        FxDriver.onFxThread(() -> {
            controller.questionField.setText("в".repeat(QuestionText.MAX_LENGTH + 50));
            return null;
        });
        UiSmokeAssert.assertEquals(
                QuestionText.MAX_LENGTH,
                FxDriver.onFxThread(() -> controller.questionField.getText().length()),
                "длина поля вопроса ограничена 200 символами"
        );
        FxDriver.onFxThread(() -> {
            controller.questionField.setText("  " + QUESTION + "  ");
            controller.handleQuestion(new ActionEvent());
            return null;
        });
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.questionField.getText()),
                "поле вопроса очищено после запуска"
        );
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "общий призыв вытянуть карту для вопроса",
                () -> englishOracle.drawPrompt().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                english.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 4, FULL_DECK_SIZE),
                "вопрос выбрал полную колоду"
        );
        FxDriver.fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, englishOracle, "");
        String questionPrediction = FxDriver.onFxThread(() -> controller.prediction.getText());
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
                english.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 5, FULL_DECK_SIZE),
                "английский после вопроса"
        );
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта для предсказания на вопрос"
        );
        UiSmokeAssert.assertEquals(0, positionLabels(scene).size(), "для вопроса подписей позиций нет");

        String questionChatText = FxDriver.onFxThread(() -> controller.chat.getText());
        String questionCardText = FxDriver.onFxThread(() -> controller.card.getText());
        int questionCardId = cardIdByName(ENGLISH_CATALOG, questionCardText);
        int englishQuestionVariantIndex =
                questionVariantIndex(ENGLISH_CATALOG, english, QUESTION, questionCardId, questionPrediction);
        String expectedRussianQuestionCard = RUSSIAN_CATALOG.cardName(questionCardId);
        String expectedRussianQuestionPrediction = russian.questionAnswer(
                QUESTION,
                RUSSIAN_CATALOG.userPredictionVariants(questionCardId).get(englishQuestionVariantIndex)
        );
        String expectedRussianQuestionChat = oracleText
            .intro()
            .get(variantIndex(englishOracle.intro(), questionChatText, "вступление Оракула после вопроса"));
        selectLanguage(controller, InterfaceLanguage.RU);
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPrompt(),
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 5, FULL_DECK_SIZE),
                "русский после вопроса"
        );
        UiSmokeAssert.assertEquals(
                expectedRussianQuestionChat,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "чат переведён на русский с сохранением варианта после вопроса"
        );
        UiSmokeAssert.assertEquals(
                expectedRussianQuestionCard,
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта переведена на русский при смене языка после вопроса"
        );
        UiSmokeAssert.assertEquals(
                expectedRussianQuestionPrediction,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "обёртка вопроса и толкование переведены на русский с тем же вариантом"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.COMPLETE,
                FxDriver.onFxThread(controller.tarot::phase),
                "ответ на вопрос остался завершённым"
        );
        UiSmokeAssert.assertEquals(
                ONE_CARD_COUNT,
                FxDriver.onFxThread(controller.tarot::slotCount),
                "карта вопроса осталась на сцене"
        );
        UiSmokeAssert.assertEquals(
                SlotRevealState.REVEALED,
                FxDriver.onFxThread(() -> controller.tarot.slotState(0)),
                "карта вопроса осталась раскрытой"
        );
        WritableImage questionFrame = FxDriver.snapshot(scene);
        FxDriver.save(questionFrame, outputDirectory.resolve("06-question.png"));
        UiSmokeAssert.assertHasContent(questionFrame, "предсказание на вопрос");
    }

    private static void runNewSpreadCancellationFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            OracleTextService oracleService,
            Path outputDirectory,
            RecordingSoundEffects soundEffects
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        // Отмена во время переворота и печати названия первой карты.
        FxDriver.onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        long stopEventsBeforeNewSpread = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT);
        FxDriver.onFxThread(() -> {
            FxDriver.fireSlotClickInFx(scene, controller, 1);
            findButton(scene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        if (countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT) <= stopEventsBeforeNewSpread) {
            throw new IllegalStateException("Новый расклад не остановил blip-речь предыдущего призыва");
        }
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "призыв нового расклада после отмены",
                () -> oracleText.drawPrompt().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        Thread.sleep(CANCEL_STALE_CALLBACK_DELAY_MS);
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.card.getText()),
                "отменённая печать названия не попала в новый расклад"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "отменённое предсказание не попало в новый расклад"
        );
        UiSmokeAssert.assertEquals(0, positionLabels(scene).size(), "подписи отменённого расклада удалены");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 6, FULL_DECK_SIZE),
                "уже вытянутая карта отменённого расклада осталась израсходованной"
        );
        WritableImage cancelDuringRevealFrame = FxDriver.snapshot(scene);
        FxDriver.save(cancelDuringRevealFrame, outputDirectory.resolve("07-cancel-during-reveal.png"));
        UiSmokeAssert.assertHasContent(cancelDuringRevealFrame, "новый расклад после отмены переворота");
        FxDriver.fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        String cancelledNewCardText = FxDriver.onFxThread(() -> controller.card.getText());
        if (cancelledNewCardText.contains("\n\n")) {
            throw new IllegalStateException(
                    "После отмены новый расклад должен содержать одну карту: " + cancelledNewCardText
            );
        }
        UiSmokeAssert.assertNonBlank(cancelledNewCardText, "карта после отменённого расклада");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 7, FULL_DECK_SIZE),
                "счётчик после завершения нового расклада"
        );
        // Отмена после раскрытой карты с подписью позиции.
        FxDriver.onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        FxDriver.fireSlotClick(scene, controller, 0);
        waitForRevealedAndAwaiting(controller, 0);
        FxDriver.waitUntil(
                "подпись первой карты отменяемого расклада",
                () -> positionLabels(scene).size() == 1,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 8, FULL_DECK_SIZE),
                "счётчик отменяемого расклада после одного клика"
        );
        FxDriver.onFxThread(() -> {
            findButton(scene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        UiSmokeAssert.assertEquals(0, positionLabels(scene).size(), "новый расклад убрал старые подписи");
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.card.getText()),
                "новый расклад очистил область карт"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "новый расклад очистил предсказание"
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 8, FULL_DECK_SIZE),
                "счётчик сохранил израсходованную карту отменённого расклада"
        );
        FxDriver.fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта после отмены расклада с подписью"
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 9, FULL_DECK_SIZE),
                "счётчик после завершения расклада отмены с подписью"
        );
        selectLanguage(controller, InterfaceLanguage.EN);
        assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPrompt(),
                english.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 9, FULL_DECK_SIZE),
                "английский после отмены раскладов"
        );
        selectLanguage(controller, InterfaceLanguage.RU);
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPrompt(),
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 9, FULL_DECK_SIZE),
                "русский после отмены раскладов"
        );
    }

    private static void runResetFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            OracleTextService oracleService,
            Path outputDirectory,
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            SoundSettingsPreferences isolatedSoundPreferences,
            RecordingSoundEffects soundEffects
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        OracleTextVariants englishOracle = oracleService.variants(InterfaceLanguage.EN);
        SoundSettings soundSettingsBeforeReset = isolatedSoundPreferences.load();
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                FULL_DECK_SIZE,
                "первый полный сброс после завершённого расклада"
        );
        FxDriver.waitUntil(
                "печать приветствия после сброса",
                () -> FxDriver.onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    return isPartialOracleVariant(chatText, oracleText.welcome());
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        WritableImage welcomeTypingFrame = FxDriver.snapshot(scene);
        FxDriver.save(welcomeTypingFrame, outputDirectory.resolve("08-reset-welcome-typing.png"));
        UiSmokeAssert.assertHasContent(welcomeTypingFrame, "приветствие печатается после сброса");
        assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                FULL_DECK_SIZE,
                oracleText,
                "первый полный сброс после завершённого расклада"
        );
        assertSelectedLanguage(controller, InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "сброс сохранил русский язык в настройках"
        );
        UiSmokeAssert.assertEquals(
                soundSettingsBeforeReset,
                isolatedSoundPreferences.load(),
                "сброс сохранил настройки звука в хранилище"
        );
        assertSoundControls(controller, soundSettingsBeforeReset, "сброс сохранил настройки звука в меню");
        WritableImage resetFrame = FxDriver.snapshot(scene);
        FxDriver.save(resetFrame, outputDirectory.resolve("08-after-reset.png"));
        UiSmokeAssert.assertHasContent(resetFrame, "сцена после сброса колоды");

        FxDriver.onFxThread(() -> {
            Button resetButton = findButton(scene, RESET_DECK_BUTTON_SELECTOR);
            resetButton.fire();
            resetButton.fire();
            assertResetCleanInFx(scene, controller, russian, "повторный сброс");
            return null;
        });
        UiSmokeAssert.assertEquals(0, positionLabels(scene).size(), "повторный сброс оставил сцену без подписей");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                "повторный сброс сохранил полную колоду"
        );
        assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                FULL_DECK_SIZE,
                oracleText,
                "повторный сброс"
        );
        WritableImage repeatedResetFrame = FxDriver.snapshot(scene);
        FxDriver.save(repeatedResetFrame, outputDirectory.resolve("08a-repeated-reset.png"));
        UiSmokeAssert.assertHasContent(repeatedResetFrame, "сцена после повторного сброса");

        FxDriver.onFxThread(() -> {
            findButton(scene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        FxDriver.fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта старшего аркана перед сбросом"
        );
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание старшего аркана перед сбросом"
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE - 1, MAJOR_DECK_SIZE),
                "счётчик старших арканов перед сбросом после завершённого расклада"
        );
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.MAJOR_ARCANA,
                MAJOR_DECK_SIZE,
                "сброс после завершённого расклада"
        );
        assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.MAJOR_ARCANA,
                MAJOR_DECK_SIZE,
                oracleText,
                "сброс после завершённого расклада"
        );
        assertSelectedLanguage(controller, InterfaceLanguage.RU);
        WritableImage afterCompletedResetFrame = FxDriver.snapshot(scene);
        FxDriver.save(afterCompletedResetFrame, outputDirectory.resolve("08b-reset-after-completed-spread.png"));
        UiSmokeAssert.assertHasContent(afterCompletedResetFrame, "сцена после сброса завершённого расклада");

        selectLanguage(controller, InterfaceLanguage.EN);
        assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE, MAJOR_DECK_SIZE),
                "английский перед сбросом"
        );
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.EN,
                isolatedLanguagePreferences.load(),
                "сохранённый английский перед сбросом"
        );
        fireResetAndAssertClean(
                scene,
                controller,
                english,
                DeckKind.MAJOR_ARCANA,
                MAJOR_DECK_SIZE,
                "сброс на английском"
        );
        assertResetSettlesCleanly(
                scene,
                controller,
                english,
                DeckKind.MAJOR_ARCANA,
                MAJOR_DECK_SIZE,
                englishOracle,
                "сброс на английском"
        );
        assertSelectedLanguage(controller, InterfaceLanguage.EN);
        assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE, MAJOR_DECK_SIZE),
                "английский сохранён после сброса"
        );
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.EN,
                isolatedLanguagePreferences.load(),
                "сброс сохранил английский язык в настройках"
        );
        UiSmokeAssert.assertEquals(
                soundSettingsBeforeReset,
                isolatedSoundPreferences.load(),
                "сброс на английском сохранил настройки звука"
        );
        assertSoundControls(controller, soundSettingsBeforeReset, "сброс на английском сохранил настройки звука в меню");
        selectLanguage(controller, InterfaceLanguage.RU);
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE, MAJOR_DECK_SIZE),
                "возврат к русскому после сброса"
        );

        FxDriver.onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        FxDriver.fireSlotClick(scene, controller, 0);
        waitForRevealedAndAwaiting(controller, 0);
        FxDriver.waitUntil(
                "парящая подпись перед сбросом незавершённого выбора",
                () -> positionLabels(scene).size() == 1,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 0);
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "первая карта незавершённого выбора вытянута перед сбросом"
        );
        Node selectionCanvasNode = FxDriver.canvasNode(scene);
        Point2D selectionSlotCenter = FxDriver.onFxThread(() -> controller.tarot.slotCenter(1));
        FxDriver.movePointerTo(scene, selectionSlotCenter.getX(), selectionSlotCenter.getY());
        UiSmokeAssert.assertEquals(
                1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover перед сбросом выбора"
        );
        assertInteractiveCursor(selectionCanvasNode, "обложка перед сбросом выбора");
        FxDriver.fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_PRESSED,
                selectionSlotCenter.getX(),
                selectionSlotCenter.getY(),
                MouseButton.PRIMARY,
                true
        );
        UiSmokeAssert.assertEquals(
                1,
                FxDriver.onFxThread(controller.tarot::pressedSlotIndex),
                "нажатие перед сбросом выбора"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.AWAITING_CHOICE,
                FxDriver.onFxThread(controller.tarot::phase),
                "незавершённый выбор перед сбросом"
        );
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                FULL_DECK_SIZE,
                "сброс во время незавершённого выбора"
        );
        assertDefaultMagicCursor(selectionCanvasNode, "курсор после сброса во время наведения и нажатия");
        assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                FULL_DECK_SIZE,
                oracleText,
                "сброс во время незавершённого выбора"
        );
        WritableImage selectionResetFrame = FxDriver.snapshot(scene);
        FxDriver.save(selectionResetFrame, outputDirectory.resolve("08c-reset-during-selection.png"));
        UiSmokeAssert.assertHasContent(selectionResetFrame, "сцена после сброса незавершённого выбора");

        FxDriver.onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        FxDriver.waitUntil(
                "раздача и частичная печать призыва перед сбросом",
                () -> FxDriver.onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    return controller.tarot.phase() == TarotPhase.DEALING
                    && isPartialOracleVariant(chatText, oracleText.promptsForPosition(SpreadPosition.PAST));
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        long stopEventsBeforeTypingReset = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT);
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                FULL_DECK_SIZE,
                "сброс во время раздачи и печати"
        );
        if (countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT) <= stopEventsBeforeTypingReset) {
            throw new IllegalStateException("Сброс во время печати не остановил blip-речь Оракула");
        }
        assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                FULL_DECK_SIZE,
                oracleText,
                "сброс во время раздачи и печати"
        );
        WritableImage dealingResetFrame = FxDriver.snapshot(scene);
        FxDriver.save(dealingResetFrame, outputDirectory.resolve("08d-reset-during-deal-typing.png"));
        UiSmokeAssert.assertHasContent(dealingResetFrame, "сцена после сброса во время раздачи и печати");

        FxDriver.onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        FxDriver.onFxThread(() -> {
            FxDriver.fireSlotClickInFx(scene, controller, 0);
            return null;
        });
        FxDriver.waitUntil(
                "переворот и печать названия перед сбросом",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase() == TarotPhase.REVEALING
                && controller.tarot.slotState(0) == SlotRevealState.REVEALING
                && !controller.card.getText().isEmpty()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "карта вытянута перед сбросом во время переворота"
        );
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                FULL_DECK_SIZE,
                "сброс во время переворота и печати названия"
        );
        assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                FULL_DECK_SIZE,
                oracleText,
                "сброс во время переворота и печати названия"
        );
        WritableImage revealResetFrame = FxDriver.snapshot(scene);
        FxDriver.save(revealResetFrame, outputDirectory.resolve("08e-reset-during-reveal.png"));
        UiSmokeAssert.assertHasContent(revealResetFrame, "сцена после сброса во время переворота");

        FxDriver.onFxThread(() -> {
            findButton(scene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "призыв нового расклада после сброса",
                () -> oracleText.drawPrompt().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта следующего расклада после сброса"
        );
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание следующего расклада после сброса"
        );
        UiSmokeAssert.assertEquals(0, positionLabels(scene).size(), "у следующего расклада на одну карту нет подписей");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "счётчик после следующего расклада после сброса"
        );
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "русский интерфейс следующего расклада после сброса"
        );
        WritableImage nextReadingFrame = FxDriver.snapshot(scene);
        FxDriver.save(nextReadingFrame, outputDirectory.resolve("08f-next-reading-after-reset.png"));
        UiSmokeAssert.assertHasContent(nextReadingFrame, "следующий расклад после сброса");
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                FULL_DECK_SIZE,
                "финальный сброс после следующего расклада"
        );
        assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                FULL_DECK_SIZE,
                oracleText,
                "финальный сброс после следующего расклада"
        );

        FxDriver.onFxThread(() -> {
            controller.questionField.setText(QUESTION);
            controller.handleQuestion(new ActionEvent());
            return null;
        });
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.questionField.getText()),
                "поле вопроса очищено после вопроса после сброса"
        );
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "призыв вопроса после сброса",
                () -> oracleText.drawPrompt().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                "вопрос после сброса выбрал полную колоду"
        );
        FxDriver.fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        String nextQuestionPrediction = FxDriver.onFxThread(() -> controller.prediction.getText());
        if (!nextQuestionPrediction.contains(QUESTION)
                || !nextQuestionPrediction.startsWith("На вопрос \"" + QUESTION + "\" карты отвечают: ")) {
            throw new IllegalStateException(
                    "Вопрос после сброса не сформировал предсказание: " + nextQuestionPrediction
            );
        }
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "счётчик после вопроса после сброса"
        );
        WritableImage nextQuestionFrame = FxDriver.snapshot(scene);
        FxDriver.save(nextQuestionFrame, outputDirectory.resolve("08g-next-question-after-reset.png"));
        UiSmokeAssert.assertHasContent(nextQuestionFrame, "вопрос после сброса");
        fireResetAndAssertClean(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                FULL_DECK_SIZE,
                "сброс после вопроса после сброса"
        );
        assertResetSettlesCleanly(
                scene,
                controller,
                russian,
                DeckKind.FULL,
                FULL_DECK_SIZE,
                oracleText,
                "сброс после вопроса после сброса"
        );
    }

    private static void fireResetAndAssertClean(
            Scene scene,
            TarotController controller,
            Messages messages,
            DeckKind expectedDeck,
            int totalDeckSize,
            String description
    ) throws Exception {
        FxDriver.onFxThread(() -> {
            findButton(scene, RESET_DECK_BUTTON_SELECTOR).fire();
            assertResetCleanInFx(scene, controller, messages, description);
            return null;
        });
        UiSmokeAssert.assertEquals(0, positionLabels(scene).size(), description + ": подписи позиций удалены");
        assertDeckCounter(
                scene,
                messages.deckCounter(expectedDeck, totalDeckSize, totalDeckSize),
                description + ": счётчик активной колоды показывает полный размер"
        );
    }

    private static void assertResetCleanInFx(
            Scene scene,
            TarotController controller,
            Messages messages,
            String description
    ) {
        UiSmokeAssert.assertEquals("", controller.card.getText(), description + ": область карт очищена");
        UiSmokeAssert.assertEquals("", controller.prediction.getText(), description + ": предсказание очищено");
        UiSmokeAssert.assertEquals("", controller.questionField.getText(), description + ": поле вопроса очищено");
        UiSmokeAssert.assertEquals(
                messages.questionPlaceholder(),
                controller.questionField.getPromptText(),
                description + ": подсказка поля вопроса"
        );
        UiSmokeAssert.assertEquals(TarotPhase.EMPTY, controller.tarot.phase(), description + ": фаза сцены карт");
        UiSmokeAssert.assertEquals(0, controller.tarot.slotCount(), description + ": сцена карт пуста");
        UiSmokeAssert.assertEquals(-1, controller.tarot.hoveredSlotIndex(), description + ": hover сброшен");
        UiSmokeAssert.assertEquals(-1, controller.tarot.pressedSlotIndex(), description + ": нажатие сброшено");
        Node canvas = FxDriver.canvasNodeInFx(scene);
        assertDefaultMagicCursorValueInFx(canvas.getCursor(), description + ": курсор по умолчанию");
        UiSmokeAssert.assertEquals(
                true,
                controller.oracle.isCalm(),
                description + ": Оракул спокоен сразу после сброса"
        );
    }

    private static void assertResetSettlesCleanly(
            Scene scene,
            TarotController controller,
            Messages messages,
            DeckKind expectedDeck,
            int totalDeckSize,
            OracleTextVariants oracleText,
            String description
    ) throws Exception {
        FxDriver.waitUntil(
                description + ": приветствие снова напечатано",
                () -> oracleText.welcome().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitUntil(
                description + ": Оракул вернулся в спокойное состояние",
                () -> FxDriver.onFxThread(controller.oracle::isCalm),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        String settledChat = FxDriver.onFxThread(() -> controller.chat.getText());
        Thread.sleep(CANCEL_STALE_CALLBACK_DELAY_MS);
        FxDriver.checkUncaughtError();
        UiSmokeAssert.assertEquals(
                settledChat,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                description + ": запоздавший колбэк не изменил чат"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.card.getText()),
                description + ": запоздавший колбэк не добавил карту"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                description + ": запоздавший колбэк не добавил предсказание"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.EMPTY,
                FxDriver.onFxThread(() -> controller.tarot.phase()),
                description + ": фаза сцены карт осталась пустой"
        );
        UiSmokeAssert.assertEquals(
                0,
                FxDriver.onFxThread(() -> controller.tarot.slotCount()),
                description + ": запоздавший колбэк не раздал карты"
        );
        UiSmokeAssert.assertEquals(0, positionLabels(scene).size(), description
                + ": запоздавшие подписи не появились");
        UiSmokeAssert.assertEquals(
                true,
                FxDriver.onFxThread(controller.oracle::isCalm),
                description + ": Оракул остался спокоен после ожидания"
        );
        assertDeckCounter(
                scene,
                messages.deckCounter(expectedDeck, totalDeckSize, totalDeckSize),
                description + ": счётчик не изменился после ожидания"
        );
    }

    private static void runTypingSkipFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            OracleTextService oracleService,
            Path outputDirectory,
            RecordingSoundEffects soundEffects
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        FxDriver.onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        FxDriver.waitUntil(
                "частичный призыв во время раздачи",
                () -> FxDriver.onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    return controller.tarot.phase() == TarotPhase.DEALING
                    && isPartialOracleVariant(chatText, oracleText.promptsForPosition(SpreadPosition.PAST));
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    controller.oracle,
                    FxDriver.createMouseClick(
                            controller.oracle,
                            FREE_SPACE_POINT_INSET_PIXELS,
                            FREE_SPACE_POINT_INSET_PIXELS
                    )
            );
            assertOracleVariant(
                    controller.chat.getText(),
                    oracleText.promptsForPosition(SpreadPosition.PAST),
                    "свободный клик по Оракулу завершил призыв"
            );
            UiSmokeAssert.assertEquals(TarotPhase.DEALING, controller.tarot.phase(), "пропуск не ускорил раздачу");
            return null;
        });
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);

        FxDriver.onFxThread(() -> {
            FxDriver.fireSlotClickInFx(scene, controller, 2);
            UiSmokeAssert.assertEquals("", controller.chat.getText(), "клик по обложке не пропустил новый призыв");
            UiSmokeAssert.assertEquals("", controller.card.getText(), "клик по обложке не пропустил печать названия");
            UiSmokeAssert.assertEquals(
                    TarotPhase.REVEALING,
                    controller.tarot.phase(),
                    "клик по обложке запустил переворот"
            );
            return null;
        });
        FxDriver.waitUntil(
                "частичная печать призыва и названия после клика по обложке",
                () -> FxDriver.onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    String cardText = controller.card.getText();
                    return !cardText.isEmpty()
                    && isPartialOracleVariant(chatText, oracleText.promptsForPosition(SpreadPosition.PRESENT));
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            String chatBeforeClick = controller.chat.getText();
            String cardBeforeClick = controller.card.getText();
            Node canvasNode = FxDriver.canvasNodeInFx(scene);
            Point2D slotCenter = controller.tarot.slotCenter(2);
            Event.fireEvent(canvasNode, FxDriver.createMouseClick(canvasNode, slotCenter.getX(), slotCenter.getY()));
            UiSmokeAssert.assertEquals(
                    chatBeforeClick,
                    controller.chat.getText(),
                    "клик по переворачиваемой карте не пропустил призыв"
            );
            UiSmokeAssert.assertEquals(
                    cardBeforeClick,
                    controller.card.getText(),
                    "клик по переворачиваемой карте не пропустил название"
            );
            UiSmokeAssert.assertEquals(
                    TarotPhase.REVEALING,
                    controller.tarot.phase(),
                    "клик по карте не ускорил переворот"
            );

            Event.fireEvent(
                    canvasNode,
                    FxDriver.createMouseClick(canvasNode, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS)
            );
            assertOracleVariant(
                    controller.chat.getText(),
                    oracleText.promptsForPosition(SpreadPosition.PRESENT),
                    "свободный клик по пустому Canvas завершил призыв настоящего"
            );
            UiSmokeAssert.assertNonBlank(controller.card.getText(), "название карты завершено пропуском");
            UiSmokeAssert.assertEquals(TarotPhase.REVEALING, controller.tarot.phase(), "пропуск не ускорил переворот");
            UiSmokeAssert.assertEquals(
                    SlotRevealState.REVEALING,
                    controller.tarot.slotState(2),
                    "слот всё ещё переворачивается"
            );
            return null;
        });
        waitForRevealedAndAwaiting(controller, 2);

        FxDriver.fireSlotClick(scene, controller, 0);
        waitForRevealedAndAwaiting(controller, 0);
        FxDriver.fireSlotClick(scene, controller, 1);
        FxDriver.waitUntil(
                "завершение третьей карты",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.COMPLETE,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForSimultaneousIntroAndPrediction(controller, oracleText);
        String threeCardsText = FxDriver.onFxThread(() -> controller.card.getText());

        assertExclusionsDoNotSkip(scene, controller);
        assertOpenAppMenuClickDoesNotSkip(scene, controller);
        String progressPredictionBefore = FxDriver.onFxThread(() -> controller.prediction.getText());
        Thread.sleep(TYPING_PROGRESS_DELAY_MS);
        String progressPredictionAfter = FxDriver.onFxThread(() -> controller.prediction.getText());
        if (progressPredictionAfter.length() <= progressPredictionBefore.length()) {
            throw new IllegalStateException("Исключённые клики или меню остановили печать предсказания");
        }

        long stopEventsBeforeSkip = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT);
        FxDriver.onFxThread(() -> {
            String predictionBeforeSkip = controller.prediction.getText();
            Event.fireEvent(
                    controller.oracle,
                    FxDriver.createMouseClick(
                            controller.oracle,
                            FREE_SPACE_POINT_INSET_PIXELS,
                            FREE_SPACE_POINT_INSET_PIXELS
                    )
            );
            assertOracleVariant(
                    controller.chat.getText(),
                    oracleText.intro(),
                    "свободный клик завершил вступление Оракула"
            );
            String completedPrediction = controller.prediction.getText();
            if (completedPrediction.length() <= predictionBeforeSkip.length()) {
                throw new IllegalStateException("Свободный клик не завершил предсказание");
            }
            UiSmokeAssert.assertEquals(
                    threeCardsText,
                    controller.card.getText(),
                    "область карт сохранена после пропуска"
            );
            UiSmokeAssert.assertEquals(
                    TarotPhase.COMPLETE,
                    controller.tarot.phase(),
                    "пропуск не изменил фазу расклада"
            );
            return null;
        });
        if (countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT) <= stopEventsBeforeSkip) {
            throw new IllegalStateException("Пропуск печати не остановил blip-речь Оракула");
        }
        String chatAfterSkip = FxDriver.onFxThread(() -> controller.chat.getText());
        String predictionAfterSkip = FxDriver.onFxThread(() -> controller.prediction.getText());
        long blipsAfterSkip = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 3, FULL_DECK_SIZE),
                "пропуск печати не изменил колоду"
        );
        Thread.sleep(SKIP_STABILITY_DELAY_MS);
        UiSmokeAssert.assertEquals(
                blipsAfterSkip,
                countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT),
                "после пропуска blip-речь не продолжается"
        );
        UiSmokeAssert.assertEquals(
                chatAfterSkip,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "вступление не перезапущено"
        );
        UiSmokeAssert.assertEquals(
                predictionAfterSkip,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание не перезапущено после пропуска"
        );
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    controller.oracle,
                    FxDriver.createMouseClick(
                            controller.oracle,
                            FREE_SPACE_POINT_INSET_PIXELS,
                            FREE_SPACE_POINT_INSET_PIXELS
                    )
            );
            return null;
        });
        Thread.sleep(TYPING_PROGRESS_DELAY_MS);
        UiSmokeAssert.assertEquals(
                chatAfterSkip,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "повторный пропуск не меняет вступление"
        );
        UiSmokeAssert.assertEquals(
                predictionAfterSkip,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "повторный пропуск не меняет предсказание"
        );
        WritableImage skipFrame = FxDriver.snapshot(scene);
        FxDriver.save(skipFrame, outputDirectory.resolve("10-skip-complete-spread.png"));
        UiSmokeAssert.assertHasContent(skipFrame, "расклад после пропуска печати");
    }

    private static void assertExclusionsDoNotSkip(Scene scene, TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            String chatBefore = controller.chat.getText();
            String predictionBefore = controller.prediction.getText();
            Node[] excludedTargets = {
                    findButton(scene, FULL_DECK_ONE_BUTTON_SELECTOR),
                    findButton(scene, RESET_DECK_BUTTON_SELECTOR),
                    controller.questionField,
                    controller.chat,
                    controller.card,
                    controller.prediction,
                    controller.settingsMenu,
            };
            String[] excludedDescriptions =
                    {"кнопка", "кнопка сброса", "поле вопроса", "чат", "область карт", "предсказание", "меню настроек"};
            for (int targetIndex = 0; targetIndex < excludedTargets.length; targetIndex++) {
                Node target = excludedTargets[targetIndex];
                double centerX = target.getLayoutBounds().getWidth() * 0.5;
                double centerY = target.getLayoutBounds().getHeight() * 0.5;
                Event.fireEvent(target, FxDriver.createMouseClick(target, centerX, centerY));
                UiSmokeAssert.assertEquals(
                        chatBefore,
                        controller.chat.getText(),
                        "клик по элементу не пропускает печать чата: " + excludedDescriptions[targetIndex]
                );
                UiSmokeAssert.assertEquals(
                        predictionBefore,
                        controller.prediction.getText(),
                        "клик по элементу не пропускает предсказание: " + excludedDescriptions[targetIndex]
                );
            }
            Node canvasNode = FxDriver.canvasNodeInFx(scene);
            Point2D revealedSlotCenter = controller.tarot.slotCenter(2);
            Event.fireEvent(
                    canvasNode,
                    FxDriver.createMouseClick(canvasNode, revealedSlotCenter.getX(), revealedSlotCenter.getY())
            );
            UiSmokeAssert.assertEquals(
                    chatBefore,
                    controller.chat.getText(),
                    "клик по раскрытой карте не пропускает чат"
            );
            UiSmokeAssert.assertEquals(
                    predictionBefore,
                    controller.prediction.getText(),
                    "клик по раскрытой карте не пропускает предсказание"
            );
            return null;
        });
    }

    private static void assertOpenAppMenuClickDoesNotSkip(Scene scene, TarotController controller) throws Exception {
        openAppMenu(controller);
        FxDriver.onFxThread(() -> {
            Node menuPanel = controller.appMenu().panel();
            scene.getRoot().applyCss();
            scene.getRoot().layout();
            assertAppMenuCursorsInFx(controller, "открытое меню приложения");
            String chatBefore = controller.chat.getText();
            String predictionBefore = controller.prediction.getText();
            Event.fireEvent(menuPanel, FxDriver.createMouseClick(menuPanel, 2.0, 2.0));
            UiSmokeAssert.assertEquals(
                    chatBefore,
                    controller.chat.getText(),
                    "клик по открытому меню не пропускает чат"
            );
            UiSmokeAssert.assertEquals(
                    predictionBefore,
                    controller.prediction.getText(),
                    "клик по открытому меню не пропускает предсказание"
            );
            controller.appMenu().hide();
            return null;
        });
        FxDriver.waitUntil(
                "закрытое меню приложения",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void assertAppMenuUsableAtMinimumWindow(Scene scene, TarotController controller) throws Exception {
        openAppMenu(controller);
        FxDriver.onFxThread(() -> {
            Node menuPanel = controller.appMenu().panel();
            scene.getRoot().applyCss();
            scene.getRoot().layout();
            scene.getRoot().layout();
            Bounds sceneBounds = new BoundingBox(0.0, 0.0, scene.getWidth(), scene.getHeight());
            assertWithin(boundsInScene(menuPanel), sceneBounds, "панель меню внутри минимального окна");
            UiSmokeAssert.assertEquals(true, menuPanel.isVisible(), "панель меню видима на минимальном окне");
            assertNoShowingPopupWindowInFx("меню приложения на минимальном окне");
            assertAppMenuCursorsInFx(controller, "меню приложения на минимальном окне");
            controller.appMenu().hide();
            return null;
        });
        FxDriver.waitUntil(
                "закрытое меню приложения на минимальном окне",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.scene().getRoot().applyCss();
            settingsWindow.scene().getRoot().layout();
            if (settingsWindow.stage().getWidth() <= 0.0 || settingsWindow.stage().getHeight() <= 0.0) {
                throw new IllegalStateException("Окно настроек на минимальном окне имеет нулевой размер");
            }
            sliderInFx(controller, MUSIC_VOLUME_SLIDER_ID);
            sliderInFx(controller, SFX_VOLUME_SLIDER_ID);
            Event.fireEvent(
                    settingsWindow.scene().getRoot(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false)
            );
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек закрыто на минимальном окне",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void runSettingsWindowClosePreservesReadingFlow(Scene scene, TarotController controller)
            throws Exception {
        String cardBefore = FxDriver.onFxThread(() -> controller.card.getText());
        String predictionBefore = FxDriver.onFxThread(() -> controller.prediction.getText());
        String chatBefore = FxDriver.onFxThread(() -> controller.chat.getText());
        TarotPhase phaseBefore = FxDriver.onFxThread(controller.tarot::phase);
        int slotCountBefore = FxDriver.onFxThread(controller.tarot::slotCount);
        String deckCounterBefore = FxDriver.onFxThread(() -> controller.deckCounter.getText());
        UiSmokeAssert.assertNonBlank(cardBefore, "карта перед проверкой закрытия окна настроек");

        openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    controller.settingsWindow().scene().getRoot(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false)
            );
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек закрыто по ESC без сброса гадания",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertReadingPreserved(
                controller,
                cardBefore,
                predictionBefore,
                chatBefore,
                phaseBefore,
                slotCountBefore,
                deckCounterBefore,
                "после закрытия окна настроек по ESC"
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после ESC окна настроек");

        openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            Stage settingsStage = controller.settingsWindow().stage();
            Event.fireEvent(settingsStage, new WindowEvent(settingsStage, WindowEvent.WINDOW_CLOSE_REQUEST));
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек закрыто крестиком без сброса гадания",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertReadingPreserved(
                controller,
                cardBefore,
                predictionBefore,
                chatBefore,
                phaseBefore,
                slotCountBefore,
                deckCounterBefore,
                "после закрытия окна настроек крестиком"
        );
        FxDriver.waitForFocus(
                scene,
                controller.settingsMenu,
                "фокус вернулся на кнопку Меню после крестика окна настроек"
        );
    }

    private static void assertReadingPreserved(
            TarotController controller,
            String cardBefore,
            String predictionBefore,
            String chatBefore,
            TarotPhase phaseBefore,
            int slotCountBefore,
            String deckCounterBefore,
            String description
    ) throws Exception {
        UiSmokeAssert.assertEquals(
                cardBefore,
                FxDriver.onFxThread(() -> controller.card.getText()),
                description + ": карта"
        );
        UiSmokeAssert.assertEquals(
                predictionBefore,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                description + ": предсказание"
        );
        UiSmokeAssert.assertEquals(
                chatBefore,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                description + ": чат"
        );
        UiSmokeAssert.assertEquals(phaseBefore, FxDriver.onFxThread(controller.tarot::phase), description + ": фаза");
        UiSmokeAssert.assertEquals(
                slotCountBefore,
                FxDriver.onFxThread(controller.tarot::slotCount),
                description + ": число карт"
        );
        UiSmokeAssert.assertEquals(
                deckCounterBefore,
                FxDriver.onFxThread(() -> controller.deckCounter.getText()),
                description + ": счётчик колоды"
        );
    }

    private static void runMagicButtonsAndKeyboardFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            OracleTextService oracleService,
            KeyBindingsPreferences isolatedKeyBindingsPreferences,
            LinkOpenerRecorder linkOpenerRecorder,
            RecordingSoundEffects soundEffects,
            Path outputDirectory
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        restoreDefaultWindowSize(scene);
        FxDriver.onFxThread(() -> {
            controller.appMenu().hide();
            findButton(scene, RESET_DECK_BUTTON_SELECTOR).fire();
            return null;
        });
        FxDriver.waitUntil(
                "стартовое состояние после сброса перед магическими кнопками",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase() == TarotPhase.EMPTY
                && !controller.hasActiveReading()
                && russian
                            .deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE)
                            .equals(controller.deckCounter.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForWelcomeText(controller, oracleText);
        FxDriver.onFxThread(() -> {
            controller.questionField.requestFocus();
            return null;
        });
        FxDriver.waitForFocus(
                scene,
                controller.questionField,
                "фокус в поле вопроса до проверки недоступных экспортных кнопок"
        );
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, controller.settingsMenu, "TAB пропускает недоступные кнопки Копировать и Экспорт");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(
                scene,
                controller.questionField,
                "SHIFT+TAB пропускает недоступные кнопки Копировать и Экспорт"
        );
        FxDriver.onFxThread(() -> {
            controller.menuTrigger().requestFocus();
            return null;
        });
        FxDriver.waitForFocus(
                scene,
                controller.menuTrigger(),
                "фокус вернулся на кнопку Меню перед проверкой магических кнопок"
        );
        FxDriver.forceLayout(scene);
        waitForMagicTargets(controller, 7, MAIN_MAGIC_SLOTS, "магические кнопки главного окна");
        assertMainMagicButtons(scene, controller);
        assertClickOutsideMagicButtonsNotIntercepted(scene, controller);
        WritableImage mainMagicFrame = FxDriver.snapshot(scene);
        FxDriver.save(mainMagicFrame, outputDirectory.resolve("16-magic-main.png"));
        UiSmokeAssert.assertHasContent(mainMagicFrame, "магические кнопки главного окна");

        Point2D menuBadgeBeforeResize = FxDriver.onFxThread(() -> controller.magicButtonCenter(6).orElseThrow());
        Point2D bottomBadgeBeforeResize = FxDriver.onFxThread(() -> controller.magicButtonCenter(0).orElseThrow());
        Stage mainStage = FxDriver.onFxThread(() -> {
            if (scene.getWindow() instanceof Stage stage) {
                return stage;
            }
            throw new IllegalStateException("Сцена UI smoke не привязана к окну");
        });
        FxDriver.onFxThread(() -> {
            mainStage.setWidth(SCENE_WIDTH - 140.0);
            mainStage.setHeight(SCENE_HEIGHT - 40.0);
            return null;
        });
        FxDriver.waitUntil(
                "окно уменьшено для пересчёта магических кнопок",
                () -> FxDriver.onFxThread(() -> scene.getWidth() < SCENE_WIDTH - 80.0
                && scene.getHeight() < SCENE_HEIGHT - 15.0),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.forceLayout(scene);
        waitForMagicTargets(controller, 7, MAIN_MAGIC_SLOTS, "магические кнопки после изменения размера окна");
        assertMainMagicButtons(scene, controller);
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = requiredMagicOverlay(controller);
            Point2D menuBadgeAfterResize = overlay.buttonCenter(6).orElseThrow();
            Bounds menuBounds = boundsInScene(controller.settingsMenu);
            if (Math.abs(menuBadgeAfterResize.getX() - (menuBounds.getMinX() + menuBounds.getWidth() * 0.5)) > LAYOUT_TOLERANCE_PIXELS) {
                throw new IllegalStateException("Магическая кнопка меню не пересчитала X после resize");
            }
            if (menuBadgeAfterResize.getY() <= menuBounds.getMaxY()) {
                throw new IllegalStateException("Магическая кнопка меню должна быть под кнопкой Меню");
            }
            if (Math.abs(menuBadgeAfterResize.getX() - menuBadgeBeforeResize.getX()) < 1.0) {
                throw new IllegalStateException("Магическая кнопка меню не сдвинулась после изменения ширины окна");
            }
            Point2D questionBadgeAfterResize = overlay.buttonCenter(5).orElseThrow();
            Bounds questionBoundsAfter = boundsInScene(controller.questionField);
            if (Math.abs(
                    questionBadgeAfterResize.getX() - (questionBoundsAfter.getMinX()
                    + questionBoundsAfter.getWidth() * 0.5)
            ) > LAYOUT_TOLERANCE_PIXELS) {
                throw new IllegalStateException(
                        "Магическая кнопка поля вопроса не пересчитала X после изменения размера окна"
                );
            }
            Point2D bottomBadgeAfterResize = overlay.buttonCenter(0).orElseThrow();
            if (bottomBadgeAfterResize.getY() >= bottomBadgeBeforeResize.getY() - 5.0) {
                throw new IllegalStateException(
                        "Магические кнопки нижней панели не сдвинулись после изменения высоты окна: "
                        + bottomBadgeBeforeResize
                        + " -> "
                        + bottomBadgeAfterResize
                );
            }
            return null;
        });
        restoreDefaultWindowSize(scene);
        waitForMagicTargets(controller, 7, MAIN_MAGIC_SLOTS, "главные кнопки после восстановления размера окна");
        assertMainMagicButtons(scene, controller);

        double centerYBeforeBob = FxDriver.onFxThread(() -> controller.magicButtonCenter(0).orElseThrow().getY());
        Thread.sleep(MAGIC_BOB_DELAY_MS);
        double centerYAfterBob = FxDriver.onFxThread(() -> controller.magicButtonCenter(0).orElseThrow().getY());
        if (Math.abs(centerYAfterBob - centerYBeforeBob) < 0.05) {
            throw new IllegalStateException("Магическая кнопка не левитирует: y не изменился");
        }

        long clicksBeforeMagicMouseClick = countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        fireMagicButtonMouseClick(scene, controller, 2);
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        UiSmokeAssert.assertEquals(
                clicksBeforeMagicMouseClick + 1,
                countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "клик по магической кнопке запускает ровно одно действие без двойного звука"
        );
        waitForMagicTargets(controller, 3, THREE_CARD_MAGIC_SLOTS, "кнопки над обложками трёх карт");
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = requiredMagicOverlay(controller);
            for (int slotIndex = 0; slotIndex < THREE_CARD_COUNT; slotIndex++) {
                Bounds slotBounds = controller.tarot.slotBoundsInScene(slotIndex);
                Point2D center = overlay.buttonCenter(slotIndex).orElseThrow();
                if (Math.abs(center.getX() - (slotBounds.getMinX() + slotBounds.getWidth() * 0.5)) > 0.5) {
                    throw new IllegalStateException("Кнопка слота " + slotIndex + " не над центром обложки");
                }
                if (center.getY() >= slotBounds.getMinY() - MagicButtonLayout.BOB_AMPLITUDE) {
                    throw new IllegalStateException("Кнопка слота " + slotIndex + " не над верхней гранью обложки");
                }
                if (slotIndex > 0) {
                    Point2D previousCenter = overlay.buttonCenter(slotIndex - 1).orElseThrow();
                    if (previousCenter.getX() >= center.getX()) {
                        throw new IllegalStateException("Кнопки над обложками не упорядочены слева направо");
                    }
                }
            }
            return null;
        });
        WritableImage cardMagicFrame = FxDriver.snapshot(scene);
        FxDriver.save(cardMagicFrame, outputDirectory.resolve("16-magic-cards.png"));
        UiSmokeAssert.assertHasContent(cardMagicFrame, "магические кнопки над обложками карт");

        FxDriver.onFxThread(() -> {
            controller.settingsMenu.requestFocus();
            return null;
        });
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вне поля ввода перед магической клавишей");
        long picksBeforeMagicKey = countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT);
        long flipsBeforeMagicKey = countEvents(soundEffects, RecordingSoundEffects.CARD_FLIP_EVENT);
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT2, false);
        FxDriver.waitUntil(
                "во время переворота кнопки остаются над оставшимися обложками",
                () -> FxDriver.onFxThread(() -> {
                    if (controller.tarot.phase() != TarotPhase.REVEALING
                    || controller.tarot.slotState(1) != SlotRevealState.REVEALING) {
                        return false;
                    }
                    MagicButtonOverlay overlay = requiredMagicOverlay(controller);
                    overlay.refreshNow();
                    return overlay.visibleSlotIndices().equals(List.of(0, 2))
                    && overlay.buttonSymbol(0).map("1"::equals).orElse(false)
                    && overlay.buttonSymbol(2).map("3"::equals).orElse(false);
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        long picksDuringReveal = countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT);
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT3, false);
        UiSmokeAssert.assertEquals(
                picksDuringReveal,
                countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT),
                "магическая клавиша во время переворота не выбирает другую обложку"
        );
        waitForRevealedAndAwaiting(controller, 1);
        FxDriver.waitUntil(
                "подпись позиции после выбора средней карты",
                () -> positionLabels(scene).size() == 1,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                picksBeforeMagicKey + 1,
                countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT),
                "магическая клавиша выбирает карту одним действием"
        );
        UiSmokeAssert.assertEquals(
                flipsBeforeMagicKey + 1,
                countEvents(soundEffects, RecordingSoundEffects.CARD_FLIP_EVENT),
                "магическая клавиша запускает один переворот"
        );
        waitForMagicTargets(controller, 2, List.of(0, 2), "оставшиеся обложки сохраняют номера слотов 0 и 2");
        assertNoMagicButtonOverlapsLabels(scene, controller, "после выбора средней карты");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "счётчик после выбора средней карты магической клавишей"
        );
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT3, false);
        waitForRevealedAndAwaiting(controller, 2);
        waitForMagicTargets(controller, 1, List.of(0), "после выбора правой карты остаётся слот 0");
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT1, false);
        FxDriver.waitUntil(
                "завершение расклада тремя магическими клавишами",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase() == TarotPhase.COMPLETE),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForMagicTargets(controller, 9, COMPLETED_READING_MAGIC_SLOTS, "главный контекст после завершения расклада");
        FxDriver.onFxThread(() -> {
            assertExportMagicSlotsInFx(controller);
            return null;
        });
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 3, FULL_DECK_SIZE),
                "счётчик после завершённого расклада магическими клавишами"
        );

        long clicksBeforeKeyboardSpread = countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT3, false);
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        UiSmokeAssert.assertEquals(
                clicksBeforeKeyboardSpread + 1,
                countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "магическая клавиша запускает расклад без двойного звука"
        );
        waitForMagicTargets(controller, 3, THREE_CARD_MAGIC_SLOTS, "обложки перед отменой гадания");
        long picksBeforeCancel = countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT);
        fireMagicButtonMouseClick(scene, controller, 0);
        waitForRevealedAndAwaiting(controller, 0);
        UiSmokeAssert.assertEquals(
                picksBeforeCancel + 1,
                countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT),
                "клик по магической кнопке обложки выбирает карту без двойного действия"
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 4, FULL_DECK_SIZE),
                "счётчик перед отменой активного гадания"
        );
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "отмена активного гадания по ESC",
                () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()
                && controller.tarot.phase() == TarotPhase.EMPTY
                && controller.tarot.slotCount() == 0),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForMagicTargets(controller, 7, MAIN_MAGIC_SLOTS, "главные кнопки после отмены гадания");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 4, FULL_DECK_SIZE),
                "отмена гадания не сбрасывает колоду"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals("", controller.card.getText(), "область карт очищена отменой");
            UiSmokeAssert.assertEquals("", controller.prediction.getText(), "предсказание очищено отменой");
            UiSmokeAssert.assertEquals("", controller.questionField.getText(), "поле вопроса очищено отменой");
            UiSmokeAssert.assertEquals(
                    russian.questionPlaceholder(),
                    controller.questionField.getPromptText(),
                    "подсказка вопроса сброшена"
            );
            return null;
        });
        waitForWelcomeText(controller, oracleText);
        Thread.sleep(CANCEL_STALE_CALLBACK_DELAY_MS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    "",
                    controller.card.getText(),
                    "запоздавший колбэк не вернул название карты после отмены"
            );
            UiSmokeAssert.assertEquals(
                    "",
                    controller.prediction.getText(),
                    "запоздавший колбэк не вернул предсказание после отмены"
            );
            UiSmokeAssert.assertEquals(TarotPhase.EMPTY, controller.tarot.phase(), "фаза сцены карт после отмены");
            return null;
        });

        FxDriver.fireSceneKey(scene, KeyCode.DIGIT1, false);
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        waitForMagicTargets(controller, 1, List.of(0), "обложка нового расклада после отмены");
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT1, false);
        FxDriver.waitUntil(
                "завершение нового расклада после отмены",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase() == TarotPhase.COMPLETE),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта после отмены и нового расклада"
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 5, FULL_DECK_SIZE),
                "новый расклад после отмены вытянул ровно одну карту"
        );
        waitForMagicTargets(controller, 9, COMPLETED_READING_MAGIC_SLOTS, "главный контекст перед меню");

        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "меню открыто по ESC в главном окне",
                () -> FxDriver.onFxThread(() -> controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.forceLayout(scene);
        waitForMagicTargets(controller, 0, List.of(), "в открытом меню нет магических кнопок");
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = requiredMagicOverlay(controller);
            if (overlay.buttonCenter(6).isPresent()) {
                throw new IllegalStateException("Кнопка Меню не должна получать магическую кнопку");
            }
            return null;
        });
        List<Button> itemButtons = FxDriver.onFxThread(() -> controller.appMenu().itemButtons());
        FxDriver.waitForFocus(scene, itemButtons.get(0), "фокус на первом пункте открытого меню");
        FxDriver.fireSceneKey(scene, KeyCode.DOWN, false);
        FxDriver.waitForFocus(scene, itemButtons.get(1), "стрелка вниз перевела фокус на пункт История");
        FxDriver.fireSceneKey(scene, KeyCode.UP, false);
        FxDriver.waitForFocus(scene, itemButtons.get(0), "стрелка вверх вернула фокус на пункт Настройки");
        for (int step = 0; step < 5; step++) {
            FxDriver.fireSceneKey(scene, KeyCode.DOWN, false);
        }
        FxDriver.waitForFocus(scene, itemButtons.get(5), "стрелки вниз дошли до пункта Email");
        WritableImage classicMenuFrame = FxDriver.snapshot(scene);
        FxDriver.save(classicMenuFrame, outputDirectory.resolve("16-menu-classic.png"));
        UiSmokeAssert.assertHasContent(classicMenuFrame, "классическое меню без магических кнопок");
        int openedLinksBeforeKeyboardLink = linkOpenerRecorder.openedLocations().size();
        long clicksBeforeKeyboardLink = countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        FxDriver.fireSceneKey(scene, KeyCode.ENTER, false);
        FxDriver.waitUntil(
                "меню закрыто после выбора ссылки классической клавиатурной навигацией",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                openedLinksBeforeKeyboardLink + 1,
                linkOpenerRecorder.openedLocations().size(),
                "клавиатурная навигация открыла ровно одну ссылку"
        );
        UiSmokeAssert.assertEquals(
                ExternalLink.EMAIL.url(),
                linkOpenerRecorder.openedLocations().getLast(),
                "клавиатурная навигация выбрала пункт Email"
        );
        UiSmokeAssert.assertEquals(
                clicksBeforeKeyboardLink + 1,
                countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "выбор пункта меню клавиатурой вызвал один звук клика"
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус возвращён кнопке меню после выбора ссылки");
        waitForMagicTargets(controller, 9, COMPLETED_READING_MAGIC_SLOTS, "главный контекст после выбора ссылки");

        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "меню открыто перед закрытием по ESC",
                () -> FxDriver.onFxThread(() -> controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForMagicTargets(controller, 0, List.of(), "в меню перед закрытием по ESC нет магических кнопок");
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "меню закрыто по ESC",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус возвращён кнопке меню после ESC");
        waitForMagicTargets(controller, 9, COMPLETED_READING_MAGIC_SLOTS, "главный контекст после закрытия меню");

        FxDriver.onFxThread(() -> {
            controller.settingsMenu.requestFocus();
            return null;
        });
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус на кнопке меню перед TAB");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, controller.fullDeckOneButton, "TAB перевёл фокус на первую кнопку");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(scene, controller.settingsMenu, "SHIFT+TAB вернул фокус на кнопку меню");
        for (int step = 0; step < 5; step++) {
            FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        }
        FxDriver.waitForFocus(scene, controller.resetDeckButton, "TAB дошли до кнопки сброса колоды");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, controller.questionField, "TAB перевёл фокус в поле вопроса");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, controller.copyPredictionButton, "TAB перевёл фокус на кнопку Копировать");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, controller.exportPredictionButton, "TAB перевёл фокус на кнопку Экспорт");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        FxDriver.waitForFocus(scene, controller.settingsMenu, "TAB циклически вернул фокус на кнопку меню");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(scene, controller.exportPredictionButton, "SHIFT+TAB вернул фокус на кнопку Экспорт");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(scene, controller.copyPredictionButton, "SHIFT+TAB вернул фокус на кнопку Копировать");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        FxDriver.waitForFocus(scene, controller.questionField, "SHIFT+TAB циклически вернул фокус в поле вопроса");

        FxDriver.onFxThread(() -> {
            controller.questionField.clear();
            return null;
        });
        long clicksBeforeQuestionDigit = countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        FxDriver.fireKeyPressAt(controller.questionField, KeyCode.DIGIT2, false);
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    controller.questionField,
                    new KeyEvent(KeyEvent.KEY_TYPED, "2", "2", KeyCode.UNDEFINED, false, false, false, false)
            );
            return null;
        });
        UiSmokeAssert.assertEquals(
                "2",
                FxDriver.onFxThread(() -> controller.questionField.getText()),
                "цифра вводится в поле вопроса"
        );
        UiSmokeAssert.assertEquals(
                clicksBeforeQuestionDigit,
                countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "магическая клавиша в поле вопроса не запускает действие"
        );
        FxDriver.onFxThread(() -> {
            controller.questionField.setText(QUESTION);
            controller.questionField.requestFocus();
            controller.questionField.positionCaret(controller.questionField.getText().length());
            return null;
        });
        FxDriver.waitForFocus(scene, controller.questionField, "фокус в поле вопроса перед ENTER");
        FxDriver.fireKeyPressAt(controller.questionField, KeyCode.ENTER, false);
        FxDriver.waitUntil(
                "ENTER в поле вопроса отправил вопрос",
                () -> FxDriver.onFxThread(() -> controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "отмена вопроса по ESC",
                () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()
                && controller.tarot.phase() == TarotPhase.EMPTY),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForMagicTargets(controller, 7, MAIN_MAGIC_SLOTS, "главный контекст после отмены вопроса");

        FxDriver.onFxThread(() -> {
            controller.settingsMenu.requestFocus();
            return null;
        });
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "меню открыто перед открытием настроек клавиатурой",
                () -> FxDriver.onFxThread(() -> controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.forceLayout(scene);
        waitForMagicTargets(controller, 0, List.of(), "в меню перед открытием настроек нет магических кнопок");
        List<Button> menuItemsForSettings = FxDriver.onFxThread(() -> controller.appMenu().itemButtons());
        FxDriver.waitForFocus(scene, menuItemsForSettings.get(0), "фокус на пункте Настройки перед ENTER");
        long clicksBeforeMenuSettings = countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        FxDriver.fireSceneKey(scene, KeyCode.ENTER, false);
        FxDriver.waitUntil(
                "окно настроек открыто клавишей подтверждения пункта Настройки",
                () -> FxDriver.onFxThread(() -> controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                clicksBeforeMenuSettings + 1,
                countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "выбор пункта Настройки клавиатурой вызвал один звук"
        );
        waitForMagicTargets(controller, 0, List.of(), "окно настроек скрывает магические кнопки главного окна");
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            return null;
        });
        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        pressSettingsKey(controller, KeyCode.Q);
        KeyBindings rebound = KeyBindings.defaults().withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        UiSmokeAssert.assertEquals(
                rebound,
                isolatedKeyBindingsPreferences.load(),
                "новая клавиша магического слота сохранена"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(rebound, controller.keyBindings(), "новая раскладка применена сразу");
            return null;
        });
        pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто после переназначения клавиши",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForMagicTargets(controller, 7, MAIN_MAGIC_SLOTS, "главный контекст после закрытия окна настроек");
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = requiredMagicOverlay(controller);
            UiSmokeAssert.assertEquals(
                    "Q",
                    overlay.buttonSymbol(0).orElseThrow(),
                    "символ магической кнопки обновился после переназначения"
            );
            return null;
        });
        long clicksBeforeOldKey = countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT1, false);
        Thread.sleep(PRESS_SETTLE_DELAY_MS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.hasActiveReading(),
                    "старая клавиша магического слота освобождена"
            );
            UiSmokeAssert.assertEquals(
                    clicksBeforeOldKey,
                    countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                    "старая клавиша не запускает действие"
            );
            return null;
        });
        FxDriver.fireSceneKey(scene, KeyCode.Q, false);
        FxDriver.waitUntil(
                "новая клавиша магического слота запустила расклад",
                () -> FxDriver.onFxThread(() -> controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "отмена расклада после проверки новой клавиши",
                () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()
                && controller.tarot.phase() == TarotPhase.EMPTY),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            controller.onKeyBindingsChanged(KeyBindings.defaults());
            return null;
        });
        waitForMagicTargets(controller, 7, MAIN_MAGIC_SLOTS, "главный контекст после сброса раскладки клавиш");
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = requiredMagicOverlay(controller);
            UiSmokeAssert.assertEquals(
                    "1",
                    overlay.buttonSymbol(0).orElseThrow(),
                    "символ кнопки вернулся после сброса раскладки"
            );
            return null;
        });
        runReboundDefaultKeysInMainFlow(scene, controller, isolatedKeyBindingsPreferences);
    }

    private static void runReboundDefaultKeysInMainFlow(
            Scene scene,
            TarotController controller,
            KeyBindingsPreferences isolatedKeyBindingsPreferences
    ) throws Exception {
        KeyBindings focusOnFunctionKey = KeyBindings.defaults().withKey(KeyBindingAction.FOCUS_TRAVERSAL, KeyCode.F1);
        FxDriver.onFxThread(() -> {
            controller.onKeyBindingsChanged(focusOnFunctionKey);
            controller.menuTrigger().requestFocus();
            return null;
        });
        FxDriver.waitForFocus(scene, controller.menuTrigger(), "фокус на кнопке Меню перед переназначенным TAB");
        FxDriver.fireSceneKey(scene, KeyCode.TAB, false);
        Thread.sleep(PRESS_SETTLE_DELAY_MS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    controller.menuTrigger(),
                    scene.getFocusOwner(),
                    "старый TAB не переводит фокус после переназначения перехода фокуса на F1"
            );
            return null;
        });
        FxDriver.fireSceneKey(scene, KeyCode.TAB, true);
        Thread.sleep(PRESS_SETTLE_DELAY_MS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    controller.menuTrigger(),
                    scene.getFocusOwner(),
                    "старый SHIFT+TAB не переводит фокус после переназначения перехода фокуса на F1"
            );
            return null;
        });
        FxDriver.fireSceneKey(scene, KeyCode.F1, false);
        FxDriver.waitForFocus(scene, controller.fullDeckOneButton, "F1 перевёл фокус на первую кнопку");
        FxDriver.fireSceneKey(scene, KeyCode.F1, true);
        FxDriver.waitForFocus(scene, controller.menuTrigger(), "SHIFT+F1 вернул фокус на кнопку Меню");

        KeyBindings confirmOnFunctionKey = KeyBindings.defaults().withKey(KeyBindingAction.CONFIRM, KeyCode.F2);
        FxDriver.onFxThread(() -> {
            controller.onKeyBindingsChanged(confirmOnFunctionKey);
            controller.fullDeckOneButton.requestFocus();
            return null;
        });
        FxDriver.waitForFocus(scene, controller.fullDeckOneButton, "фокус на кнопке перед проверкой старого ENTER");
        FxDriver.fireKeyPressAt(controller.fullDeckOneButton, KeyCode.ENTER, false);
        Thread.sleep(PRESS_SETTLE_DELAY_MS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.hasActiveReading(),
                    "старый ENTER не активирует кнопку после переназначения подтверждения на F2"
            );
            UiSmokeAssert.assertEquals(TarotPhase.EMPTY, controller.tarot.phase(), "старый ENTER не запускает расклад");
            return null;
        });
        FxDriver.fireSceneKey(scene, KeyCode.F2, false);
        FxDriver.waitUntil(
                "F2 активировал кнопку подтверждения",
                () -> FxDriver.onFxThread(() -> controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "отмена расклада после проверки F2",
                () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()
                && controller.tarot.phase() == TarotPhase.EMPTY),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            controller.onKeyBindingsChanged(KeyBindings.defaults());
            return null;
        });
        UiSmokeAssert.assertEquals(
                KeyBindings.defaults(),
                isolatedKeyBindingsPreferences.load(),
                "раскладка по умолчанию восстановлена после проверки F1 и F2"
        );
        waitForMagicTargets(controller, 7, MAIN_MAGIC_SLOTS, "главный контекст после проверки F1 и F2");
    }

    private static void runSettingsMagicAndKeyboardFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            KeyBindingsPreferences isolatedKeyBindingsPreferences,
            GraphicsSettingsPreferences isolatedGraphicsPreferences
    ) throws Exception {
        KeyBindings defaults = KeyBindings.defaults();
        UiSmokeAssert.assertEquals(
                defaults,
                isolatedKeyBindingsPreferences.load(),
                "раскладка клавиш по умолчанию перед сценарием окна настроек"
        );
        UiSmokeAssert.assertEquals(
                GraphicsSettings.defaults(),
                isolatedGraphicsPreferences.load(),
                "настройки графики по умолчанию перед сценарием окна настроек"
        );
        openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            UiSmokeAssert.assertEquals(true, settingsWindow.isShowing(), "окно настроек открыто для сценария");
            if (settingsWindow.scene().getRoot().lookup("#" + MagicButtonOverlay.CANVAS_ID) != null) {
                throw new IllegalStateException("В окне настроек не должно быть Canvas магических кнопок");
            }
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            return null;
        });
        waitForMagicTargets(controller, 0, List.of(), "окно настроек скрывает магические кнопки главного окна");
        selectLanguage(controller, InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "русский язык перед сценарием окна настроек"
        );
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.SOUND);
            return null;
        });
        Scene settingsScene = controller.settingsWindow().scene();
        Node soundTabHeader = FxDriver.onFxThread(() -> controller.settingsWindow().tabHeader(SettingsTab.SOUND));
        Node graphicsTabHeader = FxDriver.onFxThread(() -> controller.settingsWindow().tabHeader(SettingsTab.GRAPHICS));
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().tabPane().requestFocus();
            return null;
        });
        FxDriver.fireSettingsKey(controller, KeyCode.TAB, false);
        FxDriver.waitForFocus(settingsScene, soundTabHeader, "TAB перевёл фокус на вкладку Звук");
        UiSmokeAssert.assertEquals(
                true,
                FxDriver.onFxThread(soundTabHeader::isFocused),
                "вкладка Звук показывает видимый фокус"
        );
        FxDriver.onFxThread(() -> {
            Node focusIndicator = soundTabHeader.lookup(".focus-indicator");
            if (focusIndicator != null && focusIndicator.getOpacity() > 0.01) {
                throw new IllegalStateException(
                        "У активной вкладки остался стандартный внутренний focus-indicator: opacity=" + focusIndicator.getOpacity()
                );
            }
            return null;
        });
        FxDriver.fireSettingsKey(controller, KeyCode.TAB, false);
        FxDriver.waitForFocus(settingsScene, graphicsTabHeader, "TAB перевёл фокус на вкладку Графика");
        FxDriver.fireSettingsKey(controller, KeyCode.TAB, true);
        FxDriver.waitForFocus(settingsScene, soundTabHeader, "SHIFT+TAB вернул фокус на вкладку Звук");
        FxDriver.fireSettingsKey(controller, KeyCode.TAB, false);
        FxDriver.waitForFocus(settingsScene, graphicsTabHeader, "TAB снова перевёл фокус на вкладку Графика");
        FxDriver.fireSettingsKey(controller, KeyCode.ENTER, false);
        FxDriver.waitUntil(
                "CONFIRM выбрал вкладку Графика",
                () -> FxDriver.onFxThread(() -> controller
                    .settingsWindow()
                    .tabPane()
                    .getSelectionModel()
                    .getSelectedIndex() == SettingsTab.GRAPHICS.ordinal()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            assertGraphicsSectionOrderInFx(controller);
            assertGraphicsSectionsVerticalOrderInFx(controller);
            ScrollPane graphicsScroll = settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
            UiSmokeAssert.assertEquals(0.0, graphicsScroll.getVvalue(), "вкладка Графика открыта с начала секции Окно");
            assertNodeVisibleInScrollPaneInFx(
                    graphicsScroll,
                    labelInFx(controller, SettingsWindow.WINDOW_SECTION_CAPTION_ID),
                    "секция Окно при открытии вкладки Графика"
            );
            assertNodeVisibleInScrollPaneInFx(
                    graphicsScroll,
                    settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_MAXIMIZED_ID),
                    "переключатель Максимизировано при открытии вкладки Графика"
            );
            return null;
        });
        setSettingsStageHeight(controller, 480.0);
        FxDriver.onFxThread(() -> {
            ScrollPane graphicsScroll = settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
            graphicsScroll.setVvalue(0.0);
            return null;
        });
        FxDriver.waitUntil(
                "содержимое вкладки Графика прокручивается",
                () -> FxDriver.onFxThread(() -> isScrollableInFx(
                        settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS)
                )),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        pressSettingsKey(controller, KeyCode.PAGE_DOWN);
        Thread.sleep(60);
        double graphicsMiddleScroll =
                FxDriver.onFxThread(() -> settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS).getVvalue());
        FxDriver.waitUntil(
                "Page Down плавно прокрутил вкладку Графика",
                () -> FxDriver.onFxThread(() -> settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS).getVvalue() > 0.05),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        Thread.sleep(250);
        double graphicsBottomScroll =
                FxDriver.onFxThread(() -> settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS).getVvalue());
        if (graphicsMiddleScroll <= 0.0 || graphicsMiddleScroll >= graphicsBottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Down прокрутил вкладку Графика не плавно: middle=" + graphicsMiddleScroll + ", end=" + graphicsBottomScroll
            );
        }
        pressSettingsKey(controller, KeyCode.PAGE_UP);
        Thread.sleep(60);
        double graphicsMiddleUpScroll =
                FxDriver.onFxThread(() -> settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS).getVvalue());
        FxDriver.waitUntil(
                "Page Up плавно прокрутил вкладку Графика вверх",
                () -> FxDriver.onFxThread(() -> settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS).getVvalue() < 0.05),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        if (graphicsMiddleUpScroll <= 0.0 || graphicsMiddleUpScroll >= graphicsBottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Up прокрутил вкладку Графика не плавно: middle=" + graphicsMiddleUpScroll + ", start=" + graphicsBottomScroll
            );
        }
        FxDriver.onFxThread(() -> {
            settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS).setVvalue(0.0);
            return null;
        });
        focusSettingsNodeByTraversal(
                controller,
                sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID),
                30,
                "TAB дошёл до размера магических кнопок в прокручиваемой вкладке Графика"
        );
        FxDriver.waitUntil(
                "фокус на нижнем контроле прокрутил вкладку Графика к нему",
                () -> FxDriver.onFxThread(() -> {
                    ScrollPane graphicsScroll = settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
                    Node focusOwner = controller.settingsWindow().scene().getFocusOwner();
                    return graphicsScroll.getVvalue() > 0.05
                    && isNodeVisibleInScrollPaneInFx(graphicsScroll, focusOwner);
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_MAXIMIZED_ID).requestFocus();
            return null;
        });
        FxDriver.waitUntil(
                "программный фокус вернул прокрутку вкладки Графика к секции Окно",
                () -> FxDriver.onFxThread(() -> {
                    ScrollPane graphicsScroll = settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
                    return graphicsScroll.getVvalue() < 0.05
                    && isNodeVisibleInScrollPaneInFx(
                            graphicsScroll,
                            labelInFx(controller, SettingsWindow.WINDOW_SECTION_CAPTION_ID)
                    );
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            ScrollPane graphicsScroll = settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
            graphicsScroll.setVvalue(1.0);
            controller.settingsWindow().selectTab(SettingsTab.SOUND);
            controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
            return null;
        });
        FxDriver.onFxThread(() -> {
            ScrollPane graphicsScroll = settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
            UiSmokeAssert.assertEquals(
                    0.0,
                    graphicsScroll.getVvalue(),
                    "переключение вкладок сбрасывает прокрутку Графики к секции Окно"
            );
            assertNodeVisibleInScrollPaneInFx(
                    graphicsScroll,
                    labelInFx(controller, SettingsWindow.WINDOW_SECTION_CAPTION_ID),
                    "секция Окно после возврата на вкладку Графика"
            );
            return null;
        });
        setSettingsStageHeight(controller, 680.0);

        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            CheckBox particlesToggle = settingsCheckBoxInFx(controller, SettingsWindow.PARTICLES_TOGGLE_ID);
            CheckBox magicButtonsToggle = settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID);
            Slider sizeSlider = sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID);
            UiSmokeAssert.assertEquals(russian.particlesLabel(), particlesToggle.getText(), "подпись частиц");
            UiSmokeAssert.assertEquals(
                    russian.magicButtonsLabel(),
                    magicButtonsToggle.getText(),
                    "подпись магических кнопок"
            );
            UiSmokeAssert.assertEquals(
                    russian.magicButtonsSizeLabel(),
                    labelInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_CAPTION_ID).getText(),
                    "подпись размера магических кнопок"
            );
            UiSmokeAssert.assertEquals(
                    "100%",
                    labelInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_VALUE_ID).getText(),
                    "значение размера магических кнопок по умолчанию"
            );
            UiSmokeAssert.assertEquals(true, magicButtonsToggle.isSelected(), "магические кнопки включены по умолчанию");
            if (Math.abs(sizeSlider.getValue() - 100.0) > 0.001) {
                throw new IllegalStateException("Размер магических кнопок по умолчанию должен быть 100%");
            }
            return null;
        });
        FxDriver.onFxThread(() -> {
            settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID).fire();
            return null;
        });
        GraphicsSettings hiddenMagic = GraphicsSettings.defaults().withMagicButtonsVisible(false);
        UiSmokeAssert.assertEquals(
                hiddenMagic,
                controller.graphicsSettings(),
                "выключение магических кнопок применено сразу"
        );
        UiSmokeAssert.assertEquals(
                hiddenMagic,
                isolatedGraphicsPreferences.load(),
                "выключение магических кнопок сохранено"
        );
        FxDriver.onFxThread(() -> {
            sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID).setValue(125.0);
            return null;
        });
        GraphicsSettings hiddenAndLarge = hiddenMagic.withMagicButtonsSizePercent(125);
        UiSmokeAssert.assertEquals(
                hiddenAndLarge,
                controller.graphicsSettings(),
                "размер магических кнопок применён сразу"
        );
        UiSmokeAssert.assertEquals(
                hiddenAndLarge,
                isolatedGraphicsPreferences.load(),
                "размер магических кнопок сохранён"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    "125%",
                    labelInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_VALUE_ID).getText(),
                    "значение размера магических кнопок обновилось"
            );
            return null;
        });
        selectLanguage(controller, InterfaceLanguage.EN);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.GRAPHICS);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            UiSmokeAssert.assertEquals(
                    english.magicButtonsLabel(),
                    settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID).getText(),
                    "английская подпись магических кнопок"
            );
            UiSmokeAssert.assertEquals(
                    english.magicButtonsSizeLabel(),
                    labelInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_CAPTION_ID).getText(),
                    "английская подпись размера магических кнопок"
            );
            return null;
        });
        selectLanguage(controller, InterfaceLanguage.RU);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.GRAPHICS);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            UiSmokeAssert.assertEquals(
                    russian.magicButtonsLabel(),
                    settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID).getText(),
                    "русская подпись магических кнопок после возврата языка"
            );
            return null;
        });
        pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто ESC перед проверкой скрытых магических кнопок",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню");
        waitForMagicTargets(controller, 0, List.of(), "скрытые магические кнопки главного окна");
        FxDriver.onFxThread(() -> {
            controller.settingsMenu.requestFocus();
            return null;
        });
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT1, false);
        Thread.sleep(PRESS_SETTLE_DELAY_MS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.hasActiveReading(),
                    "скрытые магические кнопки не срабатывают по клавише"
            );
            return null;
        });

        openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.GRAPHICS);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID).fire();
            sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID).setValue(140.0);
            return null;
        });
        GraphicsSettings visibleAndLarge = GraphicsSettings.defaults().withMagicButtonsSizePercent(140);
        UiSmokeAssert.assertEquals(
                visibleAndLarge,
                controller.graphicsSettings(),
                "включение и размер магических кнопок применены"
        );
        UiSmokeAssert.assertEquals(visibleAndLarge, isolatedGraphicsPreferences.load(), "включение и размер сохранены");
        pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто после включения магических кнопок",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForMagicTargets(controller, 7, MAIN_MAGIC_SLOTS, "магические кнопки с увеличенным размером");
        FxDriver.onFxThread(() -> {
            double expectedRadius = MagicButtonLayout.BUTTON_RADIUS * 1.4;
            if (Math.abs(controller.magicOverlay().buttonRadius() - expectedRadius) > 0.001) {
                throw new IllegalStateException(
                        "Радиус магических кнопок должен вырасти на 40%: ожидалось "
                        + expectedRadius
                        + ", получено "
                        + controller.magicOverlay().buttonRadius()
                );
            }
            return null;
        });

        openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.GRAPHICS);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID).setValue(100.0);
            settingsWindow.selectTab(SettingsTab.CONTROLS);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            return null;
        });
        UiSmokeAssert.assertEquals(
                GraphicsSettings.defaults(),
                isolatedGraphicsPreferences.load(),
                "размер магических кнопок возвращён к 100%"
        );
        FxDriver.waitUntil(
                "список управления прокручиваем",
                () -> FxDriver.onFxThread(() -> {
                    SettingsWindow settingsWindow = controller.settingsWindow();
                    Node scrollNode = settingsWindow.findNodeById(SettingsWindow.CONTROLS_SCROLL_ID);
                    if (!(scrollNode instanceof ScrollPane scrollPane)) {
                        return false;
                    }
                    Node content = scrollPane.getContent();
                    return scrollPane.getViewportBounds().getHeight() > 0.0
                    && content != null
                    && content.getBoundsInLocal().getHeight() > scrollPane.getViewportBounds().getHeight() + 5.0;
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            ScrollPane scrollPane =
                    (ScrollPane) controller.settingsWindow().findNodeById(SettingsWindow.CONTROLS_SCROLL_ID);
            scrollPane.setVvalue(0.0);
            return null;
        });
        pressSettingsKey(controller, KeyCode.PAGE_DOWN);
        Thread.sleep(60);
        double controlsMiddleScroll = FxDriver.onFxThread(() -> ((ScrollPane) controller
            .settingsWindow()
            .findNodeById(SettingsWindow.CONTROLS_SCROLL_ID))
            .getVvalue());
        FxDriver.waitUntil(
                "Page Down плавно прокрутил список управления",
                () -> FxDriver.onFxThread(() -> ((ScrollPane) controller
                    .settingsWindow()
                    .findNodeById(SettingsWindow.CONTROLS_SCROLL_ID))
                    .getVvalue() > 0.05),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        Thread.sleep(250);
        double controlsBottomScroll = FxDriver.onFxThread(() -> ((ScrollPane) controller
            .settingsWindow()
            .findNodeById(SettingsWindow.CONTROLS_SCROLL_ID))
            .getVvalue());
        if (controlsMiddleScroll <= 0.0 || controlsMiddleScroll >= controlsBottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Down прокрутил список управления не плавно: middle=" + controlsMiddleScroll + ", end=" + controlsBottomScroll
            );
        }
        pressSettingsKey(controller, KeyCode.PAGE_UP);
        Thread.sleep(60);
        double controlsMiddleUpScroll = FxDriver.onFxThread(() -> ((ScrollPane) controller
            .settingsWindow()
            .findNodeById(SettingsWindow.CONTROLS_SCROLL_ID))
            .getVvalue());
        FxDriver.waitUntil(
                "Page Up плавно прокрутил список управления вверх",
                () -> FxDriver.onFxThread(() -> ((ScrollPane) controller
                    .settingsWindow()
                    .findNodeById(SettingsWindow.CONTROLS_SCROLL_ID))
                    .getVvalue() < 0.05),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        if (controlsMiddleUpScroll <= 0.0 || controlsMiddleUpScroll >= controlsBottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Up прокрутил список управления не плавно: middle=" + controlsMiddleUpScroll + ", start=" + controlsBottomScroll
            );
        }

        FxDriver.onFxThread(() -> {
            ScrollPane scrollPane =
                    (ScrollPane) controller.settingsWindow().findNodeById(SettingsWindow.CONTROLS_SCROLL_ID);
            scrollPane.setVvalue(0.0);
            return null;
        });
        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        pressSettingsKey(controller, KeyCode.PAGE_DOWN);
        KeyBindings pageDownRebound = defaults.withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.PAGE_DOWN);
        UiSmokeAssert.assertEquals(
                pageDownRebound,
                controller.keyBindings(),
                "Page Down в режиме захвата назначается клавишей, а не прокручивает список"
        );
        FxDriver.onFxThread(() -> {
            ScrollPane scrollPane =
                    (ScrollPane) controller.settingsWindow().findNodeById(SettingsWindow.CONTROLS_SCROLL_ID);
            UiSmokeAssert.assertEquals(0.0, scrollPane.getVvalue(), "захват Page Down не прокрутил список");
            settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(defaults, controller.keyBindings(), "сброс после захвата Page Down");

        Node backKeyButton = FxDriver.onFxThread(() -> controlsKeyButtonInFx(controller, KeyBindingAction.BACK));
        focusSettingsNodeByTraversal(controller, backKeyButton, 30, "TAB дошёл до действия Назад");
        FxDriver.fireSettingsKey(controller, KeyCode.ENTER, false);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    russian.keyBindingCapturePrompt(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.BACK).getText(),
                    "CONFIRM запустил захват клавиши Назад"
            );
            return null;
        });
        FxDriver.fireSettingsKey(controller, KeyCode.B, false);
        KeyBindings backRebound = defaults.withKey(KeyBindingAction.BACK, KeyCode.B);
        UiSmokeAssert.assertEquals(backRebound, controller.keyBindings(), "новая клавиша Назад назначена");
        UiSmokeAssert.assertEquals(backRebound, isolatedKeyBindingsPreferences.load(), "новая клавиша Назад сохранена");
        FxDriver.fireSettingsKey(controller, KeyCode.ESCAPE, false);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    true,
                    controller.settingsWindow().isShowing(),
                    "старая ESC больше не закрывает окно настроек после переназначения Назад"
            );
            return null;
        });
        FxDriver.fireSettingsKey(controller, KeyCode.B, false);
        FxDriver.waitUntil(
                "окно настроек закрыто новой клавишей Назад",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        waitForMagicTargets(controller, 7, MAIN_MAGIC_SLOTS, "главные кнопки после закрытия по новой Назад");
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после новой клавиши Назад");

        openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            return null;
        });
        FxDriver.onFxThread(() -> {
            settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(defaults, controller.keyBindings(), "сброс раскладки после переназначения Назад");
        UiSmokeAssert.assertEquals(
                defaults,
                isolatedKeyBindingsPreferences.load(),
                "раскладка по умолчанию сохранена после сброса Назад"
        );
        FxDriver.fireSettingsKey(controller, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "окно настроек закрыто ESC после сброса раскладки",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после ESC");
        waitForMagicTargets(controller, 7, MAIN_MAGIC_SLOTS, "главные кнопки после сброса и закрытия");
        runSettingsReboundConfirmConflictFlow(scene, controller, russian, isolatedKeyBindingsPreferences);
    }

    private static void runSettingsReboundConfirmConflictFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            KeyBindingsPreferences isolatedKeyBindingsPreferences
    ) throws Exception {
        KeyBindings defaults = KeyBindings.defaults();
        openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            return null;
        });
        startKeyBindingCapture(controller, KeyBindingAction.CONFIRM);
        pressSettingsKey(controller, KeyCode.F2);
        KeyBindings confirmRebound = defaults.withKey(KeyBindingAction.CONFIRM, KeyCode.F2);
        UiSmokeAssert.assertEquals(confirmRebound, controller.keyBindings(), "CONFIRM переназначен на F2");
        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        pressSettingsKey(controller, KeyCode.Q);
        KeyBindings slotOneRebound = confirmRebound.withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        UiSmokeAssert.assertEquals(slotOneRebound, controller.keyBindings(), "магический слот 1 назначен на Q");
        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_2);
        pressSettingsKey(controller, KeyCode.Q);
        Scene settingsScene = controller.settingsWindow().scene();
        Node replaceButton =
                FxDriver.onFxThread(() -> settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_REPLACE_ID));
        FxDriver.waitForFocus(settingsScene, replaceButton, "фокус на кнопке Заменить перед проверкой старого ENTER");
        FxDriver.onFxThread(() -> {
            assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.Q,
                    KeyBindingAction.MAGIC_SLOT_1,
                    "конфликт перед проверкой старого ENTER"
            );
            UiSmokeAssert.assertEquals(slotOneRebound, controller.keyBindings(), "конфликт ещё не изменяет раскладку");
            return null;
        });
        pressSettingsKey(controller, KeyCode.ENTER);
        Thread.sleep(PRESS_SETTLE_DELAY_MS);
        FxDriver.onFxThread(() -> {
            assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.Q,
                    KeyBindingAction.MAGIC_SLOT_1,
                    "старый ENTER не подтвердил замену"
            );
            UiSmokeAssert.assertEquals(
                    slotOneRebound,
                    controller.keyBindings(),
                    "старый ENTER не подтверждает замену после переназначения CONFIRM на F2"
            );
            return null;
        });
        pressSettingsKey(controller, KeyCode.F2);
        KeyBindings replaced = slotOneRebound.withReplacedKey(KeyBindingAction.MAGIC_SLOT_2, KeyCode.Q);
        UiSmokeAssert.assertEquals(replaced, controller.keyBindings(), "F2 подтвердил замену конфликтующей клавиши");
        UiSmokeAssert.assertEquals(replaced, isolatedKeyBindingsPreferences.load(), "замена через F2 сохранена");
        FxDriver.onFxThread(() -> {
            assertKeyBindingsControlsInFx(controller, russian, replaced, "замена после переназначения CONFIRM");
            settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                defaults,
                controller.keyBindings(),
                "сброс восстановил раскладку после замены через F2"
        );
        UiSmokeAssert.assertEquals(
                defaults,
                isolatedKeyBindingsPreferences.load(),
                "сброс после замены через F2 сохранён"
        );
        pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто после проверки старого ENTER",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitForFocus(scene, controller.menuTrigger(), "фокус вернулся на кнопку Меню после проверки F2");
        waitForMagicTargets(controller, 7, MAIN_MAGIC_SLOTS, "главные кнопки после проверки F2");
    }

    private static void focusSettingsNodeByTraversal(
            TarotController controller,
            Node targetNode,
            int maxSteps,
            String description
    ) throws Exception {
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            Scene settingsScene = settingsWindow.scene();
            for (int step = 0; step <= maxSteps; step++) {
                if (settingsScene.getFocusOwner() == targetNode) {
                    return null;
                }
                Event.fireEvent(
                        settingsScene.getRoot(),
                        new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.TAB, false, false, false, false)
                );
            }
            throw new IllegalStateException(
                    description + ": фокус остался на " + settingsScene.getFocusOwner() + " вместо " + targetNode
            );
        });
        FxDriver.waitForFocus(controller.settingsWindow().scene(), targetNode, description);
    }

    private static void restoreDefaultWindowSize(Scene scene) throws Exception {
        Stage stage = FxDriver.onFxThread(() -> {
            if (scene.getWindow() instanceof Stage mainStage) {
                return mainStage;
            }
            throw new IllegalStateException("Сцена UI smoke не привязана к окну");
        });
        FxDriver.onFxThread(() -> {
            stage.setMaximized(false);
            stage.setWidth(SCENE_WIDTH);
            stage.setHeight(SCENE_HEIGHT);
            return null;
        });
        FxDriver.waitUntil(
                "окно возвращено к исходному размеру",
                () -> FxDriver.onFxThread(() -> Math.abs(stage.getWidth() - SCENE_WIDTH) <= LAYOUT_TOLERANCE_PIXELS
                && Math.abs(stage.getHeight() - SCENE_HEIGHT) <= LAYOUT_TOLERANCE_PIXELS),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.forceLayout(scene);
    }

    private static void assertMainMagicButtons(Scene scene, TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = requiredMagicOverlay(controller);
            KeyBindings defaults = KeyBindings.defaults();
            double previousX = Double.NEGATIVE_INFINITY;
            for (int slotIndex = 0; slotIndex < MAIN_MAGIC_SLOTS.size(); slotIndex++) {
                Point2D center = overlay.buttonCenter(slotIndex).orElseThrow();
                if (center.getX() <= previousX) {
                    throw new IllegalStateException("Магические кнопки главного окна не упорядочены слева направо");
                }
                previousX = center.getX();
                KeyCode expectedKey =
                        defaults.keyFor(KeyBindingAction.forMagicSlotIndex(slotIndex).orElseThrow()).orElseThrow();
                UiSmokeAssert.assertEquals(
                        KeySymbol.symbolFor(expectedKey),
                        overlay.buttonSymbol(slotIndex).orElseThrow(),
                        "символ магической кнопки главного окна " + slotIndex
                );
                Node targetNode = mainMagicTargetNode(controller, slotIndex);
                Bounds targetBounds = boundsInScene(targetNode);
                if (slotIndex == 6) {
                    if (center.getY() <= targetBounds.getMaxY() + MagicButtonLayout.BELOW_GAP) {
                        throw new IllegalStateException(
                                "Кнопка Меню должна быть под кнопкой, не перекрывая её: center=" + center + ", target=" + targetBounds
                        );
                    }
                } else if (center.getY() >= targetBounds.getMinY() - MagicButtonLayout.BOB_AMPLITUDE) {
                    throw new IllegalStateException(
                            "Кнопка главного окна "
                            + slotIndex
                            + " не над целью: center="
                            + center
                            + ", target="
                            + targetBounds
                            + ", scene="
                            + scene.getWidth()
                            + "x"
                            + scene.getHeight()
                    );
                }
            }
            return null;
        });
    }

    private static Node mainMagicTargetNode(TarotController controller, int slotIndex) {
        return switch (slotIndex) {
            case 0 -> controller.fullDeckOneButton;
            case 1 -> controller.majorArcanaOneButton;
            case 2 -> controller.fullDeckThreeButton;
            case 3 -> controller.majorArcanaThreeButton;
            case 4 -> controller.resetDeckButton;
            case 5 -> controller.questionField;
            case 6 -> controller.menuTrigger();
            default -> throw new IllegalStateException("Неизвестный слот магической кнопки главного окна: "
                    + slotIndex);
        };
    }

    private static void assertClickOutsideMagicButtonsNotIntercepted(Scene scene, TarotController controller)
            throws Exception {
        FxDriver.onFxThread(() -> {
            Node root = scene.getRoot();
            AtomicInteger receivedClicks = new AtomicInteger();
            EventHandler<MouseEvent> clickHandler = event -> receivedClicks.incrementAndGet();
            root.addEventHandler(MouseEvent.MOUSE_CLICKED, clickHandler);
            MouseEvent outsideClick =
                    FxDriver.createMouseClick(root, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS);
            try {
                Event.fireEvent(root, outsideClick);
                UiSmokeAssert.assertEquals(1, receivedClicks.get(), "клик вне магических кнопок доходит до интерфейса");
                UiSmokeAssert.assertEquals(false, outsideClick.isConsumed(), "клик вне хитбокса не поглощается");
            } finally {
                root.removeEventHandler(MouseEvent.MOUSE_CLICKED, clickHandler);
            }
            return null;
        });
    }

    private static void assertNoMagicButtonOverlapsLabels(Scene scene, TarotController controller, String description)
            throws Exception {
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = requiredMagicOverlay(controller);
            List<Label> labels = positionLabelsInFx(scene);
            if (labels.isEmpty()) {
                throw new IllegalStateException(description + ": не найдена подпись позиции");
            }
            for (Integer slotIndex : overlay.visibleSlotIndices()) {
                Point2D center = overlay.buttonCenter(slotIndex).orElseThrow();
                Bounds badgeBounds = new BoundingBox(
                        center.getX() - MagicButtonLayout.BUTTON_RADIUS,
                        center.getY() - MagicButtonLayout.BUTTON_RADIUS,
                        MagicButtonLayout.BUTTON_RADIUS * 2.0,
                        MagicButtonLayout.BUTTON_RADIUS * 2.0
                );
                for (Label label : labels) {
                    if (badgeBounds.intersects(boundsInScene(label))) {
                        throw new IllegalStateException(
                                description + ": магическая кнопка слота " + slotIndex + " перекрывает подпись позиции"
                        );
                    }
                }
            }
            return null;
        });
    }

    private static MagicButtonOverlay requiredMagicOverlay(TarotController controller) {
        MagicButtonOverlay overlay = controller.magicOverlay();
        if (overlay == null) {
            throw new IllegalStateException("Слой магических кнопок не создан");
        }
        return overlay;
    }

    private static void waitForMagicTargets(
            TarotController controller,
            int expectedCount,
            List<Integer> expectedSlots,
            String description
    ) throws Exception {
        FxDriver.waitUntil(description, () -> FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = controller.magicOverlay();
            if (overlay == null) {
                return false;
            }
            overlay.refreshNow();
            if (overlay.buttonCount() != expectedCount) {
                return false;
            }
            if (!overlay.visibleSlotIndices().equals(expectedSlots)) {
                return false;
            }
            for (Integer slotIndex : expectedSlots) {
                if (overlay.buttonCenter(slotIndex).isEmpty()) {
                    return false;
                }
            }
            return true;
        }), FxDriver.SCENARIO_TIMEOUT_MS);
    }

    private static void waitForWelcomeText(TarotController controller, OracleTextVariants oracleText) throws Exception {
        FxDriver.waitUntil(
                "приветствие Оракула напечатано",
                () -> FxDriver.onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    return !chatText.isBlank() && oracleText.welcome().contains(chatText);
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void fireMagicButtonMouseClick(Scene scene, TarotController controller, int slotIndex)
            throws Exception {
        FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = requiredMagicOverlay(controller);
            Point2D center = overlay
                .buttonCenter(slotIndex)
                .orElseThrow(() -> new IllegalStateException("Нет магической кнопки в слоте " + slotIndex));
            Node eventTarget = controller.fullDeckOneButton;
            Event.fireEvent(
                    eventTarget,
                    FxDriver.createMouseEvent(
                            eventTarget,
                            MouseEvent.MOUSE_PRESSED,
                            center.getX(),
                            center.getY(),
                            MouseButton.PRIMARY,
                            true
                    )
            );
            Event.fireEvent(
                    eventTarget,
                    FxDriver.createMouseEvent(
                            eventTarget,
                            MouseEvent.MOUSE_RELEASED,
                            center.getX(),
                            center.getY(),
                            MouseButton.PRIMARY,
                            false
                    )
            );
            return null;
        });
    }

    private static void runChainedSkipFlow(
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            SoundSettingsPreferences isolatedSoundPreferences,
            KeyBindingsPreferences isolatedKeyBindingsPreferences,
            LinkOpenerRecorder linkOpenerRecorder,
            OracleTextService oracleService,
            Path outputDirectory
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        AtomicReference<Scene> slowSceneReference = new AtomicReference<>();
        AtomicReference<TarotController> slowControllerReference = new AtomicReference<>();
        Stage slowStage = FxDriver.onFxThread(() -> {
            FXMLLoader loader = new FXMLLoader(UiSmokeRunner.class.getResource(ResourcePaths.FXML_VIEW));
            loader.setControllerFactory(controllerType -> {
                if (controllerType == TarotController.class) {
                    TarotService tarotService = new TarotService(new Random(RANDOM_SEED));
                    TarotControllerDependencies dependencies = new TarotControllerDependencies(
                            isolatedLanguagePreferences,
                            isolatedSoundPreferences,
                            isolatedKeyBindingsPreferences,
                            tarotService,
                            deterministicOracleService(),
                            SLOW_TYPING_FRAME_MILLIS,
                            linkOpenerRecorder,
                            linkOpenerRecorder,
                            SilentSoundEffects.INSTANCE,
                            SilentMusicEngine.INSTANCE,
                            Platform::exit
                    );
                    return new TarotController(dependencies);
                }
                throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
            });
            Parent root = loader.load();
            TarotController slowController = loader.getController();
            Scene slowScene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
            slowScene.getStylesheets().add(UiSmokeRunner.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
            slowScene.getStylesheets().add(UiSmokeRunner.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
            AppCursors.applyDefaultCursor(slowScene);
            Stage stage = new Stage();
            stage.setTitle("OracleFX UI smoke — цепочка пропуска");
            stage.setScene(slowScene);
            stage.show();
            slowSceneReference.set(slowScene);
            slowControllerReference.set(slowController);
            return stage;
        });
        try {
            Scene slowScene = slowSceneReference.get();
            TarotController slowController = slowControllerReference.get();
            FxDriver.onFxThread(() -> {
                findButton(slowScene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitForAwaitingCovered(slowController, ONE_CARD_COUNT);
            FxDriver.fireSlotClick(slowScene, slowController, 0);
            Thread.sleep(SLOW_REVEAL_SETTLE_DELAY_MS);
            String partialCardName = FxDriver.onFxThread(() -> slowController.card.getText());
            UiSmokeAssert.assertNonBlank(partialCardName, "частично напечатанное название до пропуска");
            FxDriver.onFxThread(() -> {
                Event.fireEvent(
                        slowController.oracle,
                        FxDriver.createMouseClick(
                                slowController.oracle,
                                FREE_SPACE_POINT_INSET_PIXELS,
                                FREE_SPACE_POINT_INSET_PIXELS
                        )
                );
                String completedCardName = slowController.card.getText();
                if (!completedCardName.startsWith(partialCardName)
                        || completedCardName.length() <= partialCardName.length()) {
                    throw new IllegalStateException(
                            "Пропуск не завершил печать названия карты: «" + partialCardName + "» -> «" + completedCardName + "»"
                    );
                }
                assertOracleVariant(
                        slowController.chat.getText(),
                        oracleText.intro(),
                        "одним кликом завершено вступление, запущенное завершением названия"
                );
                UiSmokeAssert.assertNonBlank(
                        slowController.prediction.getText(),
                        "предсказание, запущенное завершением названия"
                );
                UiSmokeAssert.assertEquals(
                        TarotPhase.COMPLETE,
                        slowController.tarot.phase(),
                        "раскрытие завершено пропуском названия"
                );
                return null;
            });
            String chatAfterChainSkip = FxDriver.onFxThread(() -> slowController.chat.getText());
            String predictionAfterChainSkip = FxDriver.onFxThread(() -> slowController.prediction.getText());
            Thread.sleep(SLOW_SKIP_STABILITY_DELAY_MS);
            UiSmokeAssert.assertEquals(
                    chatAfterChainSkip,
                    FxDriver.onFxThread(() -> slowController.chat.getText()),
                    "вступление цепочки не перезапущено"
            );
            UiSmokeAssert.assertEquals(
                    predictionAfterChainSkip,
                    FxDriver.onFxThread(() -> slowController.prediction.getText()),
                    "предсказание цепочки не перезапущено"
            );
            WritableImage chainFrame = FxDriver.snapshot(slowScene);
            FxDriver.save(chainFrame, outputDirectory.resolve("11-skip-chain-complete.png"));
            UiSmokeAssert.assertHasContent(chainFrame, "расклад после пропуска цепочки печати");
        } finally {
            FxDriver.onFxThread(() -> {
                slowStage.setScene(null);
                slowStage.close();
                return null;
            });
        }
    }

    private static void runLanguageSwitchDuringTypingFlow(
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            SoundSettingsPreferences isolatedSoundPreferences,
            KeyBindingsPreferences isolatedKeyBindingsPreferences,
            LinkOpenerRecorder linkOpenerRecorder,
            Path outputDirectory
    ) throws Exception {
        OracleTextService flowOracleService = deterministicOracleService();
        OracleTextVariants russianOracle = flowOracleService.variants(InterfaceLanguage.RU);
        OracleTextVariants englishOracle = flowOracleService.variants(InterfaceLanguage.EN);
        RecordingSoundEffects flowSoundEffects = new RecordingSoundEffects();
        AtomicReference<Scene> sceneReference = new AtomicReference<>();
        AtomicReference<TarotController> controllerReference = new AtomicReference<>();
        Stage stage = FxDriver.onFxThread(() -> {
            FXMLLoader loader = new FXMLLoader(UiSmokeRunner.class.getResource(ResourcePaths.FXML_VIEW));
            loader.setControllerFactory(controllerType -> {
                if (controllerType == TarotController.class) {
                    TarotControllerDependencies dependencies = new TarotControllerDependencies(
                            isolatedLanguagePreferences,
                            isolatedSoundPreferences,
                            isolatedKeyBindingsPreferences,
                            new TarotService(new Random(RANDOM_SEED)),
                            flowOracleService,
                            LANGUAGE_SWITCH_TYPING_FRAME_MILLIS,
                            linkOpenerRecorder,
                            linkOpenerRecorder,
                            flowSoundEffects,
                            SilentMusicEngine.INSTANCE,
                            Platform::exit
                    );
                    return new TarotController(dependencies);
                }
                throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
            });
            Parent root = loader.load();
            TarotController flowController = loader.getController();
            Scene flowScene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
            flowScene.getStylesheets().add(UiSmokeRunner.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
            flowScene.getStylesheets().add(UiSmokeRunner.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
            AppCursors.applyDefaultCursor(flowScene);
            Stage flowStage = new Stage();
            flowStage.setTitle("OracleFX UI smoke — смена языка во время печати");
            flowStage.setScene(flowScene);
            flowStage.show();
            sceneReference.set(flowScene);
            controllerReference.set(flowController);
            return flowStage;
        });
        try {
            Scene flowScene = sceneReference.get();
            TarotController flowController = controllerReference.get();
            selectLanguage(flowController, InterfaceLanguage.RU);

            FxDriver.onFxThread(() -> {
                findButton(flowScene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitForAwaitingCovered(flowController, ONE_CARD_COUNT);
            FxDriver.fireSlotClick(flowScene, flowController, 0);
            FxDriver.waitUntil(
                    "активная печать предсказания перед сменой языка",
                        () -> {
                            String chat = FxDriver.onFxThread(() -> flowController.chat.getText());
                            String prediction = FxDriver.onFxThread(() -> flowController.prediction.getText());
                            return !chat.isEmpty()
                            && !prediction.isEmpty()
                            && FxDriver.onFxThread(() -> flowController.tarot.phase()) == TarotPhase.COMPLETE;
                        },
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            String russianCardText = FxDriver.onFxThread(() -> flowController.card.getText());
            int cardId = cardIdByName(RUSSIAN_CATALOG, russianCardText);
            String russianPredictionPrefix = FxDriver.onFxThread(() -> flowController.prediction.getText());
            List<String> russianPredictionVariants = RUSSIAN_CATALOG.predictionVariants(cardId);
            List<String> eventsBeforePredictionSwitch = flowSoundEffects.events();
            long predictionRevealCountBeforeSwitch =
                    countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT);

            selectLanguage(flowController, InterfaceLanguage.EN);

            UiSmokeAssert.assertEquals(
                    ENGLISH_CATALOG.cardName(cardId),
                    FxDriver.onFxThread(() -> flowController.card.getText()),
                    "смена языка во время печати сразу обновила название карты"
            );
            String englishPrediction = FxDriver.onFxThread(() -> flowController.prediction.getText());
            int predictionVariantIndex = variantIndex(
                    ENGLISH_CATALOG.predictionVariants(cardId),
                    englishPrediction,
                    "предсказание после смены языка во время печати"
            );
            if (!russianPredictionVariants.get(predictionVariantIndex).startsWith(russianPredictionPrefix)) {
                throw new IllegalStateException(
                        "Смена языка во время печати не сохранила вариант предсказания: «"
                        + russianPredictionPrefix
                        + "» -> «"
                        + englishPrediction
                        + "»"
                );
            }
            String englishChat = FxDriver.onFxThread(() -> flowController.chat.getText());
            if (!englishOracle.intro().contains(englishChat)) {
                throw new IllegalStateException(
                        "Реплика Оракула не переведена на английский во время печати: «" + englishChat + "»"
                );
            }
            List<String> eventsAfterSwitch = flowSoundEffects.events();
            if (!eventsAfterSwitch
                .subList(0, eventsBeforePredictionSwitch.size())
                .equals(eventsBeforePredictionSwitch)) {
                throw new IllegalStateException("Смена языка перезаписала предыдущие звуковые события");
            }
            List<String> switchEvents =
                    eventsAfterSwitch.subList(eventsBeforePredictionSwitch.size(), eventsAfterSwitch.size());
            assertOnlyLanguageSwitchEvents(switchEvents, "смена языка во время печати предсказания");
            UiSmokeAssert.assertEquals(
                    predictionRevealCountBeforeSwitch,
                    countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT),
                    "смена языка не повторила звук показа предсказания"
            );
            Thread.sleep(LANGUAGE_SWITCH_STABILITY_DELAY_MS);
            UiSmokeAssert.assertEquals(
                    englishPrediction,
                    FxDriver.onFxThread(() -> flowController.prediction.getText()),
                    "отменённая печать предсказания не оставила запоздавших колбэков"
            );
            UiSmokeAssert.assertEquals(
                    eventsAfterSwitch,
                    flowSoundEffects.events(),
                    "после смены языка во время печати не появилось новых звуковых событий"
            );

            FxDriver.onFxThread(() -> {
                findButton(flowScene, RESET_DECK_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.onFxThread(() -> {
                findButton(flowScene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitForAwaitingCovered(flowController, ONE_CARD_COUNT);
            FxDriver.fireSlotClick(flowScene, flowController, 0);
            Thread.sleep(LANGUAGE_SWITCH_FLIP_SETTLE_DELAY_MS);
            String russianPartialCardName = FxDriver.onFxThread(() -> flowController.card.getText());
            UiSmokeAssert.assertNonBlank(
                    russianPartialCardName,
                    "частично напечатанное название карты перед сменой языка"
            );
            UiSmokeAssert.assertEquals(
                    TarotPhase.REVEALING,
                    FxDriver.onFxThread(() -> flowController.tarot.phase()),
                    "раскрытие карты ещё продолжается во время печати названия"
            );
            long revealCountBeforeCardNameSwitch =
                    countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT);
            List<String> eventsBeforeCardNameSwitch = flowSoundEffects.events();

            selectLanguage(flowController, InterfaceLanguage.RU);

            List<String> eventsAfterCardNameSwitch = flowSoundEffects.events();
            if (!eventsAfterCardNameSwitch
                .subList(0, eventsBeforeCardNameSwitch.size())
                .equals(eventsBeforeCardNameSwitch)) {
                throw new IllegalStateException("Смена языка перезаписала звуковые события во время печати карты");
            }
            List<String> cardNameSwitchEvents =
                    eventsAfterCardNameSwitch.subList(
                            eventsBeforeCardNameSwitch.size(),
                            eventsAfterCardNameSwitch.size()
            );
            assertOnlyLanguageSwitchEvents(cardNameSwitchEvents, "смена языка во время печати названия");
            UiSmokeAssert.assertEquals(
                    revealCountBeforeCardNameSwitch,
                    countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT),
                    "смена языка во время печати названия не вызвала звук предсказания"
            );
            FxDriver.waitUntil(
                    "завершение раскрытия карты на новом языке",
                    () -> FxDriver.onFxThread(() -> flowController.tarot.phase()) == TarotPhase.COMPLETE,
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.waitUntil(
                    "печать предсказания и вступления после смены языка во время печати названия",
                    () -> !FxDriver
                        .onFxThread(() -> flowController.prediction.getText())
                        .isEmpty()
                    && !FxDriver
                        .onFxThread(() -> flowController.chat.getText())
                        .isEmpty(),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            String completedCardText = FxDriver.onFxThread(() -> flowController.card.getText());
            int completedCardId = cardIdByName(RUSSIAN_CATALOG, completedCardText);
            String russianPrediction = FxDriver.onFxThread(() -> flowController.prediction.getText());
            if (RUSSIAN_CATALOG
                .predictionVariants(completedCardId)
                .stream()
                .noneMatch(variant -> variant.startsWith(russianPrediction))) {
                throw new IllegalStateException(
                        "Предсказание после смены языка во время печати названия не на русском: «" + russianPrediction + "»"
                );
            }
            String russianChat = FxDriver.onFxThread(() -> flowController.chat.getText());
            if (!russianOracle
                .intro()
                .stream()
                .anyMatch(variant -> variant.startsWith(russianChat))) {
                throw new IllegalStateException(
                        "Вступление Оракула после смены языка во время печати названия не на русском: «" + russianChat + "»"
                );
            }
            UiSmokeAssert.assertEquals(
                    revealCountBeforeCardNameSwitch + 1,
                    countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT),
                    "раскрытие после смены языка завершилось один раз на новом языке"
            );
            FxDriver.onFxThread(() -> {
                findButton(flowScene, RESET_DECK_BUTTON_SELECTOR).fire();
                return null;
            });
            Thread.sleep(LANGUAGE_SWITCH_STABILITY_DELAY_MS);
            UiSmokeAssert.assertEquals(
                    "",
                    FxDriver.onFxThread(() -> flowController.prediction.getText()),
                    "после сброса не осталось запоздавших колбэков смены языка"
            );
        } finally {
            FxDriver.onFxThread(() -> {
                stage.setScene(null);
                stage.close();
                return null;
            });
        }
    }

    private static void runOracleSpeechToggleFlow(LinkOpenerRecorder linkOpenerRecorder) throws Exception {
        Preferences realPreferences = Preferences.userNodeForPackage(SoundSettingsPreferences.class);
        List<String> realSoundKeys = List.of(
                InterfaceLanguagePreferences.LANGUAGE_KEY,
                SoundSettingsPreferences.MUSIC_VOLUME_KEY,
                SoundSettingsPreferences.SFX_VOLUME_KEY,
                SoundSettingsPreferences.MUTED_KEY,
                SoundSettingsPreferences.MUSIC_THEME_KEY,
                SoundSettingsPreferences.ORACLE_SPEECH_KEY
        );
        List<String> realValuesBefore = preferenceValues(realPreferences, realSoundKeys);
        Preferences scenarioNode = Preferences.userRoot().node("oraclefx-ui-smoke-oracle-speech-" + UUID.randomUUID());
        InterfaceLanguagePreferences scenarioLanguagePreferences = new InterfaceLanguagePreferences(scenarioNode);
        SoundSettingsPreferences scenarioSoundPreferences = new SoundSettingsPreferences(scenarioNode);
        KeyBindingsPreferences scenarioKeyBindingsPreferences = new KeyBindingsPreferences(scenarioNode);
        OracleTextService speechOracleService = deterministicOracleService();
        OracleTextVariants russianOracle = speechOracleService.variants(InterfaceLanguage.RU);
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);
        RecordingSoundEffects speechSoundEffects = new RecordingSoundEffects();
        RecordingMusicEngine speechMusicEngine = new RecordingMusicEngine();
        AtomicReference<Scene> sceneReference = new AtomicReference<>();
        AtomicReference<TarotController> controllerReference = new AtomicReference<>();
        Stage stage = FxDriver.onFxThread(() -> {
            FXMLLoader loader = new FXMLLoader(UiSmokeRunner.class.getResource(ResourcePaths.FXML_VIEW));
            loader.setControllerFactory(controllerType -> {
                if (controllerType == TarotController.class) {
                    TarotControllerDependencies dependencies = new TarotControllerDependencies(
                            scenarioLanguagePreferences,
                            scenarioSoundPreferences,
                            scenarioKeyBindingsPreferences,
                            new TarotService(new Random(RANDOM_SEED)),
                            speechOracleService,
                            ORACLE_SPEECH_TYPING_FRAME_MILLIS,
                            linkOpenerRecorder,
                            linkOpenerRecorder,
                            speechSoundEffects,
                            speechMusicEngine,
                            Platform::exit
                    );
                    return new TarotController(dependencies);
                }
                throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
            });
            Parent root = loader.load();
            TarotController speechController = loader.getController();
            Scene speechScene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
            speechScene.getStylesheets().add(UiSmokeRunner.class
                .getResource(ResourcePaths.STYLES_CSS)
                .toExternalForm());
            speechScene.getStylesheets().add(UiSmokeRunner.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
            AppCursors.applyDefaultCursor(speechScene);
            Stage flowStage = new Stage();
            flowStage.setTitle("OracleFX UI smoke — тумблер речи Оракула");
            flowStage.setScene(speechScene);
            flowStage.show();
            sceneReference.set(speechScene);
            controllerReference.set(speechController);
            return flowStage;
        });
        try {
            Scene speechScene = sceneReference.get();
            TarotController speechController = controllerReference.get();
            UiSmokeAssert.assertEquals(
                    SoundSettings.defaults(),
                    scenarioSoundPreferences.load(),
                    "настройки звука сцены речи по умолчанию"
            );
            UiSmokeAssert.assertEquals(
                    SoundSettings.defaults(),
                    FxDriver.onFxThread(speechController::soundSettings),
                    "контроллер загрузил настройки звука по умолчанию"
            );

            openSettingsWindowViaMenu(speechController);
            setMusicVolume(speechController, 72);
            setSfxVolume(speechController, 48);
            toggleMute(speechController);
            SoundSettings configured = new SoundSettings(72, 48, true, MusicTheme.NOCTURNAL_RITUAL, true);
            UiSmokeAssert.assertEquals(
                    configured,
                    scenarioSoundPreferences.load(),
                    "подготовленные настройки звука сохранены"
            );
            UiSmokeAssert.assertEquals(
                    configured,
                    FxDriver.onFxThread(speechController::soundSettings),
                    "подготовленные настройки применены"
            );
            pressSettingsKey(speechController, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто перед печатью Оракула",
                    () -> FxDriver.onFxThread(() -> !speechController.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );

            long blipsBeforeSpread = countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
            FxDriver.onFxThread(() -> {
                findButton(speechScene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.waitUntil("активная печать реплики Оракула с blip-речью", () -> {
                if (countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT) <= blipsBeforeSpread) {
                    return false;
                }
                return isPartialOracleVariant(
                        FxDriver.onFxThread(() -> speechController.chat.getText()),
                        russianOracle.drawPrompt()
                );
            }, FxDriver.SCENARIO_TIMEOUT_MS);

            openSettingsWindowViaMenu(speechController);
            assertSoundControls(speechController, configured, "настройки звука перед выключением речи Оракула");
            FxDriver.onFxThread(() -> {
                CheckBox speechToggle = settingsCheckBoxInFx(speechController, ORACLE_SPEECH_ITEM_ID);
                UiSmokeAssert.assertEquals(
                        russian.oracleSpeechLabel(),
                        speechToggle.getText(),
                        "русская подпись тумблера речи Оракула"
                );
                UiSmokeAssert.assertEquals(true, speechToggle.isSelected(), "тумблер речи Оракула включён по умолчанию");
                return null;
            });

            List<String> eventsBeforeToggle = speechSoundEffects.events();
            long blipsBeforeToggle = countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
            long stopsBeforeToggle = countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT);
            String chatBeforeToggle = FxDriver.onFxThread(() -> speechController.chat.getText());
            if (!isPartialOracleVariant(chatBeforeToggle, russianOracle.drawPrompt())) {
                throw new IllegalStateException(
                        "Печать реплики Оракула завершилась до выключения речи: «" + chatBeforeToggle + "»"
                );
            }

            toggleOracleSpeech(speechController);
            SoundSettings speechDisabled = configured.withOracleSpeechEnabled(false);
            UiSmokeAssert.assertEquals(
                    speechDisabled,
                    scenarioSoundPreferences.load(),
                    "выключение речи Оракула сохранено"
            );
            UiSmokeAssert.assertEquals(
                    speechDisabled,
                    FxDriver.onFxThread(speechController::soundSettings),
                    "выключение речи Оракула применено сразу"
            );
            List<String> eventsAfterToggle = speechSoundEffects.events();
            if (!eventsAfterToggle.subList(0, eventsBeforeToggle.size()).equals(eventsBeforeToggle)) {
                throw new IllegalStateException("Выключение речи Оракула перезаписало предыдущие звуковые события");
            }
            List<String> toggleOffEvents =
                    eventsAfterToggle.subList(eventsBeforeToggle.size(), eventsAfterToggle.size());
            UiSmokeAssert.assertEquals(
                    List.of(RecordingSoundEffects.UI_CLICK_EVENT, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT),
                    toggleOffEvents,
                    "выключение речи Оракула сразу останавливает blip"
            );
            UiSmokeAssert.assertEquals(
                    stopsBeforeToggle + 1L,
                    countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT),
                    "немедленная остановка blip записана один раз"
            );
            UiSmokeAssert.assertEquals(
                    blipsBeforeToggle,
                    countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT),
                    "выключение само по себе не добавило blip"
            );
            UiSmokeAssert.assertEquals(
                    speechDisabled,
                    speechMusicEngine.appliedSettings().getLast(),
                    "музыкальный движок получил настройки с выключенной речью без сброса громкостей и mute"
            );
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        false,
                        settingsCheckBoxInFx(speechController, ORACLE_SPEECH_ITEM_ID).isSelected(),
                        "тумблер речи Оракула снят"
                );
                UiSmokeAssert.assertEquals(
                        (double) configured.musicVolumePercent(),
                        sliderInFx(speechController, MUSIC_VOLUME_SLIDER_ID).getValue(),
                        "громкость музыки не сброшена выключением речи"
                );
                UiSmokeAssert.assertEquals(
                        (double) configured.sfxVolumePercent(),
                        sliderInFx(speechController, SFX_VOLUME_SLIDER_ID).getValue(),
                        "громкость эффектов не сброшена выключением речи"
                );
                UiSmokeAssert.assertEquals(
                        configured.muted(),
                        settingsCheckBoxInFx(speechController, MUTE_ITEM_ID).isSelected(),
                        "mute не изменён выключением речи"
                );
                return null;
            });

            FxDriver.waitUntil(
                    "печать реплики Оракула продолжается при выключенной речи",
                        () -> {
                            String chat = FxDriver.onFxThread(() -> speechController.chat.getText());
                            return chat.length() >= chatBeforeToggle.length() + 3;
                        },
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            UiSmokeAssert.assertEquals(
                    blipsBeforeToggle,
                    countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT),
                    "при выключенной речи новые символы не порождают blip"
            );
            UiSmokeAssert.assertEquals(
                    stopsBeforeToggle + 1L,
                    countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT),
                    "при выключенной речи остановка не повторяется на каждый символ"
            );
            UiSmokeAssert.assertEquals(
                    eventsAfterToggle,
                    speechSoundEffects.events(),
                    "при выключенной речи не появилось новых звуковых событий, включая oracle-voice"
            );

            toggleOracleSpeech(speechController);
            UiSmokeAssert.assertEquals(configured, scenarioSoundPreferences.load(), "включение речи Оракула сохранено");
            UiSmokeAssert.assertEquals(
                    configured,
                    FxDriver.onFxThread(speechController::soundSettings),
                    "включение речи Оракула применено"
            );
            List<String> eventsAfterReenable = speechSoundEffects.events();
            UiSmokeAssert.assertEquals(
                    List.of(RecordingSoundEffects.UI_CLICK_EVENT),
                    eventsAfterReenable.subList(eventsAfterToggle.size(), eventsAfterReenable.size()),
                    "включение речи Оракула не останавливает звук"
            );
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        true,
                        settingsCheckBoxInFx(speechController, ORACLE_SPEECH_ITEM_ID).isSelected(),
                        "тумблер речи Оракула установлен"
                );
                UiSmokeAssert.assertEquals(
                        (double) configured.musicVolumePercent(),
                        sliderInFx(speechController, MUSIC_VOLUME_SLIDER_ID).getValue(),
                        "громкость музыки сохранена после включения речи"
                );
                UiSmokeAssert.assertEquals(
                        (double) configured.sfxVolumePercent(),
                        sliderInFx(speechController, SFX_VOLUME_SLIDER_ID).getValue(),
                        "громкость эффектов сохранена после включения речи"
                );
                UiSmokeAssert.assertEquals(
                        configured.muted(),
                        settingsCheckBoxInFx(speechController, MUTE_ITEM_ID).isSelected(),
                        "mute сохранён после включения речи"
                );
                return null;
            });
            long blipsAfterReenableToggle = countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
            FxDriver.waitUntil(
                    "возобновление blip-речи на последующих символах",
                    () -> countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT) > blipsAfterReenableToggle,
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            UiSmokeAssert.assertEquals(
                    configured,
                    scenarioSoundPreferences.load(),
                    "включение речи не изменило громкости и mute"
            );

            selectLanguage(speechController, InterfaceLanguage.EN);
            FxDriver.onFxThread(() -> {
                CheckBox speechToggle = settingsCheckBoxInFx(speechController, ORACLE_SPEECH_ITEM_ID);
                UiSmokeAssert.assertEquals(
                        english.oracleSpeechLabel(),
                        speechToggle.getText(),
                        "английская подпись тумблера речи Оракула обновилась на лету"
                );
                UiSmokeAssert.assertEquals(true, speechToggle.isSelected(), "выбор тумблера сохранён при смене языка");
                return null;
            });
            UiSmokeAssert.assertEquals(
                    configured,
                    scenarioSoundPreferences.load(),
                    "смена языка не изменила настройки звука"
            );
            if (speechSoundEffects.events().contains("oracle-voice")) {
                throw new IllegalStateException(
                        "UI smoke не должен воспроизводить oracle-voice: " + speechSoundEffects.events()
                );
            }
            pressSettingsKey(speechController, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек сцены речи закрыто",
                    () -> FxDriver.onFxThread(() -> !speechController.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            UiSmokeAssert.assertEquals(
                    realValuesBefore,
                    preferenceValues(realPreferences, realSoundKeys),
                    "реальные настройки пользователя не изменены тумблером речи Оракула"
            );
        } finally {
            FxDriver.onFxThread(() -> {
                stage.setScene(null);
                stage.close();
                return null;
            });
            try {
                scenarioNode.removeNode();
            } catch (BackingStoreException ignored) {
                // Изолированный узел мог не успеть создаться.
            }
        }
    }

    private static void runStage8IntegrationFlow(Path outputDirectory) throws Exception {
        assertStartupModelSafe();
        Messages russian = new Messages(InterfaceLanguage.RU);
        Messages english = new Messages(InterfaceLanguage.EN);
        OracleTextService oracleService = deterministicOracleService();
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
                FXMLLoader loader = new FXMLLoader(UiSmokeRunner.class.getResource(ResourcePaths.FXML_VIEW));
                loader.setControllerFactory(controllerType -> {
                    if (controllerType == TarotController.class) {
                        TarotControllerDependencies dependencies = new TarotControllerDependencies(
                                languagePreferences,
                                soundPreferences,
                                keyBindingsPreferences,
                                graphicsPreferences,
                                new TarotService(new Random(RANDOM_SEED)),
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
                Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
                scene.getStylesheets().add(UiSmokeRunner.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
                scene.getStylesheets().add(UiSmokeRunner.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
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
            restoreHistoryFileProperty(previousHistoryFile);
        }
        try {
            Scene scene = sceneReference.get();
            TarotController controller = controllerReference.get();
            UiSmokeAssert.assertEquals(
                    ApplicationSettings.defaults(),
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
                return isPartialOracleVariant(chatText, russianOracle.welcome());
            }, FxDriver.SCENARIO_TIMEOUT_MS);
            openSettingsWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                SettingsWindow settingsWindow = controller.settingsWindow();
                settingsWindow.selectTab(SettingsTab.APPLICATION);
                FxDriver.forceSettingsLayoutInFx(settingsWindow);
                UiSmokeAssert.assertEquals(
                        russian.typingSpeedLabel(),
                        labelInFx(controller, SettingsWindow.TYPING_SPEED_CAPTION_ID).getText(),
                        "подпись скорости печати"
                );
                UiSmokeAssert.assertEquals(
                        (double) ApplicationSettings.DEFAULT_TYPING_FRAME_MILLIS,
                        sliderInFx(controller, SettingsWindow.TYPING_SPEED_SLIDER_ID).getValue(),
                        "скорость печати по умолчанию"
                );
                UiSmokeAssert.assertEquals(
                        russian.typingSpeedValue(ApplicationSettings.DEFAULT_TYPING_FRAME_MILLIS),
                        labelInFx(controller, SettingsWindow.TYPING_SPEED_VALUE_ID).getText(),
                        "значение скорости печати по умолчанию"
                );
                UiSmokeAssert.assertEquals(
                        russian.clearHistoryLabel(),
                        settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_BUTTON_ID).getText(),
                        "подпись очистки истории"
                );
                return null;
            });
            String chatBeforeSpeedChange = FxDriver.onFxThread(() -> controller.chat.getText());
            FxDriver.onFxThread(() -> {
                sliderInFx(controller, SettingsWindow.TYPING_SPEED_SLIDER_ID).setValue(
                        ApplicationSettings.MIN_TYPING_FRAME_MILLIS
                );
                String chatAfterChange = controller.chat.getText();
                if (!chatAfterChange.startsWith(chatBeforeSpeedChange)) {
                    throw new IllegalStateException("Смена скорости печати сбросила идущую печать: "
                            + chatAfterChange);
                }
                return null;
            });
            ApplicationSettings fasterTyping =
                    ApplicationSettings.defaults().withTypingFrameMillis(ApplicationSettings.MIN_TYPING_FRAME_MILLIS);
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
                        labelInFx(controller, SettingsWindow.TYPING_SPEED_VALUE_ID).getText(),
                        "значение скорости печати обновилось"
                );
                return null;
            });
            pressSettingsKey(controller, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто после настройки скорости печати",
                    () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            waitForWelcomeText(controller, russianOracle);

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
                controller.questionField.setText(QUESTION);
                controller.handleQuestion(new ActionEvent());
                return null;
            });
            waitForAwaitingCovered(controller, ONE_CARD_COUNT);
            FxDriver.fireSlotClick(scene, controller, 0);
            waitForCompletedSpread(controller, russianOracle, "");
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
            int questionCardId = cardIdByName(RUSSIAN_CATALOG, questionCardRu);
            int questionVariant =
                    questionVariantIndex(RUSSIAN_CATALOG, russian, QUESTION, questionCardId, questionPredictionRu);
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
            UiSmokeAssert.assertEquals(Optional.of(QUESTION), questionEntry.question(), "вопрос в записи истории");
            UiSmokeAssert.assertEquals(
                    InterfaceLanguage.RU,
                    questionEntry.snapshotLanguage(),
                    "язык снимка записи вопроса"
            );

            String expectedRu =
                    expectedExportText(
                            russian,
                            exportTimestamp,
                            exportZone,
                            QUESTION,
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
            assertReadingPreserved(
                    controller,
                    questionCardRu,
                    questionPredictionRu,
                    questionChatRu,
                    TarotPhase.COMPLETE,
                    ONE_CARD_COUNT,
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
            assertReadingPreserved(
                    controller,
                    questionCardRu,
                    questionPredictionRu,
                    questionChatRu,
                    TarotPhase.COMPLETE,
                    ONE_CARD_COUNT,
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
            waitForMagicTargets(
                    controller,
                    9,
                    COMPLETED_READING_MAGIC_SLOTS,
                    "магические кнопки копирования и экспорта после завершения гадания"
            );
            FxDriver.onFxThread(() -> {
                assertExportMagicSlotsInFx(controller);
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
            assertReadingPreserved(
                    controller,
                    questionCardRu,
                    questionPredictionRu,
                    questionChatRu,
                    TarotPhase.COMPLETE,
                    ONE_CARD_COUNT,
                    questionDeckCounterRu,
                    "открытие истории не прервало завершённое гадание"
            );

            openSettingsWindowViaMenu(controller);
            selectLanguage(controller, InterfaceLanguage.EN);
            pressSettingsKey(controller, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто перед английской историей",
                    () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            String questionCardEn = ENGLISH_CATALOG.cardName(questionCardId);
            String questionPredictionEn = english.questionAnswer(
                    QUESTION,
                    ENGLISH_CATALOG.userPredictionVariants(questionCardId).get(questionVariant)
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
            String expectedEn =
                    expectedExportText(
                            english,
                            exportTimestamp,
                            exportZone,
                            QUESTION,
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
            openSettingsWindowViaMenu(controller);
            selectLanguage(controller, InterfaceLanguage.RU);
            pressSettingsKey(controller, KeyCode.ESCAPE);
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
                findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitForAwaitingCovered(controller, THREE_CARD_COUNT);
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
                UiSmokeAssert.assertEquals(THREE_CARD_COUNT, controller.tarot.slotCount(), "три обложки сохранены");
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
                        THREE_CARD_COUNT,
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
                findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitForAwaitingCovered(controller, THREE_CARD_COUNT);
            FxDriver.onFxThread(() -> {
                findButton(scene, RESET_DECK_BUTTON_SELECTOR).fire();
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
                findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitForAwaitingCovered(controller, THREE_CARD_COUNT);
            for (int slotIndex = 0; slotIndex < THREE_CARD_COUNT; slotIndex++) {
                FxDriver.fireSlotClick(scene, controller, slotIndex);
                if (slotIndex < THREE_CARD_COUNT - 1) {
                    waitForRevealedAndAwaiting(controller, slotIndex);
                }
            }
            waitForCompletedSpread(controller, russianOracle, "");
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
            UiSmokeAssert.assertEquals(THREE_CARD_COUNT, spreadEntry.cardIds().size(), "три карты в записи расклада");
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

            openSettingsWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                controller.settingsWindow().selectTab(SettingsTab.APPLICATION);
                FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
                settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_BUTTON_ID).fire();
                assertClearHistoryConfirmationInFx(controller, russian, true);
                return null;
            });
            pressSettingsKey(controller, KeyCode.ESCAPE);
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
                settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_BUTTON_ID).fire();
                settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CANCEL_BUTTON_ID).fire();
                assertClearHistoryConfirmationInFx(controller, russian, false);
                UiSmokeAssert.assertEquals(2, controller.historyService().size(), "кнопка отмены сохранила историю");
                settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_BUTTON_ID).fire();
                settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_BUTTON_ID).fire();
                assertClearHistoryConfirmationInFx(controller, russian, false);
                UiSmokeAssert.assertEquals(
                        true,
                        controller.settingsWindow().isShowing(),
                        "окно настроек осталось открытым после очистки"
                );
                UiSmokeAssert.assertEquals(0, controller.historyService().size(), "подтверждение очистило историю");
                return null;
            });
            assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "очистка истории не сбросила текущее гадание"
            );
            pressSettingsKey(controller, KeyCode.ESCAPE);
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

            openSettingsWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                SettingsWindow settingsWindow = controller.settingsWindow();
                settingsWindow.selectTab(SettingsTab.GRAPHICS);
                FxDriver.forceSettingsLayoutInFx(settingsWindow);
                assertGraphicsFocusTargetsInFx(controller);
                return null;
            });
            FxDriver.onFxThread(() -> {
                settingsCheckBoxInFx(controller, SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID).fire();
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
            assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "выключение анимаций карт не сбросило гадание"
            );
            FxDriver.onFxThread(() -> {
                settingsCheckBoxInFx(controller, SettingsWindow.ORACLE_ANIMATIONS_TOGGLE_ID).fire();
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
            assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "выключение анимации Оракула не сбросило гадание"
            );
            FxDriver.onFxThread(() -> {
                settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTON_FLOAT_TOGGLE_ID).fire();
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
            assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "выключение левитации не сбросило гадание"
            );
            FxDriver.onFxThread(() -> {
                settingsCheckBoxInFx(controller, SettingsWindow.SMOOTH_SCROLL_TOGGLE_ID).fire();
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
            setSettingsStageHeight(controller, 480.0);
            FxDriver.onFxThread(() -> {
                controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
                settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS).setVvalue(0.0);
                return null;
            });
            FxDriver.waitUntil(
                    "содержимое вкладки Графика прокручивается при выключенной плавной прокрутке",
                    () -> FxDriver.onFxThread(() -> isScrollableInFx(
                            settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS)
                    )),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            pressSettingsKey(controller, KeyCode.PAGE_DOWN);
            FxDriver.onFxThread(() -> {
                ScrollPane graphicsScroll = settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
                double vvalue = graphicsScroll.getVvalue();
                if (vvalue <= 0.05) {
                    throw new IllegalStateException(
                            "Page Down при выключенной плавной прокрутке не прокрутил вкладку Графика сразу: vvalue=" + vvalue
                    );
                }
                return null;
            });
            for (int pageIndex = 0; pageIndex < 3; pageIndex++) {
                pressSettingsKey(controller, KeyCode.PAGE_DOWN);
            }
            FxDriver.waitUntil(
                    "нижняя секция видна после мгновенного Page Down",
                    () -> FxDriver.onFxThread(() -> isNodeVisibleInScrollPaneInFx(
                            settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS),
                            labelInFx(controller, SettingsWindow.MAGIC_BUTTONS_SECTION_CAPTION_ID)
                    )),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            for (int pageIndex = 0; pageIndex < 3; pageIndex++) {
                pressSettingsKey(controller, KeyCode.PAGE_UP);
            }
            FxDriver.onFxThread(() -> {
                ScrollPane graphicsScroll = settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
                if (graphicsScroll.getVvalue() > 0.05) {
                    throw new IllegalStateException(
                            "Page Up при выключенной плавной прокрутке не вернул вкладку Графика к началу: vvalue=" + graphicsScroll.getVvalue()
                    );
                }
                return null;
            });
            FxDriver.waitUntil(
                    "секция Окно видна после мгновенного Page Up",
                    () -> FxDriver.onFxThread(() -> isNodeVisibleInScrollPaneInFx(
                            settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS),
                            labelInFx(controller, SettingsWindow.WINDOW_SECTION_CAPTION_ID)
                    )),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.onFxThread(() -> {
                settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_MAXIMIZED_ID).requestFocus();
                return null;
            });
            FxDriver.onFxThread(() -> {
                sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID).requestFocus();
                return null;
            });
            FxDriver.waitUntil(
                    "программный фокус на нижнем контроле сразу прокрутил вкладку Графика без анимации",
                    () -> FxDriver.onFxThread(() -> {
                        ScrollPane graphicsScroll = settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
                        return graphicsScroll.getVvalue() > 0.5
                        && isNodeVisibleInScrollPaneInFx(
                                graphicsScroll,
                                sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID)
                        );
                    }),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.onFxThread(() -> {
                settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_MAXIMIZED_ID).requestFocus();
                return null;
            });
            FxDriver.waitUntil(
                    "программный фокус вернул вкладку Графика к секции Окно без анимации",
                    () -> FxDriver.onFxThread(() -> {
                        ScrollPane graphicsScroll = settingsTabScrollPaneInFx(controller, SettingsTab.GRAPHICS);
                        return graphicsScroll.getVvalue() <= 0.05
                        && isNodeVisibleInScrollPaneInFx(
                                graphicsScroll,
                                labelInFx(controller, SettingsWindow.WINDOW_SECTION_CAPTION_ID)
                        );
                    }),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            setSettingsStageHeight(controller, 680.0);
            assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "выключение плавной прокрутки не сбросило гадание"
            );
            FxDriver.onFxThread(() -> {
                settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_DETAILED_ID).fire();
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
                        settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_DETAILED_ID).isSelected(),
                        "радиокнопка детального выбрана"
                );
                return null;
            });
            assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "переключение варианта Оракула не сбросило гадание"
            );
            selectLanguage(controller, InterfaceLanguage.EN);
            FxDriver.onFxThread(() -> {
                controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
                FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
                UiSmokeAssert.assertEquals(
                        resourceText(InterfaceLanguage.EN, "settings.graphics.section.animations"),
                        labelInFx(controller, SettingsWindow.ANIMATIONS_SECTION_CAPTION_ID).getText(),
                        "английский заголовок раздела анимаций"
                );
                UiSmokeAssert.assertEquals(
                        resourceText(InterfaceLanguage.EN, "settings.graphics.cardAnimations"),
                        settingsCheckBoxInFx(controller, SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID).getText(),
                        "английская подпись анимаций карт"
                );
                UiSmokeAssert.assertEquals(
                        false,
                        settingsCheckBoxInFx(controller, SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID).isSelected(),
                        "выбор анимаций сохранён при смене языка"
                );
                UiSmokeAssert.assertEquals(
                        true,
                        settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_DETAILED_ID).isSelected(),
                        "вариант Оракула сохранён при смене языка"
                );
                return null;
            });
            selectLanguage(controller, InterfaceLanguage.RU);
            FxDriver.onFxThread(() -> {
                controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
                FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
                UiSmokeAssert.assertEquals(
                        resourceText(InterfaceLanguage.RU, "settings.graphics.section.animations"),
                        labelInFx(controller, SettingsWindow.ANIMATIONS_SECTION_CAPTION_ID).getText(),
                        "русский заголовок раздела анимаций"
                );
                return null;
            });
            pressSettingsKey(controller, KeyCode.ESCAPE);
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
            Thread.sleep(INITIAL_ANIMATION_DELAY_MS);
            Point2D magicBeforeWait = FxDriver.onFxThread(() -> controller.magicButtonCenter(0).orElseThrow());
            Thread.sleep(MAGIC_BOB_DELAY_MS);
            Point2D magicAfterWait = FxDriver.onFxThread(() -> controller.magicButtonCenter(0).orElseThrow());
            if (magicBeforeWait.distance(magicAfterWait) > 0.05) {
                throw new IllegalStateException(
                        "Выключенная левитация магических кнопок не удержала позицию: " + magicBeforeWait + " -> " + magicAfterWait
                );
            }

            openSettingsWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                SettingsWindow settingsWindow = controller.settingsWindow();
                settingsWindow.selectTab(SettingsTab.GRAPHICS);
                FxDriver.forceSettingsLayoutInFx(settingsWindow);
                settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_1280X720_ID).fire();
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
                    && Math.abs(stage.getWidth() - expectedBounds.width()) <= LAYOUT_TOLERANCE_PIXELS
                    && Math.abs(stage.getHeight() - expectedBounds.height()) <= LAYOUT_TOLERANCE_PIXELS),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            assertReadingPreserved(
                    controller,
                    spreadCardRu,
                    spreadPredictionRu,
                    spreadChatRu,
                    TarotPhase.COMPLETE,
                    THREE_CARD_COUNT,
                    spreadDeckCounterRu,
                    "смена режима окна не сбросила гадание"
            );
            pressSettingsKey(controller, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто после режима окна",
                    () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
        } finally {
            FxDriver.onFxThread(() -> {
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

    private static void restoreHistoryFileProperty(String previousHistoryFile) {
        if (previousHistoryFile == null) {
            System.clearProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY);
        } else {
            System.setProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, previousHistoryFile);
        }
    }

    private static String resourceText(InterfaceLanguage language, String key) {
        Locale locale = language == InterfaceLanguage.EN ? Locale.ENGLISH : Locale.ROOT;
        return ResourceBundle.getBundle(ResourcePaths.MESSAGES_BUNDLE, locale).getString(key);
    }

    private static void openHistoryWindowViaMenu(TarotController controller) throws Exception {
        openAppMenu(controller);
        FxDriver.onFxThread(() -> {
            appMenuButtonInFx(controller, MENU_HISTORY_ITEM_ID).fire();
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
        assertNoShowingPopupWindowInFx(description + ": окно истории");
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
        Node overlay = settingsNodeInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_OVERLAY_ID);
        UiSmokeAssert.assertEquals(expectedVisible, overlay.isVisible(), "видимость подтверждения очистки истории");
        if (!expectedVisible) {
            return;
        }
        UiSmokeAssert.assertEquals(true, overlay.isManaged(), "подтверждение очистки участвует в раскладке");
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmTitle(),
                labelInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_TITLE_ID).getText(),
                "заголовок подтверждения очистки"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmMessage(),
                labelInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_MESSAGE_ID).getText(),
                "сообщение подтверждения очистки"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmAcceptLabel(),
                settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_BUTTON_ID).getText(),
                "кнопка подтверждения очистки"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmCancelLabel(),
                settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CANCEL_BUTTON_ID).getText(),
                "кнопка отмены очистки"
        );
    }

    private static void assertGraphicsFocusTargetsInFx(TarotController controller) {
        SettingsWindow settingsWindow = controller.settingsWindow();
        List<Node> expectedTargets = List.of(
                settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_MAXIMIZED_ID),
                settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_1280X720_ID),
                settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_1600X900_ID),
                settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_1920X1080_ID),
                settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_FULLSCREEN_ID),
                settingsCheckBoxInFx(controller, SettingsWindow.PARTICLES_TOGGLE_ID),
                settingsCheckBoxInFx(controller, SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID),
                settingsCheckBoxInFx(controller, SettingsWindow.ORACLE_ANIMATIONS_TOGGLE_ID),
                settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTON_FLOAT_TOGGLE_ID),
                settingsCheckBoxInFx(controller, SettingsWindow.SMOOTH_SCROLL_TOGGLE_ID),
                settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_FAST_ID),
                settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_DETAILED_ID),
                settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID),
                sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID)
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

    private static ScrollPane settingsTabScrollPaneInFx(TarotController controller, SettingsTab tab) {
        Node node = controller.settingsWindow().findNodeById(SettingsWindow.TAB_SCROLL_ID_PREFIX + tab.code());
        if (!(node instanceof ScrollPane scrollPane)) {
            throw new IllegalStateException("Не найден ScrollPane вкладки настроек: " + tab);
        }
        return scrollPane;
    }

    private static void assertSettingsTabScrollPaneInFx(ScrollPane scrollPane, VBox expectedContent, String description) {
        if (scrollPane == null) {
            throw new IllegalStateException(description + ": отсутствует ScrollPane вкладки");
        }
        UiSmokeAssert.assertEquals(
                expectedContent,
                scrollPane.getContent(),
                description + ": содержимое ScrollPane вкладки"
        );
        UiSmokeAssert.assertEquals(
                true,
                scrollPane.isFitToWidth(),
                description + ": ScrollPane вкладки растянут по ширине"
        );
        UiSmokeAssert.assertEquals(
                ScrollBarPolicy.NEVER,
                scrollPane.getHbarPolicy(),
                description + ": горизонтальная прокрутка скрыта"
        );
        UiSmokeAssert.assertEquals(
                ScrollBarPolicy.AS_NEEDED,
                scrollPane.getVbarPolicy(),
                description + ": вертикальная прокрутка по необходимости"
        );
        if (!scrollPane.getStyleClass().contains("settings-tab-scroll")) {
            throw new IllegalStateException(
                    description + ": у ScrollPane вкладки нет стилевого класса settings-tab-scroll"
            );
        }
    }

    private static void assertGraphicsSectionOrderInFx(TarotController controller) {
        VBox content = controller.settingsWindow().graphicsTabContent();
        List<Node> sections = content.getChildrenUnmodifiable();
        UiSmokeAssert.assertEquals(4, sections.size(), "число секций вкладки Графика");
        assertSectionCaption(sections.get(0), SettingsWindow.WINDOW_SECTION_CAPTION_ID, "первая секция Графика");
        assertSectionCaption(sections.get(1), SettingsWindow.ANIMATIONS_SECTION_CAPTION_ID, "вторая секция Графика");
        assertSectionCaption(sections.get(2), SettingsWindow.ORACLE_SECTION_CAPTION_ID, "третья секция Графика");
        assertSectionCaption(
                sections.get(3),
                SettingsWindow.MAGIC_BUTTONS_SECTION_CAPTION_ID,
                "четвёртая секция Графика"
        );
        List<String> windowSectionIds = new ArrayList<>();
        for (Node child : ((VBox) sections.get(0)).getChildrenUnmodifiable()) {
            windowSectionIds.add(child.getId());
        }
        UiSmokeAssert.assertEquals(
                List.of(
                        SettingsWindow.WINDOW_SECTION_CAPTION_ID,
                        SettingsWindow.WINDOW_MODE_MAXIMIZED_ID,
                        SettingsWindow.WINDOW_MODE_1280X720_ID,
                        SettingsWindow.WINDOW_MODE_1600X900_ID,
                        SettingsWindow.WINDOW_MODE_1920X1080_ID,
                        SettingsWindow.WINDOW_MODE_FULLSCREEN_ID
                ),
                windowSectionIds,
                "состав секции Окно: пресеты, затем Полный экран"
        );
    }

    private static void assertSectionCaption(Node section, String expectedCaptionId, String description) {
        if (!(section instanceof VBox sectionBox) || sectionBox.getChildrenUnmodifiable().isEmpty()) {
            throw new IllegalStateException(description + ": секция должна быть непустым VBox");
        }
        UiSmokeAssert.assertEquals(
                expectedCaptionId,
                sectionBox.getChildrenUnmodifiable().getFirst().getId(),
                description + ": заголовок секции"
        );
    }

    private static void assertGraphicsSectionsVerticalOrderInFx(TarotController controller) {
        List<String> captionIds = List.of(
                SettingsWindow.WINDOW_SECTION_CAPTION_ID,
                SettingsWindow.ANIMATIONS_SECTION_CAPTION_ID,
                SettingsWindow.ORACLE_SECTION_CAPTION_ID,
                SettingsWindow.MAGIC_BUTTONS_SECTION_CAPTION_ID
        );
        double previousBottom = Double.NEGATIVE_INFINITY;
        for (String captionId : captionIds) {
            Bounds captionBounds = boundsInScene(labelInFx(controller, captionId));
            if (captionBounds.getMinY() < previousBottom - LAYOUT_TOLERANCE_PIXELS) {
                throw new IllegalStateException(
                        "Секции вкладки Графика идут не в порядке Окно → Анимации → Оракул → Магические кнопки: "
                        + captionId
                        + " ("
                        + captionBounds
                        + ")"
                );
            }
            previousBottom = captionBounds.getMaxY();
        }
    }

    private static boolean isScrollableInFx(ScrollPane scrollPane) {
        Node content = scrollPane.getContent();
        return content != null
                && scrollPane.getViewportBounds().getHeight() > 0.0
                && content.getBoundsInLocal().getHeight() > scrollPane.getViewportBounds().getHeight() + 5.0;
    }

    private static boolean isNodeVisibleInScrollPaneInFx(ScrollPane scrollPane, Node node) {
        if (node == null) {
            return false;
        }
        Node viewport = scrollPane.lookup(".viewport");
        if (viewport == null) {
            return false;
        }
        Bounds viewportBounds = boundsInScene(viewport);
        if (viewportBounds.getWidth() <= 0.0 || viewportBounds.getHeight() <= 0.0) {
            return false;
        }
        Bounds nodeBounds = boundsInScene(node);
        return nodeBounds.getMinY() >= viewportBounds.getMinY() - LAYOUT_TOLERANCE_PIXELS
                && nodeBounds.getMaxY() <= viewportBounds.getMaxY() + LAYOUT_TOLERANCE_PIXELS
                && nodeBounds.getMinX() >= viewportBounds.getMinX() - LAYOUT_TOLERANCE_PIXELS
                && nodeBounds.getMaxX() <= viewportBounds.getMaxX() + LAYOUT_TOLERANCE_PIXELS;
    }

    private static void assertNodeVisibleInScrollPaneInFx(ScrollPane scrollPane, Node node, String description) {
        if (!isNodeVisibleInScrollPaneInFx(scrollPane, node)) {
            throw new IllegalStateException(
                    description
                    + ": элемент не виден в прокручиваемой области, bounds="
                    + boundsInScene(node)
                    + ", viewport="
                    + boundsInScene(scrollPane.lookup(".viewport"))
            );
        }
    }

    private static void setSettingsStageHeight(TarotController controller, double height) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().stage().setHeight(height);
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек приняло высоту " + height,
                () -> FxDriver.onFxThread(() -> Math.abs(controller.settingsWindow().scene().getHeight() - height) <= 24.0),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
            return null;
        });
    }

    private static void assertExportMagicSlotsInFx(TarotController controller) {
        MagicButtonOverlay overlay = requiredMagicOverlay(controller);
        UiSmokeAssert.assertEquals(9, overlay.buttonCount(), "число магических кнопок после завершения гадания");
        UiSmokeAssert.assertEquals(
                COMPLETED_READING_MAGIC_SLOTS,
                overlay.visibleSlotIndices(),
                "слоты магических кнопок после завершения гадания"
        );
        Node copyButton = controller.copyPredictionButton;
        Node exportButton = controller.exportPredictionButton;
        UiSmokeAssert.assertEquals(false, copyButton.isDisabled(), "кнопка Копировать активна после гадания");
        UiSmokeAssert.assertEquals(false, exportButton.isDisabled(), "кнопка Экспорт активна после гадания");
        double radius = overlay.buttonRadius();
        Bounds copyBounds = boundsInScene(copyButton);
        Bounds exportBounds = boundsInScene(exportButton);
        Point2D copyCenter = overlay.buttonCenter(7).orElseThrow();
        Point2D exportCenter = overlay.buttonCenter(8).orElseThrow();
        if (copyCenter.getX() + radius > copyBounds.getMinX() + LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    "Магическая кнопка копирования (слот 7) перекрывает кнопку Копировать: center="
                    + copyCenter
                    + ", target="
                    + copyBounds
            );
        }
        if (exportCenter.getY() + radius > exportBounds.getMinY() + LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    "Магическая кнопка экспорта (слот 8) перекрывает кнопку Экспорт: center=" + exportCenter + ", target=" + exportBounds
            );
        }
        if (copyCenter.distance(exportCenter) < radius * 2.0 - LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    "Магические кнопки копирования и экспорта перекрывают друг друга: " + copyCenter + " и " + exportCenter
            );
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

    private static void toggleOracleSpeech(TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.SOUND);
            settingsCheckBoxInFx(controller, ORACLE_SPEECH_ITEM_ID).fire();
            return null;
        });
    }

    private static void assertOnlyLanguageSwitchEvents(List<String> switchEvents, String description) {
        if (switchEvents.equals(List.of(RecordingSoundEffects.UI_CLICK_EVENT))
                || switchEvents.equals(List.of(
                        RecordingSoundEffects.UI_CLICK_EVENT,
                        RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT
                ))) {
            return;
        }
        throw new IllegalStateException(description + " вызвала лишние звуковые события: " + switchEvents);
    }

    private static void runAutoShuffleFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            OracleTextService oracleService,
            Path outputDirectory
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        for (int spreadIndex = 0; spreadIndex < MAJOR_DECK_SIZE; spreadIndex++) {
            FxDriver.onFxThread(() -> {
                findButton(scene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitForAwaitingCovered(controller, ONE_CARD_COUNT);
            FxDriver.fireSlotClick(scene, controller, 0);
        }
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, 0, MAJOR_DECK_SIZE),
                "колода старших арканов исчерпана перед автоматическим перемешиванием"
        );
        FxDriver.onFxThread(() -> {
            findButton(scene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        FxDriver.waitUntil(
                "фаза перемешивания колоды",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.SHUFFLING,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE, MAJOR_DECK_SIZE),
                "счётчик показывает полную колоду во время перемешивания"
        );
        UiSmokeAssert.assertEquals(
                0,
                FxDriver.onFxThread(() -> controller.tarot.slotCount()),
                "во время перемешивания карты не разданы"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.chat.getText()),
                "призыв не начат до конца перемешивания"
        );
        Node shuffleCanvasNode = FxDriver.canvasNode(scene);
        FxDriver.movePointerTo(scene, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS);
        assertDefaultMagicCursor(shuffleCanvasNode, "курсор во время перемешивания");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover во время перемешивания отсутствует"
        );
        WritableImage shuffleStartFrame = FxDriver.snapshot(scene);
        FxDriver.save(shuffleStartFrame, outputDirectory.resolve("12-auto-shuffle-start.png"));
        UiSmokeAssert.assertHasContent(shuffleStartFrame, "начало анимации перемешивания");
        Thread.sleep(SHUFFLE_MID_DELAY_MS);
        WritableImage shuffleMidFrame = FxDriver.snapshot(scene);
        FxDriver.save(shuffleMidFrame, outputDirectory.resolve("12-auto-shuffle-mid.png"));
        UiSmokeAssert.assertHasContent(shuffleMidFrame, "середина анимации перемешивания");
        UiSmokeAssert.assertFramesDiffer(shuffleStartFrame, shuffleMidFrame, "анимация перемешивания колоды");
        FxDriver.onFxThread(() -> {
            String chatBeforeClick = controller.chat.getText();
            Event.fireEvent(
                    controller.oracle,
                    FxDriver.createMouseClick(
                            controller.oracle,
                            FREE_SPACE_POINT_INSET_PIXELS,
                            FREE_SPACE_POINT_INSET_PIXELS
                    )
            );
            UiSmokeAssert.assertEquals(
                    TarotPhase.SHUFFLING,
                    controller.tarot.phase(),
                    "пропуск печати по свободному месту не ускорил перемешивание"
            );
            UiSmokeAssert.assertEquals(0, controller.tarot.slotCount(), "клики не раздали карты во время перемешивания");
            UiSmokeAssert.assertEquals(
                    chatBeforeClick,
                    controller.chat.getText(),
                    "пропуск не запустил призыв во время перемешивания"
            );
            Event.fireEvent(
                    shuffleCanvasNode,
                    FxDriver.createMouseClick(
                            shuffleCanvasNode,
                            FREE_SPACE_POINT_INSET_PIXELS,
                            FREE_SPACE_POINT_INSET_PIXELS
                    )
            );
            UiSmokeAssert.assertEquals(
                    TarotPhase.SHUFFLING,
                    controller.tarot.phase(),
                    "клик по пустому Canvas не ускорил перемешивание"
            );
            UiSmokeAssert.assertEquals(
                    0,
                    controller.tarot.slotCount(),
                    "клик по Canvas не раздал карты во время перемешивания"
            );
            return null;
        });
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "призыв с фразой о перемешивании",
                () -> isReshufflePrompt(FxDriver.onFxThread(() -> controller.chat.getText()), oracleText),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        WritableImage autoShuffleFaceDownFrame = FxDriver.snapshot(scene);
        FxDriver.save(autoShuffleFaceDownFrame, outputDirectory.resolve("12-auto-shuffle-face-down.png"));
        UiSmokeAssert.assertHasContent(autoShuffleFaceDownFrame, "обложка после перемешивания");
        FxDriver.fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта после автоматического перемешивания"
        );
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание после перемешивания"
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE - 1, MAJOR_DECK_SIZE),
                "счётчик после вытягивания карты из перемешанной колоды"
        );
        WritableImage autoShuffleCompleteFrame = FxDriver.snapshot(scene);
        FxDriver.save(autoShuffleCompleteFrame, outputDirectory.resolve("12-auto-shuffle-complete.png"));
        UiSmokeAssert.assertHasContent(autoShuffleCompleteFrame, "расклад после автоматического перемешивания");
        FxDriver.onFxThread(() -> {
            findButton(scene, RESET_DECK_BUTTON_SELECTOR).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                false,
                FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.SHUFFLING,
                "ручной сброс колоды не запускает анимацию перемешивания"
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE, MAJOR_DECK_SIZE),
                "ручной сброс восстановил полную колоду"
        );
        Thread.sleep(RESET_DELAY_MS);
        UiSmokeAssert.assertEquals(
                false,
                FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.SHUFFLING
                || FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.DEALING,
                "после ручного сброса перемешивание и раздача не запускаются"
        );
        WritableImage manualResetFrame = FxDriver.snapshot(scene);
        FxDriver.save(manualResetFrame, outputDirectory.resolve("12-manual-reset-after-shuffle.png"));
        UiSmokeAssert.assertHasContent(manualResetFrame, "сцена после ручного сброса");
    }

    private static void runShuffleCancellationFlow(
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            SoundSettingsPreferences isolatedSoundPreferences,
            KeyBindingsPreferences isolatedKeyBindingsPreferences,
            LinkOpenerRecorder linkOpenerRecorder,
            OracleTextService oracleService,
            Path outputDirectory
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        AtomicReference<TarotService> shuffleServiceReference = new AtomicReference<>();
        AtomicReference<Scene> shuffleSceneReference = new AtomicReference<>();
        AtomicReference<TarotController> shuffleControllerReference = new AtomicReference<>();
        Stage shuffleStage = FxDriver.onFxThread(() -> {
            FXMLLoader loader = new FXMLLoader(UiSmokeRunner.class.getResource(ResourcePaths.FXML_VIEW));
            loader.setControllerFactory(controllerType -> {
                if (controllerType == TarotController.class) {
                    TarotService tarotService = new TarotService(new Random(RANDOM_SEED));
                    shuffleServiceReference.set(tarotService);
                    TarotControllerDependencies dependencies = new TarotControllerDependencies(
                            isolatedLanguagePreferences,
                            isolatedSoundPreferences,
                            isolatedKeyBindingsPreferences,
                            tarotService,
                            deterministicOracleService(),
                            TYPING_FRAME_MILLIS,
                            linkOpenerRecorder,
                            linkOpenerRecorder,
                            SilentSoundEffects.INSTANCE,
                            SilentMusicEngine.INSTANCE,
                            Platform::exit
                    );
                    return new TarotController(dependencies);
                }
                throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
            });
            Parent root = loader.load();
            TarotController shuffleController = loader.getController();
            Scene shuffleScene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
            shuffleScene.getStylesheets().add(UiSmokeRunner.class
                .getResource(ResourcePaths.STYLES_CSS)
                .toExternalForm()
            );
            shuffleScene.getStylesheets().add(UiSmokeRunner.class
                .getResource(ResourcePaths.THEME_CSS)
                .toExternalForm());
            AppCursors.applyDefaultCursor(shuffleScene);
            Stage stage = new Stage();
            stage.setTitle("OracleFX UI smoke — отмена перемешивания");
            stage.setScene(shuffleScene);
            stage.show();
            shuffleSceneReference.set(shuffleScene);
            shuffleControllerReference.set(shuffleController);
            return stage;
        });
        try {
            Scene shuffleScene = shuffleSceneReference.get();
            TarotController shuffleController = shuffleControllerReference.get();
            TarotService shuffleService = shuffleServiceReference.get();
            depleteMajorDeck(shuffleService);
            FxDriver.onFxThread(() -> {
                findButton(shuffleScene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.waitUntil(
                    "перемешивание перед сбросом",
                    () -> FxDriver.onFxThread(() -> shuffleController.tarot.phase()) == TarotPhase.SHUFFLING,
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            Messages russian = new Messages(InterfaceLanguage.RU);
            assertDeckCounter(
                    shuffleScene,
                    russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE, MAJOR_DECK_SIZE),
                    "счётчик старших арканов в перемешивании перед сбросом"
            );
            FxDriver.onFxThread(() -> {
                findButton(shuffleScene, RESET_DECK_BUTTON_SELECTOR).fire();
                assertResetCleanInFx(shuffleScene, shuffleController, russian, "сброс во время перемешивания");
                return null;
            });
            UiSmokeAssert.assertEquals(
                    false,
                    FxDriver.onFxThread(() -> shuffleController.tarot.phase()) == TarotPhase.SHUFFLING,
                    "сброс во время перемешивания отменил анимацию"
            );
            assertSelectedLanguage(shuffleController, InterfaceLanguage.RU);
            assertResetSettlesCleanly(
                    shuffleScene,
                    shuffleController,
                    russian,
                    DeckKind.MAJOR_ARCANA,
                    MAJOR_DECK_SIZE,
                    oracleText,
                    "сброс во время перемешивания"
            );
            WritableImage resetDuringShuffleFrame = FxDriver.snapshot(shuffleScene);
            FxDriver.save(resetDuringShuffleFrame, outputDirectory.resolve("13-reset-during-shuffle.png"));
            UiSmokeAssert.assertHasContent(resetDuringShuffleFrame, "сцена после сброса во время перемешивания");

            depleteMajorDeck(shuffleService);
            FxDriver.onFxThread(() -> {
                findButton(shuffleScene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.waitUntil(
                    "перемешивание перед новым раскладом",
                    () -> FxDriver.onFxThread(() -> shuffleController.tarot.phase()) == TarotPhase.SHUFFLING,
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.onFxThread(() -> {
                findButton(shuffleScene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitForAwaitingCovered(shuffleController, ONE_CARD_COUNT);
            FxDriver.waitUntil(
                    "призыв нового расклада после отмены перемешивания",
                    () -> oracleText
                        .drawPrompt()
                        .contains(FxDriver.onFxThread(() -> shuffleController.chat.getText())),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            Thread.sleep(SHUFFLE_CANCEL_SETTLE_DELAY_MS);
            UiSmokeAssert.assertEquals(
                    TarotPhase.AWAITING_CHOICE,
                    FxDriver.onFxThread(() -> shuffleController.tarot.phase()),
                    "запоздавший колбэк отменённого перемешивания не изменил новую сцену"
            );
            UiSmokeAssert.assertEquals(
                    1,
                    FxDriver.onFxThread(() -> shuffleController.tarot.slotCount()),
                    "новый расклад сохранил единственную карту после отмены перемешивания"
            );
            assertOracleVariant(
                    FxDriver.onFxThread(() -> shuffleController.chat.getText()),
                    oracleText.drawPrompt(),
                    "отменённое перемешивание не добавило фразу в новый расклад"
            );
            assertDeckCounter(
                    shuffleScene,
                    russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                    "счётчик полной колоды после отмены перемешивания"
            );
            WritableImage canceledShuffleFrame = FxDriver.snapshot(shuffleScene);
            FxDriver.save(canceledShuffleFrame, outputDirectory.resolve("13-cancel-shuffle-new-spread.png"));
            UiSmokeAssert.assertHasContent(canceledShuffleFrame, "новый расклад после отмены перемешивания");
            FxDriver.fireSlotClick(shuffleScene, shuffleController, 0);
            waitForCompletedSpread(shuffleController, oracleText, "");
            assertDeckCounter(
                    shuffleScene,
                    russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                    "счётчик полной колоды после завершения нового расклада"
            );
        } finally {
            FxDriver.onFxThread(() -> {
                shuffleStage.setScene(null);
                shuffleStage.close();
                return null;
            });
        }
    }

    private static void depleteMajorDeck(TarotService service) {
        for (int cardIndex = 0; cardIndex < MAJOR_DECK_SIZE; cardIndex++) {
            service.startSpread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE).drawNext();
        }
    }

    private static OracleTextService deterministicOracleService() {
        return new OracleTextService(new Random(RANDOM_SEED));
    }

    private static boolean isPartialOracleVariant(String text, List<String> variants) {
        if (text.isEmpty()) {
            return false;
        }
        for (String variant : variants) {
            if (variant.startsWith(text) && text.length() < variant.length()) {
                return true;
            }
        }
        return false;
    }

    private static boolean isReshufflePrompt(String text, OracleTextVariants oracleText) {
        for (String reshuffle : oracleText.reshufflePhrase()) {
            for (String prompt : oracleText.drawPrompt()) {
                if ((reshuffle + RESHUFFLE_PROMPT_SEPARATOR + prompt).equals(text)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void assertOracleVariant(String actual, List<String> variants, String description) {
        if (!variants.contains(actual)) {
            throw new IllegalStateException(description + ": неожиданная реплика Оракула: «" + actual + "»");
        }
    }

    private static void waitForAwaitingCovered(TarotController controller, int expectedSlotCount) throws Exception {
        FxDriver.waitUntil(
                "ожидание выбора обложек: " + expectedSlotCount,
                () -> FxDriver.onFxThread(() -> {
                    if (controller.tarot.phase() != TarotPhase.AWAITING_CHOICE
                    || controller.tarot.slotCount() != expectedSlotCount) {
                        return false;
                    }
                    for (int slotIndex = 0; slotIndex < expectedSlotCount; slotIndex++) {
                        if (controller.tarot.slotState(slotIndex) != SlotRevealState.COVERED) {
                            return false;
                        }
                    }
                    return true;
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void waitForRevealedAndAwaiting(TarotController controller, int revealedSlotIndex) throws Exception {
        FxDriver.waitUntil(
                "раскрытие слота " + revealedSlotIndex,
                () -> FxDriver.onFxThread(() -> {
                    if (controller.tarot.phase() != TarotPhase.AWAITING_CHOICE) {
                        return false;
                    }
                    return controller.tarot.slotState(revealedSlotIndex) == SlotRevealState.REVEALED;
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void waitForCompletedSpread(
            TarotController controller,
            OracleTextVariants oracleText,
            String previousPredictionText
    ) throws Exception {
        FxDriver.waitUntil(
                "завершение расклада",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.COMPLETE,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitUntil(
                "вступление Оракула после расклада",
                () -> oracleText.intro().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitUntilTextStable(
                controller,
                tarotController -> tarotController.prediction.getText(),
                previousPredictionText,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void waitForSimultaneousIntroAndPrediction(TarotController controller, OracleTextVariants oracleText)
            throws Exception {
        FxDriver.waitUntil(
                "одновременный запуск вступления и предсказания",
                () -> FxDriver.onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    String predictionText = controller.prediction.getText();
                    return !predictionText.isBlank() && isPartialOracleVariant(chatText, oracleText.intro());
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void runMinimumWindowFlow(
            Scene scene,
            TarotController controller,
            OracleTextService oracleService,
            Path outputDirectory
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        Stage stage = FxDriver.onFxThread(() -> {
            if (scene.getWindow() instanceof Stage mainStage) {
                return mainStage;
            }
            throw new IllegalStateException("Сцена UI smoke не привязана к окну");
        });
        FxDriver.onFxThread(() -> {
            stage.setWidth(TarotApplication.MIN_WIDTH);
            stage.setHeight(TarotApplication.MIN_HEIGHT);
            return null;
        });
        FxDriver.waitUntil(
                "окно уменьшено до минимального размера",
                () -> FxDriver.onFxThread(() -> Math.abs(stage.getWidth() - TarotApplication.MIN_WIDTH) <= LAYOUT_TOLERANCE_PIXELS
                && Math.abs(stage.getHeight() - TarotApplication.MIN_HEIGHT) <= LAYOUT_TOLERANCE_PIXELS),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.forceLayout(scene);
        FxDriver.onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        for (int slotIndex = 0; slotIndex < THREE_CARD_COUNT; slotIndex++) {
            FxDriver.fireSlotClick(scene, controller, slotIndex);
            if (slotIndex < THREE_CARD_COUNT - 1) {
                waitForRevealedAndAwaiting(controller, slotIndex);
            }
        }
        waitForCompletedSpread(controller, oracleText, "");
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 0);
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PRESENT), 1);
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.FUTURE), 2);
        FxDriver.forceLayout(scene);
        assertMinimumWindowLayout(scene, controller);
        assertAppMenuUsableAtMinimumWindow(scene, controller);
        FxDriver.forceLayout(scene);
        assertCardTextFitsWithoutVerticalScrollBar(controller, "расклад на три карты на минимальном окне");
        assertPredictionRemainsScrollable(controller);
        WritableImage minimumWindowFrame = FxDriver.snapshot(scene);
        FxDriver.save(minimumWindowFrame, outputDirectory.resolve("14-min-window-three-cards.png"));
        UiSmokeAssert.assertHasContent(minimumWindowFrame, "расклад на три карты на минимальном окне");
    }

    private static void assertMinimumWindowLayout(Scene scene, TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            assertPanelsWithinScene(scene, controller);
            assertTopPanelContents(scene, controller);
            assertRightPanelContents(controller);
            assertBottomPanelContents(scene, controller);
            assertSlotsAvailable(scene, controller);
            assertPositionLabelsInsideCanvas(scene);
            return null;
        });
    }

    private static void assertPanelsWithinScene(Scene scene, TarotController controller) {
        Bounds sceneBounds = new BoundingBox(0.0, 0.0, scene.getWidth(), scene.getHeight());
        Bounds topBounds = boundsInScene(requiredNode(scene.lookup(".top-panel"), "верхняя панель"));
        Bounds bottomBounds = boundsInScene(requiredNode(controller.questionField.getParent(), "нижняя панель"));
        Bounds rightBounds = boundsInScene(requiredNode(controller.chat.getParent(), "правая панель"));
        Bounds tarotBounds = boundsInScene(controller.tarot);
        Bounds canvasBounds = boundsInScene(FxDriver.canvasNodeInFx(scene));
        assertWithin(topBounds, sceneBounds, "верхняя панель внутри окна");
        assertWithin(bottomBounds, sceneBounds, "нижняя панель внутри окна");
        assertWithin(rightBounds, sceneBounds, "правая панель внутри окна");
        assertWithin(tarotBounds, sceneBounds, "сцена карт внутри окна");
        assertWithin(canvasBounds, tarotBounds, "полотно карт внутри сцены карт");
        assertNoOverlap(topBounds, bottomBounds, "верхняя и нижняя панели");
        assertNoOverlap(topBounds, rightBounds, "верхняя и правая панели");
        assertNoOverlap(topBounds, tarotBounds, "верхняя панель и сцена карт");
        assertNoOverlap(bottomBounds, rightBounds, "нижняя и правая панели");
        assertNoOverlap(bottomBounds, tarotBounds, "нижняя панель и сцена карт");
        assertNoOverlap(rightBounds, tarotBounds, "правая панель и сцена карт");
    }

    private static void assertTopPanelContents(Scene scene, TarotController controller) {
        Bounds topBounds = boundsInScene(requiredNode(scene.lookup(".top-panel"), "верхняя панель"));
        Node deckCounter = deckCounterLabelInFx(scene, "на минимальном окне");
        Node settingsMenu = requiredNode(controller.settingsMenu, "меню настроек");
        assertWithin(boundsInScene(deckCounter), topBounds, "счётчик внутри верхней панели");
        assertWithin(boundsInScene(settingsMenu), topBounds, "меню настроек внутри верхней панели");
        assertNoOverlap(boundsInScene(deckCounter), boundsInScene(settingsMenu), "счётчик и меню настроек");
        assertNotClipped(deckCounter, "счётчик активной колоды");
    }

    private static void assertRightPanelContents(TarotController controller) {
        Bounds rightBounds = boundsInScene(requiredNode(controller.chat.getParent(), "правая панель"));
        Node[] rightChildren = {controller.chat, controller.card, controller.prediction};
        String[] rightNames = {"чат", "область карт", "предсказание"};
        for (int childIndex = 0; childIndex < rightChildren.length; childIndex++) {
            assertWithin(
                    boundsInScene(rightChildren[childIndex]),
                    rightBounds,
                    rightNames[childIndex] + " внутри правой панели"
            );
            if (childIndex > 0) {
                assertNoOverlap(
                        boundsInScene(rightChildren[childIndex - 1]),
                        boundsInScene(rightChildren[childIndex]),
                        "соседние области правой панели: " + rightNames[childIndex - 1] + " и " + rightNames[childIndex]
                );
            }
        }
    }

    private static void assertBottomPanelContents(Scene scene, TarotController controller) {
        Bounds bottomBounds = boundsInScene(requiredNode(controller.questionField.getParent(), "нижняя панель"));
        Node[] bottomChildren = {
                findButton(scene, FULL_DECK_ONE_BUTTON_SELECTOR),
                findButton(scene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR),
                findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR),
                findButton(scene, MAJOR_ARCANA_THREE_BUTTON_SELECTOR),
                findButton(scene, RESET_DECK_BUTTON_SELECTOR),
                controller.questionField,
        };
        String[] bottomNames = {
                "Полная колода",
                "Старшие арканы",
                "Полная · 3 карты",
                "Старшие · 3 карты",
                "Сброс колоды",
                "поле вопроса",
        };
        for (int childIndex = 0; childIndex < bottomChildren.length; childIndex++) {
            Node child = bottomChildren[childIndex];
            Bounds childBounds = boundsInScene(child);
            assertWithin(childBounds, bottomBounds, bottomNames[childIndex] + " внутри нижней панели");
            assertBottomChildFits(controller, child, childBounds, bottomNames[childIndex]);
            if (childIndex > 0) {
                assertNoOverlap(
                        boundsInScene(bottomChildren[childIndex - 1]),
                        childBounds,
                        "соседние элементы нижней панели: " + bottomNames[childIndex - 1] + " и " + bottomNames[childIndex]
                );
            }
        }
    }

    private static void assertBottomChildFits(
            TarotController controller,
            Node child,
            Bounds childBounds,
            String childName
    ) {
        if (child == controller.questionField) {
            if (childBounds.getWidth() + LAYOUT_TOLERANCE_PIXELS < controller.questionField.getMinWidth()) {
                throw new IllegalStateException(
                        "Поле вопроса сжато меньше минимальной ширины на минимальном окне: " + childBounds.getWidth()
                );
            }
            return;
        }
        assertNotClipped(child, "нижняя панель: " + childName);
    }

    private static void assertSlotsAvailable(Scene scene, TarotController controller) {
        Bounds canvasBounds = boundsInScene(FxDriver.canvasNodeInFx(scene));
        for (int slotIndex = 0; slotIndex < THREE_CARD_COUNT; slotIndex++) {
            Point2D center = controller.tarot.slotCenter(slotIndex);
            if (center.getX() <= 0.0
                    || center.getX() >= canvasBounds.getWidth()
                    || center.getY() <= 0.0
                    || center.getY() >= canvasBounds.getHeight()) {
                throw new IllegalStateException(
                        "Центр карты " + slotIndex + " вне полотна на минимальном окне: " + center
                );
            }
            UiSmokeAssert.assertEquals(
                    slotIndex,
                    controller.tarot.hitTest(center.getX(), center.getY()),
                    "карта " + slotIndex + " доступна для выбора на минимальном окне"
            );
        }
    }

    private static void assertPositionLabelsInsideCanvas(Scene scene) {
        Bounds canvasBounds = boundsInScene(FxDriver.canvasNodeInFx(scene));
        List<Label> labels = positionLabelsInFx(scene);
        if (labels.size() != THREE_CARD_COUNT) {
            throw new IllegalStateException(
                    "На минимальном окне ожидались три подписи позиций, получено " + labels.size()
            );
        }
        for (Label label : labels) {
            assertWithin(boundsInScene(label), canvasBounds, "подпись «" + label.getText() + "» внутри сцены карт");
        }
    }

    private static Node requiredNode(Node node, String description) {
        if (node == null) {
            throw new IllegalStateException("Не найден элемент: " + description);
        }
        return node;
    }

    private static Bounds boundsInScene(Node node) {
        return node.localToScene(node.getLayoutBounds());
    }

    private static void assertWithin(Bounds inner, Bounds outer, String description) {
        if (inner.getMinX() < outer.getMinX() - LAYOUT_TOLERANCE_PIXELS
                || inner.getMinY() < outer.getMinY() - LAYOUT_TOLERANCE_PIXELS
                || inner.getMaxX() > outer.getMaxX() + LAYOUT_TOLERANCE_PIXELS
                || inner.getMaxY() > outer.getMaxY() + LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(description + ": " + inner + " выходит за " + outer);
        }
    }

    private static void assertNoOverlap(Bounds first, Bounds second, String description) {
        double overlapX = Math.min(first.getMaxX(), second.getMaxX()) - Math.max(first.getMinX(), second.getMinX());
        double overlapY = Math.min(first.getMaxY(), second.getMaxY()) - Math.max(first.getMinY(), second.getMinY());
        if (overlapX > LAYOUT_TOLERANCE_PIXELS && overlapY > LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    "Перекрытие на минимальном окне: " + description + ": " + first + " и " + second
            );
        }
    }

    private static void assertNotClipped(Node node, String description) {
        if (node instanceof Region region) {
            double prefWidth = region.prefWidth(-1);
            if (node.getLayoutBounds().getWidth() + LAYOUT_TOLERANCE_PIXELS < prefWidth) {
                throw new IllegalStateException(
                        "Элемент обрезан по ширине на минимальном окне: "
                        + description
                        + ": ширина "
                        + node.getLayoutBounds().getWidth()
                        + " меньше нужной "
                        + prefWidth
                );
            }
        }
    }

    private static void assertPositionLabel(Scene scene, TarotController controller, String expectedText, int slotIndex)
            throws Exception {
        List<Label> labels = positionLabels(scene);
        Label foundLabel = null;
        for (Label label : labels) {
            if (label.isMouseTransparent()
                    && !label.isFocusTraversable()
                    && !label.isPickOnBounds()
                    && expectedText.equals(label.getText())) {
                foundLabel = label;
                break;
            }
        }
        if (foundLabel == null) {
            throw new IllegalStateException("Не найдена парящая подпись позиции: " + expectedText);
        }
        final Label positionLabel = foundLabel;
        FxDriver.waitUntil(
                "видимая парящая подпись позиции " + expectedText,
                () -> FxDriver.onFxThread(() -> positionLabel.isVisible()
                && positionLabel.getOpacity() >= LABEL_VISIBLE_OPACITY
                && positionLabel.getWidth() > LAYOUT_TOLERANCE_PIXELS
                && positionLabel.getHeight() > LAYOUT_TOLERANCE_PIXELS),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        double labelCenterX = FxDriver.onFxThread(() -> positionLabel.getLayoutX()
                + positionLabel.prefWidth(-1) * 0.5);
        int closestSlot = -1;
        double closestDistance = Double.MAX_VALUE;
        int slotCount = FxDriver.onFxThread(() -> controller.tarot.slotCount());
        for (int candidateIndex = 0; candidateIndex < slotCount; candidateIndex++) {
            int candidateSlotIndex = candidateIndex;
            Point2D candidateCenter = FxDriver.onFxThread(() -> controller.tarot.slotCenter(candidateSlotIndex));
            double distance = Math.abs(candidateCenter.getX() - labelCenterX);
            if (distance < closestDistance) {
                closestDistance = distance;
                closestSlot = candidateIndex;
            }
        }
        if (closestSlot != slotIndex || closestDistance > LABEL_OVER_SLOT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    "Подпись «"
                    + expectedText
                    + "» не над выбранным слотом "
                    + slotIndex
                    + ": ближайший слот "
                    + closestSlot
                    + ", расстояние "
                    + closestDistance
            );
        }
    }

    private static List<Label> positionLabels(Scene scene) throws Exception {
        return FxDriver.onFxThread(() -> positionLabelsInFx(scene));
    }

    private static List<Label> positionLabelsInFx(Scene scene) {
        List<Label> labels = new ArrayList<>();
        for (Node node : scene.getRoot().lookupAll(".position-label")) {
            if (node instanceof Label label) {
                labels.add(label);
            }
        }
        return labels;
    }

    private static void assertGlobalCursorPolicy(Scene scene, TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            assertDefaultMagicCursorValueInFx(scene.getCursor(), "курсор сцены по умолчанию");
            assertDefaultMagicCursorValueInFx(scene.getRoot().getCursor(), "курсор корня сцены по умолчанию");
            assertDefaultMagicCursorValueInFx(FxDriver.canvasNodeInFx(scene).getCursor(), "курсор Canvas в покое");
            List<Button> buttons = List.of(
                    controller.fullDeckOneButton,
                    controller.majorArcanaOneButton,
                    controller.fullDeckThreeButton,
                    controller.majorArcanaThreeButton,
                    controller.resetDeckButton
            );
            for (Button button : buttons) {
                assertInteractiveCursorValueInFx(button.getCursor(), "курсор кнопки #" + button.getId());
            }
            assertInteractiveCursorValueInFx(controller.settingsMenu.getCursor(), "курсор кнопки меню");
            assertAppMenuCursorsInFx(controller, "меню приложения");
            assertInteractiveCursorValueInFx(
                    sliderInFx(controller, MUSIC_VOLUME_SLIDER_ID).getCursor(),
                    "курсор ползунка громкости музыки"
            );
            assertInteractiveCursorValueInFx(
                    sliderInFx(controller, SFX_VOLUME_SLIDER_ID).getCursor(),
                    "курсор ползунка громкости эффектов"
            );
            assertInteractiveCursorValueInFx(
                    settingsCheckBoxInFx(controller, MUTE_ITEM_ID).getCursor(),
                    "курсор mute в окне настроек"
            );
            assertInteractiveCursorValueInFx(
                    settingsButtonInFx(controller, SETTINGS_EXIT_BUTTON_ID).getCursor(),
                    "курсор кнопки Выход в окне настроек"
            );
            assertTextCursorValueInFx(controller.questionField.getCursor(), "курсор выделения поля вопроса");
            assertReadOnlyTextAreaPolicyInFx(controller.chat, "read-only область чата");
            assertReadOnlyTextAreaPolicyInFx(controller.card, "read-only область карт");
            assertReadOnlyTextAreaPolicyInFx(controller.prediction, "read-only область предсказания");
            assertDistinctDefaultAndInteractiveCursorsInFx("глобальные курсоры приложения");
            assertDistinctTextCursorInFx("глобальные курсоры приложения");
            return null;
        });
    }

    private static void assertDefaultMagicCursor(Node canvasNode, String description) throws Exception {
        Cursor cursor = FxDriver.onFxThread(canvasNode::getCursor);
        assertDefaultMagicCursorValueInFx(cursor, description);
    }

    private static void assertInteractiveCursor(Node canvasNode, String description) throws Exception {
        Cursor cursor = FxDriver.onFxThread(canvasNode::getCursor);
        assertInteractiveCursorValueInFx(cursor, description);
    }

    private static void assertDefaultMagicCursorValueInFx(Cursor cursor, String description) {
        Cursor expectedCursor = AppCursors.defaultCursor();
        if (!Objects.equals(expectedCursor, cursor)) {
            throw new IllegalStateException(
                    "Неожиданный курсор: " + description + ": ожидался " + expectedCursor + ", получен " + cursor
            );
        }
        if (cursor instanceof ImageCursor imageCursor) {
            assertMagicCursorImageInFx(imageCursor, description);
        } else if (!Cursor.DEFAULT.equals(cursor)) {
            throw new IllegalStateException(
                    "Курсор по умолчанию должен быть магическим ImageCursor или fallback-стрелкой: "
                    + description
                    + ", получен "
                    + cursor
            );
        }
    }

    private static void assertInteractiveCursorValueInFx(Cursor cursor, String description) {
        Cursor expectedCursor = AppCursors.interactiveCursor();
        if (!Objects.equals(expectedCursor, cursor)) {
            throw new IllegalStateException(
                    "Неожиданный курсор: " + description + ": ожидался " + expectedCursor + ", получен " + cursor
            );
        }
        if (cursor instanceof ImageCursor imageCursor) {
            assertMagicCursorImageInFx(imageCursor, description);
        } else if (!Cursor.HAND.equals(cursor)) {
            throw new IllegalStateException(
                    "Интерактивный курсор должен быть магическим ImageCursor или fallback-рукой: " + description + ", получен " + cursor
            );
        }
    }

    private static void assertTextCursorValueInFx(Cursor cursor, String description) {
        Cursor expectedCursor = AppCursors.textCursor();
        if (!Objects.equals(expectedCursor, cursor)) {
            throw new IllegalStateException(
                    "Неожиданный курсор: " + description + ": ожидался " + expectedCursor + ", получен " + cursor
            );
        }
        if (cursor instanceof ImageCursor imageCursor) {
            assertMagicCursorImageInFx(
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
        assertDefaultMagicCursorValueInFx(textArea.getCursor(), description + ": курсор");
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

    private static void assertMagicCursorImageInFx(ImageCursor imageCursor, String description) {
        assertMagicCursorImageInFx(imageCursor, description, AppCursors.HOTSPOT_X_PIXELS, AppCursors.HOTSPOT_Y_PIXELS);
    }

    private static void assertMagicCursorImageInFx(
            ImageCursor imageCursor,
            String description,
            double expectedHotspotX,
            double expectedHotspotY
    ) {
        Image cursorImage = imageCursor.getImage();
        if (cursorImage == null || cursorImage.isError()) {
            throw new IllegalStateException("Изображение магического курсора недоступно: " + description);
        }
        if (Math.abs(imageCursor.getHotspotX() - expectedHotspotX) > 0.001
                || Math.abs(imageCursor.getHotspotY() - expectedHotspotY) > 0.001) {
            throw new IllegalStateException(
                    "Неверный hotspot магического курсора: "
                    + imageCursor.getHotspotX()
                    + ", "
                    + imageCursor.getHotspotY()
                    + ": "
                    + description
            );
        }
        if (Math.abs(cursorImage.getWidth() - AppCursors.IMAGE_SIZE_PIXELS) > 0.5
                || Math.abs(cursorImage.getHeight() - AppCursors.IMAGE_SIZE_PIXELS) > 0.5) {
            throw new IllegalStateException(
                    "Неверный размер изображения магического курсора: "
                    + cursorImage.getWidth()
                    + "x"
                    + cursorImage.getHeight()
                    + ": "
                    + description
            );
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

    private static void assertAppMenuCursorsInFx(TarotController controller, String description) {
        assertInteractiveCursorValueInFx(controller.settingsMenu.getCursor(), description + ": кнопка меню");
        List<Node> menuItemNodes = new ArrayList<>(controller.appMenu().panel().lookupAll(".app-menu-item"));
        if (menuItemNodes.isEmpty()) {
            throw new IllegalStateException(description + ": не найдены пункты меню .app-menu-item");
        }
        for (Node menuItemNode : menuItemNodes) {
            assertInteractiveCursorValueInFx(menuItemNode.getCursor(), description + ": пункт меню");
        }
    }

    private static void assertQuestionFieldKeepsFocus(Scene scene, TarotController controller) throws Exception {
        boolean hasFocus = FxDriver.onFxThread(() -> scene.getFocusOwner() == controller.questionField
                || controller.questionField.isFocused());
        if (!hasFocus) {
            throw new IllegalStateException("Пустой вопрос не вернул фокус в поле вопроса");
        }
    }

    private static Label deckCounterLabelInFx(Scene scene, String description) {
        Node counterNode = scene.lookup("#deckCounter");
        if (!(counterNode instanceof Label counterLabel)) {
            throw new IllegalStateException("Не найден счётчик активной колоды #deckCounter: " + description);
        }
        return counterLabel;
    }

    private static void assertDeckCounter(Scene scene, String expectedText, String description) throws Exception {
        Label counterLabel = FxDriver.onFxThread(() -> deckCounterLabelInFx(scene, description));
        boolean isCounterVisible =
                FxDriver.onFxThread(() -> counterLabel.isVisible() && !counterLabel.getText().isBlank());
        if (!isCounterVisible) {
            throw new IllegalStateException("Счётчик активной колоды не виден: " + description);
        }
        UiSmokeAssert.assertEquals(expectedText, FxDriver.onFxThread(counterLabel::getText), description);
    }

    private static void assertPredictionRemainsScrollable(TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            Node scrollPaneNode = controller.prediction.lookup(".scroll-pane");
            if (!(scrollPaneNode instanceof ScrollPane scrollPane)
                    || scrollPane.getVbarPolicy() == ScrollBarPolicy.NEVER) {
                throw new IllegalStateException("Область предсказания перестала быть прокручиваемой");
            }
            return null;
        });
    }

    private static void assertCardTextFitsWithoutVerticalScrollBar(TarotController controller, String description)
            throws Exception {
        FxDriver.onFxThread(() -> {
            TextArea card = controller.card;
            assertNoVisibleVerticalScrollBar(card, description);
            assertCardContentFitsViewport(card, description);
            if (card.getScrollTop() != 0.0) {
                throw new IllegalStateException("Область карт прокручена вниз: " + description);
            }
            return null;
        });
    }

    private static void assertNoVisibleVerticalScrollBar(TextArea card, String description) {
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
    }

    private static void assertCardContentFitsViewport(TextArea card, String description) {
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
    }

    private static Button findButton(Scene scene, String selector) {
        Node node = scene.lookup(selector);
        if (!(node instanceof Button button)) {
            throw new IllegalStateException("Не найдена кнопка: " + selector);
        }
        return button;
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
        UiSmokeAssert.assertEquals(
                expectedMessages.fullDeckOneLabel(),
                buttonText(scene, FULL_DECK_ONE_BUTTON_SELECTOR),
                description
        );
        UiSmokeAssert.assertEquals(
                expectedMessages.majorArcanaOneLabel(),
                buttonText(scene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR),
                description
        );
        UiSmokeAssert.assertEquals(
                expectedMessages.fullDeckThreeLabel(),
                buttonText(scene, FULL_DECK_THREE_BUTTON_SELECTOR),
                description
        );
        UiSmokeAssert.assertEquals(
                expectedMessages.majorArcanaThreeLabel(),
                buttonText(scene, MAJOR_ARCANA_THREE_BUTTON_SELECTOR),
                description
        );
        UiSmokeAssert.assertEquals(
                expectedMessages.resetDeckLabel(),
                buttonText(scene, RESET_DECK_BUTTON_SELECTOR),
                description
        );
        UiSmokeAssert.assertEquals(
                expectedMessages.menuButtonLabel(),
                FxDriver.onFxThread(() -> controller.settingsMenu.getText()),
                description
        );
        UiSmokeAssert.assertEquals(
                expectedQuestionPrompt,
                FxDriver.onFxThread(() -> controller.questionField.getPromptText()),
                description
        );
        FxDriver.onFxThread(() -> {
            assertAppMenuStructureInFx(controller, expectedMessages);
            assertSettingsWindowLabelsInFx(controller, expectedMessages, description);
            return null;
        });
    }

    private static Button appMenuButtonInFx(TarotController controller, String itemId) {
        Node node = controller.appMenu().panel().lookup("#" + itemId);
        if (!(node instanceof Button button)) {
            throw new IllegalStateException("Не найден пункт меню приложения: #" + itemId);
        }
        return button;
    }

    private static Node settingsNodeInFx(TarotController controller, String nodeId) {
        SettingsWindow settingsWindow = controller.settingsWindow();
        Node node = settingsWindow.findNodeById(nodeId);
        if (node != null) {
            return node;
        }
        for (SettingsTab tab : SettingsTab.values()) {
            Node content = settingsWindow.tabContent(tab);
            if (content != null) {
                node = content.lookup("#" + nodeId);
                if (node != null) {
                    return node;
                }
            }
        }
        throw new IllegalStateException("Не найден элемент окна настроек: #" + nodeId);
    }

    private static Button historyButtonInFx(TarotController controller, String buttonId) {
        Node node = controller.historyWindow().findNodeById(buttonId);
        if (!(node instanceof Button button)) {
            throw new IllegalStateException("Не найдена кнопка окна истории: #" + buttonId);
        }
        return button;
    }

    private static Button settingsButtonInFx(TarotController controller, String buttonId) {
        Node node = settingsNodeInFx(controller, buttonId);
        if (!(node instanceof Button button)) {
            throw new IllegalStateException("Не найдена кнопка окна настроек: #" + buttonId);
        }
        return button;
    }

    private static CheckBox settingsCheckBoxInFx(TarotController controller, String checkBoxId) {
        Node node = settingsNodeInFx(controller, checkBoxId);
        if (!(node instanceof CheckBox checkBox)) {
            throw new IllegalStateException("Не найден флажок окна настроек: #" + checkBoxId);
        }
        return checkBox;
    }

    private static RadioButton settingsRadioButtonInFx(TarotController controller, String radioButtonId) {
        Node node = settingsNodeInFx(controller, radioButtonId);
        if (!(node instanceof RadioButton radioButton)) {
            throw new IllegalStateException("Не найдена радиокнопка окна настроек: #" + radioButtonId);
        }
        return radioButton;
    }

    private static Slider sliderInFx(TarotController controller, String sliderId) {
        Node node = settingsNodeInFx(controller, sliderId);
        if (!(node instanceof Slider slider)) {
            throw new IllegalStateException("Не найден ползунок окна настроек: #" + sliderId);
        }
        return slider;
    }

    private static Label labelInFx(TarotController controller, String labelId) {
        Node node = settingsNodeInFx(controller, labelId);
        if (!(node instanceof Label label)) {
            throw new IllegalStateException("Не найдена подпись окна настроек: #" + labelId);
        }
        return label;
    }

    private static String buttonText(Scene scene, String selector) throws Exception {
        Node node = FxDriver.onFxThread(() -> scene.lookup(selector));
        if (!(node instanceof Button button)) {
            throw new IllegalStateException("Не найдена кнопка: " + selector);
        }
        return FxDriver.onFxThread(button::getText);
    }

    private static void assertSelectedLanguage(TarotController controller, InterfaceLanguage expectedLanguage)
            throws Exception {
        for (InterfaceLanguage languageOption : InterfaceLanguage.values()) {
            boolean isSelected = FxDriver.onFxThread(() -> settingsRadioButtonInFx(
                    controller,
                    LANGUAGE_ITEM_ID_PREFIX + languageOption.code()
            )
                .isSelected());
            UiSmokeAssert.assertEquals(
                    languageOption == expectedLanguage,
                    isSelected,
                    "отметка активного языка " + expectedLanguage
            );
        }
    }

    private static void selectLanguage(TarotController controller, InterfaceLanguage language) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.APPLICATION);
            settingsRadioButtonInFx(controller, LANGUAGE_ITEM_ID_PREFIX + language.code()).fire();
            return null;
        });
    }

    private static void selectMusicTheme(TarotController controller, MusicTheme musicTheme) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.SOUND);
            settingsRadioButtonInFx(controller, THEME_ITEM_ID_PREFIX + musicTheme.code()).fire();
            return null;
        });
    }

    private static void setMusicVolume(TarotController controller, double volumePercent) throws Exception {
        FxDriver.onFxThread(() -> {
            sliderInFx(controller, MUSIC_VOLUME_SLIDER_ID).setValue(volumePercent);
            return null;
        });
    }

    private static void setSfxVolume(TarotController controller, double volumePercent) throws Exception {
        FxDriver.onFxThread(() -> {
            sliderInFx(controller, SFX_VOLUME_SLIDER_ID).setValue(volumePercent);
            return null;
        });
    }

    private static void toggleMute(TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.SOUND);
            settingsCheckBoxInFx(controller, MUTE_ITEM_ID).fire();
            return null;
        });
    }

    private static void openLink(TarotController controller, ExternalLink link) throws Exception {
        FxDriver.onFxThread(() -> {
            if (!controller.appMenu().isOpen()) {
                clickMenuTriggerInFx(controller);
            }
            appMenuButtonInFx(controller, LINK_ITEM_ID_PREFIX + link.code()).fire();
            return null;
        });
        FxDriver.waitUntil(
                "меню закрыто после перехода по ссылке",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void assertSoundControls(TarotController controller, SoundSettings expected, String description)
            throws Exception {
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    (double) expected.musicVolumePercent(),
                    sliderInFx(controller, MUSIC_VOLUME_SLIDER_ID).getValue(),
                    description + ": громкость музыки"
            );
            UiSmokeAssert.assertEquals(
                    (double) expected.sfxVolumePercent(),
                    sliderInFx(controller, SFX_VOLUME_SLIDER_ID).getValue(),
                    description + ": громкость эффектов"
            );
            UiSmokeAssert.assertEquals(
                    expected.musicVolumePercent() + "%",
                    labelInFx(controller, MUSIC_VOLUME_VALUE_ID).getText(),
                    description + ": подпись громкости музыки"
            );
            UiSmokeAssert.assertEquals(
                    expected.sfxVolumePercent() + "%",
                    labelInFx(controller, SFX_VOLUME_VALUE_ID).getText(),
                    description + ": подпись громкости эффектов"
            );
            for (MusicTheme musicTheme : MusicTheme.values()) {
                RadioButton themeItem = settingsRadioButtonInFx(controller, THEME_ITEM_ID_PREFIX + musicTheme.code());
                UiSmokeAssert.assertEquals(
                        musicTheme == expected.musicTheme(),
                        themeItem.isSelected(),
                        description + ": выбранная музыкальная тема " + musicTheme
                );
            }
            CheckBox muteItem = settingsCheckBoxInFx(controller, MUTE_ITEM_ID);
            UiSmokeAssert.assertEquals(expected.muted(), muteItem.isSelected(), description + ": mute");
            CheckBox speechItem = settingsCheckBoxInFx(controller, ORACLE_SPEECH_ITEM_ID);
            UiSmokeAssert.assertEquals(
                    expected.oracleSpeechEnabled(),
                    speechItem.isSelected(),
                    description + ": речь Оракула"
            );
            return null;
        });
    }

    private static int cardIdByName(TarotCatalog catalog, String cardName) {
        for (Card card : DeckKind.FULL.buildCards()) {
            if (catalog.cardName(card.id()).equals(cardName)) {
                return card.id();
            }
        }
        throw new IllegalStateException("Не найдена карта по названию: " + cardName);
    }

    private static int variantIndex(List<String> variants, String text, String description) {
        int index = variants.indexOf(text);
        if (index < 0) {
            throw new IllegalStateException(description + ": текст не входит в варианты: " + text);
        }
        return index;
    }

    private static int majorVariantIndex(TarotCatalog catalog, int cardId, String prediction) {
        List<MajorPredictionVariant> variants = catalog.majorPredictionVariants(cardId);
        for (int variantIndex = 0; variantIndex < variants.size(); variantIndex++) {
            MajorPredictionVariant variant = variants.get(variantIndex);
            if ((variant.energy() + "\n" + variant.action()).equals(prediction)) {
                return variantIndex;
            }
        }
        throw new IllegalStateException("Предсказание старшего аркана не входит в варианты: " + prediction);
    }

    private static String formatMajorPrediction(TarotCatalog catalog, int cardId, int variantIndex) {
        MajorPredictionVariant variant = catalog.majorPredictionVariants(cardId).get(variantIndex);
        return variant.energy() + "\n" + variant.action();
    }

    private static int questionVariantIndex(
            TarotCatalog catalog,
            Messages messages,
            String question,
            int cardId,
            String prediction
    ) {
        List<String> variants = catalog.userPredictionVariants(cardId);
        for (int variantIndex = 0; variantIndex < variants.size(); variantIndex++) {
            if (messages.questionAnswer(question, variants.get(variantIndex)).equals(prediction)) {
                return variantIndex;
            }
        }
        throw new IllegalStateException("Предсказание вопроса не входит в варианты: " + prediction);
    }
}

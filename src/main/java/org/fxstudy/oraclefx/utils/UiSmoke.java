package org.fxstudy.oraclefx.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.fxml.FXMLLoader;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Orientation;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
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
import javafx.scene.input.PickResult;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import org.fxstudy.oraclefx.controller.SettingsTab;
import org.fxstudy.oraclefx.controller.SettingsWindow;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.controller.TarotControllerDependencies;
import org.fxstudy.oraclefx.launcher.TarotApplication;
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
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettings;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.TarotView;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.KeySymbol;
import org.fxstudy.oraclefx.ui.internal.SlotRevealState;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.ui.internal.magic.MagicButtonLayout;
import org.fxstudy.oraclefx.ui.internal.magic.MagicButtonOverlay;

/**
 * Прогоняет основные интерактивные сценарии интерфейса и сохраняет контрольные кадры.
 */
public final class UiSmoke {
    private static final int SCENE_WIDTH = 1400;
    private static final int SCENE_HEIGHT = 800;
    private static final long RANDOM_SEED = 42L;
    private static final long TYPING_FRAME_MILLIS = 8L;
    private static final String QUESTION = "Будет ли успех?";
    private static final String EMPTY_QUESTION_INPUT = "      ";
    private static final int EMPTY_QUESTION_SETTLE_DELAY_MS = 180;
    private static final System.Logger LOGGER = System.getLogger(UiSmoke.class.getName());
    private static final AtomicReference<Throwable> UNCAUGHT_ERROR = new AtomicReference<>();
    private static final int PIXEL_SAMPLE_STEP = 4;
    private static final int MIN_DISTINCT_PIXEL_COUNT = 200;
    private static final int MIN_CHANGED_PIXEL_COUNT = 20;
    private static final long STARTUP_TIMEOUT_MS = 15_000L;
    private static final long SCENARIO_TIMEOUT_MS = 60_000L;
    private static final long POLL_INTERVAL_MS = 25L;
    private static final long TEXT_STABLE_DURATION_MS = 250L;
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
    private static final List<Integer> MAIN_MAGIC_SLOTS = List.of(0, 1, 2, 3, 4, 5);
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
    private static final int APP_MENU_ENTRY_COUNT = 6;
    private static final TarotCatalog RUSSIAN_CATALOG = TarotCatalog.standard(InterfaceLanguage.RU);
    private static final TarotCatalog ENGLISH_CATALOG = TarotCatalog.standard(InterfaceLanguage.EN);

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
        SoundSettingsPreferences soundPreferences = new SoundSettingsPreferences(isolatedPreferencesNode);
        KeyBindingsPreferences keyBindingsPreferences = new KeyBindingsPreferences(isolatedPreferencesNode);
        GraphicsSettingsPreferences graphicsPreferences = new GraphicsSettingsPreferences(isolatedPreferencesNode);
        LinkOpenerRecorder linkOpenerRecorder = new LinkOpenerRecorder();
        RecordingSoundEffects soundEffects = new RecordingSoundEffects();
        RecordingMusicEngine musicEngine = new RecordingMusicEngine();
        AtomicInteger exitRequests = new AtomicInteger();
        startFxRuntime(
                sceneReference,
                controllerReference,
                languagePreferences,
                soundPreferences,
                keyBindingsPreferences,
                graphicsPreferences,
                linkOpenerRecorder,
                soundEffects,
                musicEngine,
                exitRequests,
                failure,
                startupCompleted
        );
        startupCompleted.await();
        Exception scenarioFailure = collectScenarioFailure(
                outputDirectory,
                sceneReference,
                controllerReference,
                languagePreferences,
                soundPreferences,
                keyBindingsPreferences,
                graphicsPreferences,
                linkOpenerRecorder,
                soundEffects,
                exitRequests,
                failure,
                isolatedPreferencesNode
        );
        if (scenarioFailure == null) {
            try {
                assertSoundEventsRecorded(soundEffects);
                assertMusicEventsRecorded(musicEngine);
            } catch (Exception exception) {
                scenarioFailure = exception;
            }
        }
        Platform.exit();
        if (scenarioFailure != null) {
            LOGGER.log(System.Logger.Level.ERROR, "UI smoke failed", scenarioFailure);
            throw new IllegalStateException("UI smoke failed", scenarioFailure);
        }
        System.exit(0);
    }

    private static void startFxRuntime(
            AtomicReference<Scene> sceneReference,
            AtomicReference<TarotController> controllerReference,
            InterfaceLanguagePreferences languagePreferences,
            SoundSettingsPreferences soundPreferences,
            KeyBindingsPreferences keyBindingsPreferences,
            GraphicsSettingsPreferences graphicsPreferences,
            LinkOpenerRecorder linkOpenerRecorder,
            RecordingSoundEffects soundEffects,
            RecordingMusicEngine musicEngine,
            AtomicInteger exitRequests,
            AtomicReference<Exception> failure,
            CountDownLatch startupCompleted
    ) {
        Platform.startup(() -> {
            Thread
                .currentThread()
                .setUncaughtExceptionHandler((thread, uncaughtError) -> UNCAUGHT_ERROR.compareAndSet(
                        null,
                        uncaughtError
                ));
            try {
                FXMLLoader loader = new FXMLLoader(UiSmoke.class.getResource(ResourcePaths.FXML_VIEW));
                loader.setControllerFactory(controllerType -> {
                    if (controllerType == TarotController.class) {
                        TarotService tarotService = new TarotService(new Random(RANDOM_SEED));
                        TarotControllerDependencies dependencies = new TarotControllerDependencies(languagePreferences, soundPreferences, keyBindingsPreferences, graphicsPreferences, tarotService, deterministicOracleService(), TYPING_FRAME_MILLIS, linkOpenerRecorder, linkOpenerRecorder, soundEffects, musicEngine, () -> exitRequests.incrementAndGet());
                        return new TarotController(dependencies);
                    }
                    throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
                });
                Parent root = loader.load();
                TarotController controller = loader.getController();
                Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
                scene.getStylesheets().add(UiSmoke.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
                scene.getStylesheets().add(UiSmoke.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
                AppCursors.applyDefaultCursor(scene);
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
    }

    private static Exception collectScenarioFailure(
            Path outputDirectory,
            AtomicReference<Scene> sceneReference,
            AtomicReference<TarotController> controllerReference,
            InterfaceLanguagePreferences languagePreferences,
            SoundSettingsPreferences soundPreferences,
            KeyBindingsPreferences keyBindingsPreferences,
            GraphicsSettingsPreferences graphicsPreferences,
            LinkOpenerRecorder linkOpenerRecorder,
            RecordingSoundEffects soundEffects,
            AtomicInteger exitRequests,
            AtomicReference<Exception> failure,
            Preferences isolatedPreferencesNode
    ) throws Exception {
        Exception scenarioFailure = null;
        try {
            if (failure.get() != null) {
                throw new IllegalStateException("Не удалось открыть сцену", failure.get());
            }
            try {
                runScenario(
                        outputDirectory,
                        sceneReference.get(),
                        controllerReference.get(),
                        languagePreferences,
                        soundPreferences,
                        keyBindingsPreferences,
                        graphicsPreferences,
                        linkOpenerRecorder,
                        soundEffects,
                        exitRequests
                );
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
        return scenarioFailure;
    }

    private static void runScenario(
            Path outputDirectory,
            Scene scene,
            TarotController controller,
            InterfaceLanguagePreferences isolatedLanguagePreferences,
            SoundSettingsPreferences isolatedSoundPreferences,
            KeyBindingsPreferences isolatedKeyBindingsPreferences,
            GraphicsSettingsPreferences isolatedGraphicsPreferences,
            LinkOpenerRecorder linkOpenerRecorder,
            RecordingSoundEffects soundEffects,
            AtomicInteger exitRequests
    ) throws Exception {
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

        waitUntil(
                "приветствие в chat",
                () -> oracleText.welcome().contains(onFxThread(() -> controller.chat.getText())),
                STARTUP_TIMEOUT_MS
        );
        int welcomeLength = onFxThread(() -> controller.chat.getText().length());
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
        assertEquals(
                realMusicVolumeBefore,
                realPreferences.get(SoundSettingsPreferences.MUSIC_VOLUME_KEY, null),
                "реальная громкость музыки не изменена"
        );
        assertEquals(
                realSfxVolumeBefore,
                realPreferences.get(SoundSettingsPreferences.SFX_VOLUME_KEY, null),
                "реальная громкость эффектов не изменена"
        );
        assertEquals(
                realMutedBefore,
                realPreferences.get(SoundSettingsPreferences.MUTED_KEY, null),
                "реальный mute не изменён"
        );
        assertEquals(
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
        assertEquals(
                realKeyBindingsBefore,
                preferenceValues(realPreferences, realKeyBindingPreferenceKeys),
                "реальные настройки клавиш не изменены"
        );

        runGraphicsParticlesFlow(scene, controller, russian, english, isolatedGraphicsPreferences, outputDirectory);
        assertEquals(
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
        double oneCardHeight = onFxThread(() -> controller.card.getHeight());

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
        assertEquals(1L, startEventCount, "музыкальный движок запущен один раз");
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
        assertEquals(expectedBlipCount, blipCountBeforeMarker, description);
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
        assertEquals(defaults, isolatedSoundPreferences.load(), "звуковые настройки по умолчанию");
        assertSoundControls(controller, defaults, "стартовые настройки звука");
        assertEquals(
                controller.settingsMenu,
                onFxThread(() -> scene.lookup(".settings-menu")),
                "кнопка меню в верхней панели"
        );
        assertEquals(null, onFxThread(() -> scene.lookup(".language-menu")), "старое меню языка отсутствует");
        onFxThread(() -> {
            assertAppMenuStructureInFx(controller, russian);
            return null;
        });
        openAppMenu(controller);
        onFxThread(() -> {
            Node menuPanel = controller.appMenu().panel();
            assertEquals(scene.getRoot(), menuPanel.getParent(), "панель меню находится в главной сцене");
            assertEquals(true, menuPanel.isVisible(), "панель меню видима после открытия");
            assertNoShowingPopupWindowInFx("открытое меню приложения");
            return null;
        });
        Node settingsMenuItem = onFxThread(() -> appMenuButtonInFx(controller, MENU_SETTINGS_ITEM_ID));
        Node exitMenuItem = onFxThread(() -> appMenuButtonInFx(controller, MENU_EXIT_ITEM_ID));
        waitForFocus(scene, settingsMenuItem, "фокус на первом пункте открытого меню");
        fireSceneKey(scene, KeyCode.DOWN, false);
        waitForFocus(scene, exitMenuItem, "стрелка вниз перевела фокус на пункт Выход");
        fireSceneKey(scene, KeyCode.UP, false);
        waitForFocus(scene, settingsMenuItem, "стрелка вверх вернула фокус на пункт Настройки");
        fireSceneKey(scene, KeyCode.TAB, false);
        waitForFocus(scene, exitMenuItem, "TAB перевёл фокус на пункт Выход");
        fireSceneKey(scene, KeyCode.TAB, true);
        waitForFocus(scene, settingsMenuItem, "SHIFT+TAB вернул фокус на пункт Настройки");
        fireSceneKey(scene, KeyCode.ESCAPE, false);
        waitUntil("меню закрыто по ESC", () -> onFxThread(() -> !controller.appMenu().isOpen()), SCENARIO_TIMEOUT_MS);
        waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после ESC");
        fireSceneKey(scene, KeyCode.ENTER, false);
        waitUntil(
                "меню открыто клавишей подтверждения",
                () -> onFxThread(() -> controller.appMenu().isOpen()),
                SCENARIO_TIMEOUT_MS
        );
        waitForFocus(scene, settingsMenuItem, "фокус на первом пункте меню после открытия с клавиатуры");
        fireSceneKey(scene, KeyCode.DOWN, false);
        waitForFocus(scene, exitMenuItem, "стрелка вниз в меню работает и после открытия с клавиатуры");
        fireSceneKey(scene, KeyCode.UP, false);
        waitForFocus(scene, settingsMenuItem, "стрелка вверх вернула фокус на первый пункт меню");
        onFxThread(() -> {
            ScrollPane scrollPane = controller.appMenu().scrollPane();
            scrollPane.setMaxHeight(80.0);
            scrollPane.setPrefViewportHeight(80.0);
            scrollPane.setVvalue(0.0);
            return null;
        });
        forceLayout(scene);
        waitUntil("меню стало прокручиваемым для проверки Page Down", () -> onFxThread(() -> {
            ScrollPane scrollPane = controller.appMenu().scrollPane();
            return scrollPane.getViewportBounds().getHeight() > 0.0
                    && controller.appMenu().content().getBoundsInLocal().getHeight() > scrollPane
                        .getViewportBounds()
                        .getHeight()
                    + 5.0;
        }), SCENARIO_TIMEOUT_MS);
        fireSceneKey(scene, KeyCode.PAGE_DOWN, false);
        Thread.sleep(60);
        double middleScroll = onFxThread(() -> controller.appMenu().scrollPane().getVvalue());
        waitUntil(
                "меню плавно прокрутилось вниз по Page Down",
                () -> onFxThread(() -> controller.appMenu().scrollPane().getVvalue() > 0.35),
                SCENARIO_TIMEOUT_MS
        );
        Thread.sleep(160);
        double bottomScroll = onFxThread(() -> controller.appMenu().scrollPane().getVvalue());
        if (middleScroll <= 0.0 || middleScroll >= bottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Down прокрутил меню не плавно: middle=" + middleScroll + ", end=" + bottomScroll
            );
        }
        fireSceneKey(scene, KeyCode.PAGE_UP, false);
        Thread.sleep(60);
        double middleScrollUp = onFxThread(() -> controller.appMenu().scrollPane().getVvalue());
        waitUntil(
                "меню плавно прокрутилось вверх по Page Up",
                () -> onFxThread(() -> controller.appMenu().scrollPane().getVvalue() < 0.05),
                SCENARIO_TIMEOUT_MS
        );
        if (middleScrollUp <= 0.0 || middleScrollUp >= bottomScroll - 0.001) {
            throw new IllegalStateException(
                    "Page Up прокрутил меню не плавно: middle=" + middleScrollUp + ", start=" + bottomScroll
            );
        }
        onFxThread(() -> {
            ScrollPane scrollPane = controller.appMenu().scrollPane();
            scrollPane.setMaxHeight(Region.USE_COMPUTED_SIZE);
            scrollPane.setPrefViewportHeight(Region.USE_COMPUTED_SIZE);
            return null;
        });
        forceLayout(scene);
        waitForFocus(scene, settingsMenuItem, "фокус остался на пункте меню после Page Up/Page Down");
        onFxThread(() -> {
            Event.fireEvent(
                    scene.getRoot(),
                    createMouseEvent(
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
        waitUntil(
                "меню закрыто кликом вне панели",
                () -> onFxThread(() -> !controller.appMenu().isOpen()),
                SCENARIO_TIMEOUT_MS
        );
        waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после клика вне панели");
        openAppMenu(controller);
        waitForFocus(scene, settingsMenuItem, "фокус на пункте Настройки перед ENTER");
        fireSceneKey(scene, KeyCode.ENTER, false);
        waitUntil(
                "окно настроек открыто по ENTER из меню",
                () -> onFxThread(() -> controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
        );
        waitUntil(
                "меню закрыто после выбора пункта Настройки",
                () -> onFxThread(() -> !controller.appMenu().isOpen()),
                SCENARIO_TIMEOUT_MS
        );
        onFxThread(() -> {
            assertSettingsWindowShellInFx(controller, russian);
            return null;
        });

        selectMusicTheme(controller, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        SoundSettings chamberDefaults = new SoundSettings(35, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        assertEquals(chamberDefaults, isolatedSoundPreferences.load(), "выбранная музыкальная тема сохранена");
        assertSoundControls(controller, chamberDefaults, "смена музыкальной темы");

        setMusicVolume(controller, 72);
        SoundSettings musicChanged = new SoundSettings(72, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        assertEquals(musicChanged, isolatedSoundPreferences.load(), "громкость музыки сохранена");
        assertSoundControls(controller, musicChanged, "изменение громкости музыки");

        setSfxVolume(controller, 48);
        SoundSettings selected = new SoundSettings(72, 48, false, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        assertEquals(selected, isolatedSoundPreferences.load(), "громкость эффектов сохранена");
        assertSoundControls(controller, selected, "изменение громкости эффектов");

        toggleMute(controller);
        SoundSettings muted = new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        assertEquals(muted, isolatedSoundPreferences.load(), "mute сохранён");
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
        assertEquals(InterfaceLanguage.EN, isolatedLanguagePreferences.load(), "английский сохранён из окна настроек");
        assertEquals(muted, isolatedSoundPreferences.load(), "смена языка не изменила настройки звука");
        assertSoundControls(controller, muted, "настройки звука после переключения на английский");
        assertEquals(
                true,
                onFxThread(() -> controller.settingsWindow().isShowing()),
                "окно настроек осталось открытым после смены языка"
        );
        assertEquals(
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
        assertEquals(InterfaceLanguage.RU, isolatedLanguagePreferences.load(), "русский сохранён из окна настроек");
        assertEquals(muted, isolatedSoundPreferences.load(), "возврат языка не изменил настройки звука");
        assertSoundControls(controller, muted, "настройки звука после возврата русского");

        int exitsBeforeSettingsButton = exitRequests.get();
        onFxThread(() -> {
            settingsButtonInFx(controller, SETTINGS_EXIT_BUTTON_ID).fire();
            return null;
        });
        assertEquals(
                exitsBeforeSettingsButton + 1,
                exitRequests.get(),
                "кнопка Выход в окне настроек вызывает действие завершения"
        );
        waitUntil(
                "окно настроек закрыто после выхода",
                () -> onFxThread(() -> !controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
        );

        openSettingsWindowViaMenu(controller);
        int exitsBeforeCloseButton = exitRequests.get();
        onFxThread(() -> {
            settingsButtonInFx(controller, SETTINGS_CLOSE_BUTTON_ID).fire();
            return null;
        });
        waitUntil(
                "окно настроек закрыто внутренней кнопкой закрытия",
                () -> onFxThread(() -> !controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
        );
        assertEquals(
                exitsBeforeCloseButton,
                exitRequests.get(),
                "внутренняя кнопка закрытия окна настроек не завершает приложение"
        );

        openSettingsWindowViaMenu(controller);
        onFxThread(() -> {
            Event.fireEvent(
                    controller.settingsWindow().scene().getRoot(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false)
            );
            return null;
        });
        waitUntil(
                "окно настроек закрыто по ESC",
                () -> onFxThread(() -> !controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
        );

        openLink(controller, ExternalLink.GITHUB);
        openLink(controller, ExternalLink.TELEGRAM);
        openLink(controller, ExternalLink.EMAIL);
        assertEquals(
                List.of(ExternalLink.GITHUB.url(), ExternalLink.TELEGRAM.url(), ExternalLink.EMAIL.url()),
                linkOpenerRecorder.openedLocations(),
                "opener получил точные URL ссылок"
        );
        assertEquals(List.of(), linkOpenerRecorder.fallbackLocations(), "успешные ссылки не уходят в fallback");

        linkOpenerRecorder.setShouldFail(true);
        openLink(controller, ExternalLink.TELEGRAM);
        assertEquals(
                List.of(
                        ExternalLink.GITHUB.url(),
                        ExternalLink.TELEGRAM.url(),
                        ExternalLink.EMAIL.url(),
                        ExternalLink.TELEGRAM.url()
                ),
                linkOpenerRecorder.openedLocations(),
                "сбой opener получил точный URL"
        );
        assertEquals(
                List.of(ExternalLink.TELEGRAM.url()),
                linkOpenerRecorder.fallbackLocations(),
                "сбой opener передал точный URL в fallback"
        );
        linkOpenerRecorder.setShouldFail(false);

        openAppMenu(controller);
        int exitsBeforeMenuExit = exitRequests.get();
        onFxThread(() -> {
            appMenuButtonInFx(controller, MENU_EXIT_ITEM_ID).fire();
            return null;
        });
        assertEquals(exitsBeforeMenuExit + 1, exitRequests.get(), "пункт Выход меню вызывает действие завершения");
        waitUntil(
                "меню закрыто после выхода",
                () -> onFxThread(() -> !controller.appMenu().isOpen()),
                SCENARIO_TIMEOUT_MS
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
        onFxThread(() -> {
            controller.addKeyBindingsListener(keyBindingsListener);
            return null;
        });
        assertEquals(
                defaults,
                isolatedKeyBindingsPreferences.load(),
                "раскладка клавиш по умолчанию в изолированном хранилище"
        );
        openSettingsWindowViaMenu(controller);
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.CONTROLS);
            settingsWindow.scene().getRoot().applyCss();
            settingsWindow.scene().getRoot().layout();
            assertKeyBindingsControlsInFx(controller, russian, defaults, "вкладка Управление по умолчанию");
            return null;
        });

        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        onFxThread(() -> {
            assertEquals(true, controller.settingsWindow().isShowing(), "окно настроек остаётся открытым при захвате");
            assertEquals(
                    russian.keyBindingCapturePrompt(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_1).getText(),
                    "кнопка захватываемого действия показывает подсказку"
            );
            Label captureStatus = labelInFx(controller, SettingsWindow.CONTROLS_CAPTURE_STATUS_ID);
            assertEquals(true, captureStatus.isVisible(), "статус захвата видим");
            assertEquals(russian.keyBindingCapturePrompt(), captureStatus.getText(), "статус захвата");
            assertEquals(defaults, controller.keyBindings(), "захват ещё не изменил раскладку");
            return null;
        });
        pressSettingsKey(controller, KeyCode.SHIFT);
        pressSettingsKey(controller, KeyCode.UNDEFINED);
        onFxThread(() -> {
            assertEquals(
                    russian.keyBindingCapturePrompt(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_1).getText(),
                    "модификатор и UNDEFINED игнорируются при захвате"
            );
            assertEquals(defaults, controller.keyBindings(), "игнорируемые клавиши не меняют раскладку");
            return null;
        });
        pressSettingsKey(controller, KeyCode.ESCAPE);
        onFxThread(() -> {
            assertEquals(true, controller.settingsWindow().isShowing(), "ESC отменяет захват, не закрывая окно");
            assertKeyBindingsControlsInFx(controller, russian, defaults, "отмена захвата по ESC");
            assertEquals(defaults, controller.keyBindings(), "отмена захвата сохранила раскладку");
            return null;
        });
        assertEquals(defaults, isolatedKeyBindingsPreferences.load(), "отмена захвата ничего не записала");
        assertEquals(0, keyBindingChanges.get(), "отмена захвата не уведомляет слушателей раскладки");

        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        pressSettingsKey(controller, KeyCode.Q);
        KeyBindings slotOneRebound = defaults.withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        assertEquals(slotOneRebound, isolatedKeyBindingsPreferences.load(), "свободная клавиша сохранена");
        assertEquals(1, keyBindingChanges.get(), "назначение клавиши уведомило слушателя");
        onFxThread(() -> {
            assertKeyBindingsControlsInFx(controller, russian, slotOneRebound, "назначение свободной клавиши");
            assertEquals(slotOneRebound, controller.keyBindings(), "свободная клавиша применена сразу");
            return null;
        });

        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_2);
        pressSettingsKey(controller, KeyCode.TAB);
        onFxThread(() -> {
            assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.TAB,
                    KeyBindingAction.FOCUS_TRAVERSAL,
                    "конфликт с переходом фокуса"
            );
            assertEquals(true, controller.settingsWindow().isShowing(), "окно настроек открыто при конфликте");
            assertEquals(slotOneRebound, controller.keyBindings(), "конфликт не изменил раскладку");
            return null;
        });
        pressSettingsKey(controller, KeyCode.ESCAPE);
        onFxThread(() -> {
            assertEquals(true, controller.settingsWindow().isShowing(), "ESC отменяет конфликт, не закрывая окно");
            assertKeyBindingsControlsInFx(controller, russian, slotOneRebound, "ESC отменил конфликт");
            assertEquals(slotOneRebound, controller.keyBindings(), "отмена конфликта сохранила раскладку");
            return null;
        });

        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_2);
        pressSettingsKey(controller, KeyCode.TAB);
        onFxThread(() -> {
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
        onFxThread(() -> {
            assertKeyBindingsControlsInFx(controller, russian, slotOneRebound, "кнопка Отмена сохранила раскладку");
            assertEquals(slotOneRebound, controller.keyBindings(), "Отмена не изменила раскладку");
            return null;
        });
        assertEquals(1, keyBindingChanges.get(), "отмена конфликта не уведомляет слушателей раскладки");

        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_2);
        pressSettingsKey(controller, KeyCode.TAB);
        onFxThread(() -> {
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
        assertEquals(replaced, isolatedKeyBindingsPreferences.load(), "замена конфликта сохранена");
        assertEquals(2, keyBindingChanges.get(), "замена конфликта уведомила слушателя");
        onFxThread(() -> {
            assertKeyBindingsControlsInFx(controller, russian, replaced, "замена конфликта");
            assertEquals(replaced, controller.keyBindings(), "замена конфликта применена сразу");
            assertEquals(
                    russian.keyBindingUnassigned(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.FOCUS_TRAVERSAL).getText(),
                    "конфликтующее действие осталось без клавиши"
            );
            return null;
        });

        selectLanguage(controller, InterfaceLanguage.EN);
        onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            assertKeyBindingsControlsInFx(controller, english, replaced, "английская вкладка Управление");
            assertEquals(
                    english.keyBindingUnassigned(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.FOCUS_TRAVERSAL).getText(),
                    "английская подпись Не назначено"
            );
            return null;
        });
        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        onFxThread(() -> {
            assertEquals(
                    english.keyBindingCapturePrompt(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_1).getText(),
                    "английская подсказка захвата"
            );
            return null;
        });
        pressSettingsKey(controller, KeyCode.ESCAPE);
        onFxThread(() -> {
            assertEquals(true, controller.settingsWindow().isShowing(), "ESC отменяет английский захват");
            assertKeyBindingsControlsInFx(controller, english, replaced, "английская отмена захвата");
            return null;
        });

        selectLanguage(controller, InterfaceLanguage.RU);
        onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            assertKeyBindingsControlsInFx(controller, russian, replaced, "русская вкладка Управление после смены языка");
            settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).fire();
            return null;
        });
        assertEquals(defaults, isolatedKeyBindingsPreferences.load(), "сброс раскладки по умолчанию сохранён");
        assertEquals(3, keyBindingChanges.get(), "сброс раскладки уведомил слушателя");
        onFxThread(() -> {
            assertEquals(true, controller.settingsWindow().isShowing(), "окно настроек открыто после сброса");
            assertKeyBindingsControlsInFx(controller, russian, defaults, "сброс к раскладке по умолчанию");
            assertEquals(defaults, controller.keyBindings(), "сброс применён сразу");
            controller.removeKeyBindingsListener(keyBindingsListener);
            return null;
        });
        pressSettingsKey(controller, KeyCode.ESCAPE);
        waitUntil(
                "окно настроек закрыто обычным ESC после сброса раскладки",
                () -> onFxThread(() -> !controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
        );
        assertEquals(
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
        assertEquals(
                GraphicsSettings.defaults(),
                isolatedGraphicsPreferences.load(),
                "настройки графики по умолчанию в изолированном хранилище"
        );
        onFxThread(() -> {
            assertEquals(GraphicsSettings.defaults(), controller.graphicsSettings(), "графика по умолчанию");
            assertEquals(true, controller.oracle.isParticlesEnabled(), "частицы Оракула включены по умолчанию");
            assertEquals(true, controller.tarot.isParticlesEnabled(), "частицы карт включены по умолчанию");
            return null;
        });

        openSettingsWindowViaMenu(controller);
        WritableImage[] disabledFrames = new WritableImage[2];
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.GRAPHICS);
            settingsWindow.scene().getRoot().applyCss();
            settingsWindow.scene().getRoot().layout();
            CheckBox particlesToggle = settingsCheckBoxInFx(controller, PARTICLES_TOGGLE_ID);
            assertEquals(russian.particlesLabel(), particlesToggle.getText(), "русская подпись тумблера частиц");
            assertEquals(true, particlesToggle.isSelected(), "тумблер частиц включён по умолчанию");
            disabledFrames[0] = scene.snapshot(null);
            particlesToggle.fire();
            assertEquals(false, particlesToggle.isSelected(), "тумблер частиц снят");
            disabledFrames[1] = scene.snapshot(null);
            return null;
        });
        save(disabledFrames[0], outputDirectory.resolve("15-particles-enabled.png"));
        save(disabledFrames[1], outputDirectory.resolve("15-particles-disabled.png"));
        assertHasContent(disabledFrames[0], "сцена с включёнными частицами");
        assertHasContent(disabledFrames[1], "сцена с выключенными частицами");
        assertFramesDiffer(disabledFrames[0], disabledFrames[1], "отключение частиц меняет кадр");
        assertEquals(
                GraphicsSettings.defaults().withParticlesEnabled(false),
                isolatedGraphicsPreferences.load(),
                "выключение частиц сохранено в изолированном хранилище"
        );
        onFxThread(() -> {
            assertEquals(
                    GraphicsSettings.defaults().withParticlesEnabled(false),
                    controller.graphicsSettings(),
                    "выключение частиц применено сразу"
            );
            assertEquals(false, controller.oracle.isParticlesEnabled(), "частицы Оракула выключены сразу");
            assertEquals(false, controller.tarot.isParticlesEnabled(), "искры карт выключены сразу");
            assertEquals(true, controller.settingsWindow().isShowing(), "окно настроек осталось открытым");
            return null;
        });

        selectLanguage(controller, InterfaceLanguage.EN);
        onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
            CheckBox particlesToggle = settingsCheckBoxInFx(controller, PARTICLES_TOGGLE_ID);
            assertEquals(english.particlesLabel(), particlesToggle.getText(), "английская подпись частиц");
            assertEquals(false, particlesToggle.isSelected(), "смена языка не сбросила тумблер частиц");
            return null;
        });
        selectLanguage(controller, InterfaceLanguage.RU);
        onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
            CheckBox particlesToggle = settingsCheckBoxInFx(controller, PARTICLES_TOGGLE_ID);
            assertEquals(
                    russian.particlesLabel(),
                    particlesToggle.getText(),
                    "русская подпись частиц после смены языка"
            );
            assertEquals(false, particlesToggle.isSelected(), "возврат языка не сбросил тумблер частиц");
            return null;
        });

        WritableImage[] restoredFrames = new WritableImage[2];
        onFxThread(() -> {
            CheckBox particlesToggle = settingsCheckBoxInFx(controller, PARTICLES_TOGGLE_ID);
            restoredFrames[0] = scene.snapshot(null);
            particlesToggle.fire();
            assertEquals(true, particlesToggle.isSelected(), "тумблер частиц включён повторно");
            restoredFrames[1] = scene.snapshot(null);
            return null;
        });
        save(restoredFrames[1], outputDirectory.resolve("15-particles-enabled-again.png"));
        assertFramesDiffer(restoredFrames[0], restoredFrames[1], "возврат частиц меняет кадр");
        assertEquals(
                GraphicsSettings.defaults(),
                isolatedGraphicsPreferences.load(),
                "возврат частиц сохранён в изолированном хранилище"
        );
        onFxThread(() -> {
            assertEquals(GraphicsSettings.defaults(), controller.graphicsSettings(), "частицы снова включены");
            assertEquals(true, controller.oracle.isParticlesEnabled(), "частицы Оракула вернулись");
            assertEquals(true, controller.tarot.isParticlesEnabled(), "искры карт вернулись");
            return null;
        });

        pressSettingsKey(controller, KeyCode.ESCAPE);
        waitUntil(
                "окно настроек закрыто после сценария частиц",
                () -> onFxThread(() -> !controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
        );
    }

    private static void startKeyBindingCapture(TarotController controller, KeyBindingAction action) throws Exception {
        onFxThread(() -> {
            controlsKeyButtonInFx(controller, action).fire();
            return null;
        });
    }

    private static void pressSettingsKey(TarotController controller, KeyCode keyCode) throws Exception {
        onFxThread(() -> {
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
        assertEquals(true, overlay.isVisible(), description + ": подтверждение видимо");
        assertEquals(true, overlay.isManaged(), description + ": подтверждение участвует в раскладке");
        assertEquals(
                messages.keyBindingConflictTitle(),
                labelInFx(controller, SettingsWindow.CONTROLS_CONFLICT_TITLE_ID).getText(),
                description + ": заголовок"
        );
        assertEquals(
                messages.keyBindingConflictMessage(
                        KeySymbol.symbolFor(conflictingKey),
                        messages.keyBindingActionLabel(conflictingAction)
                ),
                labelInFx(controller, SettingsWindow.CONTROLS_CONFLICT_MESSAGE_ID).getText(),
                description + ": текст"
        );
        Button replaceButton = settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_REPLACE_ID);
        Button cancelButton = settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_CANCEL_ID);
        assertEquals(true, replaceButton.isFocusTraversable(), description + ": Заменить доступна с клавиатуры");
        assertEquals(true, cancelButton.isFocusTraversable(), description + ": Отмена доступна с клавиатуры");
        assertEquals(true, replaceButton.isDefaultButton(), description + ": Заменить — кнопка по умолчанию");
        assertEquals(messages.keyBindingReplaceLabel(), replaceButton.getText(), description + ": Заменить");
        assertEquals(messages.keyBindingCancelLabel(), cancelButton.getText(), description + ": Отмена");
    }

    private static void assertKeyBindingsControlsInFx(
            TarotController controller,
            Messages messages,
            KeyBindings keyBindings,
            String description
    ) {
        for (KeyBindingAction action : KeyBindingAction.values()) {
            String actionLabelId = SettingsWindow.CONTROLS_ACTION_LABEL_ID_PREFIX + action.code();
            assertEquals(
                    messages.keyBindingActionLabel(action),
                    labelInFx(controller, actionLabelId).getText(),
                    description + ": действие " + action.code()
            );
            Button keyButton =
                    settingsButtonInFx(controller, SettingsWindow.CONTROLS_KEY_BUTTON_ID_PREFIX + action.code());
            String expectedKeyText =
                    keyBindings.keyFor(action).map(KeySymbol::symbolFor).orElse(messages.keyBindingUnassigned());
            assertEquals(expectedKeyText, keyButton.getText(), description + ": клавиша " + action.code());
            assertEquals(true, keyButton.isFocusTraversable(), description + ": фокус " + action.code());
        }
        assertEquals(
                messages.keyBindingResetDefaultsLabel(),
                settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).getText(),
                description + ": кнопка сброса по умолчанию"
        );
        Node overlay = settingsNodeInFx(controller, SettingsWindow.CONTROLS_CONFLICT_OVERLAY_ID);
        assertEquals(false, overlay.isVisible(), description + ": подтверждение конфликта скрыто");
        Node captureStatus = settingsNodeInFx(controller, SettingsWindow.CONTROLS_CAPTURE_STATUS_ID);
        assertEquals(false, captureStatus.isVisible(), description + ": статус захвата скрыт");
        assertEquals(false, captureStatus.isManaged(), description + ": статус захвата не занимает место");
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
        assertEquals(messages.menuButtonLabel(), controller.settingsMenu.getText(), "подпись кнопки меню");
        if (!controller.settingsMenu.getItems().isEmpty()) {
            throw new IllegalStateException("У MenuButton остались стандартные пункты popup-меню");
        }
        VBox menuPanel = controller.appMenu().panel();
        assertEquals(APP_MENU_PANEL_ID, menuPanel.getId(), "идентификатор панели меню");
        assertEquals(1, menuPanel.getChildrenUnmodifiable().size(), "панель меню содержит прокручиваемую область");
        if (!(menuPanel.getChildrenUnmodifiable().get(0) instanceof ScrollPane scrollPane)) {
            throw new IllegalStateException("Панель меню должна содержать ScrollPane");
        }
        assertEquals(ScrollPane.ScrollBarPolicy.NEVER, scrollPane.getHbarPolicy(), "горизонтальная полоса меню скрыта");
        assertEquals(ScrollPane.ScrollBarPolicy.NEVER, scrollPane.getVbarPolicy(), "вертикальная полоса меню скрыта");
        VBox menuContent = controller.appMenu().content();
        int entryCount = menuContent.getChildrenUnmodifiable().size();
        assertEquals(APP_MENU_ENTRY_COUNT, entryCount, "состав панели меню");
        Node settingsEntry = menuContent.getChildrenUnmodifiable().get(0);
        assertMenuItemInFx(settingsEntry, MENU_SETTINGS_ITEM_ID, messages.menuSettingsLabel(), "Настройки");
        Node exitEntry = menuContent.getChildrenUnmodifiable().get(1);
        assertMenuItemInFx(exitEntry, MENU_EXIT_ITEM_ID, messages.exitLabel(), "Выход");
        Node separatorEntry = menuContent.getChildrenUnmodifiable().get(2);
        if (!(separatorEntry instanceof Separator separator) || !MENU_SEPARATOR_ID.equals(separator.getId())) {
            throw new IllegalStateException("Третий элемент меню должен быть разделителем #" + MENU_SEPARATOR_ID);
        }
        ExternalLink[] links = ExternalLink.values();
        for (int linkIndex = 0; linkIndex < links.length; linkIndex++) {
            ExternalLink link = links[linkIndex];
            Node linkEntry = menuContent.getChildrenUnmodifiable().get(3 + linkIndex);
            assertMenuItemInFx(linkEntry, LINK_ITEM_ID_PREFIX + link.code(), messages.linkLabel(link), link.code());
        }
    }

    private static void assertMenuItemInFx(Node entry, String expectedId, String expectedText, String description) {
        if (!(entry instanceof Button button)) {
            throw new IllegalStateException("Пункт меню " + description + " должен быть кнопкой");
        }
        assertEquals(expectedId, button.getId(), "идентификатор пункта меню " + description);
        assertEquals(expectedText, button.getText(), "подпись пункта меню " + description);
    }

    private static void assertSettingsWindowShellInFx(TarotController controller, Messages messages) {
        SettingsWindow settingsWindow = controller.settingsWindow();
        forceSettingsLayoutInFx(settingsWindow);
        Stage settingsStage = settingsWindow.stage();
        assertEquals(Modality.WINDOW_MODAL, settingsStage.getModality(), "модальность окна настроек");
        assertEquals(StageStyle.TRANSPARENT, settingsStage.getStyle(), "окно настроек без системной обёртки Windows");
        assertEquals(
                controller.settingsMenu.getScene().getWindow(),
                settingsStage.getOwner(),
                "владелец окна настроек — главное окно"
        );
        assertEquals(messages.settingsWindowTitle(), settingsStage.getTitle(), "заголовок окна настроек");
        assertEquals(
                messages.settingsWindowTitle(),
                labelInFx(controller, SETTINGS_WINDOW_TITLE_ID).getText(),
                "заголовок внутри окна настроек"
        );
        Button closeButton = settingsButtonInFx(controller, SETTINGS_CLOSE_BUTTON_ID);
        assertEquals("×", closeButton.getText(), "кнопка закрытия окна настроек");
        assertEquals(
                messages.settingsCloseLabel(),
                closeButton.getAccessibleText(),
                "доступная подпись кнопки закрытия окна настроек"
        );
        Button exitButton = settingsButtonInFx(controller, SETTINGS_EXIT_BUTTON_ID);
        assertEquals(Double.MAX_VALUE, exitButton.getMaxWidth(), "кнопка Выход растянута на всю ширину окна");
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
        TabPane tabPane = settingsWindow.tabPane();
        assertEquals(SETTINGS_TABS_ID, tabPane.getId(), "идентификатор вкладок настроек");
        List<String> tabTexts = new ArrayList<>();
        for (Tab tab : tabPane.getTabs()) {
            tabTexts.add(tab.getText());
        }
        assertEquals(
                List.of(
                        messages.settingsSoundTabLabel(),
                        messages.settingsGraphicsTabLabel(),
                        messages.settingsControlsTabLabel(),
                        messages.settingsApplicationTabLabel()
                ),
                tabTexts,
                "вкладки окна настроек слева направо"
        );
        assertEquals(0, tabPane.getSelectionModel().getSelectedIndex(), "вкладка Звук открыта по умолчанию");
        if (settingsWindow.soundTabContent().lookup("#" + MUSIC_VOLUME_SLIDER_ID) == null
                || settingsWindow.soundTabContent().lookup("#" + SFX_VOLUME_SLIDER_ID) == null
                || settingsWindow.soundTabContent().lookup("#" + MUTE_ITEM_ID) == null
                || settingsWindow.soundTabContent().lookup("#" + ORACLE_SPEECH_ITEM_ID) == null
                || settingsWindow.soundTabContent().lookup("#" + MUSIC_THEME_CAPTION_ID) == null) {
            throw new IllegalStateException("Во вкладке Звук отсутствуют обязательные элементы звука");
        }
        if (settingsWindow.graphicsTabContent().lookup("#" + PARTICLES_TOGGLE_ID) == null) {
            throw new IllegalStateException("Во вкладке Графика отсутствует тумблер частиц");
        }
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
        assertEquals(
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
        assertEquals(messages.settingsWindowTitle(), settingsWindow.stage().getTitle(), description + ": заголовок");
        assertEquals(
                messages.settingsWindowTitle(),
                labelInFx(controller, SETTINGS_WINDOW_TITLE_ID).getText(),
                description + ": заголовок окна"
        );
        List<String> tabTexts = new ArrayList<>();
        for (Tab tab : settingsWindow.tabPane().getTabs()) {
            tabTexts.add(tab.getText());
        }
        assertEquals(
                List.of(
                        messages.settingsSoundTabLabel(),
                        messages.settingsGraphicsTabLabel(),
                        messages.settingsControlsTabLabel(),
                        messages.settingsApplicationTabLabel()
                ),
                tabTexts,
                description + ": вкладки окна настроек"
        );
        assertEquals(
                messages.musicThemeLabel(),
                labelInFx(controller, MUSIC_THEME_CAPTION_ID).getText(),
                description + ": подпись музыкальной темы"
        );
        assertEquals(
                messages.musicVolumeLabel(),
                labelInFx(controller, MUSIC_VOLUME_CAPTION_ID).getText(),
                description + ": подпись громкости музыки"
        );
        assertEquals(
                messages.sfxVolumeLabel(),
                labelInFx(controller, SFX_VOLUME_CAPTION_ID).getText(),
                description + ": подпись громкости эффектов"
        );
        assertEquals(
                messages.muteLabel(),
                settingsCheckBoxInFx(controller, MUTE_ITEM_ID).getText(),
                description + ": подпись mute"
        );
        assertEquals(
                messages.oracleSpeechLabel(),
                settingsCheckBoxInFx(controller, ORACLE_SPEECH_ITEM_ID).getText(),
                description + ": подпись речи Оракула"
        );
        assertEquals(
                messages.languageLabel(),
                labelInFx(controller, LANGUAGE_CAPTION_ID).getText(),
                description + ": подпись выбора языка"
        );
        assertEquals(
                messages.particlesLabel(),
                settingsCheckBoxInFx(controller, PARTICLES_TOGGLE_ID).getText(),
                description + ": подпись тумблера частиц"
        );
        assertKeyBindingsControlsInFx(
                controller,
                messages,
                controller.keyBindings(),
                description + ": вкладка Управление"
        );
        assertEquals(
                messages.exitLabel(),
                settingsButtonInFx(controller, SETTINGS_EXIT_BUTTON_ID).getText(),
                description + ": кнопка Выход"
        );
        for (MusicTheme musicTheme : MusicTheme.values()) {
            assertEquals(
                    messages.musicThemeName(musicTheme),
                    settingsRadioButtonInFx(controller, THEME_ITEM_ID_PREFIX + musicTheme.code()).getText(),
                    description + ": музыкальная тема " + musicTheme
            );
        }
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            assertEquals(
                    language.nativeName(),
                    settingsRadioButtonInFx(controller, LANGUAGE_ITEM_ID_PREFIX + language.code()).getText(),
                    description + ": язык " + language
            );
        }
    }

    private static void openAppMenu(TarotController controller) throws Exception {
        onFxThread(() -> {
            if (!controller.appMenu().isOpen()) {
                clickMenuTriggerInFx(controller);
            }
            return null;
        });
        waitUntil(
                "открытое меню приложения",
                () -> onFxThread(() -> controller.appMenu().isOpen()),
                SCENARIO_TIMEOUT_MS
        );
    }

    private static void clickMenuTriggerInFx(TarotController controller) {
        Node trigger = controller.settingsMenu;
        double centerX = trigger.getLayoutBounds().getWidth() * 0.5;
        double centerY = trigger.getLayoutBounds().getHeight() * 0.5;
        Event.fireEvent(
                trigger,
                createMouseEvent(trigger, MouseEvent.MOUSE_PRESSED, centerX, centerY, MouseButton.PRIMARY, false)
        );
        Event.fireEvent(
                trigger,
                createMouseEvent(trigger, MouseEvent.MOUSE_RELEASED, centerX, centerY, MouseButton.PRIMARY, false)
        );
        Event.fireEvent(trigger, createMouseClick(trigger, centerX, centerY));
    }

    private static void openSettingsWindowFromOpenMenu(TarotController controller) throws Exception {
        onFxThread(() -> {
            if (!controller.appMenu().isOpen()) {
                clickMenuTriggerInFx(controller);
            }
            return null;
        });
        onFxThread(() -> {
            appMenuButtonInFx(controller, MENU_SETTINGS_ITEM_ID).fire();
            return null;
        });
        waitUntil(
                "окно настроек открыто",
                () -> onFxThread(() -> controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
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
        onFxThread(() -> {
            findButton(scene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitUntil(
                "раздача одной карты обложкой вверх",
                () -> onFxThread(() -> controller.tarot.phase()) == TarotPhase.DEALING,
                STARTUP_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                "счётчик до вытягивания карты"
        );
        Node oneCardCanvasNode = canvasNode(scene);
        Point2D dealingSlotCenter = onFxThread(() -> controller.tarot.slotCenter(0));
        movePointerTo(scene, dealingSlotCenter.getX(), dealingSlotCenter.getY());
        assertDefaultMagicCursor(oneCardCanvasNode, "курсор во время раздачи");
        assertEquals(-1, onFxThread(controller.tarot::hoveredSlotIndex), "hover во время раздачи отсутствует");
        assertEquals(-1, onFxThread(controller.tarot::pressedSlotIndex), "нажатие во время раздачи отсутствует");
        movePointerTo(scene, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS);
        fireSlotClick(scene, controller, 0);
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                "клик во время раздачи игнорируется"
        );
        Thread.sleep(DEAL_ANIMATION_START_DELAY_MS);
        WritableImage firstDealFrame = snapshot(scene);
        save(firstDealFrame, outputDirectory.resolve("02-deal-start.png"));
        Thread.sleep(DEAL_ANIMATION_STEP_DELAY_MS);
        WritableImage secondDealFrame = snapshot(scene);
        save(secondDealFrame, outputDirectory.resolve("02-deal-mid.png"));
        assertFramesDiffer(firstDealFrame, secondDealFrame, "анимация раздачи обложкой");
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        waitUntil(
                "общий призыв вытянуть карту",
                () -> oracleText.drawPrompt().contains(onFxThread(() -> controller.chat.getText())),
                SCENARIO_TIMEOUT_MS
        );
        assertEquals("", onFxThread(() -> controller.card.getText()), "область карт пуста до клика");
        assertEquals("", onFxThread(() -> controller.prediction.getText()), "предсказание пусто до клика");
        assertEquals(0, positionLabels(scene).size(), "для одной карты нет подписей позиций");
        WritableImage oneCardFaceDown = snapshot(scene);
        save(oneCardFaceDown, outputDirectory.resolve("03-one-card-face-down.png"));
        assertHasContent(oneCardFaceDown, "одна карта обложкой вверх");
        Point2D coveredSlotCenter = onFxThread(() -> controller.tarot.slotCenter(0));
        movePointerTo(scene, coveredSlotCenter.getX(), coveredSlotCenter.getY());
        assertEquals(0, onFxThread(controller.tarot::hoveredSlotIndex), "hover по интерактивной обложке");
        assertInteractiveCursor(oneCardCanvasNode, "над интерактивной обложкой");
        Thread.sleep(HOVER_SETTLE_DELAY_MS);
        WritableImage hoverFrame = snapshot(scene);
        save(hoverFrame, outputDirectory.resolve("03a-one-card-hover.png"));
        assertHasContent(hoverFrame, "наведение на обложку");
        fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_PRESSED,
                coveredSlotCenter.getX(),
                coveredSlotCenter.getY(),
                MouseButton.SECONDARY,
                false
        );
        assertEquals(-1, onFxThread(controller.tarot::pressedSlotIndex), "вторичная кнопка не нажимает карту");
        assertEquals(TarotPhase.AWAITING_CHOICE, onFxThread(controller.tarot::phase), "вторичная кнопка не меняет фазу");
        fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_RELEASED,
                coveredSlotCenter.getX(),
                coveredSlotCenter.getY(),
                MouseButton.SECONDARY,
                false
        );
        fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_PRESSED,
                coveredSlotCenter.getX(),
                coveredSlotCenter.getY(),
                MouseButton.PRIMARY,
                true
        );
        assertEquals(0, onFxThread(controller.tarot::pressedSlotIndex), "основная кнопка нажала обложку");
        assertEquals(
                0,
                onFxThread(() -> controller.tarot.hitTest(coveredSlotCenter.getX(), coveredSlotCenter.getY())),
                "нажатая сжатая карта остаётся целью hit-testing"
        );
        assertEquals(TarotPhase.AWAITING_CHOICE, onFxThread(controller.tarot::phase), "нажатие не запускает переворот");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                "нажатие не вытягивает карту"
        );
        Thread.sleep(PRESS_SETTLE_DELAY_MS);
        WritableImage pressFrame = snapshot(scene);
        save(pressFrame, outputDirectory.resolve("03b-one-card-press.png"));
        assertHasContent(pressFrame, "нажатие на обложку");
        assertFramesDiffer(hoverFrame, pressFrame, "визуальный отклик нажатия на обложку");
        fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_RELEASED,
                coveredSlotCenter.getX(),
                coveredSlotCenter.getY(),
                MouseButton.PRIMARY,
                false
        );
        assertEquals(-1, onFxThread(controller.tarot::pressedSlotIndex), "отпускание сняло отклик нажатия");
        assertEquals(
                TarotPhase.AWAITING_CHOICE,
                onFxThread(controller.tarot::phase),
                "отпускание без клика не переворачивает карту"
        );
        movePointerTo(scene, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS);
        assertDefaultMagicCursor(oneCardCanvasNode, "курсор над пустым местом");
        assertEquals(-1, onFxThread(controller.tarot::hoveredSlotIndex), "hover снят при уходе с карты");
        Thread.sleep(HOVER_SETTLE_DELAY_MS);
        WritableImage hoverExitFrame = snapshot(scene);
        save(hoverExitFrame, outputDirectory.resolve("03c-one-card-hover-exit.png"));
        assertHasContent(hoverExitFrame, "снятие наведения с обложки");
        movePointerTo(scene, coveredSlotCenter.getX(), coveredSlotCenter.getY());
        assertInteractiveCursor(oneCardCanvasNode, "возврат курсора на обложку");
        fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_EXITED,
                FREE_SPACE_POINT_INSET_PIXELS,
                FREE_SPACE_POINT_INSET_PIXELS,
                MouseButton.NONE,
                false
        );
        assertDefaultMagicCursor(oneCardCanvasNode, "курсор после выхода мыши из сцены карт");
        assertEquals(-1, onFxThread(controller.tarot::hoveredSlotIndex), "hover снят при выходе мыши");
        assertEquals(
                TarotPhase.AWAITING_CHOICE,
                onFxThread(controller.tarot::phase),
                "проверки наведения не изменили фазу"
        );

        fireSlotClick(scene, controller, 0);
        long blipsBeforeCardName = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
        long predictionRevealsBeforeCardName = countEvents(soundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT);
        assertDefaultMagicCursor(oneCardCanvasNode, "курсор во время переворота");
        assertEquals(-1, onFxThread(controller.tarot::hoveredSlotIndex), "hover снят во время переворота");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "счётчик уменьшился на 1 после клика"
        );
        waitUntil(
                "переворот выбранной карты",
                () -> onFxThread(() -> controller.tarot.slotState(0)) == SlotRevealState.REVEALING
                || onFxThread(() -> controller.tarot.phase()) == TarotPhase.COMPLETE,
                SCENARIO_TIMEOUT_MS
        );
        waitUntil(
                "показ предсказания после печати названия карты",
                () -> countEvents(soundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT) > predictionRevealsBeforeCardName,
                SCENARIO_TIMEOUT_MS
        );
        assertNoOracleBlipsBeforeLatestEvent(
                soundEffects,
                RecordingSoundEffects.PREDICTION_REVEAL_EVENT,
                blipsBeforeCardName,
                "blip не звучит при печати названия карты"
        );
        waitForCompletedSpread(controller, oracleText, "");
        assertNonBlank(onFxThread(() -> controller.card.getText()), "название карты после расклада на одну карту");
        assertNonBlank(onFxThread(() -> controller.prediction.getText()), "предсказание после расклада на одну карту");
        assertEquals(0, positionLabels(scene).size(), "после одной карты подписей позиций нет");
        WritableImage oneCardFrame = snapshot(scene);
        save(oneCardFrame, outputDirectory.resolve("03-one-card.png"));
        assertHasContent(oneCardFrame, "расклад на одну карту");
        movePointerTo(scene, coveredSlotCenter.getX(), coveredSlotCenter.getY());
        assertDefaultMagicCursor(oneCardCanvasNode, "курсор над раскрытой картой");
        assertEquals(-1, onFxThread(controller.tarot::hoveredSlotIndex), "hover над раскрытой картой отсутствует");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "счётчик после расклада на одну карту полной колоды"
        );

        String cardTextBeforeSwitch = onFxThread(() -> controller.card.getText());
        String chatTextBeforeSwitch = onFxThread(() -> controller.chat.getText());
        String predictionTextBeforeSwitch = onFxThread(() -> controller.prediction.getText());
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
        assertEquals(InterfaceLanguage.EN, isolatedLanguagePreferences.load(), "сохранённый английский язык");
        assertEquals(
                realPreferenceBefore,
                Preferences
                    .userNodeForPackage(InterfaceLanguagePreferences.class)
                    .get(InterfaceLanguagePreferences.LANGUAGE_KEY, null),
                "реальные пользовательские настройки не изменены"
        );
        assertEquals(
                expectedEnglishCardText,
                onFxThread(() -> controller.card.getText()),
                "карта переведена на английский без смены вытянутой карты"
        );
        assertEquals(
                expectedEnglishPrediction,
                onFxThread(() -> controller.prediction.getText()),
                "предсказание переведено на английский с сохранением варианта"
        );
        assertEquals(
                expectedEnglishChat,
                onFxThread(() -> controller.chat.getText()),
                "реплика Оракула переведена на английский с сохранением варианта"
        );
        assertEquals(TarotPhase.COMPLETE, onFxThread(controller.tarot::phase), "расклад остался завершённым");
        assertEquals(ONE_CARD_COUNT, onFxThread(controller.tarot::slotCount), "карта осталась на сцене");
        assertEquals(
                SlotRevealState.REVEALED,
                onFxThread(() -> controller.tarot.slotState(0)),
                "карта осталась раскрытой"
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
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "возврат к русскому интерфейсу"
        );
        assertSelectedLanguage(controller, InterfaceLanguage.RU);
        assertEquals(InterfaceLanguage.RU, isolatedLanguagePreferences.load(), "сохранённый русский язык");
        assertEquals(
                cardTextBeforeSwitch,
                onFxThread(() -> controller.card.getText()),
                "карта восстановлена после возврата языка"
        );
        assertEquals(
                predictionTextBeforeSwitch,
                onFxThread(() -> controller.prediction.getText()),
                "предсказание восстановлено после возврата языка"
        );
        assertEquals(
                chatTextBeforeSwitch,
                onFxThread(() -> controller.chat.getText()),
                "реплика Оракула восстановлена после возврата языка"
        );
        assertEquals(
                SlotRevealState.REVEALED,
                onFxThread(() -> controller.tarot.slotState(0)),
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
        onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        assertEquals("", onFxThread(() -> controller.card.getText()), "область карт очищена новым раскладом");
        assertEquals("", onFxThread(() -> controller.prediction.getText()), "предсказание очищено новым раскладом");
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        waitUntil(
                "призыв выбрать карту прошлого",
                () -> oracleText
                    .promptsForPosition(SpreadPosition.PAST)
                    .contains(onFxThread(() -> controller.chat.getText())),
                SCENARIO_TIMEOUT_MS
        );
        assertEquals(0, positionLabels(scene).size(), "до выбора карт подписей нет");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "счётчик до кликов по трём картам"
        );
        WritableImage threeFaceDown = snapshot(scene);
        save(threeFaceDown, outputDirectory.resolve("04-three-face-down.png"));
        assertHasContent(threeFaceDown, "три карты обложкой вверх");
        // Первый клик — правый слот (2), сразу же пробуем кликнуть по другому слоту во время переворота.
        onFxThread(() -> {
            fireSlotClickInFx(scene, controller, 2);
            fireSlotClickInFx(scene, controller, 0);
            return null;
        });
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 2, FULL_DECK_SIZE),
                "первый клик вытянул одну карту, второй во время переворота заблокирован"
        );
        Node threeCardCanvasNode = canvasNode(scene);
        Point2D otherCoveredCenter = onFxThread(() -> controller.tarot.slotCenter(1));
        movePointerTo(scene, otherCoveredCenter.getX(), otherCoveredCenter.getY());
        assertDefaultMagicCursor(threeCardCanvasNode, "курсор над обложкой во время переворота");
        assertEquals(-1, onFxThread(controller.tarot::hoveredSlotIndex), "hover во время переворота отсутствует");
        waitForRevealedAndAwaiting(controller, 2);
        waitUntil(
                "призыв выбрать карту настоящего",
                () -> oracleText
                    .promptsForPosition(SpreadPosition.PRESENT)
                    .contains(onFxThread(() -> controller.chat.getText())),
                SCENARIO_TIMEOUT_MS
        );
        String firstCardName = onFxThread(() -> controller.card.getText());
        assertNonBlank(firstCardName, "имя первой выбранной карты");
        assertEquals(1, positionLabels(scene).size(), "одна подпись после первой карты");
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 2);
        String presentPromptBeforeSwitch = onFxThread(() -> controller.chat.getText());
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
        assertEquals(
                expectedEnglishFirstCard,
                onFxThread(() -> controller.card.getText()),
                "уже открытая карта переведена на английский без сброса расклада"
        );
        assertEquals(
                "",
                onFxThread(() -> controller.prediction.getText()),
                "предсказание остаётся пустым до завершения расклада"
        );
        assertEquals(
                expectedEnglishPresentPrompt,
                onFxThread(() -> controller.chat.getText()),
                "текущий призыв Оракула переведён на английский с сохранением варианта"
        );
        assertEquals(
                TarotPhase.AWAITING_CHOICE,
                onFxThread(controller.tarot::phase),
                "незавершённый расклад сохранил фазу ожидания выбора"
        );
        assertEquals(THREE_CARD_COUNT, onFxThread(controller.tarot::slotCount), "три слота сохранены при смене языка");
        assertEquals(
                SlotRevealState.REVEALED,
                onFxThread(() -> controller.tarot.slotState(2)),
                "раскрытая карта осталась раскрытой"
        );
        assertEquals(
                SlotRevealState.COVERED,
                onFxThread(() -> controller.tarot.slotState(0)),
                "закрытая карта осталась закрытой"
        );
        assertEquals(1, positionLabels(scene).size(), "подпись позиции сохранена при смене языка");
        assertPositionLabel(scene, controller, englishOracle.labelForPosition(SpreadPosition.PAST), 2);
        WritableImage englishPartialFrame = snapshot(scene);
        save(englishPartialFrame, outputDirectory.resolve("04a-three-after-first-english.png"));
        assertHasContent(englishPartialFrame, "незавершённый расклад на английском");

        selectLanguage(controller, InterfaceLanguage.RU);
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 2, FULL_DECK_SIZE),
                "русский во время незавершённого расклада на три карты"
        );
        assertEquals(
                firstCardName,
                onFxThread(() -> controller.card.getText()),
                "имя первой карты восстановлено на русском"
        );
        assertEquals(
                presentPromptBeforeSwitch,
                onFxThread(() -> controller.chat.getText()),
                "текущий призыв Оракула восстановлен на русском"
        );
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 2);
        WritableImage afterFirstLabelFrame = snapshot(scene);
        save(afterFirstLabelFrame, outputDirectory.resolve("04a-three-after-first.png"));
        assertHasContent(afterFirstLabelFrame, "подпись «Прошлое» над выбранной картой");
        // Второй клик — левый слот (0), ещё один клик по оставшейся обложке во время переворота.
        onFxThread(() -> {
            fireSlotClickInFx(scene, controller, 0);
            fireSlotClickInFx(scene, controller, 1);
            return null;
        });
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 3, FULL_DECK_SIZE),
                "второй клик вытянул одну карту, третий во время переворота заблокирован"
        );
        waitForRevealedAndAwaiting(controller, 0);
        waitUntil(
                "призыв выбрать карту будущего",
                () -> oracleText
                    .promptsForPosition(SpreadPosition.FUTURE)
                    .contains(onFxThread(() -> controller.chat.getText())),
                SCENARIO_TIMEOUT_MS
        );
        String twoCardsText = onFxThread(() -> controller.card.getText());
        assertEquals(
                firstCardName + "\n\n",
                twoCardsText.substring(0, Math.min(firstCardName.length() + 2, twoCardsText.length())),
                "имена карт накапливаются в порядке кликов"
        );
        assertEquals(2, twoCardsText.split("\n\n").length, "две карты в области карт");
        assertEquals(2, positionLabels(scene).size(), "две подписи после второй карты");
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PRESENT), 0);
        // Третий клик — центральный слот (1).
        onFxThread(() -> {
            fireSlotClickInFx(scene, controller, 1);
            return null;
        });
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 4, FULL_DECK_SIZE),
                "третий клик уменьшил счётчик ещё на 1"
        );
        waitUntil(
                "завершение выбора третьей карты",
                () -> onFxThread(() -> controller.tarot.phase()) == TarotPhase.COMPLETE,
                SCENARIO_TIMEOUT_MS
        );
        waitForSimultaneousIntroAndPrediction(controller, oracleText);
        waitUntil(
                "вступление Оракула завершено во время печати предсказания",
                () -> oracleText.intro().contains(onFxThread(() -> controller.chat.getText())),
                SCENARIO_TIMEOUT_MS
        );
        long blipsBeforePredictionTail = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
        String predictionBeforeTail = onFxThread(() -> controller.prediction.getText());
        Thread.sleep(TYPING_PROGRESS_DELAY_MS);
        String predictionAfterTail = onFxThread(() -> controller.prediction.getText());
        if (predictionAfterTail.length() <= predictionBeforeTail.length()) {
            throw new IllegalStateException("Предсказание завершилось до проверки отсутствия blip-речи");
        }
        assertEquals(
                blipsBeforePredictionTail,
                countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT),
                "blip не звучит при печати предсказания"
        );
        String threeCardsText = onFxThread(() -> controller.card.getText());
        assertEquals(3, threeCardsText.split("\n\n").length, "три карты в области карт");
        assertEquals(3, positionLabels(scene).size(), "три подписи после третьей карты");
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 2);
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PRESENT), 0);
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.FUTURE), 1);
        waitForCompletedSpread(controller, oracleText, "");
        assertEquals(threeCardsText, onFxThread(() -> controller.card.getText()), "область карт сохраняет три названия");
        assertEquals(3, positionLabels(scene).size(), "подписи позиций остаются после завершения");
        assertNonBlank(onFxThread(() -> controller.prediction.getText()), "предсказание расклада на три карты");
        assertCardTextFitsWithoutVerticalScrollBar(controller, "расклад на три карты");
        assertPredictionRemainsScrollable(controller);
        double threeCardHeight = onFxThread(() -> controller.card.getHeight());
        if (threeCardHeight <= oneCardHeight) {
            throw new IllegalStateException(
                    "Высота области карт не выросла после трёх карт: " + oneCardHeight + " -> " + threeCardHeight
            );
        }
        WritableImage threeCardsFrame = snapshot(scene);
        save(threeCardsFrame, outputDirectory.resolve("05-three-cards.png"));
        assertHasContent(threeCardsFrame, "расклад на три карты");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 4, FULL_DECK_SIZE),
                "счётчик после расклада на три карты полной колоды"
        );

        String threeCardChatBeforeSwitch = onFxThread(() -> controller.chat.getText());
        String threeCardPredictionBeforeSwitch = onFxThread(() -> controller.prediction.getText());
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
        assertEquals(
                expectedEnglishCardsText.toString(),
                onFxThread(() -> controller.card.getText()),
                "три карты переведены на английский без потери порядка"
        );
        assertEquals(
                expectedEnglishPredictionText.toString(),
                onFxThread(() -> controller.prediction.getText()),
                "предсказание трёх карт переведено с сохранением независимых вариантов"
        );
        assertEquals(
                expectedEnglishThreeCardChat,
                onFxThread(() -> controller.chat.getText()),
                "реплика Оракула на трёх картах переведена с сохранением варианта"
        );
        assertEquals(
                TarotPhase.COMPLETE,
                onFxThread(controller.tarot::phase),
                "расклад на три карты остался завершённым"
        );
        assertEquals(THREE_CARD_COUNT, onFxThread(controller.tarot::slotCount), "все три карты остались на сцене");
        for (int slotIndex = 0; slotIndex < THREE_CARD_COUNT; slotIndex++) {
            int currentSlotIndex = slotIndex;
            assertEquals(
                    SlotRevealState.REVEALED,
                    onFxThread(() -> controller.tarot.slotState(currentSlotIndex)),
                    "карта " + slotIndex + " осталась раскрытой"
            );
        }
        assertEquals(THREE_CARD_COUNT, positionLabels(scene).size(), "три подписи позиций сохранены при смене языка");
        assertPositionLabel(scene, controller, englishOracle.labelForPosition(SpreadPosition.PAST), 2);
        assertPositionLabel(scene, controller, englishOracle.labelForPosition(SpreadPosition.PRESENT), 0);
        assertPositionLabel(scene, controller, englishOracle.labelForPosition(SpreadPosition.FUTURE), 1);
        WritableImage threeCardsEnglishFrame = snapshot(scene);
        save(threeCardsEnglishFrame, outputDirectory.resolve("05a-three-cards-english.png"));
        assertHasContent(threeCardsEnglishFrame, "расклад на три карты на английском");

        selectLanguage(controller, InterfaceLanguage.RU);
        assertLanguageUi(
                scene,
                controller,
                russian,
                russian.questionPlaceholder(),
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 4, FULL_DECK_SIZE),
                "русский интерфейс расклада на три карты после возврата"
        );
        assertEquals(
                threeCardsText,
                onFxThread(() -> controller.card.getText()),
                "названия трёх карт восстановлены на русском"
        );
        assertEquals(
                threeCardPredictionBeforeSwitch,
                onFxThread(() -> controller.prediction.getText()),
                "предсказание трёх карт восстановлено на русском с теми же вариантами"
        );
        assertEquals(
                threeCardChatBeforeSwitch,
                onFxThread(() -> controller.chat.getText()),
                "реплика Оракула восстановлена на русском"
        );
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 2);
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PRESENT), 0);
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.FUTURE), 1);
        return threeCardHeight;
    }

    private static void assertCardTextLayout(Scene scene, TarotController controller, double threeCardHeight)
            throws Exception {
        String threeCardsText = onFxThread(() -> controller.card.getText());
        onFxThread(() -> {
            controller.card.clear();
            return null;
        });
        Thread.sleep(POLL_INTERVAL_MS * 2);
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
        Thread.sleep(POLL_INTERVAL_MS * 2);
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
        onFxThread(() -> {
            findButton(scene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        waitUntil(
                "общий призыв для старшего аркана",
                () -> oracleText.drawPrompt().contains(onFxThread(() -> controller.chat.getText())),
                SCENARIO_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE, MAJOR_DECK_SIZE),
                "счётчик старших арканов до вытягивания"
        );
        fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        assertNonBlank(onFxThread(() -> controller.card.getText()), "карта старшего аркана");
        assertNonBlank(onFxThread(() -> controller.prediction.getText()), "предсказание старшего аркана");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE - 1, MAJOR_DECK_SIZE),
                "счётчик после расклада на старших арканах"
        );
        if (onFxThread(() -> controller.card.getHeight()) > oneCardHeight + FIT_TOLERANCE_PIXELS) {
            throw new IllegalStateException("Высота области карт одной карты неожиданно выросла");
        }

        String majorCardBeforeSwitch = onFxThread(() -> controller.card.getText());
        String majorChatBeforeSwitch = onFxThread(() -> controller.chat.getText());
        String majorPredictionBeforeSwitch = onFxThread(() -> controller.prediction.getText());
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
        assertEquals(
                expectedEnglishMajorCard,
                onFxThread(() -> controller.card.getText()),
                "карта старшего аркана переведена на английский"
        );
        assertEquals(
                expectedEnglishMajorPrediction,
                onFxThread(() -> controller.prediction.getText()),
                "пара энергия/совет старшего аркана переведена с сохранением варианта"
        );
        assertEquals(
                expectedEnglishMajorChat,
                onFxThread(() -> controller.chat.getText()),
                "реплика Оракула после старшего аркана переведена"
        );
        assertEquals(
                SlotRevealState.REVEALED,
                onFxThread(() -> controller.tarot.slotState(0)),
                "карта старшего аркана осталась раскрытой"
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
                english.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE - 1, MAJOR_DECK_SIZE),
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
        assertEquals("", onFxThread(() -> controller.questionField.getText()), "поле вопроса очищено после запуска");
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        waitUntil(
                "общий призыв вытянуть карту для вопроса",
                () -> englishOracle.drawPrompt().contains(onFxThread(() -> controller.chat.getText())),
                SCENARIO_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                english.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 4, FULL_DECK_SIZE),
                "вопрос выбрал полную колоду"
        );
        fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, englishOracle, "");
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
                english.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 5, FULL_DECK_SIZE),
                "английский после вопроса"
        );
        assertNonBlank(onFxThread(() -> controller.card.getText()), "карта для предсказания на вопрос");
        assertEquals(0, positionLabels(scene).size(), "для вопроса подписей позиций нет");

        String questionChatText = onFxThread(() -> controller.chat.getText());
        String questionCardText = onFxThread(() -> controller.card.getText());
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
        assertEquals(
                expectedRussianQuestionChat,
                onFxThread(() -> controller.chat.getText()),
                "чат переведён на русский с сохранением варианта после вопроса"
        );
        assertEquals(
                expectedRussianQuestionCard,
                onFxThread(() -> controller.card.getText()),
                "карта переведена на русский при смене языка после вопроса"
        );
        assertEquals(
                expectedRussianQuestionPrediction,
                onFxThread(() -> controller.prediction.getText()),
                "обёртка вопроса и толкование переведены на русский с тем же вариантом"
        );
        assertEquals(TarotPhase.COMPLETE, onFxThread(controller.tarot::phase), "ответ на вопрос остался завершённым");
        assertEquals(ONE_CARD_COUNT, onFxThread(controller.tarot::slotCount), "карта вопроса осталась на сцене");
        assertEquals(
                SlotRevealState.REVEALED,
                onFxThread(() -> controller.tarot.slotState(0)),
                "карта вопроса осталась раскрытой"
        );
        WritableImage questionFrame = snapshot(scene);
        save(questionFrame, outputDirectory.resolve("06-question.png"));
        assertHasContent(questionFrame, "предсказание на вопрос");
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
        onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        long stopEventsBeforeNewSpread = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT);
        onFxThread(() -> {
            fireSlotClickInFx(scene, controller, 1);
            findButton(scene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        if (countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT) <= stopEventsBeforeNewSpread) {
            throw new IllegalStateException("Новый расклад не остановил blip-речь предыдущего призыва");
        }
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        waitUntil(
                "призыв нового расклада после отмены",
                () -> oracleText.drawPrompt().contains(onFxThread(() -> controller.chat.getText())),
                SCENARIO_TIMEOUT_MS
        );
        Thread.sleep(CANCEL_STALE_CALLBACK_DELAY_MS);
        assertEquals(
                "",
                onFxThread(() -> controller.card.getText()),
                "отменённая печать названия не попала в новый расклад"
        );
        assertEquals(
                "",
                onFxThread(() -> controller.prediction.getText()),
                "отменённое предсказание не попало в новый расклад"
        );
        assertEquals(0, positionLabels(scene).size(), "подписи отменённого расклада удалены");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 6, FULL_DECK_SIZE),
                "уже вытянутая карта отменённого расклада осталась израсходованной"
        );
        WritableImage cancelDuringRevealFrame = snapshot(scene);
        save(cancelDuringRevealFrame, outputDirectory.resolve("07-cancel-during-reveal.png"));
        assertHasContent(cancelDuringRevealFrame, "новый расклад после отмены переворота");
        fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        String cancelledNewCardText = onFxThread(() -> controller.card.getText());
        if (cancelledNewCardText.contains("\n\n")) {
            throw new IllegalStateException(
                    "После отмены новый расклад должен содержать одну карту: " + cancelledNewCardText
            );
        }
        assertNonBlank(cancelledNewCardText, "карта после отменённого расклада");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 7, FULL_DECK_SIZE),
                "счётчик после завершения нового расклада"
        );
        // Отмена после раскрытой карты с подписью позиции.
        onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        fireSlotClick(scene, controller, 0);
        waitForRevealedAndAwaiting(controller, 0);
        waitUntil(
                "подпись первой карты отменяемого расклада",
                () -> positionLabels(scene).size() == 1,
                SCENARIO_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 8, FULL_DECK_SIZE),
                "счётчик отменяемого расклада после одного клика"
        );
        onFxThread(() -> {
            findButton(scene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        assertEquals(0, positionLabels(scene).size(), "новый расклад убрал старые подписи");
        assertEquals("", onFxThread(() -> controller.card.getText()), "новый расклад очистил область карт");
        assertEquals("", onFxThread(() -> controller.prediction.getText()), "новый расклад очистил предсказание");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 8, FULL_DECK_SIZE),
                "счётчик сохранил израсходованную карту отменённого расклада"
        );
        fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        assertNonBlank(onFxThread(() -> controller.card.getText()), "карта после отмены расклада с подписью");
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
        waitUntil("печать приветствия после сброса", () -> onFxThread(() -> {
            String chatText = controller.chat.getText();
            return isPartialOracleVariant(chatText, oracleText.welcome());
        }), SCENARIO_TIMEOUT_MS);
        WritableImage welcomeTypingFrame = snapshot(scene);
        save(welcomeTypingFrame, outputDirectory.resolve("08-reset-welcome-typing.png"));
        assertHasContent(welcomeTypingFrame, "приветствие печатается после сброса");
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
        assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "сброс сохранил русский язык в настройках"
        );
        assertEquals(
                soundSettingsBeforeReset,
                isolatedSoundPreferences.load(),
                "сброс сохранил настройки звука в хранилище"
        );
        assertSoundControls(controller, soundSettingsBeforeReset, "сброс сохранил настройки звука в меню");
        WritableImage resetFrame = snapshot(scene);
        save(resetFrame, outputDirectory.resolve("08-after-reset.png"));
        assertHasContent(resetFrame, "сцена после сброса колоды");

        onFxThread(() -> {
            Button resetButton = findButton(scene, RESET_DECK_BUTTON_SELECTOR);
            resetButton.fire();
            resetButton.fire();
            assertResetCleanInFx(scene, controller, russian, "повторный сброс");
            return null;
        });
        assertEquals(0, positionLabels(scene).size(), "повторный сброс оставил сцену без подписей");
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
        WritableImage repeatedResetFrame = snapshot(scene);
        save(repeatedResetFrame, outputDirectory.resolve("08a-repeated-reset.png"));
        assertHasContent(repeatedResetFrame, "сцена после повторного сброса");

        onFxThread(() -> {
            findButton(scene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        assertNonBlank(onFxThread(() -> controller.card.getText()), "карта старшего аркана перед сбросом");
        assertNonBlank(onFxThread(() -> controller.prediction.getText()), "предсказание старшего аркана перед сбросом");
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
        WritableImage afterCompletedResetFrame = snapshot(scene);
        save(afterCompletedResetFrame, outputDirectory.resolve("08b-reset-after-completed-spread.png"));
        assertHasContent(afterCompletedResetFrame, "сцена после сброса завершённого расклада");

        selectLanguage(controller, InterfaceLanguage.EN);
        assertLanguageUi(
                scene,
                controller,
                english,
                english.questionPlaceholder(),
                english.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE, MAJOR_DECK_SIZE),
                "английский перед сбросом"
        );
        assertEquals(InterfaceLanguage.EN, isolatedLanguagePreferences.load(), "сохранённый английский перед сбросом");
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
        assertEquals(
                InterfaceLanguage.EN,
                isolatedLanguagePreferences.load(),
                "сброс сохранил английский язык в настройках"
        );
        assertEquals(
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

        onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        fireSlotClick(scene, controller, 0);
        waitForRevealedAndAwaiting(controller, 0);
        waitUntil(
                "парящая подпись перед сбросом незавершённого выбора",
                () -> positionLabels(scene).size() == 1,
                SCENARIO_TIMEOUT_MS
        );
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 0);
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                "первая карта незавершённого выбора вытянута перед сбросом"
        );
        Node selectionCanvasNode = canvasNode(scene);
        Point2D selectionSlotCenter = onFxThread(() -> controller.tarot.slotCenter(1));
        movePointerTo(scene, selectionSlotCenter.getX(), selectionSlotCenter.getY());
        assertEquals(1, onFxThread(controller.tarot::hoveredSlotIndex), "hover перед сбросом выбора");
        assertInteractiveCursor(selectionCanvasNode, "обложка перед сбросом выбора");
        fireCanvasMouseEvent(
                scene,
                MouseEvent.MOUSE_PRESSED,
                selectionSlotCenter.getX(),
                selectionSlotCenter.getY(),
                MouseButton.PRIMARY,
                true
        );
        assertEquals(1, onFxThread(controller.tarot::pressedSlotIndex), "нажатие перед сбросом выбора");
        assertEquals(
                TarotPhase.AWAITING_CHOICE,
                onFxThread(controller.tarot::phase),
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
        WritableImage selectionResetFrame = snapshot(scene);
        save(selectionResetFrame, outputDirectory.resolve("08c-reset-during-selection.png"));
        assertHasContent(selectionResetFrame, "сцена после сброса незавершённого выбора");

        onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitUntil("раздача и частичная печать призыва перед сбросом", () -> onFxThread(() -> {
            String chatText = controller.chat.getText();
            return controller.tarot.phase() == TarotPhase.DEALING
                    && isPartialOracleVariant(chatText, oracleText.promptsForPosition(SpreadPosition.PAST));
        }), SCENARIO_TIMEOUT_MS);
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
        WritableImage dealingResetFrame = snapshot(scene);
        save(dealingResetFrame, outputDirectory.resolve("08d-reset-during-deal-typing.png"));
        assertHasContent(dealingResetFrame, "сцена после сброса во время раздачи и печати");

        onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        onFxThread(() -> {
            fireSlotClickInFx(scene, controller, 0);
            return null;
        });
        waitUntil(
                "переворот и печать названия перед сбросом",
                () -> onFxThread(() -> controller.tarot.phase() == TarotPhase.REVEALING
                && controller.tarot.slotState(0) == SlotRevealState.REVEALING
                && !controller.card.getText().isEmpty()),
                SCENARIO_TIMEOUT_MS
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
        WritableImage revealResetFrame = snapshot(scene);
        save(revealResetFrame, outputDirectory.resolve("08e-reset-during-reveal.png"));
        assertHasContent(revealResetFrame, "сцена после сброса во время переворота");

        onFxThread(() -> {
            findButton(scene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        waitUntil(
                "призыв нового расклада после сброса",
                () -> oracleText.drawPrompt().contains(onFxThread(() -> controller.chat.getText())),
                SCENARIO_TIMEOUT_MS
        );
        fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        assertNonBlank(onFxThread(() -> controller.card.getText()), "карта следующего расклада после сброса");
        assertNonBlank(
                onFxThread(() -> controller.prediction.getText()),
                "предсказание следующего расклада после сброса"
        );
        assertEquals(0, positionLabels(scene).size(), "у следующего расклада на одну карту нет подписей");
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
        WritableImage nextReadingFrame = snapshot(scene);
        save(nextReadingFrame, outputDirectory.resolve("08f-next-reading-after-reset.png"));
        assertHasContent(nextReadingFrame, "следующий расклад после сброса");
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

        onFxThread(() -> {
            controller.questionField.setText(QUESTION);
            controller.handleQuestion(new ActionEvent());
            return null;
        });
        assertEquals(
                "",
                onFxThread(() -> controller.questionField.getText()),
                "поле вопроса очищено после вопроса после сброса"
        );
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        waitUntil(
                "призыв вопроса после сброса",
                () -> oracleText.drawPrompt().contains(onFxThread(() -> controller.chat.getText())),
                SCENARIO_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                "вопрос после сброса выбрал полную колоду"
        );
        fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        String nextQuestionPrediction = onFxThread(() -> controller.prediction.getText());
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
        WritableImage nextQuestionFrame = snapshot(scene);
        save(nextQuestionFrame, outputDirectory.resolve("08g-next-question-after-reset.png"));
        assertHasContent(nextQuestionFrame, "вопрос после сброса");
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
        onFxThread(() -> {
            findButton(scene, RESET_DECK_BUTTON_SELECTOR).fire();
            assertResetCleanInFx(scene, controller, messages, description);
            return null;
        });
        assertEquals(0, positionLabels(scene).size(), description + ": подписи позиций удалены");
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
        assertEquals("", controller.card.getText(), description + ": область карт очищена");
        assertEquals("", controller.prediction.getText(), description + ": предсказание очищено");
        assertEquals("", controller.questionField.getText(), description + ": поле вопроса очищено");
        assertEquals(
                messages.questionPlaceholder(),
                controller.questionField.getPromptText(),
                description + ": подсказка поля вопроса"
        );
        assertEquals(TarotPhase.EMPTY, controller.tarot.phase(), description + ": фаза сцены карт");
        assertEquals(0, controller.tarot.slotCount(), description + ": сцена карт пуста");
        assertEquals(-1, controller.tarot.hoveredSlotIndex(), description + ": hover сброшен");
        assertEquals(-1, controller.tarot.pressedSlotIndex(), description + ": нажатие сброшено");
        Node canvas = canvasNodeInFx(scene);
        assertDefaultMagicCursorValueInFx(canvas.getCursor(), description + ": курсор по умолчанию");
        assertEquals(true, controller.oracle.isCalm(), description + ": Оракул спокоен сразу после сброса");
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
        waitUntil(
                description + ": приветствие снова напечатано",
                () -> oracleText.welcome().contains(onFxThread(() -> controller.chat.getText())),
                SCENARIO_TIMEOUT_MS
        );
        waitUntil(
                description + ": Оракул вернулся в спокойное состояние",
                () -> onFxThread(controller.oracle::isCalm),
                SCENARIO_TIMEOUT_MS
        );
        String settledChat = onFxThread(() -> controller.chat.getText());
        Thread.sleep(CANCEL_STALE_CALLBACK_DELAY_MS);
        checkUncaughtError();
        assertEquals(
                settledChat,
                onFxThread(() -> controller.chat.getText()),
                description + ": запоздавший колбэк не изменил чат"
        );
        assertEquals(
                "",
                onFxThread(() -> controller.card.getText()),
                description + ": запоздавший колбэк не добавил карту"
        );
        assertEquals(
                "",
                onFxThread(() -> controller.prediction.getText()),
                description + ": запоздавший колбэк не добавил предсказание"
        );
        assertEquals(
                TarotPhase.EMPTY,
                onFxThread(() -> controller.tarot.phase()),
                description + ": фаза сцены карт осталась пустой"
        );
        assertEquals(
                0,
                onFxThread(() -> controller.tarot.slotCount()),
                description + ": запоздавший колбэк не раздал карты"
        );
        assertEquals(0, positionLabels(scene).size(), description + ": запоздавшие подписи не появились");
        assertEquals(
                true,
                onFxThread(controller.oracle::isCalm),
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
        onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitUntil("частичный призыв во время раздачи", () -> onFxThread(() -> {
            String chatText = controller.chat.getText();
            return controller.tarot.phase() == TarotPhase.DEALING
                    && isPartialOracleVariant(chatText, oracleText.promptsForPosition(SpreadPosition.PAST));
        }), SCENARIO_TIMEOUT_MS);
        onFxThread(() -> {
            Event.fireEvent(
                    controller.oracle,
                    createMouseClick(controller.oracle, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS)
            );
            assertOracleVariant(
                    controller.chat.getText(),
                    oracleText.promptsForPosition(SpreadPosition.PAST),
                    "свободный клик по Оракулу завершил призыв"
            );
            assertEquals(TarotPhase.DEALING, controller.tarot.phase(), "пропуск не ускорил раздачу");
            return null;
        });
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);

        onFxThread(() -> {
            fireSlotClickInFx(scene, controller, 2);
            assertEquals("", controller.chat.getText(), "клик по обложке не пропустил новый призыв");
            assertEquals("", controller.card.getText(), "клик по обложке не пропустил печать названия");
            assertEquals(TarotPhase.REVEALING, controller.tarot.phase(), "клик по обложке запустил переворот");
            return null;
        });
        waitUntil(
                "частичная печать призыва и названия после клика по обложке",
                () -> onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    String cardText = controller.card.getText();
                    return !cardText.isEmpty()
                    && isPartialOracleVariant(chatText, oracleText.promptsForPosition(SpreadPosition.PRESENT));
                }),
                SCENARIO_TIMEOUT_MS
        );
        onFxThread(() -> {
            String chatBeforeClick = controller.chat.getText();
            String cardBeforeClick = controller.card.getText();
            Node canvasNode = canvasNodeInFx(scene);
            Point2D slotCenter = controller.tarot.slotCenter(2);
            Event.fireEvent(canvasNode, createMouseClick(canvasNode, slotCenter.getX(), slotCenter.getY()));
            assertEquals(
                    chatBeforeClick,
                    controller.chat.getText(),
                    "клик по переворачиваемой карте не пропустил призыв"
            );
            assertEquals(
                    cardBeforeClick,
                    controller.card.getText(),
                    "клик по переворачиваемой карте не пропустил название"
            );
            assertEquals(TarotPhase.REVEALING, controller.tarot.phase(), "клик по карте не ускорил переворот");

            Event.fireEvent(
                    canvasNode,
                    createMouseClick(canvasNode, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS)
            );
            assertOracleVariant(
                    controller.chat.getText(),
                    oracleText.promptsForPosition(SpreadPosition.PRESENT),
                    "свободный клик по пустому Canvas завершил призыв настоящего"
            );
            assertNonBlank(controller.card.getText(), "название карты завершено пропуском");
            assertEquals(TarotPhase.REVEALING, controller.tarot.phase(), "пропуск не ускорил переворот");
            assertEquals(SlotRevealState.REVEALING, controller.tarot.slotState(2), "слот всё ещё переворачивается");
            return null;
        });
        waitForRevealedAndAwaiting(controller, 2);

        fireSlotClick(scene, controller, 0);
        waitForRevealedAndAwaiting(controller, 0);
        fireSlotClick(scene, controller, 1);
        waitUntil(
                "завершение третьей карты",
                () -> onFxThread(() -> controller.tarot.phase()) == TarotPhase.COMPLETE,
                SCENARIO_TIMEOUT_MS
        );
        waitForSimultaneousIntroAndPrediction(controller, oracleText);
        String threeCardsText = onFxThread(() -> controller.card.getText());

        assertExclusionsDoNotSkip(scene, controller);
        assertOpenAppMenuClickDoesNotSkip(scene, controller);
        String progressPredictionBefore = onFxThread(() -> controller.prediction.getText());
        Thread.sleep(TYPING_PROGRESS_DELAY_MS);
        String progressPredictionAfter = onFxThread(() -> controller.prediction.getText());
        if (progressPredictionAfter.length() <= progressPredictionBefore.length()) {
            throw new IllegalStateException("Исключённые клики или меню остановили печать предсказания");
        }

        long stopEventsBeforeSkip = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT);
        onFxThread(() -> {
            String predictionBeforeSkip = controller.prediction.getText();
            Event.fireEvent(
                    controller.oracle,
                    createMouseClick(controller.oracle, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS)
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
            assertEquals(threeCardsText, controller.card.getText(), "область карт сохранена после пропуска");
            assertEquals(TarotPhase.COMPLETE, controller.tarot.phase(), "пропуск не изменил фазу расклада");
            return null;
        });
        if (countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT) <= stopEventsBeforeSkip) {
            throw new IllegalStateException("Пропуск печати не остановил blip-речь Оракула");
        }
        String chatAfterSkip = onFxThread(() -> controller.chat.getText());
        String predictionAfterSkip = onFxThread(() -> controller.prediction.getText());
        long blipsAfterSkip = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 3, FULL_DECK_SIZE),
                "пропуск печати не изменил колоду"
        );
        Thread.sleep(SKIP_STABILITY_DELAY_MS);
        assertEquals(
                blipsAfterSkip,
                countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT),
                "после пропуска blip-речь не продолжается"
        );
        assertEquals(chatAfterSkip, onFxThread(() -> controller.chat.getText()), "вступление не перезапущено");
        assertEquals(
                predictionAfterSkip,
                onFxThread(() -> controller.prediction.getText()),
                "предсказание не перезапущено после пропуска"
        );
        onFxThread(() -> {
            Event.fireEvent(
                    controller.oracle,
                    createMouseClick(controller.oracle, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS)
            );
            return null;
        });
        Thread.sleep(TYPING_PROGRESS_DELAY_MS);
        assertEquals(
                chatAfterSkip,
                onFxThread(() -> controller.chat.getText()),
                "повторный пропуск не меняет вступление"
        );
        assertEquals(
                predictionAfterSkip,
                onFxThread(() -> controller.prediction.getText()),
                "повторный пропуск не меняет предсказание"
        );
        WritableImage skipFrame = snapshot(scene);
        save(skipFrame, outputDirectory.resolve("10-skip-complete-spread.png"));
        assertHasContent(skipFrame, "расклад после пропуска печати");
    }

    private static void assertExclusionsDoNotSkip(Scene scene, TarotController controller) throws Exception {
        onFxThread(() -> {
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
                Event.fireEvent(target, createMouseClick(target, centerX, centerY));
                assertEquals(
                        chatBefore,
                        controller.chat.getText(),
                        "клик по элементу не пропускает печать чата: " + excludedDescriptions[targetIndex]
                );
                assertEquals(
                        predictionBefore,
                        controller.prediction.getText(),
                        "клик по элементу не пропускает предсказание: " + excludedDescriptions[targetIndex]
                );
            }
            Node canvasNode = canvasNodeInFx(scene);
            Point2D revealedSlotCenter = controller.tarot.slotCenter(2);
            Event.fireEvent(
                    canvasNode,
                    createMouseClick(canvasNode, revealedSlotCenter.getX(), revealedSlotCenter.getY())
            );
            assertEquals(chatBefore, controller.chat.getText(), "клик по раскрытой карте не пропускает чат");
            assertEquals(
                    predictionBefore,
                    controller.prediction.getText(),
                    "клик по раскрытой карте не пропускает предсказание"
            );
            return null;
        });
    }

    private static void assertOpenAppMenuClickDoesNotSkip(Scene scene, TarotController controller) throws Exception {
        openAppMenu(controller);
        onFxThread(() -> {
            Node menuPanel = controller.appMenu().panel();
            scene.getRoot().applyCss();
            scene.getRoot().layout();
            assertAppMenuCursorsInFx(controller, "открытое меню приложения");
            String chatBefore = controller.chat.getText();
            String predictionBefore = controller.prediction.getText();
            Event.fireEvent(menuPanel, createMouseClick(menuPanel, 2.0, 2.0));
            assertEquals(chatBefore, controller.chat.getText(), "клик по открытому меню не пропускает чат");
            assertEquals(
                    predictionBefore,
                    controller.prediction.getText(),
                    "клик по открытому меню не пропускает предсказание"
            );
            controller.appMenu().hide();
            return null;
        });
        waitUntil(
                "закрытое меню приложения",
                () -> onFxThread(() -> !controller.appMenu().isOpen()),
                SCENARIO_TIMEOUT_MS
        );
    }

    private static void assertAppMenuUsableAtMinimumWindow(Scene scene, TarotController controller) throws Exception {
        openAppMenu(controller);
        onFxThread(() -> {
            Node menuPanel = controller.appMenu().panel();
            scene.getRoot().applyCss();
            scene.getRoot().layout();
            scene.getRoot().layout();
            Bounds sceneBounds = new BoundingBox(0.0, 0.0, scene.getWidth(), scene.getHeight());
            assertWithin(boundsInScene(menuPanel), sceneBounds, "панель меню внутри минимального окна");
            assertEquals(true, menuPanel.isVisible(), "панель меню видима на минимальном окне");
            assertNoShowingPopupWindowInFx("меню приложения на минимальном окне");
            assertAppMenuCursorsInFx(controller, "меню приложения на минимальном окне");
            controller.appMenu().hide();
            return null;
        });
        waitUntil(
                "закрытое меню приложения на минимальном окне",
                () -> onFxThread(() -> !controller.appMenu().isOpen()),
                SCENARIO_TIMEOUT_MS
        );
        openSettingsWindowViaMenu(controller);
        onFxThread(() -> {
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
        waitUntil(
                "окно настроек закрыто на минимальном окне",
                () -> onFxThread(() -> !controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
        );
    }

    private static void runSettingsWindowClosePreservesReadingFlow(Scene scene, TarotController controller)
            throws Exception {
        String cardBefore = onFxThread(() -> controller.card.getText());
        String predictionBefore = onFxThread(() -> controller.prediction.getText());
        String chatBefore = onFxThread(() -> controller.chat.getText());
        TarotPhase phaseBefore = onFxThread(controller.tarot::phase);
        int slotCountBefore = onFxThread(controller.tarot::slotCount);
        String deckCounterBefore = onFxThread(() -> controller.deckCounter.getText());
        assertNonBlank(cardBefore, "карта перед проверкой закрытия окна настроек");

        openSettingsWindowViaMenu(controller);
        onFxThread(() -> {
            Event.fireEvent(
                    controller.settingsWindow().scene().getRoot(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false)
            );
            return null;
        });
        waitUntil(
                "окно настроек закрыто по ESC без сброса гадания",
                () -> onFxThread(() -> !controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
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
        waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после ESC окна настроек");

        openSettingsWindowViaMenu(controller);
        onFxThread(() -> {
            Stage settingsStage = controller.settingsWindow().stage();
            Event.fireEvent(settingsStage, new WindowEvent(settingsStage, WindowEvent.WINDOW_CLOSE_REQUEST));
            return null;
        });
        waitUntil(
                "окно настроек закрыто крестиком без сброса гадания",
                () -> onFxThread(() -> !controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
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
        waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после крестика окна настроек");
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
        assertEquals(cardBefore, onFxThread(() -> controller.card.getText()), description + ": карта");
        assertEquals(
                predictionBefore,
                onFxThread(() -> controller.prediction.getText()),
                description + ": предсказание"
        );
        assertEquals(chatBefore, onFxThread(() -> controller.chat.getText()), description + ": чат");
        assertEquals(phaseBefore, onFxThread(controller.tarot::phase), description + ": фаза");
        assertEquals(slotCountBefore, onFxThread(controller.tarot::slotCount), description + ": число карт");
        assertEquals(
                deckCounterBefore,
                onFxThread(() -> controller.deckCounter.getText()),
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
        onFxThread(() -> {
            controller.appMenu().hide();
            findButton(scene, RESET_DECK_BUTTON_SELECTOR).fire();
            return null;
        });
        waitUntil(
                "стартовое состояние после сброса перед магическими кнопками",
                () -> onFxThread(() -> controller.tarot.phase() == TarotPhase.EMPTY
                && !controller.hasActiveReading()
                && russian
                            .deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE)
                            .equals(controller.deckCounter.getText())),
                SCENARIO_TIMEOUT_MS
        );
        waitForWelcomeText(controller, oracleText);
        forceLayout(scene);
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "магические кнопки главного окна");
        assertMainMagicButtons(scene, controller);
        assertClickOutsideMagicButtonsNotIntercepted(scene, controller);
        WritableImage mainMagicFrame = snapshot(scene);
        save(mainMagicFrame, outputDirectory.resolve("16-magic-main.png"));
        assertHasContent(mainMagicFrame, "магические кнопки главного окна");

        onFxThread(() -> {
            if (controller.magicButtonCenter(6).isPresent()) {
                throw new IllegalStateException("На кнопке Меню не должно быть магической кнопки");
            }
            return null;
        });
        Point2D bottomBadgeBeforeResize = onFxThread(() -> controller.magicButtonCenter(0).orElseThrow());
        Stage mainStage = onFxThread(() -> {
            if (scene.getWindow() instanceof Stage stage) {
                return stage;
            }
            throw new IllegalStateException("Сцена UI smoke не привязана к окну");
        });
        onFxThread(() -> {
            mainStage.setWidth(SCENE_WIDTH - 140.0);
            mainStage.setHeight(SCENE_HEIGHT - 40.0);
            return null;
        });
        waitUntil(
                "окно уменьшено для пересчёта магических кнопок",
                () -> onFxThread(() -> scene.getWidth() < SCENE_WIDTH - 80.0
                && scene.getHeight() < SCENE_HEIGHT - 15.0),
                SCENARIO_TIMEOUT_MS
        );
        forceLayout(scene);
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "магические кнопки после изменения размера окна");
        assertMainMagicButtons(scene, controller);
        onFxThread(() -> {
            MagicButtonOverlay overlay = requiredMagicOverlay(controller);
            if (overlay.buttonCenter(6).isPresent()) {
                throw new IllegalStateException("Кнопка Меню не должна получать магическую кнопку после resize");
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
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "главные кнопки после восстановления размера окна");
        assertMainMagicButtons(scene, controller);

        double centerYBeforeBob = onFxThread(() -> controller.magicButtonCenter(0).orElseThrow().getY());
        Thread.sleep(MAGIC_BOB_DELAY_MS);
        double centerYAfterBob = onFxThread(() -> controller.magicButtonCenter(0).orElseThrow().getY());
        if (Math.abs(centerYAfterBob - centerYBeforeBob) < 0.05) {
            throw new IllegalStateException("Магическая кнопка не левитирует: y не изменился");
        }

        long clicksBeforeMagicMouseClick = countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        fireMagicButtonMouseClick(scene, controller, 2);
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        assertEquals(
                clicksBeforeMagicMouseClick + 1,
                countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "клик по магической кнопке запускает ровно одно действие без двойного звука"
        );
        waitForMagicTargets(controller, 3, THREE_CARD_MAGIC_SLOTS, "кнопки над обложками трёх карт");
        onFxThread(() -> {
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
        WritableImage cardMagicFrame = snapshot(scene);
        save(cardMagicFrame, outputDirectory.resolve("16-magic-cards.png"));
        assertHasContent(cardMagicFrame, "магические кнопки над обложками карт");

        onFxThread(() -> {
            controller.settingsMenu.requestFocus();
            return null;
        });
        waitForFocus(scene, controller.settingsMenu, "фокус вне поля ввода перед магической клавишей");
        long picksBeforeMagicKey = countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT);
        long flipsBeforeMagicKey = countEvents(soundEffects, RecordingSoundEffects.CARD_FLIP_EVENT);
        fireSceneKey(scene, KeyCode.DIGIT2, false);
        waitUntil(
                "во время переворота кнопки остаются над оставшимися обложками",
                () -> onFxThread(() -> {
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
                SCENARIO_TIMEOUT_MS
        );
        long picksDuringReveal = countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT);
        fireSceneKey(scene, KeyCode.DIGIT3, false);
        assertEquals(
                picksDuringReveal,
                countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT),
                "магическая клавиша во время переворота не выбирает другую обложку"
        );
        waitForRevealedAndAwaiting(controller, 1);
        waitUntil(
                "подпись позиции после выбора средней карты",
                () -> positionLabels(scene).size() == 1,
                SCENARIO_TIMEOUT_MS
        );
        assertEquals(
                picksBeforeMagicKey + 1,
                countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT),
                "магическая клавиша выбирает карту одним действием"
        );
        assertEquals(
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
        fireSceneKey(scene, KeyCode.DIGIT3, false);
        waitForRevealedAndAwaiting(controller, 2);
        waitForMagicTargets(controller, 1, List.of(0), "после выбора правой карты остаётся слот 0");
        fireSceneKey(scene, KeyCode.DIGIT1, false);
        waitUntil(
                "завершение расклада тремя магическими клавишами",
                () -> onFxThread(() -> controller.tarot.phase() == TarotPhase.COMPLETE),
                SCENARIO_TIMEOUT_MS
        );
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "главный контекст после завершения расклада");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 3, FULL_DECK_SIZE),
                "счётчик после завершённого расклада магическими клавишами"
        );

        long clicksBeforeKeyboardSpread = countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        fireSceneKey(scene, KeyCode.DIGIT3, false);
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        assertEquals(
                clicksBeforeKeyboardSpread + 1,
                countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "магическая клавиша запускает расклад без двойного звука"
        );
        waitForMagicTargets(controller, 3, THREE_CARD_MAGIC_SLOTS, "обложки перед отменой гадания");
        long picksBeforeCancel = countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT);
        fireMagicButtonMouseClick(scene, controller, 0);
        waitForRevealedAndAwaiting(controller, 0);
        assertEquals(
                picksBeforeCancel + 1,
                countEvents(soundEffects, RecordingSoundEffects.CARD_PICK_EVENT),
                "клик по магической кнопке обложки выбирает карту без двойного действия"
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 4, FULL_DECK_SIZE),
                "счётчик перед отменой активного гадания"
        );
        fireSceneKey(scene, KeyCode.ESCAPE, false);
        waitUntil(
                "отмена активного гадания по ESC",
                () -> onFxThread(() -> !controller.hasActiveReading()
                && controller.tarot.phase() == TarotPhase.EMPTY
                && controller.tarot.slotCount() == 0),
                SCENARIO_TIMEOUT_MS
        );
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "главные кнопки после отмены гадания");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 4, FULL_DECK_SIZE),
                "отмена гадания не сбрасывает колоду"
        );
        onFxThread(() -> {
            assertEquals("", controller.card.getText(), "область карт очищена отменой");
            assertEquals("", controller.prediction.getText(), "предсказание очищено отменой");
            assertEquals("", controller.questionField.getText(), "поле вопроса очищено отменой");
            assertEquals(
                    russian.questionPlaceholder(),
                    controller.questionField.getPromptText(),
                    "подсказка вопроса сброшена"
            );
            return null;
        });
        waitForWelcomeText(controller, oracleText);
        Thread.sleep(CANCEL_STALE_CALLBACK_DELAY_MS);
        onFxThread(() -> {
            assertEquals("", controller.card.getText(), "запоздавший колбэк не вернул название карты после отмены");
            assertEquals("", controller.prediction.getText(), "запоздавший колбэк не вернул предсказание после отмены");
            assertEquals(TarotPhase.EMPTY, controller.tarot.phase(), "фаза сцены карт после отмены");
            return null;
        });

        fireSceneKey(scene, KeyCode.DIGIT1, false);
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        waitForMagicTargets(controller, 1, List.of(0), "обложка нового расклада после отмены");
        fireSceneKey(scene, KeyCode.DIGIT1, false);
        waitUntil(
                "завершение нового расклада после отмены",
                () -> onFxThread(() -> controller.tarot.phase() == TarotPhase.COMPLETE),
                SCENARIO_TIMEOUT_MS
        );
        assertNonBlank(onFxThread(() -> controller.card.getText()), "карта после отмены и нового расклада");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 5, FULL_DECK_SIZE),
                "новый расклад после отмены вытянул ровно одну карту"
        );
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "главный контекст перед меню");

        fireSceneKey(scene, KeyCode.ESCAPE, false);
        waitUntil(
                "меню открыто по ESC в главном окне",
                () -> onFxThread(() -> controller.appMenu().isOpen()),
                SCENARIO_TIMEOUT_MS
        );
        forceLayout(scene);
        waitForMagicTargets(controller, 0, List.of(), "в открытом меню нет магических кнопок");
        onFxThread(() -> {
            MagicButtonOverlay overlay = requiredMagicOverlay(controller);
            if (overlay.buttonCenter(6).isPresent()) {
                throw new IllegalStateException("Кнопка Меню не должна получать магическую кнопку");
            }
            return null;
        });
        List<Button> itemButtons = onFxThread(() -> controller.appMenu().itemButtons());
        waitForFocus(scene, itemButtons.get(0), "фокус на первом пункте открытого меню");
        fireSceneKey(scene, KeyCode.DOWN, false);
        waitForFocus(scene, itemButtons.get(1), "стрелка вниз перевела фокус на пункт Выход");
        fireSceneKey(scene, KeyCode.UP, false);
        waitForFocus(scene, itemButtons.get(0), "стрелка вверх вернула фокус на пункт Настройки");
        for (int step = 0; step < 4; step++) {
            fireSceneKey(scene, KeyCode.DOWN, false);
        }
        waitForFocus(scene, itemButtons.get(4), "стрелки вниз дошли до пункта Email");
        WritableImage classicMenuFrame = snapshot(scene);
        save(classicMenuFrame, outputDirectory.resolve("16-menu-classic.png"));
        assertHasContent(classicMenuFrame, "классическое меню без магических кнопок");
        int openedLinksBeforeKeyboardLink = linkOpenerRecorder.openedLocations().size();
        long clicksBeforeKeyboardLink = countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        fireSceneKey(scene, KeyCode.ENTER, false);
        waitUntil(
                "меню закрыто после выбора ссылки классической клавиатурной навигацией",
                () -> onFxThread(() -> !controller.appMenu().isOpen()),
                SCENARIO_TIMEOUT_MS
        );
        assertEquals(
                openedLinksBeforeKeyboardLink + 1,
                linkOpenerRecorder.openedLocations().size(),
                "клавиатурная навигация открыла ровно одну ссылку"
        );
        assertEquals(
                ExternalLink.EMAIL.url(),
                linkOpenerRecorder.openedLocations().getLast(),
                "клавиатурная навигация выбрала пункт Email"
        );
        assertEquals(
                clicksBeforeKeyboardLink + 1,
                countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "выбор пункта меню клавиатурой вызвал один звук клика"
        );
        waitForFocus(scene, controller.settingsMenu, "фокус возвращён кнопке меню после выбора ссылки");
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "главный контекст после выбора ссылки");

        fireSceneKey(scene, KeyCode.ESCAPE, false);
        waitUntil(
                "меню открыто перед закрытием по ESC",
                () -> onFxThread(() -> controller.appMenu().isOpen()),
                SCENARIO_TIMEOUT_MS
        );
        waitForMagicTargets(controller, 0, List.of(), "в меню перед закрытием по ESC нет магических кнопок");
        fireSceneKey(scene, KeyCode.ESCAPE, false);
        waitUntil("меню закрыто по ESC", () -> onFxThread(() -> !controller.appMenu().isOpen()), SCENARIO_TIMEOUT_MS);
        waitForFocus(scene, controller.settingsMenu, "фокус возвращён кнопке меню после ESC");
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "главный контекст после закрытия меню");

        onFxThread(() -> {
            controller.settingsMenu.requestFocus();
            return null;
        });
        waitForFocus(scene, controller.settingsMenu, "фокус на кнопке меню перед TAB");
        fireSceneKey(scene, KeyCode.TAB, false);
        waitForFocus(scene, controller.fullDeckOneButton, "TAB перевёл фокус на первую кнопку");
        fireSceneKey(scene, KeyCode.TAB, true);
        waitForFocus(scene, controller.settingsMenu, "SHIFT+TAB вернул фокус на кнопку меню");
        for (int step = 0; step < 5; step++) {
            fireSceneKey(scene, KeyCode.TAB, false);
        }
        waitForFocus(scene, controller.resetDeckButton, "TAB дошли до кнопки сброса колоды");
        fireSceneKey(scene, KeyCode.TAB, false);
        waitForFocus(scene, controller.questionField, "TAB перевёл фокус в поле вопроса");
        fireSceneKey(scene, KeyCode.TAB, false);
        waitForFocus(scene, controller.settingsMenu, "TAB циклически вернул фокус на кнопку меню");
        fireSceneKey(scene, KeyCode.TAB, true);
        waitForFocus(scene, controller.questionField, "SHIFT+TAB циклически вернул фокус в поле вопроса");

        onFxThread(() -> {
            controller.questionField.clear();
            return null;
        });
        long clicksBeforeQuestionDigit = countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        fireKeyPressAt(controller.questionField, KeyCode.DIGIT2, false);
        onFxThread(() -> {
            Event.fireEvent(
                    controller.questionField,
                    new KeyEvent(KeyEvent.KEY_TYPED, "2", "2", KeyCode.UNDEFINED, false, false, false, false)
            );
            return null;
        });
        assertEquals("2", onFxThread(() -> controller.questionField.getText()), "цифра вводится в поле вопроса");
        assertEquals(
                clicksBeforeQuestionDigit,
                countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "магическая клавиша в поле вопроса не запускает действие"
        );
        onFxThread(() -> {
            controller.questionField.setText(QUESTION);
            controller.questionField.requestFocus();
            controller.questionField.positionCaret(controller.questionField.getText().length());
            return null;
        });
        waitForFocus(scene, controller.questionField, "фокус в поле вопроса перед ENTER");
        fireKeyPressAt(controller.questionField, KeyCode.ENTER, false);
        waitUntil(
                "ENTER в поле вопроса отправил вопрос",
                () -> onFxThread(() -> controller.hasActiveReading()),
                SCENARIO_TIMEOUT_MS
        );
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        fireSceneKey(scene, KeyCode.ESCAPE, false);
        waitUntil(
                "отмена вопроса по ESC",
                () -> onFxThread(() -> !controller.hasActiveReading()
                && controller.tarot.phase() == TarotPhase.EMPTY),
                SCENARIO_TIMEOUT_MS
        );
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "главный контекст после отмены вопроса");

        onFxThread(() -> {
            controller.settingsMenu.requestFocus();
            return null;
        });
        fireSceneKey(scene, KeyCode.ESCAPE, false);
        waitUntil(
                "меню открыто перед открытием настроек клавиатурой",
                () -> onFxThread(() -> controller.appMenu().isOpen()),
                SCENARIO_TIMEOUT_MS
        );
        forceLayout(scene);
        waitForMagicTargets(controller, 0, List.of(), "в меню перед открытием настроек нет магических кнопок");
        List<Button> menuItemsForSettings = onFxThread(() -> controller.appMenu().itemButtons());
        waitForFocus(scene, menuItemsForSettings.get(0), "фокус на пункте Настройки перед ENTER");
        long clicksBeforeMenuSettings = countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        fireSceneKey(scene, KeyCode.ENTER, false);
        waitUntil(
                "окно настроек открыто клавишей подтверждения пункта Настройки",
                () -> onFxThread(() -> controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
        );
        assertEquals(
                clicksBeforeMenuSettings + 1,
                countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                "выбор пункта Настройки клавиатурой вызвал один звук"
        );
        waitForMagicTargets(controller, 0, List.of(), "окно настроек скрывает магические кнопки главного окна");
        onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            return null;
        });
        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        pressSettingsKey(controller, KeyCode.Q);
        KeyBindings rebound = KeyBindings.defaults().withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        assertEquals(rebound, isolatedKeyBindingsPreferences.load(), "новая клавиша магического слота сохранена");
        onFxThread(() -> {
            assertEquals(rebound, controller.keyBindings(), "новая раскладка применена сразу");
            return null;
        });
        pressSettingsKey(controller, KeyCode.ESCAPE);
        waitUntil(
                "окно настроек закрыто после переназначения клавиши",
                () -> onFxThread(() -> !controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
        );
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "главный контекст после закрытия окна настроек");
        onFxThread(() -> {
            MagicButtonOverlay overlay = requiredMagicOverlay(controller);
            assertEquals(
                    "Q",
                    overlay.buttonSymbol(0).orElseThrow(),
                    "символ магической кнопки обновился после переназначения"
            );
            return null;
        });
        long clicksBeforeOldKey = countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT);
        fireSceneKey(scene, KeyCode.DIGIT1, false);
        Thread.sleep(PRESS_SETTLE_DELAY_MS);
        onFxThread(() -> {
            assertEquals(false, controller.hasActiveReading(), "старая клавиша магического слота освобождена");
            assertEquals(
                    clicksBeforeOldKey,
                    countEvents(soundEffects, RecordingSoundEffects.UI_CLICK_EVENT),
                    "старая клавиша не запускает действие"
            );
            return null;
        });
        fireSceneKey(scene, KeyCode.Q, false);
        waitUntil(
                "новая клавиша магического слота запустила расклад",
                () -> onFxThread(() -> controller.hasActiveReading()),
                SCENARIO_TIMEOUT_MS
        );
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        fireSceneKey(scene, KeyCode.ESCAPE, false);
        waitUntil(
                "отмена расклада после проверки новой клавиши",
                () -> onFxThread(() -> !controller.hasActiveReading()
                && controller.tarot.phase() == TarotPhase.EMPTY),
                SCENARIO_TIMEOUT_MS
        );
        onFxThread(() -> {
            controller.onKeyBindingsChanged(KeyBindings.defaults());
            return null;
        });
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "главный контекст после сброса раскладки клавиш");
        onFxThread(() -> {
            MagicButtonOverlay overlay = requiredMagicOverlay(controller);
            assertEquals("1", overlay.buttonSymbol(0).orElseThrow(), "символ кнопки вернулся после сброса раскладки");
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
        onFxThread(() -> {
            controller.onKeyBindingsChanged(focusOnFunctionKey);
            controller.menuTrigger().requestFocus();
            return null;
        });
        waitForFocus(scene, controller.menuTrigger(), "фокус на кнопке Меню перед переназначенным TAB");
        fireSceneKey(scene, KeyCode.TAB, false);
        Thread.sleep(PRESS_SETTLE_DELAY_MS);
        onFxThread(() -> {
            assertEquals(
                    controller.menuTrigger(),
                    scene.getFocusOwner(),
                    "старый TAB не переводит фокус после переназначения перехода фокуса на F1"
            );
            return null;
        });
        fireSceneKey(scene, KeyCode.TAB, true);
        Thread.sleep(PRESS_SETTLE_DELAY_MS);
        onFxThread(() -> {
            assertEquals(
                    controller.menuTrigger(),
                    scene.getFocusOwner(),
                    "старый SHIFT+TAB не переводит фокус после переназначения перехода фокуса на F1"
            );
            return null;
        });
        fireSceneKey(scene, KeyCode.F1, false);
        waitForFocus(scene, controller.fullDeckOneButton, "F1 перевёл фокус на первую кнопку");
        fireSceneKey(scene, KeyCode.F1, true);
        waitForFocus(scene, controller.menuTrigger(), "SHIFT+F1 вернул фокус на кнопку Меню");

        KeyBindings confirmOnFunctionKey = KeyBindings.defaults().withKey(KeyBindingAction.CONFIRM, KeyCode.F2);
        onFxThread(() -> {
            controller.onKeyBindingsChanged(confirmOnFunctionKey);
            controller.fullDeckOneButton.requestFocus();
            return null;
        });
        waitForFocus(scene, controller.fullDeckOneButton, "фокус на кнопке перед проверкой старого ENTER");
        fireKeyPressAt(controller.fullDeckOneButton, KeyCode.ENTER, false);
        Thread.sleep(PRESS_SETTLE_DELAY_MS);
        onFxThread(() -> {
            assertEquals(
                    false,
                    controller.hasActiveReading(),
                    "старый ENTER не активирует кнопку после переназначения подтверждения на F2"
            );
            assertEquals(TarotPhase.EMPTY, controller.tarot.phase(), "старый ENTER не запускает расклад");
            return null;
        });
        fireSceneKey(scene, KeyCode.F2, false);
        waitUntil(
                "F2 активировал кнопку подтверждения",
                () -> onFxThread(() -> controller.hasActiveReading()),
                SCENARIO_TIMEOUT_MS
        );
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        fireSceneKey(scene, KeyCode.ESCAPE, false);
        waitUntil(
                "отмена расклада после проверки F2",
                () -> onFxThread(() -> !controller.hasActiveReading()
                && controller.tarot.phase() == TarotPhase.EMPTY),
                SCENARIO_TIMEOUT_MS
        );
        onFxThread(() -> {
            controller.onKeyBindingsChanged(KeyBindings.defaults());
            return null;
        });
        assertEquals(
                KeyBindings.defaults(),
                isolatedKeyBindingsPreferences.load(),
                "раскладка по умолчанию восстановлена после проверки F1 и F2"
        );
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "главный контекст после проверки F1 и F2");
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
        assertEquals(
                defaults,
                isolatedKeyBindingsPreferences.load(),
                "раскладка клавиш по умолчанию перед сценарием окна настроек"
        );
        assertEquals(
                GraphicsSettings.defaults(),
                isolatedGraphicsPreferences.load(),
                "настройки графики по умолчанию перед сценарием окна настроек"
        );
        openSettingsWindowViaMenu(controller);
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            assertEquals(true, settingsWindow.isShowing(), "окно настроек открыто для магического сценария");
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            if (overlay == null) {
                throw new IllegalStateException("Слой магических кнопок окна настроек не создан");
            }
            assertEquals(
                    settingsWindow.scene(),
                    overlay.canvas().getScene(),
                    "Canvas магических кнопок привязан к сцене окна настроек"
            );
            if (!(settingsWindow.scene().getRoot() instanceof Pane rootPane)
                    || !rootPane.getChildren().contains(overlay.canvas())) {
                throw new IllegalStateException("Canvas магических кнопок добавлен в корень сцены окна настроек");
            }
            return null;
        });
        selectLanguage(controller, InterfaceLanguage.RU);
        assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "русский язык перед сценарием магических кнопок настроек"
        );
        onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.SOUND);
            return null;
        });
        waitForSettingsMagicSlots(controller, List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9), "магические кнопки вкладки Звук");
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            forceSettingsLayoutInFx(settingsWindow);
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            assertSettingsTabGeometryInFx(settingsWindow, overlay, List.of(0, 1, 2, 3), "Звук");
            assertSettingsSymbolsInFx(overlay, defaults, List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9), "Звук");
            assertSettingsControlGeometryInFx(
                    settingsWindow,
                    overlay,
                    List.of(4, 5, 6, 7, 8, 9),
                    List.of(
                            THEME_ITEM_ID_PREFIX + MusicTheme.NOCTURNAL_RITUAL.code(),
                            THEME_ITEM_ID_PREFIX + MusicTheme.FORTUNE_TELLERS_CHAMBER.code(),
                            MUSIC_VOLUME_SLIDER_ID,
                            SFX_VOLUME_SLIDER_ID,
                            MUTE_ITEM_ID,
                            ORACLE_SPEECH_ITEM_ID
                    ),
                    "Звук"
            );
            return null;
        });

        Scene settingsScene = controller.settingsWindow().scene();
        Node soundTabHeader = onFxThread(() -> controller.settingsWindow().tabHeader(SettingsTab.SOUND));
        Node graphicsTabHeader = onFxThread(() -> controller.settingsWindow().tabHeader(SettingsTab.GRAPHICS));
        onFxThread(() -> {
            controller.settingsWindow().tabPane().requestFocus();
            return null;
        });
        fireSettingsKey(controller, KeyCode.TAB, false);
        waitForFocus(settingsScene, soundTabHeader, "TAB перевёл фокус на вкладку Звук");
        assertEquals(true, onFxThread(soundTabHeader::isFocused), "вкладка Звук показывает видимый фокус");
        fireSettingsKey(controller, KeyCode.TAB, false);
        waitForFocus(settingsScene, graphicsTabHeader, "TAB перевёл фокус на вкладку Графика");
        fireSettingsKey(controller, KeyCode.TAB, true);
        waitForFocus(settingsScene, soundTabHeader, "SHIFT+TAB вернул фокус на вкладку Звук");
        fireSettingsKey(controller, KeyCode.TAB, false);
        waitForFocus(settingsScene, graphicsTabHeader, "TAB снова перевёл фокус на вкладку Графика");
        fireSettingsKey(controller, KeyCode.ENTER, false);
        waitUntil(
                "CONFIRM выбрал вкладку Графика",
                () -> onFxThread(() -> controller.settingsWindow().tabPane().getSelectionModel().getSelectedIndex() == SettingsTab.GRAPHICS.ordinal()),
                SCENARIO_TIMEOUT_MS
        );
        waitForSettingsMagicSlots(controller, List.of(0, 1, 2, 3, 4), "магические кнопки вкладки Графика");

        fireSettingsMagicButtonMouseClick(controller, 3);
        waitUntil(
                "клик по магической кнопке выбрал вкладку Приложение",
                () -> onFxThread(() -> controller.settingsWindow().tabPane().getSelectionModel().getSelectedIndex() == SettingsTab.APPLICATION.ordinal()),
                SCENARIO_TIMEOUT_MS
        );
        waitForSettingsMagicSlots(controller, List.of(0, 1, 2, 3, 4, 5), "магические кнопки вкладки Приложение");
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            forceSettingsLayoutInFx(settingsWindow);
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            assertSettingsTabGeometryInFx(settingsWindow, overlay, List.of(0, 1, 2, 3), "Приложение");
            assertSettingsControlGeometryInFx(
                    settingsWindow,
                    overlay,
                    List.of(4, 5),
                    List.of(
                            LANGUAGE_ITEM_ID_PREFIX + InterfaceLanguage.RU.code(),
                            LANGUAGE_ITEM_ID_PREFIX + InterfaceLanguage.EN.code()
                    ),
                    "Приложение"
            );
            assertSettingsSymbolsInFx(overlay, defaults, List.of(0, 1, 2, 3, 4, 5), "Приложение");
            return null;
        });

        fireSettingsKey(controller, KeyCode.DIGIT6, false);
        assertEquals(
                InterfaceLanguage.EN,
                isolatedLanguagePreferences.load(),
                "английский выбран магической клавишей в окне настроек"
        );
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            forceSettingsLayoutInFx(settingsWindow);
            assertEquals(
                    true,
                    settingsRadioButtonInFx(controller, LANGUAGE_ITEM_ID_PREFIX + InterfaceLanguage.EN.code()).isSelected(),
                    "активна английская радиокнопка"
            );
            assertSettingsWindowLabelsInFx(controller, english, "английский из магической клавиши");
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            assertSettingsTabGeometryInFx(settingsWindow, overlay, List.of(0, 1, 2, 3), "EN");
            assertSettingsControlGeometryInFx(
                    settingsWindow,
                    overlay,
                    List.of(4, 5),
                    List.of(
                            LANGUAGE_ITEM_ID_PREFIX + InterfaceLanguage.RU.code(),
                            LANGUAGE_ITEM_ID_PREFIX + InterfaceLanguage.EN.code()
                    ),
                    "EN"
            );
            assertSettingsSymbolsInFx(overlay, defaults, List.of(0, 1, 2, 3, 4, 5), "EN");
            return null;
        });
        fireSettingsKey(controller, KeyCode.DIGIT5, false);
        assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "русский возвращён магической клавишей в окне настроек"
        );
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            forceSettingsLayoutInFx(settingsWindow);
            assertSettingsWindowLabelsInFx(controller, russian, "русский после английского");
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            assertSettingsTabGeometryInFx(settingsWindow, overlay, List.of(0, 1, 2, 3), "RU");
            assertSettingsControlGeometryInFx(
                    settingsWindow,
                    overlay,
                    List.of(4, 5),
                    List.of(
                            LANGUAGE_ITEM_ID_PREFIX + InterfaceLanguage.RU.code(),
                            LANGUAGE_ITEM_ID_PREFIX + InterfaceLanguage.EN.code()
                    ),
                    "RU"
            );
            return null;
        });

        fireSettingsMagicButtonMouseClick(controller, 0);
        waitForSettingsMagicSlots(controller, List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9), "возврат на вкладку Звук");
        fireSettingsKey(controller, KeyCode.DIGIT6, false);
        onFxThread(() -> {
            assertEquals(
                    true,
                    settingsRadioButtonInFx(
                            controller,
                            THEME_ITEM_ID_PREFIX + MusicTheme.FORTUNE_TELLERS_CHAMBER.code()
                    ).isSelected(),
                    "магическая клавиша выбрала музыкальную тему Комната гадалки"
            );
            assertEquals(
                    MusicTheme.FORTUNE_TELLERS_CHAMBER,
                    controller.soundSettings().musicTheme(),
                    "музыкальная тема применена сразу"
            );
            return null;
        });
        fireSettingsKey(controller, KeyCode.DIGIT5, false);
        onFxThread(() -> {
            assertEquals(
                    MusicTheme.NOCTURNAL_RITUAL,
                    controller.soundSettings().musicTheme(),
                    "магическая клавиша вернула музыкальную тему Ночной ритуал"
            );
            return null;
        });
        boolean mutedBefore = onFxThread(() -> controller.soundSettings().muted());
        fireSettingsKey(controller, KeyCode.DIGIT9, false);
        onFxThread(() -> {
            assertEquals(!mutedBefore, controller.soundSettings().muted(), "магическая клавиша переключила mute");
            assertEquals(
                    !mutedBefore,
                    settingsCheckBoxInFx(controller, MUTE_ITEM_ID).isSelected(),
                    "флажок mute отражает переключение"
            );
            return null;
        });
        fireSettingsKey(controller, KeyCode.DIGIT9, false);
        onFxThread(() -> {
            assertEquals(mutedBefore, controller.soundSettings().muted(), "mute возвращён магической клавишей");
            return null;
        });
        boolean speechBefore = onFxThread(() -> controller.soundSettings().oracleSpeechEnabled());
        fireSettingsKey(controller, KeyCode.DIGIT0, false);
        onFxThread(() -> {
            assertEquals(
                    !speechBefore,
                    controller.soundSettings().oracleSpeechEnabled(),
                    "магическая клавиша переключила речь Оракула"
            );
            assertEquals(
                    !speechBefore,
                    settingsCheckBoxInFx(controller, ORACLE_SPEECH_ITEM_ID).isSelected(),
                    "флажок речи Оракула отражает переключение"
            );
            return null;
        });
        fireSettingsKey(controller, KeyCode.DIGIT0, false);
        onFxThread(() -> {
            assertEquals(
                    speechBefore,
                    controller.soundSettings().oracleSpeechEnabled(),
                    "речь Оракула возвращена магической клавишей"
            );
            return null;
        });
        fireSettingsKey(controller, KeyCode.DIGIT7, false);
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            Slider slider = sliderInFx(controller, MUSIC_VOLUME_SLIDER_ID);
            assertEquals(
                    slider,
                    settingsWindow.scene().getFocusOwner(),
                    "магическая клавиша сфокусировала ползунок музыки"
            );
            double volumeBefore = slider.getValue();
            Event.fireEvent(
                    slider,
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.RIGHT, false, false, false, false)
            );
            double volumeAfter = slider.getValue();
            if (volumeAfter <= volumeBefore) {
                throw new IllegalStateException(
                        "Стрелка вправо не увеличила громкость музыки: " + volumeBefore + " -> " + volumeAfter
                );
            }
            assertEquals(
                    slider,
                    settingsWindow.scene().getFocusOwner(),
                    "после стрелки фокус остался на ползунке музыки"
            );
            slider.setValue(volumeBefore);
            return null;
        });

        fireSettingsKey(controller, KeyCode.DIGIT2, false);
        waitUntil(
                "магическая клавиша выбрала вкладку Графика",
                () -> onFxThread(() -> controller.settingsWindow().tabPane().getSelectionModel().getSelectedIndex() == SettingsTab.GRAPHICS.ordinal()),
                SCENARIO_TIMEOUT_MS
        );
        waitForSettingsMagicSlots(
                controller,
                List.of(0, 1, 2, 3, 4),
                "магические кнопки вкладки Графика после перехода"
        );
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            forceSettingsLayoutInFx(settingsWindow);
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            assertSettingsTabGeometryInFx(settingsWindow, overlay, List.of(0, 1, 2, 3), "Графика");
            assertSettingsControlGeometryInFx(
                    settingsWindow,
                    overlay,
                    List.of(4),
                    List.of(PARTICLES_TOGGLE_ID),
                    "Графика"
            );
            assertSettingsSymbolsInFx(overlay, defaults, List.of(0, 1, 2, 3, 4), "Графика");
            return null;
        });
        boolean particlesBefore = onFxThread(() -> controller.graphicsSettings().particlesEnabled());
        fireSettingsKey(controller, KeyCode.DIGIT5, false);
        boolean particlesToggled = !particlesBefore;
        onFxThread(() -> {
            assertEquals(
                    particlesToggled,
                    controller.graphicsSettings().particlesEnabled(),
                    "магическая клавиша переключила частицы"
            );
            assertEquals(
                    particlesToggled,
                    settingsCheckBoxInFx(controller, PARTICLES_TOGGLE_ID).isSelected(),
                    "флажок частиц отражает переключение"
            );
            return null;
        });
        assertEquals(
                new GraphicsSettings(particlesToggled),
                isolatedGraphicsPreferences.load(),
                "тумблер частиц из окна настроек сохранён"
        );
        fireSettingsKey(controller, KeyCode.DIGIT5, false);
        onFxThread(() -> {
            assertEquals(particlesBefore, controller.graphicsSettings().particlesEnabled(), "частицы возвращены");
            return null;
        });
        assertEquals(
                GraphicsSettings.defaults(),
                isolatedGraphicsPreferences.load(),
                "настройки графики вернулись к значениям по умолчанию"
        );

        fireSettingsKey(controller, KeyCode.DIGIT3, false);
        waitUntil(
                "магическая клавиша выбрала вкладку Управление",
                () -> onFxThread(() -> controller.settingsWindow().tabPane().getSelectionModel().getSelectedIndex() == SettingsTab.CONTROLS.ordinal()),
                SCENARIO_TIMEOUT_MS
        );
        waitForSettingsMagicSlots(
                controller,
                List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9),
                "магические кнопки вкладки Управление"
        );
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            forceSettingsLayoutInFx(settingsWindow);
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            assertSettingsTabGeometryInFx(settingsWindow, overlay, List.of(0, 1, 2, 3), "Управление");
            List<String> firstActionRowIds = new ArrayList<>();
            for (int actionIndex = 0; actionIndex < 6; actionIndex++) {
                firstActionRowIds.add(
                        SettingsWindow.CONTROLS_ROW_ID_PREFIX + KeyBindingAction.values()[actionIndex].code()
                );
            }
            assertSettingsControlGeometryInFx(
                    settingsWindow,
                    overlay,
                    List.of(4, 5, 6, 7, 8, 9),
                    firstActionRowIds,
                    "Управление"
            );
            assertSettingsSymbolsInFx(overlay, defaults, List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9), "Управление");
            return null;
        });

        fireSettingsKey(controller, KeyCode.DIGIT5, false);
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            assertEquals(
                    russian.keyBindingCapturePrompt(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_1).getText(),
                    "магическая клавиша запустила захват первой клавиши"
            );
            assertEquals(0, settingsWindow.magicButtonCount(), "магические кнопки скрыты в режиме захвата");
            return null;
        });
        fireSettingsKey(controller, KeyCode.Q, false);
        KeyBindings slotOneRebound = defaults.withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        assertEquals(slotOneRebound, controller.keyBindings(), "свободная клавиша назначена магической кнопкой");
        assertEquals(
                slotOneRebound,
                isolatedKeyBindingsPreferences.load(),
                "свободная клавиша из окна настроек сохранена"
        );
        waitForSettingsMagicSlots(controller, List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9), "кнопки после назначения Q");
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            assertEquals(
                    "Q",
                    controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_1).getText(),
                    "кнопка действия показывает новую клавишу Q"
            );
            assertEquals(
                    "Q",
                    settingsWindow.magicButtonSymbol(0).orElseThrow(),
                    "символ магической кнопки вкладки Звук обновился сразу"
            );
            return null;
        });

        fireSettingsKey(controller, KeyCode.DIGIT6, false);
        fireSettingsKey(controller, KeyCode.Q, false);
        onFxThread(() -> {
            assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.Q,
                    KeyBindingAction.MAGIC_SLOT_1,
                    "конфликт Q в окне настроек"
            );
            SettingsWindow settingsWindow = controller.settingsWindow();
            assertEquals(0, settingsWindow.magicButtonCount(), "магические кнопки скрыты при подтверждении конфликта");
            assertEquals(
                    settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_REPLACE_ID),
                    settingsWindow.scene().getFocusOwner(),
                    "фокус по умолчанию на кнопке Заменить"
            );
            return null;
        });
        fireSettingsKey(controller, KeyCode.ESCAPE, false);
        onFxThread(() -> {
            assertKeyBindingsControlsInFx(controller, russian, slotOneRebound, "ESC отменил конфликт");
            assertEquals(slotOneRebound, controller.keyBindings(), "отмена конфликта не изменила раскладку");
            assertEquals(true, controller.settingsWindow().isShowing(), "отмена конфликта не закрыла окно");
            return null;
        });
        waitForSettingsMagicSlots(
                controller,
                List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9),
                "кнопки вернулись после отмены конфликта"
        );
        Node slotTwoKeyButton = onFxThread(() -> controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_2));
        waitForFocus(settingsScene, slotTwoKeyButton, "фокус вернулся к действию после отмены конфликта");

        fireSettingsKey(controller, KeyCode.DIGIT6, false);
        fireSettingsKey(controller, KeyCode.Q, false);
        onFxThread(() -> {
            assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.Q,
                    KeyBindingAction.MAGIC_SLOT_1,
                    "конфликт Q перед заменой с клавиатуры"
            );
            assertEquals(
                    settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_REPLACE_ID),
                    controller.settingsWindow().scene().getFocusOwner(),
                    "фокус на кнопке Заменить перед TAB"
            );
            return null;
        });
        fireSettingsKey(controller, KeyCode.TAB, false);
        onFxThread(() -> {
            assertEquals(
                    settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_CANCEL_ID),
                    controller.settingsWindow().scene().getFocusOwner(),
                    "TAB перевёл фокус на кнопку Отмена"
            );
            return null;
        });
        fireSettingsKey(controller, KeyCode.TAB, true);
        onFxThread(() -> {
            assertEquals(
                    settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_REPLACE_ID),
                    controller.settingsWindow().scene().getFocusOwner(),
                    "SHIFT+TAB вернул фокус на кнопку Заменить"
            );
            return null;
        });
        fireSettingsKey(controller, KeyCode.ENTER, false);
        KeyBindings replaced = slotOneRebound.withReplacedKey(KeyBindingAction.MAGIC_SLOT_2, KeyCode.Q);
        assertEquals(replaced, controller.keyBindings(), "CONFIRM подтвердил замену конфликтующей клавиши");
        assertEquals(replaced, isolatedKeyBindingsPreferences.load(), "замена клавиши из окна настроек сохранена");
        waitForSettingsMagicSlots(
                controller,
                List.of(1, 2, 3, 4, 5, 6, 7, 8, 9),
                "кнопка действия без клавиши исчезла после замены"
        );
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            assertEquals(false, overlay.buttonCenter(0).isPresent(), "у действия без клавиши нет магической кнопки");
            assertSettingsSymbolsInFx(overlay, replaced, List.of(1, 2, 3, 4, 5, 6, 7, 8, 9), "после замены");
            assertEquals(
                    russian.keyBindingUnassigned(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_1).getText(),
                    "конфликтующее действие показывает Не назначено"
            );
            assertEquals(
                    "Q",
                    controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_2).getText(),
                    "источник замены показывает клавишу Q"
            );
            return null;
        });
        waitForFocus(settingsScene, slotTwoKeyButton, "фокус вернулся к источнику замены");

        Node resetButton = onFxThread(() -> settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID));
        focusSettingsNodeByTraversal(controller, resetButton, 20, "TAB дошёл до кнопки сброса по умолчанию");
        fireSettingsKey(controller, KeyCode.ENTER, false);
        assertEquals(defaults, controller.keyBindings(), "сброс раскладки через TAB и CONFIRM применён");
        assertEquals(defaults, isolatedKeyBindingsPreferences.load(), "сброс раскладки через клавиатуру сохранён");
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            assertEquals(
                    "1",
                    settingsWindow.magicButtonSymbol(0).orElseThrow(),
                    "символ вкладки Звук восстановлен после сброса"
            );
            assertEquals(
                    "2",
                    settingsWindow.magicButtonSymbol(1).orElseThrow(),
                    "символ вкладки Графика восстановлен после сброса"
            );
            assertKeyBindingsControlsInFx(controller, russian, defaults, "сброс по умолчанию через клавиатуру");
            return null;
        });
        Node firstKeyButton = onFxThread(() -> controlsKeyButtonInFx(controller, KeyBindingAction.MAGIC_SLOT_1));
        focusSettingsNodeByTraversal(controller, firstKeyButton, 10, "TAB от кнопки сброса вернулся к первому действию");
        waitForSettingsMagicSlots(
                controller,
                List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9),
                "кнопки восстановлены после сброса и прокрутки к началу"
        );
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            forceSettingsLayoutInFx(settingsWindow);
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            List<String> firstActionRowIds = new ArrayList<>();
            for (int actionIndex = 0; actionIndex < 6; actionIndex++) {
                firstActionRowIds.add(
                        SettingsWindow.CONTROLS_ROW_ID_PREFIX + KeyBindingAction.values()[actionIndex].code()
                );
            }
            assertSettingsControlGeometryInFx(
                    settingsWindow,
                    overlay,
                    List.of(4, 5, 6, 7, 8, 9),
                    firstActionRowIds,
                    "Управление после сброса"
            );
            assertSettingsSymbolsInFx(overlay, defaults, List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9), "после сброса");
            return null;
        });

        fireSettingsKey(controller, KeyCode.DIGIT4, false);
        waitUntil(
                "магическая клавиша выбрала вкладку Приложение перед сменой языка",
                () -> onFxThread(() -> controller.settingsWindow().tabPane().getSelectionModel().getSelectedIndex() == SettingsTab.APPLICATION.ordinal()),
                SCENARIO_TIMEOUT_MS
        );
        waitForSettingsMagicSlots(controller, List.of(0, 1, 2, 3, 4, 5), "кнопки вкладки Приложение перед сменой языка");
        fireSettingsKey(controller, KeyCode.DIGIT6, false);
        assertEquals(
                InterfaceLanguage.EN,
                isolatedLanguagePreferences.load(),
                "английский выбран магической клавишей перед проверкой подписей"
        );
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            forceSettingsLayoutInFx(settingsWindow);
            assertSettingsWindowLabelsInFx(controller, english, "английские подписи и вкладки окна настроек");
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            assertSettingsTabGeometryInFx(settingsWindow, overlay, List.of(0, 1, 2, 3), "EN после смены языка");
            assertSettingsControlGeometryInFx(
                    settingsWindow,
                    overlay,
                    List.of(4, 5),
                    List.of(
                            LANGUAGE_ITEM_ID_PREFIX + InterfaceLanguage.RU.code(),
                            LANGUAGE_ITEM_ID_PREFIX + InterfaceLanguage.EN.code()
                    ),
                    "EN после смены языка"
            );
            assertSettingsSymbolsInFx(overlay, defaults, List.of(0, 1, 2, 3, 4, 5), "EN после смены языка");
            return null;
        });
        fireSettingsKey(controller, KeyCode.DIGIT5, false);
        assertEquals(
                InterfaceLanguage.RU,
                isolatedLanguagePreferences.load(),
                "русский возвращён после проверки английских подписей"
        );
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            forceSettingsLayoutInFx(settingsWindow);
            assertSettingsWindowLabelsInFx(controller, russian, "русские подписи после возврата языка");
            return null;
        });

        double originalSceneWidth = onFxThread(() -> controller.settingsWindow().scene().getWidth());
        double originalSceneHeight = onFxThread(() -> controller.settingsWindow().scene().getHeight());
        onFxThread(() -> {
            Stage settingsStage = controller.settingsWindow().stage();
            settingsStage.setWidth(860.0);
            settingsStage.setHeight(680.0);
            return null;
        });
        waitUntil(
                "окно настроек увеличилось",
                () -> onFxThread(() -> controller.settingsWindow().scene().getWidth() > originalSceneWidth + 100.0),
                SCENARIO_TIMEOUT_MS
        );
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            forceSettingsLayoutInFx(settingsWindow);
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            assertSettingsTabGeometryInFx(settingsWindow, overlay, List.of(0, 1, 2, 3), "увеличенное окно");
            assertSettingsControlGeometryInFx(
                    settingsWindow,
                    overlay,
                    List.of(4, 5),
                    List.of(
                            LANGUAGE_ITEM_ID_PREFIX + InterfaceLanguage.RU.code(),
                            LANGUAGE_ITEM_ID_PREFIX + InterfaceLanguage.EN.code()
                    ),
                    "увеличенное окно"
            );
            assertSettingsSymbolsInFx(overlay, defaults, List.of(0, 1, 2, 3, 4, 5), "увеличенное окно");
            return null;
        });
        fireSettingsKey(controller, KeyCode.DIGIT1, false);
        waitForSettingsMagicSlots(
                controller,
                List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9),
                "кнопки вкладки Звук перед уменьшением окна"
        );
        onFxThread(() -> {
            controller.settingsWindow().stage().setHeight(440.0);
            return null;
        });
        waitUntil(
                "окно настроек уменьшилось по высоте",
                () -> onFxThread(() -> controller.settingsWindow().scene().getHeight() < originalSceneHeight - 50.0),
                SCENARIO_TIMEOUT_MS
        );
        waitUntil(
                "часть нижних кнопок вкладки Звук скрыта на минимальной высоте",
                () -> onFxThread(() -> {
                    SettingsWindow settingsWindow = controller.settingsWindow();
                    return settingsWindow.magicButtonCount() < 10 && settingsWindow.magicButtonCount() >= 4;
                }),
                SCENARIO_TIMEOUT_MS
        );
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            forceSettingsLayoutInFx(settingsWindow);
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            List<Integer> visibleSlots = overlay.visibleSlotIndices();
            List<Integer> visibleTabSlots = new ArrayList<>();
            List<Integer> visibleControlSlots = new ArrayList<>();
            List<String> visibleControlNodes = new ArrayList<>();
            List<String> soundControlNodes = List.of(
                    THEME_ITEM_ID_PREFIX + MusicTheme.NOCTURNAL_RITUAL.code(),
                    THEME_ITEM_ID_PREFIX + MusicTheme.FORTUNE_TELLERS_CHAMBER.code(),
                    MUSIC_VOLUME_SLIDER_ID,
                    SFX_VOLUME_SLIDER_ID,
                    MUTE_ITEM_ID,
                    ORACLE_SPEECH_ITEM_ID
            );
            for (int slotIndex : visibleSlots) {
                if (slotIndex < SETTINGS_TAB_TARGET_COUNT) {
                    visibleTabSlots.add(slotIndex);
                } else {
                    visibleControlSlots.add(slotIndex);
                    visibleControlNodes.add(soundControlNodes.get(slotIndex - SETTINGS_TAB_TARGET_COUNT));
                }
            }
            assertSettingsTabGeometryInFx(settingsWindow, overlay, visibleTabSlots, "уменьшенное окно");
            assertSettingsControlGeometryInFx(
                    settingsWindow,
                    overlay,
                    visibleControlSlots,
                    visibleControlNodes,
                    "уменьшенное окно"
            );
            assertSettingsSymbolsInFx(overlay, defaults, visibleSlots, "уменьшенное окно");
            return null;
        });
        onFxThread(() -> {
            Stage settingsStage = controller.settingsWindow().stage();
            settingsStage.setWidth(680.0);
            settingsStage.setHeight(620.0);
            return null;
        });
        waitUntil("окно настроек восстановило исходный размер", () -> onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            return Math.abs(settingsWindow.scene().getWidth() - originalSceneWidth) <= LAYOUT_TOLERANCE_PIXELS
                    && Math.abs(settingsWindow.scene().getHeight() - originalSceneHeight) <= LAYOUT_TOLERANCE_PIXELS;
        }), SCENARIO_TIMEOUT_MS);
        waitForSettingsMagicSlots(
                controller,
                List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9),
                "кнопки вернулись после восстановления размера окна"
        );
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            forceSettingsLayoutInFx(settingsWindow);
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            assertSettingsTabGeometryInFx(settingsWindow, overlay, List.of(0, 1, 2, 3), "восстановленный размер");
            assertSettingsControlGeometryInFx(
                    settingsWindow,
                    overlay,
                    List.of(4, 5, 6, 7, 8, 9),
                    List.of(
                            THEME_ITEM_ID_PREFIX + MusicTheme.NOCTURNAL_RITUAL.code(),
                            THEME_ITEM_ID_PREFIX + MusicTheme.FORTUNE_TELLERS_CHAMBER.code(),
                            MUSIC_VOLUME_SLIDER_ID,
                            SFX_VOLUME_SLIDER_ID,
                            MUTE_ITEM_ID,
                            ORACLE_SPEECH_ITEM_ID
                    ),
                    "восстановленный размер"
            );
            assertSettingsSymbolsInFx(
                    overlay,
                    defaults,
                    List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9),
                    "восстановленный размер"
            );
            return null;
        });

        fireSettingsKey(controller, KeyCode.DIGIT3, false);
        waitForSettingsMagicSlots(
                controller,
                List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9),
                "кнопки вкладки Управление перед переназначением Назад"
        );
        Node backKeyButton = onFxThread(() -> controlsKeyButtonInFx(controller, KeyBindingAction.BACK));
        focusSettingsNodeByTraversal(controller, backKeyButton, 30, "TAB дошёл до действия Назад");
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            forceSettingsLayoutInFx(settingsWindow);
            Node scrollPane = settingsWindow.findNodeById(SettingsWindow.CONTROLS_SCROLL_ID);
            Node viewport = scrollPane == null ? null : scrollPane.lookup(".viewport");
            if (viewport == null) {
                throw new IllegalStateException("Не найдена видимая область списка управления клавишами");
            }
            if (!settingsNodeBounds(backKeyButton).intersects(settingsNodeBounds(viewport))) {
                throw new IllegalStateException("Фокус на действии Назад не прокрутил список управления клавишами");
            }
            return null;
        });
        fireSettingsKey(controller, KeyCode.ENTER, false);
        onFxThread(() -> {
            assertEquals(
                    russian.keyBindingCapturePrompt(),
                    controlsKeyButtonInFx(controller, KeyBindingAction.BACK).getText(),
                    "CONFIRM запустил захват клавиши Назад"
            );
            assertEquals(0, controller.settingsWindow().magicButtonCount(), "кнопки скрыты при захвате Назад");
            return null;
        });
        fireSettingsKey(controller, KeyCode.B, false);
        KeyBindings backRebound = defaults.withKey(KeyBindingAction.BACK, KeyCode.B);
        assertEquals(backRebound, controller.keyBindings(), "новая клавиша Назад назначена");
        assertEquals(backRebound, isolatedKeyBindingsPreferences.load(), "новая клавиша Назад сохранена");
        onFxThread(() -> {
            assertEquals(
                    "B",
                    controlsKeyButtonInFx(controller, KeyBindingAction.BACK).getText(),
                    "кнопка Назад показывает новую клавишу B"
            );
            return null;
        });
        fireSettingsKey(controller, KeyCode.ESCAPE, false);
        onFxThread(() -> {
            assertEquals(
                    true,
                    controller.settingsWindow().isShowing(),
                    "старая ESC больше не закрывает окно настроек после переназначения Назад"
            );
            return null;
        });
        fireSettingsKey(controller, KeyCode.B, false);
        waitUntil(
                "окно настроек закрыто новой клавишей Назад",
                () -> onFxThread(() -> !controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
        );
        onFxThread(() -> {
            assertEquals(
                    0,
                    controller.settingsWindow().magicButtonCount(),
                    "скрытое окно настроек не рисует магические кнопки"
            );
            return null;
        });
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "главные магические кнопки после закрытия по новой Назад");
        waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после новой клавиши Назад");

        openSettingsWindowViaMenu(controller);
        onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            return null;
        });
        waitForSettingsMagicSlots(
                controller,
                List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9),
                "повторно открытое окно настроек начинает вкладку Управление сверху"
        );
        onFxThread(() -> {
            settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).fire();
            return null;
        });
        assertEquals(defaults, controller.keyBindings(), "сброс раскладки после переназначения Назад");
        assertEquals(
                defaults,
                isolatedKeyBindingsPreferences.load(),
                "раскладка по умолчанию сохранена после сброса Назад"
        );
        onFxThread(() -> {
            assertKeyBindingsControlsInFx(controller, russian, defaults, "сброс после переназначения Назад");
            return null;
        });
        fireSettingsKey(controller, KeyCode.ESCAPE, false);
        waitUntil(
                "окно настроек закрыто ESC после сброса раскладки",
                () -> onFxThread(() -> !controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
        );
        waitForFocus(scene, controller.settingsMenu, "фокус вернулся на кнопку Меню после ESC");
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "главные магические кнопки после сброса и закрытия");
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
        onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.CONTROLS);
            return null;
        });
        startKeyBindingCapture(controller, KeyBindingAction.CONFIRM);
        pressSettingsKey(controller, KeyCode.F2);
        KeyBindings confirmRebound = defaults.withKey(KeyBindingAction.CONFIRM, KeyCode.F2);
        assertEquals(confirmRebound, controller.keyBindings(), "CONFIRM переназначен на F2");
        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        pressSettingsKey(controller, KeyCode.Q);
        KeyBindings slotOneRebound = confirmRebound.withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        assertEquals(slotOneRebound, controller.keyBindings(), "магический слот 1 назначен на Q");
        startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_2);
        pressSettingsKey(controller, KeyCode.Q);
        Scene settingsScene = controller.settingsWindow().scene();
        Node replaceButton =
                onFxThread(() -> settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_REPLACE_ID));
        waitForFocus(settingsScene, replaceButton, "фокус на кнопке Заменить перед проверкой старого ENTER");
        onFxThread(() -> {
            assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.Q,
                    KeyBindingAction.MAGIC_SLOT_1,
                    "конфликт перед проверкой старого ENTER"
            );
            assertEquals(slotOneRebound, controller.keyBindings(), "конфликт ещё не изменяет раскладку");
            return null;
        });
        pressSettingsKey(controller, KeyCode.ENTER);
        Thread.sleep(PRESS_SETTLE_DELAY_MS);
        onFxThread(() -> {
            assertConflictOverlayInFx(
                    controller,
                    russian,
                    KeyCode.Q,
                    KeyBindingAction.MAGIC_SLOT_1,
                    "старый ENTER не подтвердил замену"
            );
            assertEquals(
                    slotOneRebound,
                    controller.keyBindings(),
                    "старый ENTER не подтверждает замену после переназначения CONFIRM на F2"
            );
            return null;
        });
        pressSettingsKey(controller, KeyCode.F2);
        KeyBindings replaced = slotOneRebound.withReplacedKey(KeyBindingAction.MAGIC_SLOT_2, KeyCode.Q);
        assertEquals(replaced, controller.keyBindings(), "F2 подтвердил замену конфликтующей клавиши");
        assertEquals(replaced, isolatedKeyBindingsPreferences.load(), "замена через F2 сохранена");
        onFxThread(() -> {
            assertKeyBindingsControlsInFx(controller, russian, replaced, "замена после переназначения CONFIRM");
            settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).fire();
            return null;
        });
        assertEquals(defaults, controller.keyBindings(), "сброс восстановил раскладку после замены через F2");
        assertEquals(defaults, isolatedKeyBindingsPreferences.load(), "сброс после замены через F2 сохранён");
        pressSettingsKey(controller, KeyCode.ESCAPE);
        waitUntil(
                "окно настроек закрыто после проверки старого ENTER",
                () -> onFxThread(() -> !controller.settingsWindow().isShowing()),
                SCENARIO_TIMEOUT_MS
        );
        waitForFocus(scene, controller.menuTrigger(), "фокус вернулся на кнопку Меню после проверки F2");
        waitForMagicTargets(controller, 6, MAIN_MAGIC_SLOTS, "главные кнопки после проверки F2");
    }

    private static void fireSettingsKey(TarotController controller, KeyCode keyCode, boolean shiftDown) throws Exception {
        onFxThread(() -> {
            Event.fireEvent(
                    controller.settingsWindow().scene().getRoot(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", keyCode, shiftDown, false, false, false)
            );
            return null;
        });
    }

    private static void fireSettingsMagicButtonMouseClick(TarotController controller, int slotIndex) throws Exception {
        onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            Point2D center = overlay
                .buttonCenter(slotIndex)
                .orElseThrow(() -> new IllegalStateException(
                        "Нет магической кнопки в окне настроек в слоте " + slotIndex
                ));
            Node root = settingsWindow.scene().getRoot();
            Event.fireEvent(
                    root,
                    createMouseEvent(
                            root,
                            MouseEvent.MOUSE_PRESSED,
                            center.getX(),
                            center.getY(),
                            MouseButton.PRIMARY,
                            true
                    )
            );
            Event.fireEvent(
                    root,
                    createMouseEvent(
                            root,
                            MouseEvent.MOUSE_RELEASED,
                            center.getX(),
                            center.getY(),
                            MouseButton.PRIMARY,
                            false
                    )
            );
            Event.fireEvent(
                    root,
                    createMouseEvent(
                            root,
                            MouseEvent.MOUSE_CLICKED,
                            center.getX(),
                            center.getY(),
                            MouseButton.PRIMARY,
                            false
                    )
            );
            return null;
        });
    }

    private static void waitForSettingsMagicSlots(
            TarotController controller,
            List<Integer> expectedSlots,
            String description
    ) throws Exception {
        waitUntil(description, () -> onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            MagicButtonOverlay overlay = settingsWindow.magicOverlay();
            if (overlay == null) {
                return false;
            }
            overlay.refreshNow();
            if (overlay.buttonCount() != expectedSlots.size()) {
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
        }), SCENARIO_TIMEOUT_MS);
    }

    private static void forceSettingsLayoutInFx(SettingsWindow settingsWindow) {
        settingsWindow.scene().getRoot().applyCss();
        settingsWindow.scene().getRoot().layout();
        settingsWindow.scene().getRoot().layout();
        settingsWindow.magicOverlay().refreshNow();
    }

    private static void assertSettingsTabGeometryInFx(
            SettingsWindow settingsWindow,
            MagicButtonOverlay overlay,
            List<Integer> presentTabSlots,
            String description
    ) {
        double previousCenterX = Double.NEGATIVE_INFINITY;
        for (SettingsTab tab : SettingsTab.values()) {
            int slotIndex = tab.ordinal();
            Node tabHeader = settingsWindow.tabHeader(tab);
            if (tabHeader == null) {
                throw new IllegalStateException(description + ": не найден заголовок вкладки " + tab);
            }
            Bounds headerBounds = settingsNodeBounds(tabHeader);
            if (!presentTabSlots.contains(slotIndex)) {
                if (overlay.buttonCenter(slotIndex).isPresent()) {
                    throw new IllegalStateException(description + ": нарисована кнопка невидимой вкладки " + tab);
                }
                continue;
            }
            Point2D center = overlay
                .buttonCenter(slotIndex)
                .orElseThrow(() -> new IllegalStateException(description + ": нет кнопки вкладки " + tab));
            if (center.getX() <= previousCenterX) {
                throw new IllegalStateException(description + ": кнопки вкладок не упорядочены слева направо");
            }
            previousCenterX = center.getX();
            double headerCenterX = headerBounds.getMinX() + headerBounds.getWidth() * 0.5;
            if (Math.abs(center.getX() - headerCenterX) > LAYOUT_TOLERANCE_PIXELS) {
                throw new IllegalStateException(description + ": кнопка вкладки " + tab + " не над центром заголовка");
            }
            if (center.getY() + MagicButtonLayout.BUTTON_RADIUS + MagicButtonLayout.BOB_AMPLITUDE >= headerBounds.getMinY()) {
                throw new IllegalStateException(description + ": кнопка вкладки " + tab + " не над вкладкой");
            }
            assertBadgeInsideSceneInFx(settingsWindow, center, description + ": вкладка " + tab);
        }
    }

    private static void assertSettingsControlGeometryInFx(
            SettingsWindow settingsWindow,
            MagicButtonOverlay overlay,
            List<Integer> slotIndices,
            List<String> targetNodeIds,
            String description
    ) {
        if (slotIndices.size() != targetNodeIds.size()) {
            throw new IllegalArgumentException("Число слотов и целей не совпадает: " + description);
        }
        double previousCenterY = Double.NEGATIVE_INFINITY;
        for (int controlIndex = 0; controlIndex < slotIndices.size(); controlIndex++) {
            int slotIndex = slotIndices.get(controlIndex);
            Point2D center = overlay
                .buttonCenter(slotIndex)
                .orElseThrow(() -> new IllegalStateException(description
                        + ": нет кнопки элемента в слоте "
                        + slotIndex));
            if (center.getY() <= previousCenterY) {
                throw new IllegalStateException(description + ": кнопки элементов не упорядочены сверху вниз");
            }
            previousCenterY = center.getY();
            Node targetNode = settingsWindow.findNodeById(targetNodeIds.get(controlIndex));
            if (targetNode == null) {
                throw new IllegalStateException(description + ": не найдена цель " + targetNodeIds.get(controlIndex));
            }
            Bounds targetBounds = settingsNodeBounds(targetNode);
            double targetCenterY = targetBounds.getMinY() + targetBounds.getHeight() * 0.5;
            if (Math.abs(center.getY() - targetCenterY) > MagicButtonLayout.BOB_AMPLITUDE + LAYOUT_TOLERANCE_PIXELS) {
                throw new IllegalStateException(
                        description + ": кнопка слота " + slotIndex + " не на высоте цели " + targetNodeIds.get(
                                controlIndex
                        )
                );
            }
            if (center.getX() + MagicButtonLayout.BUTTON_RADIUS >= targetBounds.getMinX() - LAYOUT_TOLERANCE_PIXELS) {
                throw new IllegalStateException(
                        description + ": кнопка слота " + slotIndex + " перекрывает цель " + targetNodeIds.get(
                                controlIndex
                        )
                );
            }
            assertBadgeInsideSceneInFx(
                    settingsWindow,
                    center,
                    description + ": элемент " + targetNodeIds.get(controlIndex)
            );
        }
    }

    private static Bounds settingsNodeBounds(Node node) {
        return node.localToScene(node.getBoundsInLocal());
    }

    private static void assertBadgeInsideSceneInFx(SettingsWindow settingsWindow, Point2D center, String description) {
        double sceneWidth = settingsWindow.scene().getWidth();
        double sceneHeight = settingsWindow.scene().getHeight();
        double radius = MagicButtonLayout.BUTTON_RADIUS;
        double edgeMargin = MagicButtonLayout.EDGE_MARGIN;
        if (center.getX() - radius < edgeMargin - LAYOUT_TOLERANCE_PIXELS
                || center.getX() + radius > sceneWidth - edgeMargin + LAYOUT_TOLERANCE_PIXELS
                || center.getY() - radius < edgeMargin - LAYOUT_TOLERANCE_PIXELS
                || center.getY() + radius > sceneHeight - edgeMargin + LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    description + ": магическая кнопка выходит за пределы окна настроек: " + center
            );
        }
    }

    private static void assertSettingsSymbolsInFx(
            MagicButtonOverlay overlay,
            KeyBindings keyBindings,
            List<Integer> slotIndices,
            String description
    ) {
        for (int slotIndex : slotIndices) {
            KeyBindingAction action = KeyBindingAction
                .forMagicSlotIndex(slotIndex)
                .orElseThrow(() -> new IllegalStateException("Нет действия для слота " + slotIndex));
            if (keyBindings.keyFor(action).isEmpty()) {
                if (overlay.buttonSymbol(slotIndex).isPresent()) {
                    throw new IllegalStateException(
                            description + ": нарисован символ для неназначенного слота " + slotIndex
                    );
                }
                continue;
            }
            String expectedSymbol = KeySymbol.symbolFor(keyBindings.keyFor(action).orElseThrow());
            assertEquals(
                    expectedSymbol,
                    overlay
                        .buttonSymbol(slotIndex)
                        .orElseThrow(() -> new IllegalStateException(description + ": нет символа слота " + slotIndex)),
                    description + ": символ магической кнопки слота " + slotIndex
            );
        }
    }

    private static void focusSettingsNodeByTraversal(
            TarotController controller,
            Node targetNode,
            int maxSteps,
            String description
    ) throws Exception {
        onFxThread(() -> {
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
        waitForFocus(controller.settingsWindow().scene(), targetNode, description);
    }

    private static void restoreDefaultWindowSize(Scene scene) throws Exception {
        Stage stage = onFxThread(() -> {
            if (scene.getWindow() instanceof Stage mainStage) {
                return mainStage;
            }
            throw new IllegalStateException("Сцена UI smoke не привязана к окну");
        });
        onFxThread(() -> {
            stage.setWidth(SCENE_WIDTH);
            stage.setHeight(SCENE_HEIGHT);
            return null;
        });
        waitUntil(
                "окно возвращено к исходному размеру",
                () -> onFxThread(() -> Math.abs(stage.getWidth() - SCENE_WIDTH) <= LAYOUT_TOLERANCE_PIXELS
                && Math.abs(stage.getHeight() - SCENE_HEIGHT) <= LAYOUT_TOLERANCE_PIXELS),
                SCENARIO_TIMEOUT_MS
        );
        forceLayout(scene);
    }

    private static void assertMainMagicButtons(Scene scene, TarotController controller) throws Exception {
        onFxThread(() -> {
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
                assertEquals(
                        KeySymbol.symbolFor(expectedKey),
                        overlay.buttonSymbol(slotIndex).orElseThrow(),
                        "символ магической кнопки главного окна " + slotIndex
                );
                Node targetNode = mainMagicTargetNode(controller, slotIndex);
                Bounds targetBounds = boundsInScene(targetNode);
                if (center.getY() >= targetBounds.getMinY() - MagicButtonLayout.BOB_AMPLITUDE) {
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
            default -> throw new IllegalStateException("Неизвестный слот магической кнопки главного окна: "
                    + slotIndex);
        };
    }

    private static void assertClickOutsideMagicButtonsNotIntercepted(Scene scene, TarotController controller)
            throws Exception {
        onFxThread(() -> {
            Node root = scene.getRoot();
            AtomicInteger receivedClicks = new AtomicInteger();
            EventHandler<MouseEvent> clickHandler = event -> receivedClicks.incrementAndGet();
            root.addEventHandler(MouseEvent.MOUSE_CLICKED, clickHandler);
            MouseEvent outsideClick =
                    createMouseClick(root, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS);
            try {
                Event.fireEvent(root, outsideClick);
                assertEquals(1, receivedClicks.get(), "клик вне магических кнопок доходит до интерфейса");
                assertEquals(false, outsideClick.isConsumed(), "клик вне хитбокса не поглощается");
            } finally {
                root.removeEventHandler(MouseEvent.MOUSE_CLICKED, clickHandler);
            }
            return null;
        });
    }

    private static void assertNoMagicButtonOverlapsLabels(Scene scene, TarotController controller, String description)
            throws Exception {
        onFxThread(() -> {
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
        waitUntil(description, () -> onFxThread(() -> {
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
        }), SCENARIO_TIMEOUT_MS);
    }

    private static void waitForWelcomeText(TarotController controller, OracleTextVariants oracleText) throws Exception {
        waitUntil("приветствие Оракула напечатано", () -> onFxThread(() -> {
            String chatText = controller.chat.getText();
            return !chatText.isBlank() && oracleText.welcome().contains(chatText);
        }), SCENARIO_TIMEOUT_MS);
    }

    private static void waitForFocus(Scene scene, Node expectedFocusOwner, String description) throws Exception {
        waitUntil(
                description,
                () -> onFxThread(() -> scene.getFocusOwner() == expectedFocusOwner || expectedFocusOwner.isFocused()),
                SCENARIO_TIMEOUT_MS
        );
    }

    private static void fireMagicButtonMouseClick(Scene scene, TarotController controller, int slotIndex)
            throws Exception {
        onFxThread(() -> {
            MagicButtonOverlay overlay = requiredMagicOverlay(controller);
            Point2D center = overlay
                .buttonCenter(slotIndex)
                .orElseThrow(() -> new IllegalStateException("Нет магической кнопки в слоте " + slotIndex));
            Node root = scene.getRoot();
            Event.fireEvent(
                    root,
                    createMouseEvent(
                            root,
                            MouseEvent.MOUSE_PRESSED,
                            center.getX(),
                            center.getY(),
                            MouseButton.PRIMARY,
                            true
                    )
            );
            Event.fireEvent(
                    root,
                    createMouseEvent(
                            root,
                            MouseEvent.MOUSE_RELEASED,
                            center.getX(),
                            center.getY(),
                            MouseButton.PRIMARY,
                            false
                    )
            );
            Event.fireEvent(
                    root,
                    createMouseEvent(
                            root,
                            MouseEvent.MOUSE_CLICKED,
                            center.getX(),
                            center.getY(),
                            MouseButton.PRIMARY,
                            false
                    )
            );
            return null;
        });
    }

    private static void fireSceneKey(Scene scene, KeyCode keyCode, boolean shiftDown) throws Exception {
        fireKeyPressAt(scene.getRoot(), keyCode, shiftDown);
    }

    private static KeyEvent fireKeyPressAt(Node target, KeyCode keyCode, boolean shiftDown) throws Exception {
        return onFxThread(() -> {
            KeyEvent keyEvent = new KeyEvent(KeyEvent.KEY_PRESSED, "", "", keyCode, shiftDown, false, false, false);
            Event.fireEvent(target, keyEvent);
            return keyEvent;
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
        Stage slowStage = onFxThread(() -> {
            FXMLLoader loader = new FXMLLoader(UiSmoke.class.getResource(ResourcePaths.FXML_VIEW));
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
            slowScene.getStylesheets().add(UiSmoke.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
            slowScene.getStylesheets().add(UiSmoke.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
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
            onFxThread(() -> {
                findButton(slowScene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitForAwaitingCovered(slowController, ONE_CARD_COUNT);
            fireSlotClick(slowScene, slowController, 0);
            Thread.sleep(SLOW_REVEAL_SETTLE_DELAY_MS);
            String partialCardName = onFxThread(() -> slowController.card.getText());
            assertNonBlank(partialCardName, "частично напечатанное название до пропуска");
            onFxThread(() -> {
                Event.fireEvent(
                        slowController.oracle,
                        createMouseClick(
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
                assertNonBlank(slowController.prediction.getText(), "предсказание, запущенное завершением названия");
                assertEquals(
                        TarotPhase.COMPLETE,
                        slowController.tarot.phase(),
                        "раскрытие завершено пропуском названия"
                );
                return null;
            });
            String chatAfterChainSkip = onFxThread(() -> slowController.chat.getText());
            String predictionAfterChainSkip = onFxThread(() -> slowController.prediction.getText());
            Thread.sleep(SLOW_SKIP_STABILITY_DELAY_MS);
            assertEquals(
                    chatAfterChainSkip,
                    onFxThread(() -> slowController.chat.getText()),
                    "вступление цепочки не перезапущено"
            );
            assertEquals(
                    predictionAfterChainSkip,
                    onFxThread(() -> slowController.prediction.getText()),
                    "предсказание цепочки не перезапущено"
            );
            WritableImage chainFrame = snapshot(slowScene);
            save(chainFrame, outputDirectory.resolve("11-skip-chain-complete.png"));
            assertHasContent(chainFrame, "расклад после пропуска цепочки печати");
        } finally {
            onFxThread(() -> {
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
        Stage stage = onFxThread(() -> {
            FXMLLoader loader = new FXMLLoader(UiSmoke.class.getResource(ResourcePaths.FXML_VIEW));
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
            flowScene.getStylesheets().add(UiSmoke.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
            flowScene.getStylesheets().add(UiSmoke.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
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

            onFxThread(() -> {
                findButton(flowScene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitForAwaitingCovered(flowController, ONE_CARD_COUNT);
            fireSlotClick(flowScene, flowController, 0);
            waitUntil("активная печать предсказания перед сменой языка", () -> {
                String chat = onFxThread(() -> flowController.chat.getText());
                String prediction = onFxThread(() -> flowController.prediction.getText());
                return !chat.isEmpty()
                        && !prediction.isEmpty()
                        && onFxThread(() -> flowController.tarot.phase()) == TarotPhase.COMPLETE;
            }, SCENARIO_TIMEOUT_MS);
            String russianCardText = onFxThread(() -> flowController.card.getText());
            int cardId = cardIdByName(RUSSIAN_CATALOG, russianCardText);
            String russianPredictionPrefix = onFxThread(() -> flowController.prediction.getText());
            List<String> russianPredictionVariants = RUSSIAN_CATALOG.predictionVariants(cardId);
            List<String> eventsBeforePredictionSwitch = flowSoundEffects.events();
            long predictionRevealCountBeforeSwitch =
                    countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT);

            selectLanguage(flowController, InterfaceLanguage.EN);

            assertEquals(
                    ENGLISH_CATALOG.cardName(cardId),
                    onFxThread(() -> flowController.card.getText()),
                    "смена языка во время печати сразу обновила название карты"
            );
            String englishPrediction = onFxThread(() -> flowController.prediction.getText());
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
            String englishChat = onFxThread(() -> flowController.chat.getText());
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
            assertEquals(
                    predictionRevealCountBeforeSwitch,
                    countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT),
                    "смена языка не повторила звук показа предсказания"
            );
            Thread.sleep(LANGUAGE_SWITCH_STABILITY_DELAY_MS);
            assertEquals(
                    englishPrediction,
                    onFxThread(() -> flowController.prediction.getText()),
                    "отменённая печать предсказания не оставила запоздавших колбэков"
            );
            assertEquals(
                    eventsAfterSwitch,
                    flowSoundEffects.events(),
                    "после смены языка во время печати не появилось новых звуковых событий"
            );

            onFxThread(() -> {
                findButton(flowScene, RESET_DECK_BUTTON_SELECTOR).fire();
                return null;
            });
            onFxThread(() -> {
                findButton(flowScene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitForAwaitingCovered(flowController, ONE_CARD_COUNT);
            fireSlotClick(flowScene, flowController, 0);
            Thread.sleep(LANGUAGE_SWITCH_FLIP_SETTLE_DELAY_MS);
            String russianPartialCardName = onFxThread(() -> flowController.card.getText());
            assertNonBlank(russianPartialCardName, "частично напечатанное название карты перед сменой языка");
            assertEquals(
                    TarotPhase.REVEALING,
                    onFxThread(() -> flowController.tarot.phase()),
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
            assertEquals(
                    revealCountBeforeCardNameSwitch,
                    countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT),
                    "смена языка во время печати названия не вызвала звук предсказания"
            );
            waitUntil(
                    "завершение раскрытия карты на новом языке",
                    () -> onFxThread(() -> flowController.tarot.phase()) == TarotPhase.COMPLETE,
                    SCENARIO_TIMEOUT_MS
            );
            waitUntil(
                    "печать предсказания и вступления после смены языка во время печати названия",
                    () -> !onFxThread(() -> flowController.prediction.getText()).isEmpty()
                    && !onFxThread(() -> flowController.chat.getText()).isEmpty(),
                    SCENARIO_TIMEOUT_MS
            );
            String completedCardText = onFxThread(() -> flowController.card.getText());
            int completedCardId = cardIdByName(RUSSIAN_CATALOG, completedCardText);
            String russianPrediction = onFxThread(() -> flowController.prediction.getText());
            if (RUSSIAN_CATALOG
                .predictionVariants(completedCardId)
                .stream()
                .noneMatch(variant -> variant.startsWith(russianPrediction))) {
                throw new IllegalStateException(
                        "Предсказание после смены языка во время печати названия не на русском: «" + russianPrediction + "»"
                );
            }
            String russianChat = onFxThread(() -> flowController.chat.getText());
            if (!russianOracle
                .intro()
                .stream()
                .anyMatch(variant -> variant.startsWith(russianChat))) {
                throw new IllegalStateException(
                        "Вступление Оракула после смены языка во время печати названия не на русском: «" + russianChat + "»"
                );
            }
            assertEquals(
                    revealCountBeforeCardNameSwitch + 1,
                    countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT),
                    "раскрытие после смены языка завершилось один раз на новом языке"
            );
            onFxThread(() -> {
                findButton(flowScene, RESET_DECK_BUTTON_SELECTOR).fire();
                return null;
            });
            Thread.sleep(LANGUAGE_SWITCH_STABILITY_DELAY_MS);
            assertEquals(
                    "",
                    onFxThread(() -> flowController.prediction.getText()),
                    "после сброса не осталось запоздавших колбэков смены языка"
            );
        } finally {
            onFxThread(() -> {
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
        Stage stage = onFxThread(() -> {
            FXMLLoader loader = new FXMLLoader(UiSmoke.class.getResource(ResourcePaths.FXML_VIEW));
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
            speechScene.getStylesheets().add(UiSmoke.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
            speechScene.getStylesheets().add(UiSmoke.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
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
            assertEquals(
                    SoundSettings.defaults(),
                    scenarioSoundPreferences.load(),
                    "настройки звука сцены речи по умолчанию"
            );
            assertEquals(
                    SoundSettings.defaults(),
                    onFxThread(speechController::soundSettings),
                    "контроллер загрузил настройки звука по умолчанию"
            );

            openSettingsWindowViaMenu(speechController);
            setMusicVolume(speechController, 72);
            setSfxVolume(speechController, 48);
            toggleMute(speechController);
            SoundSettings configured = new SoundSettings(72, 48, true, MusicTheme.NOCTURNAL_RITUAL, true);
            assertEquals(configured, scenarioSoundPreferences.load(), "подготовленные настройки звука сохранены");
            assertEquals(configured, onFxThread(speechController::soundSettings), "подготовленные настройки применены");
            pressSettingsKey(speechController, KeyCode.ESCAPE);
            waitUntil(
                    "окно настроек закрыто перед печатью Оракула",
                    () -> onFxThread(() -> !speechController.settingsWindow().isShowing()),
                    SCENARIO_TIMEOUT_MS
            );

            long blipsBeforeSpread = countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
            onFxThread(() -> {
                findButton(speechScene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitUntil("активная печать реплики Оракула с blip-речью", () -> {
                if (countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT) <= blipsBeforeSpread) {
                    return false;
                }
                return isPartialOracleVariant(
                        onFxThread(() -> speechController.chat.getText()),
                        russianOracle.drawPrompt()
                );
            }, SCENARIO_TIMEOUT_MS);

            openSettingsWindowViaMenu(speechController);
            assertSoundControls(speechController, configured, "настройки звука перед выключением речи Оракула");
            onFxThread(() -> {
                CheckBox speechToggle = settingsCheckBoxInFx(speechController, ORACLE_SPEECH_ITEM_ID);
                assertEquals(
                        russian.oracleSpeechLabel(),
                        speechToggle.getText(),
                        "русская подпись тумблера речи Оракула"
                );
                assertEquals(true, speechToggle.isSelected(), "тумблер речи Оракула включён по умолчанию");
                return null;
            });

            List<String> eventsBeforeToggle = speechSoundEffects.events();
            long blipsBeforeToggle = countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
            long stopsBeforeToggle = countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT);
            String chatBeforeToggle = onFxThread(() -> speechController.chat.getText());
            if (!isPartialOracleVariant(chatBeforeToggle, russianOracle.drawPrompt())) {
                throw new IllegalStateException(
                        "Печать реплики Оракула завершилась до выключения речи: «" + chatBeforeToggle + "»"
                );
            }

            toggleOracleSpeech(speechController);
            SoundSettings speechDisabled = configured.withOracleSpeechEnabled(false);
            assertEquals(speechDisabled, scenarioSoundPreferences.load(), "выключение речи Оракула сохранено");
            assertEquals(
                    speechDisabled,
                    onFxThread(speechController::soundSettings),
                    "выключение речи Оракула применено сразу"
            );
            List<String> eventsAfterToggle = speechSoundEffects.events();
            if (!eventsAfterToggle.subList(0, eventsBeforeToggle.size()).equals(eventsBeforeToggle)) {
                throw new IllegalStateException("Выключение речи Оракула перезаписало предыдущие звуковые события");
            }
            List<String> toggleOffEvents =
                    eventsAfterToggle.subList(eventsBeforeToggle.size(), eventsAfterToggle.size());
            assertEquals(
                    List.of(RecordingSoundEffects.UI_CLICK_EVENT, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT),
                    toggleOffEvents,
                    "выключение речи Оракула сразу останавливает blip"
            );
            assertEquals(
                    stopsBeforeToggle + 1L,
                    countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT),
                    "немедленная остановка blip записана один раз"
            );
            assertEquals(
                    blipsBeforeToggle,
                    countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT),
                    "выключение само по себе не добавило blip"
            );
            assertEquals(
                    speechDisabled,
                    speechMusicEngine.appliedSettings().getLast(),
                    "музыкальный движок получил настройки с выключенной речью без сброса громкостей и mute"
            );
            onFxThread(() -> {
                assertEquals(
                        false,
                        settingsCheckBoxInFx(speechController, ORACLE_SPEECH_ITEM_ID).isSelected(),
                        "тумблер речи Оракула снят"
                );
                assertEquals(
                        (double) configured.musicVolumePercent(),
                        sliderInFx(speechController, MUSIC_VOLUME_SLIDER_ID).getValue(),
                        "громкость музыки не сброшена выключением речи"
                );
                assertEquals(
                        (double) configured.sfxVolumePercent(),
                        sliderInFx(speechController, SFX_VOLUME_SLIDER_ID).getValue(),
                        "громкость эффектов не сброшена выключением речи"
                );
                assertEquals(
                        configured.muted(),
                        settingsCheckBoxInFx(speechController, MUTE_ITEM_ID).isSelected(),
                        "mute не изменён выключением речи"
                );
                return null;
            });

            waitUntil("печать реплики Оракула продолжается при выключенной речи", () -> {
                String chat = onFxThread(() -> speechController.chat.getText());
                return chat.length() >= chatBeforeToggle.length() + 3;
            }, SCENARIO_TIMEOUT_MS);
            assertEquals(
                    blipsBeforeToggle,
                    countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT),
                    "при выключенной речи новые символы не порождают blip"
            );
            assertEquals(
                    stopsBeforeToggle + 1L,
                    countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT),
                    "при выключенной речи остановка не повторяется на каждый символ"
            );
            assertEquals(
                    eventsAfterToggle,
                    speechSoundEffects.events(),
                    "при выключенной речи не появилось новых звуковых событий, включая oracle-voice"
            );

            toggleOracleSpeech(speechController);
            assertEquals(configured, scenarioSoundPreferences.load(), "включение речи Оракула сохранено");
            assertEquals(configured, onFxThread(speechController::soundSettings), "включение речи Оракула применено");
            List<String> eventsAfterReenable = speechSoundEffects.events();
            assertEquals(
                    List.of(RecordingSoundEffects.UI_CLICK_EVENT),
                    eventsAfterReenable.subList(eventsAfterToggle.size(), eventsAfterReenable.size()),
                    "включение речи Оракула не останавливает звук"
            );
            onFxThread(() -> {
                assertEquals(
                        true,
                        settingsCheckBoxInFx(speechController, ORACLE_SPEECH_ITEM_ID).isSelected(),
                        "тумблер речи Оракула установлен"
                );
                assertEquals(
                        (double) configured.musicVolumePercent(),
                        sliderInFx(speechController, MUSIC_VOLUME_SLIDER_ID).getValue(),
                        "громкость музыки сохранена после включения речи"
                );
                assertEquals(
                        (double) configured.sfxVolumePercent(),
                        sliderInFx(speechController, SFX_VOLUME_SLIDER_ID).getValue(),
                        "громкость эффектов сохранена после включения речи"
                );
                assertEquals(
                        configured.muted(),
                        settingsCheckBoxInFx(speechController, MUTE_ITEM_ID).isSelected(),
                        "mute сохранён после включения речи"
                );
                return null;
            });
            long blipsAfterReenableToggle = countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
            waitUntil(
                    "возобновление blip-речи на последующих символах",
                    () -> countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT) > blipsAfterReenableToggle,
                    SCENARIO_TIMEOUT_MS
            );
            assertEquals(configured, scenarioSoundPreferences.load(), "включение речи не изменило громкости и mute");

            selectLanguage(speechController, InterfaceLanguage.EN);
            onFxThread(() -> {
                CheckBox speechToggle = settingsCheckBoxInFx(speechController, ORACLE_SPEECH_ITEM_ID);
                assertEquals(
                        english.oracleSpeechLabel(),
                        speechToggle.getText(),
                        "английская подпись тумблера речи Оракула обновилась на лету"
                );
                assertEquals(true, speechToggle.isSelected(), "выбор тумблера сохранён при смене языка");
                return null;
            });
            assertEquals(configured, scenarioSoundPreferences.load(), "смена языка не изменила настройки звука");
            if (speechSoundEffects.events().contains("oracle-voice")) {
                throw new IllegalStateException(
                        "UI smoke не должен воспроизводить oracle-voice: " + speechSoundEffects.events()
                );
            }
            pressSettingsKey(speechController, KeyCode.ESCAPE);
            waitUntil(
                    "окно настроек сцены речи закрыто",
                    () -> onFxThread(() -> !speechController.settingsWindow().isShowing()),
                    SCENARIO_TIMEOUT_MS
            );
            assertEquals(
                    realValuesBefore,
                    preferenceValues(realPreferences, realSoundKeys),
                    "реальные настройки пользователя не изменены тумблером речи Оракула"
            );
        } finally {
            onFxThread(() -> {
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

    private static void toggleOracleSpeech(TarotController controller) throws Exception {
        onFxThread(() -> {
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
            onFxThread(() -> {
                findButton(scene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitForAwaitingCovered(controller, ONE_CARD_COUNT);
            fireSlotClick(scene, controller, 0);
        }
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, 0, MAJOR_DECK_SIZE),
                "колода старших арканов исчерпана перед автоматическим перемешиванием"
        );
        onFxThread(() -> {
            findButton(scene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitUntil(
                "фаза перемешивания колоды",
                () -> onFxThread(() -> controller.tarot.phase()) == TarotPhase.SHUFFLING,
                SCENARIO_TIMEOUT_MS
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE, MAJOR_DECK_SIZE),
                "счётчик показывает полную колоду во время перемешивания"
        );
        assertEquals(0, onFxThread(() -> controller.tarot.slotCount()), "во время перемешивания карты не разданы");
        assertEquals("", onFxThread(() -> controller.chat.getText()), "призыв не начат до конца перемешивания");
        Node shuffleCanvasNode = canvasNode(scene);
        movePointerTo(scene, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS);
        assertDefaultMagicCursor(shuffleCanvasNode, "курсор во время перемешивания");
        assertEquals(-1, onFxThread(controller.tarot::hoveredSlotIndex), "hover во время перемешивания отсутствует");
        WritableImage shuffleStartFrame = snapshot(scene);
        save(shuffleStartFrame, outputDirectory.resolve("12-auto-shuffle-start.png"));
        assertHasContent(shuffleStartFrame, "начало анимации перемешивания");
        Thread.sleep(SHUFFLE_MID_DELAY_MS);
        WritableImage shuffleMidFrame = snapshot(scene);
        save(shuffleMidFrame, outputDirectory.resolve("12-auto-shuffle-mid.png"));
        assertHasContent(shuffleMidFrame, "середина анимации перемешивания");
        assertFramesDiffer(shuffleStartFrame, shuffleMidFrame, "анимация перемешивания колоды");
        onFxThread(() -> {
            String chatBeforeClick = controller.chat.getText();
            Event.fireEvent(
                    controller.oracle,
                    createMouseClick(controller.oracle, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS)
            );
            assertEquals(
                    TarotPhase.SHUFFLING,
                    controller.tarot.phase(),
                    "пропуск печати по свободному месту не ускорил перемешивание"
            );
            assertEquals(0, controller.tarot.slotCount(), "клики не раздали карты во время перемешивания");
            assertEquals(
                    chatBeforeClick,
                    controller.chat.getText(),
                    "пропуск не запустил призыв во время перемешивания"
            );
            Event.fireEvent(
                    shuffleCanvasNode,
                    createMouseClick(shuffleCanvasNode, FREE_SPACE_POINT_INSET_PIXELS, FREE_SPACE_POINT_INSET_PIXELS)
            );
            assertEquals(
                    TarotPhase.SHUFFLING,
                    controller.tarot.phase(),
                    "клик по пустому Canvas не ускорил перемешивание"
            );
            assertEquals(0, controller.tarot.slotCount(), "клик по Canvas не раздал карты во время перемешивания");
            return null;
        });
        waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        waitUntil(
                "призыв с фразой о перемешивании",
                () -> isReshufflePrompt(onFxThread(() -> controller.chat.getText()), oracleText),
                SCENARIO_TIMEOUT_MS
        );
        WritableImage autoShuffleFaceDownFrame = snapshot(scene);
        save(autoShuffleFaceDownFrame, outputDirectory.resolve("12-auto-shuffle-face-down.png"));
        assertHasContent(autoShuffleFaceDownFrame, "обложка после перемешивания");
        fireSlotClick(scene, controller, 0);
        waitForCompletedSpread(controller, oracleText, "");
        assertNonBlank(onFxThread(() -> controller.card.getText()), "карта после автоматического перемешивания");
        assertNonBlank(onFxThread(() -> controller.prediction.getText()), "предсказание после перемешивания");
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE - 1, MAJOR_DECK_SIZE),
                "счётчик после вытягивания карты из перемешанной колоды"
        );
        WritableImage autoShuffleCompleteFrame = snapshot(scene);
        save(autoShuffleCompleteFrame, outputDirectory.resolve("12-auto-shuffle-complete.png"));
        assertHasContent(autoShuffleCompleteFrame, "расклад после автоматического перемешивания");
        onFxThread(() -> {
            findButton(scene, RESET_DECK_BUTTON_SELECTOR).fire();
            return null;
        });
        assertEquals(
                false,
                onFxThread(() -> controller.tarot.phase()) == TarotPhase.SHUFFLING,
                "ручной сброс колоды не запускает анимацию перемешивания"
        );
        assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE, MAJOR_DECK_SIZE),
                "ручной сброс восстановил полную колоду"
        );
        Thread.sleep(RESET_DELAY_MS);
        assertEquals(
                false,
                onFxThread(() -> controller.tarot.phase()) == TarotPhase.SHUFFLING
                || onFxThread(() -> controller.tarot.phase()) == TarotPhase.DEALING,
                "после ручного сброса перемешивание и раздача не запускаются"
        );
        WritableImage manualResetFrame = snapshot(scene);
        save(manualResetFrame, outputDirectory.resolve("12-manual-reset-after-shuffle.png"));
        assertHasContent(manualResetFrame, "сцена после ручного сброса");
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
        Stage shuffleStage = onFxThread(() -> {
            FXMLLoader loader = new FXMLLoader(UiSmoke.class.getResource(ResourcePaths.FXML_VIEW));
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
            shuffleScene.getStylesheets().add(UiSmoke.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
            shuffleScene.getStylesheets().add(UiSmoke.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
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
            onFxThread(() -> {
                findButton(shuffleScene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitUntil(
                    "перемешивание перед сбросом",
                    () -> onFxThread(() -> shuffleController.tarot.phase()) == TarotPhase.SHUFFLING,
                    SCENARIO_TIMEOUT_MS
            );
            Messages russian = new Messages(InterfaceLanguage.RU);
            assertDeckCounter(
                    shuffleScene,
                    russian.deckCounter(DeckKind.MAJOR_ARCANA, MAJOR_DECK_SIZE, MAJOR_DECK_SIZE),
                    "счётчик старших арканов в перемешивании перед сбросом"
            );
            onFxThread(() -> {
                findButton(shuffleScene, RESET_DECK_BUTTON_SELECTOR).fire();
                assertResetCleanInFx(shuffleScene, shuffleController, russian, "сброс во время перемешивания");
                return null;
            });
            assertEquals(
                    false,
                    onFxThread(() -> shuffleController.tarot.phase()) == TarotPhase.SHUFFLING,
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
            WritableImage resetDuringShuffleFrame = snapshot(shuffleScene);
            save(resetDuringShuffleFrame, outputDirectory.resolve("13-reset-during-shuffle.png"));
            assertHasContent(resetDuringShuffleFrame, "сцена после сброса во время перемешивания");

            depleteMajorDeck(shuffleService);
            onFxThread(() -> {
                findButton(shuffleScene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitUntil(
                    "перемешивание перед новым раскладом",
                    () -> onFxThread(() -> shuffleController.tarot.phase()) == TarotPhase.SHUFFLING,
                    SCENARIO_TIMEOUT_MS
            );
            onFxThread(() -> {
                findButton(shuffleScene, FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            waitForAwaitingCovered(shuffleController, ONE_CARD_COUNT);
            waitUntil(
                    "призыв нового расклада после отмены перемешивания",
                    () -> oracleText.drawPrompt().contains(onFxThread(() -> shuffleController.chat.getText())),
                    SCENARIO_TIMEOUT_MS
            );
            Thread.sleep(SHUFFLE_CANCEL_SETTLE_DELAY_MS);
            assertEquals(
                    TarotPhase.AWAITING_CHOICE,
                    onFxThread(() -> shuffleController.tarot.phase()),
                    "запоздавший колбэк отменённого перемешивания не изменил новую сцену"
            );
            assertEquals(
                    1,
                    onFxThread(() -> shuffleController.tarot.slotCount()),
                    "новый расклад сохранил единственную карту после отмены перемешивания"
            );
            assertOracleVariant(
                    onFxThread(() -> shuffleController.chat.getText()),
                    oracleText.drawPrompt(),
                    "отменённое перемешивание не добавило фразу в новый расклад"
            );
            assertDeckCounter(
                    shuffleScene,
                    russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE, FULL_DECK_SIZE),
                    "счётчик полной колоды после отмены перемешивания"
            );
            WritableImage canceledShuffleFrame = snapshot(shuffleScene);
            save(canceledShuffleFrame, outputDirectory.resolve("13-cancel-shuffle-new-spread.png"));
            assertHasContent(canceledShuffleFrame, "новый расклад после отмены перемешивания");
            fireSlotClick(shuffleScene, shuffleController, 0);
            waitForCompletedSpread(shuffleController, oracleText, "");
            assertDeckCounter(
                    shuffleScene,
                    russian.deckCounter(DeckKind.FULL, FULL_DECK_SIZE - 1, FULL_DECK_SIZE),
                    "счётчик полной колоды после завершения нового расклада"
            );
        } finally {
            onFxThread(() -> {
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
        waitUntil("ожидание выбора обложек: " + expectedSlotCount, () -> onFxThread(() -> {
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
        }), SCENARIO_TIMEOUT_MS);
    }

    private static void waitForRevealedAndAwaiting(TarotController controller, int revealedSlotIndex) throws Exception {
        waitUntil("раскрытие слота " + revealedSlotIndex, () -> onFxThread(() -> {
            if (controller.tarot.phase() != TarotPhase.AWAITING_CHOICE) {
                return false;
            }
            return controller.tarot.slotState(revealedSlotIndex) == SlotRevealState.REVEALED;
        }), SCENARIO_TIMEOUT_MS);
    }

    private static void waitForCompletedSpread(
            TarotController controller,
            OracleTextVariants oracleText,
            String previousPredictionText
    ) throws Exception {
        waitUntil(
                "завершение расклада",
                () -> onFxThread(() -> controller.tarot.phase()) == TarotPhase.COMPLETE,
                SCENARIO_TIMEOUT_MS
        );
        waitUntil(
                "вступление Оракула после расклада",
                () -> oracleText.intro().contains(onFxThread(() -> controller.chat.getText())),
                SCENARIO_TIMEOUT_MS
        );
        waitUntilTextStable(
                controller,
                tarotController -> tarotController.prediction.getText(),
                previousPredictionText,
                SCENARIO_TIMEOUT_MS
        );
    }

    private static void waitForSimultaneousIntroAndPrediction(TarotController controller, OracleTextVariants oracleText)
            throws Exception {
        waitUntil("одновременный запуск вступления и предсказания", () -> onFxThread(() -> {
            String chatText = controller.chat.getText();
            String predictionText = controller.prediction.getText();
            return !predictionText.isBlank() && isPartialOracleVariant(chatText, oracleText.intro());
        }), SCENARIO_TIMEOUT_MS);
    }

    private static void runMinimumWindowFlow(
            Scene scene,
            TarotController controller,
            OracleTextService oracleService,
            Path outputDirectory
    ) throws Exception {
        OracleTextVariants oracleText = oracleService.variants(InterfaceLanguage.RU);
        Stage stage = onFxThread(() -> {
            if (scene.getWindow() instanceof Stage mainStage) {
                return mainStage;
            }
            throw new IllegalStateException("Сцена UI smoke не привязана к окну");
        });
        onFxThread(() -> {
            stage.setWidth(TarotApplication.MIN_WIDTH);
            stage.setHeight(TarotApplication.MIN_HEIGHT);
            return null;
        });
        waitUntil(
                "окно уменьшено до минимального размера",
                () -> onFxThread(() -> Math.abs(stage.getWidth() - TarotApplication.MIN_WIDTH) <= LAYOUT_TOLERANCE_PIXELS
                && Math.abs(stage.getHeight() - TarotApplication.MIN_HEIGHT) <= LAYOUT_TOLERANCE_PIXELS),
                SCENARIO_TIMEOUT_MS
        );
        forceLayout(scene);
        onFxThread(() -> {
            findButton(scene, FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        for (int slotIndex = 0; slotIndex < THREE_CARD_COUNT; slotIndex++) {
            fireSlotClick(scene, controller, slotIndex);
            if (slotIndex < THREE_CARD_COUNT - 1) {
                waitForRevealedAndAwaiting(controller, slotIndex);
            }
        }
        waitForCompletedSpread(controller, oracleText, "");
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PAST), 0);
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.PRESENT), 1);
        assertPositionLabel(scene, controller, oracleText.labelForPosition(SpreadPosition.FUTURE), 2);
        forceLayout(scene);
        assertMinimumWindowLayout(scene, controller);
        assertAppMenuUsableAtMinimumWindow(scene, controller);
        forceLayout(scene);
        assertCardTextFitsWithoutVerticalScrollBar(controller, "расклад на три карты на минимальном окне");
        assertPredictionRemainsScrollable(controller);
        WritableImage minimumWindowFrame = snapshot(scene);
        save(minimumWindowFrame, outputDirectory.resolve("14-min-window-three-cards.png"));
        assertHasContent(minimumWindowFrame, "расклад на три карты на минимальном окне");
    }

    private static void assertMinimumWindowLayout(Scene scene, TarotController controller) throws Exception {
        onFxThread(() -> {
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
        Bounds canvasBounds = boundsInScene(canvasNodeInFx(scene));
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
        Bounds canvasBounds = boundsInScene(canvasNodeInFx(scene));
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
            assertEquals(
                    slotIndex,
                    controller.tarot.hitTest(center.getX(), center.getY()),
                    "карта " + slotIndex + " доступна для выбора на минимальном окне"
            );
        }
    }

    private static void assertPositionLabelsInsideCanvas(Scene scene) {
        Bounds canvasBounds = boundsInScene(canvasNodeInFx(scene));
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
        waitUntil(
                "видимая парящая подпись позиции " + expectedText,
                () -> onFxThread(() -> positionLabel.isVisible()
                && positionLabel.getOpacity() >= LABEL_VISIBLE_OPACITY
                && positionLabel.getWidth() > LAYOUT_TOLERANCE_PIXELS
                && positionLabel.getHeight() > LAYOUT_TOLERANCE_PIXELS),
                SCENARIO_TIMEOUT_MS
        );
        double labelCenterX = onFxThread(() -> positionLabel.getLayoutX() + positionLabel.prefWidth(-1) * 0.5);
        int closestSlot = -1;
        double closestDistance = Double.MAX_VALUE;
        int slotCount = onFxThread(() -> controller.tarot.slotCount());
        for (int candidateIndex = 0; candidateIndex < slotCount; candidateIndex++) {
            int candidateSlotIndex = candidateIndex;
            Point2D candidateCenter = onFxThread(() -> controller.tarot.slotCenter(candidateSlotIndex));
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
        return onFxThread(() -> positionLabelsInFx(scene));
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

    private static void fireSlotClick(Scene scene, TarotController controller, int slotIndex) throws Exception {
        onFxThread(() -> {
            fireSlotClickInFx(scene, controller, slotIndex);
            return null;
        });
    }

    private static void fireSlotClickInFx(Scene scene, TarotController controller, int slotIndex) {
        Node canvasNode = canvasNodeInFx(scene);
        if (!(canvasNode instanceof Canvas canvas)) {
            throw new IllegalStateException("Не найдено полотно сцены карт #" + TarotView.CANVAS_ID);
        }
        Point2D center = controller.tarot.slotCenter(slotIndex);
        Event.fireEvent(canvas, createMouseClick(canvas, center.getX(), center.getY()));
    }

    private static Node canvasNode(Scene scene) throws Exception {
        return onFxThread(() -> canvasNodeInFx(scene));
    }

    private static Node canvasNodeInFx(Scene scene) {
        Node canvasNode = scene.lookup("#" + TarotView.CANVAS_ID);
        if (canvasNode == null) {
            throw new IllegalStateException("Не найдено полотно сцены карт #" + TarotView.CANVAS_ID);
        }
        return canvasNode;
    }

    private static void movePointerTo(Scene scene, double localX, double localY) throws Exception {
        fireCanvasMouseEvent(scene, MouseEvent.MOUSE_MOVED, localX, localY, MouseButton.NONE, false);
    }

    private static void fireCanvasMouseEvent(
            Scene scene,
            EventType<MouseEvent> eventType,
            double localX,
            double localY,
            MouseButton button,
            boolean primaryButtonDown
    ) throws Exception {
        onFxThread(() -> {
            Node canvasNode = canvasNodeInFx(scene);
            Event.fireEvent(
                    canvasNode,
                    createMouseEvent(canvasNode, eventType, localX, localY, button, primaryButtonDown)
            );
            return null;
        });
    }

    private static void assertGlobalCursorPolicy(Scene scene, TarotController controller) throws Exception {
        onFxThread(() -> {
            assertDefaultMagicCursorValueInFx(scene.getCursor(), "курсор сцены по умолчанию");
            assertDefaultMagicCursorValueInFx(scene.getRoot().getCursor(), "курсор корня сцены по умолчанию");
            assertDefaultMagicCursorValueInFx(canvasNodeInFx(scene).getCursor(), "курсор Canvas в покое");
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
            assertEquals(Cursor.TEXT, controller.questionField.getCursor(), "текстовый курсор поля вопроса");
            assertEquals(Cursor.TEXT, controller.chat.getCursor(), "текстовый курсор чата");
            assertEquals(Cursor.TEXT, controller.card.getCursor(), "текстовый курсор области карт");
            assertEquals(Cursor.TEXT, controller.prediction.getCursor(), "текстовый курсор предсказания");
            assertDistinctDefaultAndInteractiveCursorsInFx("глобальные курсоры приложения");
            return null;
        });
    }

    private static void assertDefaultMagicCursor(Node canvasNode, String description) throws Exception {
        Cursor cursor = onFxThread(canvasNode::getCursor);
        assertDefaultMagicCursorValueInFx(cursor, description);
    }

    private static void assertInteractiveCursor(Node canvasNode, String description) throws Exception {
        Cursor cursor = onFxThread(canvasNode::getCursor);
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

    private static void assertMagicCursorImageInFx(ImageCursor imageCursor, String description) {
        Image cursorImage = imageCursor.getImage();
        if (cursorImage == null || cursorImage.isError()) {
            throw new IllegalStateException("Изображение магического курсора недоступно: " + description);
        }
        if (Math.abs(imageCursor.getHotspotX() - AppCursors.HOTSPOT_X_PIXELS) > 0.001
                || Math.abs(imageCursor.getHotspotY() - AppCursors.HOTSPOT_Y_PIXELS) > 0.001) {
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

    private static MouseEvent createMouseEvent(
            Node target,
            EventType<MouseEvent> eventType,
            double localX,
            double localY,
            MouseButton button,
            boolean primaryButtonDown
    ) {
        return new MouseEvent(
                eventType,
                localX,
                localY,
                localX,
                localY,
                button,
                1,
                false,
                false,
                false,
                false,
                primaryButtonDown,
                false,
                false,
                false,
                false,
                false,
                false,
                false,
                new PickResult(target, localX, localY)
        );
    }

    private static MouseEvent createMouseClick(Node target, double localX, double localY) {
        return createMouseEvent(target, MouseEvent.MOUSE_CLICKED, localX, localY, MouseButton.PRIMARY, false);
    }

    private static void assertQuestionFieldKeepsFocus(Scene scene, TarotController controller) throws Exception {
        boolean hasFocus =
                onFxThread(() -> scene.getFocusOwner() == controller.questionField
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
        Label counterLabel = onFxThread(() -> deckCounterLabelInFx(scene, description));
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
        assertEquals(expectedMessages.fullDeckOneLabel(), buttonText(scene, FULL_DECK_ONE_BUTTON_SELECTOR), description);
        assertEquals(
                expectedMessages.majorArcanaOneLabel(),
                buttonText(scene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR),
                description
        );
        assertEquals(
                expectedMessages.fullDeckThreeLabel(),
                buttonText(scene, FULL_DECK_THREE_BUTTON_SELECTOR),
                description
        );
        assertEquals(
                expectedMessages.majorArcanaThreeLabel(),
                buttonText(scene, MAJOR_ARCANA_THREE_BUTTON_SELECTOR),
                description
        );
        assertEquals(expectedMessages.resetDeckLabel(), buttonText(scene, RESET_DECK_BUTTON_SELECTOR), description);
        assertEquals(
                expectedMessages.menuButtonLabel(),
                onFxThread(() -> controller.settingsMenu.getText()),
                description
        );
        assertEquals(expectedQuestionPrompt, onFxThread(() -> controller.questionField.getPromptText()), description);
        onFxThread(() -> {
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
        Node node = onFxThread(() -> scene.lookup(selector));
        if (!(node instanceof Button button)) {
            throw new IllegalStateException("Не найдена кнопка: " + selector);
        }
        return onFxThread(button::getText);
    }

    private static void assertSelectedLanguage(TarotController controller, InterfaceLanguage expectedLanguage)
            throws Exception {
        for (InterfaceLanguage languageOption : InterfaceLanguage.values()) {
            boolean isSelected = onFxThread(() -> settingsRadioButtonInFx(
                    controller,
                    LANGUAGE_ITEM_ID_PREFIX + languageOption.code()
            )
                .isSelected());
            assertEquals(languageOption == expectedLanguage, isSelected, "отметка активного языка "
                    + expectedLanguage);
        }
    }

    private static void selectLanguage(TarotController controller, InterfaceLanguage language) throws Exception {
        onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.APPLICATION);
            settingsRadioButtonInFx(controller, LANGUAGE_ITEM_ID_PREFIX + language.code()).fire();
            return null;
        });
    }

    private static void selectMusicTheme(TarotController controller, MusicTheme musicTheme) throws Exception {
        onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.SOUND);
            settingsRadioButtonInFx(controller, THEME_ITEM_ID_PREFIX + musicTheme.code()).fire();
            return null;
        });
    }

    private static void setMusicVolume(TarotController controller, double volumePercent) throws Exception {
        onFxThread(() -> {
            sliderInFx(controller, MUSIC_VOLUME_SLIDER_ID).setValue(volumePercent);
            return null;
        });
    }

    private static void setSfxVolume(TarotController controller, double volumePercent) throws Exception {
        onFxThread(() -> {
            sliderInFx(controller, SFX_VOLUME_SLIDER_ID).setValue(volumePercent);
            return null;
        });
    }

    private static void toggleMute(TarotController controller) throws Exception {
        onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.SOUND);
            settingsCheckBoxInFx(controller, MUTE_ITEM_ID).fire();
            return null;
        });
    }

    private static void openLink(TarotController controller, ExternalLink link) throws Exception {
        onFxThread(() -> {
            if (!controller.appMenu().isOpen()) {
                clickMenuTriggerInFx(controller);
            }
            appMenuButtonInFx(controller, LINK_ITEM_ID_PREFIX + link.code()).fire();
            return null;
        });
        waitUntil(
                "меню закрыто после перехода по ссылке",
                () -> onFxThread(() -> !controller.appMenu().isOpen()),
                SCENARIO_TIMEOUT_MS
        );
    }

    private static void assertSoundControls(TarotController controller, SoundSettings expected, String description)
            throws Exception {
        onFxThread(() -> {
            assertEquals(
                    (double) expected.musicVolumePercent(),
                    sliderInFx(controller, MUSIC_VOLUME_SLIDER_ID).getValue(),
                    description + ": громкость музыки"
            );
            assertEquals(
                    (double) expected.sfxVolumePercent(),
                    sliderInFx(controller, SFX_VOLUME_SLIDER_ID).getValue(),
                    description + ": громкость эффектов"
            );
            assertEquals(
                    expected.musicVolumePercent() + "%",
                    labelInFx(controller, MUSIC_VOLUME_VALUE_ID).getText(),
                    description + ": подпись громкости музыки"
            );
            assertEquals(
                    expected.sfxVolumePercent() + "%",
                    labelInFx(controller, SFX_VOLUME_VALUE_ID).getText(),
                    description + ": подпись громкости эффектов"
            );
            for (MusicTheme musicTheme : MusicTheme.values()) {
                RadioButton themeItem = settingsRadioButtonInFx(controller, THEME_ITEM_ID_PREFIX + musicTheme.code());
                assertEquals(
                        musicTheme == expected.musicTheme(),
                        themeItem.isSelected(),
                        description + ": выбранная музыкальная тема " + musicTheme
                );
            }
            CheckBox muteItem = settingsCheckBoxInFx(controller, MUTE_ITEM_ID);
            assertEquals(expected.muted(), muteItem.isSelected(), description + ": mute");
            CheckBox speechItem = settingsCheckBoxInFx(controller, ORACLE_SPEECH_ITEM_ID);
            assertEquals(expected.oracleSpeechEnabled(), speechItem.isSelected(), description + ": речь Оракула");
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
        throw new IllegalStateException("Текст не стабилизировался за " + timeoutMs + " мс");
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
        throw new IllegalStateException("Не дождались: " + description);
    }

    private static void checkUncaughtError() {
        Throwable uncaughtError = UNCAUGHT_ERROR.get();
        if (uncaughtError != null) {
            throw new IllegalStateException("Необработанное исключение FX", uncaughtError);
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
            for (int columnIndex = 0; columnIndex < width; columnIndex += PIXEL_SAMPLE_STEP) {
                int pixel = pixelReader.getArgb(columnIndex, rowIndex);
                if (pixel != referencePixel && pixel != 0) {
                    distinctPixelCount++;
                    if (distinctPixelCount > MIN_DISTINCT_PIXEL_COUNT) {
                        return;
                    }
                }
            }
        }
        throw new IllegalStateException("Пустое изображение кадра: " + frameName);
    }

    private static void assertFramesDiffer(WritableImage first, WritableImage second, String frameName) {
        if (first.getWidth() != second.getWidth() || first.getHeight() != second.getHeight()) {
            throw new IllegalStateException("Размеры кадров не совпадают: " + frameName);
        }
        PixelReader firstReader = first.getPixelReader();
        PixelReader secondReader = second.getPixelReader();
        int changedPixelCount = 0;
        for (int rowIndex = 0; rowIndex < (int) first.getHeight(); rowIndex += PIXEL_SAMPLE_STEP) {
            for (int columnIndex = 0; columnIndex < (int) first.getWidth(); columnIndex += PIXEL_SAMPLE_STEP) {
                if (firstReader.getArgb(columnIndex, rowIndex) != secondReader.getArgb(columnIndex, rowIndex)) {
                    changedPixelCount++;
                    if (changedPixelCount > MIN_CHANGED_PIXEL_COUNT) {
                        return;
                    }
                }
            }
        }
        throw new IllegalStateException("Кадры не отличаются: " + frameName);
    }

    private static void assertNonBlank(String text, String description) {
        if (text == null || text.isBlank()) {
            throw new IllegalStateException("Пустой обязательный текст: " + description);
        }
    }

    private static void assertEquals(Object expected, Object actual, String description) {
        if (!Objects.equals(expected, actual)) {
            throw new IllegalStateException(description + ": ожидалось " + expected + ", получено " + actual);
        }
    }
}

package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.SettingsTab;
import org.fxstudy.oraclefx.controller.SettingsWindow;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.controller.TarotControllerDependencies;
import org.fxstudy.oraclefx.launcher.TarotApplication;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.i18n.OracleInteractionSubject;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettings;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettings;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.OracleView;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.interaction.OracleSpiderLogic;
import org.fxstudy.oraclefx.ui.internal.oracle.OracleMetrics;
import org.fxstudy.oraclefx.utils.LinkOpenerRecorder;
import org.fxstudy.oraclefx.utils.RecordingSoundEffects;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * Группа сценариев UI-smoke: интерактивные объекты сцены Оракула, комета,
 * кулдаун, запрет во время печати/активного гадания/модалок (включая окно
 * ввода имени) и тумблеры «Интерактивные объекты» / «Фоновые события» с
 * двухколоночной раскладкой.
 */
// Фиксированный seed для воспроизводимого UI-smoke, не безопасность.
@SuppressWarnings("java:S2245")
public final class InteractionScenario {
    private static final long SHORT_HIDE_DELAY_MILLIS = 150L;
    private static final long LONG_HIDE_DELAY_MILLIS = 30_000L;
    private static final long COOLDOWN_ADVANCE_MILLIS = 2_000L;
    private static final long SPIDER_RANDOM_SEED = 152L;
    private static final long SPIDER_FADE_MILLIS = 300L;
    private static final long SPIDER_RUN_AWAY_SAMPLE_MILLIS = 350L;
    private static final long SPIDER_FRAME_SETTLE_MILLIS = 180L;
    private static final double ORACLE_POINT_X = 380.0;
    private static final double ORACLE_POINT_Y = 300.0;
    private static final double CRYSTAL_BALL_POINT_X = 380.0;
    private static final double CRYSTAL_BALL_POINT_Y = 618.0;
    private static final double CRYSTAL_BALL_STAND_POINT_X = 380.0;
    private static final double CRYSTAL_BALL_STAND_POINT_Y = 688.0;
    private static final double CANDLE_FLAME_POINT_X = 188.0;
    private static final double CANDLE_FLAME_POINT_Y = 616.0;
    private static final double EMPTY_POINT_X = 100.0;
    private static final double EMPTY_POINT_Y = 100.0;
    private static final double OUTSIDE_SCENE_POINT_X = OracleMetrics.LOGICAL_WIDTH + 40.0;
    private static final double OUTSIDE_SCENE_POINT_Y = 100.0;
    private static final String INTERACTIVE_OBJECTS_LABEL_KEY = "settings.graphics.interactiveObjects";
    private static final String BACKGROUND_EVENTS_LABEL_KEY = "settings.graphics.backgroundEvents";

    private InteractionScenario() {
    }

    public static void run(ScenarioFixture fixture) throws Exception {
        runIsolatedInteractionFlow(fixture.outputDirectory());
    }

    private static void runIsolatedInteractionFlow(Path outputDirectory) throws Exception {
        OracleTextService oracleService = ScenarioSupport.deterministicOracleService();
        OracleTextVariants russianOracle = oracleService.variants(InterfaceLanguage.RU);
        Preferences node = Preferences.userRoot().node("oraclefx-ui-smoke-interaction-" + UUID.randomUUID());
        InterfaceLanguagePreferences languagePreferences = new InterfaceLanguagePreferences(node);
        SoundSettingsPreferences soundPreferences = new SoundSettingsPreferences(node);
        KeyBindingsPreferences keyBindingsPreferences = new KeyBindingsPreferences(node);
        GraphicsSettingsPreferences graphicsPreferences = new GraphicsSettingsPreferences(node);
        ApplicationSettingsPreferences applicationPreferences = new ApplicationSettingsPreferences(node);
        applicationPreferences.save(ApplicationSettings.defaults().withUserName(ScenarioSupport.SMOKE_USER_NAME));
        LinkOpenerRecorder linkOpenerRecorder = new LinkOpenerRecorder();
        RecordingSoundEffects soundEffects = new RecordingSoundEffects();
        MutableClock clock = new MutableClock();
        AtomicReference<Scene> sceneReference = new AtomicReference<>();
        AtomicReference<TarotController> controllerReference = new AtomicReference<>();
        Stage stage = FxDriver.onFxThread(() -> {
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
                            ScenarioSupport.TYPING_FRAME_MILLIS,
                            linkOpenerRecorder,
                            linkOpenerRecorder,
                            soundEffects,
                            SilentMusicEngine.INSTANCE,
                                () -> {},
                            applicationPreferences,
                                text -> {},
                            (owner, title, suggestedFileName, filterDescription) -> Optional.empty(),
                            clock
                    );
                    return new TarotController(dependencies);
                }
                throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
            });
            Parent root = loader.load();
            TarotController controller = loader.getController();
            controller.chat.setHideDelayMillis(LONG_HIDE_DELAY_MILLIS);
            Scene scene = new Scene(root, ScenarioSupport.SCENE_WIDTH, ScenarioSupport.SCENE_HEIGHT);
            scene.getStylesheets().add(ScenarioSupport.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
            scene.getStylesheets().add(ScenarioSupport.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
            AppCursors.applyDefaultCursor(scene);
            Stage interactionStage = new Stage();
            interactionStage.setTitle("OracleFX UI smoke — интерактивная сцена");
            interactionStage.setScene(scene);
            interactionStage.setMinWidth(TarotApplication.MIN_WIDTH);
            interactionStage.setMinHeight(TarotApplication.MIN_HEIGHT);
            interactionStage.show();
            sceneReference.set(scene);
            controllerReference.set(controller);
            return interactionStage;
        });
        try {
            Scene scene = sceneReference.get();
            TarotController controller = controllerReference.get();
            Messages russian = new Messages(InterfaceLanguage.RU, Optional.of(ScenarioSupport.SMOKE_USER_NAME));
            Messages english = new Messages(InterfaceLanguage.EN, Optional.of(ScenarioSupport.SMOKE_USER_NAME));
            List<String> russianWelcome = ScenarioSupport.personalizedVariants(russian, russianOracle.welcome());

            FxDriver.waitUntil(
                    "приветствие Оракула допечатано перед интерактивными кликами",
                    () -> FxDriver.onFxThread(() -> russianWelcome.contains(controller.chat.getText())),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        GraphicsSettings.defaults(),
                        controller.graphicsSettings(),
                        "настройки интерактивности по умолчанию"
                );
                UiSmokeAssert.assertEquals(true, controller.oracle.isBackgroundEventsEnabled(), "события включены");
                ScenarioSupport.assertGraphicsSectionOrderInFx(controller);
                return null;
            });

            verifyTypingSkipPriority(scene, controller, russianWelcome);
            verifyReactionsAndCooldown(scene, controller, russian, clock, soundEffects, outputDirectory);
            verifyComet(scene, controller, outputDirectory);
            verifyBlockedByMenuModalsAndReading(scene, controller, russian, russianWelcome, clock);
            verifyTogglesAndTwoColumnLayout(scene, controller, russian, english, clock, graphicsPreferences, node);
            verifyDetailedSpider(scene, controller, clock, graphicsPreferences, outputDirectory);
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
        }
    }

    private static void verifyTypingSkipPriority(Scene scene, TarotController controller, List<String> russianWelcome)
            throws Exception {
        resetAndWaitForWelcomeTyping(scene, controller, russianWelcome);
        clickOraclePoint(scene, controller, EMPTY_POINT_X, EMPTY_POINT_Y);
        waitForWelcomeCompleted(controller, russianWelcome, "клик по пустому месту во время печати пропустил печать");
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(false, controller.oracle.isCometActive(), "пропуск печати не запустил комету");
            return null;
        });

        resetAndWaitForWelcomeTyping(scene, controller, russianWelcome);
        clickOraclePoint(scene, controller, ORACLE_POINT_X, ORACLE_POINT_Y);
        waitForWelcomeCompleted(controller, russianWelcome, "клик по объекту во время печати пропустил печать");
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.oracle.isCometActive(),
                    "клик по объекту во время печати не запустил комету"
            );
            return null;
        });
    }

    private static void resetAndWaitForWelcomeTyping(
            Scene scene,
            TarotController controller,
            List<String> russianWelcome
    ) throws Exception {
        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR).fire();
            return null;
        });
        FxDriver.waitUntil(
                "после сброса идёт печать приветствия",
                () -> FxDriver.onFxThread(() -> controller.chat.isSpeechVisible()
                && !russianWelcome.contains(controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void waitForWelcomeCompleted(
            TarotController controller,
            List<String> russianWelcome,
            String description
    ) throws Exception {
        FxDriver.waitUntil(
                description,
                () -> FxDriver.onFxThread(() -> russianWelcome.contains(controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void verifyReactionsAndCooldown(
            Scene scene,
            TarotController controller,
            Messages russian,
            MutableClock clock,
            RecordingSoundEffects soundEffects,
            Path outputDirectory
    ) throws Exception {
        long blipsBeforeOracle = ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
        clickOraclePoint(scene, controller, ORACLE_POINT_X, ORACLE_POINT_Y);
        waitForReaction(scene, controller, russian, OracleInteractionSubject.ORACLE, "реакция Оракула");
        FxDriver.waitUntil(
                "реакция Оракула напечатана с blip-речью",
                () -> FxDriver.onFxThread(() -> ScenarioSupport.countEvents(
                        soundEffects,
                        RecordingSoundEffects.ORACLE_BLIP_EVENT
                ) > blipsBeforeOracle),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        String oracleReaction = FxDriver.onFxThread(() -> controller.chat.getText());
        uiFrame(scene, controller, outputDirectory.resolve("19-interaction-oracle-reaction.png"));

        clock.advance(100L);
        clickOraclePoint(scene, controller, CRYSTAL_BALL_POINT_X, CRYSTAL_BALL_POINT_Y);
        Thread.sleep(ScenarioSupport.INITIAL_ANIMATION_DELAY_MS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    oracleReaction,
                    controller.chat.getText(),
                    "повторный клик во время кулдауна не заменил реплику"
            );
            return null;
        });

        clock.advance(COOLDOWN_ADVANCE_MILLIS);
        clickOraclePoint(scene, controller, CRYSTAL_BALL_STAND_POINT_X, CRYSTAL_BALL_STAND_POINT_Y);
        waitForReaction(scene, controller, russian, OracleInteractionSubject.CRYSTAL_BALL, "реакция хрустального шара");

        clock.advance(COOLDOWN_ADVANCE_MILLIS);
        clickOraclePoint(scene, controller, CANDLE_FLAME_POINT_X, CANDLE_FLAME_POINT_Y);
        waitForReaction(scene, controller, russian, OracleInteractionSubject.CANDLES_TABLE, "реакция свечей и стола");
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(true, controller.chat.isSpeechVisible(), "реакция видна в речевом облаке");
            controller.chat.setHideDelayMillis(SHORT_HIDE_DELAY_MILLIS);
            controller.chat.completeSpeech();
            return null;
        });
        FxDriver.waitUntil(
                "мини-диалог скрылся по таймеру",
                () -> FxDriver.onFxThread(() -> !controller.chat.isSpeechVisible() && !controller.chat.isVisible()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            controller.chat.setHideDelayMillis(LONG_HIDE_DELAY_MILLIS);
            return null;
        });
    }

    private static void verifyComet(Scene scene, TarotController controller, Path outputDirectory) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.oracle.cancelComet();
            return null;
        });
        clickOraclePoint(scene, controller, OUTSIDE_SCENE_POINT_X, OUTSIDE_SCENE_POINT_Y);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.oracle.isCometActive(),
                    "клик вне логической сцены не запустил комету"
            );
            return null;
        });
        clickOraclePoint(scene, controller, EMPTY_POINT_X, EMPTY_POINT_Y);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(true, controller.oracle.isCometActive(), "клик по пустому месту запустил комету");
            UiSmokeAssert.assertEquals(1, controller.oracle.activeCometCount(), "на фоне одна комета");
            return null;
        });
        uiFrame(scene, controller, outputDirectory.resolve("19-interaction-comet.png"));
    }

    private static void verifyBlockedByMenuModalsAndReading(
            Scene scene,
            TarotController controller,
            Messages russian,
            List<String> russianWelcome,
            MutableClock clock
    ) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.oracle.cancelComet();
            controller.chat.setText("base");
            return null;
        });
        clock.advance(COOLDOWN_ADVANCE_MILLIS);

        ScenarioSupport.openAppMenu(controller);
        clickOraclePoint(scene, controller, ORACLE_POINT_X, ORACLE_POINT_Y);
        clickOraclePoint(scene, controller, EMPTY_POINT_X, EMPTY_POINT_Y);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals("base", controller.chat.getText(), "открытое меню блокирует объекты");
            UiSmokeAssert.assertEquals(false, controller.oracle.isCometActive(), "открытое меню блокирует комету");
            controller.appMenu().hide();
            return null;
        });

        openGraphicsSettings(controller);
        clickOraclePoint(scene, controller, ORACLE_POINT_X, ORACLE_POINT_Y);
        clickOraclePoint(scene, controller, EMPTY_POINT_X, EMPTY_POINT_Y);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals("base", controller.chat.getText(), "окно настроек блокирует объекты");
            UiSmokeAssert.assertEquals(false, controller.oracle.isCometActive(), "окно настроек блокирует комету");
            return null;
        });

        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.APPLICATION);
            ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_BUTTON_ID).fire();
            return null;
        });
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    true,
                    settingsOverlay(controller).isVisible(),
                    "подтверждение очистки истории открыто"
            );
            return null;
        });
        clickOraclePoint(scene, controller, ORACLE_POINT_X, ORACLE_POINT_Y);
        clickOraclePoint(scene, controller, EMPTY_POINT_X, EMPTY_POINT_Y);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals("base", controller.chat.getText(), "подтверждение блокирует объекты");
            UiSmokeAssert.assertEquals(false, controller.oracle.isCometActive(), "подтверждение блокирует комету");
            ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CANCEL_BUTTON_ID).fire();
            return null;
        });
        closeSettingsWindow(controller, "окно настроек закрыто перед проверкой истории");

        ScenarioSupport.openAppMenu(controller);
        FxDriver.onFxThread(() -> {
            controller.appMenu().itemButtons().get(1).fire();
            return null;
        });
        FxDriver.waitUntil(
                "окно истории открыто",
                () -> FxDriver.onFxThread(() -> controller.historyWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        clickOraclePoint(scene, controller, ORACLE_POINT_X, ORACLE_POINT_Y);
        clickOraclePoint(scene, controller, EMPTY_POINT_X, EMPTY_POINT_Y);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals("base", controller.chat.getText(), "окно истории блокирует объекты");
            UiSmokeAssert.assertEquals(false, controller.oracle.isCometActive(), "окно истории блокирует комету");
            return null;
        });
        FxDriver.fireSceneKey(controller.historyWindow().scene(), KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "окно истории закрыто",
                () -> FxDriver.onFxThread(() -> !controller.historyWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );

        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        FxDriver.waitUntil(
                "активное гадание запущено",
                () -> FxDriver.onFxThread(controller::hasActiveReading),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        clock.advance(COOLDOWN_ADVANCE_MILLIS);
        clickOraclePoint(scene, controller, ORACLE_POINT_X, ORACLE_POINT_Y);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(false, controller.oracle.isCometActive(), "активное гадание блокирует комету");
            if (reactionVariant(russian, OracleInteractionSubject.ORACLE, controller.chat.getText()) >= 0) {
                throw new IllegalStateException("Активное гадание не должно запускать реакцию Оракула");
            }
            return null;
        });
        clickOraclePoint(scene, controller, EMPTY_POINT_X, EMPTY_POINT_Y);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(false, controller.oracle.isCometActive(), "пустой клик в гадании без кометы");
            ScenarioSupport.findButton(scene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR).fire();
            return null;
        });
        FxDriver.waitUntil(
                "приветствие после сброса для продолжения сценария",
                () -> FxDriver.onFxThread(() -> russianWelcome.contains(controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void verifyTogglesAndTwoColumnLayout(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            MutableClock clock,
            GraphicsSettingsPreferences graphicsPreferences,
            Preferences node
    ) throws Exception {
        openGraphicsSettings(controller);
        FxDriver.onFxThread(() -> {
            GridPane grid = animationsGrid(controller);
            UiSmokeAssert.assertEquals(2, grid.getColumnConstraints().size(), "двухколоночная сетка тумблеров");
            UiSmokeAssert.assertEquals(
                    50.0,
                    grid.getColumnConstraints().get(0).getPercentWidth(),
                    "ширина первой колонки"
            );
            UiSmokeAssert.assertEquals(
                    50.0,
                    grid.getColumnConstraints().get(1).getPercentWidth(),
                    "ширина второй колонки"
            );
            CheckBox particles = ScenarioSupport.settingsCheckBoxInFx(controller, ScenarioSupport.PARTICLES_TOGGLE_ID);
            CheckBox cardAnimations =
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID);
            CheckBox oracleAnimations =
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.ORACLE_ANIMATIONS_TOGGLE_ID);
            CheckBox interactive =
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.INTERACTIVE_OBJECTS_TOGGLE_ID);
            CheckBox background =
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.BACKGROUND_EVENTS_TOGGLE_ID);
            UiSmokeAssert.assertEquals(0, GridPane.getColumnIndex(particles), "частицы в левой колонке");
            UiSmokeAssert.assertEquals(1, GridPane.getColumnIndex(cardAnimations), "анимации карт в правой колонке");
            UiSmokeAssert.assertEquals(0, GridPane.getRowIndex(particles), "частицы в первой строке");
            UiSmokeAssert.assertEquals(0, GridPane.getRowIndex(cardAnimations), "анимации карт в первой строке");
            UiSmokeAssert.assertEquals(1, GridPane.getRowIndex(oracleAnimations), "анимация Оракула во второй строке");
            UiSmokeAssert.assertEquals(
                    russian.interactiveObjectsLabel(),
                    interactive.getText(),
                    "русская подпись интерактивных объектов"
            );
            UiSmokeAssert.assertEquals(
                    russian.backgroundEventsLabel(),
                    background.getText(),
                    "русская подпись фоновых событий"
            );
            UiSmokeAssert.assertEquals(true, interactive.isSelected(), "интерактивные объекты включены по умолчанию");
            UiSmokeAssert.assertEquals(true, background.isSelected(), "фоновые события включены по умолчанию");
            interactive.fire();
            return null;
        });
        FxDriver.onFxThread(() -> {
            CheckBox interactive =
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.INTERACTIVE_OBJECTS_TOGGLE_ID);
            CheckBox particles = ScenarioSupport.settingsCheckBoxInFx(controller, ScenarioSupport.PARTICLES_TOGGLE_ID);
            CheckBox oracleAnimations =
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.ORACLE_ANIMATIONS_TOGGLE_ID);
            UiSmokeAssert.assertEquals(false, interactive.isSelected(), "интерактивные объекты выключены");
            UiSmokeAssert.assertEquals(true, particles.isSelected(), "частицы не зависят от интерактивных объектов");
            UiSmokeAssert.assertEquals(
                    true,
                    oracleAnimations.isSelected(),
                    "анимация Оракула не зависит от интерактивных объектов"
            );
            UiSmokeAssert.assertEquals(
                    GraphicsSettings.defaults().withInteractiveObjectsEnabled(false),
                    controller.graphicsSettings(),
                    "настройка интерактивных объектов применена сразу"
            );
            UiSmokeAssert.assertEquals(
                    GraphicsSettings.defaults().withInteractiveObjectsEnabled(false),
                    graphicsPreferences.load(),
                    "настройка интерактивных объектов сохранена"
            );
            return null;
        });
        closeSettingsWindow(controller, "окно настроек закрыто после отключения объектов");
        FxDriver.onFxThread(() -> {
            controller.oracle.cancelComet();
            controller.chat.setText("base");
            return null;
        });
        clock.advance(COOLDOWN_ADVANCE_MILLIS);
        clickOraclePoint(scene, controller, ORACLE_POINT_X, ORACLE_POINT_Y);
        clickOraclePoint(scene, controller, EMPTY_POINT_X, EMPTY_POINT_Y);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals("base", controller.chat.getText(), "выключенные объекты не реагируют");
            UiSmokeAssert.assertEquals(true, controller.oracle.isCometActive(), "комета остаётся независимой");
            controller.oracle.cancelComet();
            return null;
        });

        openGraphicsSettings(controller);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.BACKGROUND_EVENTS_TOGGLE_ID).fire();
            return null;
        });
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.oracle.isBackgroundEventsEnabled(),
                    "флаг фоновых событий применён к Оракулу"
            );
            UiSmokeAssert.assertEquals(
                    GraphicsSettings.defaults().withInteractiveObjectsEnabled(false).withBackgroundEventsEnabled(false),
                    graphicsPreferences.load(),
                    "фоновые события сохранены"
            );
            return null;
        });
        closeSettingsWindow(controller, "окно настроек закрыто после отключения фоновых событий");
        FxDriver.onFxThread(() -> {
            controller.oracle.cancelComet();
            controller.chat.setText("base");
            return null;
        });
        clock.advance(COOLDOWN_ADVANCE_MILLIS);
        clickOraclePoint(scene, controller, EMPTY_POINT_X, EMPTY_POINT_Y);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.oracle.isCometActive(),
                    "выключенные фоновые события не запускают комету"
            );
            return null;
        });

        openGraphicsSettings(controller);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.INTERACTIVE_OBJECTS_TOGGLE_ID).fire();
            ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.BACKGROUND_EVENTS_TOGGLE_ID).fire();
            return null;
        });
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    GraphicsSettings.defaults(),
                    controller.graphicsSettings(),
                    "оба тумблера возвращены в исходное состояние"
            );
            UiSmokeAssert.assertEquals(GraphicsSettings.defaults(), graphicsPreferences.load(), "возврат сохранён");
            return null;
        });
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        selectGraphicsTab(controller);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    english.interactiveObjectsLabel(),
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.INTERACTIVE_OBJECTS_TOGGLE_ID).getText(),
                    "английская подпись интерактивных объектов"
            );
            UiSmokeAssert.assertEquals(
                    english.backgroundEventsLabel(),
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.BACKGROUND_EVENTS_TOGGLE_ID).getText(),
                    "английская подпись фоновых событий"
            );
            UiSmokeAssert.assertEquals(
                    ScenarioSupport.resourceText(InterfaceLanguage.EN, INTERACTIVE_OBJECTS_LABEL_KEY),
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.INTERACTIVE_OBJECTS_TOGGLE_ID).getText(),
                    "ключ английской подписи интерактивных объектов"
            );
            UiSmokeAssert.assertEquals(
                    ScenarioSupport.resourceText(InterfaceLanguage.EN, BACKGROUND_EVENTS_LABEL_KEY),
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.BACKGROUND_EVENTS_TOGGLE_ID).getText(),
                    "ключ английской подписи фоновых событий"
            );
            return null;
        });
        closeSettingsWindow(controller, "окно настроек закрыто после смены языка");

        FxDriver.onFxThread(() -> {
            controller.chat.setText("base");
            return null;
        });
        clock.advance(COOLDOWN_ADVANCE_MILLIS);
        clickOraclePoint(scene, controller, ORACLE_POINT_X, ORACLE_POINT_Y);
        waitForReaction(scene, controller, english, OracleInteractionSubject.ORACLE, "английская реакция Оракула");
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    english.interactionReaction(OracleInteractionSubject.ORACLE, 0).isBlank(),
                    false,
                    "английский текст реакции не пуст"
            );
            return null;
        });
        ScenarioSupport.openSettingsWindowViaMenu(controller);
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        FxDriver.waitUntil(
                "реакция Оракула переведена на русский на лету",
                () -> FxDriver.onFxThread(() -> reactionVariant(
                        russian,
                        OracleInteractionSubject.ORACLE,
                        controller.chat.getText()
                ) >= 0),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        closeSettingsWindow(controller, "окно настроек закрыто после возврата языка");
        UiSmokeAssert.assertEquals(
                GraphicsSettings.defaults(),
                graphicsPreferences.load(),
                "смена языка не сбросила настройки интерактивности"
        );
        UiSmokeAssert.assertEquals(
                "ru",
                node.get(InterfaceLanguagePreferences.LANGUAGE_KEY, null),
                "язык сохранён в изолированном хранилище"
        );
    }

    private static void verifyDetailedSpider(
            Scene scene,
            TarotController controller,
            MutableClock clock,
            GraphicsSettingsPreferences graphicsPreferences,
            Path outputDirectory
    ) throws Exception {
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    OracleVariant.FAST,
                    controller.oracle.oracleVariant(),
                    "к проверке паука Оракул в быстром варианте"
            );
            controller.oracle.configureAmbientEventDependencies(clock::millis, new Random(SPIDER_RANDOM_SEED));
            return null;
        });

        clock.advance(OracleSpiderLogic.MAX_APPEARANCE_INTERVAL_MILLIS);
        Thread.sleep(SPIDER_FRAME_SETTLE_MILLIS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(false, controller.oracle.isSpiderVisible(), "в FAST паука нет");
            UiSmokeAssert.assertEquals(0, controller.oracle.activeSpiderCount(), "в FAST нет активного паука");
            return null;
        });

        selectOracleVariant(controller, SettingsWindow.ORACLE_VARIANT_DETAILED_ID);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    OracleVariant.DETAILED,
                    controller.oracle.oracleVariant(),
                    "Оракул переключён на детальный перед появлением паука"
            );
            return null;
        });
        FxDriver.onFxThread(() -> {
            controller.userNameSetupWindow().show(scene.getWindow());
            return null;
        });
        FxDriver.waitUntil(
                "окно ввода имени открыто для проверки блокировки ambient-событий",
                () -> FxDriver.onFxThread(() -> controller.userNameSetupWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        clock.advance(OracleSpiderLogic.MAX_APPEARANCE_INTERVAL_MILLIS);
        Thread.sleep(SPIDER_FRAME_SETTLE_MILLIS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.oracle.isSpiderVisible(),
                    "окно ввода имени блокирует появление паука"
            );
            UiSmokeAssert.assertEquals(
                    0,
                    controller.oracle.activeSpiderCount(),
                    "при открытом окне ввода имени паука нет"
            );
            controller.userNameSetupWindow().hide();
            return null;
        });
        FxDriver.waitUntil(
                "окно ввода имени закрыто после проверки блокировки ambient-событий",
                () -> FxDriver.onFxThread(() -> !controller.userNameSetupWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        clock.advance(OracleSpiderLogic.MAX_APPEARANCE_INTERVAL_MILLIS);
        FxDriver.waitUntil(
                "паук появился в детальном Оракуле через управляемый интервал",
                () -> FxDriver.onFxThread(controller.oracle::isSpiderVisible),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(1, controller.oracle.activeSpiderCount(), "одновременно не более одного паука");
            UiSmokeAssert.assertEquals(false, controller.oracle.isSpiderRunningAway(), "до клика паук спокоен");
            return null;
        });
        clock.advance(SPIDER_FADE_MILLIS);
        Thread.sleep(SPIDER_FRAME_SETTLE_MILLIS);
        uiFrame(scene, controller, outputDirectory.resolve("19-interaction-spider.png"));

        double[] spiderCenter = FxDriver.onFxThread(() -> new double[] {
                controller.oracle.spiderLogicalX(),
                controller.oracle.spiderLogicalY(),
        });
        clickOraclePoint(
                scene,
                controller,
                spiderCenter[0],
                spiderCenter[1] - OracleSpiderLogic.HIT_RADIUS_LOGICAL - 16.0
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(true, controller.oracle.isSpiderVisible(), "клик вне области паука его не скрыл");
            UiSmokeAssert.assertEquals(
                    false,
                    controller.oracle.isSpiderRunningAway(),
                    "клик вне области паука не запустил убегание"
            );
            UiSmokeAssert.assertEquals(
                    true,
                    controller.oracle.isCometActive(),
                    "клик вне паука остался свободным кликом"
            );
            controller.oracle.cancelComet();
            return null;
        });

        clickOraclePoint(scene, controller, spiderCenter[0], spiderCenter[1]);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(true, controller.oracle.isSpiderRunningAway(), "клик по пауку запустил убегание");
            UiSmokeAssert.assertEquals(1, controller.oracle.activeSpiderCount(), "убегающий паук остаётся один");
            return null;
        });
        clock.advance(SPIDER_RUN_AWAY_SAMPLE_MILLIS);
        Thread.sleep(SPIDER_FRAME_SETTLE_MILLIS);
        uiFrame(scene, controller, outputDirectory.resolve("19-interaction-spider-escape.png"));
        clock.advance(OracleSpiderLogic.RUN_AWAY_DURATION_MILLIS);
        FxDriver.waitUntil(
                "паук убежал после клика",
                () -> FxDriver.onFxThread(() -> !controller.oracle.isSpiderVisible()
                && !controller.oracle.isSpiderRunningAway()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        Thread.sleep(SPIDER_FRAME_SETTLE_MILLIS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(0, controller.oracle.activeSpiderCount(), "после побега паука нет");
            return null;
        });

        clock.advance(OracleSpiderLogic.MAX_APPEARANCE_INTERVAL_MILLIS);
        FxDriver.waitUntil(
                "паук появился снова через следующий интервал",
                () -> FxDriver.onFxThread(controller.oracle::isSpiderVisible),
                FxDriver.SCENARIO_TIMEOUT_MS
        );

        toggleBackgroundEvents(controller, false);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.oracle.isSpiderVisible(),
                    "выключение фоновых событий скрыло паука"
            );
            UiSmokeAssert.assertEquals(
                    GraphicsSettings.defaults().withOracleVariant(OracleVariant.DETAILED).withBackgroundEventsEnabled(
                            false
                    ),
                    graphicsPreferences.load(),
                    "выключение фоновых событий сохранено"
            );
            return null;
        });
        clock.advance(OracleSpiderLogic.MAX_APPEARANCE_INTERVAL_MILLIS);
        Thread.sleep(SPIDER_FRAME_SETTLE_MILLIS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.oracle.isSpiderVisible(),
                    "при выключенных фоновых событиях паук не появляется"
            );
            UiSmokeAssert.assertEquals(
                    0,
                    controller.oracle.activeSpiderCount(),
                    "при выключенных фоновых событиях паук отсутствует"
            );
            return null;
        });

        toggleBackgroundEvents(controller, true);
        clock.advance(OracleSpiderLogic.MAX_APPEARANCE_INTERVAL_MILLIS);
        FxDriver.waitUntil(
                "после включения фоновых событий паук вернулся",
                () -> FxDriver.onFxThread(controller.oracle::isSpiderVisible),
                FxDriver.SCENARIO_TIMEOUT_MS
        );

        ScenarioSupport.openAppMenu(controller);
        FxDriver.waitUntil(
                "открытое меню скрывает паука",
                () -> FxDriver.onFxThread(() -> !controller.oracle.isSpiderVisible()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        clock.advance(OracleSpiderLogic.MAX_APPEARANCE_INTERVAL_MILLIS);
        Thread.sleep(SPIDER_FRAME_SETTLE_MILLIS);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(false, controller.oracle.isSpiderVisible(), "в открытом меню паук не появляется");
            controller.appMenu().hide();
            return null;
        });
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    false,
                    controller.oracle.isSpiderVisible(),
                    "сразу после закрытия меню паук не появляется"
            );
            return null;
        });
        clock.advance(OracleSpiderLogic.MAX_APPEARANCE_INTERVAL_MILLIS);
        FxDriver.waitUntil(
                "после закрытия меню паук вернулся",
                () -> FxDriver.onFxThread(controller.oracle::isSpiderVisible),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                GraphicsSettings.defaults().withOracleVariant(OracleVariant.DETAILED),
                graphicsPreferences.load(),
                "возврат фоновых событий сохранён перед завершением сценария"
        );
    }

    private static void selectOracleVariant(TarotController controller, String radioButtonId) throws Exception {
        openGraphicsSettings(controller);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsRadioButtonInFx(controller, radioButtonId).fire();
            return null;
        });
        closeSettingsWindow(controller, "окно настроек закрыто после выбора варианта Оракула");
    }

    private static void toggleBackgroundEvents(TarotController controller, boolean expectedEnabled) throws Exception {
        openGraphicsSettings(controller);
        FxDriver.onFxThread(() -> {
            CheckBox background =
                    ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.BACKGROUND_EVENTS_TOGGLE_ID);
            UiSmokeAssert.assertEquals(
                    !expectedEnabled,
                    background.isSelected(),
                    "исходное состояние тумблера фоновых событий"
            );
            background.fire();
            return null;
        });
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    expectedEnabled,
                    controller.graphicsSettings().backgroundEventsEnabled(),
                    "тумблер фоновых событий применён сразу"
            );
            UiSmokeAssert.assertEquals(
                    expectedEnabled,
                    controller.oracle.isBackgroundEventsEnabled(),
                    "флаг фоновых событий применён к сцене Оракула"
            );
            return null;
        });
        closeSettingsWindow(controller, "окно настроек закрыто после переключения фоновых событий");
    }

    private static void openGraphicsSettings(TarotController controller) throws Exception {
        ScenarioSupport.openSettingsWindowViaMenu(controller);
        selectGraphicsTab(controller);
    }

    private static void selectGraphicsTab(TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
            FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
            return null;
        });
    }

    private static void closeSettingsWindow(TarotController controller, String description) throws Exception {
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                description,
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static GridPane animationsGrid(TarotController controller) {
        Node node = controller.settingsWindow().findNodeById(SettingsWindow.ANIMATIONS_TOGGLE_GRID_ID);
        if (!(node instanceof GridPane grid)) {
            throw new IllegalStateException("Не найдена сетка тумблеров секции Анимации");
        }
        return grid;
    }

    private static Node settingsOverlay(TarotController controller) {
        return ScenarioSupport.settingsNodeInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_OVERLAY_ID);
    }

    private static void clickOraclePoint(Scene scene, TarotController controller, double logicalX, double logicalY)
            throws Exception {
        FxDriver.onFxThread(() -> {
            OracleView oracle = controller.oracle;
            double scale = OracleMetrics.scale(oracle.getHeight());
            double translateX = OracleMetrics.translateX(oracle.getWidth(), oracle.getHeight());
            Point2D scenePoint = oracle.localToScene(translateX + logicalX * scale, logicalY * scale);
            Node root = scene.getRoot();
            Event.fireEvent(root, FxDriver.createMouseClick(root, scenePoint.getX(), scenePoint.getY()));
            return null;
        });
    }

    private static void waitForReaction(
            Scene scene,
            TarotController controller,
            Messages messages,
            OracleInteractionSubject subject,
            String description
    ) throws Exception {
        FxDriver.waitUntil(
                description + " напечатана в облаке",
                () -> FxDriver.onFxThread(() -> reactionVariant(messages, subject, controller.chat.getText()) >= 0),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.forceLayout(scene);
    }

    private static void uiFrame(Scene scene, TarotController controller, Path target) throws Exception {
        FxDriver.forceLayout(scene);
        WritableImage frame = FxDriver.snapshot(scene);
        FxDriver.save(frame, target);
        UiSmokeAssert.assertHasContent(frame, "кадр интерактивной сцены");
    }

    private static int reactionVariant(Messages messages, OracleInteractionSubject subject, String text) {
        for (int variantIndex = 0; variantIndex < OracleInteractionSubject.VARIANT_COUNT; variantIndex++) {
            if (messages.interactionReaction(subject, variantIndex).equals(text)) {
                return variantIndex;
            }
        }
        return -1;
    }

    private static final class MutableClock extends Clock {
        private Instant instant = Instant.parse("2026-01-01T00:00:00Z");
        private final ZoneId zone = ZoneOffset.UTC;

        void advance(long deltaMillis) {
            instant = instant.plusMillis(deltaMillis);
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId updatedZone) {
            return Clock.fixed(instant, updatedZone);
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}

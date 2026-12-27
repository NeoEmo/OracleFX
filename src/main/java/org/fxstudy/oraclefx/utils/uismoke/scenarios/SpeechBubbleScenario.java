package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.SettingsTab;
import org.fxstudy.oraclefx.controller.SettingsWindow;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.controller.TarotControllerDependencies;
import org.fxstudy.oraclefx.launcher.TarotApplication;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettings;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.OracleSpeechBubble;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.speech.DetailedSpeechBubbleRenderer;
import org.fxstudy.oraclefx.utils.LinkOpenerRecorder;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * Группа сценариев UI-smoke: речевое облако Оракула вместо TextArea чата.
 */
public final class SpeechBubbleScenario {
    private static final long SHORT_HIDE_DELAY_MILLIS = 300L;
    private static final long LONG_HIDE_DELAY_MILLIS = 5_000L;
    private static final long LIVE_SWITCH_HIDE_DELAY_MILLIS = 30_000L;

    private static void runSpeechBubbleFlow(ScenarioFixture fixture) throws Exception {
        Scene mainScene = fixture.scene();
        TarotController mainController = fixture.controller();
        FxDriver.onFxThread(() -> {
            assertBubbleSceneStructureInFx(mainScene, mainController);
            return null;
        });
        runIsolatedSpeechBubbleFlow(fixture.outputDirectory());
    }

    private static void runIsolatedSpeechBubbleFlow(Path outputDirectory) throws Exception {
        OracleTextService oracleService = ScenarioSupport.deterministicOracleService();
        OracleTextVariants russianOracle = oracleService.variants(InterfaceLanguage.RU);
        OracleTextVariants englishOracle = oracleService.variants(InterfaceLanguage.EN);
        Preferences node = Preferences.userRoot().node("oraclefx-ui-smoke-speech-bubble-" + UUID.randomUUID());
        InterfaceLanguagePreferences languagePreferences = new InterfaceLanguagePreferences(node);
        SoundSettingsPreferences soundPreferences = new SoundSettingsPreferences(node);
        KeyBindingsPreferences keyBindingsPreferences = new KeyBindingsPreferences(node);
        GraphicsSettingsPreferences graphicsPreferences = new GraphicsSettingsPreferences(node);
        ApplicationSettingsPreferences applicationPreferences = new ApplicationSettingsPreferences(node);
        applicationPreferences.save(ApplicationSettings.defaults().withUserName(ScenarioSupport.SMOKE_USER_NAME));
        Messages russianMessages = new Messages(InterfaceLanguage.RU, Optional.of(ScenarioSupport.SMOKE_USER_NAME));
        Messages englishMessages = new Messages(InterfaceLanguage.EN, Optional.of(ScenarioSupport.SMOKE_USER_NAME));
        List<String> russianWelcome = ScenarioSupport.personalizedVariants(russianMessages, russianOracle.welcome());
        List<String> englishWelcome = ScenarioSupport.personalizedVariants(englishMessages, englishOracle.welcome());
        LinkOpenerRecorder linkOpenerRecorder = new LinkOpenerRecorder();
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
                            SilentSoundEffects.INSTANCE,
                            SilentMusicEngine.INSTANCE,
                                () -> {},
                            applicationPreferences,
                                text -> {},
                            (owner, title, suggestedFileName, filterDescription) -> Optional.empty(),
                            Clock.systemUTC()
                    );
                    return new TarotController(dependencies);
                }
                throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
            });
            Parent root = loader.load();
            TarotController controller = loader.getController();
            controller.chat.setHideDelayMillis(SHORT_HIDE_DELAY_MILLIS);
            Scene scene = new Scene(root, ScenarioSupport.SCENE_WIDTH, ScenarioSupport.SCENE_HEIGHT);
            scene.getStylesheets().add(ScenarioSupport.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
            scene.getStylesheets().add(ScenarioSupport.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
            AppCursors.applyDefaultCursor(scene);
            Stage speechStage = new Stage();
            speechStage.setTitle("OracleFX UI smoke — речевое облако Оракула");
            speechStage.setScene(scene);
            speechStage.setMinWidth(TarotApplication.MIN_WIDTH);
            speechStage.setMinHeight(TarotApplication.MIN_HEIGHT);
            speechStage.show();
            sceneReference.set(scene);
            controllerReference.set(controller);
            return speechStage;
        });
        try {
            Scene scene = sceneReference.get();
            TarotController controller = controllerReference.get();
            FxDriver.onFxThread(() -> {
                assertBubbleSceneStructureInFx(scene, controller);
                return null;
            });

            FxDriver.waitUntil(
                    "облако Оракула показывает печать приветствия",
                    () -> FxDriver.onFxThread(() -> {
                        OracleSpeechBubble bubble = controller.chat;
                        return bubble.isSpeechVisible()
                        && bubble.isVisible()
                        && !bubble.getText().isEmpty()
                        && ScenarioSupport.isPartialOracleVariant(bubble.getText(), russianWelcome);
                    }),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.forceLayout(scene);
            FxDriver.onFxThread(() -> {
                assertBubbleLayoutInScene(scene, controller);
                return null;
            });
            WritableImage visibleFrame = FxDriver.snapshot(scene);
            FxDriver.save(visibleFrame, outputDirectory.resolve("18-speech-bubble-visible.png"));
            UiSmokeAssert.assertHasContent(visibleFrame, "речевое облако Оракула с репликой");

            skipActiveSpeech(controller);
            String welcomeText = FxDriver.onFxThread(() -> controller.chat.getText());
            if (!russianWelcome.contains(welcomeText)) {
                throw new IllegalStateException("Пропуск не допечатал приветствие в облаке: «" + welcomeText + "»");
            }
            UiSmokeAssert.assertEquals(
                    true,
                    FxDriver.onFxThread(() -> controller.chat.isSpeechVisible()),
                    "облако остаётся видимым после пропуска до истечения таймера"
            );
            waitForBubbleHidden(controller, "скрытие облака по таймеру после окончания печати");
            FxDriver.forceLayout(scene);
            WritableImage hiddenFrame = FxDriver.snapshot(scene);
            FxDriver.save(hiddenFrame, outputDirectory.resolve("18-speech-bubble-hidden.png"));
            UiSmokeAssert.assertHasContent(hiddenFrame, "сцена со скрытым речевым облаком");

            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.waitUntil(
                    "новая реплика сразу вернула облако",
                    () -> FxDriver.onFxThread(() -> {
                        OracleSpeechBubble bubble = controller.chat;
                        return bubble.isSpeechVisible()
                        && bubble.isVisible()
                        && !bubble.getText().isEmpty()
                        && ScenarioSupport.isPartialOracleVariant(bubble.getText(), russianOracle.drawPrompt());
                    }),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );

            FxDriver.onFxThread(() -> {
                controller.chat.setHideDelayMillis(LONG_HIDE_DELAY_MILLIS);
                ScenarioSupport.findButton(scene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR).fire();
                if (!controller.chat.getText().isEmpty()) {
                    throw new IllegalStateException(
                            "Сброс колоды не скрыл старую реплику облака: «" + controller.chat.getText() + "»"
                    );
                }
                return null;
            });
            FxDriver.waitUntil(
                    "сброс колоды запустил приветствие в облаке",
                    () -> FxDriver.onFxThread(() -> {
                        OracleSpeechBubble bubble = controller.chat;
                        return bubble.isSpeechVisible()
                        && bubble.isVisible()
                        && ScenarioSupport.isPartialOracleVariant(bubble.getText(), russianWelcome);
                    }),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );

            skipActiveSpeech(controller);
            ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
            FxDriver.onFxThread(() -> {
                OracleSpeechBubble bubble = controller.chat;
                UiSmokeAssert.assertEquals(true, bubble.isSpeechVisible(), "облако видно после смены языка");
                UiSmokeAssert.assertEquals(true, bubble.isVisible(), "узел облака видим после смены языка");
                if (!englishWelcome.contains(bubble.getText())) {
                    throw new IllegalStateException(
                            "Смена языка не обновила видимую реплику облака: «" + bubble.getText() + "»"
                    );
                }
                return null;
            });
            ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
            FxDriver.onFxThread(() -> {
                OracleSpeechBubble bubble = controller.chat;
                UiSmokeAssert.assertEquals(true, bubble.isSpeechVisible(), "облако видно после возврата языка");
                if (!russianWelcome.contains(bubble.getText())) {
                    throw new IllegalStateException(
                            "Возврат языка не обновил видимую реплику облака: «" + bubble.getText() + "»"
                    );
                }
                return null;
            });
            FxDriver.onFxThread(() -> {
                controller.chat.setHideDelayMillis(SHORT_HIDE_DELAY_MILLIS);
                ScenarioSupport.findButton(scene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.waitUntil(
                    "приветствие после сброса снова печатается в облаке",
                    () -> FxDriver.onFxThread(() -> controller.chat.isSpeechVisible()
                    && ScenarioSupport.isPartialOracleVariant(controller.chat.getText(), russianWelcome)),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );

            ScenarioSupport.openSettingsWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
                FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.ORACLE_ANIMATIONS_TOGGLE_ID).fire();
                return null;
            });
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        false,
                        controller.chat.isAnimationsEnabled(),
                        "выключенная анимация Оракула отключила fade облака"
                );
                return null;
            });
            ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто после отключения анимации Оракула",
                    () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(scene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.waitUntil(
                    "облако без анимации появляется сразу и без fade",
                    () -> FxDriver.onFxThread(() -> {
                        OracleSpeechBubble bubble = controller.chat;
                        return bubble.isSpeechVisible()
                        && bubble.isVisible()
                        && bubble.getOpacity() == 1.0
                        && ScenarioSupport.isPartialOracleVariant(bubble.getText(), russianWelcome);
                    }),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            skipActiveSpeech(controller);
            waitForBubbleHidden(controller, "скрытие облака без fade при выключенной анимации");
            FxDriver.onFxThread(() -> {
                UiSmokeAssert.assertEquals(
                        1.0,
                        controller.chat.getOpacity(),
                        "после скрытия без анимации прозрачность облака сброшена"
                );
                return null;
            });

            ScenarioSupport.openSettingsWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
                FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
                ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_DETAILED_ID).fire();
                return null;
            });
            FxDriver.onFxThread(() -> {
                OracleSpeechBubble bubble = controller.chat;
                UiSmokeAssert.assertEquals(
                        OracleVariant.DETAILED,
                        bubble.styleVariant(),
                        "детальный вариант Оракула переключил стиль облака"
                );
                UiSmokeAssert.assertEquals(
                        true,
                        bubble.getStyleClass().contains("oracle-speech-bubble-detailed"),
                        "у облака включён детальный стилевой класс"
                );
                UiSmokeAssert.assertEquals(
                        false,
                        bubble.getStyleClass().contains("oracle-speech-bubble-fast"),
                        "быстрый стилевой класс снят в детальном варианте"
                );
                UiSmokeAssert.assertEquals(
                        true,
                        bubble.isDetailedLayerActive(),
                        "детальный Canvas-слой активен в детальном варианте"
                );
                UiSmokeAssert.assertEquals(
                        true,
                        bubble.isParticlesEnabled(),
                        "частицы детального облака включены по умолчанию"
                );
                UiSmokeAssert.assertEquals(
                        DetailedSpeechBubbleRenderer.sparkCount(true),
                        bubble.activeSparkCount(),
                        "детальное облако рисует звёздные искры при включённых частицах"
                );
                UiSmokeAssert.assertEquals(
                        false,
                        bubble.isTwinkleAnimationRunning(),
                        "скрытое облако не запускает мерцание искр"
                );
                ScenarioSupport.settingsCheckBoxInFx(controller, ScenarioSupport.PARTICLES_TOGGLE_ID).fire();
                return null;
            });
            FxDriver.onFxThread(() -> {
                OracleSpeechBubble bubble = controller.chat;
                UiSmokeAssert.assertEquals(
                        false,
                        bubble.isParticlesEnabled(),
                        "тумблер частиц выключил искры детального облака"
                );
                UiSmokeAssert.assertEquals(
                        0,
                        bubble.activeSparkCount(),
                        "при выключенных частицах искры детального облака скрыты"
                );
                UiSmokeAssert.assertEquals(
                        true,
                        bubble.isDetailedLayerActive(),
                        "фон и орнамент детального облака остались при выключенных частицах"
                );
                ScenarioSupport.settingsCheckBoxInFx(controller, ScenarioSupport.PARTICLES_TOGGLE_ID).fire();
                return null;
            });
            FxDriver.onFxThread(() -> {
                OracleSpeechBubble bubble = controller.chat;
                UiSmokeAssert.assertEquals(
                        true,
                        bubble.isParticlesEnabled(),
                        "тумблер частиц вернул искры детального облака"
                );
                UiSmokeAssert.assertEquals(
                        DetailedSpeechBubbleRenderer.sparkCount(true),
                        bubble.activeSparkCount(),
                        "искры детального облака вернулись"
                );
                return null;
            });
            ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто после переключения на детальный вариант",
                    () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.onFxThread(() -> {
                controller.chat.setHideDelayMillis(LIVE_SWITCH_HIDE_DELAY_MILLIS);
                ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.waitUntil(
                    "облако в детальном варианте печатает призыв без fade",
                    () -> FxDriver.onFxThread(() -> {
                        OracleSpeechBubble bubble = controller.chat;
                        return bubble.isSpeechVisible()
                        && bubble.isVisible()
                        && bubble.getOpacity() == 1.0
                        && bubble.isDetailedLayerActive()
                        && ScenarioSupport.isPartialOracleVariant(bubble.getText(), russianOracle.drawPrompt());
                    }),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.forceLayout(scene);
            FxDriver.onFxThread(() -> {
                assertBubbleLayoutInScene(scene, controller);
                UiSmokeAssert.assertEquals(
                        false,
                        controller.chat.isTwinkleAnimationRunning(),
                        "выключенная анимация Оракула не запускает мерцание искр"
                );
                return null;
            });
            WritableImage detailedFrame = FxDriver.snapshot(scene);
            FxDriver.save(detailedFrame, outputDirectory.resolve("18-speech-bubble-detailed.png"));
            UiSmokeAssert.assertHasContent(detailedFrame, "детальное речевое облако Оракула с орнаментом и искрами");
            skipActiveSpeech(controller);
            String detailedPrompt = FxDriver.onFxThread(() -> controller.chat.getText());
            if (!russianOracle.drawPrompt().contains(detailedPrompt)) {
                throw new IllegalStateException(
                        "Пропуск не допечатал призыв в детальном облаке: «" + detailedPrompt + "»"
                );
            }

            ScenarioSupport.openSettingsWindowViaMenu(controller);
            FxDriver.onFxThread(() -> {
                controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
                FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
                ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.ORACLE_ANIMATIONS_TOGGLE_ID).fire();
                return null;
            });
            FxDriver.onFxThread(() -> {
                OracleSpeechBubble bubble = controller.chat;
                UiSmokeAssert.assertEquals(true, bubble.isAnimationsEnabled(), "тумблер вернул анимацию Оракула");
                UiSmokeAssert.assertEquals(
                        true,
                        bubble.isTwinkleAnimationRunning(),
                        "видимое детальное облако мерцает при включённых частицах и анимации"
                );
                String textBeforeSwitch = bubble.getText();
                boolean speechVisibleBeforeSwitch = bubble.isSpeechVisible();
                UiSmokeAssert.assertEquals(
                        true,
                        speechVisibleBeforeSwitch,
                        "детальное облако видимо перед переключением стиля"
                );
                ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_FAST_ID).fire();
                UiSmokeAssert.assertEquals(
                        OracleVariant.FAST,
                        bubble.styleVariant(),
                        "быстрый вариант Оракула вернул быстрый стиль облака"
                );
                UiSmokeAssert.assertEquals(
                        true,
                        bubble.getStyleClass().contains("oracle-speech-bubble-fast"),
                        "у облака включён быстрый стилевой класс"
                );
                UiSmokeAssert.assertEquals(
                        false,
                        bubble.getStyleClass().contains("oracle-speech-bubble-detailed"),
                        "детальный стилевой класс снят при возврате к быстрому варианту"
                );
                UiSmokeAssert.assertEquals(
                        true,
                        bubble.isFastLayerActive(),
                        "быстрый слой облака активен после возврата варианта"
                );
                UiSmokeAssert.assertEquals(
                        false,
                        bubble.isDetailedLayerActive(),
                        "детальный Canvas-слой скрыт в быстром варианте"
                );
                UiSmokeAssert.assertEquals(0, bubble.activeSparkCount(), "в быстром варианте нет искр детального слоя");
                UiSmokeAssert.assertEquals(
                        false,
                        bubble.isTwinkleAnimationRunning(),
                        "мерцание остановлено при возврате к быстрому варианту"
                );
                UiSmokeAssert.assertEquals(
                        speechVisibleBeforeSwitch,
                        bubble.isSpeechVisible(),
                        "переключение стиля на лету не сбросило показ облака"
                );
                UiSmokeAssert.assertEquals(
                        true,
                        bubble.isVisible(),
                        "облако остаётся видимым после переключения стиля на лету"
                );
                UiSmokeAssert.assertEquals(
                        textBeforeSwitch,
                        bubble.getText(),
                        "переключение стиля на лету не сбросило текст реплики"
                );
                return null;
            });
            ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто после переключения варианта Оракула",
                    () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.onFxThread(() -> {
                controller.chat.setHideDelayMillis(SHORT_HIDE_DELAY_MILLIS);
                ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.waitUntil(
                    "облако с быстрым стилем снова печатает реплику после переключений настроек",
                    () -> FxDriver.onFxThread(() -> controller.chat.isSpeechVisible()
                    && controller.chat.isVisible()
                    && ScenarioSupport.isPartialOracleVariant(controller.chat.getText(), russianOracle.drawPrompt())),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            skipActiveSpeech(controller);
            String finalPrompt = FxDriver.onFxThread(() -> controller.chat.getText());
            if (!russianOracle.drawPrompt().contains(finalPrompt)) {
                throw new IllegalStateException("Пропуск не допечатал призыв в облаке: «" + finalPrompt + "»");
            }
            waitForBubbleHidden(controller, "скрытие облака после переключения варианта и настроек");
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

    private static void assertBubbleSceneStructureInFx(Scene scene, TarotController controller) {
        OracleSpeechBubble bubble = controller.chat;
        if (bubble == null) {
            throw new IllegalStateException("Речевое облако Оракула не создано");
        }
        UiSmokeAssert.assertEquals(null, scene.lookup("#chat"), "старый TextArea chat отсутствует в сцене");
        UiSmokeAssert.assertEquals(
                bubble,
                scene.lookup("#oracleSpeechBubble"),
                "речевое облако Оракула доступно в сцене"
        );
        UiSmokeAssert.assertEquals(
                scene.getRoot(),
                bubble.getParent(),
                "речевое облако Оракула размещено в корне сцены"
        );
        UiSmokeAssert.assertEquals(true, bubble.isMouseTransparent(), "облако Оракула не перехватывает клики");
        UiSmokeAssert.assertEquals(false, bubble.isFocusTraversable(), "облако Оракула не получает фокус");
        if (scene.lookup("#" + OracleSpeechBubble.DETAILED_CANVAS_ID) == null) {
            throw new IllegalStateException("Детальный Canvas-слой речевого облака не найден в сцене");
        }
        UiSmokeAssert.assertEquals(
                true,
                bubble.isFastLayerActive(),
                "по умолчанию у облака активен быстрый CSS/Region-слой"
        );
        UiSmokeAssert.assertEquals(false, bubble.isDetailedLayerActive(), "по умолчанию детальный Canvas-слой скрыт");
        UiSmokeAssert.assertEquals(true, bubble.isParticlesEnabled(), "частицы облака включены по умолчанию");
        if (bubble.getParent() == controller.card.getParent()) {
            throw new IllegalStateException("Речевое облако Оракула не должно находиться в правой панели");
        }
    }

    private static void assertBubbleLayoutInScene(Scene scene, TarotController controller) {
        Bounds sceneBounds = new BoundingBox(0.0, 0.0, scene.getWidth(), scene.getHeight());
        Bounds bubbleBounds = ScenarioSupport.boundsInScene(controller.chat);
        Bounds topBounds = ScenarioSupport.boundsInScene(requiredNode(scene.lookup(".top-panel"), "верхняя панель"));
        Bounds rightBounds = ScenarioSupport.boundsInScene(requiredNode(controller.card.getParent(), "правая панель"));
        Bounds bottomBounds =
                ScenarioSupport.boundsInScene(requiredNode(controller.questionField.getParent(), "нижняя панель"));
        if (bubbleBounds.getWidth() <= 0.0 || bubbleBounds.getHeight() <= 0.0) {
            throw new IllegalStateException("Речевое облако Оракула имеет нулевой размер: " + bubbleBounds);
        }
        assertWithin(bubbleBounds, sceneBounds, "речевое облако Оракула");
        UiSmokeAssert.assertEquals(true, bubbleBounds.getMinX() < sceneBounds.getWidth() * 0.5, "облако слева в сцене");
        UiSmokeAssert.assertEquals(
                true,
                bubbleBounds.getMinY() < sceneBounds.getHeight() * 0.5,
                "облако сверху в сцене"
        );
        assertNoOverlap(bubbleBounds, topBounds, "речевое облако и верхняя панель");
        assertNoOverlap(bubbleBounds, rightBounds, "речевое облако и правая панель");
        assertNoOverlap(bubbleBounds, bottomBounds, "речевое облако и нижняя панель");
    }

    private static void skipActiveSpeech(TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    controller.oracle,
                    FxDriver.createMouseClick(
                            controller.oracle,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS
                    )
            );
            return null;
        });
    }

    private static void waitForBubbleHidden(TarotController controller, String description) throws Exception {
        FxDriver.waitUntil(
                description,
                () -> FxDriver.onFxThread(() -> !controller.chat.isSpeechVisible() && !controller.chat.isVisible()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static Node requiredNode(Node node, String description) {
        if (node == null) {
            throw new IllegalStateException("Не найден элемент: " + description);
        }
        return node;
    }

    private static void assertWithin(Bounds inner, Bounds outer, String description) {
        if (inner.getMinX() < outer.getMinX() - ScenarioSupport.LAYOUT_TOLERANCE_PIXELS
                || inner.getMinY() < outer.getMinY() - ScenarioSupport.LAYOUT_TOLERANCE_PIXELS
                || inner.getMaxX() > outer.getMaxX() + ScenarioSupport.LAYOUT_TOLERANCE_PIXELS
                || inner.getMaxY() > outer.getMaxY() + ScenarioSupport.LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(description + ": " + inner + " выходит за " + outer);
        }
    }

    private static void assertNoOverlap(Bounds first, Bounds second, String description) {
        double overlapX = Math.min(first.getMaxX(), second.getMaxX()) - Math.max(first.getMinX(), second.getMinX());
        double overlapY = Math.min(first.getMaxY(), second.getMaxY()) - Math.max(first.getMinY(), second.getMinY());
        if (overlapX > ScenarioSupport.LAYOUT_TOLERANCE_PIXELS && overlapY > ScenarioSupport.LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException("Перекрытие в сцене: " + description + ": " + first + " и " + second);
        }
    }

    public static void run(ScenarioFixture fixture) throws Exception {
        runSpeechBubbleFlow(fixture);
    }

    private SpeechBubbleScenario() {
    }
}

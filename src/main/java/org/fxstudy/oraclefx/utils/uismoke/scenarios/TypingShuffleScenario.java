package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.SettingsTab;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.controller.TarotControllerDependencies;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.SlotRevealState;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.utils.LinkOpenerRecorder;
import org.fxstudy.oraclefx.utils.RecordingMusicEngine;
import org.fxstudy.oraclefx.utils.RecordingSoundEffects;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * Группа сценариев UI-smoke.
 */
public final class TypingShuffleScenario {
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
            ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_THREE_BUTTON_SELECTOR).fire();
            return null;
        });
        FxDriver.waitUntil(
                "частичный призыв во время раздачи",
                () -> FxDriver.onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    return controller.tarot.phase() == TarotPhase.DEALING
                    && ScenarioSupport.isPartialOracleVariant(
                                    chatText,
                                    oracleText.promptsForPosition(SpreadPosition.PAST)
                            );
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    controller.oracle,
                    FxDriver.createMouseClick(
                            controller.oracle,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS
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
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.THREE_CARD_COUNT);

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
                    && ScenarioSupport.isPartialOracleVariant(
                                    chatText,
                                    oracleText.promptsForPosition(SpreadPosition.PRESENT)
                            );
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
                    FxDriver.createMouseClick(
                            canvasNode,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS
                    )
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
        ScenarioSupport.waitForRevealedAndAwaiting(controller, 2);

        FxDriver.fireSlotClick(scene, controller, 0);
        ScenarioSupport.waitForRevealedAndAwaiting(controller, 0);
        FxDriver.fireSlotClick(scene, controller, 1);
        FxDriver.waitUntil(
                "завершение третьей карты",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.COMPLETE,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.waitForSimultaneousIntroAndPrediction(controller, oracleText);
        String threeCardsText = FxDriver.onFxThread(() -> controller.card.getText());

        assertExclusionsDoNotSkip(scene, controller);
        assertOpenAppMenuClickDoesNotSkip(scene, controller);
        String progressPredictionBefore = FxDriver.onFxThread(() -> controller.prediction.getText());
        Thread.sleep(ScenarioSupport.TYPING_PROGRESS_DELAY_MS);
        String progressPredictionAfter = FxDriver.onFxThread(() -> controller.prediction.getText());
        if (progressPredictionAfter.length() <= progressPredictionBefore.length()) {
            throw new IllegalStateException("Исключённые клики или меню остановили печать предсказания");
        }

        long stopEventsBeforeSkip =
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT);
        FxDriver.onFxThread(() -> {
            String predictionBeforeSkip = controller.prediction.getText();
            Event.fireEvent(
                    controller.oracle,
                    FxDriver.createMouseClick(
                            controller.oracle,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS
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
        if (ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT) <= stopEventsBeforeSkip) {
            throw new IllegalStateException("Пропуск печати не остановил blip-речь Оракула");
        }
        String chatAfterSkip = FxDriver.onFxThread(() -> controller.chat.getText());
        String predictionAfterSkip = FxDriver.onFxThread(() -> controller.prediction.getText());
        long blipsAfterSkip = ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE - 3, ScenarioSupport.FULL_DECK_SIZE),
                "пропуск печати не изменил колоду"
        );
        Thread.sleep(ScenarioSupport.SKIP_STABILITY_DELAY_MS);
        UiSmokeAssert.assertEquals(
                blipsAfterSkip,
                ScenarioSupport.countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT),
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
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS
                    )
            );
            return null;
        });
        Thread.sleep(ScenarioSupport.TYPING_PROGRESS_DELAY_MS);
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
                    ScenarioSupport.findButton(scene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR),
                    ScenarioSupport.findButton(scene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR),
                    controller.questionField,
                    controller.card,
                    controller.prediction,
                    controller.settingsMenu,
            };
            String[] excludedDescriptions =
                    {"кнопка", "кнопка сброса", "поле вопроса", "область карт", "предсказание", "меню настроек"};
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
        ScenarioSupport.openAppMenu(controller);
        FxDriver.onFxThread(() -> {
            Node menuPanel = controller.appMenu().panel();
            scene.getRoot().applyCss();
            scene.getRoot().layout();
            ScenarioSupport.assertAppMenuCursorsInFx(controller, "открытое меню приложения");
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
            FXMLLoader loader = new FXMLLoader(ScenarioSupport.class.getResource(ResourcePaths.FXML_VIEW));
            loader.setControllerFactory(controllerType -> {
                if (controllerType == TarotController.class) {
                    TarotService tarotService = new TarotService(new Random(ScenarioSupport.RANDOM_SEED));
                    TarotControllerDependencies dependencies = new TarotControllerDependencies(
                            isolatedLanguagePreferences,
                            isolatedSoundPreferences,
                            isolatedKeyBindingsPreferences,
                            tarotService,
                            ScenarioSupport.deterministicOracleService(),
                            ScenarioSupport.SLOW_TYPING_FRAME_MILLIS,
                            linkOpenerRecorder,
                            linkOpenerRecorder,
                            SilentSoundEffects.INSTANCE,
                            SilentMusicEngine.INSTANCE,
                            Platform::exit,
                            ScenarioSupport.fixedSmokeApplicationPreferences()
                    );
                    return new TarotController(dependencies);
                }
                throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
            });
            Parent root = loader.load();
            TarotController slowController = loader.getController();
            Scene slowScene = new Scene(root, ScenarioSupport.SCENE_WIDTH, ScenarioSupport.SCENE_HEIGHT);
            slowScene.getStylesheets().add(ScenarioSupport.class
                .getResource(ResourcePaths.STYLES_CSS)
                .toExternalForm());
            slowScene.getStylesheets().add(ScenarioSupport.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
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
                ScenarioSupport.findButton(slowScene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            ScenarioSupport.waitForAwaitingCovered(slowController, ScenarioSupport.ONE_CARD_COUNT);
            FxDriver.fireSlotClick(slowScene, slowController, 0);
            Thread.sleep(ScenarioSupport.SLOW_REVEAL_SETTLE_DELAY_MS);
            String partialCardName = FxDriver.onFxThread(() -> slowController.card.getText());
            UiSmokeAssert.assertNonBlank(partialCardName, "частично напечатанное название до пропуска");
            FxDriver.onFxThread(() -> {
                Event.fireEvent(
                        slowController.oracle,
                        FxDriver.createMouseClick(
                                slowController.oracle,
                                ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                                ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS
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
            Thread.sleep(ScenarioSupport.SLOW_SKIP_STABILITY_DELAY_MS);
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
        OracleTextService flowOracleService = ScenarioSupport.deterministicOracleService();
        OracleTextVariants russianOracle = flowOracleService.variants(InterfaceLanguage.RU);
        OracleTextVariants englishOracle = flowOracleService.variants(InterfaceLanguage.EN);
        RecordingSoundEffects flowSoundEffects = new RecordingSoundEffects();
        AtomicReference<Scene> sceneReference = new AtomicReference<>();
        AtomicReference<TarotController> controllerReference = new AtomicReference<>();
        Stage stage = FxDriver.onFxThread(() -> {
            FXMLLoader loader = new FXMLLoader(ScenarioSupport.class.getResource(ResourcePaths.FXML_VIEW));
            loader.setControllerFactory(controllerType -> {
                if (controllerType == TarotController.class) {
                    TarotControllerDependencies dependencies = new TarotControllerDependencies(
                            isolatedLanguagePreferences,
                            isolatedSoundPreferences,
                            isolatedKeyBindingsPreferences,
                            new TarotService(new Random(ScenarioSupport.RANDOM_SEED)),
                            flowOracleService,
                            ScenarioSupport.LANGUAGE_SWITCH_TYPING_FRAME_MILLIS,
                            linkOpenerRecorder,
                            linkOpenerRecorder,
                            flowSoundEffects,
                            SilentMusicEngine.INSTANCE,
                            Platform::exit,
                            ScenarioSupport.fixedSmokeApplicationPreferences()
                    );
                    return new TarotController(dependencies);
                }
                throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
            });
            Parent root = loader.load();
            TarotController flowController = loader.getController();
            Scene flowScene = new Scene(root, ScenarioSupport.SCENE_WIDTH, ScenarioSupport.SCENE_HEIGHT);
            flowScene.getStylesheets().add(ScenarioSupport.class
                .getResource(ResourcePaths.STYLES_CSS)
                .toExternalForm());
            flowScene.getStylesheets().add(ScenarioSupport.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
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
            ScenarioSupport.selectLanguage(flowController, InterfaceLanguage.RU);

            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(flowScene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            ScenarioSupport.waitForAwaitingCovered(flowController, ScenarioSupport.ONE_CARD_COUNT);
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
            int cardId = ScenarioSupport.cardIdByName(ScenarioSupport.RUSSIAN_CATALOG, russianCardText);
            String russianPredictionPrefix = FxDriver.onFxThread(() -> flowController.prediction.getText());
            Messages russian = new Messages(InterfaceLanguage.RU);
            Messages english = new Messages(InterfaceLanguage.EN);
            List<String> eventsBeforePredictionSwitch = flowSoundEffects.events();
            long predictionRevealCountBeforeSwitch =
                    ScenarioSupport.countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT);

            ScenarioSupport.selectLanguage(flowController, InterfaceLanguage.EN);

            UiSmokeAssert.assertEquals(
                    ScenarioSupport.ENGLISH_CATALOG.cardName(cardId),
                    FxDriver.onFxThread(() -> flowController.card.getText()),
                    "смена языка во время печати сразу обновила название карты"
            );
            String englishPrediction = FxDriver.onFxThread(() -> flowController.prediction.getText());
            int predictionVariantIndex = ScenarioSupport.dailyVariantIndex(
                    ScenarioSupport.ENGLISH_CATALOG,
                    english,
                    cardId,
                    englishPrediction,
                    "предсказание после смены языка во время печати"
            );
            String fullRussianPrediction = ScenarioSupport.formatDailyPrediction(
                    ScenarioSupport.RUSSIAN_CATALOG,
                    russian,
                    cardId,
                    predictionVariantIndex
            );
            if (!fullRussianPrediction.startsWith(russianPredictionPrefix)) {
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
                    ScenarioSupport.countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT),
                    "смена языка не повторила звук показа предсказания"
            );
            Thread.sleep(ScenarioSupport.LANGUAGE_SWITCH_STABILITY_DELAY_MS);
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
                ScenarioSupport.findButton(flowScene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(flowScene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            ScenarioSupport.waitForAwaitingCovered(flowController, ScenarioSupport.ONE_CARD_COUNT);
            FxDriver.fireSlotClick(flowScene, flowController, 0);
            Thread.sleep(ScenarioSupport.LANGUAGE_SWITCH_FLIP_SETTLE_DELAY_MS);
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
                    ScenarioSupport.countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT);
            List<String> eventsBeforeCardNameSwitch = flowSoundEffects.events();

            ScenarioSupport.selectLanguage(flowController, InterfaceLanguage.RU);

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
                    ScenarioSupport.countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT),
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
            int completedCardId = ScenarioSupport.cardIdByName(ScenarioSupport.RUSSIAN_CATALOG, completedCardText);
            String russianPrediction = FxDriver.onFxThread(() -> flowController.prediction.getText());
            Messages russianMessages = new Messages(InterfaceLanguage.RU);
            if (ScenarioSupport.RUSSIAN_CATALOG
                .dailyPredictionVariants(completedCardId)
                .stream()
                .map(russianMessages::dailyPrediction)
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
                    ScenarioSupport.countEvents(flowSoundEffects, RecordingSoundEffects.PREDICTION_REVEAL_EVENT),
                    "раскрытие после смены языка завершилось один раз на новом языке"
            );
            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(flowScene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR).fire();
                return null;
            });
            Thread.sleep(ScenarioSupport.LANGUAGE_SWITCH_STABILITY_DELAY_MS);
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
        List<String> realValuesBefore = ScenarioSupport.preferenceValues(realPreferences, realSoundKeys);
        Preferences scenarioNode = Preferences.userRoot().node("oraclefx-ui-smoke-oracle-speech-" + UUID.randomUUID());
        InterfaceLanguagePreferences scenarioLanguagePreferences = new InterfaceLanguagePreferences(scenarioNode);
        SoundSettingsPreferences scenarioSoundPreferences = new SoundSettingsPreferences(scenarioNode);
        KeyBindingsPreferences scenarioKeyBindingsPreferences = new KeyBindingsPreferences(scenarioNode);
        OracleTextService speechOracleService = ScenarioSupport.deterministicOracleService();
        OracleTextVariants russianOracle = speechOracleService.variants(InterfaceLanguage.RU);
        Messages russian = new Messages(InterfaceLanguage.RU, Optional.of(ScenarioSupport.SMOKE_USER_NAME));
        Messages english = new Messages(InterfaceLanguage.EN, Optional.of(ScenarioSupport.SMOKE_USER_NAME));
        RecordingSoundEffects speechSoundEffects = new RecordingSoundEffects();
        RecordingMusicEngine speechMusicEngine = new RecordingMusicEngine();
        AtomicReference<Scene> sceneReference = new AtomicReference<>();
        AtomicReference<TarotController> controllerReference = new AtomicReference<>();
        Stage stage = FxDriver.onFxThread(() -> {
            FXMLLoader loader = new FXMLLoader(ScenarioSupport.class.getResource(ResourcePaths.FXML_VIEW));
            loader.setControllerFactory(controllerType -> {
                if (controllerType == TarotController.class) {
                    TarotControllerDependencies dependencies = new TarotControllerDependencies(
                            scenarioLanguagePreferences,
                            scenarioSoundPreferences,
                            scenarioKeyBindingsPreferences,
                            new TarotService(new Random(ScenarioSupport.RANDOM_SEED)),
                            speechOracleService,
                            ScenarioSupport.ORACLE_SPEECH_TYPING_FRAME_MILLIS,
                            linkOpenerRecorder,
                            linkOpenerRecorder,
                            speechSoundEffects,
                            speechMusicEngine,
                            Platform::exit,
                            ScenarioSupport.fixedSmokeApplicationPreferences()
                    );
                    return new TarotController(dependencies);
                }
                throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
            });
            Parent root = loader.load();
            TarotController speechController = loader.getController();
            Scene speechScene = new Scene(root, ScenarioSupport.SCENE_WIDTH, ScenarioSupport.SCENE_HEIGHT);
            speechScene.getStylesheets().add(ScenarioSupport.class
                .getResource(ResourcePaths.STYLES_CSS)
                .toExternalForm()
            );
            speechScene.getStylesheets().add(ScenarioSupport.class
                .getResource(ResourcePaths.THEME_CSS)
                .toExternalForm()
            );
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

            ScenarioSupport.openSettingsWindowViaMenu(speechController);
            ScenarioSupport.setMusicVolume(speechController, 72);
            ScenarioSupport.setSfxVolume(speechController, 48);
            ScenarioSupport.toggleMute(speechController);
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
            ScenarioSupport.pressSettingsKey(speechController, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек закрыто перед печатью Оракула",
                    () -> FxDriver.onFxThread(() -> !speechController.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );

            long blipsBeforeSpread =
                    ScenarioSupport.countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(speechScene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.waitUntil("активная печать реплики Оракула с blip-речью", () -> {
                if (ScenarioSupport.countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT) <= blipsBeforeSpread) {
                    return false;
                }
                return ScenarioSupport.isPartialOracleVariant(
                        FxDriver.onFxThread(() -> speechController.chat.getText()),
                        russianOracle.drawPrompt()
                );
            }, FxDriver.SCENARIO_TIMEOUT_MS);

            ScenarioSupport.openSettingsWindowViaMenu(speechController);
            ScenarioSupport.assertSoundControls(
                    speechController,
                    configured,
                    "настройки звука перед выключением речи Оракула"
            );
            FxDriver.onFxThread(() -> {
                CheckBox speechToggle =
                        ScenarioSupport.settingsCheckBoxInFx(speechController, ScenarioSupport.ORACLE_SPEECH_ITEM_ID);
                UiSmokeAssert.assertEquals(
                        russian.oracleSpeechLabel(),
                        speechToggle.getText(),
                        "русская подпись тумблера речи Оракула"
                );
                UiSmokeAssert.assertEquals(true, speechToggle.isSelected(), "тумблер речи Оракула включён по умолчанию");
                return null;
            });

            List<String> eventsBeforeToggle = speechSoundEffects.events();
            long blipsBeforeToggle =
                    ScenarioSupport.countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
            long stopsBeforeToggle =
                    ScenarioSupport.countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT);
            String chatBeforeToggle = FxDriver.onFxThread(() -> speechController.chat.getText());
            if (!ScenarioSupport.isPartialOracleVariant(chatBeforeToggle, russianOracle.drawPrompt())) {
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
                    ScenarioSupport.countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT),
                    "немедленная остановка blip записана один раз"
            );
            UiSmokeAssert.assertEquals(
                    blipsBeforeToggle,
                    ScenarioSupport.countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT),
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
                        ScenarioSupport.settingsCheckBoxInFx(speechController, ScenarioSupport.ORACLE_SPEECH_ITEM_ID).isSelected(),
                        "тумблер речи Оракула снят"
                );
                UiSmokeAssert.assertEquals(
                        (double) configured.musicVolumePercent(),
                        ScenarioSupport.sliderInFx(speechController, ScenarioSupport.MUSIC_VOLUME_SLIDER_ID).getValue(),
                        "громкость музыки не сброшена выключением речи"
                );
                UiSmokeAssert.assertEquals(
                        (double) configured.sfxVolumePercent(),
                        ScenarioSupport.sliderInFx(speechController, ScenarioSupport.SFX_VOLUME_SLIDER_ID).getValue(),
                        "громкость эффектов не сброшена выключением речи"
                );
                UiSmokeAssert.assertEquals(
                        configured.muted(),
                        ScenarioSupport.settingsCheckBoxInFx(speechController, ScenarioSupport.MUTE_ITEM_ID).isSelected(),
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
                    ScenarioSupport.countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT),
                    "при выключенной речи новые символы не порождают blip"
            );
            UiSmokeAssert.assertEquals(
                    stopsBeforeToggle + 1L,
                    ScenarioSupport.countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT),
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
                        ScenarioSupport.settingsCheckBoxInFx(speechController, ScenarioSupport.ORACLE_SPEECH_ITEM_ID).isSelected(),
                        "тумблер речи Оракула установлен"
                );
                UiSmokeAssert.assertEquals(
                        (double) configured.musicVolumePercent(),
                        ScenarioSupport.sliderInFx(speechController, ScenarioSupport.MUSIC_VOLUME_SLIDER_ID).getValue(),
                        "громкость музыки сохранена после включения речи"
                );
                UiSmokeAssert.assertEquals(
                        (double) configured.sfxVolumePercent(),
                        ScenarioSupport.sliderInFx(speechController, ScenarioSupport.SFX_VOLUME_SLIDER_ID).getValue(),
                        "громкость эффектов сохранена после включения речи"
                );
                UiSmokeAssert.assertEquals(
                        configured.muted(),
                        ScenarioSupport.settingsCheckBoxInFx(speechController, ScenarioSupport.MUTE_ITEM_ID).isSelected(),
                        "mute сохранён после включения речи"
                );
                return null;
            });
            long blipsAfterReenableToggle =
                    ScenarioSupport.countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
            FxDriver.waitUntil(
                    "возобновление blip-речи на последующих символах",
                    () -> ScenarioSupport.countEvents(speechSoundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT) > blipsAfterReenableToggle,
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            UiSmokeAssert.assertEquals(
                    configured,
                    scenarioSoundPreferences.load(),
                    "включение речи не изменило громкости и mute"
            );

            ScenarioSupport.selectLanguage(speechController, InterfaceLanguage.EN);
            FxDriver.onFxThread(() -> {
                CheckBox speechToggle =
                        ScenarioSupport.settingsCheckBoxInFx(speechController, ScenarioSupport.ORACLE_SPEECH_ITEM_ID);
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
            ScenarioSupport.pressSettingsKey(speechController, KeyCode.ESCAPE);
            FxDriver.waitUntil(
                    "окно настроек сцены речи закрыто",
                    () -> FxDriver.onFxThread(() -> !speechController.settingsWindow().isShowing()),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            UiSmokeAssert.assertEquals(
                    realValuesBefore,
                    ScenarioSupport.preferenceValues(realPreferences, realSoundKeys),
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

    private static void toggleOracleSpeech(TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.SOUND);
            ScenarioSupport.settingsCheckBoxInFx(controller, ScenarioSupport.ORACLE_SPEECH_ITEM_ID).fire();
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
        for (int spreadIndex = 0; spreadIndex < ScenarioSupport.MAJOR_DECK_SIZE; spreadIndex++) {
            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(scene, ScenarioSupport.MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
            FxDriver.fireSlotClick(scene, controller, 0);
        }
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(DeckKind.MAJOR_ARCANA, 0, ScenarioSupport.MAJOR_DECK_SIZE),
                "колода старших арканов исчерпана перед автоматическим перемешиванием"
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
            return null;
        });
        FxDriver.waitUntil(
                "фаза перемешивания колоды",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.SHUFFLING,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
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
        FxDriver.movePointerTo(
                scene,
                ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS
        );
        ScenarioSupport.assertDefaultMagicCursor(shuffleCanvasNode, "курсор во время перемешивания");
        UiSmokeAssert.assertEquals(
                -1,
                FxDriver.onFxThread(controller.tarot::hoveredSlotIndex),
                "hover во время перемешивания отсутствует"
        );
        WritableImage shuffleStartFrame = FxDriver.snapshot(scene);
        FxDriver.save(shuffleStartFrame, outputDirectory.resolve("12-auto-shuffle-start.png"));
        UiSmokeAssert.assertHasContent(shuffleStartFrame, "начало анимации перемешивания");
        Thread.sleep(ScenarioSupport.SHUFFLE_MID_DELAY_MS);
        WritableImage shuffleMidFrame = FxDriver.snapshot(scene);
        FxDriver.save(shuffleMidFrame, outputDirectory.resolve("12-auto-shuffle-mid.png"));
        UiSmokeAssert.assertHasContent(shuffleMidFrame, "середина анимации перемешивания");
        UiSmokeAssert.assertFramesDiffer(shuffleStartFrame, shuffleMidFrame, "анимация перемешивания колоды");
        Thread.sleep(ScenarioSupport.SHUFFLE_LATE_DELAY_MS);
        WritableImage shuffleLateFrame = FxDriver.snapshot(scene);
        FxDriver.save(shuffleLateFrame, outputDirectory.resolve("12-auto-shuffle-late.png"));
        UiSmokeAssert.assertHasContent(shuffleLateFrame, "поздняя фаза анимации перемешивания");
        UiSmokeAssert.assertFramesDiffer(shuffleMidFrame, shuffleLateFrame, "продолжение анимации перемешивания колоды");
        FxDriver.onFxThread(() -> {
            String chatBeforeClick = controller.chat.getText();
            Event.fireEvent(
                    controller.oracle,
                    FxDriver.createMouseClick(
                            controller.oracle,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS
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
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS,
                            ScenarioSupport.FREE_SPACE_POINT_INSET_PIXELS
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
        ScenarioSupport.waitForAwaitingCovered(controller, ScenarioSupport.ONE_CARD_COUNT);
        FxDriver.waitUntil(
                "призыв с фразой о перемешивании",
                () -> isReshufflePrompt(FxDriver.onFxThread(() -> controller.chat.getText()), oracleText),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        WritableImage autoShuffleFaceDownFrame = FxDriver.snapshot(scene);
        FxDriver.save(autoShuffleFaceDownFrame, outputDirectory.resolve("12-auto-shuffle-face-down.png"));
        UiSmokeAssert.assertHasContent(autoShuffleFaceDownFrame, "обложка после перемешивания");
        FxDriver.fireSlotClick(scene, controller, 0);
        ScenarioSupport.waitForCompletedSpread(controller, oracleText, "");
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.card.getText()),
                "карта после автоматического перемешивания"
        );
        UiSmokeAssert.assertNonBlank(
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                "предсказание после перемешивания"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE - 1,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "счётчик после вытягивания карты из перемешанной колоды"
        );
        WritableImage autoShuffleCompleteFrame = FxDriver.snapshot(scene);
        FxDriver.save(autoShuffleCompleteFrame, outputDirectory.resolve("12-auto-shuffle-complete.png"));
        UiSmokeAssert.assertHasContent(autoShuffleCompleteFrame, "расклад после автоматического перемешивания");
        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(scene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                false,
                FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.SHUFFLING,
                "ручной сброс колоды не запускает анимацию перемешивания"
        );
        ScenarioSupport.assertDeckCounter(
                scene,
                russian.deckCounter(
                        DeckKind.MAJOR_ARCANA,
                        ScenarioSupport.MAJOR_DECK_SIZE,
                        ScenarioSupport.MAJOR_DECK_SIZE
                ),
                "ручной сброс восстановил полную колоду"
        );
        Thread.sleep(ScenarioSupport.RESET_DELAY_MS);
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
            FXMLLoader loader = new FXMLLoader(ScenarioSupport.class.getResource(ResourcePaths.FXML_VIEW));
            loader.setControllerFactory(controllerType -> {
                if (controllerType == TarotController.class) {
                    TarotService tarotService = new TarotService(new Random(ScenarioSupport.RANDOM_SEED));
                    shuffleServiceReference.set(tarotService);
                    TarotControllerDependencies dependencies = new TarotControllerDependencies(
                            isolatedLanguagePreferences,
                            isolatedSoundPreferences,
                            isolatedKeyBindingsPreferences,
                            tarotService,
                            ScenarioSupport.deterministicOracleService(),
                            ScenarioSupport.TYPING_FRAME_MILLIS,
                            linkOpenerRecorder,
                            linkOpenerRecorder,
                            SilentSoundEffects.INSTANCE,
                            SilentMusicEngine.INSTANCE,
                            Platform::exit,
                            ScenarioSupport.fixedSmokeApplicationPreferences()
                    );
                    return new TarotController(dependencies);
                }
                throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
            });
            Parent root = loader.load();
            TarotController shuffleController = loader.getController();
            Scene shuffleScene = new Scene(root, ScenarioSupport.SCENE_WIDTH, ScenarioSupport.SCENE_HEIGHT);
            shuffleScene.getStylesheets().add(ScenarioSupport.class
                .getResource(ResourcePaths.STYLES_CSS)
                .toExternalForm()
            );
            shuffleScene.getStylesheets().add(ScenarioSupport.class
                .getResource(ResourcePaths.THEME_CSS)
                .toExternalForm()
            );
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
                ScenarioSupport.findButton(shuffleScene, ScenarioSupport.MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.waitUntil(
                    "перемешивание перед сбросом",
                    () -> FxDriver.onFxThread(() -> shuffleController.tarot.phase()) == TarotPhase.SHUFFLING,
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            Messages russian = new Messages(InterfaceLanguage.RU, Optional.of(ScenarioSupport.SMOKE_USER_NAME));
            ScenarioSupport.assertDeckCounter(
                    shuffleScene,
                    russian.deckCounter(
                            DeckKind.MAJOR_ARCANA,
                            ScenarioSupport.MAJOR_DECK_SIZE,
                            ScenarioSupport.MAJOR_DECK_SIZE
                    ),
                    "счётчик старших арканов в перемешивании перед сбросом"
            );
            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(shuffleScene, ScenarioSupport.RESET_DECK_BUTTON_SELECTOR).fire();
                ScenarioSupport.assertResetCleanInFx(
                        shuffleScene,
                        shuffleController,
                        russian,
                        "сброс во время перемешивания"
                );
                return null;
            });
            UiSmokeAssert.assertEquals(
                    false,
                    FxDriver.onFxThread(() -> shuffleController.tarot.phase()) == TarotPhase.SHUFFLING,
                    "сброс во время перемешивания отменил анимацию"
            );
            ScenarioSupport.assertSelectedLanguage(shuffleController, InterfaceLanguage.RU);
            ScenarioSupport.assertResetSettlesCleanly(
                    shuffleScene,
                    shuffleController,
                    russian,
                    DeckKind.MAJOR_ARCANA,
                    ScenarioSupport.MAJOR_DECK_SIZE,
                    oracleText,
                    "сброс во время перемешивания"
            );
            WritableImage resetDuringShuffleFrame = FxDriver.snapshot(shuffleScene);
            FxDriver.save(resetDuringShuffleFrame, outputDirectory.resolve("13-reset-during-shuffle.png"));
            UiSmokeAssert.assertHasContent(resetDuringShuffleFrame, "сцена после сброса во время перемешивания");

            depleteMajorDeck(shuffleService);
            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(shuffleScene, ScenarioSupport.MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            FxDriver.waitUntil(
                    "перемешивание перед новым раскладом",
                    () -> FxDriver.onFxThread(() -> shuffleController.tarot.phase()) == TarotPhase.SHUFFLING,
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(shuffleScene, ScenarioSupport.FULL_DECK_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            ScenarioSupport.waitForAwaitingCovered(shuffleController, ScenarioSupport.ONE_CARD_COUNT);
            FxDriver.waitUntil(
                    "призыв нового расклада после отмены перемешивания",
                    () -> oracleText
                        .drawPrompt()
                        .contains(FxDriver.onFxThread(() -> shuffleController.chat.getText())),
                    FxDriver.SCENARIO_TIMEOUT_MS
            );
            Thread.sleep(ScenarioSupport.SHUFFLE_CANCEL_SETTLE_DELAY_MS);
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
            ScenarioSupport.assertDeckCounter(
                    shuffleScene,
                    russian.deckCounter(DeckKind.FULL, ScenarioSupport.FULL_DECK_SIZE, ScenarioSupport.FULL_DECK_SIZE),
                    "счётчик полной колоды после отмены перемешивания"
            );
            WritableImage canceledShuffleFrame = FxDriver.snapshot(shuffleScene);
            FxDriver.save(canceledShuffleFrame, outputDirectory.resolve("13-cancel-shuffle-new-spread.png"));
            UiSmokeAssert.assertHasContent(canceledShuffleFrame, "новый расклад после отмены перемешивания");
            FxDriver.fireSlotClick(shuffleScene, shuffleController, 0);
            ScenarioSupport.waitForCompletedSpread(shuffleController, oracleText, "");
            ScenarioSupport.assertDeckCounter(
                    shuffleScene,
                    russian.deckCounter(
                            DeckKind.FULL,
                            ScenarioSupport.FULL_DECK_SIZE - 1,
                            ScenarioSupport.FULL_DECK_SIZE
                    ),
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
        for (int cardIndex = 0; cardIndex < ScenarioSupport.MAJOR_DECK_SIZE; cardIndex++) {
            service.startSpread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE).drawNext();
        }
    }

    private static boolean isReshufflePrompt(String text, OracleTextVariants oracleText) {
        for (String reshuffle : oracleText.reshufflePhrase()) {
            for (String prompt : oracleText.drawPrompt()) {
                if ((reshuffle + ScenarioSupport.RESHUFFLE_PROMPT_SEPARATOR + prompt).equals(text)) {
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

    public static void runTypingSkip(ScenarioFixture fixture) throws Exception {
        runTypingSkipFlow(
                fixture.scene(),
                fixture.controller(),
                fixture.russian(),
                fixture.oracleService(),
                fixture.outputDirectory(),
                fixture.soundEffects()
        );
    }

    public static void runAutoShuffle(ScenarioFixture fixture) throws Exception {
        runAutoShuffleFlow(
                fixture.scene(),
                fixture.controller(),
                fixture.russian(),
                fixture.oracleService(),
                fixture.outputDirectory()
        );
    }

    public static void runShuffleCancellation(ScenarioFixture fixture) throws Exception {
        runShuffleCancellationFlow(
                fixture.languagePreferences(),
                fixture.soundPreferences(),
                fixture.keyBindingsPreferences(),
                fixture.linkOpenerRecorder(),
                fixture.oracleService(),
                fixture.outputDirectory()
        );
    }

    public static void runChainedSkip(ScenarioFixture fixture) throws Exception {
        runChainedSkipFlow(
                fixture.languagePreferences(),
                fixture.soundPreferences(),
                fixture.keyBindingsPreferences(),
                fixture.linkOpenerRecorder(),
                fixture.oracleService(),
                fixture.outputDirectory()
        );
    }

    public static void runLanguageSwitchDuringTyping(ScenarioFixture fixture) throws Exception {
        runLanguageSwitchDuringTypingFlow(
                fixture.languagePreferences(),
                fixture.soundPreferences(),
                fixture.keyBindingsPreferences(),
                fixture.linkOpenerRecorder(),
                fixture.outputDirectory()
        );
    }

    public static void runOracleSpeechToggle(ScenarioFixture fixture) throws Exception {
        runOracleSpeechToggleFlow(fixture.linkOpenerRecorder());
    }

    private TypingShuffleScenario() {
    }
}

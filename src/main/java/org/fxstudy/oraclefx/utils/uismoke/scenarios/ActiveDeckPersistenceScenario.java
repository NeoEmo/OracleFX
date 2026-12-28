package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.controller.TarotControllerDependencies;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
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
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * Сценарий UI-smoke сохранения активной колоды между запусками: значение по
 * умолчанию, запись при старте гадания и вопросе, восстановление после
 * перезапуска со свежей колодой, сохранение при сбросе и откат повреждённого
 * значения. Каждый запуск использует новый контроллер и общий изолированный
 * узел {@link Preferences}.
 */
public final class ActiveDeckPersistenceScenario {
    private ActiveDeckPersistenceScenario() {
    }

    public static void run(ScenarioFixture fixture) throws Exception {
        Preferences node = Preferences.userRoot().node("oraclefx-ui-smoke-active-deck-" + UUID.randomUUID());
        try {
            ApplicationSettingsPreferences applicationPreferences = new ApplicationSettingsPreferences(node);
            applicationPreferences.save(ApplicationSettings
                .defaults()
                .withUserName(ScenarioSupport.SMOKE_USER_NAME)
                .withTypingFrameMillis(ApplicationSettings.MIN_TYPING_FRAME_MILLIS)
            );
            node.remove(ApplicationSettingsPreferences.ACTIVE_DECK_KEY);
            Messages russian = new Messages(InterfaceLanguage.RU, Optional.of(ScenarioSupport.SMOKE_USER_NAME));
            OracleTextVariants oracleText = ScenarioSupport
                .deterministicOracleService()
                .variants(InterfaceLanguage.RU);

            runFirstLaunchAndReading(node, applicationPreferences, russian, oracleText);
            runRestartRestoresDeckAndResetPreservesIt(node, applicationPreferences, russian, oracleText);
            runQuestionSwitchesToFullAndPersists(node, applicationPreferences, russian);
            runCorruptedValueFallsBackToFull(node, applicationPreferences, russian);
        } finally {
            try {
                node.removeNode();
            } catch (BackingStoreException ignored) {
                // Изолированный узел настроек мог не успеть создаться.
            }
        }
    }

    private static void runFirstLaunchAndReading(
            Preferences node,
            ApplicationSettingsPreferences applicationPreferences,
            Messages russian,
            OracleTextVariants oracleText
    ) throws Exception {
        ControllerSession session = openController(node);
        try {
            assertActiveDeck(
                    session,
                    russian,
                    DeckKind.FULL,
                    ScenarioSupport.FULL_DECK_SIZE,
                    "первый запуск без сохранённой активной колоды"
            );
            UiSmokeAssert.assertEquals(
                    DeckKind.FULL,
                    applicationPreferences.load().activeDeck(),
                    "отсутствующее сохранение даёт полную колоду"
            );
            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(session.scene(), ScenarioSupport.MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            ScenarioSupport.waitForAwaitingCovered(session.controller(), ScenarioSupport.ONE_CARD_COUNT);
            assertActiveDeck(
                    session,
                    russian,
                    DeckKind.MAJOR_ARCANA,
                    ScenarioSupport.MAJOR_DECK_SIZE,
                    "старт гадания со старшими арканами"
            );
            UiSmokeAssert.assertEquals(
                    "MAJOR_ARCANA",
                    node.get(ApplicationSettingsPreferences.ACTIVE_DECK_KEY, null),
                    "старт со старшими арканами сохраняет MAJOR_ARCANA"
            );
            UiSmokeAssert.assertEquals(
                    DeckKind.MAJOR_ARCANA,
                    applicationPreferences.load().activeDeck(),
                    "сохранённая активная колода старших арканов"
            );
            FxDriver.fireSlotClick(session.scene(), session.controller(), 0);
            ScenarioSupport.waitForCompletedSpread(session.controller(), oracleText, "");
            assertDeckCounter(
                    session,
                    russian,
                    DeckKind.MAJOR_ARCANA,
                    ScenarioSupport.MAJOR_DECK_SIZE - 1,
                    "израсходованная карта старших арканов перед перезапуском"
            );
        } finally {
            closeController(session);
        }
    }

    private static void runRestartRestoresDeckAndResetPreservesIt(
            Preferences node,
            ApplicationSettingsPreferences applicationPreferences,
            Messages russian,
            OracleTextVariants oracleText
    ) throws Exception {
        ControllerSession restarted = openController(node);
        try {
            UiSmokeAssert.assertEquals(
                    DeckKind.MAJOR_ARCANA,
                    restarted.controller().applicationSettings().activeDeck(),
                    "после перезапуска восстановлена активная колода старших арканов"
            );
            assertActiveDeck(
                    restarted,
                    russian,
                    DeckKind.MAJOR_ARCANA,
                    ScenarioSupport.MAJOR_DECK_SIZE,
                    "перезапуск со свежей колодой старших арканов"
            );

            FxDriver.onFxThread(() -> {
                ScenarioSupport.findButton(restarted.scene(), ScenarioSupport.MAJOR_ARCANA_ONE_BUTTON_SELECTOR).fire();
                return null;
            });
            ScenarioSupport.waitForAwaitingCovered(restarted.controller(), ScenarioSupport.ONE_CARD_COUNT);
            FxDriver.fireSlotClick(restarted.scene(), restarted.controller(), 0);
            ScenarioSupport.waitForCompletedSpread(restarted.controller(), oracleText, "");
            assertDeckCounter(
                    restarted,
                    russian,
                    DeckKind.MAJOR_ARCANA,
                    ScenarioSupport.MAJOR_DECK_SIZE - 1,
                    "старшие арканы после перезапуска перед сбросом"
            );
            fireReset(restarted, russian, "сброс колоды старших арканов");
            assertActiveDeck(
                    restarted,
                    russian,
                    DeckKind.MAJOR_ARCANA,
                    ScenarioSupport.MAJOR_DECK_SIZE,
                    "сброс сохранил активную колоду старших арканов"
            );
            UiSmokeAssert.assertEquals(
                    DeckKind.MAJOR_ARCANA,
                    applicationPreferences.load().activeDeck(),
                    "сброс не изменил сохранённую активную колоду"
            );
        } finally {
            closeController(restarted);
        }
    }

    private static void runQuestionSwitchesToFullAndPersists(
            Preferences node,
            ApplicationSettingsPreferences applicationPreferences,
            Messages russian
    ) throws Exception {
        ControllerSession restarted = openController(node);
        try {
            assertActiveDeck(
                    restarted,
                    russian,
                    DeckKind.MAJOR_ARCANA,
                    ScenarioSupport.MAJOR_DECK_SIZE,
                    "старшие арканы перед вопросом"
            );
            FxDriver.onFxThread(() -> {
                restarted.controller().questionField.setText(ScenarioSupport.QUESTION);
                restarted.controller().handleQuestion(new ActionEvent());
                return null;
            });
            ScenarioSupport.waitForAwaitingCovered(restarted.controller(), ScenarioSupport.ONE_CARD_COUNT);
            assertActiveDeck(
                    restarted,
                    russian,
                    DeckKind.FULL,
                    ScenarioSupport.FULL_DECK_SIZE,
                    "вопрос переключил активную колоду на полную"
            );
            UiSmokeAssert.assertEquals(
                    "FULL",
                    node.get(ApplicationSettingsPreferences.ACTIVE_DECK_KEY, null),
                    "вопрос сохраняет FULL"
            );
            UiSmokeAssert.assertEquals(
                    DeckKind.FULL,
                    applicationPreferences.load().activeDeck(),
                    "сохранённая активная колода после вопроса"
            );
            fireReset(restarted, russian, "сброс после вопроса");
            assertActiveDeck(
                    restarted,
                    russian,
                    DeckKind.FULL,
                    ScenarioSupport.FULL_DECK_SIZE,
                    "сброс после вопроса сохранил полную колоду"
            );
            UiSmokeAssert.assertEquals(
                    DeckKind.FULL,
                    applicationPreferences.load().activeDeck(),
                    "сброс после вопроса не изменил сохранённую полную колоду"
            );
        } finally {
            closeController(restarted);
        }
    }

    private static void runCorruptedValueFallsBackToFull(
            Preferences node,
            ApplicationSettingsPreferences applicationPreferences,
            Messages russian
    ) throws Exception {
        node.put(ApplicationSettingsPreferences.ACTIVE_DECK_KEY, "corrupted-deck");
        ControllerSession session = openController(node);
        try {
            UiSmokeAssert.assertEquals(
                    DeckKind.FULL,
                    session.controller().applicationSettings().activeDeck(),
                    "повреждённое значение активной колоды откатывается к FULL"
            );
            assertActiveDeck(
                    session,
                    russian,
                    DeckKind.FULL,
                    ScenarioSupport.FULL_DECK_SIZE,
                    "запуск с повреждённым значением активной колоды"
            );
            UiSmokeAssert.assertEquals(
                    DeckKind.FULL,
                    applicationPreferences.load().activeDeck(),
                    "повреждённое значение загружается как полная колода"
            );
        } finally {
            closeController(session);
        }
    }

    private static void fireReset(ControllerSession session, Messages messages, String description) throws Exception {
        FxDriver.onFxThread(() -> {
            ScenarioSupport.findButton(session.scene(), ScenarioSupport.RESET_DECK_BUTTON_SELECTOR).fire();
            ScenarioSupport.assertResetCleanInFx(session.scene(), session.controller(), messages, description);
            return null;
        });
    }

    private static void assertActiveDeck(
            ControllerSession session,
            Messages messages,
            DeckKind expectedDeck,
            int totalDeckSize,
            String description
    ) throws Exception {
        UiSmokeAssert.assertEquals(
                expectedDeck,
                FxDriver.onFxThread(() -> session.controller().applicationSettings().activeDeck()),
                description + ": активная колода в настройках"
        );
        assertDeckCounter(session, messages, expectedDeck, totalDeckSize, description);
    }

    private static void assertDeckCounter(
            ControllerSession session,
            Messages messages,
            DeckKind expectedDeck,
            int remainingCardCount,
            String description
    ) throws Exception {
        ScenarioSupport.assertDeckCounter(
                session.scene(),
                messages.deckCounter(expectedDeck, remainingCardCount, expectedDeck.size()),
                description
        );
    }

    private static ControllerSession openController(Preferences node) throws Exception {
        return FxDriver.onFxThread(() -> {
            OracleTextService oracleTextService = ScenarioSupport.deterministicOracleService();
            FXMLLoader loader = new FXMLLoader(ScenarioSupport.class.getResource(ResourcePaths.FXML_VIEW));
            loader.setControllerFactory(controllerType -> {
                if (controllerType == TarotController.class) {
                    TarotControllerDependencies dependencies = new TarotControllerDependencies(
                            new InterfaceLanguagePreferences(node),
                            new SoundSettingsPreferences(node),
                            new KeyBindingsPreferences(node),
                            new GraphicsSettingsPreferences(node),
                            new TarotService(new Random(ScenarioSupport.RANDOM_SEED)),
                            oracleTextService,
                            ScenarioSupport.TYPING_FRAME_MILLIS,
                                location -> {},
                                location -> {},
                            SilentSoundEffects.INSTANCE,
                            SilentMusicEngine.INSTANCE,
                                () -> {},
                            new ApplicationSettingsPreferences(node)
                    );
                    return new TarotController(dependencies);
                }
                throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
            });
            Parent root = loader.load();
            TarotController controller = loader.getController();
            Scene scene = new Scene(root, ScenarioSupport.SCENE_WIDTH, ScenarioSupport.SCENE_HEIGHT);
            scene.getStylesheets().add(ScenarioSupport.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
            scene.getStylesheets().add(ScenarioSupport.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
            AppCursors.applyDefaultCursor(scene);
            Stage stage = new Stage();
            stage.setTitle("OracleFX UI smoke — активная колода");
            stage.setScene(scene);
            stage.show();
            return new ControllerSession(stage, scene, controller);
        });
    }

    private static void closeController(ControllerSession session) throws Exception {
        FxDriver.onFxThread(() -> {
            Platform.setImplicitExit(false);
            Stage stage = session.stage();
            stage.setScene(null);
            stage.close();
            return null;
        });
    }

    private record ControllerSession(Stage stage, Scene scene, TarotController controller) {}
}

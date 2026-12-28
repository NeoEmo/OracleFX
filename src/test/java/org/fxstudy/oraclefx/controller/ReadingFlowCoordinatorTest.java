package org.fxstudy.oraclefx.controller;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.scene.control.TextArea;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettings;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBinding;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.testing.JavaFxTestToolkit;
import org.fxstudy.oraclefx.ui.OracleSpeechBubble;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReadingFlowCoordinatorTest {
    private static final long WAIT_TIMEOUT_SECONDS = 10L;
    private static final long TEST_TYPING_FRAME_MILLIS = 8L;
    private static final Messages RUSSIAN = new Messages(InterfaceLanguage.RU, Optional.of("Тест"));
    @TempDir
    Path tempDir;
    private Preferences node;

    @BeforeAll
    static void startFxToolkit() {
        Assumptions.assumeTrue(JavaFxTestToolkit.startIfAvailable(), "JavaFX toolkit недоступен в headless-окружении");
    }

    @BeforeEach
    void createIsolatedNode() {
        node = Preferences.userRoot().node("oraclefx-reading-flow-test-" + UUID.randomUUID());
    }

    @AfterEach
    void removeIsolatedNode() throws BackingStoreException {
        node.removeNode();
    }

    @Test
    void restoresInitialActiveDeckAndResetPreservesItWithoutNotifyingChange() throws Exception {
        RecordingActions actions = new RecordingActions();
        runOnFxThread(() -> {
            ReadingFlowCoordinator coordinator = createCoordinator(DeckKind.MAJOR_ARCANA, actions);

            Assertions.assertEquals(DeckKind.MAJOR_ARCANA, coordinator.activeDeck());
            Assertions.assertEquals(List.of(), actions.changedDecks, "восстановление не сохраняет значение заново");

            coordinator.resetDeck();
            coordinator.skipActiveTypewriters();

            Assertions.assertEquals(DeckKind.MAJOR_ARCANA, coordinator.activeDeck(), "сброс сохраняет активную колоду");
            Assertions.assertEquals(List.of(), actions.changedDecks, "сброс не меняет сохранённую активную колоду");
            Assertions.assertEquals(List.of(DeckKind.MAJOR_ARCANA), actions.counterDecks);
        });
    }

    @Test
    void launchReadingNotifiesChosenDeckAndQuestionAlwaysSelectsFullDeck() throws Exception {
        RecordingActions actions = new RecordingActions();
        runOnFxThread(() -> {
            ReadingFlowCoordinator coordinator = createCoordinator(DeckKind.FULL, actions);

            coordinator.launchReading(new ReadingButtonBinding(ReadingId.DAILY, DeckKind.MAJOR_ARCANA));
            Assertions.assertEquals(DeckKind.MAJOR_ARCANA, coordinator.activeDeck());
            Assertions.assertEquals(List.of(DeckKind.MAJOR_ARCANA), actions.changedDecks);
            Assertions.assertEquals(DeckKind.MAJOR_ARCANA, actions.counterDecks.getLast());

            coordinator.askQuestion(QuestionText.fromInput("  Будет ли успех?  "));
            Assertions.assertEquals(DeckKind.FULL, coordinator.activeDeck());
            Assertions.assertEquals(List.of(DeckKind.MAJOR_ARCANA, DeckKind.FULL), actions.changedDecks);
            Assertions.assertTrue(coordinator.questionPromptAccepted());
            Assertions.assertEquals(DeckKind.FULL, actions.counterDecks.getLast());
            coordinator.skipActiveTypewriters();
        });
    }

    @Test
    void launchingFullDeckAfterRestoredMajorDeckNotifiesFullDeck() throws Exception {
        RecordingActions actions = new RecordingActions();
        runOnFxThread(() -> {
            ReadingFlowCoordinator coordinator = createCoordinator(DeckKind.MAJOR_ARCANA, actions);

            coordinator.launchReading(new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL));

            Assertions.assertEquals(DeckKind.FULL, coordinator.activeDeck());
            Assertions.assertEquals(List.of(DeckKind.FULL), actions.changedDecks);
            Assertions.assertEquals(DeckKind.FULL, actions.counterDecks.getLast());
            coordinator.skipActiveTypewriters();
        });
    }

    @Test
    void defaultConstructorRestoresFullDeck() throws Exception {
        RecordingActions actions = new RecordingActions();
        runOnFxThread(() -> {
            TextArea card = new TextArea();
            TextArea prediction = new TextArea();
            OracleSpeechBubble chat = new OracleSpeechBubble();
            ReadingFlowCoordinator coordinator = new ReadingFlowCoordinator(
                    dependencies(),
                    actions,
                    null,
                    null,
                    chat,
                    card,
                    prediction,
                    RUSSIAN,
                    new OracleTextService(new Random(42L)),
                    new ReadingHistoryService(tempDir.resolve("history.json")),
                    TEST_TYPING_FRAME_MILLIS
            );

            Assertions.assertEquals(DeckKind.FULL, coordinator.activeDeck());
            Assertions.assertEquals(List.of(), actions.changedDecks);
        });
    }

    private ReadingFlowCoordinator createCoordinator(DeckKind initialActiveDeck, RecordingActions actions) {
        return new ReadingFlowCoordinator(
                dependencies(),
                actions,
                null,
                null,
                new OracleSpeechBubble(),
                new TextArea(),
                new TextArea(),
                RUSSIAN,
                new OracleTextService(new Random(42L)),
                new ReadingHistoryService(tempDir.resolve("history.json")),
                TEST_TYPING_FRAME_MILLIS,
                initialActiveDeck
        );
    }

    private TarotControllerDependencies dependencies() {
        return new TarotControllerDependencies(
                new InterfaceLanguagePreferences(node),
                new SoundSettingsPreferences(node),
                new KeyBindingsPreferences(node),
                new GraphicsSettingsPreferences(node),
                new TarotService(TarotCatalog.standard(InterfaceLanguage.RU), new Random(42L)),
                new OracleTextService(new Random(42L)),
                TEST_TYPING_FRAME_MILLIS,
                    location -> {},
                    location -> {},
                SilentSoundEffects.INSTANCE,
                SilentMusicEngine.INSTANCE,
                    () -> {},
                ApplicationSettingsPreferences.fixed(ApplicationSettings.defaults())
        );
    }

    private static void runOnFxThread(ThrowingRunnable action) throws Exception {
        AtomicReference<Throwable> failure = new AtomicReference<>();
        CountDownLatch completionLatch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Throwable throwable) {
                failure.set(throwable);
            } finally {
                completionLatch.countDown();
            }
        });
        Assertions.assertTrue(
                completionLatch.await(WAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS),
                "проверка сценария гадания не завершилась вовремя"
        );
        if (failure.get() != null) {
            throw new AssertionError(failure.get());
        }
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static final class RecordingActions implements ReadingFlowActions {
        private final List<DeckKind> changedDecks = new ArrayList<>();
        private final List<DeckKind> counterDecks = new ArrayList<>();

        @Override
        public void refreshDeckCounter(DeckKind activeDeck) {
            counterDecks.add(activeDeck);
        }

        @Override
        public void onActiveDeckChanged(DeckKind activeDeck) {
            changedDecks.add(activeDeck);
        }

        @Override
        public void clearQuestionInput() {
            // Не требуется для проверки активной колоды.
        }

        @Override
        public void refreshQuestionPrompt() {
            // Не требуется для проверки активной колоды.
        }

        @Override
        public void refreshReadingExportAvailability() {
            // Не требуется для проверки активной колоды.
        }
    }
}

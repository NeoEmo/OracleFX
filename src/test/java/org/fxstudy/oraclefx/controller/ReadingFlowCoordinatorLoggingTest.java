package org.fxstudy.oraclefx.controller;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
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
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.logging.AppLog;
import org.fxstudy.oraclefx.logic.service.logging.LoggingService;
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

class ReadingFlowCoordinatorLoggingTest {
    private static final long TEST_TYPING_FRAME_MILLIS = 8L;
    @TempDir
    Path tempDir;
    private Preferences node;

    @BeforeAll
    static void startFxToolkit() {
        Assumptions.assumeTrue(JavaFxTestToolkit.startIfAvailable(), "JavaFX toolkit недоступен в headless-окружении");
    }

    @BeforeEach
    void createIsolatedNode() {
        node = Preferences.userRoot().node("oraclefx-reading-logging-test-" + UUID.randomUUID());
    }

    @AfterEach
    void removeIsolatedNode() throws BackingStoreException {
        node.removeNode();
    }

    @Test
    void readingStartFailureLogsRedactedErrorWithStacktrace() throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        LoggingService logger = new LoggingService(logFile, Clock.systemUTC(), message -> {});
        LoggingService previous = AppLog.install(logger);
        try {
            AtomicReference<Throwable> thrownError = new AtomicReference<>();
            runOnFxThread(() -> {
                ReadingFlowCoordinator coordinator = createCoordinator(new FailingActions("SECRET-READING-QUESTION"));
                try {
                    coordinator.launchReading(new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL));
                } catch (RuntimeException exception) {
                    thrownError.set(exception);
                }
            });

            Assertions.assertNotNull(thrownError.get(), "ошибка старта гадания пробрасывается как раньше");
            String logContent = Files.readString(logFile, StandardCharsets.UTF_8);
            Assertions.assertTrue(logContent.contains("ERROR [reading]"));
            Assertions.assertTrue(logContent.contains("at "), "ошибка старта гадания пишется со stacktrace");
            Assertions.assertFalse(logContent.contains("SECRET-READING-QUESTION"));
        } finally {
            AppLog.install(previous);
            logger.close();
        }
    }

    @Test
    void successfulReadingStartCancelAndResetDoNotWriteInfo() throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        LoggingService logger = new LoggingService(logFile, Clock.systemUTC(), message -> {});
        LoggingService previous = AppLog.install(logger);
        try {
            runOnFxThread(() -> {
                ReadingFlowCoordinator coordinator = createCoordinator(new RecordingActions());
                coordinator.launchReading(new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL));
                coordinator.skipActiveTypewriters();
                Assertions.assertTrue(coordinator.cancelActiveReading());
                coordinator.resetDeck();
            });

            List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
            Assertions.assertTrue(lines.isEmpty(), "успешные операции гадания не пишутся в INFO: " + lines);
        } finally {
            AppLog.install(previous);
            logger.close();
        }
    }

    private ReadingFlowCoordinator createCoordinator(ReadingFlowActions actions) {
        TarotControllerDependencies dependencies = new TarotControllerDependencies(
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
        return new ReadingFlowCoordinator(
                dependencies,
                actions,
                null,
                null,
                new OracleSpeechBubble(),
                new TextArea(),
                new TextArea(),
                new Messages(InterfaceLanguage.RU),
                new OracleTextService(new Random(42L)),
                new ReadingHistoryService(tempDir.resolve("history.json")),
                TEST_TYPING_FRAME_MILLIS,
                DeckKind.FULL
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
        Assertions.assertTrue(completionLatch.await(10, TimeUnit.SECONDS), "FX-задача завершилась по таймауту");
        if (failure.get() != null) {
            throw new AssertionError(failure.get());
        }
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static final class RecordingActions implements ReadingFlowActions {
        @Override
        public void refreshDeckCounter(DeckKind activeDeck) {}

        @Override
        public void onActiveDeckChanged(DeckKind activeDeck) {}

        @Override
        public void clearQuestionInput() {}

        @Override
        public void refreshQuestionPrompt() {}

        @Override
        public void refreshReadingExportAvailability() {}
    }

    private static final class FailingActions implements ReadingFlowActions {
        private final String failureMessage;

        private FailingActions(String failureMessage) {
            this.failureMessage = failureMessage;
        }

        @Override
        public void refreshDeckCounter(DeckKind activeDeck) {}

        @Override
        public void onActiveDeckChanged(DeckKind activeDeck) {
            throw new IllegalStateException(failureMessage);
        }

        @Override
        public void clearQuestionInput() {}

        @Override
        public void refreshQuestionPrompt() {}

        @Override
        public void refreshReadingExportAvailability() {}
    }
}

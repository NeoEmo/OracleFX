package org.fxstudy.oraclefx.utils.fullsmoke;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.prefs.BackingStoreException;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.controller.TarotControllerDependencies;
import org.fxstudy.oraclefx.launcher.TarotApplication;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettings;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.ScenarioSupport;

/**
 * Точка входа полного сквозного прогона {@code make full-smoke}: поднимает
 * JavaFX, изолированное окружение {@link FullSmokeContext}, проходит
 * {@link FullApplicationScenario}, пишет production-лог жизненного цикла и проверяет
 * его {@link FullSmokeLogValidator}. Не входит в {@code mvn verify} и
 * {@code make ui-smoke}.
 */
public final class FullSmokeRunner {
    private static final int INITIAL_WIDTH = 1400;
    private static final int INITIAL_HEIGHT = 800;
    private static final String DEFAULT_OUTPUT_DIRECTORY = "target/full-smoke";

    private FullSmokeRunner() {
    }

    public static void main(String[] arguments) throws Exception {
        Path outputDirectory = Path.of(arguments.length > 0 ? arguments[0] : DEFAULT_OUTPUT_DIRECTORY);
        Files.createDirectories(outputDirectory);
        deleteStaleLogFiles(outputDirectory);
        Thread.setDefaultUncaughtExceptionHandler((thread, uncaughtError) -> FxDriver.recordUncaughtError(uncaughtError));
        AtomicReference<Exception> startupFailure = new AtomicReference<>();
        FullSmokeContext context = FullSmokeContext.open(outputDirectory);
        FullSmokeEvidence evidence = new FullSmokeEvidence();
        context
            .applicationPreferences()
            .save(ApplicationSettings.defaults().withTypingFrameMillis(ApplicationSettings.MIN_TYPING_FRAME_MILLIS));
        TarotApplication.logApplicationStart(context.languagePreferences().load());
        CountDownLatch startupCompleted = new CountDownLatch(1);
        Exception scenarioFailure = null;
        try {
            startFxRuntime(context, startupFailure, startupCompleted);
            startupCompleted.await();
            if (startupFailure.get() != null) {
                throw new IllegalStateException("Не удалось открыть сцену полного прогона", startupFailure.get());
            }
            try {
                FullApplicationScenario.run(context, evidence);
                context.musicEngine().stop();
                context.soundEffects().shutdown();
                TarotApplication.logApplicationFinished();
            } catch (Exception exception) {
                scenarioFailure = exception;
            }
            if (scenarioFailure == null && startupFailure.get() != null) {
                scenarioFailure = startupFailure.get();
            }
            if (scenarioFailure == null && FxDriver.uncaughtError() != null) {
                scenarioFailure = new IllegalStateException("Необработанное исключение FX", FxDriver.uncaughtError());
            }
        } finally {
            try {
                closeStage(context);
            } catch (Exception exception) {
                if (scenarioFailure == null) {
                    scenarioFailure = exception;
                }
            }
            try {
                context.removeIsolatedPreferences();
            } catch (BackingStoreException exception) {
                if (scenarioFailure == null) {
                    scenarioFailure = exception;
                }
            }
            context.restoreLogging();
            context.restoreDataFileProperties();
            context.cleanupIsolatedData();
        }
        if (scenarioFailure == null) {
            try {
                FullSmokeLogValidator.validate(context.logFile(), evidence.forbiddenFragments());
            } catch (Exception exception) {
                scenarioFailure = exception;
            }
        }
        Platform.exit();
        if (scenarioFailure != null) {
            ScenarioSupport.LOGGER.log(System.Logger.Level.ERROR, "Full smoke failed", scenarioFailure);
            throw new IllegalStateException("Full smoke failed", scenarioFailure);
        }
        long logLines = Files.readAllLines(context.logFile()).size();
        System.out.println("Full smoke OK: log " + context.logFile().toAbsolutePath() + " (" + logLines + " lines)");
        System.exit(0);
    }

    private static void deleteStaleLogFiles(Path outputDirectory) throws Exception {
        Files.deleteIfExists(outputDirectory.resolve("oraclefx.log"));
        for (int archiveIndex = 1; archiveIndex <= 3; archiveIndex++) {
            Files.deleteIfExists(outputDirectory.resolve("oraclefx.log." + archiveIndex));
        }
    }

    private static void startFxRuntime(
            FullSmokeContext context,
            AtomicReference<Exception> failure,
            CountDownLatch startupCompleted
    ) {
        Platform.startup(() -> {
            Platform.setImplicitExit(false);
            Thread
                .currentThread()
                .setUncaughtExceptionHandler((thread, uncaughtError) -> FxDriver.recordUncaughtError(uncaughtError));
            try {
                FXMLLoader loader = new FXMLLoader(FullSmokeRunner.class.getResource(ResourcePaths.FXML_VIEW));
                loader.setControllerFactory(controllerType -> {
                    if (controllerType == TarotController.class) {
                        TarotService tarotService = new TarotService(
                                new Random(FullSmokeContext.RANDOM_SEED),
                                InterfaceLanguage.RU,
                                context.contentRepository()
                        );
                        TarotControllerDependencies dependencies = new TarotControllerDependencies(
                                context.languagePreferences(),
                                context.soundPreferences(),
                                context.keyBindingsPreferences(),
                                context.graphicsPreferences(),
                                tarotService,
                                context.oracleTextService(),
                                ApplicationSettings.MIN_TYPING_FRAME_MILLIS,
                                context.linkOpenerRecorder(),
                                context.linkOpenerRecorder(),
                                context.soundEffects(),
                                context.musicEngine(),
                                () -> context.exitRequests().incrementAndGet(),
                                context.applicationPreferences(),
                                context.clipboardWriter(),
                                context.exportChooser(),
                                context.clock()
                        );
                        return new TarotController(dependencies);
                    }
                    throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
                });
                Parent root = loader.load();
                TarotController controller = loader.getController();
                Scene scene = new Scene(root, INITIAL_WIDTH, INITIAL_HEIGHT);
                scene.getStylesheets().add(FullSmokeRunner.class
                    .getResource(ResourcePaths.STYLES_CSS)
                    .toExternalForm());
                scene.getStylesheets().add(FullSmokeRunner.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
                AppCursors.applyDefaultCursor(scene);
                Stage stage = new Stage();
                stage.setTitle("OracleFX full smoke");
                stage.setMinWidth(TarotApplication.MIN_WIDTH);
                stage.setMinHeight(TarotApplication.MIN_HEIGHT);
                stage.setScene(scene);
                stage.show();
                context.stageReference().set(stage);
                context.sceneReference().set(scene);
                context.controllerReference().set(controller);
            } catch (Exception exception) {
                failure.set(exception);
            } finally {
                startupCompleted.countDown();
            }
        });
    }

    private static void closeStage(FullSmokeContext context) throws Exception {
        if (context.stageReference().get() == null) {
            return;
        }
        FxDriver.onFxThread(() -> {
            Platform.setImplicitExit(false);
            Stage stage = context.stageReference().get();
            if (stage != null) {
                stage.setScene(null);
                stage.close();
            }
            return null;
        });
    }
}

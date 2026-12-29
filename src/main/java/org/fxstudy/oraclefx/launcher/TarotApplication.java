package org.fxstudy.oraclefx.launcher;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.fxstudy.oraclefx.audio.AudioClipSfxEngine;
import org.fxstudy.oraclefx.audio.JavaFxMusicEngine;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.controller.TarotControllerDependencies;
import org.fxstudy.oraclefx.logic.service.audio.MusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffects;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.link.LinkOpener;
import org.fxstudy.oraclefx.logic.service.logging.AppLog;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.WindowMode;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.internal.AppCursors;

public class TarotApplication extends Application {
    private static final int INITIAL_WIDTH = 1400;
    private static final int INITIAL_HEIGHT = 800;
    public static final int MIN_WIDTH = 1180;
    public static final int MIN_HEIGHT = 720;
    private MusicEngine musicEngine;
    private SoundEffects soundEffects;

    @Override
    public void start(Stage stage) throws IOException {
        AppLog.initialize();
        installUncaughtExceptionHandlers();
        logApplicationStart();
        long startedAtNanos = System.nanoTime();
        StartupSplashPolicy splashPolicy = new StartupSplashPolicy(startedAtNanos);
        StartupContext startupContext = new StartupContext();
        StartupPreparation preparation =
                new StartupPreparation(startupContext, JavaFxThreadRunner.INSTANCE, INITIAL_WIDTH, INITIAL_HEIGHT);
        List<StartupPipeline.Step> steps = preparation.steps();
        AtomicReference<StartupProgress> latestProgress =
                new AtomicReference<>(new StartupProgress(0, steps.size(), steps.getFirst().stage()));
        AtomicReference<StartupSplashWindow> splashWindow = new AtomicReference<>();
        AtomicBoolean startupFinished = new AtomicBoolean(false);

        PauseTransition splashDelay =
                new PauseTransition(Duration.millis(StartupSplashPolicy.DEFAULT_THRESHOLD_NANOS / 1_000_000.0));
        splashDelay.setOnFinished(event -> onSplashDelay(
                splashDelay,
                stage,
                startupContext,
                splashPolicy,
                latestProgress,
                splashWindow,
                startupFinished
        ));
        splashDelay.play();

        StartupPipeline pipeline = new StartupPipeline(steps, new StartupPipeline.Listener() {
            @Override
            public void onProgress(StartupProgress progress) {
                logStartupProgress(progress);
                latestProgress.set(progress);
                Platform.runLater(() -> {
                    StartupSplashWindow splash = splashWindow.get();
                    if (splash != null && !startupFinished.get()) {
                        splash.update(progress);
                    }
                });
            }

            @Override
            public void onStageFailed(StartupStage failedStage, Throwable error) {
                logStartupFailure(failedStage, error);
            }
        });

        Thread startupThread = new Thread(() -> {
            try {
                pipeline.run();
                AppLog.info(AppLog.COMPONENT_STARTUP, "Application startup complete");
            } catch (Throwable error) {
                logStartupFailure(null, error);
            } finally {
                Platform.runLater(() -> finishStartup(
                        stage,
                        startupContext,
                        splashDelay,
                        splashPolicy,
                        splashWindow,
                        startupFinished
                ));
            }
        }, "oraclefx-startup");
        startupThread.setDaemon(true);
        startupThread.start();
    }

    private void onSplashDelay(
            PauseTransition splashDelay,
            Stage primaryStage,
            StartupContext startupContext,
            StartupSplashPolicy splashPolicy,
            AtomicReference<StartupProgress> latestProgress,
            AtomicReference<StartupSplashWindow> splashWindow,
            AtomicBoolean startupFinished
    ) {
        if (startupFinished.get() || splashPolicy.isShown()) {
            return;
        }
        long remainingNanos = splashPolicy.remainingDelayNanos(System.nanoTime());
        if (remainingNanos > 0L) {
            splashDelay.setDuration(Duration.millis(Math.max(1.0, remainingNanos / 1_000_000.0)));
            splashDelay.playFromStart();
            return;
        }
        if (!splashPolicy.shouldShowNow(System.nanoTime())) {
            return;
        }
        try {
            startupContext.ensureIcons();
        } catch (RuntimeException | LinkageError error) {
            logStartupFailure(null, error);
        }
        StartupSplashWindow splash = new StartupSplashWindow(primaryStage, startupContext.icons());
        StartupProgress progress = latestProgress.get();
        if (progress != null) {
            splash.update(progress);
        }
        splashWindow.set(splash);
        splash.show();
    }

    private void finishStartup(
            Stage primaryStage,
            StartupContext startupContext,
            PauseTransition splashDelay,
            StartupSplashPolicy splashPolicy,
            AtomicReference<StartupSplashWindow> splashWindow,
            AtomicBoolean startupFinished
    ) {
        splashDelay.stop();
        splashPolicy.markFinished(System.nanoTime());
        startupFinished.set(true);
        StartupSplashWindow splash = splashWindow.getAndSet(null);
        try {
            Scene scene = createMainScene(startupContext);
            if (splash != null) {
                splash.close();
            }
            configureAndShowPrimaryStage(primaryStage, scene, startupContext);
        } catch (IOException exception) {
            if (splash != null) {
                splash.close();
            }
            throw new IllegalStateException("Не удалось загрузить главное окно", exception);
        } catch (RuntimeException | Error error) {
            if (splash != null) {
                splash.close();
            }
            throw error;
        }
    }

    private Scene createMainScene(StartupContext startupContext) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(TarotApplication.class.getResource(ResourcePaths.FXML_VIEW));
        HostServicesLinkOpener linkOpener = new HostServicesLinkOpener(getHostServices());
        if (isAudioDisabled()) {
            soundEffects = SilentSoundEffects.INSTANCE;
            musicEngine = SilentMusicEngine.INSTANCE;
        } else {
            soundEffects = new AudioClipSfxEngine();
            musicEngine = new JavaFxMusicEngine();
        }
        TarotControllerDependencies dependencies =
                createDependencies(startupContext, linkOpener, soundEffects, musicEngine);
        fxmlLoader.setControllerFactory(controllerType -> {
            if (controllerType == TarotController.class) {
                return new TarotController(dependencies);
            }
            throw new IllegalStateException("Unexpected FXML controller: " + controllerType.getName());
        });
        Scene scene = new Scene(fxmlLoader.load(), INITIAL_WIDTH, INITIAL_HEIGHT);
        scene.getStylesheets().add(getClass().getResource(ResourcePaths.STYLES_CSS).toExternalForm());
        scene.getStylesheets().add(getClass().getResource(ResourcePaths.THEME_CSS).toExternalForm());
        AppCursors.applyDefaultCursor(scene);
        return scene;
    }

    static TarotControllerDependencies createDependencies(
            StartupContext startupContext,
            LinkOpener linkOpener,
            SoundEffects soundEffects,
            MusicEngine musicEngine
    ) {
        Objects.requireNonNull(startupContext, "startupContext");
        YesNoContentRepository contentRepository =
                Objects.requireNonNull(startupContext.yesNoContentRepository(), "yesNoContentRepository");
        return TarotControllerDependencies
            .applicationDefaults(contentRepository)
            .withLinkOpener(linkOpener)
            .withAudio(soundEffects, musicEngine);
    }

    private void configureAndShowPrimaryStage(Stage stage, Scene scene, StartupContext startupContext) {
        System.setProperty("prism.allowhidpi", "false");
        // Иконка рисуется кодом в палитре колоды (AppIcon), без внешнего файла
        applyPrimaryStageIcons(stage, startupContext);
        stage.setTitle("OracleFX");
        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);
        stage.setScene(scene);
        // Выбранный режим окна (T-121) применяется здесь до показа главного окна.
        WindowMode windowMode = startupContext.graphicsSettings().windowMode();
        WindowModeApplier windowModeApplier = new WindowModeApplier(stage);
        windowModeApplier.apply(windowMode);
        stage.setOnCloseRequest(event -> stopAudio());
        stage.show();
        if (windowMode.isFullscreen()) {
            windowModeApplier.apply(windowMode);
        }
    }

    private static void applyPrimaryStageIcons(Stage stage, StartupContext startupContext) {
        try {
            startupContext.ensureIcons();
            List<Image> icons = startupContext.icons();
            if (!icons.isEmpty()) {
                stage.getIcons().setAll(icons);
            }
        } catch (RuntimeException | LinkageError error) {
            logStartupFailure(null, error);
        }
    }

    public static void logApplicationStart() {
        logApplicationStart(InterfaceLanguagePreferences.applicationDefaults().load());
    }

    public static void logApplicationStart(InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        String version = applicationVersion();
        String operatingSystem =
                System.getProperty("os.name", "unknown") + " " + System.getProperty("os.version", "unknown");
        String javaVersion = System.getProperty("java.version", "unknown");
        AppLog.info(
                AppLog.COMPONENT_APP,
                "Starting OracleFX version="
                + version
                + ", language="
                + language.code()
                + ", os="
                + operatingSystem
                + ", java="
                + javaVersion
        );
    }

    public static void logApplicationFinished() {
        AppLog.info(AppLog.COMPONENT_APP, "Application finished");
    }

    private static String applicationVersion() {
        Package applicationPackage = TarotApplication.class.getPackage();
        String implementationVersion = applicationPackage == null ? null : applicationPackage.getImplementationVersion();
        return implementationVersion == null || implementationVersion.isBlank() ? "unknown" : implementationVersion;
    }

    private static void logStartupProgress(StartupProgress progress) {
        StartupStage stage = progress.activeStage();
        int stageIndex = StartupStage.orderedStages().indexOf(stage);
        if (stageIndex < 0) {
            return;
        }
        if (progress.completedStages() == stageIndex) {
            AppLog.info(
                    AppLog.COMPONENT_STARTUP,
                    "Startup stage " + stage + " started (" + (stageIndex + 1) + "/" + progress.totalStages() + ")"
            );
        } else if (progress.completedStages() == stageIndex + 1) {
            AppLog.info(
                    AppLog.COMPONENT_STARTUP,
                    "Startup stage " + stage + " completed (" + progress.completedStages() + "/" + progress.totalStages() + ")"
            );
        }
    }

    private static void installUncaughtExceptionHandlers() {
        Thread.setDefaultUncaughtExceptionHandler(TarotApplication::reportUncaughtException);
        Thread.currentThread().setUncaughtExceptionHandler(TarotApplication::reportUncaughtException);
    }

    private static void reportUncaughtException(Thread thread, Throwable error) {
        AppLog.logUncaught(thread, error);
        if (error != null) {
            error.printStackTrace(System.err);
        }
    }

    private static void logStartupFailure(StartupStage stage, Throwable error) {
        String scope = stage == null ? "startup" : "startup stage " + stage;
        String message = stage == null ? "Application startup failed" : "Startup stage " + stage + " failed";
        if (error == null) {
            AppLog.error(AppLog.COMPONENT_STARTUP, message);
        } else {
            AppLog.error(AppLog.COMPONENT_STARTUP, message, error);
        }
        System.err.println("OracleFX " + scope + " failed: " + error);
        if (error != null) {
            error.printStackTrace(System.err);
        }
    }

    @Override
    public void stop() {
        try {
            stopAudio();
        } finally {
            logApplicationFinished();
        }
    }

    private void stopAudio() {
        if (musicEngine != null) {
            musicEngine.stop();
        }
        if (soundEffects != null) {
            soundEffects.shutdown();
        }
    }

    private static boolean isAudioDisabled() {
        String environmentValue = System.getenv("ORACLEFX_AUDIO_DISABLED");
        return Boolean.getBoolean("oraclefx.audio.disabled")
                || "1".equals(environmentValue)
                || "true".equalsIgnoreCase(environmentValue);
    }
}

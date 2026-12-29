package org.fxstudy.oraclefx.utils.smoke;

import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.internal.AppCursors;

/**
 * Общий запуск JavaFX-сцены smoke-прогонов (UI-smoke и полного прогона):
 * поднимает FX runtime, загружает production-FXML с переданной фабрикой
 * контроллера, применяет стили и курсоры, показывает окно и сообщает результат
 * готовности или ошибку запуска.
 */
public final class SmokeFxRuntime {
    private final Consumer<Throwable> uncaughtErrorRecorder;
    private final CountDownLatch startupCompleted = new CountDownLatch(1);
    private final AtomicReference<Exception> startupFailure = new AtomicReference<>();

    public SmokeFxRuntime(Consumer<Throwable> uncaughtErrorRecorder) {
        this.uncaughtErrorRecorder = Objects.requireNonNull(uncaughtErrorRecorder, "uncaughtErrorRecorder");
    }

    public void start(
            String stageTitle,
            int sceneWidth,
            int sceneHeight,
            Supplier<TarotController> controllerFactory,
            Consumer<SmokeFxSession> onReady
    ) {
        start(stageTitle, sceneWidth, sceneHeight, 0.0, 0.0, controllerFactory, onReady);
    }

    public void start(
            String stageTitle,
            int sceneWidth,
            int sceneHeight,
            double minimumWidth,
            double minimumHeight,
            Supplier<TarotController> controllerFactory,
            Consumer<SmokeFxSession> onReady
    ) {
        Objects.requireNonNull(stageTitle, "stageTitle");
        Objects.requireNonNull(controllerFactory, "controllerFactory");
        Objects.requireNonNull(onReady, "onReady");
        Platform.startup(() -> {
            Platform.setImplicitExit(false);
            Thread
                .currentThread()
                .setUncaughtExceptionHandler((thread, uncaughtError) -> uncaughtErrorRecorder.accept(uncaughtError));
            try {
                Stage stage = new Stage();
                stage.setTitle(stageTitle);
                if (minimumWidth > 0.0 && minimumHeight > 0.0) {
                    stage.setMinWidth(minimumWidth);
                    stage.setMinHeight(minimumHeight);
                }
                SmokeFxSession session = createSession(stage, sceneWidth, sceneHeight, controllerFactory);
                stage.show();
                onReady.accept(session);
            } catch (Exception exception) {
                startupFailure.set(exception);
            } finally {
                startupCompleted.countDown();
            }
        });
    }

    public void awaitStartup() throws InterruptedException {
        startupCompleted.await();
    }

    public Exception startupFailure() {
        return startupFailure.get();
    }

    private static SmokeFxSession createSession(
            Stage stage,
            int sceneWidth,
            int sceneHeight,
            Supplier<TarotController> controllerFactory
    ) throws IOException {
        FXMLLoader loader = new FXMLLoader(SmokeFxRuntime.class.getResource(ResourcePaths.FXML_VIEW));
        loader.setControllerFactory(controllerType -> {
            if (controllerType == TarotController.class) {
                return controllerFactory.get();
            }
            throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
        });
        Parent root = loader.load();
        TarotController controller = loader.getController();
        Scene scene = new Scene(root, sceneWidth, sceneHeight);
        scene.getStylesheets().add(SmokeFxRuntime.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
        scene.getStylesheets().add(SmokeFxRuntime.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
        AppCursors.applyDefaultCursor(scene);
        stage.setScene(scene);
        return new SmokeFxSession(stage, scene, controller);
    }
}

package org.fxstudy.oraclefx.engine.pipe;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;

/**
 * Выполняет задачи генерации на JavaFX Application Thread и управляет жизненным
 * циклом toolkit без System.exit.
 */
final class JavaFxToolkit {
    private static boolean startedByToolkit;

    private JavaFxToolkit() {
    }

    static void run(Callable<Void> task) throws Exception {
        if (Platform.isFxApplicationThread()) {
            task.call();
            return;
        }
        AtomicReference<Throwable> failure = new AtomicReference<>();
        CountDownLatch completionLatch = new CountDownLatch(1);
        Runnable action =
                () -> {
            try {
                task.call();
            } catch (Throwable throwable) {
                failure.set(throwable);
            } finally {
                completionLatch.countDown();
            }
        };
        boolean submitted = false;
        try {
            Platform.runLater(action);
            submitted = true;
        } catch (IllegalStateException notStarted) {
            // Toolkit ещё не запущен; Platform.startup выполнит action на FX-потоке.
        }
        if (!submitted) {
            Platform.startup(action);
            startedByToolkit = true;
        }
        completionLatch.await();
        Throwable thrown = failure.get();
        if (thrown == null) {
            return;
        }
        if (thrown instanceof Exception exception) {
            throw exception;
        }
        if (thrown instanceof Error error) {
            throw error;
        }
        throw new IllegalStateException(thrown);
    }

    static void shutdownIfStarted() {
        if (startedByToolkit) {
            Platform.exit();
            startedByToolkit = false;
        }
    }
}

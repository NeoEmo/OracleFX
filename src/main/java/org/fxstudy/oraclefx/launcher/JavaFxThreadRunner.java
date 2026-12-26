package org.fxstudy.oraclefx.launcher;

import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import javafx.application.Platform;

/**
 * Реализация {@link FxThreadRunner} через {@link Platform#runLater(Runnable)}.
 */
final class JavaFxThreadRunner implements FxThreadRunner {
    static final JavaFxThreadRunner INSTANCE = new JavaFxThreadRunner();

    private JavaFxThreadRunner() {
    }

    @Override
    public void run(Runnable action) throws Exception {
        Objects.requireNonNull(action, "action");
        if (Platform.isFxApplicationThread()) {
            action.run();
            return;
        }
        FutureTask<Void> task = new FutureTask<>(action, null);
        Platform.runLater(task);
        try {
            task.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw exception;
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof Exception checkedException) {
                throw checkedException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException(cause);
        }
    }
}

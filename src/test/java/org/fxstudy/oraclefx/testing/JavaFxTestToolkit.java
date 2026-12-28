package org.fxstudy.oraclefx.testing;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;

/**
 * Общий запуск JavaFX Toolkit для тестов, которым нужен GraphicsContext/Canvas.
 * Toolkit запускается один раз на тестовый JVM и не перезапускается после exit.
 */
public final class JavaFxTestToolkit {
    private static final long START_TIMEOUT_SECONDS = 5L;
    private static boolean started;

    private JavaFxTestToolkit() {
    }

    public static synchronized boolean startIfAvailable() {
        if (started) {
            return true;
        }
        try {
            CountDownLatch startupLatch = new CountDownLatch(1);
            Platform.startup(startupLatch::countDown);
            if (!startupLatch.await(START_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                return false;
            }
            started = true;
            return true;
        } catch (IllegalStateException alreadyStarted) {
            started = true;
            return true;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return false;
        } catch (RuntimeException | LinkageError unavailable) {
            return false;
        }
    }
}

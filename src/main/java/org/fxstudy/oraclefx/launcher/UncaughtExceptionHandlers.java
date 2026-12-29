package org.fxstudy.oraclefx.launcher;

import org.fxstudy.oraclefx.logic.service.logging.AppLog;

/**
 * Единая установка и обработка необработанных исключений для точек входа
 * {@link Launcher} и {@link TarotApplication}: запись в redacted-лог и
 * stacktrace в stderr.
 */
final class UncaughtExceptionHandlers {
    private UncaughtExceptionHandlers() {
    }

    static void installDefault() {
        Thread.setDefaultUncaughtExceptionHandler(UncaughtExceptionHandlers::handle);
    }

    static void installCurrentThread() {
        Thread.currentThread().setUncaughtExceptionHandler(UncaughtExceptionHandlers::handle);
    }

    static void handle(Thread thread, Throwable error) {
        AppLog.logUncaught(thread, error);
        if (error != null) {
            error.printStackTrace(System.err);
        }
    }
}

package org.fxstudy.oraclefx.launcher;

import javafx.application.Application;
import org.fxstudy.oraclefx.logic.service.logging.AppLog;

public class Launcher {
    public static void main(String[] arguments) {
        AppLog.initialize();
        Thread.setDefaultUncaughtExceptionHandler(Launcher::reportUncaughtException);
        try {
            Application.launch(TarotApplication.class, arguments);
        } catch (RuntimeException | Error error) {
            AppLog.logUncaught(Thread.currentThread(), error);
            throw error;
        }
    }

    private static void reportUncaughtException(Thread thread, Throwable error) {
        AppLog.logUncaught(thread, error);
        if (error != null) {
            error.printStackTrace(System.err);
        }
    }
}

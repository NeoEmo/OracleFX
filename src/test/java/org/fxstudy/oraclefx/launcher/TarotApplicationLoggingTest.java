package org.fxstudy.oraclefx.launcher;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import org.fxstudy.oraclefx.logic.service.logging.AppLog;
import org.fxstudy.oraclefx.logic.service.logging.LoggingService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TarotApplicationLoggingTest {
    @TempDir
    Path tempDir;

    @Test
    void startupFailureIsLoggedRedactedWithStacktrace() throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        LoggingService logger = new LoggingService(logFile, Clock.systemUTC(), message -> {});
        LoggingService previous = AppLog.install(logger);
        PrintStream previousErr = System.err;
        try {
            System.setErr(new PrintStream(OutputStream.nullOutputStream(), true, StandardCharsets.UTF_8));
            TarotApplication.logStartupFailure(
                    StartupStage.CONTENT_CATALOGS,
                    new IllegalStateException("SECRET-STARTUP-FAILURE")
            );
        } finally {
            System.setErr(previousErr);
            AppLog.install(previous);
            logger.close();
        }

        String logContent = Files.readString(logFile, StandardCharsets.UTF_8);
        Assertions.assertTrue(logContent.contains("ERROR [startup] Startup stage CONTENT_CATALOGS failed"));
        Assertions.assertTrue(logContent.contains("java.lang.IllegalStateException"));
        Assertions.assertTrue(logContent.contains("\tat "), "ошибка старта пишется со stacktrace");
        Assertions.assertFalse(
                logContent.contains("SECRET-STARTUP-FAILURE"),
                "сообщение исключения не должно попадать в лог"
        );
    }
}

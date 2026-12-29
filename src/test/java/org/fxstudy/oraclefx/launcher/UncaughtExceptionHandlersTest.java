package org.fxstudy.oraclefx.launcher;

import java.io.ByteArrayOutputStream;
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

class UncaughtExceptionHandlersTest {
    @TempDir
    Path tempDir;

    @Test
    void handleLogsRedactedErrorAndPrintsStacktraceToStderr() throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        LoggingService logger = new LoggingService(logFile, Clock.systemUTC(), message -> {});
        LoggingService previous = AppLog.install(logger);
        PrintStream previousErr = System.err;
        ByteArrayOutputStream capturedErr = new ByteArrayOutputStream();
        try {
            System.setErr(new PrintStream(capturedErr, true, StandardCharsets.UTF_8));
            UncaughtExceptionHandlers.handle(Thread.currentThread(), new IllegalStateException("SECRET-UNCAUGHT-VALUE"));
        } finally {
            System.setErr(previousErr);
            AppLog.install(previous);
            logger.close();
        }

        String logContent = Files.readString(logFile, StandardCharsets.UTF_8);
        Assertions.assertTrue(logContent.contains("ERROR [uncaught] Uncaught exception in thread "));
        Assertions.assertTrue(logContent.contains("java.lang.IllegalStateException"));
        Assertions.assertTrue(logContent.contains("\tat "));
        Assertions.assertFalse(logContent.contains("SECRET-UNCAUGHT-VALUE"));

        String stderr = capturedErr.toString(StandardCharsets.UTF_8);
        Assertions.assertTrue(stderr.contains("java.lang.IllegalStateException"));
        Assertions.assertTrue(stderr.contains("\tat "));
    }
}

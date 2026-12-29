package org.fxstudy.oraclefx.logic.service.logging;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppLogTest {
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-29T15:00:00.123Z"), ZoneOffset.ofHours(3));
    @TempDir
    Path tempDir;

    @Test
    void uninitializedAppLogIsSilentAndDoesNotCrash() {
        LoggingService previous = AppLog.install(null);
        try {
            Assertions.assertNull(AppLog.current());
            Assertions.assertDoesNotThrow(() -> AppLog.info("app", "ignored"));
            Assertions.assertDoesNotThrow(() -> AppLog.warn("app", "ignored", new IllegalStateException("ignored")));
            Assertions.assertDoesNotThrow(() -> AppLog.errorRedacted("app", "ignored", new RuntimeException("ignored")));
            Assertions.assertDoesNotThrow(() -> AppLog.logUncaught(
                    Thread.currentThread(),
                    new RuntimeException("ignored")
            ));
        } finally {
            AppLog.install(previous);
        }
    }

    @Test
    void installDelegatesRecordsAndUncaughtErrors() throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        LoggingService service = new LoggingService(logFile, FIXED_CLOCK, message -> {});
        LoggingService previous = AppLog.install(service);
        try {
            AppLog.info("app", "started");
            AppLog.warn("reading", "slow");
            AppLog.error("startup", "failed", new IllegalStateException("boom"));
            AppLog.logUncaught(Thread.currentThread(), new IllegalArgumentException("SECRET"));
            AppLog.logUncaught(null, new IllegalArgumentException("SECRET-NULL-THREAD"));
            AppLog.logUncaught(Thread.currentThread(), null);

            String content = Files.readString(logFile, StandardCharsets.UTF_8);
            Assertions.assertTrue(content.contains("INFO  [app] started"));
            Assertions.assertTrue(content.contains("WARN  [reading] slow"));
            Assertions.assertTrue(content.contains("ERROR [startup] failed"));
            Assertions.assertTrue(content.contains("ERROR [uncaught] Uncaught exception in thread "));
            Assertions.assertTrue(content.contains("Uncaught exception in thread unknown"));
            Assertions.assertTrue(content.contains("java.lang.IllegalArgumentException"));
            Assertions.assertFalse(content.contains("SECRET"), "необработанные исключения логируются без сообщения");
        } finally {
            AppLog.install(previous);
            service.close();
        }
    }

    @Test
    void initializeUsesSystemPropertyOverrideAndIsIdempotent() throws Exception {
        Path overrideFile = tempDir.resolve("smoke").resolve("oraclefx.log");
        String previousProperty = System.getProperty(LoggingService.FILE_OVERRIDE_PROPERTY);
        LoggingService previous = AppLog.install(null);
        LoggingService current = null;
        try {
            System.setProperty(LoggingService.FILE_OVERRIDE_PROPERTY, overrideFile.toString());
            AppLog.initialize();
            current = AppLog.current();
            Assertions.assertNotNull(current);
            AppLog.initialize();
            Assertions.assertSame(current, AppLog.current(), "повторная инициализация не пересоздаёт сервис");
            AppLog.info("app", "initialized");
            Assertions.assertTrue(Files
                .readAllLines(overrideFile, StandardCharsets.UTF_8)
                .stream()
                .anyMatch(line -> line.endsWith("INFO  [app] initialized"))
            );
        } finally {
            if (current != null) {
                current.close();
            }
            AppLog.install(previous);
            if (previousProperty == null) {
                System.clearProperty(LoggingService.FILE_OVERRIDE_PROPERTY);
            } else {
                System.setProperty(LoggingService.FILE_OVERRIDE_PROPERTY, previousProperty);
            }
        }
    }

    @Test
    void installReturnsPreviousServiceForRestoration() throws Exception {
        LoggingService first = new LoggingService(tempDir.resolve("first.log"), FIXED_CLOCK, message -> {});
        LoggingService second = new LoggingService(tempDir.resolve("second.log"), FIXED_CLOCK, message -> {});
        LoggingService previous = AppLog.install(first);
        try {
            Assertions.assertSame(first, AppLog.install(second));
            Assertions.assertSame(second, AppLog.install(first));
            Assertions.assertSame(first, AppLog.current());
        } finally {
            AppLog.install(previous);
            first.close();
            second.close();
        }
    }
}

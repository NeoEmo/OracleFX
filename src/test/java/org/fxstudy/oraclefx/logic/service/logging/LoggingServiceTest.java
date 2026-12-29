package org.fxstudy.oraclefx.logic.service.logging;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoggingServiceTest {
    private static final Instant FIXED_INSTANT = Instant.parse("2026-12-29T15:00:00.123Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_INSTANT, ZoneOffset.ofHours(3));
    private static final String FIXED_TIMESTAMP = "2026-12-29T18:00:00.123+03:00";
    @TempDir
    Path tempDir;

    @Test
    void infoWritesIsoTimestampLevelComponentAndMessage() throws Exception {
        Path logFile = tempDir.resolve("logs").resolve("oraclefx.log");
        LoggingService service = new LoggingService(logFile, FIXED_CLOCK, message -> {});
        try {
            service.info("app", "Application started");

            List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
            Assertions.assertEquals(List.of(FIXED_TIMESTAMP + " INFO  [app] Application started"), lines);
        } finally {
            service.close();
        }
    }

    @Test
    void warnAndErrorIncludeLevelAndStacktrace() throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        LoggingService service = new LoggingService(logFile, FIXED_CLOCK, message -> {});
        try {
            service.warn("startup", "Stage failed", new IllegalStateException("stage-broken"));
            service.error("startup", "Startup failed", new IllegalArgumentException("root-cause"));

            List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
            Assertions.assertTrue(
                    lines.getFirst().startsWith(FIXED_TIMESTAMP + " WARN  [startup] Stage failed"),
                    "первая строка WARN: " + lines.getFirst()
            );
            Assertions.assertTrue(lines
                .stream()
                .anyMatch(line -> line.contains("IllegalStateException: stage-broken")));
            Assertions.assertTrue(lines
                .stream()
                .anyMatch(line -> line.trim().startsWith("at ")));
            Assertions.assertTrue(lines
                .stream()
                .anyMatch(line -> line.contains("ERROR [startup] Startup failed")));
            Assertions.assertTrue(lines
                .stream()
                .anyMatch(line -> line.contains("IllegalArgumentException: root-cause"))
            );
        } finally {
            service.close();
        }
    }

    @Test
    void warnAndErrorWithoutThrowableStillHaveStacktrace() throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        LoggingService service = new LoggingService(logFile, FIXED_CLOCK, message -> {});
        try {
            service.warn("reading", "Reading was interrupted");
            service.error("reading", "Reading failed");

            List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
            Assertions.assertTrue(lines.getFirst().contains("WARN  [reading] Reading was interrupted"));
            Assertions.assertTrue(
                    lines
                        .stream()
                        .anyMatch(line -> line.trim().startsWith("at ")),
                    "WARN без throwable всё равно даёт stacktrace"
            );
            Assertions.assertTrue(lines
                .stream()
                .anyMatch(line -> line.contains("ERROR [reading] Reading failed")));
            Assertions.assertTrue(lines.stream().filter(line -> line.trim().startsWith("at ")).count() >= 2);
        } finally {
            service.close();
        }
    }

    @Test
    void redactedErrorsHideThrowableMessageButKeepStackTrace() throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        LoggingService service = new LoggingService(logFile, FIXED_CLOCK, message -> {});
        String forbiddenSecret = "FORBIDDEN-QUESTION-TEXT-123";
        try {
            service.errorRedacted(
                    "reading",
                    "Reading failed",
                    new IllegalStateException(forbiddenSecret, new RuntimeException("CAUSE-" + forbiddenSecret))
            );
            service.warnRedacted("history", "History failed", new RuntimeException("HISTORY-" + forbiddenSecret));

            String content = Files.readString(logFile, StandardCharsets.UTF_8);
            Assertions.assertTrue(content.contains("ERROR [reading] Reading failed"));
            Assertions.assertTrue(content.contains("WARN  [history] History failed"));
            Assertions.assertTrue(content.contains("java.lang.IllegalStateException"));
            Assertions.assertTrue(content.contains("Caused by: java.lang.RuntimeException"));
            Assertions.assertTrue(content.contains("at "));
            Assertions.assertFalse(content.contains(forbiddenSecret), "сообщение исключения не должно попадать в лог");
        } finally {
            service.close();
        }
    }

    @Test
    void rotatesAtFiveMegabytesAndKeepsThreeArchives() throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        Files.write(logFile, new byte[(int) LoggingService.MAX_FILE_BYTES]);
        Files.writeString(logFile.resolveSibling("oraclefx.log.1"), "archive-one");
        Files.writeString(logFile.resolveSibling("oraclefx.log.2"), "archive-two");
        Files.writeString(logFile.resolveSibling("oraclefx.log.3"), "archive-three");
        LoggingService service = new LoggingService(logFile, FIXED_CLOCK, message -> {});
        try {
            service.info("app", "after-rotation");

            Assertions.assertEquals("archive-two", Files.readString(logFile.resolveSibling("oraclefx.log.3")));
            Assertions.assertEquals("archive-one", Files.readString(logFile.resolveSibling("oraclefx.log.2")));
            Assertions.assertEquals(LoggingService.MAX_FILE_BYTES, Files.size(logFile.resolveSibling("oraclefx.log.1")));
            Assertions.assertEquals(
                    List.of(FIXED_TIMESTAMP + " INFO  [app] after-rotation"),
                    Files.readAllLines(logFile, StandardCharsets.UTF_8)
            );
        } finally {
            service.close();
        }
    }

    @Test
    void smallLogIsNotRotated() throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        LoggingService service = new LoggingService(logFile, FIXED_CLOCK, message -> {});
        try {
            service.info("app", "first");
            service.info("app", "second");

            Assertions.assertFalse(Files.exists(logFile.resolveSibling("oraclefx.log.1")));
            Assertions.assertEquals(2, Files.readAllLines(logFile, StandardCharsets.UTF_8).size());
        } finally {
            service.close();
        }
    }

    @Test
    void overridePropertySelectsLogFile() throws Exception {
        Path overrideFile = tempDir.resolve("isolated").resolve("smoke.log");
        String previous = System.getProperty(LoggingService.FILE_OVERRIDE_PROPERTY);
        LoggingService service = null;
        try {
            System.setProperty(LoggingService.FILE_OVERRIDE_PROPERTY, overrideFile.toString());
            Assertions.assertEquals(overrideFile, LoggingService.defaultLogFile());
            service = LoggingService.applicationDefaults();
            Assertions.assertEquals(overrideFile, service.logFile());
            service.info("app", "override");
            Assertions.assertTrue(Files.readString(overrideFile).contains("[app] override"));
        } finally {
            if (service != null) {
                service.close();
            }
            if (previous == null) {
                System.clearProperty(LoggingService.FILE_OVERRIDE_PROPERTY);
            } else {
                System.setProperty(LoggingService.FILE_OVERRIDE_PROPERTY, previous);
            }
        }
    }

    @Test
    void defaultLogFileUsesLogsDirectoryUnderApplicationDataDirectory() {
        String previous = System.getProperty(LoggingService.FILE_OVERRIDE_PROPERTY);
        try {
            System.clearProperty(LoggingService.FILE_OVERRIDE_PROPERTY);
            Path defaultFile = LoggingService.defaultLogFile();
            Assertions.assertTrue(defaultFile.endsWith(Path.of("logs", "oraclefx.log")));
        } finally {
            if (previous != null) {
                System.setProperty(LoggingService.FILE_OVERRIDE_PROPERTY, previous);
            }
        }
    }

    @Test
    void unavailableDirectoryDisablesSinkAndReportsOnlyOnce() {
        Path blockedParent = tempDir.resolve("blocked-parent");
        Path logFile = blockedParent.resolve("oraclefx.log");
        List<String> reportedErrors = new ArrayList<>();
        try {
            Files.writeString(blockedParent, "not-a-directory");
        } catch (Exception exception) {
            throw new AssertionError(exception);
        }
        LoggingService service = new LoggingService(logFile, FIXED_CLOCK, reportedErrors::add);
        try {
            Assertions.assertFalse(service.isEnabled());
            Assertions.assertEquals(1, reportedErrors.size(), "ошибка открытия сообщается один раз");
            Assertions.assertTrue(reportedErrors.getFirst().contains("OracleFX logging disabled"));

            Assertions.assertDoesNotThrow(() -> service.info("app", "cannot-write"));
            Assertions.assertDoesNotThrow(() -> service.error("app", "cannot-write", new IllegalStateException("x")));
            Assertions.assertEquals(1, reportedErrors.size(), "повторные записи не спамят stderr");
        } finally {
            service.close();
        }
    }

    @Test
    void pathThatIsDirectoryDisablesSinkWithoutCrashing() throws Exception {
        Path directoryLogFile = tempDir.resolve("is-a-directory");
        Files.createDirectories(directoryLogFile);
        List<String> reportedErrors = new ArrayList<>();
        LoggingService service = new LoggingService(directoryLogFile, FIXED_CLOCK, reportedErrors::add);
        try {
            Assertions.assertFalse(service.isEnabled());
            Assertions.assertEquals(1, reportedErrors.size());
            Assertions.assertDoesNotThrow(() -> service.info("app", "message"));
        } finally {
            service.close();
        }
    }

    @Test
    void concurrentWritesKeepEveryRecordIntact() throws Exception {
        Path logFile = tempDir.resolve("oraclefx.log");
        LoggingService service = new LoggingService(logFile, FIXED_CLOCK, message -> {});
        int threadCount = 4;
        int recordsPerThread = 75;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        try {
            for (int threadIndex = 0; threadIndex < threadCount; threadIndex++) {
                int workerIndex = threadIndex;
                executor.submit(() -> {
                    try {
                        start.await();
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    for (int recordIndex = 0; recordIndex < recordsPerThread; recordIndex++) {
                        service.info("thread-" + workerIndex, "record-" + recordIndex);
                    }
                });
            }
            start.countDown();
            executor.shutdown();
            Assertions.assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
            service.close();
        }

        List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
        Assertions.assertEquals(threadCount * recordsPerThread, lines.size());
        for (String line : lines) {
            Assertions.assertTrue(line.matches(
                    "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}[+-]\\d{2}:\\d{2} INFO  \\[thread-\\d] record-\\d+"
            ));
        }
    }
}

package org.fxstudy.oraclefx.logic.service.content.internal;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.logging.AppLog;
import org.fxstudy.oraclefx.logic.service.logging.LoggingService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class H2YesNoContentRepositoryLoggingTest {
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-29T15:00:00.123Z"), ZoneOffset.ofHours(3));
    @TempDir
    Path tempDir;

    @Test
    void h2FallbackToSeedLogsErrorWithStacktraceAndKeepsWorking() throws Exception {
        Path blockedParent = tempDir.resolve("blocked-content");
        Files.writeString(blockedParent, "file-instead-of-directory");
        Path logFile = tempDir.resolve("oraclefx.log");
        LoggingService logger = new LoggingService(logFile, FIXED_CLOCK, message -> {});
        LoggingService previous = AppLog.install(logger);
        try {
            H2YesNoContentRepository repository = new H2YesNoContentRepository(blockedParent.resolve("content.mv.db"));

            Assertions.assertNotNull(repository.content(InterfaceLanguage.RU));

            String logContent = Files.readString(logFile, StandardCharsets.UTF_8);
            Assertions.assertTrue(logContent.contains("ERROR [content]"));
            Assertions.assertTrue(logContent.contains("at "), "fallback H2 пишется со stacktrace");
            Assertions.assertTrue(logContent.contains("H2"));
            Assertions.assertFalse(
                    logContent.contains("[content]") && logContent.contains("INFO  [content]"),
                    "обычная инициализация H2 не должна писать INFO"
            );
        } finally {
            AppLog.install(previous);
            logger.close();
        }
    }
}

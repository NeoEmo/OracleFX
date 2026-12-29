package org.fxstudy.oraclefx.logic.service.history;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.prediction.VariantIndices;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.logging.AppLog;
import org.fxstudy.oraclefx.logic.service.logging.LoggingService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReadingHistoryLoggingTest {
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-29T15:00:00.123Z"), ZoneOffset.ofHours(3));
    @TempDir
    Path tempDir;

    @Test
    void historyWriteFailureLogsErrorWithStacktraceWithoutQuestionOrPrediction() throws Exception {
        Path blockedParent = tempDir.resolve("blocked-parent");
        Files.writeString(blockedParent, "file-instead-of-directory");
        Path logFile = tempDir.resolve("oraclefx.log");
        LoggingService logger = new LoggingService(logFile, FIXED_CLOCK, message -> {});
        LoggingService previous = AppLog.install(logger);
        try {
            ReadingHistoryService service =
                    new ReadingHistoryService(blockedParent.resolve("history.json"), FIXED_CLOCK);
            ReadingHistoryEntry entry = new ReadingHistoryEntry(
                    Instant.parse("2026-12-29T12:00:00Z"),
                    ReadingKind.QUESTION,
                    Optional.of(ReadingId.DAILY),
                    DeckKind.FULL,
                    SpreadSize.ONE,
                    Optional.of("SECRET-HISTORY-QUESTION"),
                    List.of(1),
                    new VariantIndices(List.of(0)),
                    "SECRET-HISTORY-PREDICTION",
                    InterfaceLanguage.RU
            );

            Assertions.assertDoesNotThrow(() -> service.add(entry));

            String logContent = Files.readString(logFile, StandardCharsets.UTF_8);
            Assertions.assertTrue(logContent.contains("ERROR [history]"));
            Assertions.assertTrue(logContent.contains("at "), "ошибка истории пишется со stacktrace");
            Assertions.assertFalse(logContent.contains("SECRET-HISTORY-QUESTION"));
            Assertions.assertFalse(logContent.contains("SECRET-HISTORY-PREDICTION"));
        } finally {
            AppLog.install(previous);
            logger.close();
        }
    }

    @Test
    void corruptHistoryFileLogsRedactedError() throws Exception {
        Path historyFile = tempDir.resolve("history.json");
        Files.writeString(historyFile, "{ \"entries\": [\"SECRET-CORRUPT-PAYLOAD\"] }", StandardCharsets.UTF_8);
        Path logFile = tempDir.resolve("oraclefx.log");
        LoggingService logger = new LoggingService(logFile, FIXED_CLOCK, message -> {});
        LoggingService previous = AppLog.install(logger);
        try {
            ReadingHistoryService service = new ReadingHistoryService(historyFile, FIXED_CLOCK);

            Assertions.assertTrue(service.entries().isEmpty());
            String logContent = Files.readString(logFile, StandardCharsets.UTF_8);
            Assertions.assertTrue(logContent.contains("ERROR [history]"));
            Assertions.assertFalse(logContent.contains("SECRET-CORRUPT-PAYLOAD"));
        } finally {
            AppLog.install(previous);
            logger.close();
        }
    }
}

package org.fxstudy.oraclefx.utils.fullsmoke;

import java.nio.file.Files;
import java.nio.file.Path;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.logging.AppLog;
import org.fxstudy.oraclefx.logic.service.logging.LoggingService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FullSmokeContextTest {
    @Test
    void contextIsolatesAllFilesPreferencesAndLogAndRestoresProperties(@TempDir Path tempDir) throws Exception {
        String previousHistory = System.getProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY);
        String previousContent = System.getProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY);
        String previousLog = System.getProperty(LoggingService.FILE_OVERRIDE_PROPERTY);
        LoggingService previousService = AppLog.current();
        Path sentinelHistory = tempDir.resolve("real-history.json");
        Path sentinelContent = tempDir.resolve("real-content.mv.db");
        Path sentinelLog = tempDir.resolve("real-log.log");
        System.setProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, sentinelHistory.toString());
        System.setProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY, sentinelContent.toString());
        System.setProperty(LoggingService.FILE_OVERRIDE_PROPERTY, sentinelLog.toString());
        AppLog.install(null);
        FullSmokeContext context = null;
        Path outputDirectory = tempDir.resolve("full-smoke");
        try {
            context = FullSmokeContext.open(outputDirectory);

            Assertions.assertEquals(outputDirectory.resolve("oraclefx.log"), context.logFile());
            Assertions.assertEquals(outputDirectory, context.outputDirectory());
            Path dataDirectory = context.dataDirectory();
            Assertions.assertEquals(outputDirectory, dataDirectory.getParent());
            Assertions.assertTrue(dataDirectory.getFileName().toString().startsWith("data-"));
            Assertions.assertEquals(dataDirectory.resolve("history.json"), context.historyFile());
            Assertions.assertEquals(dataDirectory.resolve("content.mv.db"), context.contentFile());
            Assertions.assertEquals(outputDirectory, context.exportDirectory().getParent().getParent());

            Assertions.assertEquals(
                    context.historyFile().toString(),
                    System.getProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY)
            );
            Assertions.assertEquals(
                    context.contentFile().toString(),
                    System.getProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY)
            );
            Assertions.assertEquals(
                    context.logFile().toString(),
                    System.getProperty(LoggingService.FILE_OVERRIDE_PROPERTY)
            );
            Assertions.assertNotEquals(
                    sentinelHistory.toString(),
                    System.getProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY)
            );
            Assertions.assertNotEquals(
                    sentinelContent.toString(),
                    System.getProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY)
            );
            Assertions.assertNotEquals(
                    sentinelLog.toString(),
                    System.getProperty(LoggingService.FILE_OVERRIDE_PROPERTY)
            );
            Assertions.assertTrue(
                    context.isolatedPreferencesNodeName().startsWith("oraclefx-full-smoke-"),
                    context.isolatedPreferencesNodeName()
            );
            Assertions.assertNotNull(AppLog.current());
            Assertions.assertEquals(context.logFile(), AppLog.current().logFile());

            AppLog.info("app", "context test message");
            Assertions.assertTrue(Files.isRegularFile(context.logFile()));
            Assertions.assertTrue(Files.readString(context.logFile()).contains("context test message"));

            context.close();

            Assertions.assertEquals(
                    sentinelHistory.toString(),
                    System.getProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY)
            );
            Assertions.assertEquals(
                    sentinelContent.toString(),
                    System.getProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY)
            );
            Assertions.assertEquals(sentinelLog.toString(), System.getProperty(LoggingService.FILE_OVERRIDE_PROPERTY));
            Assertions.assertNull(AppLog.current());
            Assertions.assertFalse(Files.exists(dataDirectory), "Изолированный каталог данных удалён");
            Assertions.assertTrue(Files.isRegularFile(context.logFile()), "Лог прогона остаётся на диске");
        } finally {
            if (context != null) {
                context.restoreLogging();
                context.restoreDataFileProperties();
                context.cleanupIsolatedData();
                try {
                    context.removeIsolatedPreferences();
                } catch (Exception ignored) {
                    // Узел Preferences мог быть уже удалён.
                }
            }
            restoreProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, previousHistory);
            restoreProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY, previousContent);
            restoreProperty(LoggingService.FILE_OVERRIDE_PROPERTY, previousLog);
            AppLog.install(previousService);
        }
    }

    private static void restoreProperty(String key, String previous) {
        if (previous == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, previous);
        }
    }
}

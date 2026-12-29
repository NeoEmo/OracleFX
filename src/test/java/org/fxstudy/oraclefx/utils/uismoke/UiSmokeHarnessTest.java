package org.fxstudy.oraclefx.utils.uismoke;

import java.nio.file.Files;
import java.nio.file.Path;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UiSmokeHarnessTest {
    @Test
    void assertHelpersPassAndReportMismatch() {
        UiSmokeAssert.assertEquals(42, 42, "совпадающие значения");
        UiSmokeAssert.assertNonBlank("текст", "непустой текст");

        IllegalStateException mismatch =
                Assertions.assertThrows(IllegalStateException.class, () -> UiSmokeAssert.assertEquals(1, 2, "проверка"));
        Assertions.assertTrue(mismatch.getMessage().contains("проверка: ожидалось 1, получено 2"));
        Assertions.assertThrows(IllegalStateException.class, () -> UiSmokeAssert.assertNonBlank("   ", "пустой текст"));
    }

    @Test
    void contextIsolatesHistoryAndRestoresProperty(@TempDir Path tempDir) throws Exception {
        String previous = System.getProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY);
        String sentinel = "before-ui-smoke-test";
        System.setProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, sentinel);
        UiSmokeContext context = null;
        try {
            Path outputDirectory = tempDir.resolve("frames");
            context = UiSmokeContext.open(outputDirectory);
            Assertions.assertEquals(outputDirectory, context.outputDirectory());

            String isolatedHistory = System.getProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY);
            Assertions.assertNotNull(isolatedHistory);
            Assertions.assertNotEquals(sentinel, isolatedHistory);
            Path isolatedHistoryFile = Path.of(isolatedHistory);
            Assertions.assertTrue(Files.isDirectory(isolatedHistoryFile.getParent()));
            Assertions.assertTrue(isolatedHistoryFile.getParent().getFileName().toString().startsWith("history-"));

            context.restoreHistoryFileProperty();
            Assertions.assertEquals(sentinel, System.getProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY));
            context.deleteIsolatedHistoryDirectory();
            Assertions.assertFalse(Files.exists(isolatedHistoryFile.getParent()));
            context.removeIsolatedPreferences();
        } finally {
            if (context != null) {
                context.restoreHistoryFileProperty();
                context.deleteIsolatedHistoryDirectory();
            }
            if (previous == null) {
                System.clearProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY);
            } else {
                System.setProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, previous);
            }
        }
    }

    @Test
    void contextIsolatesContentRepositoryFile(@TempDir Path tempDir) throws Exception {
        String previous = System.getProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY);
        Path sentinel = tempDir.resolve("real-content.mv.db");
        System.setProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY, sentinel.toString());
        UiSmokeContext context = null;
        try {
            context = UiSmokeContext.open(tempDir.resolve("frames"));
            YesNoContentRepository repository = context.contentRepository();
            Assertions.assertNotNull(repository);
            Assertions.assertFalse(Files.exists(context.contentFile()));

            repository.content(InterfaceLanguage.RU);

            Assertions.assertTrue(Files.isRegularFile(context.contentFile()));
            Assertions.assertFalse(Files.exists(sentinel), "изолированный контент не пишет в реальную БД");
        } finally {
            if (context != null) {
                context.restoreLogging();
                context.restoreContentFileProperty();
                context.deleteIsolatedHistoryDirectory();
                context.removeIsolatedPreferences();
            }
            if (previous == null) {
                System.clearProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY);
            } else {
                System.setProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY, previous);
            }
        }
    }
}

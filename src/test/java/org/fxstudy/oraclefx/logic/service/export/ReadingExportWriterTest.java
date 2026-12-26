package org.fxstudy.oraclefx.logic.service.export;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReadingExportWriterTest {
    private static final Instant FIXED_TIMESTAMP = Instant.parse("2026-12-26T10:15:30Z");
    private final ReadingExportWriter writer = new ReadingExportWriter();
    @TempDir
    Path tempDir;

    @Test
    void writesUtf8TextIntoNewFileAndLeavesNoTemporaryFiles() throws IOException {
        Path target = tempDir.resolve("oraclefx-reading.txt");
        String text = "OracleFX — 26.12.2026 10:15\nВопрос: Будет ли успех?\nПредсказание:\n✨ ответ ✨";

        writer.write(target, text);

        Assertions.assertEquals(text, Files.readString(target, StandardCharsets.UTF_8));
        Assertions.assertArrayEquals(text.getBytes(StandardCharsets.UTF_8), Files.readAllBytes(target));
        try (var files = Files.list(tempDir)) {
            List<Path> remaining = files.toList();
            Assertions.assertEquals(List.of(target), remaining);
        }
    }

    @Test
    void replacesExistingFileAndCreatesParentDirectories() throws IOException {
        Path target = tempDir.resolve("nested").resolve("dir").resolve("reading.txt");
        Files.createDirectories(target.getParent());
        Files.writeString(target, "старый текст", StandardCharsets.UTF_8);

        writer.write(target, "новый текст");

        Assertions.assertEquals("новый текст", Files.readString(target, StandardCharsets.UTF_8));
        try (var files = Files.list(target.getParent())) {
            Assertions.assertEquals(List.of(target), files.toList());
        }
    }

    @Test
    void failsWithIOExceptionWhenTargetParentIsRegularFile() throws IOException {
        Path blocker = tempDir.resolve("blocker");
        Files.writeString(blocker, "not a directory", StandardCharsets.UTF_8);
        Path target = blocker.resolve("reading.txt");

        Assertions.assertThrows(IOException.class, () -> writer.write(target, "текст"));
        Assertions.assertEquals("not a directory", Files.readString(blocker, StandardCharsets.UTF_8));
    }

    @Test
    void defaultFileNameUsesDateInProvidedZone() {
        Assertions.assertEquals(
                "oraclefx-reading-2026-12-26-1015.txt",
                ReadingExportWriter.defaultFileName(FIXED_TIMESTAMP, ZoneOffset.UTC)
        );
        Assertions.assertEquals(
                "oraclefx-reading-2026-12-26-1315.txt",
                ReadingExportWriter.defaultFileName(FIXED_TIMESTAMP, ZoneId.of("UTC+03:00"))
        );
    }
}

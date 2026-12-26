package org.fxstudy.oraclefx.logic.service.export;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

/**
 * Безопасная запись текста гадания в файл UTF-8: временный файл в целевой
 * папке и атомарное перемещение с заменой (с fallback без атомарности).
 */
public final class ReadingExportWriter {
    public static final String DEFAULT_FILE_PREFIX = "oraclefx-reading-";
    public static final String DEFAULT_FILE_EXTENSION = ".txt";
    private static final String TEMP_FILE_PREFIX = "oraclefx-reading-";
    private static final String TEMP_FILE_SUFFIX = ".tmp";
    private static final DateTimeFormatter FILE_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm", Locale.ROOT);

    /**
     * Имя файла по умолчанию вида {@code oraclefx-reading-<дата>.txt}.
     */
    public static String defaultFileName(Instant timestamp, ZoneId zone) {
        Objects.requireNonNull(timestamp, "timestamp");
        Objects.requireNonNull(zone, "zone");
        return DEFAULT_FILE_PREFIX + FILE_DATE_FORMAT.format(timestamp.atZone(zone)) + DEFAULT_FILE_EXTENSION;
    }

    /**
     * Записывает текст в UTF-8. Родительские папки создаются при необходимости,
     * существующий файл заменяется только после успешной записи временного.
     */
    public void write(Path target, String text) throws IOException {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(text, "text");
        Path absoluteTarget = target.toAbsolutePath();
        Path parent = absoluteTarget.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path tempDirectory = parent != null ? parent : Path.of(".").toAbsolutePath();
        Path tempFile = Files.createTempFile(tempDirectory, TEMP_FILE_PREFIX, TEMP_FILE_SUFFIX);
        try {
            Files.writeString(tempFile, text, StandardCharsets.UTF_8);
            try {
                Files.move(
                        tempFile,
                        absoluteTarget,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(tempFile, absoluteTarget, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}

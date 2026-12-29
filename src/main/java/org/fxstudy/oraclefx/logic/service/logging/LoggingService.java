package org.fxstudy.oraclefx.logic.service.logging;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import org.fxstudy.oraclefx.logic.service.storage.ApplicationDataDirectory;

/**
 * Локальный потокобезопасный файловый лог приложения без внешних
 * зависимостей: UTF-8, строки
 * {@code ISO-8601 timestamp LEVEL [component] message}, stacktrace для
 * WARN/ERROR, ротация {@value #MAX_FILE_BYTES} байт × {@value #MAX_ARCHIVES}
 * архива. При недоступности файла или ошибке записи сервис один раз сообщает
 * об ошибке в переданный канал (по умолчанию stderr) и отключает файловый
 * sink, не прерывая работу приложения.
 */
public final class LoggingService implements AutoCloseable {
    public static final String FILE_OVERRIDE_PROPERTY = "oraclefx.log.file";
    public static final String LOG_FILE_NAME = "logs/oraclefx.log";
    public static final long MAX_FILE_BYTES = 5L * 1024L * 1024L;
    public static final int MAX_ARCHIVES = 3;
    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSxxx", Locale.ROOT);
    private final Path logFile;
    private final Clock clock;
    private final Consumer<String> errorReporter;
    private final Object lock = new Object();
    private BufferedWriter writer;
    private long currentSizeBytes;
    private boolean enabled;
    private boolean failureReported;

    public LoggingService(Path logFile, Clock clock) {
        this(logFile, clock, System.err::println);
    }

    public LoggingService(Path logFile, Clock clock, Consumer<String> errorReporter) {
        this.logFile = Objects.requireNonNull(logFile, "logFile");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.errorReporter = Objects.requireNonNull(errorReporter, "errorReporter");
        synchronized (lock) {
            openSink();
        }
    }

    public static Path defaultLogFile() {
        return ApplicationDataDirectory.resolveFile(FILE_OVERRIDE_PROPERTY, LOG_FILE_NAME);
    }

    public static LoggingService applicationDefaults() {
        return new LoggingService(defaultLogFile(), Clock.systemDefaultZone());
    }

    public Path logFile() {
        return logFile;
    }

    public boolean isEnabled() {
        synchronized (lock) {
            return enabled;
        }
    }

    public void info(String component, String message) {
        writeRecord(LogLevel.INFO, component, message);
    }

    public void warn(String component, String message) {
        writeRecord(LogLevel.WARN, component, message);
    }

    public void warn(String component, String message, Throwable error) {
        writeRecord(LogLevel.WARN, component, message, error);
    }

    public void warnRedacted(String component, String message, Throwable error) {
        writeRedactedRecord(LogLevel.WARN, component, message, error);
    }

    public void error(String component, String message) {
        writeRecord(LogLevel.ERROR, component, message);
    }

    public void error(String component, String message, Throwable error) {
        writeRecord(LogLevel.ERROR, component, message, error);
    }

    public void errorRedacted(String component, String message, Throwable error) {
        writeRedactedRecord(LogLevel.ERROR, component, message, error);
    }

    @Override
    public void close() {
        synchronized (lock) {
            enabled = false;
            closeWriterQuietly();
        }
    }

    private void writeRecord(LogLevel level, String component, String message) {
        writeRecord(level, component, message, null, LoggingService::renderFullStacktrace);
    }

    private void writeRecord(LogLevel level, String component, String message, Throwable error) {
        Objects.requireNonNull(error, "error");
        writeRecord(level, component, message, error, LoggingService::renderFullStacktrace);
    }

    private void writeRedactedRecord(LogLevel level, String component, String message, Throwable error) {
        Objects.requireNonNull(error, "error");
        writeRecord(level, component, message, error, LoggingService::renderRedactedStacktrace);
    }

    private void writeRecord(
            LogLevel level,
            String component,
            String message,
            Throwable error,
            Function<Throwable, String> stacktraceRenderer
    ) {
        Objects.requireNonNull(component, "component");
        Objects.requireNonNull(message, "message");
        String record = formatRecord(level, component, message, error, stacktraceRenderer);
        byte[] recordBytes = record.getBytes(StandardCharsets.UTF_8);
        synchronized (lock) {
            if (!enabled) {
                return;
            }
            try {
                if (currentSizeBytes > 0L && currentSizeBytes + recordBytes.length > MAX_FILE_BYTES) {
                    rotate();
                }
                writer.write(record);
                writer.flush();
                currentSizeBytes += recordBytes.length;
            } catch (IOException | RuntimeException exception) {
                disableSink("write failed", exception);
            }
        }
    }

    private String formatRecord(
            LogLevel level,
            String component,
            String message,
            Throwable error,
            Function<Throwable, String> stacktraceRenderer
    ) {
        String timestamp = OffsetDateTime.now(clock).format(TIMESTAMP_FORMATTER);
        StringBuilder record = new StringBuilder();
        record
            .append(timestamp)
            .append(' ')
            .append(level.paddedName())
            .append(" [")
            .append(component)
            .append("] ")
            .append(message)
            .append('\n');
        if (level.includesStacktrace()) {
            Throwable traceSource = error != null ? error : new Throwable(message);
            String trace = stacktraceRenderer.apply(traceSource);
            record.append(trace);
            if (!trace.endsWith("\n")) {
                record.append('\n');
            }
        }
        return record.toString();
    }

    private static String renderFullStacktrace(Throwable error) {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        error.printStackTrace(printWriter);
        printWriter.flush();
        return normalizeLineEndings(stringWriter.toString());
    }

    private static String renderRedactedStacktrace(Throwable error) {
        StringBuilder trace = new StringBuilder();
        Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Throwable current = error;
        String prefix = "";
        while (current != null && visited.add(current)) {
            trace.append(prefix).append(current.getClass().getName()).append('\n');
            for (StackTraceElement frame : current.getStackTrace()) {
                trace.append("\tat ").append(frame).append('\n');
            }
            Throwable cause = current.getCause();
            prefix = "Caused by: ";
            current = cause;
        }
        return trace.toString();
    }

    private static String normalizeLineEndings(String text) {
        return text.replace("\r\n", "\n").replace('\r', '\n');
    }

    private void openSink() {
        try {
            Path parent = logFile.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            writer = Files.newBufferedWriter(
                    logFile,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
            currentSizeBytes = Files.size(logFile);
            enabled = true;
        } catch (IOException | RuntimeException exception) {
            disableSink("cannot open log file " + logFile, exception);
        }
    }

    private void rotate() throws IOException {
        closeWriterQuietly();
        String fileName = logFile.getFileName() == null ? "oraclefx.log" : logFile.getFileName().toString();
        Path oldestArchive = logFile.resolveSibling(fileName + "." + MAX_ARCHIVES);
        Files.deleteIfExists(oldestArchive);
        for (int archiveIndex = MAX_ARCHIVES - 1; archiveIndex >= 1; archiveIndex--) {
            Path source = logFile.resolveSibling(fileName + "." + archiveIndex);
            Path target = logFile.resolveSibling(fileName + "." + (archiveIndex + 1));
            if (Files.exists(source)) {
                Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        if (Files.exists(logFile)) {
            Files.move(logFile, logFile.resolveSibling(fileName + ".1"), StandardCopyOption.REPLACE_EXISTING);
        }
        writer = Files.newBufferedWriter(
                logFile,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
        currentSizeBytes = 0L;
    }

    private void disableSink(String reason, Exception exception) {
        closeWriterQuietly();
        enabled = false;
        if (failureReported) {
            return;
        }
        failureReported = true;
        String errorText = "OracleFX logging disabled: "
                + reason
                + " ("
                + exception.getClass().getSimpleName()
                + (exception.getMessage() == null ? "" : ": " + exception.getMessage())
                + ")";
        try {
            errorReporter.accept(errorText);
        } catch (RuntimeException ignored) {
            // Ошибка канала сообщения о сбое логирования не должна ронять приложение.
        }
    }

    private void closeWriterQuietly() {
        if (writer == null) {
            return;
        }
        try {
            writer.close();
        } catch (IOException ignored) {
            // Закрытие файла при сбое/ротации не должно прерывать приложение.
        } finally {
            writer = null;
        }
    }
}

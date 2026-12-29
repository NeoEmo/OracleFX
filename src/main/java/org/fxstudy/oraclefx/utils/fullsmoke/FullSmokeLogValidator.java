package org.fxstudy.oraclefx.utils.fullsmoke;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Проверяет лог полного сквозного прогона приложения: файл создан и не пуст,
 * все записи — реальные INFO-строки production-логирования без WARN/ERROR и
 * stacktrace, присутствуют старт приложения, изменения настроек и завершение,
 * а приватные и пользовательские данные не попали в лог.
 */
public final class FullSmokeLogValidator {
    private static final Pattern INFO_RECORD_PATTERN =
            Pattern.compile("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}[+-]\\d{2}:\\d{2} INFO  \\[[a-z]+] .+$");
    private static final Pattern WARN_OR_ERROR_PATTERN = Pattern.compile("^\\S+ (WARN |ERROR) \\[[a-z]+] .*$");
    private static final Pattern START_RECORD_PATTERN = Pattern.compile(
            "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}[+-]\\d{2}:\\d{2} INFO  \\[app] "
            + "Starting OracleFX version=[^,]+, language=[a-z]{2}, os=[^,]+, java=.+$"
    );
    private static final List<String> REQUIRED_EVENTS = List.of(
            "[settings] sound.musicTheme=FORTUNE_TELLERS_CHAMBER",
            "[settings] sound.musicVolumePercent=",
            "[settings] sound.sfxVolumePercent=",
            "[settings] sound.muted=",
            "[settings] sound.oracleSpeechEnabled=",
            "[settings] graphics.particlesEnabled=",
            "[settings] graphics.cardAnimationsEnabled=",
            "[settings] graphics.oracleAnimationsEnabled=",
            "[settings] graphics.magicButtonFloatEnabled=",
            "[settings] graphics.smoothScrollEnabled=",
            "[settings] graphics.interactiveObjectsEnabled=",
            "[settings] graphics.backgroundEventsEnabled=",
            "[settings] graphics.oracleVariant=DETAILED",
            "[settings] graphics.windowMode=WINDOW_1280x720",
            "[settings] graphics.magicButtonsVisible=",
            "[settings] graphics.magicButtonsSizePercent=",
            "[settings] key.bindings=",
            "[settings] language=en",
            "[settings] language=ru",
            "[settings] application.typingFrameMillis=",
            "[settings] application.readingButtonBinding[3]=yes_no/MAJOR_ARCANA",
            "[settings] application.userName changed",
            "[settings] application.activeDeck=MAJOR_ARCANA",
            "[app] Application finished"
    );

    private FullSmokeLogValidator() {
    }

    public static void validate(Path logFile, List<FullSmokeForbiddenFragment> forbiddenFragments) {
        validate(logFile, forbiddenFragments, REQUIRED_EVENTS);
    }

    static void validate(Path logFile, List<FullSmokeForbiddenFragment> forbiddenFragments, List<String> requiredEvents) {
        if (logFile == null) {
            throw new IllegalStateException("Лог полного прогона не задан");
        }
        if (!Files.isRegularFile(logFile)) {
            throw new IllegalStateException("Лог полного прогона не найден: " + logFile.toAbsolutePath());
        }
        String logText;
        try {
            logText = Files.readString(logFile, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Не удалось прочитать лог полного прогона: " + logFile.toAbsolutePath(),
                    exception
            );
        }
        if (logText.isBlank()) {
            throw new IllegalStateException("Лог полного прогона пуст: " + logFile.toAbsolutePath());
        }

        List<String> lines =
                logText
            .lines()
            .map(line -> line.endsWith("\r") ? line.substring(0, line.length() - 1) : line)
            .toList();
        List<String> warnOrErrorLines = new ArrayList<>();
        List<String> unexpectedLines = new ArrayList<>();
        for (String line : lines) {
            if (WARN_OR_ERROR_PATTERN.matcher(line).matches()) {
                warnOrErrorLines.add(line);
            } else if (!INFO_RECORD_PATTERN.matcher(line).matches()) {
                unexpectedLines.add(line);
            }
        }
        if (!warnOrErrorLines.isEmpty() || !unexpectedLines.isEmpty()) {
            StringBuilder message =
                    new StringBuilder("Лог полного прогона содержит WARN/ERROR или неожиданные строки/stacktrace:");
            appendLines(message, "WARN/ERROR", warnOrErrorLines);
            appendLines(message, "неожиданные строки", unexpectedLines);
            throw new IllegalStateException(message.toString());
        }

        List<String> missingEvents = new ArrayList<>();
        if (lines
            .stream()
            .noneMatch(line -> START_RECORD_PATTERN.matcher(line).matches())) {
            missingEvents.add("старт приложения (version/language/os/java)");
        }
        for (String requiredEvent : requiredEvents) {
            if (!logText.contains(requiredEvent)) {
                missingEvents.add(requiredEvent);
            }
        }
        if (!missingEvents.isEmpty()) {
            StringBuilder message = new StringBuilder("В логе отсутствуют ожидаемые INFO-события:");
            for (String missingEvent : missingEvents) {
                message.append("\n - ").append(missingEvent);
            }
            throw new IllegalStateException(message.toString());
        }

        List<String> forbiddenLabels = new ArrayList<>();
        for (FullSmokeForbiddenFragment forbidden : forbiddenFragments) {
            if (forbidden.value().isBlank()) {
                continue;
            }
            if (logText.contains(forbidden.value()) && !forbiddenLabels.contains(forbidden.label())) {
                forbiddenLabels.add(forbidden.label());
            }
        }
        if (!forbiddenLabels.isEmpty()) {
            throw new IllegalStateException(
                    "Лог полного прогона содержит запрещённые данные (значения скрыты): " + String.join(
                            ", ",
                            forbiddenLabels
                    )
            );
        }
    }

    private static void appendLines(StringBuilder message, String heading, List<String> lines) {
        if (lines.isEmpty()) {
            return;
        }
        message.append("\n").append(heading).append(":").append(lines.size());
        for (String line : lines) {
            message.append("\n - ").append(line);
        }
    }
}

package org.fxstudy.oraclefx.utils.fullsmoke;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.logging.AppLog;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;
import org.fxstudy.oraclefx.logic.service.settings.WindowMode;

/**
 * Проверяет лог полного сквозного прогона приложения: файл создан и не пуст,
 * все записи — реальные INFO-строки production-логирования без WARN/ERROR и
 * stacktrace, присутствуют старт приложения, изменения настроек и завершение,
 * а приватные и пользовательские данные не попали в лог. Ожидаемые события
 * задаются грамматикой production-сообщений и значениями перечислений, а не
 * конкретными значениями сценария.
 */
public final class FullSmokeLogValidator {
    private static final String TIMESTAMP_PATTERN =
            "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}[+-]\\d{2}:\\d{2}";
    private static final String KNOWN_COMPONENTS = String.join(
            "|",
            Arrays
                .stream(
                        new String[] {
                        AppLog.COMPONENT_APP,
                        AppLog.COMPONENT_STARTUP,
                        AppLog.COMPONENT_SETTINGS,
                        AppLog.COMPONENT_READING,
                        AppLog.COMPONENT_HISTORY,
                        AppLog.COMPONENT_EXPORT,
                        AppLog.COMPONENT_CONTENT,
                        AppLog.COMPONENT_UNCAUGHT,
                        }
                )
                .map(Pattern::quote)
                .toList()
    );
    private static final Pattern INFO_RECORD_PATTERN =
            Pattern.compile("^" + TIMESTAMP_PATTERN + " INFO  \\[(?:" + KNOWN_COMPONENTS + ")] .+$");
    private static final Pattern WARN_OR_ERROR_PATTERN =
            Pattern.compile("^\\S+ (?:WARN |ERROR) \\[(?:" + KNOWN_COMPONENTS + ")] .*$");
    private static final Pattern START_RECORD_PATTERN = infoMessagePattern(
            AppLog.COMPONENT_APP,
            "Starting OracleFX version=[^,]+, language=(?:" + languageCodes() + "), os=[^,]+, java=.+"
    );
    private static final Pattern FINISH_RECORD_PATTERN =
            infoMessagePattern(AppLog.COMPONENT_APP, Pattern.quote("Application finished"));
    private static final List<String> REQUIRED_SETTINGS_MESSAGE_PATTERNS = List.of(
            "sound\\.musicTheme=(?:" + enumNames(MusicTheme.values()) + ")",
            "sound\\.musicVolumePercent=\\d{1,3}",
            "sound\\.sfxVolumePercent=\\d{1,3}",
            "sound\\.muted=(?:true|false)",
            "sound\\.oracleSpeechEnabled=(?:true|false)",
            "graphics\\.particlesEnabled=(?:true|false)",
            "graphics\\.magicButtonsVisible=(?:true|false)",
            "graphics\\.magicButtonsSizePercent=\\d{1,3}",
            "graphics\\.cardAnimationsEnabled=(?:true|false)",
            "graphics\\.smoothScrollEnabled=(?:true|false)",
            "graphics\\.oracleAnimationsEnabled=(?:true|false)",
            "graphics\\.magicButtonFloatEnabled=(?:true|false)",
            "graphics\\.oracleVariant=(?:" + enumNames(OracleVariant.values()) + ")",
            "graphics\\.windowMode=(?:" + enumNames(WindowMode.values()) + ")",
            "graphics\\.interactiveObjectsEnabled=(?:true|false)",
            "graphics\\.backgroundEventsEnabled=(?:true|false)",
            "key\\.bindings=(?:[A-Z0-9_]+=(?:[A-Z0-9_]+|UNASSIGNED))(?:,[A-Z0-9_]+=(?:[A-Z0-9_]+|UNASSIGNED))*",
            "language=(?:" + languageCodes() + ")",
            "application\\.typingFrameMillis=\\d+",
            "application\\.readingButtonBinding\\[[0-9]]=(?:" + readingIdCodes() + ")/(?:" + enumNames(DeckKind.values()
            ) + ")",
            Pattern.quote("application.userName changed"),
            "application\\.activeDeck=(?:" + enumNames(DeckKind.values()) + ")"
    );

    private FullSmokeLogValidator() {
    }

    public static void validate(Path logFile, List<FullSmokeForbiddenFragment> forbiddenFragments) {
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
        for (String settingMessagePattern : REQUIRED_SETTINGS_MESSAGE_PATTERNS) {
            Pattern requiredRecord = infoMessagePattern(AppLog.COMPONENT_SETTINGS, settingMessagePattern);
            if (lines
                .stream()
                .noneMatch(line -> requiredRecord.matcher(line).matches())) {
                missingEvents.add("[settings] " + settingMessagePattern);
            }
        }
        if (lines
            .stream()
            .noneMatch(line -> FINISH_RECORD_PATTERN.matcher(line).matches())) {
            missingEvents.add("[app] Application finished");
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

    private static Pattern infoMessagePattern(String component, String messageRegex) {
        return Pattern.compile(
                "^" + TIMESTAMP_PATTERN + " INFO  \\[" + Pattern.quote(component) + "] " + messageRegex + "$"
        );
    }

    private static String enumNames(Enum<?>[] values) {
        return Arrays.stream(values).map(Enum::name).map(Pattern::quote).collect(Collectors.joining("|"));
    }

    private static String languageCodes() {
        return Arrays
            .stream(InterfaceLanguage.values())
            .map(InterfaceLanguage::code)
            .map(Pattern::quote)
            .collect(Collectors.joining("|"));
    }

    private static String readingIdCodes() {
        return Arrays
            .stream(ReadingId.values())
            .map(ReadingId::code)
            .map(Pattern::quote)
            .collect(Collectors.joining("|"));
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

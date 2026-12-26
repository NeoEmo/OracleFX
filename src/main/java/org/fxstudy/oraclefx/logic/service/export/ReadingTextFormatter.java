package org.fxstudy.oraclefx.logic.service.export;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;

/**
 * Чистый форматтер текста завершённого гадания для копирования и экспорта в .txt:
 * заголовок с датой, необязательная строка вопроса, строка карт и блок предсказания.
 */
public final class ReadingTextFormatter {
    public static final String APP_TITLE = "OracleFX";
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.ROOT);
    private static final String LINE_SEPARATOR = "\n";
    private static final String CARDS_JOIN_SEPARATOR = ", ";
    private static final String LINE_BREAKS_REGEX = "\\R+";
    private final ZoneId zone;

    public ReadingTextFormatter() {
        this(ZoneId.systemDefault());
    }

    public ReadingTextFormatter(ZoneId zone) {
        this.zone = Objects.requireNonNull(zone, "zone");
    }

    public ZoneId zone() {
        return zone;
    }

    public String format(Reading reading, Optional<String> question, Instant timestamp, Messages messages) {
        Objects.requireNonNull(reading, "reading");
        Objects.requireNonNull(question, "question");
        Objects.requireNonNull(timestamp, "timestamp");
        Objects.requireNonNull(messages, "messages");
        List<String> lines = new ArrayList<>();
        lines.add(APP_TITLE + " — " + TIMESTAMP_FORMAT.format(timestamp.atZone(zone)));
        question
            .map(String::strip)
            .filter(text -> !text.isEmpty())
            .ifPresent(text -> lines.add(messages.exportQuestionLabel() + ": " + text));
        lines.add(messages.exportCardsLabel() + ": " + formatCards(reading.cardsText()));
        lines.add(messages.exportPredictionLabel() + ":");
        lines.add(reading.prediction());
        return String.join(LINE_SEPARATOR, lines);
    }

    private static String formatCards(String cardsText) {
        String normalized = cardsText.strip();
        if (normalized.isEmpty()) {
            return normalized;
        }
        String[] parts = normalized.split(LINE_BREAKS_REGEX);
        return Arrays
            .stream(parts)
            .map(String::strip)
            .filter(part -> !part.isEmpty())
            .collect(Collectors.joining(CARDS_JOIN_SEPARATOR));
    }
}

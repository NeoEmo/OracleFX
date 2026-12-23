package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.Objects;

/**
 * Вопрос пользователя, подготовленный к гаданию: обрезан по краям и ограничен по длине.
 */
public record QuestionText(String text) {
    public static final int MAX_LENGTH = 200;

    public QuestionText {
        Objects.requireNonNull(text, "text");
        text = normalize(text);
    }

    /**
     * Нормализует введённый текст: убирает пробелы по краям и ограничивает длину.
     * Пустой, пробельный или отсутствующий ввод превращается в пустой вопрос.
     */
    public static QuestionText fromInput(String rawInput) {
        return new QuestionText(rawInput == null ? "" : rawInput);
    }

    public boolean isEmpty() {
        return text.isEmpty();
    }

    private static String normalize(String rawText) {
        String normalizedText = rawText.strip();
        if (normalizedText.length() > MAX_LENGTH) {
            normalizedText = normalizedText.substring(0, MAX_LENGTH).strip();
        }
        return normalizedText;
    }
}

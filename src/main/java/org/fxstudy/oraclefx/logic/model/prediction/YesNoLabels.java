package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.Objects;

/**
 * Локализованные подписи гадания «Да или Нет»: блоки «Да», «Нет»,
 * строка итога и блок рекомендации.
 */
public record YesNoLabels(String yesLabel, String noLabel, String outcomeLineTemplate, String recommendation) {
    public static final String VERDICT_PLACEHOLDER = "{verdict}";

    public YesNoLabels {
        requireText(yesLabel, "yesLabel");
        requireText(noLabel, "noLabel");
        requireText(outcomeLineTemplate, "outcomeLine");
        requireText(recommendation, "recommendation");
        if (!outcomeLineTemplate.contains(VERDICT_PLACEHOLDER)) {
            throw new IllegalArgumentException("Шаблон строки итога должен содержать " + VERDICT_PLACEHOLDER);
        }
    }

    public String outcomeLine(String verdictLabel) {
        Objects.requireNonNull(verdictLabel, "verdictLabel");
        return outcomeLineTemplate.replace(VERDICT_PLACEHOLDER, verdictLabel);
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Пустое поле подписи «Да или Нет»: " + field);
        }
    }
}

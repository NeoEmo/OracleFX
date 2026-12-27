package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.Objects;

/**
 * Локализованный шаблон класса итога: подпись класса и текст рекомендации
 * с местом для фрагментов всех трёх карт.
 */
public record YesNoVerdictTemplate(YesNoVerdict verdict, String label, String template) {
    public static final String FRAGMENTS_PLACEHOLDER = "{fragments}";

    public YesNoVerdictTemplate {
        Objects.requireNonNull(verdict, "verdict");
        requireText(label, "label");
        requireText(template, "template");
        if (!template.contains(FRAGMENTS_PLACEHOLDER)) {
            throw new IllegalArgumentException("Шаблон итога должен содержать " + FRAGMENTS_PLACEHOLDER);
        }
    }

    public String render(String fragments) {
        Objects.requireNonNull(fragments, "fragments");
        return template.replace(FRAGMENTS_PLACEHOLDER, fragments);
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Пустое поле шаблона итога: " + field);
        }
    }
}

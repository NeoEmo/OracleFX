package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.Objects;

/**
 * Готовый детерминированный текст гадания «Да или Нет»: итоговый класс,
 * блоки факторов, строка итога, рекомендация и полный текст предсказания.
 */
public record YesNoComposition(
        YesNoVerdict verdict,
        String yesBlock,
        String noBlock,
        String outcomeLine,
        String recommendationText,
        String fullText
) {
    public YesNoComposition {
        Objects.requireNonNull(verdict, "verdict");
        requireText(yesBlock, "yesBlock");
        requireText(noBlock, "noBlock");
        requireText(outcomeLine, "outcomeLine");
        requireText(recommendationText, "recommendationText");
        requireText(fullText, "fullText");
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Пустое поле композиции «Да или Нет»: " + field);
        }
    }
}

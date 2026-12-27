package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Компактная запись глоссария «Да или Нет» для одной карты: полярность
 * и по три различимых варианта для позиций «Да», «Нет» и «Рекомендация».
 */
public record YesNoCardMeaning(
        int cardId,
        int polarity,
        List<String> yesVariants,
        List<String> noVariants,
        List<String> recommendationVariants
) {
    public static final int MIN_POLARITY = -1;
    public static final int MAX_POLARITY = 1;
    public static final int VARIANT_COUNT = 3;

    public YesNoCardMeaning {
        if (cardId < 0) {
            throw new IllegalArgumentException("id карты не может быть отрицательным: " + cardId);
        }
        if (polarity < MIN_POLARITY || polarity > MAX_POLARITY) {
            throw new IllegalArgumentException("Полярность карты должна быть в диапазоне -1..1: " + polarity);
        }
        yesVariants = validateVariants(yesVariants, "yes", cardId);
        noVariants = validateVariants(noVariants, "no", cardId);
        recommendationVariants = validateVariants(recommendationVariants, "recommendation", cardId);
    }

    private static List<String> validateVariants(List<String> variants, String position, int cardId) {
        if (variants == null || variants.size() != VARIANT_COUNT) {
            throw new IllegalArgumentException(
                    "Ожидалось " + VARIANT_COUNT + " вариантов " + position + " для карты " + cardId
            );
        }
        Set<String> distinct = new HashSet<>();
        for (String variant : variants) {
            if (variant == null || variant.isBlank()) {
                throw new IllegalArgumentException("Пустой вариант " + position + " для карты " + cardId);
            }
            if (!distinct.add(variant)) {
                throw new IllegalArgumentException(
                        "Варианты " + position + " для карты " + cardId + " должны различаться"
                );
            }
        }
        return List.copyOf(Objects.requireNonNull(variants, "variants"));
    }
}

package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Компактная запись глоссария «Да или Нет» для одной карты: полярность
 * и по три различимых по смыслу варианта для позиций «Да», «Нет» и
 * «Рекомендация». Варианты не могут отличаться только префиксом перед
 * двоеточием — их содержательные части после двоеточия должны различаться.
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
    private static final char CORE_SEPARATOR = ':';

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
        Set<String> distinctCores = new HashSet<>();
        for (String variant : variants) {
            if (variant == null || variant.isBlank()) {
                throw new IllegalArgumentException("Пустой вариант " + position + " для карты " + cardId);
            }
            if (!distinct.add(variant)) {
                throw new IllegalArgumentException(
                        "Варианты " + position + " для карты " + cardId + " должны различаться"
                );
            }
            String core = normalizedCore(variant);
            if (!distinctCores.add(core)) {
                throw new IllegalArgumentException(
                        "Варианты " + position + " для карты " + cardId + " должны различаться по смыслу, а не только префиксом"
                );
            }
        }
        return List.copyOf(Objects.requireNonNull(variants, "variants"));
    }

    private static String normalizedCore(String variant) {
        int separatorIndex = variant.indexOf(CORE_SEPARATOR);
        String core = separatorIndex >= 0 ? variant.substring(separatorIndex + 1) : variant;
        return core.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}

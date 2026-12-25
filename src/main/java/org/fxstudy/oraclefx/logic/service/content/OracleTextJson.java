package org.fxstudy.oraclefx.logic.service.content;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;

/**
 * Плоская JSON-форма текста Оракула; преобразуется в доменный {@link OracleTextVariants}.
 * Каждое динамическое поле содержит три варианта, подписи позиций — фиксированные строки.
 */
public record OracleTextJson(
        List<String> welcome,
        List<String> intro,
        List<String> drawPrompt,
        List<String> pastPrompt,
        List<String> presentPrompt,
        List<String> futurePrompt,
        String pastLabel,
        String presentLabel,
        String futureLabel,
        List<String> reshufflePhrase
) {
    static final int VARIANT_COUNT = 3;

    OracleTextVariants toOracleTextVariants() {
        return new OracleTextVariants(
                requireVariants(welcome, "welcome"),
                requireVariants(intro, "intro"),
                requireVariants(drawPrompt, "drawPrompt"),
                positionPromptVariants(
                        requireVariants(pastPrompt, "pastPrompt"),
                        requireVariants(presentPrompt, "presentPrompt"),
                        requireVariants(futurePrompt, "futurePrompt")
                ),
                positionLabels(
                        requireLabel(pastLabel, "pastLabel"),
                        requireLabel(presentLabel, "presentLabel"),
                        requireLabel(futureLabel, "futureLabel")
                ),
                requireVariants(reshufflePhrase, "reshufflePhrase")
        );
    }

    private static List<String> requireVariants(List<String> variants, String fieldName) {
        if (variants == null || variants.size() != VARIANT_COUNT) {
            throw new IllegalStateException("Ожидалось " + VARIANT_COUNT + " варианта Оракула: " + fieldName);
        }
        for (String variant : variants) {
            if (variant == null || variant.isBlank()) {
                throw new IllegalStateException("Пустое поле текста Оракула: " + fieldName);
            }
        }
        return List.copyOf(variants);
    }

    private static String requireLabel(String label, String fieldName) {
        if (label == null || label.isBlank()) {
            throw new IllegalStateException("Пустое поле текста Оракула: " + fieldName);
        }
        return label;
    }

    private static Map<SpreadPosition, List<String>> positionPromptVariants(
            List<String> past,
            List<String> present,
            List<String> future
    ) {
        EnumMap<SpreadPosition, List<String>> prompts = new EnumMap<>(SpreadPosition.class);
        prompts.put(SpreadPosition.PAST, past);
        prompts.put(SpreadPosition.PRESENT, present);
        prompts.put(SpreadPosition.FUTURE, future);
        return prompts;
    }

    private static Map<SpreadPosition, String> positionLabels(String past, String present, String future) {
        EnumMap<SpreadPosition, String> labels = new EnumMap<>(SpreadPosition.class);
        labels.put(SpreadPosition.PAST, past);
        labels.put(SpreadPosition.PRESENT, present);
        labels.put(SpreadPosition.FUTURE, future);
        return labels;
    }
}

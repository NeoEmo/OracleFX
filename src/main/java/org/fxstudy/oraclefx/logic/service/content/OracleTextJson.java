package org.fxstudy.oraclefx.logic.service.content;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;

/**
 * Плоская JSON-форма текста Оракула; преобразуется в доменный {@link OracleText}.
 * Каждое динамическое поле содержит три варианта; пока выбирается первый.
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
    private static final int VARIANT_COUNT = 3;

    OracleText toOracleText() {
        return new OracleText(
                firstVariant(welcome, "welcome"),
                firstVariant(intro, "intro"),
                firstVariant(drawPrompt, "drawPrompt"),
                positionTexts(
                        firstVariant(pastPrompt, "pastPrompt"),
                        firstVariant(presentPrompt, "presentPrompt"),
                        firstVariant(futurePrompt, "futurePrompt")
                ),
                positionTexts(
                        requireLabel(pastLabel, "pastLabel"),
                        requireLabel(presentLabel, "presentLabel"),
                        requireLabel(futureLabel, "futureLabel")
                ),
                firstVariant(reshufflePhrase, "reshufflePhrase")
        );
    }

    private static String firstVariant(List<String> variants, String fieldName) {
        if (variants == null || variants.size() != VARIANT_COUNT) {
            throw new IllegalStateException("Ожидалось " + VARIANT_COUNT + " варианта Оракула: " + fieldName);
        }
        for (String variant : variants) {
            if (variant == null || variant.isBlank()) {
                throw new IllegalStateException("Пустое поле текста Оракула: " + fieldName);
            }
        }
        return variants.getFirst();
    }

    private static String requireLabel(String label, String fieldName) {
        if (label == null || label.isBlank()) {
            throw new IllegalStateException("Пустое поле текста Оракула: " + fieldName);
        }
        return label;
    }

    private static Map<SpreadPosition, String> positionTexts(String past, String present, String future) {
        EnumMap<SpreadPosition, String> texts = new EnumMap<>(SpreadPosition.class);
        texts.put(SpreadPosition.PAST, past);
        texts.put(SpreadPosition.PRESENT, present);
        texts.put(SpreadPosition.FUTURE, future);
        return texts;
    }
}

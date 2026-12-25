package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Все варианты динамических реплик Оракула для одного языка.
 * Конкретная фраза выбирается из соответствующего списка перед произнесением.
 */
public record OracleTextVariants(
        List<String> welcome,
        List<String> intro,
        List<String> drawPrompt,
        Map<SpreadPosition, List<String>> positionPrompts,
        Map<SpreadPosition, String> positionLabels,
        List<String> reshufflePhrase
) {
    public OracleTextVariants {
        Objects.requireNonNull(welcome, "welcome");
        Objects.requireNonNull(intro, "intro");
        Objects.requireNonNull(drawPrompt, "drawPrompt");
        Objects.requireNonNull(positionPrompts, "positionPrompts");
        Objects.requireNonNull(positionLabels, "positionLabels");
        Objects.requireNonNull(reshufflePhrase, "reshufflePhrase");
        welcome = List.copyOf(welcome);
        intro = List.copyOf(intro);
        drawPrompt = List.copyOf(drawPrompt);
        positionPrompts = copyPositionPromptVariants(positionPrompts);
        positionLabels = copyPositionLabels(positionLabels);
        reshufflePhrase = List.copyOf(reshufflePhrase);
    }

    public List<String> promptsForPosition(SpreadPosition position) {
        return positionPrompts.get(Objects.requireNonNull(position, "position"));
    }

    public String labelForPosition(SpreadPosition position) {
        return positionLabels.get(Objects.requireNonNull(position, "position"));
    }

    private static Map<SpreadPosition, List<String>> copyPositionPromptVariants(
            Map<SpreadPosition, List<String>> source
    ) {
        EnumMap<SpreadPosition, List<String>> copy = new EnumMap<>(SpreadPosition.class);
        for (SpreadPosition position : SpreadPosition.values()) {
            List<String> variants = source.get(position);
            copy.put(position, variants == null ? null : List.copyOf(variants));
        }
        return Collections.unmodifiableMap(copy);
    }

    private static Map<SpreadPosition, String> copyPositionLabels(Map<SpreadPosition, String> source) {
        EnumMap<SpreadPosition, String> copy = new EnumMap<>(SpreadPosition.class);
        copy.putAll(source);
        return Collections.unmodifiableMap(copy);
    }
}

package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Тексты Оракула: приветствие, вступление, призывы к выбору карт,
 * подписи позиций и фраза об автоматическом перемешивании.
 */
public record OracleText(
        String welcome,
        String intro,
        String drawPrompt,
        Map<SpreadPosition, String> positionPrompts,
        Map<SpreadPosition, String> positionLabels,
        String reshufflePhrase
) {
    public OracleText {
        Objects.requireNonNull(positionPrompts, "positionPrompts");
        Objects.requireNonNull(positionLabels, "positionLabels");
        positionPrompts = copyPositionTexts(positionPrompts);
        positionLabels = copyPositionTexts(positionLabels);
    }

    public String promptForPosition(SpreadPosition position) {
        return positionPrompts.get(Objects.requireNonNull(position, "position"));
    }

    public String labelForPosition(SpreadPosition position) {
        return positionLabels.get(Objects.requireNonNull(position, "position"));
    }

    private static Map<SpreadPosition, String> copyPositionTexts(Map<SpreadPosition, String> source) {
        EnumMap<SpreadPosition, String> copy = new EnumMap<>(SpreadPosition.class);
        copy.putAll(source);
        return Collections.unmodifiableMap(copy);
    }
}

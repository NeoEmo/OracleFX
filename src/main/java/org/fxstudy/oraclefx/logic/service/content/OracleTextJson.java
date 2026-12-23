package org.fxstudy.oraclefx.logic.service.content;

import java.util.EnumMap;
import java.util.Map;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;

/**
 * Плоская JSON-форма текста Оракула; преобразуется в доменный {@link OracleText}.
 */
public record OracleTextJson(
        String welcome,
        String intro,
        String drawPrompt,
        String pastPrompt,
        String presentPrompt,
        String futurePrompt,
        String pastLabel,
        String presentLabel,
        String futureLabel,
        String reshufflePhrase
) {
    OracleText toOracleText() {
        return new OracleText(
                welcome,
                intro,
                drawPrompt,
                positionTexts(pastPrompt, presentPrompt, futurePrompt),
                positionTexts(pastLabel, presentLabel, futureLabel),
                reshufflePhrase
        );
    }

    private static Map<SpreadPosition, String> positionTexts(String past, String present, String future) {
        EnumMap<SpreadPosition, String> texts = new EnumMap<>(SpreadPosition.class);
        texts.put(SpreadPosition.PAST, past);
        texts.put(SpreadPosition.PRESENT, present);
        texts.put(SpreadPosition.FUTURE, future);
        return texts;
    }
}

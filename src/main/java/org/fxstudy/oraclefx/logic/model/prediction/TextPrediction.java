package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Текстовое предсказание, привязанное к карте: три варианта толкования.
 */
public record TextPrediction(int id, List<String> variants) {
    public TextPrediction {
        variants = copyVariants(variants);
    }

    private static List<String> copyVariants(List<String> variants) {
        if (variants == null) {
            return null;
        }
        return Collections.unmodifiableList(new ArrayList<>(variants));
    }
}

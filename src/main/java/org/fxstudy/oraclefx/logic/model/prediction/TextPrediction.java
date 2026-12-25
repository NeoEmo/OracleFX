package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.List;

/**
 * Текстовое предсказание, привязанное к карте: три варианта толкования.
 */
public record TextPrediction(int id, List<String> variants) {
    public TextPrediction {
        variants = PredictionVariants.copy(variants);
    }
}

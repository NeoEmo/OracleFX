package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.List;

/**
 * Предсказание для одной карты колоды старших арканов: три варианта пары
 * «энергия дня + совет».
 */
public record MajorPrediction(int id, List<MajorPredictionVariant> variants) {
    public MajorPrediction {
        variants = PredictionVariants.copy(variants);
    }
}

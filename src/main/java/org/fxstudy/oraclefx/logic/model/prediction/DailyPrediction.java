package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.List;

/**
 * Дневное предсказание карты: три согласованных варианта из пяти секций.
 */
public record DailyPrediction(int id, List<DailyPredictionVariant> variants) {
    public DailyPrediction {
        variants = PredictionVariants.copy(variants);
    }
}

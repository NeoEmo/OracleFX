package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Предсказание для одной карты колоды старших арканов: три варианта пары
 * «энергия дня + совет».
 */
public record MajorPrediction(int id, List<Variant> variants) {
    public MajorPrediction {
        variants = copyVariants(variants);
    }

    /**
     * Согласованная пара «энергия дня + совет» одного варианта.
     */
    public record Variant(String energy, String action) {}

    private static List<Variant> copyVariants(List<Variant> variants) {
        if (variants == null) {
            return null;
        }
        return Collections.unmodifiableList(new ArrayList<>(variants));
    }
}

package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Копии списков вариантов для доменных записей: {@code null} сохраняется,
 * непустой список становится неизменяемым.
 */
final class PredictionVariants {
    private PredictionVariants() {
    }

    static <T> List<T> copy(List<T> variants) {
        if (variants == null) {
            return null;
        }
        return Collections.unmodifiableList(new ArrayList<>(variants));
    }
}

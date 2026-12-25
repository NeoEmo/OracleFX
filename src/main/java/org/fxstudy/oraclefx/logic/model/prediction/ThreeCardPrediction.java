package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Толкование карты для расклада на три карты: по три варианта для Прошлого,
 * Настоящего и Будущего.
 */
public record ThreeCardPrediction(int id, List<String> past, List<String> present, List<String> future) {
    public ThreeCardPrediction {
        past = copyVariants(past);
        present = copyVariants(present);
        future = copyVariants(future);
    }

    /**
     * Возвращает варианты толкования для позиции расклада: 0 — Прошлое,
     * 1 — Настоящее, 2 — Будущее.
     */
    public List<String> variants(int position) {
        return switch (position) {
            case 0 -> past;
            case 1 -> present;
            case 2 -> future;
            default -> throw new IllegalArgumentException("Неизвестная позиция расклада: " + position);
        };
    }

    private static List<String> copyVariants(List<String> variants) {
        if (variants == null) {
            return null;
        }
        return Collections.unmodifiableList(new ArrayList<>(variants));
    }
}

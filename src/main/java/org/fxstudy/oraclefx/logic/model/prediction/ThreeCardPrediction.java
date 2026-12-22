package org.fxstudy.oraclefx.logic.model.prediction;

/**
 * Толкование карты для расклада на три карты: Прошлое, Настоящее, Будущее.
 */
public record ThreeCardPrediction(int id, String past, String present, String future) {
    /**
     * Возвращает толкование для позиции расклада: 0 — Прошлое, 1 — Настоящее,
     * 2 — Будущее.
     */
    public String text(int position) {
        return switch (position) {
            case 0 -> past;
            case 1 -> present;
            case 2 -> future;
            default -> throw new IllegalArgumentException("Неизвестная позиция расклада: " + position);
        };
    }
}

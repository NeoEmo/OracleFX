package org.fxstudy.oraclefx.logic.model.prediction;

/**
 * Позиция карты в раскладе на три карты: прошлое, настоящее или будущее.
 */
public enum SpreadPosition {
    PAST(0),
    PRESENT(1),
    FUTURE(2),;
    private final int index;

    SpreadPosition(int index) {
        this.index = index;
    }

    public int index() {
        return index;
    }

    public static SpreadPosition byIndex(int positionIndex) {
        for (SpreadPosition position : values()) {
            if (position.index == positionIndex) {
                return position;
            }
        }
        throw new IllegalArgumentException("Неизвестная позиция расклада: " + positionIndex);
    }
}

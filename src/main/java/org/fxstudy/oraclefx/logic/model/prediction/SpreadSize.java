package org.fxstudy.oraclefx.logic.model.prediction;

/**
 * Количество карт в раскладе.
 */
public enum SpreadSize {
    ONE(1),
    THREE(3),;
    private final int count;

    SpreadSize(int count) {
        this.count = count;
    }

    public int count() {
        return count;
    }
}

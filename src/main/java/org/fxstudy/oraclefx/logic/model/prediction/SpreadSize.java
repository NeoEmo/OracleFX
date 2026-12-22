package org.fxstudy.oraclefx.logic.model.prediction;

/**
 * Количество карт в раскладе.
 */
public enum SpreadSize {
    ONE(1),
    THREE(3),;
    private final int cardCount;

    SpreadSize(int cardCount) {
        this.cardCount = cardCount;
    }

    public int count() {
        return cardCount;
    }
}

package org.fxstudy.oraclefx.logic.model.card;

/**
 * Достоинство младшего аркана.
 */
public enum Rank {
    ACE(0, -1),
    TWO(1, -1),
    THREE(2, -1),
    FOUR(3, -1),
    FIVE(4, -1),
    SIX(5, -1),
    SEVEN(6, -1),
    EIGHT(7, -1),
    NINE(8, -1),
    TEN(9, -1),
    PAGE(-1, 0),
    KNIGHT(-1, 1),
    QUEEN(-1, 2),
    KING(-1, 3),;
    private final int numericIndex;
    private final int courtIndex;

    Rank(int numericIndex, int courtIndex) {
        this.numericIndex = numericIndex;
        this.courtIndex = courtIndex;
    }

    public boolean isCourt() {
        return courtIndex >= 0;
    }

    public int numericIndex() {
        return numericIndex;
    }

    public int courtIndex() {
        return courtIndex;
    }
}

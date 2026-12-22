package org.fxstudy.oraclefx.logic.model.card;

/**
 * Масть младшего аркана.
 */
public enum Suit {
    PENTACLES(0),
    WANDS(1),
    CUPS(2),
    SWORDS(3),;
    private final int index;

    Suit(int index) {
        this.index = index;
    }

    public int index() {
        return index;
    }
}

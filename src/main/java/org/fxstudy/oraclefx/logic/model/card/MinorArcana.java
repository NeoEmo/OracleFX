package org.fxstudy.oraclefx.logic.model.card;

import java.util.Objects;

/**
 * Младший аркан: карта одной из четырёх мастей с достоинством от туза до короля.
 */
public record MinorArcana(Suit suit, Rank rank) implements Card {
    private static final int FIRST_MINOR_ID = 22;
    private static final int FIRST_COURT_ID = 62;
    private static final int CARDS_PER_SUIT = 10;
    private static final int SUITS_COUNT = 4;

    public MinorArcana {
        Objects.requireNonNull(suit, "suit");
        Objects.requireNonNull(rank, "rank");
    }

    @Override
    public int id() {
        if (rank.isCourt()) {
            return FIRST_COURT_ID + rank.courtIndex() * SUITS_COUNT + suit.index();
        }
        return FIRST_MINOR_ID + suit.index() * CARDS_PER_SUIT + rank.numericIndex();
    }
}

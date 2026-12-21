package org.fxstudy.oraclefx.logic.model;

import java.util.Objects;

/**
 * Младший аркан: карта одной из четырёх мастей с достоинством от туза до короля.
 */
public record MinorArcana(Suit suit, Rank rank) implements Card {
	public MinorArcana {
		Objects.requireNonNull(suit, "suit");
		Objects.requireNonNull(rank, "rank");
	}

	@Override
	public int id() {
		int suitIndex = suit.ordinal();
		if (rank.ordinal() <= Rank.TEN.ordinal()) {
			return 22 + suitIndex * 10 + rank.ordinal();
		}
		return 62 + (rank.ordinal() - Rank.PAGE.ordinal()) * 4 + suitIndex;
	}
}

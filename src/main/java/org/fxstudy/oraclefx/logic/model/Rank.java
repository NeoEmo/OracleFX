package org.fxstudy.oraclefx.logic.model;

/**
 * Достоинство младшего аркана.
 */
public enum Rank {
	ACE("Туз"),
	TWO("2"),
	THREE("3"),
	FOUR("4"),
	FIVE("5"),
	SIX("6"),
	SEVEN("7"),
	EIGHT("8"),
	NINE("9"),
	TEN("10"),
	PAGE("Паж"),
	KNIGHT("Рыцарь"),
	QUEEN("Королева"),
	KING("Король"),;
	private final String displayName;

	Rank(String displayName) {
		this.displayName = displayName;
	}

	public String displayName() {
		return displayName;
	}
}

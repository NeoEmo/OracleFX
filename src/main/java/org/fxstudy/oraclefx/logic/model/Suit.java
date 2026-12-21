package org.fxstudy.oraclefx.logic.model;

/**
 * Масть младшего аркана.
 */
public enum Suit {
	PENTACLES("Пентакли"),
	WANDS("Жезлы"),
	CUPS("Кубки"),
	SWORDS("Мечи"),;
	private final String displayName;

	Suit(String displayName) {
		this.displayName = displayName;
	}

	public String displayName() {
		return displayName;
	}
}

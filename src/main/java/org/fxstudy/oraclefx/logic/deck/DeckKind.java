package org.fxstudy.oraclefx.logic.deck;

/**
 * Вид колоды: полная (78 карт) или только старшие арканы (22 карты).
 */
public enum DeckKind {
	FULL(78),
	MAJOR_ARCANA(22),;
	private final int size;

	DeckKind(int size) {
		this.size = size;
	}

	public int size() {
		return size;
	}
}

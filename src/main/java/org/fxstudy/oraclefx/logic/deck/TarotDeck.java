package org.fxstudy.oraclefx.logic.deck;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;
import org.fxstudy.oraclefx.logic.model.Card;
import org.fxstudy.oraclefx.logic.model.MajorArcana;
import org.fxstudy.oraclefx.logic.model.MinorArcana;
import org.fxstudy.oraclefx.logic.model.Rank;
import org.fxstudy.oraclefx.logic.model.Suit;

/**
 * Колода таро: перемешивание Fisher–Yates, вытягивание без возврата,
 * список сброса и автоматическая пересборка при исчерпании с сохранением вида.
 */
public final class TarotDeck {
	private final DeckKind kind;
	private final RandomGenerator random;
	private final List<Card> allCards;
	private final Deque<Card> drawPile = new ArrayDeque<>();
	private final List<Card> discardPile = new ArrayList<>();

	public TarotDeck(DeckKind kind, RandomGenerator random) {
		this.kind = Objects.requireNonNull(kind, "kind");
		this.random = Objects.requireNonNull(random, "random");
		this.allCards = buildCards(kind);
		reset();
	}

	private static List<Card> buildCards(DeckKind kind) {
		List<Card> cards = new ArrayList<>(kind.size());
		for (int number = 0; number < 22; number++) {
			cards.add(new MajorArcana(number));
		}
		if (kind == DeckKind.FULL) {
			for (Suit suit : Suit.values()) {
				for (Rank rank : Rank.values()) {
					cards.add(new MinorArcana(suit, rank));
				}
			}
		}
		return List.copyOf(cards);
	}

	/**
	 * Вытягивает верхнюю карту. Если колода пуста, собирает и перемешивает её заново.
	 */
	public Card draw() {
		if (drawPile.isEmpty()) {
			reset();
		}
		Card card = drawPile.pollFirst();
		discardPile.add(card);
		return card;
	}

	/**
	 * Собирает колоду заново из карт её вида, перемешивает и очищает сброс.
	 */
	public void reset() {
		List<Card> shuffled = new ArrayList<>(allCards);
		for (int i = shuffled.size() - 1; i > 0; i--) {
			int j = random.nextInt(i + 1);
			Card swap = shuffled.get(i);
			shuffled.set(i, shuffled.get(j));
			shuffled.set(j, swap);
		}
		drawPile.clear();
		drawPile.addAll(shuffled);
		discardPile.clear();
	}

	public int remaining() {
		return drawPile.size();
	}

	public DeckKind kind() {
		return kind;
	}

	public boolean isExhausted() {
		return drawPile.isEmpty();
	}

	/**
	 * Карты, уже вытянутые из колоды и ожидающие нового перемешивания.
	 */
	public List<Card> discard() {
		return List.copyOf(discardPile);
	}
}

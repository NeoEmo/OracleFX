package org.fxstudy.oraclefx.logic.model.deck;

import java.util.ArrayList;
import java.util.List;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.card.MajorArcana;
import org.fxstudy.oraclefx.logic.model.card.MinorArcana;
import org.fxstudy.oraclefx.logic.model.card.Rank;
import org.fxstudy.oraclefx.logic.model.card.Suit;

/**
 * Вид колоды: полная колода или колода старших арканов.
 */
public enum DeckKind {
    FULL(78),
    MAJOR_ARCANA(22),;
    private static final int MAJOR_COUNT = 22;
    private final int size;

    DeckKind(int size) {
        this.size = size;
    }

    public int size() {
        return size;
    }

    public List<Card> buildCards() {
        List<Card> cards = new ArrayList<>(size);
        for (int number = 0; number < MAJOR_COUNT; number++) {
            cards.add(new MajorArcana(number));
        }
        if (this == FULL) {
            for (Suit suit : Suit.values()) {
                for (Rank rank : Rank.values()) {
                    cards.add(new MinorArcana(suit, rank));
                }
            }
        }
        return List.copyOf(cards);
    }
}

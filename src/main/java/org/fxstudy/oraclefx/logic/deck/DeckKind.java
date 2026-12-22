package org.fxstudy.oraclefx.logic.deck;

import java.util.ArrayList;
import java.util.List;
import org.fxstudy.oraclefx.logic.TarotCatalog;
import org.fxstudy.oraclefx.logic.model.Card;
import org.fxstudy.oraclefx.logic.model.MajorArcana;
import org.fxstudy.oraclefx.logic.model.MinorArcana;
import org.fxstudy.oraclefx.logic.model.Rank;
import org.fxstudy.oraclefx.logic.model.Suit;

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

    public String prediction(TarotCatalog catalog, Card card) {
        return this == FULL ? catalog.prediction(card.id()) : catalog.majorPrediction(card.id());
    }
}

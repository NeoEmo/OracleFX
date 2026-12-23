package org.fxstudy.oraclefx.logic.model.deck;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.card.MajorArcana;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TarotDeckTest {
    @Test
    void sameSeedProducesSameDrawOrder() {
        TarotDeck first = new TarotDeck(DeckKind.FULL, new Random(42L));
        TarotDeck second = new TarotDeck(DeckKind.FULL, new Random(42L));
        for (int drawIndex = 0; drawIndex < 78; drawIndex++) {
            Assertions.assertEquals(first.draw(), second.draw());
        }
    }

    @Test
    void fullDeckHas78UniqueCardsAndNoRepeats() {
        TarotDeck deck = new TarotDeck(DeckKind.FULL, new Random(1L));
        Assertions.assertEquals(78, deck.remaining());
        Set<Card> drawn = new HashSet<>();
        for (int drawIndex = 0; drawIndex < 78; drawIndex++) {
            drawn.add(deck.draw());
        }
        Assertions.assertEquals(78, drawn.size());
        Assertions.assertEquals(0, deck.remaining());
        Assertions.assertTrue(deck.isExhausted());
        Assertions.assertEquals(78, deck.discard().size());
    }

    @Test
    void majorArcanaDeckContainsOnlyMajorArcana() {
        TarotDeck deck = new TarotDeck(DeckKind.MAJOR_ARCANA, new Random(7L));
        Assertions.assertEquals(22, deck.remaining());
        for (int drawIndex = 0; drawIndex < 22; drawIndex++) {
            Assertions.assertInstanceOf(MajorArcana.class, deck.draw());
        }
        Assertions.assertTrue(deck.isExhausted());
    }

    @Test
    void exhaustedDeckRebuildsItselfKeepingKind() {
        TarotDeck deck = new TarotDeck(DeckKind.MAJOR_ARCANA, new Random(3L));
        for (int drawIndex = 0; drawIndex < 22; drawIndex++) {
            deck.draw();
        }
        Assertions.assertTrue(deck.isExhausted());

        Card next = deck.draw();

        Assertions.assertInstanceOf(MajorArcana.class, next);
        Assertions.assertEquals(DeckKind.MAJOR_ARCANA, deck.kind());
        Assertions.assertEquals(21, deck.remaining());
        Assertions.assertEquals(List.of(next), deck.discard());
        Assertions.assertFalse(deck.isExhausted());
    }

    @Test
    void resetRestoresAllCardsAndClearsDiscard() {
        TarotDeck deck = new TarotDeck(DeckKind.FULL, new Random(5L));
        deck.draw();
        deck.draw();
        Assertions.assertEquals(76, deck.remaining());
        Assertions.assertEquals(2, deck.discard().size());

        deck.reset();

        Assertions.assertEquals(78, deck.remaining());
        Assertions.assertTrue(deck.discard().isEmpty());
    }

    @Test
    void sameSeedProducesSameFirstDraws() {
        TarotDeck deck = new TarotDeck(DeckKind.FULL, new Random(11L));
        List<Card> first = List.of(deck.draw(), deck.draw(), deck.draw());
        TarotDeck fresh = new TarotDeck(DeckKind.FULL, new Random(11L));
        List<Card> second = List.of(fresh.draw(), fresh.draw(), fresh.draw());
        Assertions.assertEquals(first, second);
    }

    @Test
    void rejectsNullArguments() {
        Assertions.assertThrows(NullPointerException.class, () -> new TarotDeck(null, new Random(1L)));
        Assertions.assertThrows(NullPointerException.class, () -> new TarotDeck(DeckKind.FULL, null));
    }

    @Test
    void reportsFixedTotalCardCountForEachDeckKind() {
        TarotDeck fullDeck = new TarotDeck(DeckKind.FULL, new Random(1L));
        TarotDeck majorDeck = new TarotDeck(DeckKind.MAJOR_ARCANA, new Random(1L));

        Assertions.assertEquals(78, fullDeck.totalCardCount());
        Assertions.assertEquals(22, majorDeck.totalCardCount());

        fullDeck.draw();
        majorDeck.draw();

        Assertions.assertEquals(78, fullDeck.totalCardCount());
        Assertions.assertEquals(22, majorDeck.totalCardCount());
    }
}

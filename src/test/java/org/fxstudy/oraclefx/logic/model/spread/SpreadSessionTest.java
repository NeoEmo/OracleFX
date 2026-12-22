package org.fxstudy.oraclefx.logic.model.spread;

import java.util.List;
import java.util.Random;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.deck.TarotDeck;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SpreadSessionTest {
    private static final ReadingComposer EMPTY_COMPOSER = session -> new Reading(List.of(), "", "");

    @Test
    void mapsSpreadPositionsByIndexAndRejectsUnknownIndices() {
        Assertions.assertEquals(SpreadPosition.PAST, SpreadPosition.at(0));
        Assertions.assertEquals(SpreadPosition.PRESENT, SpreadPosition.at(1));
        Assertions.assertEquals(SpreadPosition.FUTURE, SpreadPosition.at(2));
        Assertions.assertEquals(0, SpreadPosition.PAST.index());
        Assertions.assertEquals(1, SpreadPosition.PRESENT.index());
        Assertions.assertEquals(2, SpreadPosition.FUTURE.index());
        Assertions.assertThrows(IllegalArgumentException.class, () -> SpreadPosition.at(-1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> SpreadPosition.at(3));
    }

    @Test
    void rejectsInvalidConstructionArguments() {
        TarotDeck deck = new TarotDeck(DeckKind.MAJOR_ARCANA, new Random(1L));
        Assertions.assertThrows(NullPointerException.class, () -> new SpreadSession(
                null,
                DeckKind.MAJOR_ARCANA,
                1,
                null,
                false,
                EMPTY_COMPOSER
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new SpreadSession(
                deck,
                null,
                1,
                null,
                false,
                EMPTY_COMPOSER
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new SpreadSession(
                deck,
                DeckKind.MAJOR_ARCANA,
                1,
                null,
                false,
                null
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SpreadSession(
                deck,
                DeckKind.MAJOR_ARCANA,
                0,
                null,
                false,
                EMPTY_COMPOSER
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SpreadSession(
                deck,
                DeckKind.MAJOR_ARCANA,
                23,
                null,
                false,
                EMPTY_COMPOSER
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SpreadSession(
                deck,
                DeckKind.MAJOR_ARCANA,
                1,
                "   ",
                false,
                EMPTY_COMPOSER
        ));
    }

    @Test
    void questionSessionExposesTrimmedQuestionAndTracksCompletion() {
        TarotDeck deck = new TarotDeck(DeckKind.MAJOR_ARCANA, new Random(2L));
        SpreadSession session =
                new SpreadSession(deck, DeckKind.MAJOR_ARCANA, 1, "Будет ли успех?", true, EMPTY_COMPOSER);

        Assertions.assertTrue(session.isQuestion());
        Assertions.assertEquals("Будет ли успех?", session.question().orElseThrow());
        Assertions.assertTrue(session.hasAutoShuffled());
        Assertions.assertFalse(session.isComplete());
        Assertions.assertEquals(1, session.remainingChoices());
        Assertions.assertEquals(0, session.nextPositionIndex());
        Assertions.assertEquals(22, deck.remaining());
        Assertions.assertThrows(IllegalStateException.class, session::complete);

        session.drawNext();

        Assertions.assertTrue(session.isComplete());
        Assertions.assertEquals(0, session.remainingChoices());
        Assertions.assertEquals(21, deck.remaining());
        Assertions.assertThrows(IllegalStateException.class, session::drawNext);
        Assertions.assertSame(session.complete(), session.complete());
    }

    @Test
    void spreadSessionDoesNotExposeQuestionOrAutoShuffleWhenNotQuestion() {
        TarotDeck deck = new TarotDeck(DeckKind.MAJOR_ARCANA, new Random(3L));
        SpreadSession session = new SpreadSession(deck, DeckKind.MAJOR_ARCANA, 1, null, false, EMPTY_COMPOSER);

        Assertions.assertFalse(session.isQuestion());
        Assertions.assertTrue(session.question().isEmpty());
        Assertions.assertFalse(session.hasAutoShuffled());
    }
}

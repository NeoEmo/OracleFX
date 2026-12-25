package org.fxstudy.oraclefx.logic.model.spread;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.deck.TarotDeck;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.VariantIndices;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SpreadSessionTest {
    private static final ReadingComposer EMPTY_COMPOSER = session -> new Reading(List.of(), "", "");

    @Test
    void mapsSpreadPositionsByIndexAndRejectsUnknownIndices() {
        Assertions.assertEquals(SpreadPosition.PAST, SpreadPosition.byIndex(0));
        Assertions.assertEquals(SpreadPosition.PRESENT, SpreadPosition.byIndex(1));
        Assertions.assertEquals(SpreadPosition.FUTURE, SpreadPosition.byIndex(2));
        Assertions.assertEquals(0, SpreadPosition.PAST.index());
        Assertions.assertEquals(1, SpreadPosition.PRESENT.index());
        Assertions.assertEquals(2, SpreadPosition.FUTURE.index());
        Assertions.assertThrows(IllegalArgumentException.class, () -> SpreadPosition.byIndex(-1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> SpreadPosition.byIndex(3));
    }

    @Test
    void rejectsInvalidConstructionArguments() {
        TarotDeck deck = new TarotDeck(DeckKind.MAJOR_ARCANA, new Random(1L));
        Assertions.assertThrows(NullPointerException.class, () -> new SpreadSession(
                null,
                DeckKind.MAJOR_ARCANA,
                1,
                Optional.empty(),
                false,
                EMPTY_COMPOSER
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new SpreadSession(
                deck,
                null,
                1,
                Optional.empty(),
                false,
                EMPTY_COMPOSER
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new SpreadSession(
                deck,
                DeckKind.MAJOR_ARCANA,
                1,
                Optional.empty(),
                false,
                null
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new SpreadSession(
                deck,
                DeckKind.MAJOR_ARCANA,
                1,
                null,
                false,
                EMPTY_COMPOSER
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SpreadSession(
                deck,
                DeckKind.MAJOR_ARCANA,
                0,
                Optional.empty(),
                false,
                EMPTY_COMPOSER
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SpreadSession(
                deck,
                DeckKind.MAJOR_ARCANA,
                23,
                Optional.empty(),
                false,
                EMPTY_COMPOSER
        ));
        Optional<QuestionText> blankQuestion = Optional.of(QuestionText.fromInput("   "));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SpreadSession(
                deck,
                DeckKind.MAJOR_ARCANA,
                1,
                blankQuestion,
                false,
                EMPTY_COMPOSER
        ));
    }

    @Test
    void questionSessionExposesTrimmedQuestionAndTracksCompletion() {
        TarotDeck deck = new TarotDeck(DeckKind.MAJOR_ARCANA, new Random(2L));
        SpreadSession session = new SpreadSession(
                deck,
                DeckKind.MAJOR_ARCANA,
                1,
                Optional.of(QuestionText.fromInput("  Будет ли успех?  ")),
                true,
                EMPTY_COMPOSER
        );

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
    void replaceComposerAffectsFutureCompletionAndRecomposeKeepsCards() {
        TarotDeck deck = new TarotDeck(DeckKind.MAJOR_ARCANA, new Random(4L));
        SpreadSession session =
                new SpreadSession(deck, DeckKind.MAJOR_ARCANA, 1, Optional.empty(), false, EMPTY_COMPOSER);
        session.replaceReadingComposer(s -> new Reading(
                s.drawnCards(),
                "cards-v1",
                "prediction-v1",
                VariantIndices.of(1)
        ));
        session.drawNext();
        Reading firstReading = session.complete();
        Assertions.assertEquals("prediction-v1", firstReading.prediction());
        Assertions.assertEquals(VariantIndices.of(1), firstReading.variantIndices());

        Reading recomposed =
                session.recompose(s -> new Reading(s.drawnCards(), "cards-v2", "prediction-v2", VariantIndices.of(1)));
        Assertions.assertSame(recomposed, session.complete());
        Assertions.assertEquals("prediction-v2", recomposed.prediction());
        Assertions.assertEquals(firstReading.cards(), recomposed.cards());
        Assertions.assertThrows(IllegalArgumentException.class, () -> session.recompose(s -> new Reading(
                List.of(),
                "cards",
                "prediction"
        )));
    }

    @Test
    void recomposeRejectsInvalidInputAndLeavesPreviousReadingIntact() {
        TarotDeck deck = new TarotDeck(DeckKind.MAJOR_ARCANA, new Random(4L));
        SpreadSession session =
                new SpreadSession(deck, DeckKind.MAJOR_ARCANA, 1, Optional.empty(), false, EMPTY_COMPOSER);
        session.replaceReadingComposer(s -> new Reading(
                s.drawnCards(),
                "cards-v1",
                "prediction-v1",
                VariantIndices.of(0)
        ));
        Assertions.assertThrows(IllegalStateException.class, () -> session.recompose(EMPTY_COMPOSER));
        session.drawNext();
        Reading reading = session.complete();

        Assertions.assertThrows(NullPointerException.class, () -> session.recompose(null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> session.recompose(s -> new Reading(
                List.of(),
                "cards",
                "prediction",
                VariantIndices.of(0)
        )));
        Assertions.assertSame(reading, session.complete());
        Assertions.assertEquals("prediction-v1", session.complete().prediction());
    }

    @Test
    void spreadSessionDoesNotExposeQuestionOrAutoShuffleWhenNotQuestion() {
        TarotDeck deck = new TarotDeck(DeckKind.MAJOR_ARCANA, new Random(3L));
        SpreadSession session =
                new SpreadSession(deck, DeckKind.MAJOR_ARCANA, 1, Optional.empty(), false, EMPTY_COMPOSER);

        Assertions.assertFalse(session.isQuestion());
        Assertions.assertTrue(session.question().isEmpty());
        Assertions.assertFalse(session.hasAutoShuffled());
    }
}

package org.fxstudy.oraclefx.logic.service.game;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.card.MajorArcana;
import org.fxstudy.oraclefx.logic.model.card.MinorArcana;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.spread.SpreadSession;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TarotServiceTest {
    private static final TarotCatalog CATALOG = TarotCatalog.standard();
    private static final Messages RUSSIAN = new Messages(InterfaceLanguage.RU);

    @Test
    void seededServicesProduceSameDrawOrder() {
        TarotService first = service(42L);
        TarotService second = service(42L);

        for (int spreadIndex = 0; spreadIndex < 10; spreadIndex++) {
            Assertions.assertEquals(
                    drawAndComplete(first, DeckKind.FULL, SpreadSize.THREE).cards(),
                    drawAndComplete(second, DeckKind.FULL, SpreadSize.THREE).cards()
            );
        }
    }

    @Test
    void spreadDrawsOneCardPerClickAndBuildsReadingOnCompletion() {
        TarotService service = service(3L);
        SpreadSession session = service.startSpread(DeckKind.FULL, SpreadSize.THREE);

        Assertions.assertEquals(DeckKind.FULL, session.deckKind());
        Assertions.assertFalse(session.isQuestion());
        Assertions.assertEquals(3, session.totalPositions());
        Assertions.assertEquals(0, session.drawnCount());
        Assertions.assertEquals(3, session.remainingChoices());
        Assertions.assertEquals(0, session.nextPositionIndex());
        Assertions.assertFalse(session.isComplete());
        Assertions.assertFalse(session.hasAutoShuffled());
        Assertions.assertTrue(session.drawnCards().isEmpty());
        Assertions.assertTrue(session.question().isEmpty());
        Assertions.assertEquals(78, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertThrows(IllegalStateException.class, session::complete);

        Card firstCard = session.drawNext();
        Assertions.assertEquals(1, session.drawnCount());
        Assertions.assertEquals(2, session.remainingChoices());
        Assertions.assertEquals(1, session.nextPositionIndex());
        Assertions.assertEquals(List.of(firstCard), session.drawnCards());
        Assertions.assertEquals(77, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertThrows(IllegalStateException.class, session::complete);

        Card secondCard = session.drawNext();
        Card thirdCard = session.drawNext();
        Assertions.assertTrue(session.isComplete());
        Assertions.assertEquals(0, session.remainingChoices());
        Assertions.assertEquals(3, session.nextPositionIndex());
        Assertions.assertEquals(List.of(firstCard, secondCard, thirdCard), session.drawnCards());
        Assertions.assertEquals(75, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertThrows(IllegalStateException.class, session::drawNext);

        Reading reading = session.complete();
        assertThreeCardReading(session, reading, firstCard, secondCard, thirdCard);
    }

    private static void assertThreeCardReading(
            SpreadSession session,
            Reading reading,
            Card firstCard,
            Card secondCard,
            Card thirdCard
    ) {
        Assertions.assertEquals(List.of(firstCard, secondCard, thirdCard), reading.cards());
        Assertions.assertEquals(
                List
                    .of(firstCard, secondCard, thirdCard)
                    .stream()
                    .map(card -> CATALOG.cardName(card.id()))
                    .collect(Collectors.joining("\n\n")),
                reading.cardsText()
        );
        Assertions.assertEquals(
                        CATALOG.predictionX3(firstCard.id(), SpreadPosition.PAST.index())
                + "\n\n"
                + CATALOG.predictionX3(secondCard.id(), SpreadPosition.PRESENT.index())
                + "\n\n"
                + CATALOG.predictionX3(thirdCard.id(), SpreadPosition.FUTURE.index()),
                reading.prediction()
        );
        Assertions.assertSame(reading, session.complete());
    }

    @Test
    void fullDeckThreeCardSpreadsNeverRepeatCards() {
        TarotService service = service(1L);
        Set<Card> drawn = new HashSet<>();

        for (int spreadIndex = 0; spreadIndex < 26; spreadIndex++) {
            Reading reading = drawAndComplete(service, DeckKind.FULL, SpreadSize.THREE);
            Assertions.assertEquals(3, reading.cards().size());
            drawn.addAll(reading.cards());
        }

        Assertions.assertEquals(78, drawn.size());
    }

    @Test
    void threeCardSpreadsHaveNoRepeatsAcrossExhaustion() {
        for (long seed = 0; seed < 40; seed++) {
            TarotService majorService = service(seed);
            for (int spreadIndex = 0; spreadIndex < 7; spreadIndex++) {
                drawAndComplete(majorService, DeckKind.MAJOR_ARCANA, SpreadSize.THREE);
            }
            for (int spreadIndex = 0; spreadIndex < 8; spreadIndex++) {
                Reading reading = drawAndComplete(majorService, DeckKind.MAJOR_ARCANA, SpreadSize.THREE);
                Assertions.assertEquals(3, new HashSet<>(reading.cards()).size());
            }

            TarotService fullService = service(seed);
            drawAndComplete(fullService, DeckKind.FULL, SpreadSize.ONE);
            for (int spreadIndex = 0; spreadIndex < 25; spreadIndex++) {
                drawAndComplete(fullService, DeckKind.FULL, SpreadSize.THREE);
            }
            Reading crossing = drawAndComplete(fullService, DeckKind.FULL, SpreadSize.THREE);
            Assertions.assertEquals(3, new HashSet<>(crossing.cards()).size());
        }
    }

    @Test
    void exhaustedMajorDeckAutoReshufflesOnlyItselfAndReportsIt() {
        TarotService service = service(7L);
        Set<Card> firstPass = new HashSet<>();
        for (int cardIndex = 0; cardIndex < 22; cardIndex++) {
            SpreadSession session = service.startSpread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
            Assertions.assertFalse(session.hasAutoShuffled());
            Card card = session.drawNext();
            Assertions.assertInstanceOf(MajorArcana.class, card);
            Reading reading = session.complete();
            firstPass.add(reading.cards().getFirst());
        }
        Assertions.assertEquals(22, firstPass.size());
        Assertions.assertEquals(0, service.remainingCardCount(DeckKind.MAJOR_ARCANA));

        SpreadSession nextSession = service.startSpread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
        Assertions.assertTrue(nextSession.hasAutoShuffled());
        Assertions.assertEquals(22, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
        Card nextCard = nextSession.drawNext();
        Assertions.assertTrue(firstPass.contains(nextCard));
        Assertions.assertEquals(21, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
    }

    @Test
    void autoShuffleHappensOnlyWhenCardsAreInsufficient() {
        TarotService service = service(23L);
        for (int drawIndex = 0; drawIndex < 19; drawIndex++) {
            drawAndComplete(service, DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
        }
        Assertions.assertEquals(3, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
        Assertions.assertEquals(78, service.remainingCardCount(DeckKind.FULL));

        SpreadSession exactSession = service.startSpread(DeckKind.MAJOR_ARCANA, SpreadSize.THREE);
        Assertions.assertFalse(exactSession.hasAutoShuffled());
        Assertions.assertEquals(3, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
        drawAll(exactSession);
        Assertions.assertEquals(0, service.remainingCardCount(DeckKind.MAJOR_ARCANA));

        int fullRemainingBefore = service.remainingCardCount(DeckKind.FULL);
        SpreadSession overflowSession = service.startSpread(DeckKind.MAJOR_ARCANA, SpreadSize.THREE);
        Assertions.assertTrue(overflowSession.hasAutoShuffled());
        Assertions.assertEquals(22, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
        Assertions.assertEquals(fullRemainingBefore, service.remainingCardCount(DeckKind.FULL));
    }

    @Test
    void fullDeckThreeCardSpreadAutoReshufflesOnlyFullDeckWhenShortOfCards() {
        TarotService service = service(43L);
        for (int spreadIndex = 0; spreadIndex < 25; spreadIndex++) {
            drawAndComplete(service, DeckKind.FULL, SpreadSize.THREE);
        }
        drawAndComplete(service, DeckKind.FULL, SpreadSize.ONE);
        drawAndComplete(service, DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
        Assertions.assertEquals(2, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertEquals(21, service.remainingCardCount(DeckKind.MAJOR_ARCANA));

        SpreadSession session = service.startSpread(DeckKind.FULL, SpreadSize.THREE);

        Assertions.assertTrue(session.hasAutoShuffled());
        Assertions.assertEquals(78, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertEquals(21, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
        List<Card> cards = drawAll(session);
        Assertions.assertEquals(3, new HashSet<>(cards).size());
        Assertions.assertEquals(75, service.remainingCardCount(DeckKind.FULL));
    }

    @Test
    void resetDecksRestoresBothDecksAndClearsDiscards() {
        TarotService service = service(11L);
        drawAndComplete(service, DeckKind.FULL, SpreadSize.THREE);
        drawAndComplete(service, DeckKind.FULL, SpreadSize.THREE);
        drawAndComplete(service, DeckKind.MAJOR_ARCANA, SpreadSize.THREE);
        drawAndComplete(service, DeckKind.MAJOR_ARCANA, SpreadSize.THREE);

        service.resetDecks();

        Set<Card> full = new HashSet<>();
        for (int spreadIndex = 0; spreadIndex < 26; spreadIndex++) {
            full.addAll(drawAndComplete(service, DeckKind.FULL, SpreadSize.THREE).cards());
        }
        Assertions.assertEquals(78, full.size());

        Set<Card> major = new HashSet<>();
        for (int cardIndex = 0; cardIndex < 22; cardIndex++) {
            major.addAll(drawAndComplete(service, DeckKind.MAJOR_ARCANA, SpreadSize.ONE).cards());
        }
        Assertions.assertEquals(22, major.size());
    }

    @Test
    void singleCardSpreadUsesDeckSpecificPrediction() {
        TarotService service = service(5L);

        Reading full = drawAndComplete(service, DeckKind.FULL, SpreadSize.ONE);
        Reading major = drawAndComplete(service, DeckKind.MAJOR_ARCANA, SpreadSize.ONE);

        int fullId = full.cards().getFirst().id();
        Assertions.assertEquals(CATALOG.cardName(fullId), full.cardsText());
        Assertions.assertEquals(CATALOG.prediction(fullId), full.prediction());
        int majorId = major.cards().getFirst().id();
        Assertions.assertEquals(CATALOG.cardName(majorId), major.cardsText());
        Assertions.assertEquals(CATALOG.majorPrediction(majorId), major.prediction());
    }

    @Test
    void majorArcanaSpreadDrawsOnlyMajorArcana() {
        TarotService service = service(29L);

        SpreadSession session = service.startSpread(DeckKind.MAJOR_ARCANA, SpreadSize.THREE);
        for (int clickIndex = 0; clickIndex < 3; clickIndex++) {
            Assertions.assertInstanceOf(MajorArcana.class, session.drawNext());
        }
        Assertions.assertEquals(3, session.complete().cards().size());
        Assertions.assertEquals(19, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
    }

    @Test
    void questionSessionDrawsOnClickFromFullDeckAndFormatsAnswer() {
        TarotService service = service(13L);
        SpreadSession session = service.startQuestion("  Будет ли успех?  ", RUSSIAN);

        Assertions.assertEquals(DeckKind.FULL, session.deckKind());
        Assertions.assertTrue(session.isQuestion());
        Assertions.assertEquals(1, session.totalPositions());
        Assertions.assertEquals(1, session.remainingChoices());
        Assertions.assertEquals("Будет ли успех?", session.question().orElseThrow());
        Assertions.assertFalse(session.hasAutoShuffled());
        Assertions.assertEquals(78, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertThrows(IllegalStateException.class, session::complete);

        Card card = session.drawNext();
        Reading reading = session.complete();

        Assertions.assertEquals(List.of(card), reading.cards());
        Assertions.assertEquals(CATALOG.cardName(card.id()), reading.cardsText());
        Assertions.assertEquals(
                "На вопрос \"Будет ли успех?\" карты отвечают: " + CATALOG.userPrediction(card.id()),
                reading.prediction()
        );
        Assertions.assertEquals(77, service.remainingCardCount(DeckKind.FULL));
    }

    @Test
    void questionIsAnsweredBySingleCardFromFullDeck() {
        TarotService service = service(13L);
        Set<Card> asked = new HashSet<>();
        for (int drawIndex = 0; drawIndex < 78; drawIndex++) {
            SpreadSession session = service.startQuestion("Будет ли успех?", RUSSIAN);
            Card card = session.drawNext();
            asked.add(card);
            Reading reading = session.complete();
            Assertions.assertEquals(1, reading.cards().size());
            Assertions.assertEquals(CATALOG.cardName(card.id()), reading.cardsText());
            Assertions.assertEquals(
                    "На вопрос \"Будет ли успех?\" карты отвечают: " + CATALOG.userPrediction(card.id()),
                    reading.prediction()
            );
        }
        Assertions.assertEquals(78, asked.size());
        Assertions.assertTrue(asked.stream().anyMatch(MinorArcana.class::isInstance));
    }

    @Test
    void questionAnswerUsesLanguageProvidedAtLaunch() {
        TarotService service = service(13L);
        Messages english = new Messages(InterfaceLanguage.EN);

        Reading englishReading = askAndComplete(service, "Will it succeed?", english);
        Card englishCard = englishReading.cards().getFirst();
        Assertions.assertEquals(
                "For the question \"Will it succeed?\" the cards answer: " + CATALOG.userPrediction(englishCard.id()),
                englishReading.prediction()
        );

        Reading russianReading = askAndComplete(service, "Будет ли успех?", RUSSIAN);
        Card russianCard = russianReading.cards().getFirst();
        Assertions.assertEquals(
                "На вопрос \"Будет ли успех?\" карты отвечают: " + CATALOG.userPrediction(russianCard.id()),
                russianReading.prediction()
        );
    }

    @Test
    void emptyOrNullQuestionIsRejectedAndDoesNotTouchDeck() {
        TarotService service = service(13L);

        Assertions.assertThrows(IllegalArgumentException.class, () -> service.startQuestion(null, RUSSIAN));
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.startQuestion("", RUSSIAN));
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.startQuestion("   ", RUSSIAN));
        Assertions.assertEquals(78, service.remainingCardCount(DeckKind.FULL));
    }

    @Test
    void questionIsTrimmedAndLimitedToMaximumLength() {
        TarotService service = service(13L);
        String longQuestion = "ж".repeat(QuestionText.MAX_LENGTH + 20);

        SpreadSession session = service.startQuestion("  " + longQuestion + "  ", RUSSIAN);
        String expectedQuestion = longQuestion.substring(0, QuestionText.MAX_LENGTH);
        Assertions.assertEquals(expectedQuestion, session.question().orElseThrow());
        Card card = session.drawNext();

        Reading reading = session.complete();

        Assertions.assertEquals(
                "На вопрос \"" + expectedQuestion + "\" карты отвечают: " + CATALOG.userPrediction(card.id()),
                reading.prediction()
        );
    }

    @Test
    void questionAutoReshufflesOnlyFullDeckWhenEmpty() {
        TarotService service = service(31L);
        for (int drawIndex = 0; drawIndex < 78; drawIndex++) {
            drawAndComplete(service, DeckKind.FULL, SpreadSize.ONE);
        }
        drawAndComplete(service, DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
        Assertions.assertEquals(0, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertEquals(21, service.remainingCardCount(DeckKind.MAJOR_ARCANA));

        SpreadSession session = service.startQuestion("Будет ли успех?", RUSSIAN);

        Assertions.assertTrue(session.hasAutoShuffled());
        Assertions.assertEquals(78, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertEquals(21, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
        session.drawNext();
        Assertions.assertEquals(77, service.remainingCardCount(DeckKind.FULL));
    }

    @Test
    void newSessionLeavesAlreadyDrawnCardsConsumed() {
        TarotService service = service(37L);
        SpreadSession first = service.startSpread(DeckKind.FULL, SpreadSize.THREE);
        Card alreadyDrawn = first.drawNext();
        Assertions.assertEquals(77, service.remainingCardCount(DeckKind.FULL));

        SpreadSession second = service.startSpread(DeckKind.FULL, SpreadSize.THREE);

        Assertions.assertFalse(second.hasAutoShuffled());
        Assertions.assertEquals(77, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertTrue(second.drawnCards().isEmpty());
        List<Card> secondCards = drawAll(second);
        Assertions.assertEquals(3, secondCards.size());
        Assertions.assertFalse(secondCards.contains(alreadyDrawn));
        Assertions.assertEquals(74, service.remainingCardCount(DeckKind.FULL));

        SpreadSession question = service.startQuestion("Что дальше?", RUSSIAN);
        Assertions.assertEquals(1, question.remainingChoices());
        Assertions.assertEquals(74, service.remainingCardCount(DeckKind.FULL));
        question.drawNext();
        Assertions.assertEquals(73, service.remainingCardCount(DeckKind.FULL));
    }

    @Test
    void reportsRemainingAndTotalCardCountsForBothDecks() {
        TarotService service = service(17L);

        Assertions.assertEquals(78, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertEquals(78, service.totalCardCount(DeckKind.FULL));
        Assertions.assertEquals(22, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
        Assertions.assertEquals(22, service.totalCardCount(DeckKind.MAJOR_ARCANA));

        SpreadSession three = service.startSpread(DeckKind.FULL, SpreadSize.THREE);
        Assertions.assertEquals(78, service.remainingCardCount(DeckKind.FULL));
        drawAll(three);
        Assertions.assertEquals(75, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertEquals(22, service.remainingCardCount(DeckKind.MAJOR_ARCANA));

        SpreadSession major = service.startSpread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
        major.drawNext();
        Assertions.assertEquals(21, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
        Assertions.assertEquals(75, service.remainingCardCount(DeckKind.FULL));

        SpreadSession question = service.startQuestion("Будет ли успех?", RUSSIAN);
        question.drawNext();
        Assertions.assertEquals(74, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertEquals(78, service.totalCardCount(DeckKind.FULL));
        Assertions.assertEquals(22, service.totalCardCount(DeckKind.MAJOR_ARCANA));
    }

    @Test
    void resetDecksRestoresRemainingCountsForBothDecks() {
        TarotService service = service(19L);
        drawAll(service.startSpread(DeckKind.FULL, SpreadSize.THREE));
        drawAll(service.startSpread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE));

        service.resetDecks();

        Assertions.assertEquals(78, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertEquals(22, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
    }

    @Test
    void exposesCardNameFromCatalog() {
        TarotService service = service(41L);
        SpreadSession session = service.startSpread(DeckKind.FULL, SpreadSize.ONE);
        Card card = session.drawNext();

        Assertions.assertEquals(CATALOG.cardName(card.id()), service.cardName(card));
        Assertions.assertThrows(NullPointerException.class, () -> service.cardName(null));
    }

    @Test
    void rejectsNullArguments() {
        Assertions.assertThrows(NullPointerException.class, () -> new TarotService(null, new Random(1L)));
        Assertions.assertThrows(NullPointerException.class, () -> new TarotService(catalog(), null));
        TarotService service = service(1L);
        Assertions.assertThrows(NullPointerException.class, () -> service.startSpread(null, SpreadSize.ONE));
        Assertions.assertThrows(NullPointerException.class, () -> service.startSpread(DeckKind.FULL, null));
        Assertions.assertThrows(NullPointerException.class, () -> service.startQuestion("question", null));
        Assertions.assertThrows(NullPointerException.class, () -> service.remainingCardCount(null));
        Assertions.assertThrows(NullPointerException.class, () -> service.totalCardCount(null));
    }

    private static Reading drawAndComplete(TarotService service, DeckKind kind, SpreadSize size) {
        SpreadSession session = service.startSpread(kind, size);
        drawAll(session);
        return session.complete();
    }

    private static Reading askAndComplete(TarotService service, String question, Messages messages) {
        SpreadSession session = service.startQuestion(question, messages);
        drawAll(session);
        return session.complete();
    }

    private static List<Card> drawAll(SpreadSession session) {
        ArrayList<Card> cards = new ArrayList<>(session.totalPositions());
        while (!session.isComplete()) {
            cards.add(session.drawNext());
        }
        return List.copyOf(cards);
    }

    private static TarotService service(long seed) {
        return new TarotService(catalog(), new Random(seed));
    }

    private static TarotCatalog catalog() {
        return CATALOG;
    }
}

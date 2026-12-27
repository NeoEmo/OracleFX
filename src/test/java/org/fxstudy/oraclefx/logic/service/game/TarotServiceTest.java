package org.fxstudy.oraclefx.logic.service.game;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;
import java.util.Optional;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.card.MajorArcana;
import org.fxstudy.oraclefx.logic.model.card.MinorArcana;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.DailyPredictionVariant;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.prediction.VariantIndices;
import org.fxstudy.oraclefx.logic.model.spread.SpreadSession;
import org.fxstudy.oraclefx.logic.service.content.ReadingRegistry;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBinding;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBindings;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TarotServiceTest {
    private static final TarotCatalog RUSSIAN_CATALOG = TarotCatalog.standard(InterfaceLanguage.RU);
    private static final TarotCatalog ENGLISH_CATALOG = TarotCatalog.standard(InterfaceLanguage.EN);
    private static final Messages RUSSIAN = new Messages(InterfaceLanguage.RU);
    private static final Messages ENGLISH = new Messages(InterfaceLanguage.EN);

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
    void seededServicesProduceSameReadingsAndPredictionVariants() {
        TarotService first = service(42L);
        TarotService second = service(42L);

        for (int spreadIndex = 0; spreadIndex < 5; spreadIndex++) {
            Reading firstThree = drawAndComplete(first, DeckKind.FULL, SpreadSize.THREE);
            Reading secondThree = drawAndComplete(second, DeckKind.FULL, SpreadSize.THREE);
            Assertions.assertEquals(firstThree, secondThree);

            Reading firstFull = drawAndComplete(first, DeckKind.FULL, SpreadSize.ONE);
            Reading secondFull = drawAndComplete(second, DeckKind.FULL, SpreadSize.ONE);
            Assertions.assertEquals(firstFull, secondFull);

            Reading firstMajor = drawAndComplete(first, DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
            Reading secondMajor = drawAndComplete(second, DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
            Assertions.assertEquals(firstMajor, secondMajor);

            String question = "Будет ли успех?";
            Reading firstQuestion = askAndComplete(first, question, RUSSIAN);
            Reading secondQuestion = askAndComplete(second, question, RUSSIAN);
            Assertions.assertEquals(firstQuestion, secondQuestion);
        }
    }

    @Test
    void startReadingRoutesDailyAndThreeCardForBothDecks() {
        Assertions.assertEquals(
                drawAndComplete(service(11L), DeckKind.FULL, SpreadSize.ONE),
                completeReading(service(11L).startReading(ReadingId.DAILY, DeckKind.FULL))
        );
        Assertions.assertEquals(
                drawAndComplete(service(11L), DeckKind.MAJOR_ARCANA, SpreadSize.ONE),
                completeReading(service(11L).startReading(ReadingId.DAILY, DeckKind.MAJOR_ARCANA))
        );
        Assertions.assertEquals(
                drawAndComplete(service(11L), DeckKind.FULL, SpreadSize.THREE),
                completeReading(service(11L).startReading(ReadingId.THREE_CARD, DeckKind.FULL))
        );
        Assertions.assertEquals(
                drawAndComplete(service(11L), DeckKind.MAJOR_ARCANA, SpreadSize.THREE),
                completeReading(service(11L).startReading(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA))
        );

        SpreadSession daily = service(5L).startReading(ReadingId.DAILY, DeckKind.MAJOR_ARCANA);
        Assertions.assertEquals(DeckKind.MAJOR_ARCANA, daily.deckKind());
        Assertions.assertEquals(1, daily.totalPositions());
        Assertions.assertFalse(daily.isQuestion());
        SpreadSession three = service(5L).startReading(ReadingId.THREE_CARD, DeckKind.FULL);
        Assertions.assertEquals(3, three.totalPositions());
        Assertions.assertFalse(three.isQuestion());
    }

    @Test
    void defaultButtonBindingsRouteAllFourSlotsThroughRegistry() {
        for (ReadingButtonBinding binding : ReadingButtonBindings.defaults().all()) {
            SpreadSession session = service(17L).startReading(binding.readingId(), binding.deckKind());
            Assertions.assertEquals(binding.deckKind(), session.deckKind());
            Assertions.assertEquals(
                    ReadingRegistry.standard().require(binding.readingId()).cardCount(),
                    session.totalPositions()
            );
        }
    }

    @Test
    void startReadingRejectsNullArguments() {
        TarotService service = service(1L);
        Assertions.assertThrows(NullPointerException.class, () -> service.startReading(null, DeckKind.FULL));
        Assertions.assertThrows(NullPointerException.class, () -> service.startReading(ReadingId.DAILY, null));
    }

    private static Reading completeReading(SpreadSession session) {
        drawAll(session);
        return session.complete();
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
                    .map(card -> RUSSIAN_CATALOG.cardName(card.id()))
                    .collect(Collectors.joining("\n\n")),
                reading.cardsText()
        );
        String[] lines = reading.prediction().split("\n\n", -1);
        Assertions.assertEquals(3, lines.length);
        assertInVariants(lines[0], RUSSIAN_CATALOG.predictionX3Variants(firstCard.id(), 0));
        assertInVariants(lines[1], RUSSIAN_CATALOG.predictionX3Variants(secondCard.id(), 1));
        assertInVariants(lines[2], RUSSIAN_CATALOG.predictionX3Variants(thirdCard.id(), 2));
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
    void singleCardSpreadUsesUnifiedDailyPredictionForBothDecks() {
        TarotService service = service(5L);

        Reading full = drawAndComplete(service, DeckKind.FULL, SpreadSize.ONE);
        Reading major = drawAndComplete(service, DeckKind.MAJOR_ARCANA, SpreadSize.ONE);

        int fullId = full.cards().getFirst().id();
        Assertions.assertEquals(RUSSIAN_CATALOG.cardName(fullId), full.cardsText());
        assertDailyPrediction(full.prediction(), RUSSIAN, RUSSIAN_CATALOG, fullId, full.variantIndices().at(0));
        int majorId = major.cards().getFirst().id();
        Assertions.assertTrue(majorId < 22);
        Assertions.assertEquals(RUSSIAN_CATALOG.cardName(majorId), major.cardsText());
        assertDailyPrediction(major.prediction(), RUSSIAN, RUSSIAN_CATALOG, majorId, major.variantIndices().at(0));
    }

    @Test
    void dailyReadingRendersFiveLocalizedSectionsCleanlyForBothDecksAndLanguages() {
        for (DeckKind deckKind : DeckKind.values()) {
            for (InterfaceLanguage language : InterfaceLanguage.values()) {
                TarotService service = service(17L, language);
                Reading reading = drawAndComplete(service, deckKind, SpreadSize.ONE);
                Card card = reading.cards().getFirst();
                Messages messages = new Messages(language);
                TarotCatalog catalog = language == InterfaceLanguage.RU ? RUSSIAN_CATALOG : ENGLISH_CATALOG;
                DailyPredictionVariant variant = catalog.dailyPrediction(card.id(), reading.variantIndices().at(0));
                Assertions.assertEquals(messages.dailyPrediction(variant), reading.prediction());
                Assertions.assertTrue(reading
                    .prediction()
                    .contains(messages.dailyEnergyLabel() + ": " + variant.energy())
                );
                Assertions.assertTrue(reading
                    .prediction()
                    .contains(messages.dailyAttentionLabel() + ": " + variant.attention())
                );
                Assertions.assertTrue(reading
                    .prediction()
                    .contains(messages.dailyAdviceLabel() + ": " + variant.advice())
                );
                Assertions.assertTrue(reading
                    .prediction()
                    .contains(messages.dailyPossibilitiesLabel() + ": " + variant.possibilities())
                );
                Assertions.assertTrue(reading
                    .prediction()
                    .contains(messages.dailyLessonLabel() + ": " + variant.lesson())
                );
                Assertions.assertFalse(variant.energy().startsWith("·"));
            }
        }
    }

    private static TarotService service(long seed, InterfaceLanguage language) {
        return new TarotService(new Random(seed), language);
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
        Assertions.assertEquals(RUSSIAN_CATALOG.cardName(card.id()), reading.cardsText());
        assertQuestionAnswer(reading, "Будет ли успех?", RUSSIAN, RUSSIAN_CATALOG);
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
            Assertions.assertEquals(RUSSIAN_CATALOG.cardName(card.id()), reading.cardsText());
            assertQuestionAnswer(reading, "Будет ли успех?", RUSSIAN, RUSSIAN_CATALOG);
        }
        Assertions.assertEquals(78, asked.size());
        Assertions.assertTrue(asked.stream().anyMatch(MinorArcana.class::isInstance));
    }

    @Test
    void questionAnswerUsesLanguageProvidedAtLaunch() {
        TarotService service = service(13L);

        Reading englishReading = askAndComplete(service, "Will it succeed?", ENGLISH);
        Card englishCard = englishReading.cards().getFirst();
        Assertions.assertEquals(ENGLISH_CATALOG.cardName(englishCard.id()), englishReading.cardsText());
        assertQuestionAnswer(englishReading, "Will it succeed?", ENGLISH, ENGLISH_CATALOG);
        Assertions.assertTrue(englishReading
            .prediction()
            .startsWith("For the question \"Will it succeed?\" the cards answer: ")
        );

        Reading russianReading = askAndComplete(service, "Будет ли успех?", RUSSIAN);
        Card russianCard = russianReading.cards().getFirst();
        Assertions.assertEquals(RUSSIAN_CATALOG.cardName(russianCard.id()), russianReading.cardsText());
        assertQuestionAnswer(russianReading, "Будет ли успех?", RUSSIAN, RUSSIAN_CATALOG);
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

        Assertions.assertEquals(RUSSIAN_CATALOG.cardName(card.id()), reading.cardsText());
        assertQuestionAnswer(reading, expectedQuestion, RUSSIAN, RUSSIAN_CATALOG);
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

        Assertions.assertEquals(RUSSIAN_CATALOG.cardName(card.id()), service.cardName(card));
        Assertions.assertThrows(NullPointerException.class, () -> service.cardName(null));
    }

    @Test
    void scriptedRandomChoosesExactVariantsForEveryMode() {
        ScriptedRandom fullRandom = new ScriptedRandom(101L);
        TarotService fullService = new TarotService(RUSSIAN_CATALOG, fullRandom);
        fullRandom.script(2);
        SpreadSession fullSession = fullService.startSpread(DeckKind.FULL, SpreadSize.ONE);
        Card fullCard = fullSession.drawNext();
        Reading fullReading = fullSession.complete();
        assertDailyPrediction(fullReading.prediction(), RUSSIAN, RUSSIAN_CATALOG, fullCard.id(), 2);
        Assertions.assertEquals(VariantIndices.of(2), fullReading.variantIndices());
        Assertions.assertEquals(1, fullRandom.consumed());

        ScriptedRandom majorRandom = new ScriptedRandom(102L);
        TarotService majorService = new TarotService(RUSSIAN_CATALOG, majorRandom);
        majorRandom.script(1);
        SpreadSession majorSession = majorService.startSpread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
        Card majorCard = majorSession.drawNext();
        Reading majorReading = majorSession.complete();
        assertDailyPrediction(majorReading.prediction(), RUSSIAN, RUSSIAN_CATALOG, majorCard.id(), 1);
        Assertions.assertEquals(VariantIndices.of(1), majorReading.variantIndices());
        Assertions.assertEquals(1, majorRandom.consumed());

        ScriptedRandom questionRandom = new ScriptedRandom(103L);
        TarotService questionService = new TarotService(RUSSIAN_CATALOG, questionRandom);
        questionRandom.script(2);
        SpreadSession questionSession = questionService.startQuestion("Будет ли успех?", RUSSIAN);
        Card questionCard = questionSession.drawNext();
        Reading questionReading = questionSession.complete();
        Assertions.assertEquals(
                "На вопрос \"Будет ли успех?\" карты отвечают: " + RUSSIAN_CATALOG
                    .userPredictionVariants(questionCard.id())
                    .get(2),
                questionReading.prediction()
        );
        Assertions.assertEquals(1, questionRandom.consumed());

        ScriptedRandom threeRandom = new ScriptedRandom(104L);
        TarotService threeService = new TarotService(RUSSIAN_CATALOG, threeRandom);
        threeRandom.script(2, 0, 1);
        SpreadSession threeSession = threeService.startSpread(DeckKind.FULL, SpreadSize.THREE);
        Card pastCard = threeSession.drawNext();
        Card presentCard = threeSession.drawNext();
        Card futureCard = threeSession.drawNext();
        Reading threeReading = threeSession.complete();
        Assertions.assertEquals(
                        RUSSIAN_CATALOG.predictionX3Variants(pastCard.id(), 0).get(2)
                + "\n\n"
                + RUSSIAN_CATALOG.predictionX3Variants(presentCard.id(), 1).get(0)
                + "\n\n"
                + RUSSIAN_CATALOG.predictionX3Variants(futureCard.id(), 2).get(1),
                threeReading.prediction()
        );
        Assertions.assertEquals(3, threeRandom.consumed());
    }

    @Test
    void randomSelectionStaysWithinAllowedVariantsAcrossSeeds() {
        Set<String> pickedFullOne = new LinkedHashSet<>();
        for (long seed = 0; seed < 100; seed++) {
            TarotService service = service(seed);

            Reading full = drawAndComplete(service, DeckKind.FULL, SpreadSize.ONE);
            int fullId = full.cards().getFirst().id();
            assertDailyPrediction(full.prediction(), RUSSIAN, RUSSIAN_CATALOG, fullId, full.variantIndices().at(0));
            pickedFullOne.add(full.prediction());

            Reading major = drawAndComplete(service, DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
            int majorId = major.cards().getFirst().id();
            assertDailyPrediction(major.prediction(), RUSSIAN, RUSSIAN_CATALOG, majorId, major.variantIndices().at(0));

            Reading three = drawAndComplete(service, DeckKind.FULL, SpreadSize.THREE);
            String[] lines = three.prediction().split("\n\n", -1);
            Assertions.assertEquals(3, lines.length);
            for (SpreadPosition position : SpreadPosition.values()) {
                Card card = three.cards().get(position.index());
                assertInVariants(
                        lines[position.index()],
                        RUSSIAN_CATALOG.predictionX3Variants(card.id(), position.index())
                );
            }

            Reading question = askAndComplete(service, "Будет ли успех?", RUSSIAN);
            assertQuestionAnswer(question, "Будет ли успех?", RUSSIAN, RUSSIAN_CATALOG);
        }
        Assertions.assertTrue(pickedFullOne.size() > 1, "Разные seed должны давать разные варианты");
    }

    @Test
    void languageSwitchSelectsLocalizedCatalogAndQuestionUsesMessagesLanguage() {
        ScriptedRandom random = new ScriptedRandom(105L);
        TarotService service = new TarotService(RUSSIAN_CATALOG, ENGLISH_CATALOG, InterfaceLanguage.RU, random);
        Assertions.assertEquals(InterfaceLanguage.RU, service.language());
        Assertions.assertEquals(RUSSIAN_CATALOG.cardName(0), service.cardName(DeckKind.FULL.buildCards().getFirst()));

        service.setLanguage(InterfaceLanguage.EN);
        Assertions.assertEquals(InterfaceLanguage.EN, service.language());
        Assertions.assertEquals(ENGLISH_CATALOG.cardName(0), service.cardName(DeckKind.FULL.buildCards().getFirst()));

        random.script(1);
        SpreadSession englishSession = service.startSpread(DeckKind.FULL, SpreadSize.ONE);
        Card englishCard = englishSession.drawNext();
        Reading englishReading = englishSession.complete();
        Assertions.assertEquals(ENGLISH_CATALOG.cardName(englishCard.id()), englishReading.cardsText());
        assertDailyPrediction(englishReading.prediction(), ENGLISH, ENGLISH_CATALOG, englishCard.id(), 1);
        Assertions.assertEquals(1, random.consumed());

        random.script(0);
        SpreadSession russianQuestionSession = service.startQuestion("Будет ли успех?", RUSSIAN);
        Card russianQuestionCard = russianQuestionSession.drawNext();
        Reading russianQuestionReading = russianQuestionSession.complete();
        Assertions.assertEquals(RUSSIAN_CATALOG.cardName(russianQuestionCard.id()), russianQuestionReading.cardsText());
        Assertions.assertEquals(
                "На вопрос \"Будет ли успех?\" карты отвечают: "
                + RUSSIAN_CATALOG.userPredictionVariants(russianQuestionCard.id()).get(0),
                russianQuestionReading.prediction()
        );

        random.script(2);
        SpreadSession englishQuestionSession = service.startQuestion("Will it succeed?", ENGLISH);
        Card englishQuestionCard = englishQuestionSession.drawNext();
        Reading englishQuestionReading = englishQuestionSession.complete();
        Assertions.assertEquals(ENGLISH_CATALOG.cardName(englishQuestionCard.id()), englishQuestionReading.cardsText());
        Assertions.assertEquals(
                "For the question \"Will it succeed?\" the cards answer: "
                + ENGLISH_CATALOG.userPredictionVariants(englishQuestionCard.id()).get(2),
                englishQuestionReading.prediction()
        );

        service.setLanguage(InterfaceLanguage.RU);
        random.script(2);
        SpreadSession russianMajorSession = service.startSpread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
        Card russianMajorCard = russianMajorSession.drawNext();
        Reading russianMajorReading = russianMajorSession.complete();
        Assertions.assertEquals(RUSSIAN_CATALOG.cardName(russianMajorCard.id()), russianMajorReading.cardsText());
        assertDailyPrediction(russianMajorReading.prediction(), RUSSIAN, RUSSIAN_CATALOG, russianMajorCard.id(), 2);
    }

    @Test
    void explicitCatalogConstructorsSupportLanguageSelection() {
        TarotService languageConstructor = new TarotService(new Random(1L), InterfaceLanguage.EN);
        Assertions.assertEquals(InterfaceLanguage.EN, languageConstructor.language());
        Assertions.assertEquals(
                ENGLISH_CATALOG.cardName(0),
                languageConstructor.cardName(DeckKind.FULL.buildCards().getFirst())
        );

        TarotService bilingual = new TarotService(RUSSIAN_CATALOG, ENGLISH_CATALOG, new Random(1L));
        bilingual.setLanguage(InterfaceLanguage.EN);
        Assertions.assertEquals(ENGLISH_CATALOG.cardName(0), bilingual.cardName(DeckKind.FULL.buildCards().getFirst()));

        TarotService fromMap = new TarotService(
                Map.of(InterfaceLanguage.RU, RUSSIAN_CATALOG, InterfaceLanguage.EN, ENGLISH_CATALOG),
                InterfaceLanguage.EN,
                new Random(1L)
        );
        Assertions.assertEquals(InterfaceLanguage.EN, fromMap.language());
        Assertions.assertEquals(ENGLISH_CATALOG.cardName(0), fromMap.cardName(DeckKind.FULL.buildCards().getFirst()));
        Assertions.assertThrows(NullPointerException.class, () -> new TarotService(
                Map.of(InterfaceLanguage.RU, RUSSIAN_CATALOG),
                InterfaceLanguage.RU,
                new Random(1L)
        ));
    }

    @Test
    void relocalizeCompletedDailyFullDeckReadingPreservesCardsAndVariantIndex() {
        ScriptedRandom random = new ScriptedRandom(201L);
        TarotService service = new TarotService(RUSSIAN_CATALOG, ENGLISH_CATALOG, InterfaceLanguage.RU, random);
        random.script(2);
        SpreadSession session = service.startSpread(DeckKind.FULL, SpreadSize.ONE);
        Card card = session.drawNext();
        Reading russianReading = session.complete();

        Assertions.assertEquals(VariantIndices.of(2), russianReading.variantIndices());
        assertDailyPrediction(russianReading.prediction(), RUSSIAN, RUSSIAN_CATALOG, card.id(), 2);
        Assertions.assertEquals(1, random.consumed());

        service.setLanguage(InterfaceLanguage.EN);
        Reading englishReading = service.relocalize(session, ENGLISH).orElseThrow();

        Assertions.assertEquals(russianReading.cards(), englishReading.cards());
        Assertions.assertEquals(VariantIndices.of(2), englishReading.variantIndices());
        Assertions.assertEquals(ENGLISH_CATALOG.cardName(card.id()), englishReading.cardsText());
        assertDailyPrediction(englishReading.prediction(), ENGLISH, ENGLISH_CATALOG, card.id(), 2);
        Assertions.assertEquals(1, random.consumed());
        Assertions.assertSame(englishReading, session.complete());
    }

    @Test
    void relocalizeCompletedDailyMajorDeckReadingPreservesVariantIndexAndUsesSameDailyText() {
        ScriptedRandom random = new ScriptedRandom(202L);
        TarotService service = new TarotService(RUSSIAN_CATALOG, ENGLISH_CATALOG, InterfaceLanguage.RU, random);
        random.script(1);
        SpreadSession session = service.startSpread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
        Card card = session.drawNext();
        Reading russianReading = session.complete();

        Assertions.assertEquals(VariantIndices.of(1), russianReading.variantIndices());
        assertDailyPrediction(russianReading.prediction(), RUSSIAN, RUSSIAN_CATALOG, card.id(), 1);

        service.setLanguage(InterfaceLanguage.EN);
        Reading englishReading = service.relocalize(session, ENGLISH).orElseThrow();

        Assertions.assertEquals(russianReading.cards(), englishReading.cards());
        Assertions.assertEquals(VariantIndices.of(1), englishReading.variantIndices());
        Assertions.assertEquals(ENGLISH_CATALOG.cardName(card.id()), englishReading.cardsText());
        assertDailyPrediction(englishReading.prediction(), ENGLISH, ENGLISH_CATALOG, card.id(), 1);
        Assertions.assertEquals(card.id(), englishReading.cards().getFirst().id());
        Assertions.assertEquals(1, random.consumed());
    }

    @Test
    void relocalizeCompletedThreeCardReadingPreservesIndependentVariantIndices() {
        ScriptedRandom random = new ScriptedRandom(203L);
        TarotService service = new TarotService(RUSSIAN_CATALOG, ENGLISH_CATALOG, InterfaceLanguage.RU, random);
        random.script(2, 0, 1);
        SpreadSession session = service.startSpread(DeckKind.FULL, SpreadSize.THREE);
        Card pastCard = session.drawNext();
        Card presentCard = session.drawNext();
        Card futureCard = session.drawNext();
        Reading russianReading = session.complete();

        Assertions.assertEquals(VariantIndices.of(2, 0, 1), russianReading.variantIndices());
        Assertions.assertEquals(
                        RUSSIAN_CATALOG.predictionX3Variants(pastCard.id(), 0).get(2)
                + "\n\n"
                + RUSSIAN_CATALOG.predictionX3Variants(presentCard.id(), 1).get(0)
                + "\n\n"
                + RUSSIAN_CATALOG.predictionX3Variants(futureCard.id(), 2).get(1),
                russianReading.prediction()
        );

        service.setLanguage(InterfaceLanguage.EN);
        Reading englishReading = service.relocalize(session, ENGLISH).orElseThrow();

        Assertions.assertEquals(russianReading.cards(), englishReading.cards());
        Assertions.assertEquals(VariantIndices.of(2, 0, 1), englishReading.variantIndices());
        Assertions.assertEquals(
                        ENGLISH_CATALOG.cardName(pastCard.id())
                + "\n\n"
                + ENGLISH_CATALOG.cardName(presentCard.id())
                + "\n\n"
                + ENGLISH_CATALOG.cardName(futureCard.id()),
                englishReading.cardsText()
        );
        Assertions.assertEquals(
                        ENGLISH_CATALOG.predictionX3Variants(pastCard.id(), 0).get(2)
                + "\n\n"
                + ENGLISH_CATALOG.predictionX3Variants(presentCard.id(), 1).get(0)
                + "\n\n"
                + ENGLISH_CATALOG.predictionX3Variants(futureCard.id(), 2).get(1),
                englishReading.prediction()
        );
        Assertions.assertEquals(3, random.consumed());
    }

    @Test
    void relocalizeCompletedQuestionUsesNewWrapperAndSameVariantIndex() {
        ScriptedRandom random = new ScriptedRandom(204L);
        TarotService service = new TarotService(RUSSIAN_CATALOG, ENGLISH_CATALOG, InterfaceLanguage.RU, random);
        String question = "Будет ли успех?";
        random.script(1);
        SpreadSession session = service.startQuestion(question, RUSSIAN);
        Card card = session.drawNext();
        Reading russianReading = session.complete();

        Assertions.assertEquals(VariantIndices.of(1), russianReading.variantIndices());
        Assertions.assertEquals(
                RUSSIAN.questionAnswer(question, RUSSIAN_CATALOG.userPredictionVariants(card.id()).get(1)),
                russianReading.prediction()
        );

        service.setLanguage(InterfaceLanguage.EN);
        Reading englishReading = service.relocalize(session, ENGLISH).orElseThrow();

        Assertions.assertEquals(russianReading.cards(), englishReading.cards());
        Assertions.assertEquals(VariantIndices.of(1), englishReading.variantIndices());
        Assertions.assertEquals(ENGLISH_CATALOG.cardName(card.id()), englishReading.cardsText());
        Assertions.assertEquals(
                ENGLISH.questionAnswer(question, ENGLISH_CATALOG.userPredictionVariants(card.id()).get(1)),
                englishReading.prediction()
        );
        Assertions.assertEquals(1, random.consumed());
    }

    @Test
    void questionAnswerUsesUserNameAndLanguageSwitchUpdatesTemplate() {
        ScriptedRandom random = new ScriptedRandom(206L);
        TarotService service = new TarotService(RUSSIAN_CATALOG, ENGLISH_CATALOG, InterfaceLanguage.RU, random);
        String question = "Будет ли успех?";
        Messages namedRussian = new Messages(InterfaceLanguage.RU, Optional.of("Анна"));
        Messages namedEnglish = new Messages(InterfaceLanguage.EN, Optional.of("Анна"));
        random.script(2);
        SpreadSession session = service.startQuestion(question, namedRussian);
        Card card = session.drawNext();
        Reading russianReading = session.complete();
        String userPrediction = RUSSIAN_CATALOG.userPredictionVariants(card.id()).get(2);

        Assertions.assertEquals(namedRussian.questionAnswer(question, userPrediction), russianReading.prediction());
        Assertions.assertTrue(russianReading.prediction().startsWith("Анна, на вопрос"));
        Assertions.assertFalse(russianReading.prediction().contains("{name}"));

        service.setLanguage(InterfaceLanguage.EN);
        Reading englishReading = service.relocalize(session, namedEnglish).orElseThrow();

        Assertions.assertEquals(
                namedEnglish.questionAnswer(question, ENGLISH_CATALOG.userPredictionVariants(card.id()).get(2)),
                englishReading.prediction()
        );
        Assertions.assertTrue(englishReading.prediction().startsWith("Анна, for the question"));
        Assertions.assertFalse(englishReading.prediction().contains("{name}"));
    }

    @Test
    void incompleteSpreadCompletesInNewLanguageAfterSwitch() {
        ScriptedRandom random = new ScriptedRandom(205L);
        TarotService service = new TarotService(RUSSIAN_CATALOG, ENGLISH_CATALOG, InterfaceLanguage.RU, random);
        random.script(2, 1, 0);
        SpreadSession session = service.startSpread(DeckKind.FULL, SpreadSize.THREE);
        Card firstCard = session.drawNext();

        service.setLanguage(InterfaceLanguage.EN);
        Assertions.assertTrue(service.relocalize(session, ENGLISH).isEmpty());
        Card secondCard = session.drawNext();
        Card thirdCard = session.drawNext();
        Reading reading = session.complete();

        Assertions.assertEquals(VariantIndices.of(2, 1, 0), reading.variantIndices());
        Assertions.assertEquals(
                        ENGLISH_CATALOG.cardName(firstCard.id())
                + "\n\n"
                + ENGLISH_CATALOG.cardName(secondCard.id())
                + "\n\n"
                + ENGLISH_CATALOG.cardName(thirdCard.id()),
                reading.cardsText()
        );
        Assertions.assertEquals(
                        ENGLISH_CATALOG.predictionX3Variants(firstCard.id(), 0).get(2)
                + "\n\n"
                + ENGLISH_CATALOG.predictionX3Variants(secondCard.id(), 1).get(1)
                + "\n\n"
                + ENGLISH_CATALOG.predictionX3Variants(thirdCard.id(), 2).get(0),
                reading.prediction()
        );
        Assertions.assertEquals(3, random.consumed());
    }

    @Test
    void incompleteQuestionCompletesWithNewLanguageWrapperAndCatalog() {
        ScriptedRandom random = new ScriptedRandom(206L);
        TarotService service = new TarotService(RUSSIAN_CATALOG, ENGLISH_CATALOG, InterfaceLanguage.RU, random);
        String question = "Будет ли успех?";
        random.script(2);
        SpreadSession session = service.startQuestion(question, RUSSIAN);

        service.setLanguage(InterfaceLanguage.EN);
        Assertions.assertTrue(service.relocalize(session, ENGLISH).isEmpty());
        Card card = session.drawNext();
        Reading reading = session.complete();

        Assertions.assertEquals(VariantIndices.of(2), reading.variantIndices());
        Assertions.assertEquals(ENGLISH_CATALOG.cardName(card.id()), reading.cardsText());
        Assertions.assertEquals(
                ENGLISH.questionAnswer(question, ENGLISH_CATALOG.userPredictionVariants(card.id()).get(2)),
                reading.prediction()
        );
        Assertions.assertEquals(1, random.consumed());
    }

    @Test
    void relocalizeIsObservableWithoutPriorSetLanguage() {
        ScriptedRandom random = new ScriptedRandom(208L);
        TarotService service = new TarotService(RUSSIAN_CATALOG, ENGLISH_CATALOG, InterfaceLanguage.RU, random);
        random.script(1);
        SpreadSession session = service.startSpread(DeckKind.FULL, SpreadSize.ONE);
        Card card = session.drawNext();
        Reading russianReading = session.complete();

        Reading englishReading = service.relocalize(session, ENGLISH).orElseThrow();

        Assertions.assertEquals(InterfaceLanguage.EN, service.language());
        Assertions.assertEquals(ENGLISH_CATALOG.cardName(card.id()), service.cardName(card));
        Assertions.assertEquals(VariantIndices.of(1), englishReading.variantIndices());
        assertDailyPrediction(englishReading.prediction(), ENGLISH, ENGLISH_CATALOG, card.id(), 1);
        Assertions.assertEquals(russianReading.cards(), englishReading.cards());
        Assertions.assertEquals(1, random.consumed());
    }

    @Test
    void relocalizeIncompleteSpreadAlsoUpdatesServiceLanguage() {
        ScriptedRandom random = new ScriptedRandom(209L);
        TarotService service = new TarotService(RUSSIAN_CATALOG, ENGLISH_CATALOG, InterfaceLanguage.RU, random);
        SpreadSession session = service.startSpread(DeckKind.FULL, SpreadSize.ONE);

        Assertions.assertTrue(service.relocalize(session, ENGLISH).isEmpty());

        Assertions.assertEquals(InterfaceLanguage.EN, service.language());
        Assertions.assertEquals(
                ENGLISH_CATALOG.cardName(DeckKind.FULL.buildCards().getFirst().id()),
                service.cardName(DeckKind.FULL.buildCards().getFirst())
        );
        Assertions.assertEquals(0, random.consumed());
    }

    @Test
    void relocalizeRejectsNullArguments() {
        ScriptedRandom random = new ScriptedRandom(207L);
        TarotService service = new TarotService(RUSSIAN_CATALOG, ENGLISH_CATALOG, InterfaceLanguage.RU, random);
        random.script(2);
        SpreadSession session = service.startSpread(DeckKind.FULL, SpreadSize.ONE);
        session.drawNext();
        session.complete();

        Assertions.assertThrows(NullPointerException.class, () -> service.relocalize(null, ENGLISH));
        Assertions.assertThrows(NullPointerException.class, () -> service.relocalize(session, null));
    }

    @Test
    void restoreReadingRecomposesSpreadOnAnotherLanguageWithoutMutatingLanguage() {
        TarotService russianService = service(31L);
        Reading russianReading = drawAndComplete(russianService, DeckKind.FULL, SpreadSize.THREE);
        TarotService englishService = new TarotService(new Random(31L), InterfaceLanguage.EN);
        Reading englishReading = drawAndComplete(englishService, DeckKind.FULL, SpreadSize.THREE);
        List<Integer> cardIds = russianReading.cards().stream().map(Card::id).toList();

        Reading restored = russianService.restoreReading(
                DeckKind.FULL,
                SpreadSize.THREE,
                Optional.empty(),
                cardIds,
                russianReading.variantIndices(),
                ENGLISH
        );

        Assertions.assertEquals(englishReading, restored);
        Assertions.assertNotEquals(russianReading.prediction(), restored.prediction());
        Assertions.assertEquals(InterfaceLanguage.RU, russianService.language());
        Assertions.assertEquals(
                        ENGLISH_CATALOG.cardName(cardIds.getFirst())
                + "\n\n"
                + ENGLISH_CATALOG.cardName(cardIds.get(1))
                + "\n\n"
                + ENGLISH_CATALOG.cardName(cardIds.get(2)),
                russianService.cardsText(cardIds, InterfaceLanguage.EN)
        );
    }

    @Test
    void restoreReadingByReadingIdRecomposesDailyOnAnotherLanguageForBothDecks() {
        for (DeckKind deckKind : DeckKind.values()) {
            TarotService russianService = service(29L);
            SpreadSession session = russianService.startReading(ReadingId.DAILY, deckKind);
            Card card = session.drawNext();
            Reading russianReading = session.complete();
            List<Integer> cardIds = List.of(card.id());

            Reading restored =
                    russianService.restoreReading(
                            ReadingId.DAILY,
                            deckKind,
                            cardIds,
                            russianReading.variantIndices(),
                            ENGLISH
            );

            int variantIndex = russianReading.variantIndices().at(0);
            assertDailyPrediction(restored.prediction(), ENGLISH, ENGLISH_CATALOG, card.id(), variantIndex);
            Assertions.assertEquals(ENGLISH_CATALOG.cardName(card.id()), restored.cardsText());
            Assertions.assertEquals(russianReading.cards(), restored.cards());
            Assertions.assertEquals(russianReading.variantIndices(), restored.variantIndices());
            Assertions.assertEquals(InterfaceLanguage.RU, russianService.language());
        }
        TarotService service = service(29L);
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.restoreReading(
                ReadingId.THREE_CARD,
                DeckKind.FULL,
                List.of(0),
                VariantIndices.of(0),
                RUSSIAN
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.restoreReading(
                ReadingId.DAILY,
                DeckKind.FULL,
                List.of(0),
                VariantIndices.of(99),
                RUSSIAN
        ));
        Assertions.assertThrows(NullPointerException.class, () -> service.restoreReading(
                null,
                DeckKind.FULL,
                List.of(0),
                VariantIndices.of(0),
                RUSSIAN
        ));
    }

    @Test
    void restoreReadingRecomposesQuestionOnAnotherLanguage() {
        TarotService russianService = service(37L);
        Reading russianReading = askAndComplete(russianService, "Будет ли успех?", RUSSIAN);
        TarotService englishService = service(37L);
        Reading englishReading = askAndComplete(englishService, "Будет ли успех?", ENGLISH);
        List<Integer> cardIds = russianReading.cards().stream().map(Card::id).toList();

        Reading restored = russianService.restoreReading(
                DeckKind.FULL,
                SpreadSize.ONE,
                Optional.of("Будет ли успех?"),
                cardIds,
                russianReading.variantIndices(),
                ENGLISH
        );

        Assertions.assertEquals(englishReading, restored);
        Assertions.assertNotEquals(russianReading.prediction(), restored.prediction());
        Assertions.assertEquals(1, restored.cards().size());
    }

    @Test
    void restoreReadingRejectsIncompatibleData() {
        TarotService service = service(41L);

        Assertions.assertThrows(IllegalArgumentException.class, () -> service.restoreReading(
                DeckKind.FULL,
                SpreadSize.THREE,
                Optional.empty(),
                List.of(0),
                VariantIndices.of(0),
                RUSSIAN
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.restoreReading(
                DeckKind.FULL,
                SpreadSize.ONE,
                Optional.empty(),
                List.of(0),
                VariantIndices.of(99),
                RUSSIAN
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.restoreReading(
                DeckKind.MAJOR_ARCANA,
                SpreadSize.ONE,
                Optional.of("Вопрос"),
                List.of(0),
                VariantIndices.of(0),
                RUSSIAN
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> service.restoreReading(
                DeckKind.FULL,
                SpreadSize.ONE,
                Optional.empty(),
                List.of(999),
                VariantIndices.of(0),
                RUSSIAN
        ));
        Assertions.assertThrows(NullPointerException.class, () -> service.restoreReading(
                null,
                SpreadSize.ONE,
                Optional.empty(),
                List.of(0),
                VariantIndices.of(0),
                RUSSIAN
        ));
        Assertions.assertThrows(NullPointerException.class, () -> service.restoreReading(
                DeckKind.FULL,
                SpreadSize.ONE,
                Optional.empty(),
                List.of(0),
                VariantIndices.of(0),
                null
        ));
    }

    @Test
    void rejectsNullArguments() {
        Assertions.assertThrows(NullPointerException.class, () -> new TarotService(null, new Random(1L)));
        Assertions.assertThrows(NullPointerException.class, () -> new TarotService(catalog(), (RandomGenerator) null));
        TarotService service = service(1L);
        Assertions.assertThrows(NullPointerException.class, () -> service.startSpread(null, SpreadSize.ONE));
        Assertions.assertThrows(NullPointerException.class, () -> service.startSpread(DeckKind.FULL, null));
        Assertions.assertThrows(NullPointerException.class, () -> service.startQuestion("question", null));
        Assertions.assertThrows(NullPointerException.class, () -> service.remainingCardCount(null));
        Assertions.assertThrows(NullPointerException.class, () -> service.totalCardCount(null));
        Assertions.assertThrows(NullPointerException.class, () -> service.setLanguage(null));
        Assertions.assertThrows(NullPointerException.class, () -> new TarotService((RandomGenerator) null));
        Assertions.assertThrows(NullPointerException.class, () -> new TarotService(
                new Random(1L),
                (InterfaceLanguage) null
        ));
        Assertions.assertThrows(NullPointerException.class, () -> service.cardName(null));
        Assertions.assertThrows(NullPointerException.class, () -> service.relocalize(null, RUSSIAN));
    }

    private static void assertInVariants(String actual, List<String> variants) {
        Assertions.assertTrue(variants.contains(actual), () -> "Значение не входит в допустимые варианты: "
                + actual
                + " / "
                + variants);
    }

    private static void assertDailyPrediction(
            String actual,
            Messages messages,
            TarotCatalog catalog,
            int cardId,
            int variantIndex
    ) {
        DailyPredictionVariant variant = catalog.dailyPrediction(cardId, variantIndex);
        List<String> allowed = catalog
            .dailyPredictionVariants(cardId)
            .stream()
            .map(messages::dailyPrediction)
            .toList();
        assertInVariants(actual, allowed);
        Assertions.assertEquals(messages.dailyPrediction(variant), actual);
    }

    private static void assertQuestionAnswer(Reading reading, String question, Messages messages, TarotCatalog catalog) {
        Card card = reading.cards().getFirst();
        Assertions.assertEquals(catalog.cardName(card.id()), reading.cardsText());
        List<String> allowed = catalog
            .userPredictionVariants(card.id())
            .stream()
            .map(variant -> messages.questionAnswer(question, variant))
            .toList();
        assertInVariants(reading.prediction(), allowed);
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
        return new TarotService(new Random(seed));
    }

    private static TarotCatalog catalog() {
        return RUSSIAN_CATALOG;
    }

    private static final class ScriptedRandom extends Random {
        private int[] script = new int[0];
        private int scriptIndex;

        ScriptedRandom(long seed) {
            super(seed);
        }

        void script(int... values) {
            this.script = values.clone();
            this.scriptIndex = 0;
        }

        int consumed() {
            return scriptIndex;
        }

        @Override
        public int nextInt(int bound) {
            if (scriptIndex < script.length) {
                int value = script[scriptIndex++];
                if (value < 0 || value >= bound) {
                    throw new IllegalStateException("Недопустимый скрипт " + value + " для bound " + bound);
                }
                return value;
            }
            return super.nextInt(bound);
        }
    }
}

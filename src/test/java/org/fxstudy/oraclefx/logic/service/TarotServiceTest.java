package org.fxstudy.oraclefx.logic.service;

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
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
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
                    first.spread(DeckKind.FULL, SpreadSize.THREE).cards(),
                    second.spread(DeckKind.FULL, SpreadSize.THREE).cards()
            );
        }
    }

    @Test
    void fullDeckThreeCardSpreadsNeverRepeatCards() {
        TarotService service = service(1L);
        Set<Card> drawn = new HashSet<>();

        for (int spreadIndex = 0; spreadIndex < 26; spreadIndex++) {
            Reading reading = service.spread(DeckKind.FULL, SpreadSize.THREE);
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
                majorService.spread(DeckKind.MAJOR_ARCANA, SpreadSize.THREE);
            }
            for (int spreadIndex = 0; spreadIndex < 8; spreadIndex++) {
                Reading reading = majorService.spread(DeckKind.MAJOR_ARCANA, SpreadSize.THREE);
                Assertions.assertEquals(3, new HashSet<>(reading.cards()).size());
            }

            TarotService fullService = service(seed);
            fullService.spread(DeckKind.FULL, SpreadSize.ONE);
            for (int spreadIndex = 0; spreadIndex < 25; spreadIndex++) {
                fullService.spread(DeckKind.FULL, SpreadSize.THREE);
            }
            Reading crossing = fullService.spread(DeckKind.FULL, SpreadSize.THREE);
            Assertions.assertEquals(3, new HashSet<>(crossing.cards()).size());
        }
    }

    @Test
    void exhaustedMajorDeckRebuildsPreservingKind() {
        TarotService service = service(7L);
        Set<Card> firstPass = new HashSet<>();
        for (int cardIndex = 0; cardIndex < 22; cardIndex++) {
            Card card = service.spread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE).cards().getFirst();
            Assertions.assertInstanceOf(MajorArcana.class, card);
            firstPass.add(card);
        }
        Assertions.assertEquals(22, firstPass.size());

        Card next = service.spread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE).cards().getFirst();

        Assertions.assertInstanceOf(MajorArcana.class, next);
        Assertions.assertTrue(firstPass.contains(next));
    }

    @Test
    void resetDecksRestoresBothDecksAndClearsDiscards() {
        TarotService service = service(11L);
        service.spread(DeckKind.FULL, SpreadSize.THREE);
        service.spread(DeckKind.FULL, SpreadSize.THREE);
        service.spread(DeckKind.MAJOR_ARCANA, SpreadSize.THREE);
        service.spread(DeckKind.MAJOR_ARCANA, SpreadSize.THREE);

        service.resetDecks();

        Set<Card> full = new HashSet<>();
        for (int spreadIndex = 0; spreadIndex < 26; spreadIndex++) {
            full.addAll(service.spread(DeckKind.FULL, SpreadSize.THREE).cards());
        }
        Assertions.assertEquals(78, full.size());

        Set<Card> major = new HashSet<>();
        for (int cardIndex = 0; cardIndex < 22; cardIndex++) {
            major.addAll(service.spread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE).cards());
        }
        Assertions.assertEquals(22, major.size());
    }

    @Test
    void singleCardSpreadUsesDeckSpecificPrediction() {
        TarotService service = service(5L);

        Reading full = service.spread(DeckKind.FULL, SpreadSize.ONE);
        Reading major = service.spread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE);

        int fullId = full.cards().getFirst().id();
        Assertions.assertEquals(List.of(CATALOG.cardName(fullId)), List.of(full.cardsText()));
        Assertions.assertEquals(CATALOG.prediction(fullId), full.prediction());
        int majorId = major.cards().getFirst().id();
        Assertions.assertEquals(CATALOG.majorPrediction(majorId), major.prediction());
    }

    @Test
    void threeCardSpreadFollowsPastPresentFutureOrder() {
        TarotService service = service(9L);

        Reading reading = service.spread(DeckKind.FULL, SpreadSize.THREE);
        List<Card> cards = reading.cards();

        Assertions.assertEquals(3, cards.size());
        Assertions.assertEquals(
                        CATALOG.predictionX3(cards.get(0).id(), 0)
                + "\n\n"
                + CATALOG.predictionX3(cards.get(1).id(), 1)
                + "\n\n"
                + CATALOG.predictionX3(cards.get(2).id(), 2),
                reading.prediction()
        );
        Assertions.assertEquals(
                cards
                    .stream()
                    .map(card -> CATALOG.cardName(card.id()))
                    .collect(Collectors.joining("\n\n")),
                reading.cardsText()
        );
    }

    @Test
    void questionIsAnsweredBySingleCardFromFullDeck() {
        TarotService service = service(13L);
        Set<Card> asked = new HashSet<>();
        for (int drawIndex = 0; drawIndex < 78; drawIndex++) {
            Reading reading = service.ask("Будет ли успех?", RUSSIAN);
            Card card = reading.cards().getFirst();
            asked.add(card);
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

        Reading englishReading = service.ask("Will it succeed?", english);
        Card englishCard = englishReading.cards().getFirst();
        Assertions.assertEquals(
                "For the question \"Will it succeed?\" the cards answer: " + CATALOG.userPrediction(englishCard.id()),
                englishReading.prediction()
        );

        Reading russianReading = service.ask("Будет ли успех?", RUSSIAN);
        Card russianCard = russianReading.cards().getFirst();
        Assertions.assertEquals(
                "На вопрос \"Будет ли успех?\" карты отвечают: " + CATALOG.userPrediction(russianCard.id()),
                russianReading.prediction()
        );
    }

    @Test
    void nullQuestionIsTreatedAsEmpty() {
        TarotService service = service(13L);

        Reading reading = service.ask(null, RUSSIAN);
        Card card = reading.cards().getFirst();

        Assertions.assertEquals(
                "На вопрос \"\" карты отвечают: " + CATALOG.userPrediction(card.id()),
                reading.prediction()
        );
    }

    @Test
    void questionIsTrimmedAndLimitedToMaximumLength() {
        TarotService service = service(13L);
        String longQuestion = "ж".repeat(QuestionText.MAX_LENGTH + 20);

        Reading reading = service.ask("  " + longQuestion + "  ", RUSSIAN);
        Card card = reading.cards().getFirst();
        String expectedQuestion = longQuestion.substring(0, QuestionText.MAX_LENGTH);

        Assertions.assertEquals(
                "На вопрос \"" + expectedQuestion + "\" карты отвечают: " + CATALOG.userPrediction(card.id()),
                reading.prediction()
        );
    }

    @Test
    void reportsRemainingAndTotalCardCountsForBothDecks() {
        TarotService service = service(17L);

        Assertions.assertEquals(78, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertEquals(78, service.totalCardCount(DeckKind.FULL));
        Assertions.assertEquals(22, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
        Assertions.assertEquals(22, service.totalCardCount(DeckKind.MAJOR_ARCANA));

        service.spread(DeckKind.FULL, SpreadSize.THREE);
        Assertions.assertEquals(75, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertEquals(22, service.remainingCardCount(DeckKind.MAJOR_ARCANA));

        service.spread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
        Assertions.assertEquals(21, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
        Assertions.assertEquals(75, service.remainingCardCount(DeckKind.FULL));

        service.ask("Будет ли успех?", RUSSIAN);
        Assertions.assertEquals(74, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertEquals(78, service.totalCardCount(DeckKind.FULL));
        Assertions.assertEquals(22, service.totalCardCount(DeckKind.MAJOR_ARCANA));
    }

    @Test
    void resetDecksRestoresRemainingCountsForBothDecks() {
        TarotService service = service(19L);
        service.spread(DeckKind.FULL, SpreadSize.THREE);
        service.spread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE);

        service.resetDecks();

        Assertions.assertEquals(78, service.remainingCardCount(DeckKind.FULL));
        Assertions.assertEquals(22, service.remainingCardCount(DeckKind.MAJOR_ARCANA));
    }

    @Test
    void rejectsNullArguments() {
        Assertions.assertThrows(NullPointerException.class, () -> new TarotService(null, new Random(1L)));
        Assertions.assertThrows(NullPointerException.class, () -> new TarotService(catalog(), null));
        TarotService service = service(1L);
        Assertions.assertThrows(NullPointerException.class, () -> service.spread(null, SpreadSize.ONE));
        Assertions.assertThrows(NullPointerException.class, () -> service.spread(DeckKind.FULL, null));
        Assertions.assertThrows(NullPointerException.class, () -> service.ask("question", null));
        Assertions.assertThrows(NullPointerException.class, () -> service.remainingCardCount(null));
        Assertions.assertThrows(NullPointerException.class, () -> service.totalCardCount(null));
    }

    private static TarotService service(long seed) {
        return new TarotService(catalog(), new Random(seed));
    }

    private static TarotCatalog catalog() {
        return CATALOG;
    }
}

package org.fxstudy.oraclefx.logic;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TarotCatalogTest {
    @Test
    void standardCatalogLoadsAndReusesSingleton() {
        TarotCatalog catalog = TarotCatalog.standard();

        Assertions.assertSame(catalog, TarotCatalog.standard());
        Assertions.assertEquals("0. ШУТ", catalog.cardName(0));
        Assertions.assertEquals("XXI. МИР", catalog.cardName(21));
        Assertions.assertFalse(catalog.cardName(77).isEmpty());
    }

    @Test
    void standardCatalogProvidesAllPredictionKinds() {
        TarotCatalog catalog = TarotCatalog.standard();

        for (int id = 0; id < 78; id++) {
            Assertions.assertFalse(catalog.cardName(id).isBlank());
            Assertions.assertFalse(catalog.prediction(id).isBlank());
            Assertions.assertFalse(catalog.userPrediction(id).isBlank());
            for (int position = 0; position < 3; position++) {
                Assertions.assertFalse(catalog.predictionX3(id, position).isBlank());
            }
        }
        for (int id = 0; id < 22; id++) {
            Assertions.assertEquals(2, catalog.majorPrediction(id).split("\n", -1).length);
            Assertions.assertFalse(catalog.majorPrediction(id).isBlank());
        }
        Assertions.assertFalse(catalog.oracleText().welcome().isBlank());
        Assertions.assertFalse(catalog.oracleText().intro().isBlank());
    }

    @Test
    void catalogOfExposesProvidedTexts() {
        TarotCatalog catalog = validCatalog();

        Assertions.assertEquals("name-5", catalog.cardName(5));
        Assertions.assertEquals("full-5", catalog.prediction(5));
        Assertions.assertEquals("question-5", catalog.userPrediction(5));
        Assertions.assertEquals("energy-5\naction-5", catalog.majorPrediction(5));
        Assertions.assertEquals("past-5", catalog.predictionX3(5, 0));
        Assertions.assertEquals("present-5", catalog.predictionX3(5, 1));
        Assertions.assertEquals("future-5", catalog.predictionX3(5, 2));
    }

    @Test
    void rejectsWrongCardCounts() {
        var cards = cards();
        cards.removeLast();
        assertInvalid(cards, text("full", 78), text("question", 78), majors(), threeCards());
        assertInvalid(cards(78), text("full", 77), text("question", 78), majors(), threeCards());
        assertInvalid(cards(78), text("full", 78), text("question", 77), majors(), threeCards());
        assertInvalid(cards(78), text("full", 78), text("question", 78), majors(21), threeCards());
        assertInvalid(cards(78), text("full", 78), text("question", 78), majors(), threeCards(77));
    }

    @Test
    void rejectsDuplicateAndOutOfRangeIds() {
        var duplicateCards = cards();
        duplicateCards.set(1, new CardData(0, "duplicate"));
        assertInvalid(duplicateCards, text("full", 78), text("question", 78), majors(), threeCards());

        var badCards = cards();
        badCards.set(0, new CardData(-1, "bad"));
        assertInvalid(badCards, text("full", 78), text("question", 78), majors(), threeCards());

        var duplicatePredictions = text("full", 78);
        duplicatePredictions.set(1, new TextPrediction(0, "duplicate"));
        assertInvalid(cards(78), duplicatePredictions, text("question", 78), majors(), threeCards());
    }

    @Test
    void rejectsBlankTexts() {
        var badCards = cards();
        badCards.set(0, new CardData(0, " "));
        assertInvalid(badCards, text("full", 78), text("question", 78), majors(), threeCards());

        var badPredictions = text("full", 78);
        badPredictions.set(0, new TextPrediction(0, ""));
        assertInvalid(cards(78), badPredictions, text("question", 78), majors(), threeCards());

        var badMajors = majors();
        badMajors.set(0, new MajorPrediction(0, "energy", " "));
        assertInvalid(cards(78), text("full", 78), text("question", 78), badMajors, threeCards());

        var badThreeCards = threeCards();
        badThreeCards.set(0, new ThreeCardPrediction(0, "past", "present", ""));
        assertInvalid(cards(78), text("full", 78), text("question", 78), majors(), badThreeCards);

        assertInvalid(
                cards(78),
                text("full", 78),
                text("question", 78),
                majors(),
                threeCards(),
                new OracleText("welcome", " ")
        );
    }

    @Test
    void rejectsUnknownCardIdsAndPositions() {
        TarotCatalog catalog = validCatalog();

        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.cardName(78));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.majorPrediction(22));
        Assertions.assertThrows(IllegalArgumentException.class, () -> catalog.predictionX3(0, 3));
    }

    private static void assertInvalid(
            List<CardData> cards,
            List<TextPrediction> full,
            List<TextPrediction> question,
            List<MajorPrediction> majors,
            List<ThreeCardPrediction> threeCards
    ) {
        assertInvalid(cards, full, question, majors, threeCards, new OracleText("welcome", "intro"));
    }

    private static void assertInvalid(
            List<CardData> cards,
            List<TextPrediction> full,
            List<TextPrediction> question,
            List<MajorPrediction> majors,
            List<ThreeCardPrediction> threeCards,
            OracleText oracleText
    ) {
        Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(
                cards,
                full,
                question,
                majors,
                threeCards,
                oracleText
        ));
    }

    private static TarotCatalog validCatalog() {
        return TarotCatalog.of(
                cards(78),
                text("full", 78),
                text("question", 78),
                majors(),
                threeCards(),
                new OracleText("welcome", "intro")
        );
    }

    private static List<CardData> cards() {
        return cards(78);
    }

    private static List<CardData> cards(int size) {
        List<CardData> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            values.add(new CardData(i, "name-" + i));
        }
        return values;
    }

    private static List<TextPrediction> text(String prefix, int size) {
        List<TextPrediction> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            values.add(new TextPrediction(i, prefix + "-" + i));
        }
        return values;
    }

    private static List<MajorPrediction> majors() {
        return majors(22);
    }

    private static List<MajorPrediction> majors(int size) {
        List<MajorPrediction> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            values.add(new MajorPrediction(i, "energy-" + i, "action-" + i));
        }
        return values;
    }

    private static List<ThreeCardPrediction> threeCards() {
        return threeCards(78);
    }

    private static List<ThreeCardPrediction> threeCards(int size) {
        List<ThreeCardPrediction> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            values.add(new ThreeCardPrediction(i, "past-" + i, "present-" + i, "future-" + i));
        }
        return values;
    }
}

package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.ArrayList;
import java.util.List;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.card.MajorArcana;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ReadingTest {
    @Test
    void storesCopiedCardsAndTexts() {
        List<Card> cards = new ArrayList<>(List.of(new MajorArcana(0)));

        Reading reading = new Reading(cards, "cards", "prediction");
        cards.add(new MajorArcana(1));

        Assertions.assertEquals(List.of(new MajorArcana(0)), reading.cards());
        Assertions.assertThrows(UnsupportedOperationException.class, () -> reading.cards().add(new MajorArcana(2)));
        Assertions.assertEquals("cards", reading.cardsText());
        Assertions.assertEquals("prediction", reading.prediction());
    }

    @Test
    void storesVariantIndicesAndDefaultsToEmpty() {
        List<Card> cards = List.of(new MajorArcana(0));

        Reading withIndices = new Reading(cards, "cards", "prediction", VariantIndices.of(2));
        Reading withoutIndices = new Reading(cards, "cards", "prediction");

        Assertions.assertEquals(VariantIndices.of(2), withIndices.variantIndices());
        Assertions.assertEquals(VariantIndices.empty(), withoutIndices.variantIndices());
        Assertions.assertThrows(NullPointerException.class, () -> new Reading(cards, "cards", "prediction", null));
    }

    @Test
    void rejectsDuplicateCards() {
        List<Card> cards = List.of(new MajorArcana(0), new MajorArcana(0));

        Assertions.assertThrows(IllegalArgumentException.class, () -> new Reading(cards, "cards", "prediction"));
    }

    @Test
    void rejectsNullArguments() {
        List<Card> cards = List.of(new MajorArcana(0));

        Assertions.assertThrows(NullPointerException.class, () -> new Reading(null, "cards", "prediction"));
        Assertions.assertThrows(NullPointerException.class, () -> new Reading(cards, null, "prediction"));
        Assertions.assertThrows(NullPointerException.class, () -> new Reading(cards, "cards", null));
    }
}

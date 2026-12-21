package org.fxstudy.oraclefx.logic;

import java.util.List;
import org.fxstudy.oraclefx.logic.model.Card;
import org.fxstudy.oraclefx.logic.model.MajorArcana;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ReadingTest {
	@Test
	void storesCopiedCardsAndTexts() {
		List<Card> cards = List.of(new MajorArcana(0));

		Reading reading = new Reading(cards, "cards", "prediction");

		Assertions.assertEquals(List.of(new MajorArcana(0)), reading.cards());
		Assertions.assertEquals("cards", reading.cardsText());
		Assertions.assertEquals("prediction", reading.prediction());
	}

	@Test
	void rejectsNullArguments() {
		List<Card> cards = List.of(new MajorArcana(0));

		Assertions.assertThrows(NullPointerException.class, () -> new Reading(null, "cards", "prediction"));
		Assertions.assertThrows(NullPointerException.class, () -> new Reading(cards, null, "prediction"));
		Assertions.assertThrows(NullPointerException.class, () -> new Reading(cards, "cards", null));
	}
}

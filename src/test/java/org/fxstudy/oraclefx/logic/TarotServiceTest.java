package org.fxstudy.oraclefx.logic;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import org.fxstudy.oraclefx.logic.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.Card;
import org.fxstudy.oraclefx.logic.model.MajorArcana;
import org.fxstudy.oraclefx.logic.model.MinorArcana;
import org.fxstudy.oraclefx.logic.model.SpreadSize;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TarotServiceTest {
	private static final List<String> CARD_NAMES = values(78, "Card");
	private static final List<String> PREDICTIONS = values(78, "Pred");
	private static final List<String> USER_PREDICTIONS = values(78, "User");
	private static final List<String> MAJOR_PREDICTIONS = majorValues();
	private static final List<String> PREDICTIONS_X3 = x3Values();

	@Test
	void seededServicesProduceSameDrawOrder() {
		TarotService first = service(42L);
		TarotService second = service(42L);

		for (int i = 0; i < 10; i++) {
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

		for (int i = 0; i < 26; i++) {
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
			for (int i = 0; i < 7; i++) {
				majorService.spread(DeckKind.MAJOR_ARCANA, SpreadSize.THREE);
			}
			for (int i = 0; i < 8; i++) {
				Reading reading = majorService.spread(DeckKind.MAJOR_ARCANA, SpreadSize.THREE);
				Assertions.assertEquals(3, new HashSet<>(reading.cards()).size());
			}

			TarotService fullService = service(seed);
			fullService.spread(DeckKind.FULL, SpreadSize.ONE);
			for (int i = 0; i < 25; i++) {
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
		for (int i = 0; i < 22; i++) {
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
		for (int i = 0; i < 26; i++) {
			full.addAll(service.spread(DeckKind.FULL, SpreadSize.THREE).cards());
		}
		Assertions.assertEquals(78, full.size());

		Set<Card> major = new HashSet<>();
		for (int i = 0; i < 22; i++) {
			major.addAll(service.spread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE).cards());
		}
		Assertions.assertEquals(22, major.size());
	}

	@Test
	void singleCardSpreadUsesDeckSpecificPrediction() {
		TarotService service = service(5L);

		Reading full = service.spread(DeckKind.FULL, SpreadSize.ONE);
		Reading major = service.spread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE);

		Assertions.assertEquals(
				List.of(CARD_NAMES.get(full.cards().getFirst().id())),
				List.of(full.cardsText())
		);
		Assertions.assertEquals(PREDICTIONS.get(full.cards().getFirst().id()), full.prediction());
		int majorId = major.cards().getFirst().id();
		Assertions.assertEquals(
				MAJOR_PREDICTIONS.get(majorId * 2) + "\n" + MAJOR_PREDICTIONS.get(majorId * 2 + 1),
				major.prediction()
		);
	}

	@Test
	void threeCardSpreadFollowsPastPresentFutureOrder() {
		TarotService service = service(9L);

		Reading reading = service.spread(DeckKind.FULL, SpreadSize.THREE);
		List<Card> cards = reading.cards();

		Assertions.assertEquals(3, cards.size());
		Assertions.assertEquals(
				"Прошлое "
				+ cards.get(0).id()
				+ "\n\nНастоящее "
				+ cards.get(1).id()
				+ "\n\nБудущее "
				+ cards.get(2).id(),
				reading.prediction()
		);
		Assertions.assertEquals(
				cards
					.stream()
				 .map(card -> CARD_NAMES.get(card.id()))
				 .collect(Collectors.joining("\n\n")),
				reading.cardsText()
		);
	}

	@Test
	void questionIsAnsweredBySingleCardFromFullDeck() {
		TarotService service = service(13L);
		Set<Card> asked = new HashSet<>();
		for (int i = 0; i < 78; i++) {
			Reading reading = service.ask("Будет ли успех?");
			Card card = reading.cards().getFirst();
			asked.add(card);
			Assertions.assertEquals(1, reading.cards().size());
			Assertions.assertEquals(CARD_NAMES.get(card.id()), reading.cardsText());
			Assertions.assertEquals(
					"На вопрос \"Будет ли успех?\" карты отвечают: " + USER_PREDICTIONS.get(card.id()),
					reading.prediction()
			);
		}
		Assertions.assertEquals(78, asked.size());
		Assertions.assertTrue(asked.stream().anyMatch(MinorArcana.class::isInstance));
	}

	@Test
	void nullQuestionIsTreatedAsEmpty() {
		TarotService service = service(13L);

		Reading reading = service.ask(null);
		Card card = reading.cards().getFirst();

		Assertions.assertEquals(
				"На вопрос \"\" карты отвечают: " + USER_PREDICTIONS.get(card.id()),
				reading.prediction()
		);
	}

	@Test
	void rejectsNullArguments() {
		Assertions.assertThrows(NullPointerException.class, () -> new TarotService(null, new Random(1L)));
		Assertions.assertThrows(NullPointerException.class, () -> new TarotService(catalog(), null));
		TarotService service = service(1L);
		Assertions.assertThrows(NullPointerException.class, () -> service.spread(null, SpreadSize.ONE));
		Assertions.assertThrows(NullPointerException.class, () -> service.spread(DeckKind.FULL, null));
	}

	private static TarotService service(long seed) {
		return new TarotService(catalog(), new Random(seed));
	}

	private static TarotCatalog catalog() {
		return TarotCatalog.of(CARD_NAMES, PREDICTIONS, USER_PREDICTIONS, MAJOR_PREDICTIONS, PREDICTIONS_X3);
	}

	private static List<String> values(int size, String prefix) {
		List<String> values = new ArrayList<>(size);
		for (int i = 0; i < size; i++) {
			values.add(prefix + " " + i);
		}
		return values;
	}

	private static List<String> majorValues() {
		List<String> values = new ArrayList<>(44);
		for (int id = 0; id < 22; id++) {
			values.add("Major " + id + " first");
			values.add("Major " + id + " second");
		}
		return values;
	}

	private static List<String> x3Values() {
		List<String> values = new ArrayList<>(234);
		for (int id = 0; id < 78; id++) {
			values.add("Прошлое " + id);
			values.add("Настоящее " + id);
			values.add("Будущее " + id);
		}
		return values;
	}
}

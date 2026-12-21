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
		Assertions.assertTrue(catalog.cardName(77).length() > 0);
	}

	@Test
	void standardCatalogProvidesAllPredictionKinds() {
		TarotCatalog catalog = TarotCatalog.standard();

		Assertions.assertTrue(!catalog.prediction(0).isBlank());
		Assertions.assertTrue(!catalog.userPrediction(77).isBlank());
		Assertions.assertEquals(2, catalog.majorPrediction(0).split("\n", -1).length);
		Assertions.assertTrue(!catalog.predictionX3(77, 2).isBlank());
	}

	@Test
	void catalogOfExposesProvidedTexts() {
		List<String> names = listOf(78, "name");
		List<String> predictions = listOf(78, "prediction");
		List<String> userPredictions = listOf(78, "user");
		List<String> majorPredictions = listOf(44, "major");
		List<String> predictionsX3 = listOf(234, "x3");

		TarotCatalog catalog =
				TarotCatalog.of(names, predictions, userPredictions, majorPredictions, predictionsX3);

		Assertions.assertEquals("name-5", catalog.cardName(5));
		Assertions.assertEquals("prediction-5", catalog.prediction(5));
		Assertions.assertEquals("user-5", catalog.userPrediction(5));
		Assertions.assertEquals("major-" + 10 + "\nmajor-" + 11, catalog.majorPrediction(5));
		Assertions.assertEquals("x3-" + (5 * 3 + 2), catalog.predictionX3(5, 2));
	}

	@Test
	void rejectsWrongTextListSizes() {
		List<String> names = listOf(78, "name");
		List<String> predictions = listOf(78, "prediction");
		List<String> userPredictions = listOf(78, "user");
		List<String> majorPredictions = listOf(44, "major");
		List<String> predictionsX3 = listOf(234, "x3");

		Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(
				listOf(1, "x"),
				predictions,
				userPredictions,
				majorPredictions,
				predictionsX3
		));
		Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(
				names,
				listOf(1, "x"),
				userPredictions,
				majorPredictions,
				predictionsX3
		));
		Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(
				names,
				predictions,
				listOf(1, "x"),
				majorPredictions,
				predictionsX3
		));
		Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(
				names,
				predictions,
				userPredictions,
				listOf(1, "x"),
				predictionsX3
		));
		Assertions.assertThrows(IllegalStateException.class, () -> TarotCatalog.of(
				names,
				predictions,
				userPredictions,
				majorPredictions,
				listOf(1, "x")
		));
	}

	private static List<String> listOf(int size, String prefix) {
		List<String> values = new ArrayList<>(size);
		for (int i = 0; i < size; i++) {
			values.add(prefix + "-" + i);
		}
		return values;
	}
}

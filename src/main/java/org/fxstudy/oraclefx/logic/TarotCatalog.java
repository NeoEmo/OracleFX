package org.fxstudy.oraclefx.logic;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * Тексты гаданий из фикстур: названия карт, предсказания, пользовательские
 * толкования и тексты для расклада на три карты.
 */
public final class TarotCatalog {
	private static final String RESOURCE_ROOT = "/org/fxstudy/oraclefx/fixtures/";
	private static final int CARD_COUNT = 78;
	private static final int MAJOR_COUNT = 22;
	private static final int PREDICTION_X3_LINES = CARD_COUNT * 3;
	private static final int MAJOR_PREDICTION_LINES = MAJOR_COUNT * 2;
	private static volatile TarotCatalog instance;
	private final List<String> cardNames;
	private final List<String> predictions;
	private final List<String> userPredictions;
	private final List<String> majorPredictions;
	private final List<String> predictionsX3;

	private TarotCatalog(
			List<String> cardNames,
			List<String> predictions,
			List<String> userPredictions,
			List<String> majorPredictions,
			List<String> predictionsX3
	) {
		this.cardNames = List.copyOf(cardNames);
		this.predictions = List.copyOf(predictions);
		this.userPredictions = List.copyOf(userPredictions);
		this.majorPredictions = List.copyOf(majorPredictions);
		this.predictionsX3 = List.copyOf(predictionsX3);
		requireSize(this.cardNames, CARD_COUNT, "Cards");
		requireSize(this.predictions, CARD_COUNT, "FullPrediction");
		requireSize(this.userPredictions, CARD_COUNT, "FullUserPrediction");
		requireSize(this.majorPredictions, MAJOR_PREDICTION_LINES, "MajorArcanaPrediction");
		requireSize(this.predictionsX3, PREDICTION_X3_LINES, "FullPredictionX3");
	}

	/**
	 * Стандартный набор текстов из ресурсов приложения; загружается один раз.
	 */
	public static TarotCatalog standard() {
		TarotCatalog local = instance;
		if (local == null) {
			synchronized (TarotCatalog.class) {
				local = instance;
				if (local == null) {
					local = load();
					instance = local;
				}
			}
		}
		return local;
	}

	/**
	 * Для тестов: каталог из готовых списков строк.
	 */
	public static TarotCatalog of(
			List<String> cardNames,
			List<String> predictions,
			List<String> userPredictions,
			List<String> majorPredictions,
			List<String> predictionsX3
	) {
		return new TarotCatalog(cardNames, predictions, userPredictions, majorPredictions, predictionsX3);
	}

	private static TarotCatalog load() {
		return new TarotCatalog(
				lines("Cards"),
				lines("FullPrediction"),
				lines("FullUserPrediction"),
				lines("MajorArcanaPrediction"),
				lines("FullPredictionX3")
		);
	}

	private static List<String> lines(String name) {
		String path = RESOURCE_ROOT + name;
		try (InputStream is =
				Objects.requireNonNull(TarotCatalog.class.getResourceAsStream(path), "Не найден ресурс " + path);
				BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
		) {
			return reader.lines().toList();
		} catch (IOException e) {
			throw new IllegalStateException("Не удалось прочитать ресурс " + path, e);
		}
	}

	private static void requireSize(List<String> lines, int expected, String name) {
		if (lines.size() != expected) {
			throw new IllegalStateException(
					"Ресурс " + name + " содержит " + lines.size() + " строк вместо " + expected
			);
		}
	}

	public String cardName(int cardId) {
		return cardNames.get(cardId).trim();
	}

	public String prediction(int cardId) {
		return predictions.get(cardId);
	}

	public String userPrediction(int cardId) {
		return userPredictions.get(cardId);
	}

	public String majorPrediction(int cardId) {
		int first = cardId * 2;
		return majorPredictions.get(first) + "\n" + majorPredictions.get(first + 1);
	}

	public String predictionX3(int cardId, int position) {
		return predictionsX3.get(cardId * 3 + position);
	}
}

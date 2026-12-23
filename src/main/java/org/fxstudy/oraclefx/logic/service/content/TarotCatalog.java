package org.fxstudy.oraclefx.logic.service.content;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.fxstudy.oraclefx.logic.model.card.CardData;
import org.fxstudy.oraclefx.logic.model.prediction.MajorPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.TextPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.ThreeCardPrediction;

/**
 * Тексты гаданий из JSON-ресурсов: названия карт, предсказания, пользовательские
 * толкования и тексты для расклада на три карты.
 */
public final class TarotCatalog {
    private static final int CARD_COUNT = 78;
    private static final int MAJOR_COUNT = 22;
    private static final String CARDS_RESOURCE = "cards.json";
    private static final String FULL_ONE_RESOURCE = "predictions/full-one.json";
    private static final String QUESTION_RESOURCE = "predictions/question.json";
    private static final String MAJOR_ONE_RESOURCE = "predictions/major-one.json";
    private static final String THREE_CARD_RESOURCE = "predictions/three-card.json";
    private static final String CARD_DESCRIPTION = "карта";
    private static TarotCatalog standardInstance;
    private final Map<Integer, String> cardNames;
    private final Map<Integer, String> predictions;
    private final Map<Integer, String> userPredictions;
    private final Map<Integer, MajorPrediction> majorPredictions;
    private final Map<Integer, ThreeCardPrediction> threeCardPredictions;

    private TarotCatalog(
            List<CardData> cards,
            List<TextPrediction> predictions,
            List<TextPrediction> userPredictions,
            List<MajorPrediction> majorPredictions,
            List<ThreeCardPrediction> threeCardPredictions
    ) {
        this.cardNames = indexCardNames(cards);
        this.predictions = indexTextPredictions(predictions, CARD_COUNT, FULL_ONE_RESOURCE);
        this.userPredictions = indexTextPredictions(userPredictions, CARD_COUNT, QUESTION_RESOURCE);
        this.majorPredictions = indexMajorPredictions(majorPredictions);
        this.threeCardPredictions = indexThreeCardPredictions(threeCardPredictions);
    }

    /**
     * Стандартный набор текстов из ресурсов приложения; загружается один раз.
     */
    public static synchronized TarotCatalog standard() {
        if (standardInstance == null) {
            standardInstance = TarotContentLoader.loadStandard();
        }
        return standardInstance;
    }

    /**
     * Каталог из готовых записей контента (используется в тестах и внешних сценариях).
     */
    public static TarotCatalog of(
            List<CardData> cards,
            List<TextPrediction> predictions,
            List<TextPrediction> userPredictions,
            List<MajorPrediction> majorPredictions,
            List<ThreeCardPrediction> threeCardPredictions
    ) {
        return new TarotCatalog(cards, predictions, userPredictions, majorPredictions, threeCardPredictions);
    }

    public String cardName(int cardId) {
        return required(cardNames, cardId, CARD_DESCRIPTION);
    }

    public String prediction(int cardId) {
        return required(predictions, cardId, CARD_DESCRIPTION);
    }

    public String userPrediction(int cardId) {
        return required(userPredictions, cardId, CARD_DESCRIPTION);
    }

    public String majorPrediction(int cardId) {
        MajorPrediction prediction = required(majorPredictions, cardId, "старший аркан");
        return prediction.energy() + "\n" + prediction.action();
    }

    public String predictionX3(int cardId, int position) {
        return required(threeCardPredictions, cardId, CARD_DESCRIPTION).text(position);
    }

    private static Map<Integer, String> indexCardNames(List<CardData> cards) {
        requireList(cards, CARDS_RESOURCE);
        Map<Integer, String> result = new HashMap<>();
        for (CardData card : cards) {
            requireEntry(card, CARDS_RESOURCE);
            requireId(card.id(), CARD_COUNT, CARDS_RESOURCE);
            requireText(card.name(), CARDS_RESOURCE + " id " + card.id());
            if (result.put(card.id(), card.name().trim()) != null) {
                throw new IllegalStateException("Дублируется id " + card.id() + " в " + CARDS_RESOURCE);
            }
        }
        requireComplete(result, CARD_COUNT, CARDS_RESOURCE);
        return Map.copyOf(result);
    }

    private static Map<Integer, String> indexTextPredictions(
            List<TextPrediction> entries,
            int expectedCount,
            String resource
    ) {
        requireList(entries, resource);
        Map<Integer, String> result = new HashMap<>();
        for (TextPrediction entry : entries) {
            requireEntry(entry, resource);
            requireId(entry.id(), expectedCount, resource);
            requireText(entry.text(), resource + " id " + entry.id());
            if (result.put(entry.id(), entry.text()) != null) {
                throw new IllegalStateException("Дублируется id " + entry.id() + " в " + resource);
            }
        }
        requireComplete(result, expectedCount, resource);
        return Map.copyOf(result);
    }

    private static Map<Integer, MajorPrediction> indexMajorPredictions(List<MajorPrediction> entries) {
        String resource = MAJOR_ONE_RESOURCE;
        requireList(entries, resource);
        Map<Integer, MajorPrediction> result = new HashMap<>();
        for (MajorPrediction entry : entries) {
            requireEntry(entry, resource);
            requireId(entry.id(), MAJOR_COUNT, resource);
            requireText(entry.energy(), resource + " id " + entry.id() + " energy");
            requireText(entry.action(), resource + " id " + entry.id() + " action");
            if (result.put(entry.id(), entry) != null) {
                throw new IllegalStateException("Дублируется id " + entry.id() + " в " + resource);
            }
        }
        requireComplete(result, MAJOR_COUNT, resource);
        return Map.copyOf(result);
    }

    private static Map<Integer, ThreeCardPrediction> indexThreeCardPredictions(List<ThreeCardPrediction> entries) {
        String resource = THREE_CARD_RESOURCE;
        requireList(entries, resource);
        Map<Integer, ThreeCardPrediction> result = new HashMap<>();
        for (ThreeCardPrediction entry : entries) {
            requireEntry(entry, resource);
            requireId(entry.id(), CARD_COUNT, resource);
            requireText(entry.past(), resource + " id " + entry.id() + " past");
            requireText(entry.present(), resource + " id " + entry.id() + " present");
            requireText(entry.future(), resource + " id " + entry.id() + " future");
            if (result.put(entry.id(), entry) != null) {
                throw new IllegalStateException("Дублируется id " + entry.id() + " в " + resource);
            }
        }
        requireComplete(result, CARD_COUNT, resource);
        return Map.copyOf(result);
    }

    private static void requireList(List<?> entries, String resource) {
        if (entries == null) {
            throw new IllegalStateException("Отсутствует список записей в " + resource);
        }
    }

    private static void requireEntry(Object entry, String resource) {
        if (entry == null) {
            throw new IllegalStateException("Пустая запись в " + resource);
        }
    }

    private static void requireId(int cardId, int expectedCount, String resource) {
        if (cardId < 0 || cardId >= expectedCount) {
            throw new IllegalStateException("Недопустимый id " + cardId + " в " + resource);
        }
    }

    private static void requireText(String text, String field) {
        if (text == null || text.isBlank()) {
            throw new IllegalStateException("Пустой текст: " + field);
        }
    }

    private static void requireComplete(Map<Integer, ?> entries, int expectedCount, String resource) {
        if (entries.size() != expectedCount) {
            throw new IllegalStateException(
                    "Ресурс " + resource + " содержит " + entries.size() + " записей вместо " + expectedCount
            );
        }
        for (int id = 0; id < expectedCount; id++) {
            if (!entries.containsKey(id)) {
                throw new IllegalStateException("В " + resource + " отсутствует id " + id);
            }
        }
    }

    private static <T> T required(Map<Integer, T> entries, int cardId, String description) {
        T value = entries.get(cardId);
        if (value == null) {
            throw new IllegalArgumentException("Неизвестный " + description + ": id " + cardId);
        }
        return value;
    }
}

package org.fxstudy.oraclefx.logic;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Тексты гаданий из JSON-ресурсов: названия карт, предсказания, пользовательские
 * толкования и тексты для расклада на три карты.
 */
public final class TarotCatalog {
    private static final int CARD_COUNT = 78;
    private static final int MAJOR_COUNT = 22;
    private static final String CARDS_RESOURCE = "cards.json";
    private static final String CARD_DESCRIPTION = "карта";
    private static TarotCatalog instance;
    private final Map<Integer, String> cardNames;
    private final Map<Integer, String> predictions;
    private final Map<Integer, String> userPredictions;
    private final Map<Integer, MajorPrediction> majorPredictions;
    private final Map<Integer, ThreeCardPrediction> threeCardPredictions;
    private final OracleText oracleText;

    private TarotCatalog(
            List<CardData> cards,
            List<TextPrediction> predictions,
            List<TextPrediction> userPredictions,
            List<MajorPrediction> majorPredictions,
            List<ThreeCardPrediction> threeCardPredictions,
            OracleText oracleText
    ) {
        this.cardNames = cardNames(cards);
        this.predictions = textPredictions(predictions, CARD_COUNT, "predictions/full-one.json");
        this.userPredictions = textPredictions(userPredictions, CARD_COUNT, "predictions/question.json");
        this.majorPredictions = majorPredictions(majorPredictions);
        this.threeCardPredictions = threeCardPredictions(threeCardPredictions);
        this.oracleText = requireOracleText(oracleText);
    }

    /**
     * Стандартный набор текстов из ресурсов приложения; загружается один раз.
     */
    public static synchronized TarotCatalog standard() {
        if (instance == null) {
            instance = TarotContentLoader.loadStandard();
        }
        return instance;
    }

    /**
     * Для тестов: каталог из готовых записей контента.
     */
    static TarotCatalog of(
            List<CardData> cards,
            List<TextPrediction> predictions,
            List<TextPrediction> userPredictions,
            List<MajorPrediction> majorPredictions,
            List<ThreeCardPrediction> threeCardPredictions,
            OracleText oracleText
    ) {
        return new TarotCatalog(cards, predictions, userPredictions, majorPredictions, threeCardPredictions, oracleText);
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

    public OracleText oracleText() {
        return oracleText;
    }

    private static Map<Integer, String> cardNames(List<CardData> cards) {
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

    private static Map<Integer, String> textPredictions(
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

    private static Map<Integer, MajorPrediction> majorPredictions(List<MajorPrediction> entries) {
        String resource = "predictions/major-one.json";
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

    private static Map<Integer, ThreeCardPrediction> threeCardPredictions(List<ThreeCardPrediction> entries) {
        String resource = "predictions/three-card.json";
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

    private static OracleText requireOracleText(OracleText text) {
        if (text == null) {
            throw new IllegalStateException("Отсутствует text/oracle.json");
        }
        requireText(text.welcome(), "text/oracle.json welcome");
        requireText(text.intro(), "text/oracle.json intro");
        return text;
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

    private static void requireId(int id, int count, String resource) {
        if (id < 0 || id >= count) {
            throw new IllegalStateException("Недопустимый id " + id + " в " + resource);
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

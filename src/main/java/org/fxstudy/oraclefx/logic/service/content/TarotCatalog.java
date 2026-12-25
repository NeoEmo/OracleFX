package org.fxstudy.oraclefx.logic.service.content;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.model.card.CardData;
import org.fxstudy.oraclefx.logic.model.prediction.MajorPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.MajorPredictionVariant;
import org.fxstudy.oraclefx.logic.model.prediction.TextPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.ThreeCardPrediction;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;

/**
 * Тексты гаданий из JSON-ресурсов выбранного языка: названия карт, предсказания,
 * пользовательские толкования и тексты для расклада на три карты.
 */
public final class TarotCatalog {
    private static final int CARD_COUNT = 78;
    private static final int MAJOR_COUNT = 22;
    private static final int VARIANT_COUNT = 3;
    private static final String CARDS_RESOURCE = "cards.json";
    private static final String FULL_ONE_RESOURCE = "predictions/full-one.json";
    private static final String QUESTION_RESOURCE = "predictions/question.json";
    private static final String MAJOR_ONE_RESOURCE = "predictions/major-one.json";
    private static final String THREE_CARD_RESOURCE = "predictions/three-card.json";
    private static final String CARD_DESCRIPTION = "карта";
    private static final String MAJOR_DESCRIPTION = "старший аркан";
    private static final Map<InterfaceLanguage, TarotCatalog> STANDARD_CATALOGS = new EnumMap<>(InterfaceLanguage.class);
    private final Map<Integer, String> cardNames;
    private final Map<Integer, List<String>> predictions;
    private final Map<Integer, List<String>> userPredictions;
    private final Map<Integer, List<MajorPredictionVariant>> majorPredictions;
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
     * Стандартный набор текстов выбранного языка из ресурсов приложения;
     * загружается один раз для каждого языка.
     */
    public static TarotCatalog standard(InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        synchronized (STANDARD_CATALOGS) {
            TarotCatalog catalog = STANDARD_CATALOGS.get(language);
            if (catalog == null) {
                catalog = TarotContentLoader.loadStandard(language);
                STANDARD_CATALOGS.put(language, catalog);
            }
            return catalog;
        }
    }

    /**
     * Стандартный русский набор текстов; эквивалент {@link #standard(InterfaceLanguage)} с {@code RU}.
     */
    public static TarotCatalog standard() {
        return standard(InterfaceLanguage.RU);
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

    public List<String> predictionVariants(int cardId) {
        return required(predictions, cardId, CARD_DESCRIPTION);
    }

    public String prediction(int cardId) {
        return predictionVariants(cardId).getFirst();
    }

    public List<String> userPredictionVariants(int cardId) {
        return required(userPredictions, cardId, CARD_DESCRIPTION);
    }

    public String userPrediction(int cardId) {
        return userPredictionVariants(cardId).getFirst();
    }

    public List<MajorPredictionVariant> majorPredictionVariants(int cardId) {
        return required(majorPredictions, cardId, MAJOR_DESCRIPTION);
    }

    public String majorPrediction(int cardId) {
        return majorPrediction(cardId, 0);
    }

    public String majorPrediction(int cardId, int variantIndex) {
        List<MajorPredictionVariant> variants = majorPredictionVariants(cardId);
        if (variantIndex < 0 || variantIndex >= variants.size()) {
            throw new IllegalArgumentException("Неизвестный вариант старшего аркана: " + variantIndex);
        }
        MajorPredictionVariant prediction = variants.get(variantIndex);
        return prediction.energy() + "\n" + prediction.action();
    }

    public List<String> predictionX3Variants(int cardId, int position) {
        return required(threeCardPredictions, cardId, CARD_DESCRIPTION).variants(position);
    }

    public String predictionX3(int cardId, int position) {
        return predictionX3Variants(cardId, position).getFirst();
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

    private static Map<Integer, List<String>> indexTextPredictions(
            List<TextPrediction> entries,
            int expectedCount,
            String resource
    ) {
        requireList(entries, resource);
        Map<Integer, List<String>> result = new HashMap<>();
        for (TextPrediction entry : entries) {
            requireEntry(entry, resource);
            requireId(entry.id(), expectedCount, resource);
            List<String> variants = requireVariants(entry.variants(), resource + " id " + entry.id());
            if (result.put(entry.id(), variants) != null) {
                throw new IllegalStateException("Дублируется id " + entry.id() + " в " + resource);
            }
        }
        requireComplete(result, expectedCount, resource);
        return Map.copyOf(result);
    }

    private static Map<Integer, List<MajorPredictionVariant>> indexMajorPredictions(List<MajorPrediction> entries) {
        String resource = MAJOR_ONE_RESOURCE;
        requireList(entries, resource);
        Map<Integer, List<MajorPredictionVariant>> result = new HashMap<>();
        for (MajorPrediction entry : entries) {
            requireEntry(entry, resource);
            requireId(entry.id(), MAJOR_COUNT, resource);
            List<MajorPredictionVariant> variants = requireMajorVariants(entry, resource);
            if (result.put(entry.id(), variants) != null) {
                throw new IllegalStateException("Дублируется id " + entry.id() + " в " + resource);
            }
        }
        requireComplete(result, MAJOR_COUNT, resource);
        return Map.copyOf(result);
    }

    private static List<MajorPredictionVariant> requireMajorVariants(MajorPrediction entry, String resource) {
        String field = resource + " id " + entry.id();
        requireVariantCount(entry.variants(), field);
        List<MajorPredictionVariant> variants = new ArrayList<>(VARIANT_COUNT);
        for (int variantIndex = 0; variantIndex < entry.variants().size(); variantIndex++) {
            MajorPredictionVariant variant = entry.variants().get(variantIndex);
            if (variant == null) {
                throw new IllegalStateException("Пустой вариант: " + field + " variants[" + variantIndex + "]");
            }
            requireText(variant.energy(), field + " variants[" + variantIndex + "].energy");
            requireText(variant.action(), field + " variants[" + variantIndex + "].action");
            variants.add(variant);
        }
        return List.copyOf(variants);
    }

    private static Map<Integer, ThreeCardPrediction> indexThreeCardPredictions(List<ThreeCardPrediction> entries) {
        String resource = THREE_CARD_RESOURCE;
        requireList(entries, resource);
        Map<Integer, ThreeCardPrediction> result = new HashMap<>();
        for (ThreeCardPrediction entry : entries) {
            requireEntry(entry, resource);
            requireId(entry.id(), CARD_COUNT, resource);
            String field = resource + " id " + entry.id();
            ThreeCardPrediction validated = new ThreeCardPrediction(
                    entry.id(),
                    requireVariants(entry.past(), field + " past"),
                    requireVariants(entry.present(), field + " present"),
                    requireVariants(entry.future(), field + " future")
            );
            if (result.put(validated.id(), validated) != null) {
                throw new IllegalStateException("Дублируется id " + validated.id() + " в " + resource);
            }
        }
        requireComplete(result, CARD_COUNT, resource);
        return Map.copyOf(result);
    }

    private static List<String> requireVariants(List<String> variants, String field) {
        requireVariantCount(variants, field);
        for (String variant : variants) {
            requireText(variant, field);
        }
        return List.copyOf(variants);
    }

    private static void requireVariantCount(List<?> variants, String field) {
        if (variants == null || variants.size() != VARIANT_COUNT) {
            throw new IllegalStateException("Ожидалось " + VARIANT_COUNT + " варианта: " + field);
        }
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

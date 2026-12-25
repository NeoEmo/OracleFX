package org.fxstudy.oraclefx.logic.service.game;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.deck.TarotDeck;
import org.fxstudy.oraclefx.logic.model.prediction.MajorPrediction;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.spread.ReadingComposer;
import org.fxstudy.oraclefx.logic.model.spread.SpreadSession;
import org.fxstudy.oraclefx.logic.service.content.RandomVariantSelector;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;

/**
 * Гадание на двух колодах: полной и старших арканов. Ход расклада
 * вытягивает карты по одной на клик и собирает предсказание после выбора всех позиций.
 */
public final class TarotService {
    private final Map<InterfaceLanguage, TarotCatalog> catalogs;
    private final Map<DeckKind, TarotDeck> decks;
    private final RandomVariantSelector variantSelector;
    private InterfaceLanguage language;

    public TarotService() {
        this(RandomGenerator.getDefault());
    }

    public TarotService(RandomGenerator random) {
        this(defaultCatalogs(), InterfaceLanguage.RU, random);
    }

    public TarotService(RandomGenerator random, InterfaceLanguage language) {
        this(defaultCatalogs(), language, random);
    }

    public TarotService(TarotCatalog catalog, RandomGenerator random) {
        this(catalogsWithRussian(catalog), InterfaceLanguage.RU, random);
    }

    public TarotService(TarotCatalog ruCatalog, TarotCatalog enCatalog, RandomGenerator random) {
        this(Map.of(InterfaceLanguage.RU, ruCatalog, InterfaceLanguage.EN, enCatalog), InterfaceLanguage.RU, random);
    }

    public TarotService(
            TarotCatalog ruCatalog,
            TarotCatalog enCatalog,
            InterfaceLanguage language,
            RandomGenerator random
    ) {
        this(Map.of(InterfaceLanguage.RU, ruCatalog, InterfaceLanguage.EN, enCatalog), language, random);
    }

    public TarotService(
            Map<InterfaceLanguage, TarotCatalog> catalogs,
            InterfaceLanguage language,
            RandomGenerator random
    ) {
        Objects.requireNonNull(catalogs, "catalogs");
        Map<InterfaceLanguage, TarotCatalog> validatedCatalogs = new EnumMap<>(InterfaceLanguage.class);
        for (InterfaceLanguage supportedLanguage : InterfaceLanguage.values()) {
            validatedCatalogs.put(
                    supportedLanguage,
                    Objects.requireNonNull(catalogs.get(supportedLanguage), "catalogs[" + supportedLanguage + "]")
            );
        }
        this.catalogs = Map.copyOf(validatedCatalogs);
        this.language = Objects.requireNonNull(language, "language");
        RandomGenerator sharedRandom = Objects.requireNonNull(random, "random");
        this.variantSelector = new RandomVariantSelector(sharedRandom);
        Map<DeckKind, TarotDeck> deckMap = new EnumMap<>(DeckKind.class);
        deckMap.put(DeckKind.FULL, new TarotDeck(DeckKind.FULL, sharedRandom));
        deckMap.put(DeckKind.MAJOR_ARCANA, new TarotDeck(DeckKind.MAJOR_ARCANA, sharedRandom));
        this.decks = Map.copyOf(deckMap);
    }

    /**
     * Начинает интерактивный расклад выбранного размера. Если в нужной колоде
     * не хватает карт, перемешивает только её и сообщает об этом в ходе расклада.
     */
    public SpreadSession startSpread(DeckKind kind, SpreadSize size) {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(size, "size");
        TarotCatalog catalog = catalogFor(language);
        TarotDeck deck = deckFor(kind);
        int cardCount = size.count();
        boolean hasAutoShuffled = resetDeckIfShort(deck, cardCount);
        ReadingComposer composer = session -> composeSpread(catalog, kind, size, session.drawnCards());
        return new SpreadSession(deck, kind, cardCount, Optional.empty(), hasAutoShuffled, composer);
    }

    /**
     * Начинает ответ на вопрос: одна карта полной колоды, ответ форматируется
     * на языке, переданном в момент запуска вопроса.
     */
    public SpreadSession startQuestion(String questionText, Messages messages) {
        Objects.requireNonNull(messages, "messages");
        TarotCatalog catalog = catalogFor(messages.language());
        QuestionText question = QuestionText.fromInput(questionText);
        if (question.isEmpty()) {
            throw new IllegalArgumentException("Пустой вопрос");
        }
        TarotDeck deck = deckFor(DeckKind.FULL);
        boolean hasAutoShuffled = resetDeckIfShort(deck, SpreadSize.ONE.count());
        ReadingComposer composer =
                session -> composeQuestion(question, messages, catalog, session.drawnCards().getFirst());
        return new SpreadSession(
                deck,
                DeckKind.FULL,
                SpreadSize.ONE.count(),
                Optional.of(question),
                hasAutoShuffled,
                composer
        );
    }

    /**
     * Возвращает текущий язык контента каталога.
     */
    public InterfaceLanguage language() {
        return language;
    }

    /**
     * Переключает язык контента для последующих раскладов.
     */
    public void setLanguage(InterfaceLanguage language) {
        this.language = Objects.requireNonNull(language, "language");
    }

    /**
     * Возвращает название карты из каталога контента текущего языка.
     */
    public String cardName(Card card) {
        Objects.requireNonNull(card, "card");
        return catalogFor(language).cardName(card.id());
    }

    /**
     * Возвращает число невытянутых карт в колоде выбранного вида.
     */
    public int remainingCardCount(DeckKind kind) {
        return deckFor(kind).remaining();
    }

    /**
     * Возвращает общее число карт в колоде выбранного вида.
     */
    public int totalCardCount(DeckKind kind) {
        return deckFor(kind).totalCardCount();
    }

    /**
     * Сбрасывает обе колоды: возвращает все карты, перемешивает и очищает сброс.
     */
    public void resetDecks() {
        decks.values().forEach(TarotDeck::reset);
    }

    private TarotDeck deckFor(DeckKind kind) {
        Objects.requireNonNull(kind, "kind");
        return decks.get(kind);
    }

    private TarotCatalog catalogFor(InterfaceLanguage targetLanguage) {
        return Objects.requireNonNull(catalogs.get(targetLanguage), "catalog");
    }

    /**
     * Автоматически перемешивает колоду, если в ней меньше карт, чем нужно для хода.
     */
    private static boolean resetDeckIfShort(TarotDeck deck, int requiredCards) {
        if (deck.remaining() >= requiredCards) {
            return false;
        }
        deck.reset();
        return true;
    }

    private Reading composeSpread(TarotCatalog catalog, DeckKind kind, SpreadSize size, List<Card> cards) {
        String cardsText = cards
            .stream()
            .map(card -> catalog.cardName(card.id()))
            .collect(Collectors.joining("\n\n"));
        String prediction = size == SpreadSize.ONE
                ? singleCardPrediction(catalog, kind, cards.getFirst())
                : threeCardPrediction(catalog, cards);
        return new Reading(cards, cardsText, prediction);
    }

    private String singleCardPrediction(TarotCatalog catalog, DeckKind kind, Card card) {
        if (kind == DeckKind.MAJOR_ARCANA) {
            MajorPrediction.Variant variant = variantSelector.pick(catalog.majorPredictionVariants(card.id()));
            return formatMajorPrediction(variant);
        }
        return variantSelector.pick(catalog.predictionVariants(card.id()));
    }

    private static String formatMajorPrediction(MajorPrediction.Variant variant) {
        return variant.energy() + "\n" + variant.action();
    }

    private static Map<InterfaceLanguage, TarotCatalog> defaultCatalogs() {
        Map<InterfaceLanguage, TarotCatalog> result = new EnumMap<>(InterfaceLanguage.class);
        for (InterfaceLanguage supportedLanguage : InterfaceLanguage.values()) {
            result.put(supportedLanguage, TarotCatalog.standard(supportedLanguage));
        }
        return result;
    }

    private static Map<InterfaceLanguage, TarotCatalog> catalogsWithRussian(TarotCatalog catalog) {
        TarotCatalog russianCatalog = Objects.requireNonNull(catalog, "catalog");
        return Map.of(
                InterfaceLanguage.RU,
                russianCatalog,
                InterfaceLanguage.EN,
                TarotCatalog.standard(InterfaceLanguage.EN)
        );
    }

    private Reading composeQuestion(QuestionText question, Messages messages, TarotCatalog catalog, Card card) {
        String userPrediction = variantSelector.pick(catalog.userPredictionVariants(card.id()));
        String prediction = messages.questionAnswer(question.text(), userPrediction);
        return new Reading(List.of(card), catalog.cardName(card.id()), prediction);
    }

    private String threeCardPrediction(TarotCatalog catalog, List<Card> cards) {
        List<String> lines = new ArrayList<>(SpreadPosition.values().length);
        for (SpreadPosition position : SpreadPosition.values()) {
            Card card = cards.get(position.index());
            List<String> variants = catalog.predictionX3Variants(card.id(), position.index());
            lines.add(variantSelector.pick(variants));
        }
        return String.join("\n\n", lines);
    }
}

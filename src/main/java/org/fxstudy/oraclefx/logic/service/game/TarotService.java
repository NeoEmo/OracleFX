package org.fxstudy.oraclefx.logic.service.game;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.deck.TarotDeck;
import org.fxstudy.oraclefx.logic.model.prediction.DailyPredictionVariant;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingDefinition;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.prediction.VariantIndices;
import org.fxstudy.oraclefx.logic.model.spread.ReadingComposer;
import org.fxstudy.oraclefx.logic.model.spread.SpreadSession;
import org.fxstudy.oraclefx.logic.service.content.RandomVariantSelector;
import org.fxstudy.oraclefx.logic.service.content.ReadingRegistry;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;

/**
 * Гадание на двух колодах: полной и старших арканов. Ход расклада
 * вытягивает карты по одной на клик и собирает предсказание после выбора всех позиций.
 */
public final class TarotService {
    private final EnumMap<InterfaceLanguage, TarotCatalog> catalogs;
    private final Map<DeckKind, TarotDeck> decks;
    private final RandomVariantSelector variantSelector;
    private InterfaceLanguage language;

    public TarotService() {
        this(RandomGenerator.getDefault());
    }

    public TarotService(RandomGenerator random) {
        this(emptyCatalogs(), InterfaceLanguage.RU, random);
    }

    public TarotService(RandomGenerator random, InterfaceLanguage language) {
        this(emptyCatalogs(), language, random);
    }

    public TarotService(TarotCatalog catalog, RandomGenerator random) {
        this(singleCatalog(catalog), InterfaceLanguage.RU, random);
    }

    public TarotService(TarotCatalog ruCatalog, TarotCatalog enCatalog, RandomGenerator random) {
        this(twoCatalogs(ruCatalog, enCatalog), InterfaceLanguage.RU, random);
    }

    public TarotService(
            TarotCatalog ruCatalog,
            TarotCatalog enCatalog,
            InterfaceLanguage language,
            RandomGenerator random
    ) {
        this(twoCatalogs(ruCatalog, enCatalog), language, random);
    }

    public TarotService(
            Map<InterfaceLanguage, TarotCatalog> catalogs,
            InterfaceLanguage language,
            RandomGenerator random
    ) {
        this(completeCatalogs(catalogs), language, random);
    }

    private TarotService(
            EnumMap<InterfaceLanguage, TarotCatalog> explicitCatalogs,
            InterfaceLanguage language,
            RandomGenerator random
    ) {
        this.catalogs = Objects.requireNonNull(explicitCatalogs, "catalogs");
        this.language = Objects.requireNonNull(language, "language");
        RandomGenerator sharedRandom = Objects.requireNonNull(random, "random");
        this.variantSelector = new RandomVariantSelector(sharedRandom);
        Map<DeckKind, TarotDeck> deckMap = new EnumMap<>(DeckKind.class);
        deckMap.put(DeckKind.FULL, new TarotDeck(DeckKind.FULL, sharedRandom));
        deckMap.put(DeckKind.MAJOR_ARCANA, new TarotDeck(DeckKind.MAJOR_ARCANA, sharedRandom));
        this.decks = Map.copyOf(deckMap);
    }

    /**
     * Начинает гадание из реестра на совместимой колоде: {@code daily} выводит
     * пять секций дневного предсказания, {@code three_card} — расклад на три карты.
     */
    public SpreadSession startReading(ReadingId readingId, DeckKind kind) {
        Objects.requireNonNull(readingId, "readingId");
        Objects.requireNonNull(kind, "kind");
        ReadingRegistry registry = ReadingRegistry.standard();
        registry.requireCompatible(readingId, kind);
        return switch (readingId) {
            case DAILY -> startDaily(kind);
            case THREE_CARD -> startSpread(kind, SpreadSize.THREE);
        };
    }

    /**
     * Начинает интерактивный расклад выбранного размера. Одна карта использует
     * единое дневное предсказание из пяти секций; если в нужной колоде не
     * хватает карт, перемешивает только её и сообщает об этом в ходе расклада.
     * Текст собирается по языку, актуальному на момент завершения.
     */
    public SpreadSession startSpread(DeckKind kind, SpreadSize size) {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(size, "size");
        if (size == SpreadSize.ONE) {
            return startDaily(kind);
        }
        TarotDeck deck = deckFor(kind);
        int cardCount = size.count();
        boolean hasAutoShuffled = resetDeckIfShort(deck, cardCount);
        ReadingComposer composer = session -> composeSpread(session, catalogFor(language), new Messages(language), null);
        return new SpreadSession(deck, kind, cardCount, Optional.empty(), hasAutoShuffled, composer);
    }

    private SpreadSession startDaily(DeckKind kind) {
        Objects.requireNonNull(kind, "kind");
        TarotDeck deck = deckFor(kind);
        boolean hasAutoShuffled = resetDeckIfShort(deck, SpreadSize.ONE.count());
        ReadingComposer composer = session -> composeSpread(session, catalogFor(language), new Messages(language), null);
        return new SpreadSession(deck, kind, SpreadSize.ONE.count(), Optional.empty(), hasAutoShuffled, composer);
    }

    /**
     * Начинает ответ на вопрос: одна карта полной колоды, ответ форматируется
     * на языке, переданном в момент запуска вопроса.
     */
    public SpreadSession startQuestion(String questionText, Messages messages) {
        Objects.requireNonNull(messages, "messages");
        QuestionText question = QuestionText.fromInput(questionText);
        if (question.isEmpty()) {
            throw new IllegalArgumentException("Пустой вопрос");
        }
        TarotDeck deck = deckFor(DeckKind.FULL);
        boolean hasAutoShuffled = resetDeckIfShort(deck, SpreadSize.ONE.count());
        TarotCatalog launchCatalog = catalogFor(messages.language());
        ReadingComposer composer = session -> composeQuestion(session, question, messages, launchCatalog, null);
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
     * Собирает подписи карт в порядке вытягивания через двойной перевод строки,
     * на указанном языке.
     */
    public String cardsText(List<Integer> cardIds, InterfaceLanguage targetLanguage) {
        Objects.requireNonNull(cardIds, "cardIds");
        Objects.requireNonNull(targetLanguage, "targetLanguage");
        TarotCatalog catalog = catalogFor(targetLanguage);
        return resolveCards(cardIds)
            .stream()
            .map(card -> catalog.cardName(card.id()))
            .collect(Collectors.joining("\n\n"));
    }

    /**
     * Пересобирает предсказание сохранённого гадания по идентификатору из
     * реестра на языке переданных сообщений из карт и фиксированных индексов
     * вариантов без случайного выбора и изменения состояния колод.
     */
    public Reading restoreReading(
            ReadingId readingId,
            DeckKind deckKind,
            List<Integer> cardIds,
            VariantIndices variantIndices,
            Messages messages
    ) {
        Objects.requireNonNull(readingId, "readingId");
        Objects.requireNonNull(deckKind, "deckKind");
        Objects.requireNonNull(cardIds, "cardIds");
        Objects.requireNonNull(variantIndices, "variantIndices");
        Objects.requireNonNull(messages, "messages");
        ReadingRegistry registry = ReadingRegistry.standard();
        ReadingDefinition definition = registry.require(readingId);
        registry.requireCompatible(readingId, deckKind);
        List<Card> cards = resolveCards(cardIds);
        if (cards.size() != definition.cardCount()) {
            throw new IllegalArgumentException(
                    "Число карт не совпадает с гаданием " + readingId.code() + ": " + cards.size()
            );
        }
        TarotCatalog catalog = catalogFor(messages.language());
        return switch (readingId) {
            case DAILY -> composeSpread(SpreadSize.ONE, cards, catalog, messages, variantIndices);
            case THREE_CARD -> composeSpread(SpreadSize.THREE, cards, catalog, messages, variantIndices);
        };
    }

    /**
     * Пересобирает предсказание сохранённого гадания на языке переданных
     * сообщений из вида колоды/размера расклада, вопроса, карт и фиксированных
     * индексов вариантов без случайного выбора и изменения состояния колод.
     */
    public Reading restoreReading(
            DeckKind deckKind,
            SpreadSize spreadSize,
            Optional<String> question,
            List<Integer> cardIds,
            VariantIndices variantIndices,
            Messages messages
    ) {
        Objects.requireNonNull(deckKind, "deckKind");
        Objects.requireNonNull(spreadSize, "spreadSize");
        Optional<QuestionText> normalizedQuestion = Objects
            .requireNonNull(question, "question")
            .map(QuestionText::fromInput)
            .filter(candidate -> !candidate.isEmpty());
        Objects.requireNonNull(cardIds, "cardIds");
        Objects.requireNonNull(variantIndices, "variantIndices");
        Objects.requireNonNull(messages, "messages");
        List<Card> cards = resolveCards(cardIds);
        if (cards.size() != spreadSize.count()) {
            throw new IllegalArgumentException(
                    "Число карт не совпадает с размером расклада: " + cards.size() + " != " + spreadSize.count()
            );
        }
        TarotCatalog catalog = catalogFor(messages.language());
        if (normalizedQuestion.isPresent()) {
            if (spreadSize != SpreadSize.ONE) {
                throw new IllegalArgumentException("Вопрос несовместим с раскладом из "
                        + spreadSize.count()
                        + " карт");
            }
            if (deckKind != DeckKind.FULL) {
                throw new IllegalArgumentException("Вопрос несовместим с колодой " + deckKind);
            }
            return composeQuestion(cards, normalizedQuestion.get(), messages, catalog, variantIndices);
        }
        return composeSpread(spreadSize, cards, catalog, messages, variantIndices);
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

    /**
     * Пересобирает текущий ход на языке переданных сообщений без повторного
     * случайного выбора: для завершённого расклада сохраняются индексы вариантов,
     * а незавершённый ход получает новый компоновщик для будущего завершения.
     */
    public Optional<Reading> relocalize(SpreadSession session, Messages messages) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(messages, "messages");
        InterfaceLanguage targetLanguage = messages.language();
        TarotCatalog targetCatalog = catalogFor(targetLanguage);
        Optional<QuestionText> question = session.question().map(QuestionText::fromInput);
        ReadingComposer futureComposer = session.isQuestion()
                ? spreadSession -> composeQuestion(spreadSession, question.orElseThrow(), messages, targetCatalog, null)
                : spreadSession -> composeSpread(spreadSession, targetCatalog, messages, null);
        if (!session.isComplete() || !session.hasCompletedReading()) {
            session.replaceReadingComposer(futureComposer);
            language = targetLanguage;
            return Optional.empty();
        }
        VariantIndices fixedIndices = session.complete().variantIndices();
        ReadingComposer relocalizedComposer = session.isQuestion()
                ? spreadSession -> composeQuestion(
                        spreadSession,
                        question.orElseThrow(),
                        messages,
                        targetCatalog,
                        fixedIndices
        )
                : spreadSession -> composeSpread(spreadSession, targetCatalog, messages, fixedIndices);
        Reading reading = session.recompose(relocalizedComposer);
        language = targetLanguage;
        return Optional.of(reading);
    }

    private TarotDeck deckFor(DeckKind kind) {
        Objects.requireNonNull(kind, "kind");
        return decks.get(kind);
    }

    private synchronized TarotCatalog catalogFor(InterfaceLanguage targetLanguage) {
        Objects.requireNonNull(targetLanguage, "language");
        TarotCatalog catalog = catalogs.get(targetLanguage);
        if (catalog == null) {
            catalog = TarotCatalog.standard(targetLanguage);
            catalogs.put(targetLanguage, catalog);
        }
        return catalog;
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

    private Reading composeSpread(
            SpreadSession session,
            TarotCatalog catalog,
            Messages messages,
            VariantIndices fixedIndices
    ) {
        SpreadSize size = session.totalPositions() == SpreadSize.THREE.count() ? SpreadSize.THREE : SpreadSize.ONE;
        return composeSpread(size, session.drawnCards(), catalog, messages, fixedIndices);
    }

    private Reading composeSpread(
            SpreadSize size,
            List<Card> cards,
            TarotCatalog catalog,
            Messages messages,
            VariantIndices fixedIndices
    ) {
        if (cards.isEmpty()) {
            throw new IllegalArgumentException("Расклад должен содержать хотя бы одну карту");
        }
        String cardsText = cards
            .stream()
            .map(card -> catalog.cardName(card.id()))
            .collect(Collectors.joining("\n\n"));
        VariantIndices indices = fixedIndices != null ? fixedIndices : selectSpreadVariants(catalog, size, cards);
        String prediction = size == SpreadSize.ONE
                ? dailyPrediction(catalog, messages, cards.getFirst(), indices)
                : threeCardPrediction(catalog, cards, indices);
        return new Reading(cards, cardsText, prediction, indices);
    }

    private static List<Card> resolveCards(List<Integer> cardIds) {
        Objects.requireNonNull(cardIds, "cardIds");
        Map<Integer, Card> cardsById = new HashMap<>();
        for (Card card : DeckKind.FULL.buildCards()) {
            cardsById.put(card.id(), card);
        }
        List<Card> cards = new ArrayList<>(cardIds.size());
        for (int cardId : cardIds) {
            Card card = cardsById.get(cardId);
            if (card == null) {
                throw new IllegalArgumentException("Неизвестный id карты: " + cardId);
            }
            cards.add(card);
        }
        return List.copyOf(cards);
    }

    private VariantIndices selectSpreadVariants(TarotCatalog catalog, SpreadSize size, List<Card> cards) {
        if (size == SpreadSize.THREE) {
            int[] selected = new int[SpreadPosition.values().length];
            for (SpreadPosition position : SpreadPosition.values()) {
                Card card = cards.get(position.index());
                List<String> variants = catalog.predictionX3Variants(card.id(), position.index());
                selected[position.index()] = variantSelector.pickIndex(variants.size());
            }
            return VariantIndices.of(selected);
        }
        Card card = cards.getFirst();
        List<DailyPredictionVariant> variants = catalog.dailyPredictionVariants(card.id());
        return VariantIndices.of(variantSelector.pickIndex(variants.size()));
    }

    private static String dailyPrediction(TarotCatalog catalog, Messages messages, Card card, VariantIndices indices) {
        requireIndexCount(indices, 1);
        DailyPredictionVariant variant = catalog.dailyPrediction(card.id(), indices.at(0));
        return messages.dailyPrediction(variant);
    }

    private static EnumMap<InterfaceLanguage, TarotCatalog> emptyCatalogs() {
        return new EnumMap<>(InterfaceLanguage.class);
    }

    private static EnumMap<InterfaceLanguage, TarotCatalog> singleCatalog(TarotCatalog catalog) {
        EnumMap<InterfaceLanguage, TarotCatalog> catalogs = emptyCatalogs();
        catalogs.put(InterfaceLanguage.RU, Objects.requireNonNull(catalog, "catalog"));
        return catalogs;
    }

    private static EnumMap<InterfaceLanguage, TarotCatalog> twoCatalogs(TarotCatalog ruCatalog, TarotCatalog enCatalog) {
        EnumMap<InterfaceLanguage, TarotCatalog> catalogs = emptyCatalogs();
        catalogs.put(InterfaceLanguage.RU, Objects.requireNonNull(ruCatalog, "ruCatalog"));
        catalogs.put(InterfaceLanguage.EN, Objects.requireNonNull(enCatalog, "enCatalog"));
        return catalogs;
    }

    private static EnumMap<InterfaceLanguage, TarotCatalog> completeCatalogs(
            Map<InterfaceLanguage, TarotCatalog> catalogs
    ) {
        Objects.requireNonNull(catalogs, "catalogs");
        EnumMap<InterfaceLanguage, TarotCatalog> validatedCatalogs = emptyCatalogs();
        for (InterfaceLanguage supportedLanguage : InterfaceLanguage.values()) {
            validatedCatalogs.put(
                    supportedLanguage,
                    Objects.requireNonNull(catalogs.get(supportedLanguage), "catalogs[" + supportedLanguage + "]")
            );
        }
        return validatedCatalogs;
    }

    private Reading composeQuestion(
            SpreadSession session,
            QuestionText question,
            Messages messages,
            TarotCatalog catalog,
            VariantIndices fixedIndices
    ) {
        return composeQuestion(session.drawnCards(), question, messages, catalog, fixedIndices);
    }

    private Reading composeQuestion(
            List<Card> cards,
            QuestionText question,
            Messages messages,
            TarotCatalog catalog,
            VariantIndices fixedIndices
    ) {
        if (cards.isEmpty()) {
            throw new IllegalArgumentException("Ответ на вопрос должен содержать карту");
        }
        Card card = cards.getFirst();
        VariantIndices indices;
        if (fixedIndices != null) {
            requireIndexCount(fixedIndices, 1);
            indices = fixedIndices;
        } else {
            List<String> variants = catalog.userPredictionVariants(card.id());
            indices = VariantIndices.of(variantSelector.pickIndex(variants.size()));
        }
        String userPrediction = variantAt(catalog.userPredictionVariants(card.id()), indices.at(0));
        String prediction = messages.questionAnswer(question.text(), userPrediction);
        return new Reading(List.of(card), catalog.cardName(card.id()), prediction, indices);
    }

    private static String threeCardPrediction(TarotCatalog catalog, List<Card> cards, VariantIndices indices) {
        requireIndexCount(indices, SpreadPosition.values().length);
        List<String> lines = new ArrayList<>(SpreadPosition.values().length);
        for (SpreadPosition position : SpreadPosition.values()) {
            Card card = cards.get(position.index());
            List<String> variants = catalog.predictionX3Variants(card.id(), position.index());
            lines.add(variantAt(variants, indices.at(position.index())));
        }
        return String.join("\n\n", lines);
    }

    private static String variantAt(List<String> variants, int variantIndex) {
        if (variantIndex < 0 || variantIndex >= variants.size()) {
            throw new IllegalArgumentException("Неизвестный вариант предсказания: " + variantIndex);
        }
        return variants.get(variantIndex);
    }

    private static void requireIndexCount(VariantIndices indices, int expectedCount) {
        if (indices.size() != expectedCount) {
            throw new IllegalArgumentException(
                    "Ожидалось индексов вариантов: " + expectedCount + ", получено: " + indices.size()
            );
        }
    }
}

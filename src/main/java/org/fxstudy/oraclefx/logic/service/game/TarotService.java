package org.fxstudy.oraclefx.logic.service.game;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.deck.TarotDeck;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.spread.ReadingComposer;
import org.fxstudy.oraclefx.logic.model.spread.SpreadSession;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;

/**
 * Гадание на двух колодах: полной и старших арканов. Ход расклада
 * вытягивает карты по одной на клик и собирает предсказание после выбора всех позиций.
 */
public final class TarotService {
    private final TarotCatalog catalog;
    private final Map<DeckKind, TarotDeck> decks;
    private final Map<DeckKind, BiFunction<TarotCatalog, Card, String>> predictionStrategies;

    public TarotService() {
        this(TarotCatalog.standard(), RandomGenerator.getDefault());
    }

    public TarotService(TarotCatalog catalog, RandomGenerator random) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        Objects.requireNonNull(random, "random");
        Map<DeckKind, TarotDeck> deckMap = new EnumMap<>(DeckKind.class);
        deckMap.put(DeckKind.FULL, new TarotDeck(DeckKind.FULL, random));
        deckMap.put(DeckKind.MAJOR_ARCANA, new TarotDeck(DeckKind.MAJOR_ARCANA, random));
        this.decks = Map.copyOf(deckMap);
        this.predictionStrategies = createPredictionStrategies();
    }

    /**
     * Начинает интерактивный расклад выбранного размера. Если в нужной колоде
     * не хватает карт, перемешивает только её и сообщает об этом в ходе расклада.
     */
    public SpreadSession startSpread(DeckKind kind, SpreadSize size) {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(size, "size");
        TarotDeck deck = deckFor(kind);
        int cardCount = size.count();
        boolean hasAutoShuffled = resetDeckIfShort(deck, cardCount);
        ReadingComposer composer = session -> composeSpread(kind, size, session.drawnCards());
        return new SpreadSession(deck, kind, cardCount, Optional.empty(), hasAutoShuffled, composer);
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
        ReadingComposer composer = session -> composeQuestion(question, messages, session.drawnCards().getFirst());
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
     * Возвращает название карты из каталога контента.
     */
    public String cardName(Card card) {
        Objects.requireNonNull(card, "card");
        return catalog.cardName(card.id());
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

    private Reading composeSpread(DeckKind kind, SpreadSize size, List<Card> cards) {
        String cardsText = cards
            .stream()
            .map(card -> catalog.cardName(card.id()))
            .collect(Collectors.joining("\n\n"));
        String prediction = size == SpreadSize.ONE
                ? predictionStrategies.get(kind).apply(catalog, cards.getFirst())
                : threeCardPrediction(cards);
        return new Reading(cards, cardsText, prediction);
    }

    private Reading composeQuestion(QuestionText question, Messages messages, Card card) {
        String prediction = messages.questionAnswer(question.text(), catalog.userPrediction(card.id()));
        return new Reading(List.of(card), catalog.cardName(card.id()), prediction);
    }

    private static Map<DeckKind, BiFunction<TarotCatalog, Card, String>> createPredictionStrategies() {
        return Map.of(
                DeckKind.FULL,
                TarotService::fullDeckPrediction,
                DeckKind.MAJOR_ARCANA,
                TarotService::majorArcanaPrediction
        );
    }

    private static String fullDeckPrediction(TarotCatalog catalog, Card card) {
        return catalog.prediction(card.id());
    }

    private static String majorArcanaPrediction(TarotCatalog catalog, Card card) {
        return catalog.majorPrediction(card.id());
    }

    private String threeCardPrediction(List<Card> cards) {
        List<String> lines = new ArrayList<>(SpreadPosition.values().length);
        for (SpreadPosition position : SpreadPosition.values()) {
            Card card = cards.get(position.index());
            lines.add(catalog.predictionX3(card.id(), position.index()));
        }
        return String.join("\n\n", lines);
    }
}

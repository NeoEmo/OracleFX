package org.fxstudy.oraclefx.logic.service;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.deck.TarotDeck;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;

/**
 * Гадание на двух колодах: полной и старших арканов.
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
        this.predictionStrategies = Map.of(DeckKind.FULL, (tarotCatalog, card) -> tarotCatalog.prediction(card.id()), DeckKind.MAJOR_ARCANA, (
                                                                                                                                                     tarotCatalog,
                                                                                                                                                     card
                                                                                                                                             ) -> tarotCatalog.majorPrediction(card.id()
        ));
    }

    /**
     * Раскладывает одну или три карты из колоды выбранного вида.
     */
    public Reading spread(DeckKind kind, SpreadSize size) {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(size, "size");
        TarotDeck deck = deck(kind);
        int count = size.count();
        if (deck.remaining() < count) {
            deck.reset();
        }
        List<Card> cards = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            cards.add(deck.draw());
        }
        String cardsText = cards
            .stream()
            .map(card -> catalog.cardName(card.id()))
            .collect(Collectors.joining("\n\n"));
        String prediction = size == SpreadSize.ONE
                ? predictionStrategies.get(kind).apply(catalog, cards.getFirst())
                : threeCardPrediction(cards);
        return new Reading(cards, cardsText, prediction);
    }

    /**
     * Отвечает на вопрос одной картой полной колоды.
     */
    public Reading ask(String question) {
        Card card = decks.get(DeckKind.FULL).draw();
        String text = question == null ? "" : question;
        String prediction = Messages.questionAnswer(text, catalog.userPrediction(card.id()));
        return new Reading(List.of(card), catalog.cardName(card.id()), prediction);
    }

    /**
     * Сбрасывает обе колоды: возвращает все карты, перемешивает и очищает сброс.
     */
    public void resetDecks() {
        decks.values().forEach(TarotDeck::reset);
    }

    private TarotDeck deck(DeckKind kind) {
        return decks.get(kind);
    }

    private String threeCardPrediction(List<Card> cards) {
        List<String> lines = new ArrayList<>(cards.size());
        for (int position = 0; position < cards.size(); position++) {
            lines.add(catalog.predictionX3(cards.get(position).id(), position));
        }
        return String.join("\n\n", lines);
    }
}

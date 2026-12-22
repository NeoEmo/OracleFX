package org.fxstudy.oraclefx.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;
import org.fxstudy.oraclefx.logic.deck.DeckKind;
import org.fxstudy.oraclefx.logic.deck.TarotDeck;
import org.fxstudy.oraclefx.logic.model.Card;
import org.fxstudy.oraclefx.logic.model.SpreadSize;

/**
 * Гадание на двух колодах: полной и старших арканов.
 */
public final class TarotService {
    private final TarotCatalog catalog;
    private final TarotDeck fullDeck;
    private final TarotDeck majorDeck;

    public TarotService() {
        this(TarotCatalog.standard(), RandomGenerator.getDefault());
    }

    public TarotService(TarotCatalog catalog, RandomGenerator random) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        Objects.requireNonNull(random, "random");
        this.fullDeck = new TarotDeck(DeckKind.FULL, random);
        this.majorDeck = new TarotDeck(DeckKind.MAJOR_ARCANA, random);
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
        String prediction =
                size == SpreadSize.ONE ? kind.prediction(catalog, cards.getFirst()) : threeCardPrediction(cards);
        return new Reading(cards, cardsText, prediction);
    }

    /**
     * Отвечает на вопрос одной картой полной колоды.
     */
    public Reading ask(String question) {
        Card card = fullDeck.draw();
        String text = question == null ? "" : question;
        String prediction = Messages.questionAnswer(text, catalog.userPrediction(card.id()));
        return new Reading(List.of(card), catalog.cardName(card.id()), prediction);
    }

    /**
     * Сбрасывает обе колоды: возвращает все карты, перемешивает и очищает сброс.
     */
    public void resetDecks() {
        fullDeck.reset();
        majorDeck.reset();
    }

    private TarotDeck deck(DeckKind kind) {
        return kind == DeckKind.FULL ? fullDeck : majorDeck;
    }

    private String threeCardPrediction(List<Card> cards) {
        List<String> lines = new ArrayList<>(cards.size());
        for (int position = 0; position < cards.size(); position++) {
            lines.add(catalog.predictionX3(cards.get(position).id(), position));
        }
        return String.join("\n\n", lines);
    }
}

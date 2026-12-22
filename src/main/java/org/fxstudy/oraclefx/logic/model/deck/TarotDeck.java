package org.fxstudy.oraclefx.logic.model.deck;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;
import org.fxstudy.oraclefx.logic.model.card.Card;

/**
 * Колода таро: перемешивание Fisher–Yates, вытягивание без возврата,
 * список сброса и автоматическая пересборка при исчерпании с сохранением вида.
 */
public final class TarotDeck {
    private final DeckKind kind;
    private final RandomGenerator random;
    private final List<Card> allCards;
    private final Deque<Card> drawPile = new ArrayDeque<>();
    private final List<Card> discardPile = new ArrayList<>();

    public TarotDeck(DeckKind kind, RandomGenerator random) {
        this.kind = Objects.requireNonNull(kind, "kind");
        this.random = Objects.requireNonNull(random, "random");
        this.allCards = kind.buildCards();
        reset();
    }

    /**
     * Вытягивает верхнюю карту. Если колода пуста, собирает и перемешивает её заново.
     */
    public Card draw() {
        if (drawPile.isEmpty()) {
            reset();
        }
        Card card = drawPile.pollFirst();
        discardPile.add(card);
        return card;
    }

    /**
     * Собирает колоду заново из карт её вида, перемешивает и очищает сброс.
     */
    public void reset() {
        List<Card> shuffled = new ArrayList<>(allCards);
        for (int cardIndex = shuffled.size() - 1; cardIndex > 0; cardIndex--) {
            int swapIndex = random.nextInt(cardIndex + 1);
            Card swap = shuffled.get(cardIndex);
            shuffled.set(cardIndex, shuffled.get(swapIndex));
            shuffled.set(swapIndex, swap);
        }
        drawPile.clear();
        drawPile.addAll(shuffled);
        discardPile.clear();
    }

    public int remaining() {
        return drawPile.size();
    }

    /**
     * Общее число карт в колоде данного вида независимо от вытянутых карт.
     */
    public int totalCardCount() {
        return allCards.size();
    }

    public DeckKind kind() {
        return kind;
    }

    public boolean isExhausted() {
        return drawPile.isEmpty();
    }

    /**
     * Карты, уже вытянутые из колоды и ожидающие нового перемешивания.
     */
    public List<Card> discard() {
        return List.copyOf(discardPile);
    }
}

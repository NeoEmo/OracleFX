package org.fxstudy.oraclefx.logic.model.spread;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.deck.TarotDeck;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;

/**
 * Интерактивный ход расклада или вопроса: карты вытягиваются по одной на клик,
 * а итоговое предсказание собирается только после заполнения всех позиций.
 */
public final class SpreadSession {
    private final TarotDeck deck;
    private final DeckKind deckKind;
    private final int totalPositions;
    private final Optional<QuestionText> question;
    private final Optional<ReadingId> readingId;
    private final boolean hasAutoShuffled;
    private final List<Card> drawnCards = new ArrayList<>();
    private ReadingComposer readingComposer;
    private Reading completedReading;

    public SpreadSession(
            TarotDeck deck,
            DeckKind deckKind,
            int totalPositions,
            Optional<QuestionText> question,
            boolean hasAutoShuffled,
            ReadingComposer readingComposer
    ) {
        this(deck, deckKind, totalPositions, question, Optional.empty(), hasAutoShuffled, readingComposer);
    }

    public SpreadSession(
            TarotDeck deck,
            DeckKind deckKind,
            int totalPositions,
            Optional<QuestionText> question,
            Optional<ReadingId> readingId,
            boolean hasAutoShuffled,
            ReadingComposer readingComposer
    ) {
        this.deck = Objects.requireNonNull(deck, "deck");
        this.deckKind = Objects.requireNonNull(deckKind, "deckKind");
        this.readingId = Objects.requireNonNull(readingId, "readingId");
        this.readingComposer = Objects.requireNonNull(readingComposer, "readingComposer");
        if (totalPositions <= 0) {
            throw new IllegalArgumentException("Число позиций расклада должно быть положительным: " + totalPositions);
        }
        if (totalPositions > deck.remaining()) {
            throw new IllegalArgumentException(
                    "В колоде недостаточно карт для позиций расклада: " + totalPositions + " > " + deck.remaining()
            );
        }
        Optional<QuestionText> requiredQuestion = Objects.requireNonNull(question, "question");
        if (requiredQuestion.isPresent() && requiredQuestion.get().isEmpty()) {
            throw new IllegalArgumentException("Текст вопроса не должен быть пустым");
        }
        this.totalPositions = totalPositions;
        this.question = requiredQuestion;
        this.hasAutoShuffled = hasAutoShuffled;
    }

    public DeckKind deckKind() {
        return deckKind;
    }

    public boolean isQuestion() {
        return question.isPresent();
    }

    public int totalPositions() {
        return totalPositions;
    }

    public int drawnCount() {
        return drawnCards.size();
    }

    public int remainingChoices() {
        return totalPositions - drawnCards.size();
    }

    public int nextPositionIndex() {
        return drawnCards.size();
    }

    public boolean isComplete() {
        return drawnCards.size() == totalPositions;
    }

    public boolean hasAutoShuffled() {
        return hasAutoShuffled;
    }

    public List<Card> drawnCards() {
        return List.copyOf(drawnCards);
    }

    public Optional<String> question() {
        return question.map(QuestionText::text);
    }

    public Optional<ReadingId> readingId() {
        return readingId;
    }

    public boolean hasCompletedReading() {
        return completedReading != null;
    }

    /**
     * Вытягивает ровно одну карту из колоды и назначает её следующей позиции по порядку кликов.
     */
    public Card drawNext() {
        if (isComplete()) {
            throw new IllegalStateException("Ход расклада уже завершён");
        }
        if (deck.remaining() == 0) {
            throw new IllegalStateException("В колоде не осталось карт для хода расклада");
        }
        Card card = deck.draw();
        drawnCards.add(card);
        return card;
    }

    /**
     * Собирает итоговое предсказание после заполнения всех позиций; повторный вызов возвращает тот же результат.
     */
    public Reading complete() {
        if (!isComplete()) {
            throw new IllegalStateException("Ход расклада ещё не завершён: осталось позиций " + remainingChoices());
        }
        if (completedReading == null) {
            completedReading = Objects.requireNonNull(readingComposer.compose(this), "reading");
        }
        return completedReading;
    }

    /**
     * Заменяет компоновщик для ещё не собранного предсказания, чтобы будущее
     * завершение использовало актуальные язык и правила.
     */
    public void replaceReadingComposer(ReadingComposer readingComposer) {
        this.readingComposer = Objects.requireNonNull(readingComposer, "readingComposer");
    }

    /**
     * Пересобирает уже готовое предсказание, сохраняя вытянутые карты.
     */
    public Reading recompose(ReadingComposer readingComposer) {
        Objects.requireNonNull(readingComposer, "readingComposer");
        if (!isComplete()) {
            throw new IllegalStateException("Ход расклада ещё не завершён: осталось позиций " + remainingChoices());
        }
        Reading previousReading = complete();
        Reading recomposedReading = Objects.requireNonNull(readingComposer.compose(this), "reading");
        if (!recomposedReading.cards().equals(previousReading.cards())) {
            throw new IllegalArgumentException("Пересборка предсказания не должна менять вытянутые карты");
        }
        completedReading = recomposedReading;
        return completedReading;
    }
}

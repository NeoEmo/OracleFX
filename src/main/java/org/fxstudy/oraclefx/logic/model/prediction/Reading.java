package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.model.card.Card;

/**
 * Результат гадания: вытянутые карты, их подписи и текст предсказания.
 */
public record Reading(List<Card> cards, String cardsText, String prediction) {
    public Reading {
        Objects.requireNonNull(cards, "cards");
        Objects.requireNonNull(cardsText, "cardsText");
        Objects.requireNonNull(prediction, "prediction");
        cards = List.copyOf(cards);
        if (new HashSet<>(cards).size() != cards.size()) {
            throw new IllegalArgumentException("Карты в раскладе не должны повторяться");
        }
    }
}

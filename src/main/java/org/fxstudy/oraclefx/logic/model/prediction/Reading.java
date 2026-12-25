package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.model.card.Card;

/**
 * Результат гадания: вытянутые карты, их подписи, текст предсказания
 * и выбранные индексы вариантов для повторной локализации.
 */
public record Reading(List<Card> cards, String cardsText, String prediction, VariantIndices variantIndices) {
    public Reading {
        Objects.requireNonNull(cards, "cards");
        Objects.requireNonNull(cardsText, "cardsText");
        Objects.requireNonNull(prediction, "prediction");
        Objects.requireNonNull(variantIndices, "variantIndices");
        cards = List.copyOf(cards);
        if (new HashSet<>(cards).size() != cards.size()) {
            throw new IllegalArgumentException("Карты в раскладе не должны повторяться");
        }
    }

    public Reading(List<Card> cards, String cardsText, String prediction) {
        this(cards, cardsText, prediction, VariantIndices.empty());
    }
}

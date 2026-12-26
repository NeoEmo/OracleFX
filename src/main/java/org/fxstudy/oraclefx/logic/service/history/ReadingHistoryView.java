package org.fxstudy.oraclefx.logic.service.history;

import java.util.Objects;

/**
 * Текст истории, восстановленный на языке текущего интерфейса; при ошибке
 * восстановления используется сохранённый снимок предсказания.
 */
public record ReadingHistoryView(
        ReadingHistoryEntry entry,
        String cardsText,
        String prediction,
        boolean predictionFromSnapshot
) {
    public ReadingHistoryView {
        Objects.requireNonNull(entry, "entry");
        Objects.requireNonNull(cardsText, "cardsText");
        Objects.requireNonNull(prediction, "prediction");
    }
}

package org.fxstudy.oraclefx.logic.service.history;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.prediction.VariantIndices;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;

/**
 * Неизменяемая запись завершённого гадания: время, вид, идентификатор гадания
 * из реестра (для новых записей), карты, индексы вариантов и снимок
 * предсказания с языком для безопасного fallback.
 */
public record ReadingHistoryEntry(
        Instant timestamp,
        ReadingKind kind,
        Optional<ReadingId> readingId,
        DeckKind deckKind,
        SpreadSize spreadSize,
        Optional<String> question,
        List<Integer> cardIds,
        VariantIndices variantIndices,
        String predictionSnapshot,
        InterfaceLanguage snapshotLanguage
) {
    public static final int FIRST_CARD_ID = 0;
    public static final int LAST_CARD_ID = 77;

    public ReadingHistoryEntry {
        Objects.requireNonNull(timestamp, "timestamp");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(readingId, "readingId");
        Objects.requireNonNull(deckKind, "deckKind");
        Objects.requireNonNull(spreadSize, "spreadSize");
        question = Objects
            .requireNonNull(question, "question")
            .map(QuestionText::fromInput)
            .filter(candidate -> !candidate.isEmpty())
            .map(QuestionText::text);
        if (kind == ReadingKind.QUESTION && question.isEmpty()) {
            throw new IllegalArgumentException("Запись вопроса должна содержать текст вопроса");
        }
        if (kind == ReadingKind.SPREAD && question.isPresent()) {
            throw new IllegalArgumentException("Запись расклада не должна содержать вопрос");
        }
        if (kind == ReadingKind.QUESTION && spreadSize != SpreadSize.ONE) {
            throw new IllegalArgumentException("Вопрос всегда использует расклад из одной карты: " + spreadSize);
        }
        cardIds = List.copyOf(Objects.requireNonNull(cardIds, "cardIds"));
        for (int cardId : cardIds) {
            if (cardId < FIRST_CARD_ID || cardId > LAST_CARD_ID) {
                throw new IllegalArgumentException("Недопустимый id карты в записи истории: " + cardId);
            }
        }
        Objects.requireNonNull(variantIndices, "variantIndices");
        Objects.requireNonNull(predictionSnapshot, "predictionSnapshot");
        if (predictionSnapshot.isBlank()) {
            throw new IllegalArgumentException("Снимок предсказания не должен быть пустым");
        }
        Objects.requireNonNull(snapshotLanguage, "snapshotLanguage");
        if (readingId.filter(ReadingId.YES_NO::equals).isPresent()) {
            if (kind != ReadingKind.SPREAD || spreadSize != SpreadSize.THREE || question.isPresent()) {
                throw new IllegalArgumentException("Запись «Да или Нет» должна быть раскладом из трёх карт без вопроса");
            }
            if (cardIds.size() != 3) {
                throw new IllegalArgumentException("Запись «Да или Нет» должна содержать три карты");
            }
        }
    }

    /**
     * Конструктор legacy-записи без идентификатора гадания.
     */
    public ReadingHistoryEntry(
            Instant timestamp,
            ReadingKind kind,
            DeckKind deckKind,
            SpreadSize spreadSize,
            Optional<String> question,
            List<Integer> cardIds,
            VariantIndices variantIndices,
            String predictionSnapshot,
            InterfaceLanguage snapshotLanguage
    ) {
        this(
                timestamp,
                kind,
                Optional.empty(),
                deckKind,
                spreadSize,
                question,
                cardIds,
                variantIndices,
                predictionSnapshot,
                snapshotLanguage
        );
    }
}

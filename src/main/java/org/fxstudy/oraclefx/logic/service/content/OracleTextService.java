package org.fxstudy.oraclefx.logic.service.content;

import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;

/**
 * Загружает текст Оракула и возвращает безопасный fallback при ошибке.
 */
public final class OracleTextService {
    private static final String MESSAGES_PARAMETER = "messages";
    private static final String FALLBACK_DRAW_PROMPT = "Вытяни карту из колоды — пусть она откроет тебе истину...";
    private static final String FALLBACK_PAST_PROMPT =
            "Выбери карту прошлого — она поведает, что привело тебя к этому вопросу...";
    private static final String FALLBACK_PRESENT_PROMPT =
            "Выбери карту настоящего — она расскажет, что происходит в твоей жизни сейчас...";
    private static final String FALLBACK_FUTURE_PROMPT = "Выбери карту будущего — она укажет, что ждёт тебя впереди...";
    private static final String FALLBACK_PAST_LABEL = "Прошлое";
    private static final String FALLBACK_PRESENT_LABEL = "Настоящее";
    private static final String FALLBACK_FUTURE_LABEL = "Будущее";
    private static final String FALLBACK_RESHUFFLE_PHRASE = "Карты в колоде закончились — я перемешиваю её заново...";
    private static final Map<SpreadPosition, String> FALLBACK_POSITION_PROMPTS = Map.of(
            SpreadPosition.PAST,
            FALLBACK_PAST_PROMPT,
            SpreadPosition.PRESENT,
            FALLBACK_PRESENT_PROMPT,
            SpreadPosition.FUTURE,
            FALLBACK_FUTURE_PROMPT
    );
    private static final Map<SpreadPosition, String> FALLBACK_POSITION_LABELS = Map.of(
            SpreadPosition.PAST,
            FALLBACK_PAST_LABEL,
            SpreadPosition.PRESENT,
            FALLBACK_PRESENT_LABEL,
            SpreadPosition.FUTURE,
            FALLBACK_FUTURE_LABEL
    );

    private OracleTextService() {
    }

    public static OracleText load(Messages messages) {
        Objects.requireNonNull(messages, MESSAGES_PARAMETER);
        return loadFrom(() -> TarotContentLoader.loadOracleText(messages.language()), messages);
    }

    static OracleText loadFrom(Supplier<OracleText> source, Messages messages) {
        Objects.requireNonNull(messages, MESSAGES_PARAMETER);
        try {
            return source.get();
        } catch (IllegalStateException exception) {
            return fallback(messages);
        }
    }

    static OracleText fallback(Messages messages) {
        Objects.requireNonNull(messages, MESSAGES_PARAMETER);
        return new OracleText(
                messages.oracleError(),
                messages.oracleErrorHint(),
                FALLBACK_DRAW_PROMPT,
                FALLBACK_POSITION_PROMPTS,
                FALLBACK_POSITION_LABELS,
                FALLBACK_RESHUFFLE_PHRASE
        );
    }
}

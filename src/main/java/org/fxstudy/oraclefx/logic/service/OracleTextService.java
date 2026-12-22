package org.fxstudy.oraclefx.logic.service;

import java.util.Objects;
import java.util.function.Supplier;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;

/**
 * Загружает текст Оракула и возвращает безопасный fallback при ошибке.
 */
public final class OracleTextService {
    private OracleTextService() {
    }

    public static OracleText load(Messages messages) {
        Objects.requireNonNull(messages, "messages");
        return loadFrom(TarotContentLoader::loadOracleText, messages);
    }

    static OracleText loadFrom(Supplier<OracleText> source, Messages messages) {
        Objects.requireNonNull(messages, "messages");
        try {
            return source.get();
        } catch (IllegalStateException exception) {
            return fallback(messages);
        }
    }

    static OracleText fallback(Messages messages) {
        return new OracleText(messages.oracleError(), messages.oracleErrorHint());
    }
}

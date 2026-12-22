package org.fxstudy.oraclefx.logic.service;

import java.util.function.Supplier;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;

/**
 * Загружает текст Оракула и возвращает безопасный fallback при ошибке.
 */
public final class OracleTextService {
    private OracleTextService() {
    }

    public static OracleText load() {
        return loadFrom(TarotContentLoader::loadOracleText);
    }

    static OracleText loadFrom(Supplier<OracleText> source) {
        try {
            return source.get();
        } catch (IllegalStateException exception) {
            return fallback();
        }
    }

    static OracleText fallback() {
        return new OracleText(Messages.oracleError(), Messages.oracleErrorHint());
    }
}

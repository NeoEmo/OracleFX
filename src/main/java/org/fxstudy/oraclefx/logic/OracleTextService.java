package org.fxstudy.oraclefx.logic;

import java.util.function.Supplier;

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
        } catch (IllegalStateException e) {
            return fallback();
        }
    }

    static OracleText fallback() {
        return new OracleText(Messages.oracleError(), Messages.oracleErrorHint());
    }
}

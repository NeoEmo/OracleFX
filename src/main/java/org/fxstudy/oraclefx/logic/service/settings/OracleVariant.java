package org.fxstudy.oraclefx.logic.service.settings;

/**
 * Вариант отрисовки сцены Оракула: быстрый базовый или детальный Canvas-рендер.
 */
public enum OracleVariant {
    FAST,
    DETAILED,;
    /**
     * Разбирает сохранённое значение без учёта регистра и пробелов вокруг.
     * Отсутствующие и повреждённые значения откатываются к {@link #FAST}.
     */
    public static OracleVariant parse(String storedValue) {
        if (storedValue == null) {
            return FAST;
        }
        String normalizedValue = storedValue.trim();
        for (OracleVariant variant : values()) {
            if (variant.name().equalsIgnoreCase(normalizedValue)) {
                return variant;
            }
        }
        return FAST;
    }

    public String storageValue() {
        return name();
    }
}

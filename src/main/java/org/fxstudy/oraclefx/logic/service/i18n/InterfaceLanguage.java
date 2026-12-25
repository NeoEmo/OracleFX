package org.fxstudy.oraclefx.logic.service.i18n;

/**
 * Язык интерфейса и локализованного контента приложения: выбирает языковой каталог
 * фикстур {@code fixtures/<code>/} и тексты интерфейса.
 */
public enum InterfaceLanguage {
    RU("ru", "Русский"),
    EN("en", "English"),;
    private final String code;
    private final String nativeName;

    InterfaceLanguage(String code, String nativeName) {
        this.code = code;
        this.nativeName = nativeName;
    }

    public String code() {
        return code;
    }

    public String nativeName() {
        return nativeName;
    }

    /**
     * Восстанавливает язык по сохранённому коду; неизвестное значение откатывается к русскому.
     */
    public static InterfaceLanguage fromCode(String storedCode) {
        if (storedCode == null) {
            return RU;
        }
        String normalizedCode = storedCode.trim();
        for (InterfaceLanguage language : values()) {
            if (language.code.equalsIgnoreCase(normalizedCode)) {
                return language;
            }
        }
        return RU;
    }
}

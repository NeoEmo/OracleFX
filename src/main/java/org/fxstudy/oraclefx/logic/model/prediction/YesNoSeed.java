package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;

/**
 * Версионированный компактный сид контента «Да или Нет» для всех языков.
 */
public record YesNoSeed(int schemaVersion, int contentVersion, Map<InterfaceLanguage, YesNoContent> languages) {
    public YesNoSeed {
        if (schemaVersion <= 0) {
            throw new IllegalArgumentException("Версия схемы сида должна быть положительной: " + schemaVersion);
        }
        if (contentVersion <= 0) {
            throw new IllegalArgumentException("Версия контента сида должна быть положительной: " + contentVersion);
        }
        Objects.requireNonNull(languages, "languages");
        EnumMap<InterfaceLanguage, YesNoContent> copy = new EnumMap<>(InterfaceLanguage.class);
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            YesNoContent content = languages.get(language);
            if (content == null) {
                throw new IllegalArgumentException("В сиде отсутствует язык " + language);
            }
            if (content.language() != language) {
                throw new IllegalArgumentException("Язык контента не совпадает с ключом сида: " + language);
            }
            if (content.contentVersion() != contentVersion) {
                throw new IllegalArgumentException("Версия контента языка не совпадает с версией сида: " + language);
            }
            copy.put(language, content);
        }
        if (languages.size() != InterfaceLanguage.values().length) {
            throw new IllegalArgumentException("В сиде есть лишние языки");
        }
        languages = Map.copyOf(copy);
    }

    public YesNoContent content(InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        YesNoContent content = languages.get(language);
        if (content == null) {
            throw new IllegalArgumentException("В сиде отсутствует язык " + language);
        }
        return content;
    }
}

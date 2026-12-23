package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Objects;
import java.util.prefs.Preferences;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;

/**
 * Сохраняет выбранный язык интерфейса в пользовательских настройках через {@link Preferences}.
 */
public final class InterfaceLanguagePreferences {
    public static final String LANGUAGE_KEY = "interface.language";
    private final Preferences preferences;

    public InterfaceLanguagePreferences(Preferences preferences) {
        this.preferences = Objects.requireNonNull(preferences, "preferences");
    }

    public static InterfaceLanguagePreferences applicationDefaults() {
        return new InterfaceLanguagePreferences(Preferences.userNodeForPackage(InterfaceLanguagePreferences.class));
    }

    public InterfaceLanguage load() {
        try {
            return InterfaceLanguage.fromCode(preferences.get(LANGUAGE_KEY, InterfaceLanguage.RU.code()));
        } catch (IllegalStateException | IllegalArgumentException | SecurityException _) {
            return InterfaceLanguage.RU;
        }
    }

    public void save(InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        try {
            preferences.put(LANGUAGE_KEY, language.code());
        } catch (IllegalStateException | SecurityException _) {
            // Настройки недоступны: выбранный язык продолжает действовать в текущем сеансе.
        }
    }
}

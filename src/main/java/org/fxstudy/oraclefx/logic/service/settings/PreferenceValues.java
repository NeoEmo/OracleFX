package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Objects;
import java.util.prefs.Preferences;

/**
 * Общие операции чтения и записи значений настроек: разбор булевых флагов и
 * безопасное сохранение при недоступном хранилище.
 */
final class PreferenceValues {
    private PreferenceValues() {
    }

    static boolean loadBoolean(Preferences preferences, String key, boolean defaultValue) {
        Objects.requireNonNull(preferences, "preferences");
        Objects.requireNonNull(key, "key");
        String storedValue = preferences.get(key, null);
        if (storedValue == null) {
            return defaultValue;
        }
        String normalizedValue = storedValue.trim();
        if ("true".equalsIgnoreCase(normalizedValue)) {
            return true;
        }
        if ("false".equalsIgnoreCase(normalizedValue)) {
            return false;
        }
        return defaultValue;
    }

    static void putBoolean(Preferences preferences, String key, boolean value) {
        Objects.requireNonNull(preferences, "preferences");
        Objects.requireNonNull(key, "key");
        preferences.put(key, Boolean.toString(value));
    }

    static int loadInt(Preferences preferences, String key, int defaultValue, int minimumValue, int maximumValue) {
        Objects.requireNonNull(preferences, "preferences");
        Objects.requireNonNull(key, "key");
        String storedValue = preferences.get(key, null);
        if (storedValue == null) {
            return defaultValue;
        }
        try {
            int parsedValue = Integer.parseInt(storedValue.trim());
            if (parsedValue < minimumValue || parsedValue > maximumValue) {
                return defaultValue;
            }
            return parsedValue;
        } catch (NumberFormatException _) {
            return defaultValue;
        }
    }

    static void putInt(Preferences preferences, String key, int value) {
        Objects.requireNonNull(preferences, "preferences");
        Objects.requireNonNull(key, "key");
        preferences.put(key, Integer.toString(value));
    }

    static void saveSafely(Runnable saveAction) {
        Objects.requireNonNull(saveAction, "saveAction");
        try {
            saveAction.run();
        } catch (IllegalStateException | SecurityException _) {
            // Настройки недоступны: выбранные значения продолжают действовать в текущем сеансе.
        }
    }
}

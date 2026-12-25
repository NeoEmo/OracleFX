package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Objects;
import java.util.prefs.Preferences;

/**
 * Сохраняет настройки графики в пользовательских настройках через {@link Preferences}.
 * Отсутствующие, повреждённые или недоступные значения откатываются к значениям
 * по умолчанию и не затрагивают остальные хранилища настроек.
 */
public final class GraphicsSettingsPreferences {
    public static final String PARTICLES_ENABLED_KEY = "graphics.particles.enabled";
    private final Preferences preferences;

    public GraphicsSettingsPreferences(Preferences preferences) {
        this.preferences = Objects.requireNonNull(preferences, "preferences");
    }

    public static GraphicsSettingsPreferences applicationDefaults() {
        return new GraphicsSettingsPreferences(Preferences.userNodeForPackage(GraphicsSettingsPreferences.class));
    }

    public GraphicsSettings load() {
        GraphicsSettings defaults = GraphicsSettings.defaults();
        try {
            return new GraphicsSettings(loadBoolean(PARTICLES_ENABLED_KEY, defaults.particlesEnabled()));
        } catch (IllegalStateException | IllegalArgumentException | SecurityException _) {
            return defaults;
        }
    }

    public void save(GraphicsSettings settings) {
        Objects.requireNonNull(settings, "settings");
        try {
            preferences.put(PARTICLES_ENABLED_KEY, Boolean.toString(settings.particlesEnabled()));
        } catch (IllegalStateException | SecurityException _) {
            // Настройки недоступны: выбранные значения продолжают действовать в текущем сеансе.
        }
    }

    private boolean loadBoolean(String key, boolean defaultValue) {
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
}

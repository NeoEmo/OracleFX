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
            return new GraphicsSettings(PreferenceValues.loadBoolean(
                    preferences,
                    PARTICLES_ENABLED_KEY,
                    defaults.particlesEnabled()
            ));
        } catch (IllegalStateException | IllegalArgumentException | SecurityException _) {
            return defaults;
        }
    }

    public void save(GraphicsSettings settings) {
        Objects.requireNonNull(settings, "settings");
        PreferenceValues.saveSafely(() -> PreferenceValues.putBoolean(
                preferences,
                PARTICLES_ENABLED_KEY,
                settings.particlesEnabled()
        ));
    }
}

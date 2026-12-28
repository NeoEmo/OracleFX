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
    public static final String MAGIC_BUTTONS_VISIBLE_KEY = "graphics.magicButtons.visible";
    public static final String MAGIC_BUTTONS_SIZE_KEY = "graphics.magicButtons.sizePercent";
    public static final String CARD_ANIMATIONS_ENABLED_KEY = "graphics.cardAnimations.enabled";
    public static final String SMOOTH_SCROLL_ENABLED_KEY = "graphics.smoothScroll.enabled";
    public static final String ORACLE_ANIMATIONS_ENABLED_KEY = "graphics.oracleAnimations.enabled";
    public static final String MAGIC_BUTTON_FLOAT_ENABLED_KEY = "graphics.magicButtonFloat.enabled";
    public static final String ORACLE_VARIANT_KEY = "graphics.oracle.variant";
    public static final String WINDOW_MODE_KEY = "graphics.window.mode";
    public static final String INTERACTIVE_OBJECTS_ENABLED_KEY = "graphics.interactiveObjects.enabled";
    public static final String BACKGROUND_EVENTS_ENABLED_KEY = "graphics.backgroundEvents.enabled";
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
            return new GraphicsSettings(
                    PreferenceValues.loadBoolean(preferences, PARTICLES_ENABLED_KEY, defaults.particlesEnabled()),
                    PreferenceValues.loadBoolean(preferences, MAGIC_BUTTONS_VISIBLE_KEY, defaults.magicButtonsVisible()),
                    PreferenceValues.loadInt(
                            preferences,
                            MAGIC_BUTTONS_SIZE_KEY,
                            defaults.magicButtonsSizePercent(),
                            GraphicsSettings.MIN_MAGIC_BUTTONS_SIZE_PERCENT,
                            GraphicsSettings.MAX_MAGIC_BUTTONS_SIZE_PERCENT
                    ),
                    PreferenceValues.loadBoolean(
                            preferences,
                            CARD_ANIMATIONS_ENABLED_KEY,
                            defaults.cardAnimationsEnabled()
                    ),
                    PreferenceValues.loadBoolean(preferences, SMOOTH_SCROLL_ENABLED_KEY, defaults.smoothScrollEnabled()),
                    PreferenceValues.loadBoolean(
                            preferences,
                            ORACLE_ANIMATIONS_ENABLED_KEY,
                            defaults.oracleAnimationsEnabled()
                    ),
                    PreferenceValues.loadBoolean(
                            preferences,
                            MAGIC_BUTTON_FLOAT_ENABLED_KEY,
                            defaults.magicButtonFloatEnabled()
                    ),
                    loadOracleVariant(preferences, defaults.oracleVariant()),
                    loadWindowMode(preferences, defaults.windowMode()),
                    PreferenceValues.loadBoolean(
                            preferences,
                            INTERACTIVE_OBJECTS_ENABLED_KEY,
                            defaults.interactiveObjectsEnabled()
                    ),
                    PreferenceValues.loadBoolean(
                            preferences,
                            BACKGROUND_EVENTS_ENABLED_KEY,
                            defaults.backgroundEventsEnabled()
                    )
            );
        } catch (IllegalStateException | IllegalArgumentException | SecurityException _) {
            return defaults;
        }
    }

    public void save(GraphicsSettings settings) {
        Objects.requireNonNull(settings, "settings");
        PreferenceValues.saveSafely(() -> {
            PreferenceValues.putBoolean(preferences, PARTICLES_ENABLED_KEY, settings.particlesEnabled());
            PreferenceValues.putBoolean(preferences, MAGIC_BUTTONS_VISIBLE_KEY, settings.magicButtonsVisible());
            PreferenceValues.putInt(preferences, MAGIC_BUTTONS_SIZE_KEY, settings.magicButtonsSizePercent());
            PreferenceValues.putBoolean(preferences, CARD_ANIMATIONS_ENABLED_KEY, settings.cardAnimationsEnabled());
            PreferenceValues.putBoolean(preferences, SMOOTH_SCROLL_ENABLED_KEY, settings.smoothScrollEnabled());
            PreferenceValues.putBoolean(preferences, ORACLE_ANIMATIONS_ENABLED_KEY, settings.oracleAnimationsEnabled());
            PreferenceValues.putBoolean(preferences, MAGIC_BUTTON_FLOAT_ENABLED_KEY, settings.magicButtonFloatEnabled());
            preferences.put(ORACLE_VARIANT_KEY, settings.oracleVariant().storageValue());
            preferences.put(WINDOW_MODE_KEY, settings.windowMode().storageValue());
            PreferenceValues.putBoolean(
                    preferences,
                    INTERACTIVE_OBJECTS_ENABLED_KEY,
                    settings.interactiveObjectsEnabled()
            );
            PreferenceValues.putBoolean(preferences, BACKGROUND_EVENTS_ENABLED_KEY, settings.backgroundEventsEnabled());
        });
    }

    private static OracleVariant loadOracleVariant(Preferences preferences, OracleVariant defaultVariant) {
        Objects.requireNonNull(preferences, "preferences");
        Objects.requireNonNull(defaultVariant, "defaultVariant");
        String storedValue = preferences.get(ORACLE_VARIANT_KEY, null);
        if (storedValue == null) {
            return defaultVariant;
        }
        return OracleVariant.parse(storedValue);
    }

    private static WindowMode loadWindowMode(Preferences preferences, WindowMode defaultMode) {
        Objects.requireNonNull(preferences, "preferences");
        Objects.requireNonNull(defaultMode, "defaultMode");
        String storedValue = preferences.get(WINDOW_MODE_KEY, null);
        if (storedValue == null) {
            return defaultMode;
        }
        return WindowMode.parse(storedValue);
    }
}

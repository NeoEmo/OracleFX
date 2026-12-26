package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Objects;
import java.util.prefs.Preferences;

/**
 * Сохраняет настройки приложения в пользовательских настройках через {@link Preferences}
 * под отдельным ключом. Отсутствующие, повреждённые или недоступные значения
 * откатываются к значениям по умолчанию и не затрагивают остальные хранилища настроек.
 */
public final class ApplicationSettingsPreferences {
    public static final String TYPING_FRAME_MILLIS_KEY = "application.typing.frameMillis";
    private final Preferences preferences;
    private final ApplicationSettings fixedSettings;

    public ApplicationSettingsPreferences(Preferences preferences) {
        this.preferences = Objects.requireNonNull(preferences, "preferences");
        this.fixedSettings = null;
    }

    private ApplicationSettingsPreferences(ApplicationSettings fixedSettings) {
        this.preferences = null;
        this.fixedSettings = Objects.requireNonNull(fixedSettings, "fixedSettings");
    }

    public static ApplicationSettingsPreferences applicationDefaults() {
        return new ApplicationSettingsPreferences(Preferences.userNodeForPackage(ApplicationSettingsPreferences.class));
    }

    /**
     * Непостоянные фиксированные настройки для старых конструкторов и тестовых швов:
     * чтение и запись не обращаются к системным {@link Preferences}.
     */
    public static ApplicationSettingsPreferences fixed(ApplicationSettings settings) {
        return new ApplicationSettingsPreferences(settings);
    }

    public boolean isFixed() {
        return fixedSettings != null;
    }

    public ApplicationSettings load() {
        if (fixedSettings != null) {
            return fixedSettings;
        }
        ApplicationSettings defaults = ApplicationSettings.defaults();
        try {
            return new ApplicationSettings(PreferenceValues.loadInt(
                    preferences,
                    TYPING_FRAME_MILLIS_KEY,
                    defaults.typingFrameMillis(),
                    ApplicationSettings.MIN_TYPING_FRAME_MILLIS,
                    ApplicationSettings.MAX_TYPING_FRAME_MILLIS
            ));
        } catch (IllegalStateException | IllegalArgumentException | SecurityException _) {
            return defaults;
        }
    }

    public void save(ApplicationSettings settings) {
        Objects.requireNonNull(settings, "settings");
        if (fixedSettings != null) {
            return;
        }
        PreferenceValues.saveSafely(() -> PreferenceValues.putInt(
                preferences,
                TYPING_FRAME_MILLIS_KEY,
                settings.typingFrameMillis()
        ));
    }
}

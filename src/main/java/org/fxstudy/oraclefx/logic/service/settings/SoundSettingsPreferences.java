package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Objects;
import java.util.prefs.Preferences;

/**
 * Сохраняет настройки звука в пользовательских настройках через {@link Preferences}.
 * Повреждённые или отсутствующие значения откатываются к значениям по умолчанию.
 */
public final class SoundSettingsPreferences {
    public static final String MUSIC_VOLUME_KEY = "sound.music.volume";
    public static final String SFX_VOLUME_KEY = "sound.sfx.volume";
    public static final String MUTED_KEY = "sound.muted";
    public static final String MUSIC_THEME_KEY = "sound.music.theme";
    public static final String ORACLE_SPEECH_KEY = "sound.oracle.speech";
    private final Preferences preferences;

    public SoundSettingsPreferences(Preferences preferences) {
        this.preferences = Objects.requireNonNull(preferences, "preferences");
    }

    public static SoundSettingsPreferences applicationDefaults() {
        return new SoundSettingsPreferences(Preferences.userNodeForPackage(SoundSettingsPreferences.class));
    }

    public SoundSettings load() {
        SoundSettings defaults = SoundSettings.defaults();
        try {
            int musicVolume = loadVolume(MUSIC_VOLUME_KEY, defaults.musicVolumePercent());
            int sfxVolume = loadVolume(SFX_VOLUME_KEY, defaults.sfxVolumePercent());
            boolean muted = loadBoolean(MUTED_KEY, defaults.muted());
            MusicTheme musicTheme = MusicTheme.fromCode(preferences.get(MUSIC_THEME_KEY, defaults.musicTheme().code()));
            boolean oracleSpeechEnabled = loadBoolean(ORACLE_SPEECH_KEY, defaults.oracleSpeechEnabled());
            return new SoundSettings(musicVolume, sfxVolume, muted, musicTheme, oracleSpeechEnabled);
        } catch (IllegalStateException | IllegalArgumentException | SecurityException _) {
            return defaults;
        }
    }

    public void save(SoundSettings settings) {
        Objects.requireNonNull(settings, "settings");
        try {
            preferences.put(MUSIC_VOLUME_KEY, Integer.toString(settings.musicVolumePercent()));
            preferences.put(SFX_VOLUME_KEY, Integer.toString(settings.sfxVolumePercent()));
            preferences.put(MUTED_KEY, Boolean.toString(settings.muted()));
            preferences.put(MUSIC_THEME_KEY, settings.musicTheme().code());
            preferences.put(ORACLE_SPEECH_KEY, Boolean.toString(settings.oracleSpeechEnabled()));
        } catch (IllegalStateException | SecurityException _) {
            // Настройки недоступны: выбранные значения продолжают действовать в текущем сеансе.
        }
    }

    private int loadVolume(String key, int defaultValue) {
        String storedValue = preferences.get(key, null);
        if (storedValue == null) {
            return defaultValue;
        }
        try {
            int parsedValue = Integer.parseInt(storedValue.trim());
            if (parsedValue < SoundSettings.MIN_VOLUME_PERCENT || parsedValue > SoundSettings.MAX_VOLUME_PERCENT) {
                return defaultValue;
            }
            return parsedValue;
        } catch (NumberFormatException _) {
            return defaultValue;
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

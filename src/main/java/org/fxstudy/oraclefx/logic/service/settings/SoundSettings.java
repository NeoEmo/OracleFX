package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Objects;

/**
 * Пользовательские настройки звука: громкость музыки и эффектов в процентах,
 * общий mute, выбранная музыкальная тема и флаг blip-речи Оракула.
 */
public record SoundSettings(
        int musicVolumePercent,
        int sfxVolumePercent,
        boolean muted,
        MusicTheme musicTheme,
        boolean oracleSpeechEnabled
) {
    public static final int MIN_VOLUME_PERCENT = 0;
    public static final int MAX_VOLUME_PERCENT = 100;
    public static final int DEFAULT_MUSIC_VOLUME_PERCENT = 35;
    public static final int DEFAULT_SFX_VOLUME_PERCENT = 60;
    public static final boolean DEFAULT_MUTED = false;
    public static final MusicTheme DEFAULT_MUSIC_THEME = MusicTheme.NOCTURNAL_RITUAL;
    public static final boolean DEFAULT_ORACLE_SPEECH_ENABLED = true;

    public SoundSettings {
        Objects.requireNonNull(musicTheme, "musicTheme");
        validateVolume(musicVolumePercent, "musicVolumePercent");
        validateVolume(sfxVolumePercent, "sfxVolumePercent");
    }

    /**
     * Совместимый конструктор без флага речи Оракула: речь включена по умолчанию.
     */
    public SoundSettings(int musicVolumePercent, int sfxVolumePercent, boolean muted, MusicTheme musicTheme) {
        this(musicVolumePercent, sfxVolumePercent, muted, musicTheme, DEFAULT_ORACLE_SPEECH_ENABLED);
    }

    public static SoundSettings defaults() {
        return new SoundSettings(
                DEFAULT_MUSIC_VOLUME_PERCENT,
                DEFAULT_SFX_VOLUME_PERCENT,
                DEFAULT_MUTED,
                DEFAULT_MUSIC_THEME,
                DEFAULT_ORACLE_SPEECH_ENABLED
        );
    }

    /**
     * Возвращает копию с другой громкостью музыки, сохраняя остальные настройки.
     */
    public SoundSettings withMusicVolumePercent(int updatedMusicVolumePercent) {
        return new SoundSettings(updatedMusicVolumePercent, sfxVolumePercent, muted, musicTheme, oracleSpeechEnabled);
    }

    /**
     * Возвращает копию с другой громкостью эффектов, сохраняя остальные настройки.
     */
    public SoundSettings withSfxVolumePercent(int updatedSfxVolumePercent) {
        return new SoundSettings(musicVolumePercent, updatedSfxVolumePercent, muted, musicTheme, oracleSpeechEnabled);
    }

    /**
     * Возвращает копию с другим состоянием mute, сохраняя остальные настройки.
     */
    public SoundSettings withMuted(boolean updatedMuted) {
        return new SoundSettings(musicVolumePercent, sfxVolumePercent, updatedMuted, musicTheme, oracleSpeechEnabled);
    }

    /**
     * Возвращает копию с другой музыкальной темой, сохраняя остальные настройки.
     */
    public SoundSettings withMusicTheme(MusicTheme updatedMusicTheme) {
        return new SoundSettings(musicVolumePercent, sfxVolumePercent, muted, updatedMusicTheme, oracleSpeechEnabled);
    }

    /**
     * Возвращает копию с другим флагом blip-речи Оракула, сохраняя остальные настройки.
     */
    public SoundSettings withOracleSpeechEnabled(boolean updatedOracleSpeechEnabled) {
        return new SoundSettings(musicVolumePercent, sfxVolumePercent, muted, musicTheme, updatedOracleSpeechEnabled);
    }

    /**
     * Громкость музыки в долях от 0 до 1 с учётом общего mute.
     */
    public double effectiveMusicVolume() {
        if (muted) {
            return 0.0;
        }
        return musicVolumePercent / (double) MAX_VOLUME_PERCENT;
    }

    /**
     * Громкость эффектов в долях от 0 до 1 с учётом общего mute.
     */
    public double effectiveSfxVolume() {
        if (muted) {
            return 0.0;
        }
        return sfxVolumePercent / (double) MAX_VOLUME_PERCENT;
    }

    private static void validateVolume(int volumePercent, String name) {
        if (volumePercent < MIN_VOLUME_PERCENT || volumePercent > MAX_VOLUME_PERCENT) {
            throw new IllegalArgumentException(name + " must be between 0 and 100");
        }
    }
}

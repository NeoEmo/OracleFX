package org.fxstudy.oraclefx.logic.service.settings;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SoundSettingsTest {
    @Test
    void defaultsToDocumentedValues() {
        SoundSettings defaults = SoundSettings.defaults();

        Assertions.assertEquals(35, defaults.musicVolumePercent());
        Assertions.assertEquals(60, defaults.sfxVolumePercent());
        Assertions.assertFalse(defaults.muted());
        Assertions.assertEquals(MusicTheme.NOCTURNAL_RITUAL, defaults.musicTheme());
        Assertions.assertTrue(defaults.oracleSpeechEnabled());
        Assertions.assertTrue(SoundSettings.DEFAULT_ORACLE_SPEECH_ENABLED);
    }

    @Test
    void acceptsBoundaryVolumeValues() {
        SoundSettings silent = new SoundSettings(0, 0, true, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        SoundSettings loudest = new SoundSettings(100, 100, false, MusicTheme.NOCTURNAL_RITUAL);

        Assertions.assertEquals(0, silent.musicVolumePercent());
        Assertions.assertEquals(100, loudest.sfxVolumePercent());
        Assertions.assertTrue(silent.oracleSpeechEnabled());
        Assertions.assertTrue(loudest.oracleSpeechEnabled());
    }

    @Test
    void keepsOracleSpeechFlagInImmutableCopiesAndEquality() {
        SoundSettings speechDisabled = new SoundSettings(35, 60, false, MusicTheme.NOCTURNAL_RITUAL, false);

        Assertions.assertFalse(speechDisabled.oracleSpeechEnabled());
        Assertions.assertNotEquals(SoundSettings.defaults(), speechDisabled);
        Assertions.assertEquals(SoundSettings.defaults().withOracleSpeechEnabled(false), speechDisabled);
        Assertions.assertEquals(
                new SoundSettings(72, 60, false, MusicTheme.NOCTURNAL_RITUAL, false),
                speechDisabled.withMusicVolumePercent(72)
        );
        Assertions.assertEquals(
                new SoundSettings(35, 48, false, MusicTheme.NOCTURNAL_RITUAL, false),
                speechDisabled.withSfxVolumePercent(48)
        );
        Assertions.assertEquals(
                new SoundSettings(35, 60, true, MusicTheme.NOCTURNAL_RITUAL, false),
                speechDisabled.withMuted(true)
        );
        Assertions.assertEquals(
                new SoundSettings(35, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER, false),
                speechDisabled.withMusicTheme(MusicTheme.FORTUNE_TELLERS_CHAMBER)
        );
        Assertions.assertEquals(
                new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER, false),
                speechDisabled
                    .withMusicVolumePercent(72)
                    .withSfxVolumePercent(48)
                    .withMuted(true)
                    .withMusicTheme(MusicTheme.FORTUNE_TELLERS_CHAMBER)
                    .withOracleSpeechEnabled(false)
        );
        Assertions.assertTrue(SoundSettings.defaults().oracleSpeechEnabled());
    }

    @Test
    void rejectsOutOfRangeVolumesAndMissingTheme() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SoundSettings(
                -1,
                60,
                false,
                MusicTheme.NOCTURNAL_RITUAL
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new SoundSettings(
                35,
                101,
                false,
                MusicTheme.NOCTURNAL_RITUAL
        ));
        Assertions.assertThrows(NullPointerException.class, () -> new SoundSettings(35, 60, false, null));
    }

    @Test
    void derivesImmutableCopiesForIndividualSettingChanges() {
        SoundSettings original = SoundSettings.defaults();

        SoundSettings musicChanged = original.withMusicVolumePercent(72);
        SoundSettings sfxChanged = original.withSfxVolumePercent(48);
        SoundSettings muteChanged = original.withMuted(true);
        SoundSettings themeChanged = original.withMusicTheme(MusicTheme.FORTUNE_TELLERS_CHAMBER);

        Assertions.assertEquals(new SoundSettings(72, 60, false, MusicTheme.NOCTURNAL_RITUAL), musicChanged);
        Assertions.assertEquals(new SoundSettings(35, 48, false, MusicTheme.NOCTURNAL_RITUAL), sfxChanged);
        Assertions.assertEquals(new SoundSettings(35, 60, true, MusicTheme.NOCTURNAL_RITUAL), muteChanged);
        Assertions.assertEquals(new SoundSettings(35, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER), themeChanged);
        Assertions.assertEquals(SoundSettings.defaults(), original);
        Assertions.assertThrows(IllegalArgumentException.class, () -> original.withMusicVolumePercent(
                SoundSettings.MAX_VOLUME_PERCENT + 1
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> original.withSfxVolumePercent(
                SoundSettings.MIN_VOLUME_PERCENT - 1
        ));
        Assertions.assertThrows(NullPointerException.class, () -> original.withMusicTheme(null));
    }

    @Test
    void computesEffectiveMusicVolumeTakingMuteIntoAccount() {
        Assertions.assertEquals(0.35, SoundSettings.defaults().effectiveMusicVolume(), 1.0e-9);
        Assertions.assertEquals(
                1.0,
                new SoundSettings(100, 60, false, MusicTheme.NOCTURNAL_RITUAL).effectiveMusicVolume(),
                1.0e-9
        );
        Assertions.assertEquals(
                0.0,
                new SoundSettings(0, 60, false, MusicTheme.NOCTURNAL_RITUAL).effectiveMusicVolume(),
                1.0e-9
        );
        Assertions.assertEquals(
                0.0,
                new SoundSettings(35, 60, true, MusicTheme.NOCTURNAL_RITUAL).effectiveMusicVolume(),
                1.0e-9
        );
    }

    @Test
    void computesEffectiveSfxVolumeTakingMuteIntoAccount() {
        Assertions.assertEquals(0.6, SoundSettings.defaults().effectiveSfxVolume(), 1.0e-9);
        Assertions.assertEquals(
                0.25,
                new SoundSettings(35, 25, false, MusicTheme.NOCTURNAL_RITUAL).effectiveSfxVolume(),
                1.0e-9
        );
        Assertions.assertEquals(
                1.0,
                new SoundSettings(35, 100, false, MusicTheme.NOCTURNAL_RITUAL).effectiveSfxVolume(),
                1.0e-9
        );
        Assertions.assertEquals(
                0.0,
                new SoundSettings(35, 0, false, MusicTheme.NOCTURNAL_RITUAL).effectiveSfxVolume(),
                1.0e-9
        );
        Assertions.assertEquals(
                0.0,
                new SoundSettings(35, 60, true, MusicTheme.NOCTURNAL_RITUAL).effectiveSfxVolume(),
                1.0e-9
        );
    }
}

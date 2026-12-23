package org.fxstudy.oraclefx.logic.service;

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
    }

    @Test
    void acceptsBoundaryVolumeValues() {
        SoundSettings silent = new SoundSettings(0, 0, true, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        SoundSettings loudest = new SoundSettings(100, 100, false, MusicTheme.NOCTURNAL_RITUAL);

        Assertions.assertEquals(0, silent.musicVolumePercent());
        Assertions.assertEquals(100, loudest.sfxVolumePercent());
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
}

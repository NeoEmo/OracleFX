package org.fxstudy.oraclefx.logic.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SilentMusicEngineTest {
    @Test
    void ignoresLifecycleAndSettingsWithoutAudioDevice() {
        MusicEngine silent = SilentMusicEngine.INSTANCE;

        Assertions.assertDoesNotThrow(() -> silent.start(SoundSettings.defaults()));
        Assertions.assertDoesNotThrow(() -> silent.applySettings(
                new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER)
        ));
        Assertions.assertDoesNotThrow(silent::stop);
    }
}

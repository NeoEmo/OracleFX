package org.fxstudy.oraclefx.logic.service.audio;

import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SilentSoundEffectsTest {
    @Test
    void ignoresAllSoundOperationsWithoutAudioDevice() {
        SoundEffects silent = SilentSoundEffects.INSTANCE;

        Assertions.assertDoesNotThrow(() -> silent.applySettings(SoundSettings.defaults()));
        Assertions.assertDoesNotThrow(silent::playUiClick);
        Assertions.assertDoesNotThrow(silent::playCardDrop);
        Assertions.assertDoesNotThrow(silent::playCardPick);
        Assertions.assertDoesNotThrow(silent::playCardFlip);
        Assertions.assertDoesNotThrow(() -> silent.playCardShuffle(1.0));
        Assertions.assertDoesNotThrow(silent::stopCardShuffle);
        Assertions.assertDoesNotThrow(silent::playReset);
        Assertions.assertDoesNotThrow(silent::playPredictionReveal);
        Assertions.assertDoesNotThrow(() -> silent.playOracleBlip(0.9, 1.02));
        Assertions.assertDoesNotThrow(silent::stopOracleBlip);
        Assertions.assertDoesNotThrow(silent::shutdown);
    }
}

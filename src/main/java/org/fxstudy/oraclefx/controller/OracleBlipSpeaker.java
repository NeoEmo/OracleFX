package org.fxstudy.oraclefx.controller;

import java.util.Objects;
import java.util.Random;
import org.fxstudy.oraclefx.logic.service.audio.OracleBlipRhythm;
import org.fxstudy.oraclefx.logic.service.audio.OracleBlipVariation;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffects;

/**
 * Координирует blip-речь Оракула: ритм по напечатанным символам, случайную
 * вариацию громкости/скорости и немедленный сброс при новой реплике или пропуске.
 */
final class OracleBlipSpeaker {
    private final SoundEffects soundEffects;
    private final Random random;
    private final OracleBlipRhythm rhythm;
    private boolean enabled = true;

    OracleBlipSpeaker(SoundEffects soundEffects) {
        this.soundEffects = Objects.requireNonNull(soundEffects, "soundEffects");
        this.random = new Random();
        this.rhythm = new OracleBlipRhythm(random);
    }

    void setEnabled(boolean enabled) {
        if (this.enabled == enabled) {
            return;
        }
        this.enabled = enabled;
        if (!enabled) {
            reset();
        }
    }

    void onTypedCharacter() {
        if (!enabled || !rhythm.onTypedCharacter()) {
            return;
        }
        OracleBlipVariation variation = OracleBlipVariation.random(random);
        soundEffects.playOracleBlip(variation.volumeFactor(), variation.rate());
    }

    void reset() {
        rhythm.reset();
        soundEffects.stopOracleBlip();
    }
}

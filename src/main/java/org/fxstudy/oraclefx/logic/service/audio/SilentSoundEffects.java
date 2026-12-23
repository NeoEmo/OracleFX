package org.fxstudy.oraclefx.logic.service.audio;

import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;

/**
 * Пустая реализация звукового слоя: не требует аудиоустройства и ничего не воспроизводит.
 */
public final class SilentSoundEffects implements SoundEffects {
    public static final SilentSoundEffects INSTANCE = new SilentSoundEffects();

    private SilentSoundEffects() {
    }

    @Override
    public void applySettings(SoundSettings settings) {
        // Тишина не зависит от настроек звука.
    }

    @Override
    public void playUiClick() {
        // Звук отключён.
    }

    @Override
    public void playCardDrop() {
        // Звук отключён.
    }

    @Override
    public void playCardPick() {
        // Звук отключён.
    }

    @Override
    public void playCardFlip() {
        // Звук отключён.
    }

    @Override
    public void playCardShuffle(double fadeDurationSeconds) {
        // Звук отключён.
    }

    @Override
    public void stopCardShuffle() {
        // Звук отключён.
    }

    @Override
    public void playReset() {
        // Звук отключён.
    }

    @Override
    public void playPredictionReveal() {
        // Звук отключён.
    }

    @Override
    public void playOracleBlip(double volumeFactor, double rate) {
        // Звук отключён.
    }

    @Override
    public void stopOracleBlip() {
        // Звук отключён.
    }

    @Override
    public void shutdown() {
        // Останавливать нечего.
    }
}

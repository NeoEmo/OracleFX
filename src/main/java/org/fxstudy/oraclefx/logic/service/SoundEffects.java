package org.fxstudy.oraclefx.logic.service;

/**
 * Абстракция звукового слоя для контроллера. В приложении реализуется SFX-движком
 * на {@code AudioClip}, в UI-smoke — тишиной или записывающей реализацией.
 */
public interface SoundEffects {
    void applySettings(SoundSettings settings);

    void playUiClick();

    void playCardDrop();

    void playCardPick();

    void playCardFlip();

    void playCardShuffle(double fadeDurationSeconds);

    void stopCardShuffle();

    void playReset();

    void playPredictionReveal();

    void playOracleBlip(double volumeFactor, double rate);

    void stopOracleBlip();

    /**
     * Останавливает активные клипы и освобождает ресурсы движка при выходе.
     */
    void shutdown();
}

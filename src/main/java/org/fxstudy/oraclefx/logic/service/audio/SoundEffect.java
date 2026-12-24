package org.fxstudy.oraclefx.logic.service.audio;

import org.fxstudy.oraclefx.resources.ResourcePaths;

/**
 * Звуковые эффекты интерфейса и пути к их WAV-ресурсам.
 * Голос Оракула ({@code oracle-voice.wav}) относится к blip-речи и подключается отдельно.
 */
public enum SoundEffect {
    UI_CLICK(ResourcePaths.sfx("ui/ui-click.wav")),
    CARD_DROP(ResourcePaths.sfx("cardSound/card-drop.wav")),
    CARD_PICK(ResourcePaths.sfx("cardSound/card-pick.wav")),
    CARD_FLIP(ResourcePaths.sfx("cardSound/card-flip.wav")),
    CARD_FLIP_ALTERNATE(ResourcePaths.sfx("cardSound/card-flip-2.wav")),
    CARD_SHUFFLE(ResourcePaths.sfx("cardSound/card-shuffle.wav")),
    RESET(ResourcePaths.sfx("ui/reset.wav")),
    PREDICTION_REVEAL(ResourcePaths.sfx("prediction/prediction-reveal.wav")),
    ORACLE_BLIP(ResourcePaths.sfx("oracle/oracle-blip.wav")),;
    private final String resourcePath;

    SoundEffect(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    public String resourcePath() {
        return resourcePath;
    }
}

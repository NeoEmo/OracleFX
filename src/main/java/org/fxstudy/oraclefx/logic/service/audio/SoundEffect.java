package org.fxstudy.oraclefx.logic.service.audio;

/**
 * Звуковые эффекты интерфейса и пути к их WAV-ресурсам.
 * Голос Оракула ({@code oracle-voice.wav}) относится к blip-речи и подключается отдельно.
 */
public enum SoundEffect {
    UI_CLICK("/org/fxstudy/oraclefx/sfx/ui/ui-click.wav"),
    CARD_DROP("/org/fxstudy/oraclefx/sfx/cardSound/card-drop.wav"),
    CARD_PICK("/org/fxstudy/oraclefx/sfx/cardSound/card-pick.wav"),
    CARD_FLIP("/org/fxstudy/oraclefx/sfx/cardSound/card-flip.wav"),
    CARD_FLIP_ALTERNATE("/org/fxstudy/oraclefx/sfx/cardSound/card-flip-2.wav"),
    CARD_SHUFFLE("/org/fxstudy/oraclefx/sfx/cardSound/card-shuffle.wav"),
    RESET("/org/fxstudy/oraclefx/sfx/ui/reset.wav"),
    PREDICTION_REVEAL("/org/fxstudy/oraclefx/sfx/prediction/prediction-reveal.wav"),
    ORACLE_BLIP("/org/fxstudy/oraclefx/sfx/oracle/oracle-blip.wav"),;
    private final String resourcePath;

    SoundEffect(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    public String resourcePath() {
        return resourcePath;
    }
}

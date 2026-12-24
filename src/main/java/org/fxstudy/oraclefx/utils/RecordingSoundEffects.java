package org.fxstudy.oraclefx.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffects;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;

/**
 * No-op звуковой слой для UI-smoke: не обращается к аудиоустройству и только
 * записывает события, чтобы проверить маппинг звуков на действия интерфейса.
 */
public final class RecordingSoundEffects implements SoundEffects {
    public static final String UI_CLICK_EVENT = "ui-click";
    public static final String CARD_DROP_EVENT = "card-drop";
    public static final String CARD_PICK_EVENT = "card-pick";
    public static final String CARD_FLIP_EVENT = "card-flip";
    public static final String CARD_SHUFFLE_EVENT = "card-shuffle";
    public static final String CARD_SHUFFLE_STOP_EVENT = "card-shuffle-stop";
    public static final String RESET_EVENT = "reset";
    public static final String PREDICTION_REVEAL_EVENT = "prediction-reveal";
    public static final String ORACLE_BLIP_EVENT = "oracle-blip";
    public static final String ORACLE_BLIP_STOP_EVENT = "oracle-blip-stop";
    public static final String SHUTDOWN_EVENT = "shutdown";
    private final List<String> events = Collections.synchronizedList(new ArrayList<>());

    public List<String> events() {
        synchronized (events) {
            return List.copyOf(events);
        }
    }

    @Override
    public void applySettings(SoundSettings settings) {
        // Записывается только воспроизведение эффектов.
    }

    @Override
    public void playUiClick() {
        events.add(UI_CLICK_EVENT);
    }

    @Override
    public void playCardDrop() {
        events.add(CARD_DROP_EVENT);
    }

    @Override
    public void playCardPick() {
        events.add(CARD_PICK_EVENT);
    }

    @Override
    public void playCardFlip() {
        events.add(CARD_FLIP_EVENT);
    }

    @Override
    public void playCardShuffle(double fadeDurationSeconds) {
        events.add(CARD_SHUFFLE_EVENT);
    }

    @Override
    public void stopCardShuffle() {
        events.add(CARD_SHUFFLE_STOP_EVENT);
    }

    @Override
    public void playReset() {
        events.add(RESET_EVENT);
    }

    @Override
    public void playPredictionReveal() {
        events.add(PREDICTION_REVEAL_EVENT);
    }

    @Override
    public void playOracleBlip(double volumeFactor, double rate) {
        events.add(ORACLE_BLIP_EVENT);
    }

    @Override
    public void stopOracleBlip() {
        events.add(ORACLE_BLIP_STOP_EVENT);
    }

    @Override
    public void shutdown() {
        events.add(SHUTDOWN_EVENT);
    }
}

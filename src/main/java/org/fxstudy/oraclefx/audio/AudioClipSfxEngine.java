package org.fxstudy.oraclefx.audio;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import org.fxstudy.oraclefx.logic.service.ShuffleFade;
import org.fxstudy.oraclefx.logic.service.SoundEffect;
import org.fxstudy.oraclefx.logic.service.SoundEffects;
import org.fxstudy.oraclefx.logic.service.SoundSettings;

/**
 * SFX-движок на JavaFX {@code AudioClip}: один раз загружает WAV-ресурсы,
 * воспроизводит эффекты с учётом громкости и mute из настроек звука и
 * деградирует в тишину при ошибках загрузки или аудиоподсистемы.
 */
public final class AudioClipSfxEngine implements SoundEffects {
    private static final double NORMAL_PLAYBACK_RATE = 1.0;
    private static final double MIN_VOLUME = 0.0;
    private static final double MAX_VOLUME = 1.0;
    private final Map<SoundEffect, AudioClipHandle> clips = new EnumMap<>(SoundEffect.class);
    private final ShuffleFadeScheduler fadeScheduler;
    private final Random random;
    private final ShuffleFade shuffleFade = new ShuffleFade();
    private SoundSettings soundSettings;
    private boolean isShuffleActive;
    private double shuffleFadeFactor = 1.0;

    public AudioClipSfxEngine() {
        this(AudioClipSfxEngine::loadJavaFxClip, new FxShuffleFadeScheduler(), new Random(), SoundSettings.defaults());
    }

    AudioClipSfxEngine(
            AudioClipLoader clipLoader,
            ShuffleFadeScheduler fadeScheduler,
            Random random,
            SoundSettings initialSettings
    ) {
        Objects.requireNonNull(clipLoader, "clipLoader");
        this.fadeScheduler = Objects.requireNonNull(fadeScheduler, "fadeScheduler");
        this.random = Objects.requireNonNull(random, "random");
        this.soundSettings = Objects.requireNonNull(initialSettings, "initialSettings");
        loadClips(clipLoader);
        applyVolumeToLoadedClips(soundSettings.effectiveSfxVolume());
    }

    private static AudioClipHandle loadJavaFxClip(String source) {
        return new JavaFxAudioClip(source);
    }

    private void loadClips(AudioClipLoader clipLoader) {
        for (SoundEffect effect : SoundEffect.values()) {
            URL resource = AudioClipSfxEngine.class.getResource(effect.resourcePath());
            if (resource == null) {
                continue;
            }
            try {
                AudioClipHandle clip = clipLoader.load(resource.toExternalForm());
                if (clip != null) {
                    clips.put(effect, clip);
                }
            } catch (Exception | LinkageError _) {
                // Ресурс или аудиоподсистема недоступны: эффект просто остаётся без звука.
            }
        }
    }

    @Override
    public void applySettings(SoundSettings settings) {
        soundSettings = Objects.requireNonNull(settings, "settings");
        double effectiveVolume = soundSettings.effectiveSfxVolume();
        if (effectiveVolume <= 0.0) {
            stopCardShuffle();
            stopAllClips();
            return;
        }
        applyVolumeToLoadedClips(effectiveVolume);
        applyShuffleVolume(effectiveVolume);
    }

    @Override
    public void playUiClick() {
        playOneShot(SoundEffect.UI_CLICK);
    }

    @Override
    public void playCardDrop() {
        playOneShot(SoundEffect.CARD_DROP);
    }

    @Override
    public void playCardPick() {
        playOneShot(SoundEffect.CARD_PICK);
    }

    @Override
    public void playCardFlip() {
        SoundEffect flipEffect = random.nextBoolean() ? SoundEffect.CARD_FLIP : SoundEffect.CARD_FLIP_ALTERNATE;
        playOneShot(flipEffect);
    }

    @Override
    public void playCardShuffle(double fadeDurationSeconds) {
        stopCardShuffle();
        double effectiveVolume = soundSettings.effectiveSfxVolume();
        AudioClipHandle clip = clips.get(SoundEffect.CARD_SHUFFLE);
        if (clip == null || effectiveVolume <= 0.0) {
            return;
        }
        isShuffleActive = true;
        shuffleFadeFactor = 1.0;
        playClip(clip, effectiveVolume, NORMAL_PLAYBACK_RATE);
        try {
            fadeScheduler.startFade(fadeDurationSeconds, this::updateShuffleFade, this::completeShuffle);
        } catch (RuntimeException | LinkageError _) {
            stopCardShuffle();
        }
    }

    @Override
    public void stopCardShuffle() {
        runAudioAction(fadeScheduler::cancelFade);
        boolean wasActive = isShuffleActive;
        isShuffleActive = false;
        shuffleFadeFactor = 1.0;
        if (wasActive) {
            stopClip(SoundEffect.CARD_SHUFFLE);
        }
    }

    @Override
    public void playReset() {
        stopClip(SoundEffect.RESET);
        playOneShot(SoundEffect.RESET);
    }

    @Override
    public void playPredictionReveal() {
        playOneShot(SoundEffect.PREDICTION_REVEAL);
    }

    @Override
    public void playOracleBlip(double volumeFactor, double rate) {
        stopClip(SoundEffect.ORACLE_BLIP);
        double effectiveVolume = soundSettings.effectiveSfxVolume();
        if (effectiveVolume <= MIN_VOLUME) {
            return;
        }
        AudioClipHandle clip = clips.get(SoundEffect.ORACLE_BLIP);
        if (clip == null) {
            return;
        }
        double blipVolume = Math.clamp(effectiveVolume * volumeFactor, MIN_VOLUME, MAX_VOLUME);
        playClip(clip, blipVolume, rate);
    }

    @Override
    public void stopOracleBlip() {
        stopClip(SoundEffect.ORACLE_BLIP);
    }

    private void updateShuffleFade(double progress) {
        if (!isShuffleActive) {
            return;
        }
        shuffleFadeFactor = shuffleFade.volumeFactor(progress);
        applyShuffleVolume(soundSettings.effectiveSfxVolume());
    }

    private void completeShuffle() {
        if (!isShuffleActive) {
            return;
        }
        isShuffleActive = false;
        shuffleFadeFactor = 0.0;
        stopClip(SoundEffect.CARD_SHUFFLE);
    }

    private void applyShuffleVolume(double effectiveVolume) {
        if (!isShuffleActive) {
            return;
        }
        AudioClipHandle clip = clips.get(SoundEffect.CARD_SHUFFLE);
        if (clip == null) {
            return;
        }
        double fadeVolume = effectiveVolume * shuffleFadeFactor;
        runAudioAction(() -> clip.setVolume(fadeVolume));
    }

    private void applyVolumeToLoadedClips(double effectiveVolume) {
        for (AudioClipHandle clip : clips.values()) {
            runAudioAction(() -> clip.setVolume(effectiveVolume));
        }
    }

    private void stopAllClips() {
        for (AudioClipHandle clip : clips.values()) {
            runAudioAction(clip::stop);
        }
    }

    private void playOneShot(SoundEffect effect) {
        double effectiveVolume = soundSettings.effectiveSfxVolume();
        if (effectiveVolume <= 0.0) {
            return;
        }
        AudioClipHandle clip = clips.get(effect);
        if (clip == null) {
            return;
        }
        playClip(clip, effectiveVolume, NORMAL_PLAYBACK_RATE);
    }

    private void playClip(AudioClipHandle clip, double volume, double rate) {
        runAudioAction(() -> clip.play(volume, rate));
    }

    private void stopClip(SoundEffect effect) {
        AudioClipHandle clip = clips.get(effect);
        if (clip == null) {
            return;
        }
        runAudioAction(clip::stop);
    }

    private void runAudioAction(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException | LinkageError _) {
            // Ошибка аудиоподсистемы не должна прерывать сценарий интерфейса.
        }
    }
}

package org.fxstudy.oraclefx.audio;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import org.fxstudy.oraclefx.audio.internal.AudioClipHandle;
import org.fxstudy.oraclefx.audio.internal.AudioClipLoader;
import org.fxstudy.oraclefx.audio.internal.FadeScheduler;
import org.fxstudy.oraclefx.audio.internal.FadeableClipHandle;
import org.fxstudy.oraclefx.audio.internal.FadeableClipLoader;
import org.fxstudy.oraclefx.audio.internal.FxFadeScheduler;
import org.fxstudy.oraclefx.audio.internal.JavaFxAudioClip;
import org.fxstudy.oraclefx.audio.internal.JavaFxFadeableClip;
import org.fxstudy.oraclefx.logic.service.audio.ShuffleFade;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffect;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffects;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;

/**
 * SFX-движок на JavaFX: короткие эффекты играет через {@code AudioClip}, а
 * звук перемешивания — через {@code MediaPlayer}, чтобы плавно менять его
 * громкость во время воспроизведения. Учитывает громкость и mute из настроек
 * звука и деградирует в тишину при ошибках загрузки или аудиоподсистемы.
 * Изменение громкости эффектов применяется к последующим запускам: уже
 * играющие короткие {@code AudioClip} нельзя перевести на новую громкость
 * в полёте, поэтому mute или нулевая громкость останавливают все активные
 * клипы сразу, а звук перемешивания и последующие запуски получают новую
 * громкость.
 */
public final class AudioClipSfxEngine implements SoundEffects {
    private static final double NORMAL_PLAYBACK_RATE = 1.0;
    private static final double MIN_VOLUME = 0.0;
    private static final double MAX_VOLUME = 1.0;
    private final Map<SoundEffect, AudioClipHandle> clips = new EnumMap<>(SoundEffect.class);
    private final FadeableClipLoader fadeableClipLoader;
    private final FadeScheduler fadeScheduler;
    private final Random random;
    private final ShuffleFade shuffleFade = new ShuffleFade();
    private final String shuffleSource;
    private SoundSettings soundSettings;
    private FadeableClipHandle activeShuffleClip;
    private boolean isShuffleActive;
    private double shuffleFadeFactor = 1.0;
    private boolean shutdown;

    public AudioClipSfxEngine() {
        this(
                AudioClipSfxEngine::loadJavaFxClip,
                AudioClipSfxEngine::loadJavaFxFadeableClip,
                new FxFadeScheduler(),
                new Random(),
                SoundSettings.defaults()
        );
    }

    AudioClipSfxEngine(
            AudioClipLoader clipLoader,
            FadeableClipLoader fadeableClipLoader,
            FadeScheduler fadeScheduler,
            Random random,
            SoundSettings initialSettings
    ) {
        Objects.requireNonNull(clipLoader, "clipLoader");
        this.fadeableClipLoader = Objects.requireNonNull(fadeableClipLoader, "fadeableClipLoader");
        this.fadeScheduler = Objects.requireNonNull(fadeScheduler, "fadeScheduler");
        this.random = Objects.requireNonNull(random, "random");
        this.soundSettings = Objects.requireNonNull(initialSettings, "initialSettings");
        loadClips(clipLoader);
        shuffleSource = resolveResourceSource(SoundEffect.CARD_SHUFFLE);
        applyVolumeToLoadedClips(soundSettings.effectiveSfxVolume());
    }

    private static AudioClipHandle loadJavaFxClip(String source) {
        return new JavaFxAudioClip(source);
    }

    private static FadeableClipHandle loadJavaFxFadeableClip(String source) {
        return new JavaFxFadeableClip(source);
    }

    private static String resolveResourceSource(SoundEffect effect) {
        URL resource = AudioClipSfxEngine.class.getResource(effect.resourcePath());
        return resource == null ? null : resource.toExternalForm();
    }

    private void loadClips(AudioClipLoader clipLoader) {
        for (SoundEffect effect : SoundEffect.values()) {
            if (effect == SoundEffect.CARD_SHUFFLE) {
                continue;
            }
            String source = resolveResourceSource(effect);
            if (source == null) {
                continue;
            }
            try {
                AudioClipHandle clip = clipLoader.load(source);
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
        if (shutdown) {
            return;
        }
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
        if (shutdown) {
            return;
        }
        stopCardShuffle();
        double effectiveVolume = soundSettings.effectiveSfxVolume();
        if (effectiveVolume <= 0.0) {
            return;
        }
        FadeableClipHandle clip = loadShuffleClip();
        if (clip == null) {
            return;
        }
        isShuffleActive = true;
        shuffleFadeFactor = 1.0;
        activeShuffleClip = clip;
        runAudioAction(() -> clip.play(effectiveVolume));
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
        FadeableClipHandle clip = activeShuffleClip;
        activeShuffleClip = null;
        if (wasActive && clip != null) {
            stopFadeableClip(clip);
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

    @Override
    public void shutdown() {
        if (shutdown) {
            return;
        }
        shutdown = true;
        stopCardShuffle();
        stopAllClips();
        clips.clear();
    }

    private FadeableClipHandle loadShuffleClip() {
        if (shuffleSource == null) {
            return null;
        }
        try {
            return fadeableClipLoader.load(shuffleSource);
        } catch (Exception | LinkageError _) {
            return null;
        }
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
        FadeableClipHandle clip = activeShuffleClip;
        activeShuffleClip = null;
        if (clip != null) {
            runAudioAction(() -> clip.setVolume(MIN_VOLUME));
            stopFadeableClip(clip);
        }
    }

    private void applyShuffleVolume(double effectiveVolume) {
        FadeableClipHandle clip = activeShuffleClip;
        if (!isShuffleActive || clip == null) {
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
        if (shutdown || effectiveVolume <= 0.0) {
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

    private void stopFadeableClip(FadeableClipHandle clip) {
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

package org.fxstudy.oraclefx.audio;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.DoubleConsumer;
import org.fxstudy.oraclefx.audio.internal.AudioClipLoader;
import org.fxstudy.oraclefx.audio.internal.FadeScheduler;
import org.fxstudy.oraclefx.audio.internal.FadeableClipLoader;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffect;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class AudioClipSfxEngineTest {
    private static final double VOLUME_EPSILON = 1.0e-9;
    private static final SoundSettings DEFAULT_SETTINGS = SoundSettings.defaults();
    private final Map<String, FakeAudioClip> clipsByFileName = new HashMap<>();
    private final FakeFadeableClip shuffleClip = new FakeFadeableClip();
    private final ManualFadeScheduler scheduler = new ManualFadeScheduler();

    private AudioClipSfxEngine createEngine(SoundSettings initialSettings, Random random) {
        registerFakeClips();
        return new AudioClipSfxEngine(loadFromFakeMap(), loadFakeShuffle(), scheduler, random, initialSettings);
    }

    private void registerFakeClips() {
        for (SoundEffect effect : SoundEffect.values()) {
            if (effect != SoundEffect.CARD_SHUFFLE) {
                clipsByFileName.put(resourceFileName(effect), new FakeAudioClip());
            }
        }
    }

    private AudioClipLoader loadFromFakeMap() {
        return source -> {
            FakeAudioClip clip = clipsByFileName.get(resourceFileNameFromSource(source));
            if (clip == null) {
                throw new IOException("Нет клипа: " + source);
            }
            return clip;
        };
    }

    private FadeableClipLoader loadFakeShuffle() {
        return source -> shuffleClip;
    }

    @Test
    void loadsEachClipOnceAndPlaysMappedEffectsAtConfiguredVolume() {
        AudioClipSfxEngine engine = createEngine(DEFAULT_SETTINGS, new FixedBooleanRandom(false, true));

        engine.playUiClick();
        engine.playCardDrop();
        engine.playCardDrop();
        engine.playCardPick();
        engine.playCardFlip();
        engine.playCardFlip();
        engine.playCardShuffle(1.05);
        engine.playReset();
        engine.playPredictionReveal();
        engine.playOracleBlip(0.9, 1.03);

        assertPlayedVolumes(SoundEffect.UI_CLICK, List.of(0.6));
        assertPlayedVolumes(SoundEffect.CARD_DROP, List.of(0.6, 0.6));
        assertPlayedVolumes(SoundEffect.CARD_PICK, List.of(0.6));
        assertPlayedVolumes(SoundEffect.CARD_FLIP, List.of(0.6));
        assertPlayedVolumes(SoundEffect.CARD_FLIP_ALTERNATE, List.of(0.6));
        Assertions.assertEquals(List.of(0.6), shuffleClip.playedVolumes());
        Assertions.assertEquals(List.of(0.6), clip(SoundEffect.PREDICTION_REVEAL).playedVolumes());
        Assertions.assertEquals(List.of(0.54), clip(SoundEffect.ORACLE_BLIP).playedVolumes());
        Assertions.assertEquals(List.of(1.03), clip(SoundEffect.ORACLE_BLIP).playedRates());
        Assertions.assertEquals(List.of(0.6), clip(SoundEffect.RESET).playedVolumes());
        Assertions.assertEquals(1, scheduler.startCount());
        Assertions.assertEquals(1.05, scheduler.lastDurationSeconds(), VOLUME_EPSILON);
        Assertions.assertEquals(0, clip(SoundEffect.CARD_PICK).stopCount());
        Assertions.assertEquals(0, clip(SoundEffect.CARD_FLIP).stopCount());
    }

    @Test
    void appliesVolumeForSubsequentPlaysAndStopsActiveClipsOnMute() {
        AudioClipSfxEngine engine = createEngine(DEFAULT_SETTINGS, new FixedBooleanRandom(true));
        SoundSettings quieter = new SoundSettings(35, 25, false, MusicTheme.NOCTURNAL_RITUAL);

        engine.applySettings(quieter);
        for (SoundEffect effect : SoundEffect.values()) {
            if (effect != SoundEffect.CARD_SHUFFLE) {
                Assertions.assertEquals(0.25, clip(effect).lastVolume(), VOLUME_EPSILON);
                Assertions.assertEquals(
                        0,
                        clip(effect).stopCount(),
                        "Изменение громкости без mute не обрывает уже загруженный клип: " + effect
                );
            }
        }
        engine.playUiClick();
        assertLastPlayedVolume(SoundEffect.UI_CLICK, 0.25);

        engine.applySettings(new SoundSettings(35, 25, true, MusicTheme.NOCTURNAL_RITUAL));
        int playedBeforeMute = clip(SoundEffect.UI_CLICK).playedVolumes().size();
        engine.playUiClick();
        engine.playCardPick();
        engine.playCardShuffle(1.0);
        Assertions.assertEquals(playedBeforeMute, clip(SoundEffect.UI_CLICK).playedVolumes().size());
        Assertions.assertTrue(clip(SoundEffect.CARD_PICK).playedVolumes().isEmpty());
        Assertions.assertTrue(shuffleClip.playedVolumes().isEmpty());
        Assertions.assertEquals(0, scheduler.startCount());
        for (SoundEffect effect : SoundEffect.values()) {
            if (effect != SoundEffect.CARD_SHUFFLE) {
                Assertions.assertTrue(clip(effect).stopCount() >= 1, "Mute должен остановить активные клипы: "
                        + effect);
            }
        }

        engine.applySettings(new SoundSettings(35, 40, false, MusicTheme.NOCTURNAL_RITUAL));
        engine.playReset();
        assertLastPlayedVolume(SoundEffect.RESET, 0.4);

        engine.applySettings(new SoundSettings(35, 0, false, MusicTheme.NOCTURNAL_RITUAL));
        int playedAtZero = clip(SoundEffect.RESET).playedVolumes().size();
        engine.playReset();
        Assertions.assertEquals(playedAtZero, clip(SoundEffect.RESET).playedVolumes().size());
    }

    @Test
    void fadesShuffleWithAnimationAndReplacesPreviousShuffle() {
        AudioClipSfxEngine engine = createEngine(DEFAULT_SETTINGS, new FixedBooleanRandom(true));

        engine.playCardShuffle(1.2);
        Assertions.assertEquals(List.of(0.6), shuffleClip.playedVolumes());
        Assertions.assertTrue(scheduler.isActive());
        scheduler.progress(0.25);
        Assertions.assertEquals(0.6, shuffleClip.lastVolume(), VOLUME_EPSILON);
        scheduler.progress(0.75);
        Assertions.assertEquals(0.3, shuffleClip.lastVolume(), VOLUME_EPSILON);
        scheduler.complete();
        Assertions.assertEquals(0.0, shuffleClip.lastVolume(), VOLUME_EPSILON);
        Assertions.assertEquals(1, shuffleClip.stopCount());
        Assertions.assertFalse(scheduler.isActive());

        engine.playCardShuffle(1.0);
        engine.playCardShuffle(1.0);
        Assertions.assertEquals(3, shuffleClip.playedVolumes().size());
        Assertions.assertEquals(1, scheduler.cancelCount());
        Assertions.assertEquals(2, shuffleClip.stopCount());
        Assertions.assertEquals(3, scheduler.startCount());
    }

    @Test
    void replacesPreviousOracleBlipAndAppliesCurrentSettings() {
        AudioClipSfxEngine engine = createEngine(DEFAULT_SETTINGS, new FixedBooleanRandom(true));
        FakeAudioClip blipClip = clip(SoundEffect.ORACLE_BLIP);

        engine.playOracleBlip(0.9, 1.0);
        int stopsAfterFirstBlip = blipClip.stopCount();
        engine.playOracleBlip(0.85, 1.04);
        Assertions.assertEquals(List.of(0.54, 0.51), blipClip.playedVolumes());
        Assertions.assertEquals(List.of(1.0, 1.04), blipClip.playedRates());
        Assertions.assertTrue(blipClip.stopCount() > stopsAfterFirstBlip, "Новый blip должен остановить предыдущий");

        engine.applySettings(new SoundSettings(35, 100, false, MusicTheme.NOCTURNAL_RITUAL));
        engine.playOracleBlip(1.5, 1.0);
        Assertions.assertEquals(1.0, blipClip.playedVolumes().get(blipClip.playedVolumes().size() - 1), VOLUME_EPSILON);

        engine.applySettings(new SoundSettings(35, 60, true, MusicTheme.NOCTURNAL_RITUAL));
        int playsBeforeMute = blipClip.playedVolumes().size();
        engine.playOracleBlip(0.9, 1.0);
        Assertions.assertEquals(playsBeforeMute, blipClip.playedVolumes().size());
        int stopsBeforeExplicitStop = blipClip.stopCount();
        engine.stopOracleBlip();
        Assertions.assertEquals(stopsBeforeExplicitStop + 1, blipClip.stopCount());
    }

    @Test
    void stopsShuffleImmediatelyOnCancelAndRejectsNewPlaybackAfterMute() {
        AudioClipSfxEngine engine = createEngine(DEFAULT_SETTINGS, new FixedBooleanRandom(true));

        engine.playCardShuffle(1.0);
        engine.stopCardShuffle();
        Assertions.assertEquals(1, shuffleClip.stopCount());
        Assertions.assertEquals(1, scheduler.cancelCount());
        Assertions.assertFalse(scheduler.isActive());
        engine.stopCardShuffle();
        Assertions.assertEquals(1, shuffleClip.stopCount());
        Assertions.assertEquals(1, scheduler.cancelCount());
    }

    @Test
    void shutdownStopsActiveClipsDisposesShuffleAndRejectsFurtherPlayback() {
        AudioClipSfxEngine engine = createEngine(DEFAULT_SETTINGS, new FixedBooleanRandom(true));
        engine.playUiClick();
        engine.playCardShuffle(1.0);
        Assertions.assertTrue(scheduler.isActive());

        engine.shutdown();

        Assertions.assertFalse(scheduler.isActive());
        Assertions.assertEquals(1, shuffleClip.stopCount());
        for (SoundEffect effect : SoundEffect.values()) {
            if (effect != SoundEffect.CARD_SHUFFLE) {
                Assertions.assertTrue(clip(effect).stopCount() >= 1, "Shutdown должен остановить клип: " + effect);
            }
        }

        int uiClickPlays = clip(SoundEffect.UI_CLICK).playedVolumes().size();
        engine.shutdown();
        engine.applySettings(new SoundSettings(35, 80, false, MusicTheme.FORTUNE_TELLERS_CHAMBER));
        engine.playUiClick();
        engine.playCardShuffle(1.0);

        Assertions.assertEquals(1, shuffleClip.stopCount());
        Assertions.assertEquals(uiClickPlays, clip(SoundEffect.UI_CLICK).playedVolumes().size());
        Assertions.assertFalse(scheduler.isActive());
    }

    @Test
    void appliesSettingsMidShuffleUsingCurrentFadeFactor() {
        AudioClipSfxEngine engine = createEngine(DEFAULT_SETTINGS, new FixedBooleanRandom(true));

        engine.playCardShuffle(1.0);
        scheduler.progress(0.75);
        engine.applySettings(new SoundSettings(35, 40, false, MusicTheme.NOCTURNAL_RITUAL));

        Assertions.assertEquals(0.4, clip(SoundEffect.UI_CLICK).lastVolume(), VOLUME_EPSILON);
        Assertions.assertEquals(0.2, shuffleClip.lastVolume(), VOLUME_EPSILON);
    }

    @Test
    void replacesPreviousResetWithoutLayering() {
        AudioClipSfxEngine engine = createEngine(DEFAULT_SETTINGS, new FixedBooleanRandom(true));
        FakeAudioClip resetClip = clip(SoundEffect.RESET);

        engine.playReset();
        engine.playReset();

        Assertions.assertEquals(List.of(0.6, 0.6), resetClip.playedVolumes());
        Assertions.assertEquals(2, resetClip.stopCount());
    }

    @Test
    void degradesToSilenceWhenResourcesAreMissingOrBroken() {
        AudioClipLoader brokenLoader = source -> {
            throw new IOException("Повреждённый ресурс: " + source);
        };
        FadeableClipLoader brokenShuffleLoader =
                source -> {
            throw new IOException("Повреждённый ресурс: " + source);
        };
        AudioClipSfxEngine brokenEngine = new AudioClipSfxEngine(
                brokenLoader,
                brokenShuffleLoader,
                scheduler,
                new FixedBooleanRandom(true),
                DEFAULT_SETTINGS
        );

        Assertions.assertDoesNotThrow(() -> exerciseAllEffects(brokenEngine, DEFAULT_SETTINGS));
        Assertions.assertEquals(0, scheduler.startCount());

        AudioClipLoader emptyLoader = source -> null;
        FadeableClipLoader emptyShuffleLoader = source -> null;
        AudioClipSfxEngine emptyEngine = new AudioClipSfxEngine(
                emptyLoader,
                emptyShuffleLoader,
                scheduler,
                new FixedBooleanRandom(true),
                DEFAULT_SETTINGS
        );
        Assertions.assertDoesNotThrow(() -> exerciseAllEffects(emptyEngine, DEFAULT_SETTINGS));
        Assertions.assertEquals(0, scheduler.startCount());
    }

    @Test
    void degradesToSilenceWhenAudioDeviceOperationsThrow() {
        AudioClipLoader throwingLoader =
                source -> {
            FakeAudioClip clip = new FakeAudioClip();
            clip.shouldThrow(true);
            return clip;
        };
        FadeableClipLoader throwingShuffleLoader =
                source -> {
            FakeFadeableClip clip = new FakeFadeableClip();
            clip.shouldThrow(true);
            return clip;
        };
        AudioClipSfxEngine engine = new AudioClipSfxEngine(
                throwingLoader,
                throwingShuffleLoader,
                scheduler,
                new FixedBooleanRandom(true),
                DEFAULT_SETTINGS
        );

        Assertions.assertDoesNotThrow(() -> exerciseAllEffects(
                engine,
                new SoundSettings(35, 50, false, MusicTheme.NOCTURNAL_RITUAL)
        ));
        Assertions.assertDoesNotThrow(() -> exerciseAllEffects(
                engine,
                new SoundSettings(35, 50, true, MusicTheme.NOCTURNAL_RITUAL)
        ));
    }

    @Test
    void fallsBackToStopWhenFadeSchedulingFails() {
        registerFakeClips();
        FadeScheduler failingScheduler = new FadeScheduler() {
            @Override
            public void startFade(double durationSeconds, DoubleConsumer onProgress, Runnable onFinished) {
                throw new IllegalStateException("Нет JavaFX-потока");
            }

            @Override
            public void cancelFade() {
                // Отменять нечего.
            }
        };
        AudioClipSfxEngine engine = new AudioClipSfxEngine(
                loadFromFakeMap(),
                loadFakeShuffle(),
                failingScheduler,
                new FixedBooleanRandom(true),
                DEFAULT_SETTINGS
        );

        Assertions.assertDoesNotThrow(() -> engine.playCardShuffle(1.0));
        Assertions.assertEquals(1, shuffleClip.playedVolumes().size());
        Assertions.assertEquals(1, shuffleClip.stopCount());
    }

    private static void exerciseAllEffects(AudioClipSfxEngine engine, SoundSettings settings) {
        engine.applySettings(settings);
        engine.playUiClick();
        engine.playCardDrop();
        engine.playCardPick();
        engine.playCardFlip();
        engine.playCardShuffle(1.0);
        engine.stopCardShuffle();
        engine.playReset();
        engine.playPredictionReveal();
        engine.playOracleBlip(0.9, 1.02);
        engine.stopOracleBlip();
    }

    private FakeAudioClip clip(SoundEffect effect) {
        return clipsByFileName.get(resourceFileName(effect));
    }

    private void assertPlayedVolumes(SoundEffect effect, List<Double> expectedVolumes) {
        Assertions.assertEquals(expectedVolumes, clip(effect).playedVolumes());
    }

    private void assertLastPlayedVolume(SoundEffect effect, double expectedVolume) {
        List<Double> playedVolumes = clip(effect).playedVolumes();
        Assertions.assertEquals(expectedVolume, playedVolumes.get(playedVolumes.size() - 1), VOLUME_EPSILON);
    }

    private static String resourceFileName(SoundEffect effect) {
        return resourceFileNameFromSource(effect.resourcePath());
    }

    private static String resourceFileNameFromSource(String source) {
        return source.substring(source.lastIndexOf('/') + 1);
    }
}

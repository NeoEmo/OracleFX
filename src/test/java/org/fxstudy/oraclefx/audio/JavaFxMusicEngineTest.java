package org.fxstudy.oraclefx.audio;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.fxstudy.oraclefx.audio.internal.MusicPlayerHandle;
import org.fxstudy.oraclefx.logic.service.audio.MusicFade;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class JavaFxMusicEngineTest {
    private static final double EPSILON = 1.0e-9;
    private static final SoundSettings DEFAULT_SETTINGS = SoundSettings.defaults();
    private static final String NOCTURNAL_FIRST = ResourcePaths.music("Nocturnal-Ritual.mp3");
    private static final String NOCTURNAL_SECOND = ResourcePaths.music("Nocturnal-Ritual-2.mp3");
    private static final String CHAMBER_FIRST = ResourcePaths.music("Fortune-Tellers-Chamber.mp3");
    private static final String CHAMBER_SECOND = ResourcePaths.music("Fortune-Tellers-Chamber-2.mp3");
    private final Map<String, List<FakeMusicPlayer>> playersByTrack = new HashMap<>();
    private final ManualFadeScheduler scheduler = new ManualFadeScheduler();
    private final MusicFade fade = new MusicFade();

    private JavaFxMusicEngine createEngine() {
        return new JavaFxMusicEngine(this::loadPlayer, scheduler, MusicFade.DEFAULT_FADE_SECONDS);
    }

    private MusicPlayerHandle loadPlayer(String trackResourcePath) {
        FakeMusicPlayer player = new FakeMusicPlayer();
        playersByTrack
            .computeIfAbsent(trackResourcePath, key -> new ArrayList<>())
            .add(player);
        return player;
    }

    private List<FakeMusicPlayer> players(String trackResourcePath) {
        return playersByTrack.getOrDefault(trackResourcePath, List.of());
    }

    private FakeMusicPlayer lastPlayer(String trackResourcePath) {
        List<FakeMusicPlayer> players = players(trackResourcePath);
        Assertions.assertFalse(players.isEmpty(), "Не создан плеер для " + trackResourcePath);
        return players.get(players.size() - 1);
    }

    @Test
    void startsWithFadeInOnFirstTrackAndReachesConfiguredVolume() {
        JavaFxMusicEngine engine = createEngine();

        engine.start(DEFAULT_SETTINGS);

        Assertions.assertEquals(1, players(NOCTURNAL_FIRST).size());
        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);
        Assertions.assertEquals(1, first.playCount());
        Assertions.assertEquals(0.0, first.lastVolume(), EPSILON);
        Assertions.assertEquals(MusicFade.DEFAULT_FADE_SECONDS, first.approachingEndLeadSeconds(), EPSILON);
        Assertions.assertEquals(1, scheduler.startCount());
        Assertions.assertEquals(MusicFade.DEFAULT_FADE_SECONDS, scheduler.lastDurationSeconds(), EPSILON);
        Assertions.assertTrue(scheduler.isActive());
        Assertions.assertTrue(players(NOCTURNAL_SECOND).isEmpty());

        scheduler.progress(0.5);
        Assertions.assertEquals(
                DEFAULT_SETTINGS.effectiveMusicVolume() * fade.incomingFactor(0.5),
                first.lastVolume(),
                EPSILON
        );

        scheduler.complete();
        Assertions.assertEquals(0.35, first.lastVolume(), EPSILON);
        Assertions.assertFalse(scheduler.isActive());
        Assertions.assertEquals(0, first.disposeCount());
    }

    @Test
    void crossfadesBetweenPlaylistTracksAndLoops() {
        JavaFxMusicEngine engine = createEngine();
        engine.start(DEFAULT_SETTINGS);
        scheduler.complete();
        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);

        first.triggerApproachingEnd();

        FakeMusicPlayer second = lastPlayer(NOCTURNAL_SECOND);
        Assertions.assertEquals(1, second.playCount());
        Assertions.assertEquals(2, scheduler.startCount());
        Assertions.assertEquals(0.35, first.lastVolume(), EPSILON);
        Assertions.assertEquals(0.0, second.lastVolume(), EPSILON);

        scheduler.progress(0.5);
        Assertions.assertEquals(0.35 * fade.outgoingFactor(0.5), first.lastVolume(), EPSILON);
        Assertions.assertEquals(0.35 * fade.incomingFactor(0.5), second.lastVolume(), EPSILON);

        scheduler.complete();
        Assertions.assertEquals(1, first.disposeCount());
        Assertions.assertEquals(0.35, second.lastVolume(), EPSILON);
        Assertions.assertEquals(0, second.disposeCount());

        first.triggerApproachingEnd();
        Assertions.assertEquals(1, players(NOCTURNAL_SECOND).size());

        second.triggerEndOfMedia();
        FakeMusicPlayer loopedFirst = lastPlayer(NOCTURNAL_FIRST);
        Assertions.assertEquals(2, players(NOCTURNAL_FIRST).size());
        Assertions.assertNotSame(first, loopedFirst);
        Assertions.assertEquals(1, loopedFirst.playCount());
        Assertions.assertEquals(3, scheduler.startCount());
        scheduler.complete();
        Assertions.assertEquals(1, second.disposeCount());
        Assertions.assertEquals(0.35, loopedFirst.lastVolume(), EPSILON);
        Assertions.assertEquals(0, loopedFirst.disposeCount());
    }

    @Test
    void switchesThemeWithCrossfadeAndRestartsNewPlaylistFromFirstTrack() {
        JavaFxMusicEngine engine = createEngine();
        engine.start(DEFAULT_SETTINGS);
        scheduler.complete();
        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);

        engine.applySettings(new SoundSettings(35, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER));

        FakeMusicPlayer chamberFirst = lastPlayer(CHAMBER_FIRST);
        Assertions.assertEquals(1, chamberFirst.playCount());
        Assertions.assertEquals(2, scheduler.startCount());
        Assertions.assertEquals(0.35, first.lastVolume(), EPSILON);
        Assertions.assertEquals(0.0, chamberFirst.lastVolume(), EPSILON);
        scheduler.complete();
        Assertions.assertEquals(1, first.disposeCount());
        Assertions.assertEquals(0.35, chamberFirst.lastVolume(), EPSILON);

        engine.applySettings(new SoundSettings(50, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER));
        Assertions.assertEquals(1, players(CHAMBER_FIRST).size());
        Assertions.assertEquals(2, scheduler.startCount());
        Assertions.assertEquals(0.5, chamberFirst.lastVolume(), EPSILON);

        chamberFirst.triggerApproachingEnd();
        scheduler.complete();
        FakeMusicPlayer chamberSecond = lastPlayer(CHAMBER_SECOND);
        Assertions.assertEquals(1, chamberSecond.playCount());

        engine.applySettings(new SoundSettings(50, 60, false, MusicTheme.NOCTURNAL_RITUAL));
        FakeMusicPlayer newNocturnalFirst = lastPlayer(NOCTURNAL_FIRST);
        Assertions.assertEquals(2, players(NOCTURNAL_FIRST).size());
        Assertions.assertNotSame(first, newNocturnalFirst);
        Assertions.assertEquals(1, newNocturnalFirst.playCount());
        scheduler.complete();
        Assertions.assertEquals(1, chamberSecond.disposeCount());
        Assertions.assertEquals(0.5, newNocturnalFirst.lastVolume(), EPSILON);
    }

    @Test
    void preservesOutgoingVolumeAndKeepsPlayerWhenThemeChangesDuringFadeIn() {
        JavaFxMusicEngine engine = createEngine();
        engine.start(DEFAULT_SETTINGS);
        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);
        scheduler.progress(0.5);
        double fadeInLevel = fade.incomingFactor(0.5);
        double effectiveVolume = DEFAULT_SETTINGS.effectiveMusicVolume();
        Assertions.assertEquals(effectiveVolume * fadeInLevel, first.lastVolume(), EPSILON);

        engine.applySettings(new SoundSettings(35, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER));

        FakeMusicPlayer chamberFirst = lastPlayer(CHAMBER_FIRST);
        Assertions.assertEquals(0, first.disposeCount());
        Assertions.assertEquals(effectiveVolume * fadeInLevel, first.lastVolume(), EPSILON);
        Assertions.assertEquals(0.0, chamberFirst.lastVolume(), EPSILON);

        scheduler.progress(0.5);
        Assertions.assertEquals(effectiveVolume * fadeInLevel * fade.outgoingFactor(0.5), first.lastVolume(), EPSILON);
        Assertions.assertEquals(effectiveVolume * fade.incomingFactor(0.5), chamberFirst.lastVolume(), EPSILON);
        Assertions.assertEquals(0, first.disposeCount());

        scheduler.complete();
        Assertions.assertEquals(1, first.disposeCount());
        Assertions.assertEquals(0.35, chamberFirst.lastVolume(), EPSILON);
        Assertions.assertEquals(0, chamberFirst.disposeCount());
    }

    @Test
    void preservesOutgoingAndActiveVolumesWhenThemeChangesDuringCrossfade() {
        JavaFxMusicEngine engine = createEngine();
        engine.start(DEFAULT_SETTINGS);
        scheduler.complete();
        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);
        first.triggerApproachingEnd();
        FakeMusicPlayer second = lastPlayer(NOCTURNAL_SECOND);
        scheduler.progress(0.5);
        double outgoingLevel = fade.outgoingFactor(0.5);
        double incomingLevel = fade.incomingFactor(0.5);
        double effectiveVolume = DEFAULT_SETTINGS.effectiveMusicVolume();
        Assertions.assertEquals(effectiveVolume * outgoingLevel, first.lastVolume(), EPSILON);
        Assertions.assertEquals(effectiveVolume * incomingLevel, second.lastVolume(), EPSILON);

        engine.applySettings(new SoundSettings(35, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER));

        FakeMusicPlayer chamberFirst = lastPlayer(CHAMBER_FIRST);
        Assertions.assertEquals(0, first.disposeCount());
        Assertions.assertEquals(0, second.disposeCount());
        Assertions.assertEquals(effectiveVolume * outgoingLevel, first.lastVolume(), EPSILON);
        Assertions.assertEquals(effectiveVolume * incomingLevel, second.lastVolume(), EPSILON);
        Assertions.assertEquals(0.0, chamberFirst.lastVolume(), EPSILON);

        scheduler.progress(0.5);
        Assertions.assertEquals(effectiveVolume * outgoingLevel * fade.outgoingFactor(0.5), first.lastVolume(), EPSILON);
        Assertions.assertEquals(
                effectiveVolume * incomingLevel * fade.outgoingFactor(0.5),
                second.lastVolume(),
                EPSILON
        );
        Assertions.assertEquals(effectiveVolume * fade.incomingFactor(0.5), chamberFirst.lastVolume(), EPSILON);
        Assertions.assertEquals(0, first.disposeCount());
        Assertions.assertEquals(0, second.disposeCount());

        scheduler.complete();
        Assertions.assertEquals(1, first.disposeCount());
        Assertions.assertEquals(1, second.disposeCount());
        Assertions.assertEquals(0.35, chamberFirst.lastVolume(), EPSILON);
        Assertions.assertEquals(0, chamberFirst.disposeCount());
    }

    @Test
    void appliesVolumeAndMuteImmediatelyDuringFadeAndCrossfade() {
        JavaFxMusicEngine engine = createEngine();
        engine.start(DEFAULT_SETTINGS);
        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);
        scheduler.progress(0.5);

        engine.applySettings(new SoundSettings(100, 60, false, MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertEquals(0.5, first.lastVolume(), EPSILON);
        engine.applySettings(new SoundSettings(20, 60, false, MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertEquals(0.2 * fade.incomingFactor(0.5), first.lastVolume(), EPSILON);
        scheduler.complete();
        Assertions.assertEquals(0.2, first.lastVolume(), EPSILON);

        first.triggerApproachingEnd();
        FakeMusicPlayer second = lastPlayer(NOCTURNAL_SECOND);
        scheduler.progress(0.5);
        Assertions.assertEquals(0.2 * fade.outgoingFactor(0.5), first.lastVolume(), EPSILON);
        Assertions.assertEquals(0.2 * fade.incomingFactor(0.5), second.lastVolume(), EPSILON);
        engine.applySettings(new SoundSettings(60, 60, false, MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertEquals(0.6 * fade.outgoingFactor(0.5), first.lastVolume(), EPSILON);
        Assertions.assertEquals(0.6 * fade.incomingFactor(0.5), second.lastVolume(), EPSILON);

        engine.applySettings(new SoundSettings(60, 60, true, MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertEquals(1, first.disposeCount());
        Assertions.assertEquals(1, second.pauseCount());
        Assertions.assertEquals(0.0, second.lastVolume(), EPSILON);
        Assertions.assertFalse(scheduler.isActive());

        engine.applySettings(new SoundSettings(80, 60, true, MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertEquals(1, second.pauseCount());
        Assertions.assertEquals(0.0, second.lastVolume(), EPSILON);

        engine.applySettings(new SoundSettings(80, 60, false, MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertEquals(2, second.playCount());
        Assertions.assertEquals(0.8, second.lastVolume(), EPSILON);
        Assertions.assertEquals(1, players(NOCTURNAL_SECOND).size());
    }

    @Test
    void mutePausesAndUnmuteResumesSamePlayerWithoutLosingPlaylist() {
        JavaFxMusicEngine engine = createEngine();
        engine.start(DEFAULT_SETTINGS);
        scheduler.complete();
        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);

        engine.applySettings(new SoundSettings(35, 60, true, MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertEquals(1, first.pauseCount());
        Assertions.assertEquals(0.0, first.lastVolume(), EPSILON);
        Assertions.assertEquals(0, first.disposeCount());

        engine.applySettings(new SoundSettings(72, 60, true, MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertEquals(1, first.pauseCount());

        engine.applySettings(new SoundSettings(72, 60, false, MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertEquals(2, first.playCount());
        Assertions.assertEquals(0.72, first.lastVolume(), EPSILON);
        Assertions.assertEquals(1, players(NOCTURNAL_FIRST).size());

        first.triggerApproachingEnd();
        Assertions.assertEquals(1, players(NOCTURNAL_SECOND).size());
    }

    @Test
    void staysSilentUntilUnmutedAndStartsSelectedThemeFromFirstTrack() {
        JavaFxMusicEngine engine = createEngine();
        engine.start(new SoundSettings(35, 60, true, MusicTheme.FORTUNE_TELLERS_CHAMBER));

        Assertions.assertTrue(playersByTrack.isEmpty());
        Assertions.assertEquals(0, scheduler.startCount());

        engine.applySettings(new SoundSettings(35, 60, true, MusicTheme.NOCTURNAL_RITUAL));
        engine.applySettings(new SoundSettings(35, 60, true, MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertTrue(playersByTrack.isEmpty());
        Assertions.assertEquals(0, scheduler.startCount());

        engine.applySettings(new SoundSettings(35, 60, false, MusicTheme.NOCTURNAL_RITUAL));
        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);
        Assertions.assertEquals(1, first.playCount());
        Assertions.assertEquals(1, scheduler.startCount());
        Assertions.assertTrue(players(CHAMBER_FIRST).isEmpty());
    }

    @Test
    void startsWhenVolumeRisesFromZeroWithoutStartingOnMutedAtLaunch() {
        JavaFxMusicEngine zeroVolumeEngine = createEngine();
        zeroVolumeEngine.start(new SoundSettings(0, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER));
        Assertions.assertTrue(playersByTrack.isEmpty());
        Assertions.assertEquals(0, scheduler.startCount());

        zeroVolumeEngine.applySettings(new SoundSettings(50, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER));
        FakeMusicPlayer chamberFirst = lastPlayer(CHAMBER_FIRST);
        Assertions.assertEquals(1, chamberFirst.playCount());
        Assertions.assertEquals(1, scheduler.startCount());
    }

    @Test
    void ignoresCallbacksFromCancelledTransitions() {
        JavaFxMusicEngine engine = createEngine();
        engine.start(DEFAULT_SETTINGS);
        scheduler.complete();
        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);

        first.triggerApproachingEnd();

        FakeMusicPlayer second = lastPlayer(NOCTURNAL_SECOND);
        double firstVolumeBefore = first.lastVolume();
        double secondVolumeBefore = second.lastVolume();
        scheduler.forceProgress(0, 0.9);
        Assertions.assertEquals(firstVolumeBefore, first.lastVolume(), EPSILON);
        Assertions.assertEquals(secondVolumeBefore, second.lastVolume(), EPSILON);
        scheduler.forceFinished(0);
        Assertions.assertEquals(0, first.disposeCount());

        scheduler.progress(0.5);
        Assertions.assertEquals(0.35 * fade.outgoingFactor(0.5), first.lastVolume(), EPSILON);
        Assertions.assertEquals(0.35 * fade.incomingFactor(0.5), second.lastVolume(), EPSILON);
        scheduler.complete();
        Assertions.assertEquals(1, first.disposeCount());
    }

    @Test
    void ignoresFailedPlayerCallbacksAndRetriesAfterThemeChange() {
        JavaFxMusicEngine engine = createEngine();
        engine.start(DEFAULT_SETTINGS);
        scheduler.complete();
        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);

        first.triggerError();
        Assertions.assertEquals(1, first.disposeCount());

        engine.applySettings(new SoundSettings(60, 60, false, MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertEquals(1, players(NOCTURNAL_FIRST).size());
        first.triggerEndOfMedia();
        Assertions.assertTrue(players(NOCTURNAL_SECOND).isEmpty());

        engine.applySettings(new SoundSettings(60, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER));
        FakeMusicPlayer chamberFirst = lastPlayer(CHAMBER_FIRST);
        Assertions.assertEquals(1, chamberFirst.playCount());
        Assertions.assertEquals(2, scheduler.startCount());
        scheduler.complete();

        first.triggerError();
        Assertions.assertEquals(0, chamberFirst.disposeCount());
        Assertions.assertEquals(0.6, chamberFirst.lastVolume(), EPSILON);
    }

    @Test
    void stopsReleasesPlayersAndIgnoresStaleCallbacks() {
        JavaFxMusicEngine engine = createEngine();
        engine.start(DEFAULT_SETTINGS);
        scheduler.progress(0.5);
        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);
        double firstVolumeBeforeStop = first.lastVolume();

        engine.stop();

        Assertions.assertEquals(1, first.disposeCount());
        Assertions.assertFalse(scheduler.isActive());
        scheduler.forceProgress(0, 0.8);
        Assertions.assertEquals(firstVolumeBeforeStop, first.lastVolume(), EPSILON);
        scheduler.forceFinished(0);
        Assertions.assertEquals(1, first.disposeCount());

        engine.applySettings(new SoundSettings(35, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER));
        Assertions.assertEquals(1, playersByTrack.size());
        Assertions.assertDoesNotThrow(engine::stop);

        engine.start(new SoundSettings(35, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER));
        FakeMusicPlayer chamberFirst = lastPlayer(CHAMBER_FIRST);
        Assertions.assertEquals(1, chamberFirst.playCount());
        scheduler.complete();
        chamberFirst.triggerApproachingEnd();
        FakeMusicPlayer chamberSecond = lastPlayer(CHAMBER_SECOND);
        Assertions.assertEquals(1, chamberSecond.playCount());

        engine.stop();
        Assertions.assertEquals(1, chamberFirst.disposeCount());
        Assertions.assertEquals(1, chamberSecond.disposeCount());
        scheduler.forceProgress(2, 0.5);
        scheduler.forceFinished(2);
        Assertions.assertEquals(1, chamberFirst.disposeCount());
        Assertions.assertEquals(1, chamberSecond.disposeCount());
    }

    @Test
    void degradesToSilenceOnMissingAndBrokenResources() {
        JavaFxMusicEngine missingEngine =
                new JavaFxMusicEngine(trackResourcePath -> null, scheduler, MusicFade.DEFAULT_FADE_SECONDS);
        Assertions.assertDoesNotThrow(() -> missingEngine.start(DEFAULT_SETTINGS));
        Assertions.assertDoesNotThrow(() -> missingEngine.applySettings(
                new SoundSettings(35, 60, true, MusicTheme.NOCTURNAL_RITUAL)
        ));
        Assertions.assertEquals(0, scheduler.startCount());
        Assertions.assertDoesNotThrow(missingEngine::stop);

        JavaFxMusicEngine brokenEngine =
                new JavaFxMusicEngine(trackResourcePath -> {
            throw new IOException("Повреждённый ресурс: " + trackResourcePath);
        }, scheduler, MusicFade.DEFAULT_FADE_SECONDS);
        Assertions.assertDoesNotThrow(() -> brokenEngine.start(DEFAULT_SETTINGS));
        Assertions.assertEquals(0, scheduler.startCount());

        JavaFxMusicEngine missingNextEngine = new JavaFxMusicEngine(
                trackResourcePath -> trackResourcePath.equals(NOCTURNAL_SECOND) ? null : loadPlayer(trackResourcePath),
                scheduler,
                MusicFade.DEFAULT_FADE_SECONDS
        );
        missingNextEngine.start(DEFAULT_SETTINGS);
        scheduler.complete();
        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);
        first.triggerApproachingEnd();
        Assertions.assertEquals(1, first.disposeCount());
        Assertions.assertTrue(players(NOCTURNAL_SECOND).isEmpty());
        Assertions.assertDoesNotThrow(missingNextEngine::stop);
    }

    @Test
    void swallowsAudioDeviceOperationErrors() {
        FakeMusicPlayer player = new FakeMusicPlayer();
        player.shouldThrowOnConfigure(true);
        player.shouldThrowOnPlayback(true);
        player.shouldThrowOnVolume(true);
        player.shouldThrowOnDispose(true);
        JavaFxMusicEngine engine =
                new JavaFxMusicEngine(trackResourcePath -> player, scheduler, MusicFade.DEFAULT_FADE_SECONDS);

        Assertions.assertDoesNotThrow(() -> {
            engine.start(DEFAULT_SETTINGS);
            scheduler.progress(0.5);
            scheduler.complete();
            engine.applySettings(new SoundSettings(35, 60, true, MusicTheme.NOCTURNAL_RITUAL));
            engine.applySettings(new SoundSettings(35, 60, false, MusicTheme.NOCTURNAL_RITUAL));
            engine.stop();
        });
    }

    @Test
    void degradesToSilenceWhenFadeSchedulingFails() {
        ManualFadeScheduler failingScheduler = new ManualFadeScheduler();
        failingScheduler.shouldThrowOnStart(true);
        JavaFxMusicEngine engine =
                new JavaFxMusicEngine(this::loadPlayer, failingScheduler, MusicFade.DEFAULT_FADE_SECONDS);

        Assertions.assertDoesNotThrow(() -> engine.start(DEFAULT_SETTINGS));

        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);
        Assertions.assertEquals(1, first.playCount());
        Assertions.assertEquals(1, first.disposeCount());
        engine.applySettings(new SoundSettings(60, 60, false, MusicTheme.NOCTURNAL_RITUAL));
        Assertions.assertEquals(1, players(NOCTURNAL_FIRST).size());
    }

    @Test
    void appliesSettingsBeforeStartOnlyAfterExplicitStartAndHandlesRepeatedStart() {
        JavaFxMusicEngine engine = createEngine();
        engine.applySettings(new SoundSettings(72, 60, true, MusicTheme.FORTUNE_TELLERS_CHAMBER));
        Assertions.assertTrue(playersByTrack.isEmpty());
        Assertions.assertEquals(0, scheduler.startCount());

        engine.start(DEFAULT_SETTINGS);
        FakeMusicPlayer first = lastPlayer(NOCTURNAL_FIRST);
        Assertions.assertEquals(1, first.playCount());
        scheduler.complete();

        engine.start(new SoundSettings(50, 60, false, MusicTheme.FORTUNE_TELLERS_CHAMBER));
        FakeMusicPlayer chamberFirst = lastPlayer(CHAMBER_FIRST);
        Assertions.assertEquals(1, chamberFirst.playCount());
        Assertions.assertEquals(2, scheduler.startCount());
        Assertions.assertFalse(playersByTrack.isEmpty());
    }
}

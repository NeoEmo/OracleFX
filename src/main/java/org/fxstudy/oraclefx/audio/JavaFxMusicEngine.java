package org.fxstudy.oraclefx.audio;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.fxstudy.oraclefx.audio.internal.FadeScheduler;
import org.fxstudy.oraclefx.audio.internal.FxFadeScheduler;
import org.fxstudy.oraclefx.audio.internal.JavaFxMusicPlayer;
import org.fxstudy.oraclefx.audio.internal.MusicPlayerHandle;
import org.fxstudy.oraclefx.audio.internal.MusicPlayerLoader;
import org.fxstudy.oraclefx.audio.internal.OutgoingMusicPlayer;
import org.fxstudy.oraclefx.logic.service.audio.MusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.MusicFade;
import org.fxstudy.oraclefx.logic.service.audio.MusicPlaylist;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;

/**
 * Музыкальный движок на JavaFX {@code MediaPlayer}: играет плейлист выбранной
 * темы по кругу, плавно появляется при старте, делает crossfade между треками
 * и при смене темы, немедленно применяет громкость и mute. Ошибки ресурсов,
 * загрузки и аудиоподсистемы деградируют в тишину без исключений.
 */
public final class JavaFxMusicEngine implements MusicEngine {
    private static final String MUSIC_RESOURCE_ROOT = "/org/fxstudy/oraclefx/";
    private static final double SILENT_VOLUME = 0.0;
    private static final double INITIAL_TRANSITION_PROGRESS = 0.0;
    private static final double COMPLETE_TRANSITION_PROGRESS = 1.0;
    private final MusicPlayerLoader playerLoader;
    private final FadeScheduler fadeScheduler;
    private final MusicFade fadeCurve = new MusicFade();
    private final double fadeDurationSeconds;
    private SoundSettings settings = SoundSettings.defaults();
    private MusicPlaylist playlist;
    private MusicPlayerHandle activePlayer;
    private final List<OutgoingMusicPlayer> outgoingPlayers = new ArrayList<>();
    private boolean started;
    private boolean failed;
    private boolean transitionActive;
    private double transitionProgress = COMPLETE_TRANSITION_PROGRESS;
    private long transitionGeneration;

    public JavaFxMusicEngine() {
        this(JavaFxMusicEngine::loadJavaFxPlayer, new FxFadeScheduler(), MusicFade.DEFAULT_FADE_SECONDS);
    }

    JavaFxMusicEngine(MusicPlayerLoader playerLoader, FadeScheduler fadeScheduler, double fadeDurationSeconds) {
        this.playerLoader = Objects.requireNonNull(playerLoader, "playerLoader");
        this.fadeScheduler = Objects.requireNonNull(fadeScheduler, "fadeScheduler");
        this.fadeDurationSeconds = fadeDurationSeconds;
    }

    private static MusicPlayerHandle loadJavaFxPlayer(String trackResourcePath) throws Exception {
        URL resource = JavaFxMusicEngine.class.getResource(MUSIC_RESOURCE_ROOT + trackResourcePath);
        if (resource == null) {
            return null;
        }
        return new JavaFxMusicPlayer(resource.toExternalForm());
    }

    @Override
    public void start(SoundSettings initialSettings) {
        Objects.requireNonNull(initialSettings, "initialSettings");
        if (started) {
            applySettings(initialSettings);
            return;
        }
        settings = initialSettings;
        started = true;
        failed = false;
        playlist = new MusicPlaylist(settings.musicTheme());
        if (isSilent(settings)) {
            return;
        }
        startCurrentTrackWithFadeIn();
    }

    @Override
    public void applySettings(SoundSettings updatedSettings) {
        Objects.requireNonNull(updatedSettings, "updatedSettings");
        if (!started) {
            settings = updatedSettings;
            return;
        }
        SoundSettings previousSettings = settings;
        settings = updatedSettings;
        boolean wasSilent = isSilent(previousSettings);
        boolean isSilentNow = isSilent(updatedSettings);
        if (previousSettings.musicTheme() != updatedSettings.musicTheme()) {
            applyThemeChange(isSilentNow);
            return;
        }
        if (isSilentNow) {
            if (!wasSilent) {
                enterSilence();
            } else if (activePlayer != null) {
                setPlayerVolume(activePlayer, SILENT_VOLUME);
            }
            return;
        }
        if (wasSilent) {
            resumePlayback();
            return;
        }
        applyCurrentVolumes();
    }

    @Override
    public void stop() {
        started = false;
        failed = false;
        playlist = null;
        cancelTransition();
        transitionProgress = COMPLETE_TRANSITION_PROGRESS;
        disposeOutgoingPlayers();
        disposeActivePlayer();
    }

    private void applyThemeChange(boolean isSilentNow) {
        playlist = new MusicPlaylist(settings.musicTheme());
        failed = false;
        if (isSilentNow) {
            releaseAllPlayers();
            return;
        }
        if (activePlayer == null) {
            releaseAllPlayers();
            startCurrentTrackWithFadeIn();
            return;
        }
        startCrossfade(playlist.currentTrackResourcePath());
    }

    private void startCurrentTrackWithFadeIn() {
        if (!started || failed) {
            return;
        }
        MusicPlayerHandle player = loadPlayer(playlist.currentTrackResourcePath());
        if (player == null) {
            markFailed();
            return;
        }
        configurePlayer(player);
        cancelTransition();
        disposeOutgoingPlayers();
        activePlayer = player;
        transitionActive = true;
        transitionProgress = INITIAL_TRANSITION_PROGRESS;
        applyVolumesAt(transitionProgress);
        runAudioAction(player::play);
        scheduleTransitionFade();
    }

    private void startCrossfade(String nextTrackResourcePath) {
        if (!started || failed) {
            return;
        }
        MusicPlayerHandle nextPlayer = loadPlayer(nextTrackResourcePath);
        if (nextPlayer == null) {
            markFailed();
            return;
        }
        configurePlayer(nextPlayer);
        boolean wasTransitionActive = transitionActive;
        double previousProgress = transitionProgress;
        if (wasTransitionActive) {
            double previousOutgoingFactor = fadeCurve.outgoingFactor(previousProgress);
            for (OutgoingMusicPlayer outgoing : outgoingPlayers) {
                outgoing.scaleFadeStartLevel(previousOutgoingFactor);
            }
        }
        double activeStartLevel =
                wasTransitionActive ? fadeCurve.incomingFactor(previousProgress) : COMPLETE_TRANSITION_PROGRESS;
        outgoingPlayers.add(new OutgoingMusicPlayer(activePlayer, activeStartLevel));
        cancelTransition();
        activePlayer = nextPlayer;
        transitionActive = true;
        transitionProgress = INITIAL_TRANSITION_PROGRESS;
        applyVolumesAt(transitionProgress);
        runAudioAction(nextPlayer::play);
        scheduleTransitionFade();
    }

    private void scheduleTransitionFade() {
        long generation = transitionGeneration;
        try {
            fadeScheduler.startFade(fadeDurationSeconds, progress -> onTransitionProgress(progress, generation), () -> onTransitionFinished(
                    generation
            ));
        } catch (RuntimeException | LinkageError _) {
            markFailed();
        }
    }

    private void onTransitionProgress(double progress, long generation) {
        if (!transitionActive || generation != transitionGeneration) {
            return;
        }
        transitionProgress = Math.clamp(progress, 0.0, 1.0);
        applyVolumesAt(transitionProgress);
    }

    private void onTransitionFinished(long generation) {
        if (!transitionActive || generation != transitionGeneration) {
            return;
        }
        disposeOutgoingPlayers();
        transitionActive = false;
        transitionProgress = COMPLETE_TRANSITION_PROGRESS;
        applyVolumesAt(COMPLETE_TRANSITION_PROGRESS);
    }

    private void applyVolumesAt(double progress) {
        double effectiveVolume = settings.effectiveMusicVolume();
        if (activePlayer != null) {
            double incomingVolume = fadeCurve.trackVolume(effectiveVolume, fadeCurve.incomingFactor(progress));
            setPlayerVolume(activePlayer, incomingVolume);
        }
        double outgoingFadeFactor = fadeCurve.outgoingFactor(progress);
        for (OutgoingMusicPlayer outgoing : outgoingPlayers) {
            double outgoingVolume = effectiveVolume * outgoing.fadeStartLevel() * outgoingFadeFactor;
            setPlayerVolume(outgoing.player(), outgoingVolume);
        }
    }

    private void applyCurrentVolumes() {
        double progress = transitionActive ? transitionProgress : COMPLETE_TRANSITION_PROGRESS;
        applyVolumesAt(progress);
    }

    private void enterSilence() {
        cancelTransition();
        disposeOutgoingPlayers();
        transitionProgress = COMPLETE_TRANSITION_PROGRESS;
        if (activePlayer == null) {
            return;
        }
        setPlayerVolume(activePlayer, SILENT_VOLUME);
        runAudioAction(activePlayer::pause);
    }

    private void resumePlayback() {
        if (!started || failed) {
            return;
        }
        if (activePlayer == null) {
            startCurrentTrackWithFadeIn();
            return;
        }
        cancelTransition();
        disposeOutgoingPlayers();
        transitionActive = false;
        transitionProgress = COMPLETE_TRANSITION_PROGRESS;
        applyVolumesAt(COMPLETE_TRANSITION_PROGRESS);
        runAudioAction(activePlayer::play);
    }

    private void handleTrackBoundary(MusicPlayerHandle player) {
        if (!started || failed || player != activePlayer) {
            return;
        }
        startCrossfade(playlist.advance());
    }

    private void handlePlayerError(MusicPlayerHandle player) {
        if (!started) {
            return;
        }
        if (player != activePlayer && !isOutgoingPlayer(player)) {
            return;
        }
        markFailed();
    }

    private boolean isOutgoingPlayer(MusicPlayerHandle player) {
        for (OutgoingMusicPlayer outgoing : outgoingPlayers) {
            if (outgoing.player() == player) {
                return true;
            }
        }
        return false;
    }

    private void markFailed() {
        failed = true;
        releaseAllPlayers();
    }

    private void releaseAllPlayers() {
        cancelTransition();
        disposeOutgoingPlayers();
        disposeActivePlayer();
    }

    private void cancelTransition() {
        transitionGeneration++;
        transitionActive = false;
        runAudioAction(fadeScheduler::cancelFade);
    }

    private void configurePlayer(MusicPlayerHandle player) {
        runAudioAction(() -> player.setOnEndOfMedia(() -> handleTrackBoundary(player)));
        runAudioAction(() -> player.setOnApproachingEnd(fadeDurationSeconds, () -> handleTrackBoundary(player)));
        runAudioAction(() -> player.setOnError(() -> handlePlayerError(player)));
    }

    private MusicPlayerHandle loadPlayer(String trackResourcePath) {
        try {
            return playerLoader.load(trackResourcePath);
        } catch (Exception | LinkageError _) {
            return null;
        }
    }

    private void setPlayerVolume(MusicPlayerHandle player, double volume) {
        if (player == null) {
            return;
        }
        runAudioAction(() -> player.setVolume(volume));
    }

    private void disposeActivePlayer() {
        MusicPlayerHandle player = activePlayer;
        activePlayer = null;
        disposePlayer(player);
    }

    private void disposeOutgoingPlayers() {
        List<OutgoingMusicPlayer> playersToDispose = List.copyOf(outgoingPlayers);
        outgoingPlayers.clear();
        for (OutgoingMusicPlayer outgoing : playersToDispose) {
            disposePlayer(outgoing.player());
        }
    }

    private void disposePlayer(MusicPlayerHandle player) {
        if (player == null) {
            return;
        }
        runAudioAction(player::dispose);
    }

    private void runAudioAction(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException | LinkageError _) {
            // Ошибка аудиоподсистемы не должна прерывать запуск и интерфейс приложения.
        }
    }

    private static boolean isSilent(SoundSettings currentSettings) {
        return currentSettings.effectiveMusicVolume() <= SILENT_VOLUME;
    }
}

package org.fxstudy.oraclefx.audio.internal;

/**
 * Плеер, который плавно затухает после crossfade или смены темы. Хранит
 * уровень громкости на момент начала нового перехода, чтобы не сбрасывать
 * уже звучащий плеер в полную громкость при быстрой смене темы.
 */
public final class OutgoingMusicPlayer {
    private final MusicPlayerHandle player;
    private double fadeStartLevel;

    public OutgoingMusicPlayer(MusicPlayerHandle player, double fadeStartLevel) {
        this.player = player;
        this.fadeStartLevel = fadeStartLevel;
    }

    public MusicPlayerHandle player() {
        return player;
    }

    public double fadeStartLevel() {
        return fadeStartLevel;
    }

    public void scaleFadeStartLevel(double factor) {
        fadeStartLevel *= factor;
    }
}

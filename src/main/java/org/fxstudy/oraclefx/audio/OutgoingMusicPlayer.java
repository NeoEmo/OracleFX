package org.fxstudy.oraclefx.audio;

/**
 * Плеер, который плавно затухает после crossfade или смены темы. Хранит
 * уровень громкости на момент начала нового перехода, чтобы не сбрасывать
 * уже звучащий плеер в полную громкость при быстрой смене темы.
 */
final class OutgoingMusicPlayer {
    private final MusicPlayerHandle player;
    private double fadeStartLevel;

    OutgoingMusicPlayer(MusicPlayerHandle player, double fadeStartLevel) {
        this.player = player;
        this.fadeStartLevel = fadeStartLevel;
    }

    MusicPlayerHandle player() {
        return player;
    }

    double fadeStartLevel() {
        return fadeStartLevel;
    }

    void scaleFadeStartLevel(double factor) {
        fadeStartLevel *= factor;
    }
}

package org.fxstudy.oraclefx.audio;

/**
 * Управление одним загруженным звуковым клипом. Позволяет подменять
 * {@code AudioClip} в модульных тестах без JavaFX и аудиоустройства.
 * {@code setVolume} задаёт громкость для последующих запусков: JavaFX
 * {@code AudioClip} не позволяет менять громкость уже играющего экземпляра.
 */
interface AudioClipHandle {
    void play(double volume, double rate);

    void stop();

    void setVolume(double volume);
}

package org.fxstudy.oraclefx.ui.internal;

/**
 * Звезда на фоне сцены Оракула: нормализованная позиция и параметры мерцания.
 */
public final class Star {
    public final double nx;
    public final double ny;
    public final double r;
    public final double phase;
    public final double speed;
    public final boolean sparkle;
    public final int tint;

    public Star(double nx, double ny, double r, double phase, double speed, boolean sparkle, int tint) {
        this.nx = nx;
        this.ny = ny;
        this.r = r;
        this.phase = phase;
        this.speed = speed;
        this.sparkle = sparkle;
        this.tint = tint;
    }
}

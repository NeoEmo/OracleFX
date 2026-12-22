package org.fxstudy.oraclefx.ui.internal;

/**
 * Светящаяся частица (искра) на фоне сцены Оракула.
 */
public final class Mote {
    public final double x;
    public final double phase;
    public final double speed;
    public final double size;
    public final boolean warm;

    public Mote(double x, double phase, double speed, double size, boolean warm) {
        this.x = x;
        this.phase = phase;
        this.speed = speed;
        this.size = size;
        this.warm = warm;
    }
}

package org.fxstudy.oraclefx.ui.internal.oracle;

/**
 * Светящаяся частица (искра) на фоне сцены Оракула.
 */
public final class Mote {
    public final double horizontalPosition;
    public final double phase;
    public final double speed;
    public final double size;
    public final boolean isWarm;

    public Mote(double horizontalPosition, double phase, double speed, double size, boolean isWarm) {
        this.horizontalPosition = horizontalPosition;
        this.phase = phase;
        this.speed = speed;
        this.size = size;
        this.isWarm = isWarm;
    }
}

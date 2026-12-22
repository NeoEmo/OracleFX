package org.fxstudy.oraclefx.ui.internal.oracle;

/**
 * Звезда на фоне сцены Оракула: нормализованная позиция и параметры мерцания.
 */
public final class Star {
    public final double normalizedX;
    public final double normalizedY;
    public final double baseRadius;
    public final double phase;
    public final double speed;
    public final boolean sparkle;
    public final int tintIndex;

    public Star(
            double normalizedX,
            double normalizedY,
            double baseRadius,
            double phase,
            double speed,
            boolean sparkle,
            int tintIndex
    ) {
        this.normalizedX = normalizedX;
        this.normalizedY = normalizedY;
        this.baseRadius = baseRadius;
        this.phase = phase;
        this.speed = speed;
        this.sparkle = sparkle;
        this.tintIndex = tintIndex;
    }
}

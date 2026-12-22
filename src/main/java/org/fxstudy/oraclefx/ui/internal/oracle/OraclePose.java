package org.fxstudy.oraclefx.ui.internal.oracle;

/**
 * Текущая поза Оракула: моргание, речь, видение и смещения фигуры.
 */
public record OraclePose(
        double blinkAmount,
        double mouthOpenAmount,
        boolean isTalking,
        double visionElapsedSeconds,
        double visionEnvelope,
        double bodyOffsetX,
        double bodyOffsetY,
        double headOffsetX,
        double headOffsetY,
        double headTiltDegrees
) {}

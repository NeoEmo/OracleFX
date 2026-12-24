package org.fxstudy.oraclefx.logic.service.audio;

/**
 * Кривая плавного появления, затухания и crossfade музыки.
 * Прогресс и множители громкости лежат в пределах от 0 до 1.
 */
public final class MusicFade {
    public static final double DEFAULT_FADE_SECONDS = 2.0;
    private static final double MIN_FACTOR = 0.0;
    private static final double MAX_FACTOR = 1.0;
    private static final double SMOOTHSTEP_QUADRATIC_COEFFICIENT = 3.0;
    private static final double SMOOTHSTEP_CUBIC_COEFFICIENT = 2.0;

    /**
     * Плавная S-образная кривая от 0 к 1 по прогрессу от 0 до 1.
     */
    public double factor(double progress) {
        double clampedProgress = Math.clamp(progress, MIN_FACTOR, MAX_FACTOR);
        return clampedProgress * clampedProgress * (SMOOTHSTEP_QUADRATIC_COEFFICIENT - SMOOTHSTEP_CUBIC_COEFFICIENT * clampedProgress);
    }

    public double incomingFactor(double progress) {
        return factor(progress);
    }

    public double outgoingFactor(double progress) {
        return MAX_FACTOR - factor(progress);
    }

    public double trackVolume(double effectiveMusicVolume, double fadeFactor) {
        double clampedVolume = Math.clamp(effectiveMusicVolume, MIN_FACTOR, MAX_FACTOR);
        double clampedFactor = Math.clamp(fadeFactor, MIN_FACTOR, MAX_FACTOR);
        return clampedVolume * clampedFactor;
    }
}

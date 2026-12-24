package org.fxstudy.oraclefx.logic.service.audio;

/**
 * Кривая затухания звука перемешивания вместе с анимацией: первую половину
 * эффект звучит в полную силу, затем плавно уходит в тишину к концу анимации.
 */
public final class ShuffleFade {
    private static final double FADE_START_PROGRESS = 0.5;
    private static final double SMOOTHSTEP_QUADRATIC_COEFFICIENT = 3.0;
    private static final double SMOOTHSTEP_CUBIC_COEFFICIENT = 2.0;

    /**
     * Возвращает множитель громкости от 0 до 1 для прогресса анимации от 0 до 1.
     */
    public double volumeFactor(double progress) {
        double clampedProgress = Math.clamp(progress, 0.0, 1.0);
        if (clampedProgress <= FADE_START_PROGRESS) {
            return 1.0;
        }
        double remaining = Math.clamp((1.0 - clampedProgress) / (1.0 - FADE_START_PROGRESS), 0.0, 1.0);
        return remaining * remaining * (SMOOTHSTEP_QUADRATIC_COEFFICIENT - SMOOTHSTEP_CUBIC_COEFFICIENT * remaining);
    }
}

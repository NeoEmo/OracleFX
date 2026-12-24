package org.fxstudy.oraclefx.ui.internal;

/**
 * Чистые числовые помощники карточной сцены: ограничение прогресса и сглаживание.
 */
final class SceneMath {
    private SceneMath() {
    }

    static double clamp01(double value) {
        return Math.clamp(value, 0.0, 1.0);
    }

    static double smoothStep(double progress) {
        double clamped = clamp01(progress);
        return clamped * clamped * (3.0 - 2.0 * clamped);
    }

    static double smoothStep(double edgeStart, double edgeEnd, double value) {
        if (edgeEnd <= edgeStart) {
            return value >= edgeEnd ? 1.0 : 0.0;
        }
        return smoothStep((value - edgeStart) / (edgeEnd - edgeStart));
    }
}

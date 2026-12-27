package org.fxstudy.oraclefx.engine.scene;

/**
 * Чистые геометрические и интерполяционные операции, общие для слоёв сцены.
 */
public final class SceneGeometry {
    private SceneGeometry() {
    }

    public static double clamp(double value, double minimum, double maximum) {
        return Math.clamp(value, minimum, maximum);
    }

    public static double clamp01(double value) {
        return Math.clamp(value, 0.0, 1.0);
    }

    public static double lerp(double start, double end, double progress) {
        return start + (end - start) * clamp01(progress);
    }

    public static double inverseLerp(double start, double end, double value) {
        if (end <= start) {
            return value >= end ? 1.0 : 0.0;
        }
        return clamp01((value - start) / (end - start));
    }

    public static double smoothStep(double progress) {
        double clamped = clamp01(progress);
        return clamped * clamped * (3.0 - 2.0 * clamped);
    }

    public static double smoothStep(double edgeStart, double edgeEnd, double value) {
        if (edgeEnd <= edgeStart) {
            return value >= edgeEnd ? 1.0 : 0.0;
        }
        return smoothStep((value - edgeStart) / (edgeEnd - edgeStart));
    }

    public static ScenePoint pointOnCircle(double centerX, double centerY, double radius, double angleDegrees) {
        double angleRadians = Math.toRadians(angleDegrees);
        return new ScenePoint(centerX + Math.cos(angleRadians) * radius, centerY + Math.sin(angleRadians) * radius);
    }
}

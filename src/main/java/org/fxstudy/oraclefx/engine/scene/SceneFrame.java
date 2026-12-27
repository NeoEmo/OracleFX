package org.fxstudy.oraclefx.engine.scene;

/**
 * Параметры одного кадра сцены: размеры Canvas и прошедшее время анимации.
 */
public record SceneFrame(double width, double height, double elapsedSeconds) {
    public SceneFrame {
        if (!Double.isFinite(width) || !Double.isFinite(height) || width < 0.0 || height < 0.0) {
            throw new IllegalArgumentException(
                    "Размеры кадра должны быть неотрицательными конечными числами: " + width + "x" + height
            );
        }
        if (!Double.isFinite(elapsedSeconds) || elapsedSeconds < 0.0) {
            throw new IllegalArgumentException(
                    "Время кадра должно быть неотрицательным конечным числом: " + elapsedSeconds
            );
        }
    }

    public static SceneFrame of(double width, double height) {
        return new SceneFrame(width, height, 0.0);
    }

    public boolean hasArea() {
        return width > 0.0 && height > 0.0;
    }
}

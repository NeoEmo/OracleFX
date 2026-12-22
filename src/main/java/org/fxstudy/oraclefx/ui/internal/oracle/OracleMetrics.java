package org.fxstudy.oraclefx.ui.internal.oracle;

/**
 * Логическая геометрия сцены Оракула и расчёт положения фигуры в окне.
 */
public final class OracleMetrics {
    public static final double LOGICAL_WIDTH = 760.0;
    public static final double LOGICAL_HEIGHT = 900.0;
    public static final double FOOTER_HEIGHT = 74.0;
    private static final double FIGURE_CENTER_X = 380.0;
    private static final double FIGURE_RIGHT_REACH = 400.0;
    private static final double MAX_CENTER_X = 260.0;
    private static final double CENTER_X_RATIO = 0.34;

    private OracleMetrics() {
    }

    public static double scale(double height) {
        return Math.max(200.0, height - FOOTER_HEIGHT) / LOGICAL_HEIGHT;
    }

    public static double centerX(double width) {
        return Math.min(MAX_CENTER_X, width * CENTER_X_RATIO);
    }

    public static double translateX(double width, double height) {
        return centerX(width) - FIGURE_CENTER_X * scale(height);
    }

    public static double canvasWidth(double width, double height) {
        return Math.min(width, Math.ceil(centerX(width) + FIGURE_RIGHT_REACH * scale(height)));
    }
}

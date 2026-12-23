package org.fxstudy.oraclefx.ui.internal;

import javafx.scene.paint.Color;

/**
 * Общая брендовая палитра приложения OracleFX.
 */
public final class AppPalette {
    public static final Color GOLD = Color.web("#e6c36a");
    public static final Color TEAL = Color.web("#59e0d2");
    public static final Color PALE_CREAM = Color.web("#fff3c4");
    public static final Color SOFT_GOLD = Color.web("#ffe6a6");
    public static final Color VIOLET = Color.web("#9b7bff");
    public static final Color TEXT_GOLD = Color.web("#f6dfa0");

    private AppPalette() {
    }

    /**
     * Возвращает цвет с заданной прозрачностью, ограниченной диапазоном 0..1.
     */
    public static Color withAlpha(Color color, double alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), clampAlpha(alpha));
    }

    private static double clampAlpha(double alpha) {
        return Math.max(0.0, Math.min(1.0, alpha));
    }
}

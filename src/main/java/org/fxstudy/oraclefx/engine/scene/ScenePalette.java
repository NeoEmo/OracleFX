package org.fxstudy.oraclefx.engine.scene;

import java.util.Objects;
import javafx.scene.paint.Color;

/**
 * Брендовая палитра OracleFX и чистые операции над цветами для процедурной
 * отрисовки сцены.
 */
public final class ScenePalette {
    public static final Color GOLD = Color.web("#e6c36a");
    public static final Color TEAL = Color.web("#59e0d2");
    public static final Color PALE_CREAM = Color.web("#fff3c4");
    public static final Color SOFT_GOLD = Color.web("#ffe6a6");
    public static final Color VIOLET = Color.web("#9b7bff");
    public static final Color TEXT_GOLD = Color.web("#f6dfa0");

    private ScenePalette() {
    }

    /**
     * Возвращает цвет с заданной прозрачностью, ограниченной диапазоном 0..1.
     */
    public static Color withAlpha(Color color, double alpha) {
        Objects.requireNonNull(color, "color");
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), clampAlpha(alpha));
    }

    public static Color goldColor(double alpha) {
        return withAlpha(GOLD, alpha);
    }

    public static Color rgba(int red, int green, int blue, double alpha) {
        return Color.rgb(red, green, blue, clampAlpha(alpha));
    }

    /**
     * Смешивает два цвета, ограничивая долю второго цвета диапазоном 0..1.
     */
    public static Color mix(Color firstColor, Color secondColor, double mixAmount) {
        Objects.requireNonNull(firstColor, "firstColor");
        Objects.requireNonNull(secondColor, "secondColor");
        double clampedAmount = clampAlpha(mixAmount);
        return new Color(
                firstColor.getRed() + (secondColor.getRed() - firstColor.getRed()) * clampedAmount,
                firstColor.getGreen() + (secondColor.getGreen() - firstColor.getGreen()) * clampedAmount,
                firstColor.getBlue() + (secondColor.getBlue() - firstColor.getBlue()) * clampedAmount,
                firstColor.getOpacity() + (secondColor.getOpacity() - firstColor.getOpacity()) * clampedAmount
        );
    }

    private static double clampAlpha(double alpha) {
        return Math.clamp(alpha, 0.0, 1.0);
    }
}

package org.fxstudy.oraclefx.ui.internal.oracle;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.FillRule;
import org.fxstudy.oraclefx.ui.internal.AppPalette;

/**
 * Мелкие декоративные примитивы сцены Оракула.
 */
public final class OraclePrimitives {
    private OraclePrimitives() {
    }

    public static Color goldColor(double alpha) {
        return AppPalette.withAlpha(AppPalette.GOLD, alpha);
    }

    public static void drawFourPointStar(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color
    ) {
        graphics.setFill(color);
        graphics.beginPath();
        graphics.moveTo(centerX, centerY - radius);
        graphics.quadraticCurveTo(centerX + radius * 0.18, centerY - radius * 0.18, centerX + radius, centerY);
        graphics.quadraticCurveTo(centerX + radius * 0.18, centerY + radius * 0.18, centerX, centerY + radius);
        graphics.quadraticCurveTo(centerX - radius * 0.18, centerY + radius * 0.18, centerX - radius, centerY);
        graphics.quadraticCurveTo(centerX - radius * 0.18, centerY - radius * 0.18, centerX, centerY - radius);
        graphics.closePath();
        graphics.fill();
    }

    public static void drawCrescent(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color
    ) {
        graphics.save();
        graphics.setFillRule(FillRule.EVEN_ODD);
        graphics.beginPath();
        graphics.arc(centerX, centerY, radius, radius, 0, 360);
        graphics.closePath();
        graphics.arc(centerX + radius * 0.42, centerY - radius * 0.12, radius * 0.86, radius * 0.86, 0, 360);
        graphics.closePath();
        graphics.setFill(color);
        graphics.fill();
        graphics.setFillRule(FillRule.NON_ZERO);
        graphics.restore();
    }
}

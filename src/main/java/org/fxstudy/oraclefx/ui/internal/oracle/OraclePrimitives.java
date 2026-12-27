package org.fxstudy.oraclefx.ui.internal.oracle;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.engine.scene.ScenePalette;
import org.fxstudy.oraclefx.engine.scene.SceneShapes;

/**
 * Мелкие декоративные примитивы сцены Оракула, делегирующие общим
 * Canvas-примитивам {@link SceneShapes}.
 */
public final class OraclePrimitives {
    private OraclePrimitives() {
    }

    public static Color goldColor(double alpha) {
        return ScenePalette.goldColor(alpha);
    }

    public static void drawFourPointStar(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color
    ) {
        SceneShapes.drawFourPointStar(graphics, centerX, centerY, radius, color);
    }

    public static void drawCrescent(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color
    ) {
        SceneShapes.drawCrescent(graphics, centerX, centerY, radius, color);
    }
}

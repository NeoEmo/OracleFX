package org.fxstudy.oraclefx.ui.internal.interaction;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import org.fxstudy.oraclefx.ui.internal.AppPalette;

/**
 * Процедурная отрисовка кометы на Canvas в палитре темы: лёгкий хвост и
 * звёздная голова без растровых ассетов и без зависимости от DETAILED-слоёв.
 */
public final class OracleCometRenderer {
    private static final int TAIL_SEGMENTS = 20;
    private static final double TAIL_LENGTH_PIXELS = 190.0;
    private static final double HEAD_RADIUS_PIXELS = 5.5;
    private static final double REFERENCE_SCENE_SIZE_PIXELS = 800.0;
    private static final double MIN_SCENE_SCALE = 0.55;
    private static final double MAX_SCENE_SCALE = 1.5;
    private static final double GLOW_RADIUS_PIXELS = 44.0;
    private static final double MIN_VISIBLE_OPACITY = 0.001;

    private OracleCometRenderer() {
    }

    public static void draw(
            GraphicsContext graphics,
            double width,
            double height,
            double nowSeconds,
            OracleCometAnimation comet
    ) {
        if (!comet.isActive() || width <= 1.0 || height <= 1.0) {
            return;
        }
        double opacity = comet.opacity(nowSeconds);
        if (opacity <= MIN_VISIBLE_OPACITY) {
            return;
        }
        double progress = comet.progress(nowSeconds);
        double scale =
                Math.clamp(Math.min(width, height) / REFERENCE_SCENE_SIZE_PIXELS, MIN_SCENE_SCALE, MAX_SCENE_SCALE);
        double headX = comet.positionX(nowSeconds, width);
        double headY = comet.positionY(nowSeconds, height);
        double deltaX = (comet.endX() - comet.startX()) * width;
        double deltaY = (comet.endY() - comet.startY()) * height;
        double directionLength = Math.hypot(deltaX, deltaY);
        if (directionLength <= 1.0e-6) {
            return;
        }
        double unitX = deltaX / directionLength;
        double unitY = deltaY / directionLength;
        double tailLength = TAIL_LENGTH_PIXELS * scale * (1.0 - 0.25 * progress);

        graphics.save();
        // Мягкое свечение вокруг головы кометы.
        double glowRadius = GLOW_RADIUS_PIXELS * scale;
        graphics.setGlobalAlpha(opacity * 0.55);
        graphics.setFill(
                new RadialGradient(
                        0.0,
                        0.0,
                        headX,
                        headY,
                        glowRadius,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, AppPalette.withAlpha(AppPalette.PALE_CREAM, 0.55)),
                        new Stop(0.45, AppPalette.withAlpha(AppPalette.TEAL, 0.25)),
                        new Stop(1.0, AppPalette.withAlpha(AppPalette.TEAL, 0.0))
                )
        );
        graphics.fillOval(headX - glowRadius, headY - glowRadius, glowRadius * 2.0, glowRadius * 2.0);
        // Хвост из затухающих к началу сегментов.
        for (int segmentIndex = 0; segmentIndex < TAIL_SEGMENTS; segmentIndex++) {
            double tailProgress = segmentIndex / (double) TAIL_SEGMENTS;
            double segmentX = headX - unitX * tailLength * tailProgress;
            double segmentY = headY - unitY * tailLength * tailProgress;
            double segmentRadius = (HEAD_RADIUS_PIXELS * scale * 1.35) * (1.0 - tailProgress) + 0.5;
            double fade = (1.0 - tailProgress) * (1.0 - tailProgress);
            graphics.setGlobalAlpha(opacity * fade * 0.72);
            Color tailColor = segmentIndex % 3 == 0
                    ? AppPalette.PALE_CREAM
                    : (segmentIndex % 2 == 0 ? AppPalette.SOFT_GOLD : AppPalette.TEAL);
            graphics.setFill(tailColor);
            graphics.fillOval(
                    segmentX - segmentRadius,
                    segmentY - segmentRadius,
                    segmentRadius * 2.0,
                    segmentRadius * 2.0
            );
        }
        // Звёздная голова.
        double headRadius = HEAD_RADIUS_PIXELS * scale;
        graphics.setGlobalAlpha(opacity);
        graphics.setFill(AppPalette.PALE_CREAM);
        graphics.fillOval(headX - headRadius, headY - headRadius, headRadius * 2.0, headRadius * 2.0);
        graphics.setStroke(AppPalette.SOFT_GOLD);
        graphics.setLineWidth(1.4 * scale);
        double rayLength = headRadius * 3.2;
        graphics.strokeLine(headX - rayLength, headY, headX + rayLength, headY);
        graphics.strokeLine(headX, headY - rayLength, headX, headY + rayLength);
        graphics.setStroke(AppPalette.withAlpha(AppPalette.TEAL, 0.75));
        double diagonalRay = headRadius * 2.1;
        graphics.strokeLine(headX - diagonalRay, headY - diagonalRay, headX + diagonalRay, headY + diagonalRay);
        graphics.strokeLine(headX - diagonalRay, headY + diagonalRay, headX + diagonalRay, headY - diagonalRay);
        graphics.restore();
    }
}

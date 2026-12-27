package org.fxstudy.oraclefx.ui.internal.interaction;

import javafx.scene.canvas.GraphicsContext;
import org.fxstudy.oraclefx.ui.internal.AppPalette;
import org.fxstudy.oraclefx.ui.internal.oracle.OracleMetrics;

/**
 * Процедурная отрисовка ambient-паука детального Оракула на Canvas фоновых
 * событий: лёгкая фигура на паутинке в палитре темы без растровых ассетов и
 * без зависимости от DETAILED-рендереров фигуры.
 */
public final class OracleSpiderRenderer {
    private static final int LEG_PAIRS = 4;
    private static final double BODY_ABDOMEN_RADIUS_X = 10.5;
    private static final double BODY_ABDOMEN_RADIUS_Y = 12.5;
    private static final double THREAD_ALPHA = 0.24;
    private static final double LEG_ALPHA = 0.78;

    private OracleSpiderRenderer() {
    }

    public static void draw(
            GraphicsContext graphics,
            double width,
            double height,
            double elapsedSeconds,
            OracleSpiderLogic spider
    ) {
        if (!spider.isVisible() || width <= 1.0 || height <= 1.0) {
            return;
        }
        double opacity = spider.opacity();
        if (opacity <= 0.001) {
            return;
        }
        double sceneScale = OracleMetrics.scale(height);
        double translateX = OracleMetrics.translateX(width, height);
        double centerX = spider.x();
        double centerY = spider.y();
        boolean runningAway = spider.isRunningAway();
        double legPhase = elapsedSeconds * (runningAway ? 28.0 : 2.6);
        double legSwing = Math.sin(legPhase) * (runningAway ? 7.5 : 1.6);

        graphics.save();
        graphics.translate(translateX, 0.0);
        graphics.scale(sceneScale, sceneScale);
        graphics.setGlobalAlpha(opacity);

        if (!runningAway) {
            // Тонкая паутинка, на которой висит паук.
            graphics.setStroke(AppPalette.withAlpha(AppPalette.SOFT_GOLD, THREAD_ALPHA));
            graphics.setLineWidth(0.9);
            graphics.strokeLine(centerX, 0.0, centerX, centerY - BODY_ABDOMEN_RADIUS_Y);
        }
        // Восемь лап: четыре пары, с изломом и лёгким покачиванием.
        graphics.setStroke(AppPalette.withAlpha(AppPalette.SOFT_GOLD, LEG_ALPHA));
        graphics.setLineWidth(1.55);
        for (int pairIndex = 0; pairIndex < LEG_PAIRS; pairIndex++) {
            double pairOffset = pairIndex - 1.5;
            double baseY = centerY + pairOffset * 3.8;
            double reach = 20.0 - Math.abs(pairOffset) * 1.5;
            double lift = -7.0 + pairIndex * 3.6;
            for (int sideIndex = 0; sideIndex < 2; sideIndex++) {
                double direction = sideIndex == 0 ? -1.0 : 1.0;
                double swing = legSwing * (sideIndex == 0 ? 1.0 : -1.0) * (0.6 + pairIndex * 0.14);
                double kneeX = centerX + direction * (reach * 0.52);
                double kneeY = baseY + lift - Math.abs(swing) * 0.35;
                double tipX = centerX + direction * reach + swing * 0.3;
                double tipY = baseY + lift * 1.55 + swing;
                graphics.strokeLine(centerX + direction * 4.5, baseY, kneeX, kneeY);
                graphics.strokeLine(kneeX, kneeY, tipX, tipY);
            }
        }
        // Брюшко с золотой окантовкой.
        graphics.setFill(AppPalette.withAlpha(AppPalette.VIOLET, 0.88));
        graphics.fillOval(
                centerX - BODY_ABDOMEN_RADIUS_X,
                centerY - BODY_ABDOMEN_RADIUS_Y * 0.25,
                BODY_ABDOMEN_RADIUS_X * 2.0,
                BODY_ABDOMEN_RADIUS_Y * 2.0
        );
        graphics.setStroke(AppPalette.withAlpha(AppPalette.GOLD, 0.78));
        graphics.setLineWidth(1.25);
        graphics.strokeOval(
                centerX - BODY_ABDOMEN_RADIUS_X,
                centerY - BODY_ABDOMEN_RADIUS_Y * 0.25,
                BODY_ABDOMEN_RADIUS_X * 2.0,
                BODY_ABDOMEN_RADIUS_Y * 2.0
        );
        graphics.setFill(AppPalette.withAlpha(AppPalette.GOLD, 0.42));
        graphics.fillOval(centerX - 3.2, centerY + 3.0, 6.4, 6.4);
        // Головогрудь и глаза.
        double headCenterY = centerY - BODY_ABDOMEN_RADIUS_Y * 0.82;
        graphics.setFill(AppPalette.withAlpha(AppPalette.VIOLET, 0.95));
        graphics.fillOval(centerX - 6.8, headCenterY - 5.8, 13.6, 11.6);
        graphics.setStroke(AppPalette.withAlpha(AppPalette.GOLD, 0.85));
        graphics.setLineWidth(1.1);
        graphics.strokeOval(centerX - 6.8, headCenterY - 5.8, 13.6, 11.6);
        graphics.setFill(AppPalette.PALE_CREAM);
        graphics.fillOval(centerX - 4.1, headCenterY - 2.3, 2.5, 2.5);
        graphics.fillOval(centerX + 1.6, headCenterY - 2.3, 2.5, 2.5);
        graphics.setFill(AppPalette.TEAL);
        graphics.fillOval(centerX - 3.5, headCenterY - 1.7, 1.3, 1.3);
        graphics.fillOval(centerX + 2.2, headCenterY - 1.7, 1.3, 1.3);

        if (runningAway) {
            // Короткий штрих-тень движения при побеге.
            double progress = spider.runAwayProgress();
            graphics.setStroke(AppPalette.withAlpha(AppPalette.PALE_CREAM, 0.28 * (1.0 - progress)));
            graphics.setLineWidth(1.4);
            double trailX = centerX + (centerX < 380.0 ? 16.0 : -16.0);
            graphics.strokeLine(centerX, centerY + 2.0, trailX, centerY + 2.0);
        }
        graphics.restore();
    }
}

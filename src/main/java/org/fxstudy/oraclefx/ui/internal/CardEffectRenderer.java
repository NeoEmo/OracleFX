package org.fxstudy.oraclefx.ui.internal;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

/**
 * Эффекты карточной сцены: аура расклада, тени, свечение и искры раскрытия.
 */
public final class CardEffectRenderer {
    private static final double AURA_CENTER_STOP = 0.0;
    private static final double AURA_MIDDLE_STOP = 0.45;
    private static final double AURA_OUTER_STOP = 0.78;
    private static final double AURA_EDGE_STOP = 1.0;
    private static final double AURA_CENTER_ALPHA = 0.55;
    private static final double AURA_MIDDLE_ALPHA = 0.75;
    private static final double AURA_OUTER_ALPHA = 0.45;
    private static final double SHADOW_MAX_ALPHA = 0.42;
    private static final double SHADOW_CENTER_X_OFFSET_RATIO = 0.50;
    private static final double SHADOW_CENTER_Y_OFFSET_RATIO = 0.36;
    private static final double SHADOW_WIDTH_RATIO = 1.0;
    private static final double SHADOW_HEIGHT_RATIO = 0.24;
    private static final double GLOW_MIN_ALPHA = 0.01;
    private static final double GLOW_CENTER_STOP = 0.0;
    private static final double GLOW_MIDDLE_STOP = 0.42;
    private static final double GLOW_OUTER_STOP = 0.75;
    private static final double GLOW_EDGE_STOP = 1.0;
    private static final double GLOW_CENTER_ALPHA = 0.32;
    private static final double GLOW_MIDDLE_ALPHA = 0.16;
    private static final double GLOW_OUTER_ALPHA = 0.05;
    private static final double GLOW_RADIUS_RATIO = 0.86;
    private static final double GLOW_VERTICAL_RADIUS_RATIO = 0.95;
    private static final double GLOW_FILL_HEIGHT_RATIO = 1.9;
    private static final int SPARKLE_COUNT = 7;
    private static final double SPARKLE_ANGLE_STEP_DEGREES = 51.4;
    private static final double SPARKLE_CARD_ORDER_ANGLE_STEP_DEGREES = 37.0;
    private static final int SPARKLE_VARIANT_STRIDE = 7;
    private static final double SPARKLE_INNER_DISTANCE_RATIO = 0.58;
    private static final double SPARKLE_DISTANCE_VARIATION_RATIO = 0.18;
    private static final int SPARKLE_DISTANCE_VARIANTS = 3;
    private static final double SPARKLE_DISTANCE_START = 0.72;
    private static final double SPARKLE_DISTANCE_GROWTH = 0.28;
    private static final double SPARKLE_HORIZONTAL_SQUEEZE = 0.82;
    private static final double SPARKLE_BASE_RADIUS = 2.0;
    private static final double SPARKLE_RADIUS_STEP = 1.3;
    private static final double SPARKLE_RADIUS_BASE_SCALE = 0.6;
    private static final double SPARKLE_RADIUS_FADE_SCALE = 0.6;
    private static final double SPARKLE_MIN_FADE = 0.02;
    private static final double SPARKLE_FILL_ALPHA = 0.85;
    private static final double SPARKLE_RAY_ALPHA = 0.75;
    private static final double SPARKLE_RAY_LINE_WIDTH = 1.2;
    private static final double SPARKLE_RAY_LENGTH_SCALE = 3.0;
    private static final Color SPARKLE_RAY_COLOR = Color.web("#fff3d6");
    private static final Color AURA_CYAN_COLOR = AppPalette.TEAL;
    private static final Color AURA_VIOLET_COLOR = Color.rgb(110, 80, 210);
    private static final Color AURA_DEEP_COLOR = Color.rgb(44, 24, 96);
    private static final Color AURA_EDGE_COLOR = Color.rgb(10, 6, 24);
    private static final Color SHADOW_COLOR = Color.rgb(3, 1, 10);

    private CardEffectRenderer() {
    }

    public static void drawAura(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            double strength,
            double alphaMax
    ) {
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        centerX,
                        centerY,
                        radius,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(AURA_CENTER_STOP, alpha(AURA_CYAN_COLOR, alphaMax * AURA_CENTER_ALPHA * strength)),
                        new Stop(AURA_MIDDLE_STOP, alpha(AURA_VIOLET_COLOR, alphaMax * AURA_MIDDLE_ALPHA * strength)),
                        new Stop(AURA_OUTER_STOP, alpha(AURA_DEEP_COLOR, alphaMax * AURA_OUTER_ALPHA * strength)),
                        new Stop(AURA_EDGE_STOP, alpha(AURA_EDGE_COLOR, 0.0))
                )
        );
        double verticalScale = CardSceneLayout.AURA_VERTICAL_SCALE;
        graphics.fillOval(centerX - radius, centerY - radius * verticalScale, radius * 2, radius * 2 * verticalScale);
    }

    public static void drawCardShadow(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double width,
            double height,
            double alphaValue
    ) {
        graphics.setFill(alpha(SHADOW_COLOR, SHADOW_MAX_ALPHA * alphaValue));
        graphics.fillOval(
                centerX - width * SHADOW_CENTER_X_OFFSET_RATIO,
                centerY + height * SHADOW_CENTER_Y_OFFSET_RATIO,
                width * SHADOW_WIDTH_RATIO,
                height * SHADOW_HEIGHT_RATIO
        );
    }

    public static void drawCardGlow(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double width,
            double height,
            Color accent,
            double glowAlpha
    ) {
        if (glowAlpha <= GLOW_MIN_ALPHA) {
            return;
        }
        double radius = Math.max(width, height) * GLOW_RADIUS_RATIO;
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        centerX,
                        centerY,
                        radius,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(GLOW_CENTER_STOP, alpha(accent, GLOW_CENTER_ALPHA * glowAlpha)),
                        new Stop(GLOW_MIDDLE_STOP, alpha(accent, GLOW_MIDDLE_ALPHA * glowAlpha)),
                        new Stop(GLOW_OUTER_STOP, alpha(accent, GLOW_OUTER_ALPHA * glowAlpha)),
                        new Stop(GLOW_EDGE_STOP, alpha(accent, 0.0))
                )
        );
        graphics.fillOval(
                centerX - radius,
                centerY - radius * GLOW_VERTICAL_RADIUS_RATIO,
                radius * 2,
                radius * GLOW_FILL_HEIGHT_RATIO
        );
    }

    public static void drawSparkles(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double width,
            double height,
            Color accent,
            double progress,
            int cardOrder
    ) {
        double sparkleFade = Math.sin(Math.PI * SceneMath.clamp01(progress));
        if (sparkleFade <= SPARKLE_MIN_FADE) {
            return;
        }
        for (int sparkleIndex = 0; sparkleIndex < SPARKLE_COUNT; sparkleIndex++) {
            double angle = (sparkleIndex * SPARKLE_ANGLE_STEP_DEGREES
                    + cardOrder * SPARKLE_CARD_ORDER_ANGLE_STEP_DEGREES) * Math.PI / 180.0;
            int distanceVariant = (sparkleIndex * SPARKLE_VARIANT_STRIDE + cardOrder) % SPARKLE_DISTANCE_VARIANTS;
            double distance = (SPARKLE_INNER_DISTANCE_RATIO + SPARKLE_DISTANCE_VARIATION_RATIO * distanceVariant) * Math.max(
                    width,
                    height
            ) * (SPARKLE_DISTANCE_START + SPARKLE_DISTANCE_GROWTH * progress);
            double sparkX = centerX + Math.cos(angle) * distance * SPARKLE_HORIZONTAL_SQUEEZE;
            double sparkY = centerY + Math.sin(angle) * distance;
            double sparkRadius = (SPARKLE_BASE_RADIUS
                    + (sparkleIndex % SPARKLE_DISTANCE_VARIANTS) * SPARKLE_RADIUS_STEP) * (SPARKLE_RADIUS_BASE_SCALE
                    + SPARKLE_RADIUS_FADE_SCALE * sparkleFade);
            graphics.setFill(alpha(accent, SPARKLE_FILL_ALPHA * sparkleFade));
            graphics.fillOval(sparkX - sparkRadius, sparkY - sparkRadius, sparkRadius * 2, sparkRadius * 2);
            if (sparkleIndex % 2 == 0) {
                graphics.setStroke(alpha(SPARKLE_RAY_COLOR, SPARKLE_RAY_ALPHA * sparkleFade));
                graphics.setLineWidth(SPARKLE_RAY_LINE_WIDTH);
                double rayLength = sparkRadius * SPARKLE_RAY_LENGTH_SCALE;
                graphics.strokeLine(sparkX - rayLength, sparkY, sparkX + rayLength, sparkY);
                graphics.strokeLine(sparkX, sparkY - rayLength, sparkX, sparkY + rayLength);
            }
        }
    }

    private static Color alpha(Color color, double alphaValue) {
        return AppPalette.withAlpha(color, alphaValue);
    }
}

package org.fxstudy.oraclefx.ui.internal.oracle;

import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import org.fxstudy.oraclefx.ui.internal.AppPalette;

/**
 * Дополнительные статичные слои детального варианта Оракула: астролябия за
 * фигурой, висячие звёздные фонарики, ковёр под столом и статичная звёздная
 * пыль (зависит от тумблера частиц). Слой рисуется только на Canvas и
 * кешируется вместе с фоном сцены.
 */
public final class OracleDetailedBackdropRenderer {
    private static final int DUST_SPECK_COUNT = 46;
    private static final int DUST_SEED = 2026;

    private OracleDetailedBackdropRenderer() {
    }

    public static void render(GraphicsContext graphics, double width, double height, boolean particlesEnabled) {
        double sceneScale = OracleMetrics.scale(height);
        double translateX = OracleMetrics.translateX(width, height);
        graphics.save();
        graphics.translate(translateX, 0.0);
        graphics.scale(sceneScale, sceneScale);
        drawAura(graphics);
        drawAstrolabe(graphics);
        drawHangingLanterns(graphics);
        drawFloorCarpet(graphics);
        drawGarland(graphics);
        if (particlesEnabled) {
            drawStaticDust(graphics);
        }
        graphics.restore();
    }

    private static void drawAura(GraphicsContext graphics) {
        graphics.save();
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        380,
                        360,
                        420,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(155, 123, 255, 0.20)),
                        new Stop(0.45, Color.rgb(89, 224, 210, 0.10)),
                        new Stop(1, Color.rgb(20, 10, 50, 0.0))
                )
        );
        graphics.fillOval(-40, -40, 840, 840);
        graphics.restore();
    }

    private static void drawAstrolabe(GraphicsContext graphics) {
        graphics.save();
        double centerX = 380;
        double centerY = 360;
        double outerRadius = 246;
        double innerRadius = 224;
        graphics.setStroke(OraclePrimitives.goldColor(0.24));
        graphics.setLineWidth(1.6);
        graphics.strokeOval(centerX - outerRadius, centerY - outerRadius, outerRadius * 2, outerRadius * 2);
        graphics.setStroke(OraclePrimitives.goldColor(0.16));
        graphics.setLineWidth(1.1);
        graphics.strokeOval(centerX - innerRadius, centerY - innerRadius, innerRadius * 2, innerRadius * 2);
        // Деления и звёзды по кольцу
        for (int tickIndex = 0; tickIndex < 24; tickIndex++) {
            double angle = tickIndex * Math.PI * 2 / 24;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            double tickStart = outerRadius - (tickIndex % 2 == 0 ? 12 : 7);
            graphics.setStroke(OraclePrimitives.goldColor(tickIndex % 2 == 0 ? 0.28 : 0.16));
            graphics.setLineWidth(tickIndex % 2 == 0 ? 1.4 : 1.0);
            graphics.strokeLine(
                    centerX + cos * tickStart,
                    centerY + sin * tickStart,
                    centerX + cos * outerRadius,
                    centerY + sin * outerRadius
            );
            if (tickIndex % 3 == 0) {
                OraclePrimitives.drawFourPointStar(
                        graphics,
                        centerX + cos * (outerRadius + 14),
                        centerY + sin * (outerRadius + 14),
                        tickIndex % 6 == 0 ? 6.0 : 4.0,
                        OraclePrimitives.goldColor(0.30)
                );
            }
        }
        // Внутренние дуги-созвездия
        graphics.setStroke(Color.rgb(155, 220, 255, 0.12));
        graphics.setLineWidth(1.2);
        for (int arcIndex = 0; arcIndex < 4; arcIndex++) {
            double radius = 120.0 + arcIndex * 26.0;
            graphics.beginPath();
            graphics.arc(centerX, centerY, radius, radius, 0, 360);
            graphics.stroke();
        }
        graphics.restore();
    }

    private static void drawHangingLanterns(GraphicsContext graphics) {
        double[] lanternX = {132, 176, 584, 628};
        double[] lanternDrop = {92, 150, 138, 84};
        for (int lanternIndex = 0; lanternIndex < lanternX.length; lanternIndex++) {
            double x = lanternX[lanternIndex];
            double y = lanternDrop[lanternIndex];
            graphics.setStroke(OraclePrimitives.goldColor(0.26));
            graphics.setLineWidth(1.2);
            graphics.strokeLine(x, 20, x, y - 12);
            graphics.setFill(
                    new RadialGradient(
                            0,
                            0,
                            x,
                            y,
                            34,
                            false,
                            CycleMethod.NO_CYCLE,
                            new Stop(0, Color.rgb(255, 220, 140, 0.30)),
                            new Stop(1, Color.rgb(255, 200, 100, 0.0))
                    )
            );
            graphics.fillOval(x - 34, y - 34, 68, 68);
            OraclePrimitives.drawFourPointStar(graphics, x, y, 10, OraclePrimitives.goldColor(0.55));
            graphics.setStroke(OraclePrimitives.goldColor(0.45));
            graphics.setLineWidth(1.4);
            graphics.strokeOval(x - 6, y - 6, 12, 12);
            OraclePrimitives.drawCrescent(graphics, x, y + 17, 5.0, OraclePrimitives.goldColor(0.36));
        }
    }

    private static void drawFloorCarpet(GraphicsContext graphics) {
        graphics.save();
        graphics.setFill(
                new LinearGradient(
                        0,
                        806,
                        0,
                        900,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#2b1256")),
                        new Stop(1, Color.web("#130827"))
                )
        );
        graphics.fillOval(52, 808, 656, 128);
        graphics.setStroke(OraclePrimitives.goldColor(0.24));
        graphics.setLineWidth(2.0);
        graphics.strokeOval(52, 808, 656, 128);
        graphics.setStroke(OraclePrimitives.goldColor(0.14));
        graphics.setLineWidth(1.2);
        graphics.strokeOval(76, 820, 608, 100);
        // Узоры ковра по краям
        for (int motifIndex = 0; motifIndex < 12; motifIndex++) {
            double angle = Math.PI + motifIndex * Math.PI / 11;
            double motifX = 380 + Math.cos(angle) * 316;
            double motifY = 872 + Math.sin(angle) * 58;
            OraclePrimitives.drawFourPointStar(graphics, motifX, motifY, 4.0, OraclePrimitives.goldColor(0.22));
        }
        graphics.restore();
    }

    private static void drawGarland(GraphicsContext graphics) {
        graphics.save();
        graphics.setStroke(OraclePrimitives.goldColor(0.18));
        graphics.setLineWidth(1.4);
        graphics.beginPath();
        graphics.moveTo(50, 64);
        graphics.quadraticCurveTo(380, 128, 710, 64);
        graphics.stroke();
        for (int beadIndex = 1; beadIndex < 9; beadIndex++) {
            double progress = beadIndex / 9.0;
            double inverse = 1.0 - progress;
            double beadX = inverse * inverse * 50 + 2 * inverse * progress * 380 + progress * progress * 710;
            double beadY = inverse * inverse * 64 + 2 * inverse * progress * 128 + progress * progress * 64;
            graphics.setFill(OraclePrimitives.goldColor(0.28));
            graphics.fillOval(beadX - 3.2, beadY - 3.2, 6.4, 6.4);
            if (beadIndex % 2 == 0) {
                OraclePrimitives.drawCrescent(graphics, beadX, beadY + 14, 5.0, OraclePrimitives.goldColor(0.22));
            }
        }
        graphics.restore();
    }

    private static void drawStaticDust(GraphicsContext graphics) {
        graphics.save();
        Random dustRandom = new Random(DUST_SEED);
        for (int speckIndex = 0; speckIndex < DUST_SPECK_COUNT; speckIndex++) {
            double x = 60 + dustRandom.nextDouble() * 640;
            double y = 90 + dustRandom.nextDouble() * 760;
            double radius = 0.9 + dustRandom.nextDouble() * 1.7;
            double alpha = 0.16 + dustRandom.nextDouble() * 0.30;
            Color color = switch (dustRandom.nextInt(3)) {
                case 0 -> AppPalette.withAlpha(Color.web("#ffe6a6"), alpha);
                case 1 -> AppPalette.withAlpha(Color.web("#9ff7ee"), alpha);
                default -> AppPalette.withAlpha(Color.web("#cdb4ff"), alpha);
            };
            graphics.setFill(color);
            graphics.fillOval(x - radius, y - radius, radius * 2, radius * 2);
            if (dustRandom.nextInt(7) == 0) {
                OraclePrimitives.drawFourPointStar(graphics, x, y, 4.0, color);
            }
        }
        graphics.restore();
    }
}

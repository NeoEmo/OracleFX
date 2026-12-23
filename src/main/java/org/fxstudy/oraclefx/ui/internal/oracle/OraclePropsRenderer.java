package org.fxstudy.oraclefx.ui.internal.oracle;

import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.ui.internal.AppPalette;

/**
 * Отрисовка реквизита Оракула: стол, хрустальный шар, свечи, искры.
 */
public final class OraclePropsRenderer {
    private OraclePropsRenderer() {
    }

    public static void drawTable(GraphicsContext graphics) {
        graphics.save();
        // Скатерть
        graphics.setFill(OraclePalette.CLOTH);
        graphics.beginPath();
        graphics.moveTo(140, 700);
        graphics.bezierCurveTo(140, 726, 620, 726, 620, 700);
        graphics.lineTo(620, 818);
        graphics.bezierCurveTo(592, 842, 560, 818, 530, 832);
        graphics.bezierCurveTo(495, 848, 470, 822, 434, 834);
        graphics.bezierCurveTo(400, 848, 360, 848, 326, 834);
        graphics.bezierCurveTo(290, 822, 265, 848, 230, 832);
        graphics.bezierCurveTo(200, 820, 168, 844, 140, 818);
        graphics.closePath();
        graphics.fill();
        // Складки скатерти
        graphics.setStroke(Color.rgb(8, 3, 22, 0.30));
        graphics.setLineWidth(3);
        graphics.beginPath();
        graphics.moveTo(236, 724);
        graphics.bezierCurveTo(228, 760, 224, 790, 220, 812);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(524, 724);
        graphics.bezierCurveTo(532, 760, 536, 790, 540, 812);
        graphics.stroke();
        graphics.setStroke(Color.rgb(200, 150, 255, 0.10));
        graphics.beginPath();
        graphics.moveTo(304, 724);
        graphics.bezierCurveTo(300, 765, 300, 800, 302, 830);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(456, 724);
        graphics.bezierCurveTo(460, 765, 460, 800, 458, 830);
        graphics.stroke();
        // Золотая вышивка на скатерти
        OraclePrimitives.drawCrescent(graphics, 380, 776, 16, OraclePrimitives.goldColor(0.55));
        OraclePrimitives.drawFourPointStar(graphics, 346, 760, 5, OraclePrimitives.goldColor(0.45));
        OraclePrimitives.drawFourPointStar(graphics, 414, 760, 5, OraclePrimitives.goldColor(0.45));
        OraclePrimitives.drawFourPointStar(graphics, 360, 794, 3.5, OraclePrimitives.goldColor(0.35));
        OraclePrimitives.drawFourPointStar(graphics, 400, 794, 3.5, OraclePrimitives.goldColor(0.35));
        // Золотая кайма по нижнему краю скатерти
        graphics.setStroke(OraclePrimitives.goldColor(0.55));
        graphics.setLineWidth(2.0);
        graphics.beginPath();
        graphics.moveTo(140, 818);
        graphics.bezierCurveTo(168, 844, 200, 820, 230, 832);
        graphics.bezierCurveTo(265, 848, 290, 822, 326, 834);
        graphics.bezierCurveTo(360, 848, 400, 848, 434, 834);
        graphics.bezierCurveTo(470, 822, 495, 848, 530, 832);
        graphics.bezierCurveTo(560, 818, 592, 842, 620, 818);
        graphics.stroke();

        OracleBackdropRenderer.drawTassel(graphics, 230, 836, 24, 0.7);
        OracleBackdropRenderer.drawTassel(graphics, 380, 845, 26, 0.75);
        OracleBackdropRenderer.drawTassel(graphics, 530, 836, 24, 0.7);
        // Столешница
        graphics.setFill(OraclePalette.TABLE_TOP);
        graphics.fillOval(140, 674, 480, 52);
        graphics.setStroke(OraclePrimitives.goldColor(0.7));
        graphics.setLineWidth(2.4);
        graphics.strokeOval(140, 674, 480, 52);
        graphics.setStroke(OraclePrimitives.goldColor(0.25));
        graphics.setLineWidth(1.2);
        graphics.strokeOval(152, 680, 456, 40);
        graphics.restore();
    }

    public static void drawCrystalBall(
            GraphicsContext graphics,
            double elapsedSeconds,
            double visionGlow,
            double visionElapsedSeconds
    ) {
        double centerX = 380, centerY = 618, radius = 58;
        double pulse = 0.5 + 0.5 * Math.sin(elapsedSeconds * 2.2);

        graphics.save();
        // Свечение вокруг шара
        graphics.setGlobalAlpha(Math.min(1.0, 0.42 + 0.18 * pulse + 0.55 * visionGlow));
        graphics.setFill(OraclePalette.BALL_GLOW);
        graphics.fillOval(centerX - 150, centerY - 150, 300, 300);
        graphics.setGlobalAlpha(1.0);
        // Подставка
        graphics.setFill(OraclePalette.STAND_TOP);
        graphics.fillOval(332, 680, 96, 14);
        graphics.setStroke(OraclePrimitives.goldColor(0.75));
        graphics.setLineWidth(1.8);
        graphics.strokeOval(332, 680, 96, 14);
        graphics.setFill(Color.web("#d9b45c"));
        graphics.fillOval(352, 672, 56, 12);
        graphics.setFill(Color.web("#f0d488"));
        graphics.fillOval(362, 667, 36, 8);
        // Стекло шара под клипом
        graphics.save();
        graphics.beginPath();
        graphics.arc(centerX, centerY, radius, radius, 0, 360);
        graphics.closePath();
        graphics.clip();

        graphics.setFill(OraclePalette.BALL_FILL);
        graphics.fillRect(centerX - radius, centerY - radius, 2 * radius, 2 * radius);
        // Туманности внутри
        graphics.save();
        graphics.setGlobalAlpha(0.32 + 0.10 * pulse + 0.25 * visionGlow);
        graphics.setFill(Color.web("#7b6cff"));
        double nebulaX = centerX + Math.sin(elapsedSeconds * 0.8) * 10;
        double nebulaY = centerY + Math.cos(elapsedSeconds * 0.6) * 6;
        graphics.fillOval(nebulaX - 32, nebulaY - 18, 64, 36);
        graphics.setFill(Color.web("#8ff7ec"));
        graphics.fillOval(
                centerX - 34 + Math.cos(elapsedSeconds * 0.7 + 1) * 12,
                centerY - 8 + Math.sin(elapsedSeconds * 0.9) * 8,
                44,
                28
        );
        graphics.restore();
        // Закрученные вихри
        graphics.save();
        graphics.setGlobalAlpha(0.42 + 0.12 * pulse + 0.3 * visionGlow);
        graphics.setStroke(Color.web("#b9fff5"));
        graphics.setLineWidth(4.0);
        graphics.beginPath();
        graphics.arc(centerX - 4, centerY + 2, 34, 21, (elapsedSeconds * 70) % 360, 135);
        graphics.stroke();
        graphics.setStroke(Color.web("#ffe39a"));
        graphics.setLineWidth(3.0);
        graphics.beginPath();
        graphics.arc(centerX + 7, centerY - 8, 26, 15, (-elapsedSeconds * 52 + 40) % 360, 110);
        graphics.stroke();
        graphics.setStroke(Color.web("#c9a8ff"));
        graphics.setLineWidth(3.0);
        graphics.beginPath();
        graphics.arc(centerX - 2, centerY + 16, 40, 13, (elapsedSeconds * 38 + 200) % 360, 95);
        graphics.stroke();
        graphics.restore();
        // Искры, вращающиеся внутри
        for (int sparkIndex = 0; sparkIndex < 6; sparkIndex++) {
            double angle = elapsedSeconds * 0.9 + sparkIndex * Math.PI / 3.0;
            double sparkRadius = 18.0 + (sparkIndex % 3) * 12.0;
            double sparkX = centerX + Math.cos(angle) * sparkRadius;
            double sparkY = centerY + Math.sin(angle) * sparkRadius * 0.75;
            double sparkAlpha = 0.35 + 0.35 * Math.sin(elapsedSeconds * 3.0 + sparkIndex);
            graphics.setGlobalAlpha(sparkAlpha * (0.7 + 0.3 * pulse));
            graphics.setFill(sparkIndex % 2 == 0 ? Color.web("#d6fff9") : AppPalette.SOFT_GOLD);
            graphics.fillOval(sparkX - 1.8, sparkY - 1.8, 3.6, 3.6);
        }
        graphics.setGlobalAlpha(1.0);
        // Вспышка видения внутри шара
        if (visionGlow > 0.01) {
            graphics.setGlobalAlpha(Math.min(0.8, visionGlow * 0.85));
            graphics.setFill(Color.web("#d9fffa"));
            graphics.fillRect(centerX - radius, centerY - radius, 2 * radius, 2 * radius);
        }
        graphics.restore();
        // Ободок стекла
        graphics.setStroke(Color.rgb(190, 250, 240, 0.55));
        graphics.setLineWidth(2.0);
        graphics.strokeOval(centerX - radius, centerY - radius, 2 * radius, 2 * radius);
        // Блики
        graphics.save();
        graphics.translate(361, 597);
        graphics.rotate(-28);
        graphics.setGlobalAlpha(0.50 + 0.10 * Math.sin(elapsedSeconds * 2.0));
        graphics.setFill(Color.WHITE);
        graphics.fillOval(-17, -7, 34, 14);
        graphics.restore();
        graphics.setFill(Color.rgb(255, 255, 255, 0.45));
        graphics.fillOval(347, 606, 6, 6);
        // Кольца видения, расходящиеся от шара
        for (int ringIndex = 0; ringIndex < 3; ringIndex++) {
            double delta = visionElapsedSeconds - ringIndex * 0.16;
            if (delta >= 0 && delta <= 0.95) {
                double progress = delta / 0.95;
                double sparkRadius = radius + 6 + progress * 118;
                graphics.save();
                graphics.setGlobalAlpha(Math.pow(1 - progress, 2) * 0.8);
                graphics.setStroke(ringIndex == 1 ? OraclePrimitives.goldColor(0.9) : Color.web("#8ff7ec"));
                graphics.setLineWidth(3.2 - 2.0 * progress);
                graphics.strokeOval(
                        centerX - sparkRadius,
                        centerY - sparkRadius * 0.94,
                        sparkRadius * 2,
                        sparkRadius * 1.88
                );
                graphics.restore();
            }
        }
        // Лучи при вспышке
        if (visionElapsedSeconds >= 0 && visionElapsedSeconds < 0.75) {
            double progress = visionElapsedSeconds / 0.75;
            double flashStrength = Math.pow(1 - progress, 1.6) * visionGlow + Math.pow(1 - progress, 2) * 0.5;
            if (flashStrength > 0.01) {
                graphics.save();
                graphics.setGlobalAlpha(Math.min(0.85, flashStrength));
                graphics.setStroke(Color.web("#fff2c4"));
                graphics.setLineWidth(2.2);
                for (int rayIndex = 0; rayIndex < 18; rayIndex++) {
                    double angle = rayIndex * Math.PI * 2 / 18 + visionElapsedSeconds * 1.2;
                    double innerRadius = radius + 10 + progress * 22;
                    double outerRadius = innerRadius + 14 + progress * 26 * (rayIndex % 2 == 0 ? 1 : 0.55);
                    graphics.strokeLine(
                            centerX + Math.cos(angle) * innerRadius,
                            centerY + Math.sin(angle) * innerRadius,
                            centerX + Math.cos(angle) * outerRadius,
                            centerY + Math.sin(angle) * outerRadius
                    );
                }
                graphics.restore();
            }
        }
        graphics.restore();
    }

    public static void drawCandles(GraphicsContext graphics, double elapsedSeconds) {
        drawCandle(graphics, 188, 692, 62, 22, elapsedSeconds, 0.4);
        drawCandle(graphics, 230, 686, 38, 17, elapsedSeconds, 2.1);
        drawCandle(graphics, 572, 692, 62, 22, elapsedSeconds, 4.0);
        drawCandle(graphics, 530, 686, 38, 17, elapsedSeconds, 5.7);
    }

    public static void drawCandle(
            GraphicsContext graphics,
            double centerX,
            double baseY,
            double height,
            double width,
            double elapsedSeconds,
            double phaseSeed
    ) {
        double flicker = 0.84
                + 0.14 * Math.sin(elapsedSeconds * 11.0 + phaseSeed)
                + 0.08 * Math.sin(elapsedSeconds * 23.7 + phaseSeed * 1.7);
        double sway =
                Math.sin(elapsedSeconds * 3.4 + phaseSeed * 0.8) * 2.2
                + Math.sin(elapsedSeconds * 5.1 + phaseSeed) * 0.9;
        double candleTop = baseY - height;

        graphics.save();
        // Тень и блюдце
        graphics.setFill(Color.rgb(8, 3, 20, 0.35));
        graphics.fillOval(centerX - width * 1.15 + 2, baseY - 1, width * 2.3, 10);
        graphics.setFill(OraclePalette.GOLD_SAUCER);
        graphics.fillOval(centerX - width * 1.15, baseY - 5, width * 2.3, 10);
        graphics.setStroke(OraclePrimitives.goldColor(0.7));
        graphics.setLineWidth(1.3);
        graphics.strokeOval(centerX - width * 1.15, baseY - 5, width * 2.3, 10);
        // Тело свечи
        graphics.setFill(OraclePalette.CANDLE);
        graphics.fillRoundRect(centerX - width / 2, candleTop, width, height, 7, 7);
        graphics.setFill(Color.rgb(80, 50, 20, 0.22));
        graphics.fillRoundRect(centerX + width * 0.18, candleTop + 2, width * 0.32, height - 4, 5, 5);
        // Потёки воска
        graphics.setFill(Color.web("#f8ecd4"));
        graphics.fillOval(centerX - width / 2 - 1, candleTop - 3, width * 0.5, 12);
        graphics.fillOval(centerX + width * 0.02, candleTop, width * 0.44, 8);
        graphics.setFill(Color.web("#fff7e6"));
        graphics.fillOval(centerX - width / 2 + 1, candleTop - 2, width * 0.2, 7);
        // Фитиль
        graphics.setStroke(Color.web("#3b2512"));
        graphics.setLineWidth(1.8);
        graphics.beginPath();
        graphics.moveTo(centerX, candleTop - 1);
        graphics.lineTo(centerX + sway * 0.15, candleTop - 7);
        graphics.stroke();
        // Пламя и его свечение
        double flameX = centerX + sway;
        double flameTop = candleTop - 8 - 21 * flicker;
        double flameHeight = 29 * flicker;

        graphics.save();
        graphics.translate(flameX, flameTop + flameHeight * 0.55);
        graphics.setGlobalAlpha(Math.min(0.6, 0.26 * flicker + 0.2));
        graphics.setFill(OraclePalette.FLAME_GLOW);
        graphics.fillOval(-50, -50, 100, 100);
        graphics.restore();

        graphics.save();
        graphics.translate(flameX, flameTop);
        graphics.beginPath();
        graphics.moveTo(0, 0);
        graphics.bezierCurveTo(8, flameHeight * 0.35, 7, flameHeight * 0.82, 0, flameHeight);
        graphics.bezierCurveTo(-7, flameHeight * 0.82, -8, flameHeight * 0.35, 0, 0);
        graphics.closePath();
        graphics.setFill(OraclePalette.FLAME);
        graphics.fill();
        graphics.setFill(Color.rgb(255, 253, 232, 0.88));
        graphics.fillOval(-2.8, flameHeight * 0.46, 5.6, flameHeight * 0.42);
        graphics.restore();

        graphics.restore();
    }

    public static void drawMotes(GraphicsContext graphics, double elapsedSeconds, List<Mote> motes) {
        graphics.save();
        for (Mote mote : motes) {
            double moteY = 870 - ((mote.phase + elapsedSeconds * mote.speed) % 720);
            double moteX = mote.horizontalPosition + Math.sin(elapsedSeconds * 0.5 + mote.phase * 0.05) * 22;
            double moteAlpha = 0.22 + 0.36 * (0.5 + 0.5 * Math.sin(elapsedSeconds * 1.1 + mote.phase));
            graphics.setGlobalAlpha(moteAlpha);
            graphics.setFill(mote.isWarm ? Color.web("#ffd98a") : Color.web("#8ff7ec"));
            graphics.fillOval(moteX - mote.size / 2, moteY - mote.size / 2, mote.size, mote.size);
        }
        graphics.restore();
    }
}

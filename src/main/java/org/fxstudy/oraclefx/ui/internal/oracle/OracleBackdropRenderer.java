package org.fxstudy.oraclefx.ui.internal.oracle;

import java.util.List;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;

/**
 * Отрисовка фона сцены Оракула: шатёр, шторы, звёзды и виньетка.
 */
public final class OracleBackdropRenderer {
    private static final double MIN_FOOTER_HEIGHT = 88.0;
    private static final double MAX_FOOTER_HEIGHT = 130.0;
    private static final double FOOTER_EXTRA_HEIGHT = 28.0;

    private OracleBackdropRenderer() {
    }

    public static void renderStatic(GraphicsContext graphics, double width, double height) {
        graphics.setFill(OraclePalette.BACKGROUND);
        graphics.fillRect(0, 0, width, height);

        double sceneScale = OracleMetrics.scale(height);
        double translateX = OracleMetrics.translateX(width, height);
        // Ореол за Оракулом
        graphics.save();
        graphics.translate(translateX, 0);
        graphics.scale(sceneScale, sceneScale);
        graphics.setGlobalAlpha(0.85);
        graphics.setFill(OraclePalette.HALO);
        graphics.fillOval(20, -30, 720, 720);
        graphics.restore();
        // Шатёр во всю ширину окна
        graphics.save();
        graphics.scale(sceneScale, sceneScale);
        drawCurtains(graphics, width / sceneScale);
        graphics.restore();
        // Виньетка по краям окна
        graphics.setGlobalAlpha(1.0);
        graphics.setFill(OraclePalette.VIGNETTE);
        graphics.fillRect(0, 0, width, height);
        // Затемнённая «сцена» под нижней панелью кнопок
        double footerHeight =
                Math.min(
                        MAX_FOOTER_HEIGHT,
                        Math.max(MIN_FOOTER_HEIGHT, OracleMetrics.FOOTER_HEIGHT + FOOTER_EXTRA_HEIGHT)
        );
        graphics.setFill(
                new LinearGradient(
                        0,
                        height - footerHeight,
                        0,
                        height,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.rgb(7, 4, 16, 0.0)),
                        new Stop(0.55, Color.rgb(7, 4, 16, 0.62)),
                        new Stop(1.0, Color.rgb(7, 4, 16, 0.96))
                )
        );
        graphics.fillRect(0, height - footerHeight, width, footerHeight);
    }

    public static void renderStars(
            GraphicsContext graphics,
            double width,
            double height,
            List<Star> stars,
            double elapsedSeconds
    ) {
        graphics.clearRect(0, 0, width, height);
        graphics.setLineCap(StrokeLineCap.ROUND);
        graphics.setGlobalAlpha(1.0);

        double radiusScale = Math.max(0.75, Math.min(1.7, height / 900.0));
        for (Star star : stars) {
            double twinkle = 0.45 + 0.55 * (0.5 + 0.5 * Math.sin(elapsedSeconds * star.speed + star.phase));
            Color color = switch (star.tintIndex) {
                case 0 -> Color.web("#fff1c9");
                case 1 -> Color.web("#b8f4ff");
                default -> Color.web("#e9d5ff");
            };
            double centerX = star.normalizedX * width;
            double centerY = star.normalizedY * height;
            double radius = star.baseRadius * radiusScale;
            graphics.setGlobalAlpha(twinkle * 0.8);
            graphics.setFill(color);
            graphics.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
            if (star.hasSparkle) {
                graphics.setGlobalAlpha(twinkle * 0.5);
                graphics.setStroke(color);
                graphics.setLineWidth(0.9 * radiusScale);
                graphics.strokeLine(centerX - radius * 2.8, centerY, centerX + radius * 2.8, centerY);
                graphics.strokeLine(centerX, centerY - radius * 2.8, centerX, centerY + radius * 2.8);
            }
        }
        graphics.setGlobalAlpha(1.0);
    }

    public static void drawCurtains(GraphicsContext graphics, double logicalWidth) {
        double rightEdge = logicalWidth + 240;
        double leftEdge = -240;
        double canopyBottom = 112;
        int scallopCount = Math.max(4, (int) Math.round((rightEdge - leftEdge) / 170.0));
        double scallopWidth = (rightEdge - leftEdge) / scallopCount;

        graphics.save();
        // Балдахин
        graphics.setFill(OraclePalette.CANOPY);
        graphics.beginPath();
        graphics.moveTo(leftEdge, -20);
        graphics.lineTo(rightEdge, -20);
        graphics.lineTo(rightEdge, canopyBottom);
        for (int scallopIndex = 0; scallopIndex < scallopCount; scallopIndex++) {
            double segmentStartX = rightEdge - scallopIndex * scallopWidth;
            double segmentEndX = segmentStartX - scallopWidth;
            graphics.bezierCurveTo(
                    segmentStartX - scallopWidth * 0.25,
                    canopyBottom + 62,
                    segmentEndX + scallopWidth * 0.25,
                    canopyBottom + 62,
                    segmentEndX,
                    canopyBottom
            );
        }
        graphics.closePath();
        graphics.fill();
        // Золотая кайма по фестонам
        graphics.setStroke(OraclePrimitives.goldColor(0.72));
        graphics.setLineWidth(2.6);
        graphics.beginPath();
        graphics.moveTo(leftEdge, canopyBottom);
        for (int scallopIndex = 0; scallopIndex < scallopCount; scallopIndex++) {
            double segmentStartX = leftEdge + scallopIndex * scallopWidth;
            double segmentEndX = segmentStartX + scallopWidth;
            graphics.bezierCurveTo(
                    segmentStartX + scallopWidth * 0.25,
                    canopyBottom + 62,
                    segmentEndX - scallopWidth * 0.25,
                    canopyBottom + 62,
                    segmentEndX,
                    canopyBottom
            );
        }
        graphics.stroke();
        // Тонкая декоративная линия повыше
        graphics.setStroke(OraclePrimitives.goldColor(0.16));
        graphics.setLineWidth(1.2);
        graphics.beginPath();
        graphics.moveTo(leftEdge, canopyBottom - 10);
        graphics.bezierCurveTo(
                logicalWidth * 0.25,
                canopyBottom + 18,
                logicalWidth * 0.75,
                canopyBottom + 18,
                rightEdge,
                canopyBottom - 10
        );
        graphics.stroke();
        // Кисти на стыках фестонов
        for (int scallopIndex = 1; scallopIndex < scallopCount; scallopIndex++) {
            double centerX = leftEdge + scallopIndex * scallopWidth;
            drawTassel(graphics, centerX, canopyBottom + 1, 22, 1.0);
        }
        graphics.restore();
        // Боковые шторы (левая и зеркальная правая)
        drawCurtain(graphics);
        graphics.save();
        graphics.translate(logicalWidth, 0);
        graphics.scale(-1, 1);
        drawCurtain(graphics);
        graphics.restore();
    }

    public static void drawCurtain(GraphicsContext graphics) {
        graphics.save();
        graphics.setFill(OraclePalette.CURTAIN);
        graphics.beginPath();
        graphics.moveTo(-260, 60);
        graphics.lineTo(158, 96);
        graphics.bezierCurveTo(168, 220, 108, 332, 100, 430);
        graphics.bezierCurveTo(124, 528, 74, 660, 14, 800);
        graphics.lineTo(-260, 830);
        graphics.closePath();
        graphics.fill();
        // Складки
        graphics.setLineWidth(3.0);
        graphics.setStroke(Color.rgb(8, 3, 22, 0.38));
        graphics.beginPath();
        graphics.moveTo(-170, 74);
        graphics.bezierCurveTo(-150, 260, -80, 520, -260, 700);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(20, 88);
        graphics.bezierCurveTo(36, 220, 62, 330, 96, 426);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(104, 440);
        graphics.bezierCurveTo(84, 540, 48, 660, 4, 774);
        graphics.stroke();

        graphics.setStroke(Color.rgb(220, 170, 255, 0.10));
        graphics.beginPath();
        graphics.moveTo(-80, 80);
        graphics.bezierCurveTo(-60, 260, 0, 540, -140, 760);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(78, 92);
        graphics.bezierCurveTo(86, 225, 92, 330, 99, 424);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(112, 446);
        graphics.bezierCurveTo(104, 548, 76, 668, 32, 784);
        graphics.stroke();
        // Золотая окантовка внутреннего края
        graphics.setStroke(OraclePrimitives.goldColor(0.6));
        graphics.setLineWidth(2.2);
        graphics.beginPath();
        graphics.moveTo(158, 96);
        graphics.bezierCurveTo(168, 220, 108, 332, 100, 430);
        graphics.bezierCurveTo(124, 528, 74, 660, 14, 800);
        graphics.stroke();
        // Подхват с кистью
        graphics.setStroke(Color.rgb(8, 3, 22, 0.45));
        graphics.setLineWidth(8);
        graphics.beginPath();
        graphics.moveTo(-26, 432);
        graphics.quadraticCurveTo(40, 452, 102, 430);
        graphics.stroke();
        graphics.setStroke(OraclePrimitives.goldColor(0.9));
        graphics.setLineWidth(5);
        graphics.beginPath();
        graphics.moveTo(-26, 430);
        graphics.quadraticCurveTo(40, 450, 102, 428);
        graphics.stroke();
        drawTassel(graphics, 96, 434, 42, 1.0);
        graphics.restore();
    }

    public static void drawTassel(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double length,
            double tasselScale
    ) {
        graphics.save();
        graphics.setStroke(OraclePrimitives.goldColor(0.8));
        graphics.setLineWidth(2.2 * tasselScale);
        graphics.beginPath();
        graphics.moveTo(centerX, centerY);
        graphics.lineTo(centerX, centerY + length * 0.55);
        graphics.stroke();
        graphics.setFill(OraclePrimitives.goldColor(0.92));
        graphics.fillOval(centerX - 4.5 * tasselScale, centerY + length * 0.45, 9 * tasselScale, 9 * tasselScale);
        graphics.setFill(OraclePrimitives.goldColor(0.55));
        graphics.fillOval(centerX - 3.2 * tasselScale, centerY + length * 0.78, 6.4 * tasselScale, 10 * tasselScale);
        graphics.restore();
    }
}

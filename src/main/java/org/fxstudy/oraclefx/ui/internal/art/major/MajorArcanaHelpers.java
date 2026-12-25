package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import org.fxstudy.oraclefx.ui.internal.art.CardDrawingPrimitives;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;

/**
 * Общие вспомогательные фигуры для иллюстраций старших арканов.
 */
@Deprecated(forRemoval = true)
public final class MajorArcanaHelpers {
    private MajorArcanaHelpers() {
    }

    public static void drawSphinx(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            boolean lightBackground,
            Color bodyColor,
            Color detailColor
    ) {
        graphics.setFill(bodyColor);
        graphics.fillOval(centerX - 36, centerY - 16, 62, 34);
        graphics.fillOval(centerX - 8, centerY - 38, 40, 38);
        graphics.fillOval(centerX - 22, centerY - 38, 34, 28);
        // Лапы
        graphics.fillRoundRect(centerX - 34, centerY + 6, 16, 26, 8, 8);
        graphics.fillRoundRect(centerX + 4, centerY + 6, 16, 26, 8, 8);
        // Голова
        CardDrawingPrimitives.drawDot(graphics, centerX, centerY - 22, 16, bodyColor);
        // Немес (полосатый платок)
        graphics.setStroke(detailColor);
        graphics.setLineWidth(2.2);
        for (int stripeIndex = -1; stripeIndex <= 1; stripeIndex++) {
            graphics.strokeLine(
                    centerX - 17,
                    centerY - 30 + stripeIndex * 6,
                    centerX - 26,
                    centerY - 8 + stripeIndex * 6
            );
            graphics.strokeLine(
                    centerX + 17,
                    centerY - 30 + stripeIndex * 6,
                    centerX + 26,
                    centerY - 8 + stripeIndex * 6
            );
        }
        graphics.strokeArc(centerX - 17, centerY - 42, 34, 32, 0, 180, ArcType.OPEN);
        CardDrawingPrimitives.drawDot(
                graphics,
                centerX - 6,
                centerY - 23,
                2.0,
                lightBackground ? Color.web("#5a3a8a") : CardPalette.goldColor(0.95)
        );
        CardDrawingPrimitives.drawDot(
                graphics,
                centerX + 6,
                centerY - 23,
                2.0,
                lightBackground ? Color.web("#5a3a8a") : CardPalette.goldColor(0.95)
        );
        // Ошейник
        graphics.setStroke(CardPalette.goldColor(0.85));
        graphics.setLineWidth(2.6);
        graphics.strokeArc(centerX - 16, centerY - 10, 32, 14, 200, 140, ArcType.OPEN);
    }

    public static void drawChainedFigure(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            boolean isFemale,
            boolean hasTail
    ) {
        graphics.setFill(Color.web(isFemale ? "#d8c8e8" : "#c8b8a8"));
        graphics.beginPath();
        graphics.moveTo(centerX - 13, centerY + 30);
        graphics.quadraticCurveTo(centerX - 14, centerY - 6, centerX, centerY - 10);
        graphics.quadraticCurveTo(centerX + 14, centerY - 6, centerX + 13, centerY + 30);
        graphics.closePath();
        graphics.fill();
        CardDrawingPrimitives.drawDot(graphics, centerX, centerY - 18, 10, CardPalette.SKIN);
        graphics.setFill(CardPalette.DARK_PLUM);
        graphics.fillOval(centerX - 11, centerY - 32, 22, 12);
        if (!isFemale) {
            graphics.setStroke(CardPalette.goldColor(0.85));
            graphics.setLineWidth(2.6);
            graphics.beginPath();
            graphics.moveTo(centerX - 8, centerY - 28);
            graphics.quadraticCurveTo(centerX - 18, centerY - 40, centerX - 12, centerY - 44);
            graphics.stroke();
            graphics.beginPath();
            graphics.moveTo(centerX + 8, centerY - 28);
            graphics.quadraticCurveTo(centerX + 18, centerY - 40, centerX + 12, centerY - 44);
            graphics.stroke();
        }
        if (hasTail) {
            CardDrawingPrimitives.drawWavyLine(
                    graphics,
                    centerX + 10,
                    centerY + 22,
                    centerX + 26,
                    centerY + 12,
                    4,
                    10,
                    CardPalette.CRIMSON,
                    3.0
            );
            CardDrawingPrimitives.drawDot(graphics, centerX + 27, centerY + 10, 3.2, CardPalette.CRIMSON);
        }
        // Ошейник
        CardDrawingPrimitives.drawLine(
                graphics,
                centerX - 8,
                centerY - 8,
                centerX + 8,
                centerY - 8,
                2.6,
                CardPalette.goldColor(0.9)
        );
    }

    public static void drawFallingFigure(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double rotationDegrees,
            Color robeColor
    ) {
        graphics.save();
        graphics.translate(centerX, centerY);
        graphics.rotate(rotationDegrees);
        graphics.setFill(robeColor);
        graphics.beginPath();
        graphics.moveTo(-11, -18);
        graphics.lineTo(11, -18);
        graphics.lineTo(16, 22);
        graphics.lineTo(-16, 22);
        graphics.closePath();
        graphics.fill();
        CardDrawingPrimitives.drawDot(graphics, 0, -30, 11, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, -10, -14, -30, -34, 5, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 10, -14, 30, 0, 5, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, -8, 22, -18, 46, 6, robeColor);
        CardDrawingPrimitives.drawLine(graphics, 8, 22, 16, 44, 6, robeColor);
        graphics.restore();
    }

    public static void drawJug(GraphicsContext graphics, double centerX, double centerY, double tiltDegrees) {
        graphics.save();
        graphics.translate(centerX, centerY);
        graphics.rotate(tiltDegrees);
        graphics.setFill(CardPalette.goldColor(0.92));
        graphics.beginPath();
        graphics.moveTo(-9, -16);
        graphics.lineTo(9, -16);
        graphics.lineTo(12, 4);
        graphics.quadraticCurveTo(10, 16, 0, 16);
        graphics.quadraticCurveTo(-10, 16, -12, 4);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardPalette.goldColor(0.85));
        graphics.setLineWidth(3);
        graphics.strokeArc(8, -8, 14, 20, -90, 180, ArcType.OPEN);
        CardDrawingPrimitives.drawLine(graphics, -7, -18, 7, -18, 3.2, CardPalette.goldColor(0.95));
        graphics.restore();
    }

    public static void drawHowlingCanid(
            GraphicsContext graphics,
            double centerX,
            double baseY,
            double scale,
            boolean facesRight,
            Color bodyColor
    ) {
        graphics.save();
        graphics.translate(centerX, baseY);
        graphics.scale(facesRight ? -scale : scale, scale);
        graphics.setFill(bodyColor);
        graphics.fillOval(-34, -34, 62, 30);
        graphics.fillOval(10, -58, 28, 44);
        graphics.fillOval(22, -72, 24, 18);
        graphics.fillPolygon(new double[] {28, 34, 42}, new double[] {-70, -86, -68}, 3);
        graphics.fillPolygon(new double[] {38, 46, 50}, new double[] {-68, -82, -62}, 3);
        // Лапы
        graphics.fillRoundRect(-32, -14, 12, 30, 6, 6);
        graphics.fillRoundRect(-14, -14, 12, 30, 6, 6);
        graphics.fillRoundRect(10, -14, 12, 30, 6, 6);
        graphics.fillRoundRect(22, -14, 12, 30, 6, 6);
        // Хвост
        graphics.setStroke(bodyColor);
        graphics.setLineWidth(7 * scale);
        graphics.beginPath();
        graphics.moveTo(-32, -26);
        graphics.quadraticCurveTo(-54, -34, -50, -14);
        graphics.stroke();
        CardDrawingPrimitives.drawDot(graphics, 40, -70, 2.4, CardPalette.DEEP_PLUM);
        graphics.restore();
    }

    public static void drawCrayfish(GraphicsContext graphics, double centerX, double centerY) {
        CardDrawingPrimitives.drawGlow(graphics, centerX, centerY, 24, CardPalette.EMBER, 0.3);
        graphics.setFill(CardPalette.EMBER);
        graphics.fillOval(centerX - 10, centerY - 7, 20, 14);
        graphics.fillOval(centerX - 6, centerY + 4, 12, 10);
        CardDrawingPrimitives.drawLine(
                graphics,
                centerX - 8,
                centerY - 4,
                centerX - 22,
                centerY - 12,
                3,
                CardPalette.EMBER
        );
        CardDrawingPrimitives.drawLine(
                graphics,
                centerX + 8,
                centerY - 4,
                centerX + 22,
                centerY - 12,
                3,
                CardPalette.EMBER
        );
        CardDrawingPrimitives.drawDot(graphics, centerX - 24, centerY - 14, 5, CardPalette.EMBER);
        CardDrawingPrimitives.drawDot(graphics, centerX + 24, centerY - 14, 5, CardPalette.EMBER);
        CardDrawingPrimitives.drawDot(graphics, centerX - 4, centerY - 4, 1.8, CardPalette.DEEP_PLUM);
        CardDrawingPrimitives.drawDot(graphics, centerX + 4, centerY - 4, 1.8, CardPalette.DEEP_PLUM);
    }

    public static void drawWorldCorner(GraphicsContext graphics, double centerX, double centerY, int cornerKind) {
        CardDrawingPrimitives.drawCloudPuff(
                graphics,
                centerX,
                centerY + 4,
                28,
                CardPalette.rgbaColor(190, 180, 240, 0.22)
        );
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        centerX,
                        centerY,
                        25,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, CardPalette.rgbaColor(58, 42, 110, 0.92)),
                        new Stop(1, CardPalette.rgbaColor(24, 16, 58, 0.92))
                )
        );
        graphics.fillOval(centerX - 25, centerY - 25, 50, 50);
        CardDrawingPrimitives.drawRing(graphics, centerX, centerY, 25, CardPalette.goldColor(0.8), 2.2);
        CardDrawingPrimitives.drawRing(graphics, centerX, centerY, 20, CardPalette.goldColor(0.3), 1.0);
        switch (cornerKind) {
            case 0 -> {
                // Ангел/человек
                CardDrawingPrimitives.drawDot(graphics, centerX, centerY - 9, 6, CardPalette.SKIN);
                graphics.setFill(CardPalette.IVORY);
                graphics.fillRoundRect(centerX - 6, centerY - 3, 12, 15, 5, 5);
                CardDrawingPrimitives.drawLeaf(
                        graphics,
                        centerX - 4,
                        centerY + 1,
                        15,
                        200,
                        CardPalette.withAlpha(CardPalette.TEAL, 0.85)
                );
                CardDrawingPrimitives.drawLeaf(
                        graphics,
                        centerX + 4,
                        centerY + 1,
                        15,
                        -20,
                        CardPalette.withAlpha(CardPalette.TEAL, 0.85)
                );
            }
            case 1 -> {
                // Орёл
                graphics.setFill(CardPalette.IVORY);
                graphics.fillOval(centerX - 5, centerY - 5, 10, 16);
                CardDrawingPrimitives.drawDot(graphics, centerX, centerY - 9, 4.5, CardPalette.IVORY);
                CardDrawingPrimitives.drawLeaf(
                        graphics,
                        centerX - 3,
                        centerY - 2,
                        20,
                        200,
                        CardPalette.withAlpha(CardPalette.goldColor(0.9), 0.9)
                );
                CardDrawingPrimitives.drawLeaf(
                        graphics,
                        centerX + 3,
                        centerY - 2,
                        20,
                        -20,
                        CardPalette.withAlpha(CardPalette.goldColor(0.9), 0.9)
                );
                CardDrawingPrimitives.drawLine(
                        graphics,
                        centerX + 4,
                        centerY - 9,
                        centerX + 10,
                        centerY - 6,
                        2,
                        CardPalette.goldColor(0.9)
                );
            }
            case 2 -> {
                // Бык
                CardDrawingPrimitives.drawDot(graphics, centerX, centerY + 4, 9, Color.web("#c9a06c"));
                graphics.setStroke(CardPalette.goldColor(0.9));
                graphics.setLineWidth(3);
                graphics.beginPath();
                graphics.moveTo(centerX - 9, centerY - 2);
                graphics.quadraticCurveTo(centerX - 18, centerY - 8, centerX - 13, centerY - 16);
                graphics.stroke();
                graphics.beginPath();
                graphics.moveTo(centerX + 9, centerY - 2);
                graphics.quadraticCurveTo(centerX + 18, centerY - 8, centerX + 13, centerY - 16);
                graphics.stroke();
                CardDrawingPrimitives.drawDot(graphics, centerX - 3, centerY + 2, 1.8, CardPalette.DEEP_PLUM);
                CardDrawingPrimitives.drawDot(graphics, centerX + 3, centerY + 2, 1.8, CardPalette.DEEP_PLUM);
            }
            default -> {
                // Лев
                CardDrawingPrimitives.drawStar(graphics, centerX, centerY, 14, 16, 11, 0, Color.web("#d99a3e"));
                CardDrawingPrimitives.drawDot(graphics, centerX, centerY, 10, CardPalette.HONEY_GOLD);
                CardDrawingPrimitives.drawDot(graphics, centerX - 3, centerY - 2, 1.8, CardPalette.DARK_PLUM);
                CardDrawingPrimitives.drawDot(graphics, centerX + 3, centerY - 2, 1.8, CardPalette.DARK_PLUM);
                CardDrawingPrimitives.drawLine(
                        graphics,
                        centerX - 2,
                        centerY + 4,
                        centerX + 2,
                        centerY + 4,
                        1.6,
                        CardPalette.DARK_BRONZE
                );
            }
        }
    }
}

package org.fxstudy.oraclefx.ui.internal.art;

import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.FillRule;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import org.fxstudy.oraclefx.logic.model.card.Suit;

/**
 * Примитивы отрисовки карт: фигуры, масти, декоративные элементы и текст.
 */
public final class CardDrawingPrimitives {
    private CardDrawingPrimitives() {
    }

    public static void drawMiniSuit(GraphicsContext graphics, Suit suit, double centerX, double centerY, double scale) {
        switch (suit) {
            case PENTACLES -> drawPentacleIcon(graphics, centerX, centerY, 11 * scale, scale);
            case WANDS -> drawWandIcon(graphics, centerX, centerY, 28 * scale, -28, scale);
            case CUPS -> drawCupIcon(graphics, centerX, centerY, 0.8 * scale);
            case SWORDS -> drawSwordIcon(graphics, centerX, centerY, 28 * scale, 0, scale * 0.9);
        }
    }

    public static void drawPentacleIcon(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            double detailLevel
    ) {
        drawGlow(graphics, centerX, centerY, radius * 1.9, CardPalette.BRIGHT_GOLD, 0.32);
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        centerX - radius * 0.3,
                        centerY - radius * 0.3,
                        radius * 1.4,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, CardPalette.PALE_CREAM),
                        new Stop(0.55, CardPalette.GOLD),
                        new Stop(1, Color.web("#9d7333"))
                )
        );
        graphics.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        graphics.setStroke(CardPalette.goldColor(0.95));
        graphics.setLineWidth(Math.max(1.2, radius * 0.075));
        graphics.strokeOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
        if (detailLevel > 0.8) {
            graphics.setStroke(Color.rgb(120, 84, 28, 0.8));
            graphics.setLineWidth(Math.max(1.0, radius * 0.055));
            graphics.strokeOval(centerX - radius * 0.8, centerY - radius * 0.8, radius * 1.6, radius * 1.6);
            drawStar(graphics, centerX, centerY, 5, radius * 0.68, radius * 0.28, -90, Color.rgb(92, 62, 18, 0.9));
            for (int pointIndex = 0; pointIndex < 5; pointIndex++) {
                double angle = Math.toRadians(pointIndex * 72.0 - 90.0);
                drawDot(
                        graphics,
                        centerX + Math.cos(angle) * radius * 0.76,
                        centerY + Math.sin(angle) * radius * 0.76,
                        radius * 0.065,
                        CardPalette.withAlpha(CardPalette.TEAL, 0.85)
                );
            }
        } else {
            graphics.setStroke(Color.rgb(120, 84, 28, 0.7));
            graphics.setLineWidth(Math.max(1.0, radius * 0.08));
            drawStar(graphics, centerX, centerY, 5, radius * 0.68, radius * 0.28, -90, Color.rgb(92, 62, 18, 0.9));
        }
        graphics.setFill(CardPalette.rgbaColor(255, 255, 255, 0.55));
        graphics.fillOval(centerX - radius * 0.55, centerY - radius * 0.6, radius * 0.42, radius * 0.28);
    }

    public static void drawCupIcon(GraphicsContext graphics, double centerX, double centerY, double scale) {
        // scale — примерная полуширина чаши; общая высота ~4.2*scale
        drawGlow(graphics, centerX, centerY, scale * 2.7, CardPalette.TEAL, 0.26);
        double cupTop = centerY - scale * 1.45;
        double rimHalf = scale;
        double bowlBottom = centerY + scale * 0.55;
        // Чаша
        graphics.setFill(
                new LinearGradient(
                        centerX - rimHalf,
                        0,
                        centerX + rimHalf,
                        0,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#9d7333")),
                        new Stop(0.35, CardPalette.SOFT_GOLD),
                        new Stop(0.65, CardPalette.GOLD),
                        new Stop(1, Color.web("#8c6428"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(centerX - rimHalf, cupTop);
        graphics.bezierCurveTo(
                centerX - rimHalf * 0.9,
                centerY + scale * 0.15,
                centerX - rimHalf * 0.42,
                bowlBottom,
                centerX,
                bowlBottom + scale * 0.08
        );
        graphics.bezierCurveTo(
                centerX + rimHalf * 0.42,
                bowlBottom,
                centerX + rimHalf * 0.9,
                centerY + scale * 0.15,
                centerX + rimHalf,
                cupTop
        );
        graphics.closePath();
        graphics.fill();
        // Вода/блик у кромки
        graphics.setFill(CardPalette.withAlpha(CardPalette.TEAL, 0.75));
        graphics.fillOval(centerX - rimHalf * 0.92, cupTop - scale * 0.13, rimHalf * 1.84, scale * 0.30);
        graphics.setStroke(CardPalette.goldColor(0.92));
        graphics.setLineWidth(Math.max(1.1, scale * 0.09));
        graphics.strokeOval(centerX - rimHalf, cupTop - scale * 0.16, rimHalf * 2, scale * 0.36);
        // Ножка и подставка
        graphics.setStroke(CardPalette.goldColor(0.9));
        graphics.setLineWidth(Math.max(1.6, scale * 0.15));
        graphics.strokeLine(centerX, bowlBottom, centerX, bowlBottom + scale * 0.55);
        graphics.setFill(CardPalette.goldColor(0.9));
        graphics.fillOval(centerX - scale * 0.65, bowlBottom + scale * 0.45, scale * 1.3, scale * 0.3);
        graphics.fillOval(centerX - scale * 0.25, bowlBottom - scale * 0.05, scale * 0.5, scale * 0.45);
        // Тонкая золотая деталь на чаше
        graphics.setStroke(CardPalette.rgbaColor(120, 84, 28, 0.55));
        graphics.setLineWidth(Math.max(1.0, scale * 0.06));
        graphics.strokeArc(
                centerX - rimHalf * 0.62,
                centerY - scale * 0.78,
                rimHalf * 1.24,
                scale * 1.0,
                200,
                140,
                ArcType.OPEN
        );
    }

    public static void drawWandIcon(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double length,
            double rotationDegrees,
            double scale
    ) {
        graphics.save();
        graphics.translate(centerX, centerY);
        graphics.rotate(rotationDegrees);
        drawGlow(graphics, 0, 0, length * 0.62, CardPalette.EMBER, 0.24);
        double halfLength = length / 2;
        // Древко
        Paint woodPaint = new LinearGradient(
                -scale * 4,
                0,
                scale * 4,
                0,
                false,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#8a5a2b")),
                new Stop(0.4, Color.web("#e2b06a")),
                new Stop(0.65, Color.web("#b47a3c")),
                new Stop(1, Color.web("#6d431f"))
        );
        graphics.setStroke(woodPaint);
        graphics.setLineWidth(Math.max(3.0, scale * 4.6));
        graphics.strokeLine(0, -halfLength, 0, halfLength);
        graphics.setStroke(CardPalette.rgbaColor(110, 66, 28, 0.55));
        graphics.setLineWidth(Math.max(1.0, scale * 0.7));
        for (int grainIndex = -2; grainIndex <= 2; grainIndex++) {
            double grainY = grainIndex * halfLength * 0.34;
            graphics.strokeLine(-scale * 1.6, grainY - scale, scale * 1.4, grainY + scale);
        }
        // Листья-ростки
        drawLeaf(
                graphics,
                -scale * 1.5,
                -halfLength * 0.45,
                scale * 4.2,
                -150,
                CardPalette.withAlpha(CardPalette.EMERALD, 0.9)
        );
        drawLeaf(
                graphics,
                scale * 1.5,
                -halfLength * 0.15,
                scale * 4.0,
                25,
                CardPalette.withAlpha(CardPalette.EMERALD, 0.85)
        );
        drawLeaf(
                graphics,
                -scale * 1.4,
                halfLength * 0.28,
                scale * 3.6,
                160,
                CardPalette.withAlpha(CardPalette.EMERALD, 0.8)
        );
        drawLeaf(
                graphics,
                scale * 1.4,
                halfLength * 0.52,
                scale * 3.4,
                20,
                CardPalette.withAlpha(CardPalette.EMERALD, 0.75)
        );
        // Золотые навершия
        drawDot(graphics, 0, -halfLength, Math.max(2.2, scale * 2.1), CardPalette.goldColor(0.95));
        drawDot(graphics, 0, halfLength, Math.max(2.0, scale * 1.8), CardPalette.goldColor(0.85));
        drawStar(
                graphics,
                0,
                -halfLength - scale * 2.2,
                4,
                scale * 2.6,
                scale * 0.7,
                0,
                CardPalette.withAlpha(CardPalette.EMBER, 0.95)
        );
        graphics.restore();
    }

    public static void drawSwordIcon(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double length,
            double rotationDegrees,
            double scale
    ) {
        graphics.save();
        graphics.translate(centerX, centerY);
        graphics.rotate(rotationDegrees);
        drawGlow(graphics, 0, 0, length * 0.55, CardPalette.STEEL, 0.24);
        double halfLength = length / 2;
        double halfBladeWidth = Math.max(2.2, scale * 3.0);
        // Клинок
        graphics.setFill(
                new LinearGradient(
                        -halfBladeWidth,
                        0,
                        halfBladeWidth,
                        0,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#7f9fc4")),
                        new Stop(0.45, Color.web("#f4fbff")),
                        new Stop(0.58, Color.web("#cfeaf5")),
                        new Stop(1, Color.web("#6e8bb0"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(0, -halfLength);
        graphics.lineTo(halfBladeWidth, -halfLength + halfBladeWidth * 2.0);
        graphics.lineTo(halfBladeWidth * 0.8, halfLength * 0.45);
        graphics.lineTo(-halfBladeWidth * 0.8, halfLength * 0.45);
        graphics.lineTo(-halfBladeWidth, -halfLength + halfBladeWidth * 2.0);
        graphics.closePath();
        graphics.fill();
        // Гарда
        drawLine(
                graphics,
                -halfBladeWidth * 2.6,
                halfLength * 0.45,
                halfBladeWidth * 2.6,
                halfLength * 0.45,
                Math.max(2.4, scale * 2.6),
                CardPalette.goldColor(0.95)
        );
        // Рукоять
        graphics.setStroke(Color.web("#6d431f"));
        graphics.setLineWidth(Math.max(2.4, scale * 3.4));
        graphics.strokeLine(0, halfLength * 0.45, 0, halfLength * 0.86);
        drawDot(graphics, 0, halfLength * 0.91, Math.max(2.6, scale * 3.2), CardPalette.goldColor(0.98));
        drawDot(graphics, 0, halfLength * 0.91, Math.max(1.0, scale * 1.2), CardPalette.TEAL);
        graphics.restore();
    }

    public static void traceRoundRectPath(
            GraphicsContext graphics,
            double left,
            double top,
            double width,
            double height,
            double cornerRadius
    ) {
        graphics.moveTo(left + cornerRadius, top);
        graphics.lineTo(left + width - cornerRadius, top);
        graphics.quadraticCurveTo(left + width, top, left + width, top + cornerRadius);
        graphics.lineTo(left + width, top + height - cornerRadius);
        graphics.quadraticCurveTo(left + width, top + height, left + width - cornerRadius, top + height);
        graphics.lineTo(left + cornerRadius, top + height);
        graphics.quadraticCurveTo(left, top + height, left, top + height - cornerRadius);
        graphics.lineTo(left, top + cornerRadius);
        graphics.quadraticCurveTo(left, top, left + cornerRadius, top);
    }

    public static void strokeRoundRect(
            GraphicsContext graphics,
            double left,
            double top,
            double width,
            double height,
            double arcWidth,
            double arcHeight,
            Color color,
            double lineWidth
    ) {
        graphics.setStroke(color);
        graphics.setLineWidth(lineWidth);
        graphics.strokeRoundRect(left, top, width, height, arcWidth, arcHeight);
    }

    public static void drawRing(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color,
            double lineWidth
    ) {
        graphics.setStroke(color);
        graphics.setLineWidth(lineWidth);
        graphics.strokeOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
    }

    public static void drawDot(GraphicsContext graphics, double centerX, double centerY, double radius, Color color) {
        graphics.setFill(color);
        graphics.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
    }

    public static void drawLine(
            GraphicsContext graphics,
            double startX,
            double startY,
            double endX,
            double endY,
            double lineWidth,
            Color color
    ) {
        graphics.setStroke(color);
        graphics.setLineWidth(lineWidth);
        graphics.strokeLine(startX, startY, endX, endY);
    }

    public static void drawDiamond(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double halfWidth,
            double halfHeight,
            Color color
    ) {
        graphics.setFill(color);
        double[] xCoordinates = {centerX, centerX + halfWidth, centerX, centerX - halfWidth};
        double[] yCoordinates = {centerY - halfHeight, centerY, centerY + halfHeight, centerY};
        graphics.fillPolygon(xCoordinates, yCoordinates, 4);
    }

    public static void drawStar(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            int pointCount,
            double outerRadius,
            double innerRadius,
            double rotationDegrees,
            Color color
    ) {
        int vertexCount = pointCount * 2;
        double[] xCoordinates = new double[vertexCount];
        double[] yCoordinates = new double[vertexCount];
        for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
            double pointRadius = (vertexIndex % 2 == 0) ? outerRadius : innerRadius;
            double angle = Math.toRadians(rotationDegrees - 90 + vertexIndex * 180.0 / pointCount);
            xCoordinates[vertexIndex] = centerX + Math.cos(angle) * pointRadius;
            yCoordinates[vertexIndex] = centerY + Math.sin(angle) * pointRadius;
        }
        graphics.setFill(color);
        graphics.fillPolygon(xCoordinates, yCoordinates, vertexCount);
    }

    public static void drawCrescent(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            double rotationDegrees,
            Color color
    ) {
        graphics.save();
        graphics.translate(centerX, centerY);
        graphics.rotate(rotationDegrees);
        graphics.setFillRule(FillRule.EVEN_ODD);
        graphics.beginPath();
        graphics.arc(0, 0, radius, radius, 0, 360);
        graphics.closePath();
        graphics.arc(radius * 0.42, -radius * 0.12, radius * 0.86, radius * 0.86, 0, 360);
        graphics.closePath();
        graphics.setFill(color);
        graphics.fill();
        graphics.setFillRule(FillRule.NON_ZERO);
        graphics.restore();
    }

    public static void drawGlow(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color,
            double alpha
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
                        new Stop(0, CardPalette.withAlpha(color, alpha)),
                        new Stop(0.5, CardPalette.withAlpha(color, alpha * 0.35)),
                        new Stop(1, CardPalette.withAlpha(color, 0.0))
                )
        );
        graphics.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
    }

    public static void drawWavyLine(
            GraphicsContext graphics,
            double startX,
            double startY,
            double endX,
            double endY,
            double amplitude,
            double wavelength,
            Color color,
            double lineWidth
    ) {
        graphics.setStroke(color);
        graphics.setLineWidth(lineWidth);
        graphics.beginPath();
        int stepCount = Math.max(8, (int) Math.abs(endX - startX));
        for (int stepIndex = 0; stepIndex <= stepCount; stepIndex++) {
            double progress = stepIndex / (double) stepCount;
            double pointX = startX + (endX - startX) * progress;
            double pointY = startY
                    + (endY - startY) * progress
                    + Math.sin(progress * Math.abs(endX - startX) / wavelength * Math.PI * 2) * amplitude;
            if (stepIndex == 0) {
                graphics.moveTo(pointX, pointY);
            } else {
                graphics.lineTo(pointX, pointY);
            }
        }
        graphics.stroke();
    }

    public static void drawCloudPuff(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            Color color
    ) {
        graphics.setFill(color);
        graphics.fillOval(centerX - radius, centerY - radius * 0.55, radius * 2, radius * 1.1);
        graphics.fillOval(centerX - radius * 0.85, centerY - radius * 0.85, radius * 1.2, radius * 1.2);
        graphics.fillOval(centerX - radius * 0.15, centerY - radius * 1.0, radius * 1.3, radius * 1.3);
        graphics.fillOval(centerX + radius * 0.35, centerY - radius * 0.65, radius * 0.9, radius * 0.95);
    }

    public static void drawLeaf(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double length,
            double rotationDegrees,
            Color color
    ) {
        graphics.save();
        graphics.translate(centerX, centerY);
        graphics.rotate(rotationDegrees);
        graphics.setFill(color);
        graphics.beginPath();
        graphics.moveTo(0, 0);
        graphics.bezierCurveTo(length * 0.25, -length * 0.34, length * 0.72, -length * 0.30, length, 0);
        graphics.bezierCurveTo(length * 0.72, length * 0.30, length * 0.25, length * 0.34, 0, 0);
        graphics.closePath();
        graphics.fill();
        graphics.restore();
    }

    public static void drawBranch(
            GraphicsContext graphics,
            double startX,
            double startY,
            double endX,
            double endY,
            Color color,
            int leafCount
    ) {
        drawLine(graphics, startX, startY, endX, endY, 4, CardPalette.withAlpha(color, 0.8));
        for (int leafIndex = 1; leafIndex < leafCount; leafIndex++) {
            double progress = leafIndex / (double) leafCount;
            double pointX = startX + (endX - startX) * progress;
            double pointY = startY + (endY - startY) * progress;
            double sideSign = (leafIndex % 2 == 0) ? 1 : -1;
            drawLeaf(graphics, pointX, pointY, 16, (endX > startX ? -28 : 208) + sideSign * 38, color);
        }
    }

    public static void drawLotus(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double scale,
            Color petalColor,
            Color centerColor
    ) {
        for (int petalIndex = 0; petalIndex < 7; petalIndex++) {
            double angle = -150.0 + petalIndex * 20.0;
            graphics.save();
            graphics.translate(centerX, centerY);
            graphics.rotate(angle + 90);
            graphics.setFill(CardPalette.withAlpha(petalColor, 0.85));
            graphics.fillOval(-7 * scale, -34 * scale, 14 * scale, 38 * scale);
            graphics.restore();
        }
        drawDot(graphics, centerX, centerY - 8 * scale, 8 * scale, CardPalette.goldColor(0.95));
        drawDot(graphics, centerX, centerY - 8 * scale, 4 * scale, centerColor);
    }

    public static void drawDove(GraphicsContext graphics, double centerX, double centerY, double scale, Color color) {
        graphics.save();
        graphics.translate(centerX, centerY);
        graphics.scale(scale, scale);
        graphics.setFill(color);
        graphics.fillOval(-22, -12, 44, 22);
        drawDot(graphics, 18, -14, 9, color);
        // Крыло
        graphics.beginPath();
        graphics.moveTo(-8, -6);
        graphics.quadraticCurveTo(-20, -36, -40, -34);
        graphics.quadraticCurveTo(-22, -22, -16, -2);
        graphics.closePath();
        graphics.fill();
        // Хвост
        graphics.beginPath();
        graphics.moveTo(-18, -2);
        graphics.lineTo(-42, 10);
        graphics.lineTo(-34, -6);
        graphics.closePath();
        graphics.fill();
        drawDot(graphics, 23, -16, 1.8, CardPalette.goldColor(0.95));
        graphics.restore();
    }

    public static void drawCrown(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double scale,
            Color color,
            Color jewelColor
    ) {
        double[] xCoordinates = {
                centerX - 30 * scale,
                centerX - 35 * scale,
                centerX - 20 * scale,
                centerX - 14 * scale,
                centerX - 5 * scale,
                centerX,
                centerX + 5 * scale,
                centerX + 14 * scale,
                centerX + 20 * scale,
                centerX + 35 * scale,
                centerX + 30 * scale,
        };
        double[] yCoordinates = {
                centerY - 4 * scale,
                centerY - 17 * scale,
                centerY - 9 * scale,
                centerY - 31 * scale,
                centerY - 10 * scale,
                centerY - 38 * scale,
                centerY - 10 * scale,
                centerY - 31 * scale,
                centerY - 9 * scale,
                centerY - 17 * scale,
                centerY - 4 * scale,
        };
        graphics.setFill(color);
        graphics.fillPolygon(xCoordinates, yCoordinates, xCoordinates.length);
        graphics.fillRoundRect(centerX - 31 * scale, centerY - 8 * scale, 62 * scale, 12 * scale, 5 * scale, 5 * scale);
        if (jewelColor != null) {
            drawDot(graphics, centerX, centerY - 2 * scale, 3.4 * scale, jewelColor);
            drawDot(graphics, centerX - 33 * scale, centerY - 19 * scale, 2.8 * scale, jewelColor);
            drawDot(graphics, centerX + 33 * scale, centerY - 19 * scale, 2.8 * scale, jewelColor);
        } else {
            drawDot(graphics, centerX, centerY - 2 * scale, 3.0 * scale, Color.web("#b23a56"));
            drawDot(graphics, centerX - 33 * scale, centerY - 19 * scale, 2.5 * scale, CardPalette.goldColor(0.95));
            drawDot(graphics, centerX + 33 * scale, centerY - 19 * scale, 2.5 * scale, CardPalette.goldColor(0.95));
        }
        drawDot(graphics, centerX, centerY - 38 * scale, 2.8 * scale, CardPalette.goldColor(0.98));
        drawDot(graphics, centerX - 14 * scale, centerY - 32 * scale, 2.2 * scale, CardPalette.goldColor(0.98));
        drawDot(graphics, centerX + 14 * scale, centerY - 32 * scale, 2.2 * scale, CardPalette.goldColor(0.98));
    }

    public static void fillTriangle(
            GraphicsContext graphics,
            double firstX,
            double firstY,
            double secondX,
            double secondY,
            double thirdX,
            double thirdY
    ) {
        graphics.fillPolygon(new double[] {firstX, secondX, thirdX}, new double[] {firstY, secondY, thirdY}, 3);
    }

    public static void fillMountain(GraphicsContext graphics, double[] xCoordinates, double[] yCoordinates, Color color) {
        graphics.setFill(color);
        graphics.fillPolygon(xCoordinates, yCoordinates, xCoordinates.length);
    }

    public static void drawFlame(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double width,
            double height,
            Color outerColor,
            Color innerColor
    ) {
        graphics.setFill(outerColor);
        graphics.beginPath();
        graphics.moveTo(centerX, centerY - height);
        graphics.bezierCurveTo(
                centerX + width * 0.75,
                centerY - height * 0.45,
                centerX + width * 0.55,
                centerY,
                centerX,
                centerY
        );
        graphics.bezierCurveTo(
                centerX - width * 0.55,
                centerY,
                centerX - width * 0.75,
                centerY - height * 0.45,
                centerX,
                centerY - height
        );
        graphics.closePath();
        graphics.fill();
        graphics.setFill(innerColor);
        graphics.beginPath();
        graphics.moveTo(centerX, centerY - height * 0.62);
        graphics.bezierCurveTo(
                centerX + width * 0.35,
                centerY - height * 0.28,
                centerX + width * 0.28,
                centerY - height * 0.04,
                centerX,
                centerY - height * 0.04
        );
        graphics.bezierCurveTo(
                centerX - width * 0.28,
                centerY - height * 0.04,
                centerX - width * 0.35,
                centerY - height * 0.28,
                centerX,
                centerY - height * 0.62
        );
        graphics.closePath();
        graphics.fill();
    }

    public static double measureTextWidth(
            String content,
            double fontSize,
            FontWeight fontWeight,
            double letterSpacingEm
    ) {
        Font font = Font.font(CardFonts.CARD_FONT_FAMILY, fontWeight, fontSize);
        double letterSpacing = Math.max(0.0, letterSpacingEm) * fontSize;
        if (letterSpacing <= 0.01 || content.length() < 2) {
            Text text = new Text(content);
            text.setFont(font);
            return text.getLayoutBounds().getWidth();
        }
        double totalWidth = letterSpacing * (content.length() - 1);
        for (int characterIndex = 0; characterIndex < content.length(); characterIndex++) {
            Text probeText = new Text(String.valueOf(content.charAt(characterIndex)));
            probeText.setFont(font);
            totalWidth += probeText.getLayoutBounds().getWidth();
        }
        return totalWidth;
    }

    public static void drawText(
            GraphicsContext graphics,
            String content,
            double centerX,
            double centerY,
            double fontSize,
            FontWeight fontWeight,
            Color color,
            double letterSpacingEm
    ) {
        Font font = Font.font(CardFonts.CARD_FONT_FAMILY, fontWeight, fontSize);
        graphics.setFont(font);
        graphics.setTextBaseline(VPos.CENTER);
        graphics.setFill(color);
        double letterSpacing = Math.max(0.0, letterSpacingEm) * fontSize;
        if (letterSpacing <= 0.01 || content.length() < 2) {
            graphics.setTextAlign(TextAlignment.CENTER);
            graphics.fillText(content, centerX, centerY);
            return;
        }
        // Ручная разрядка: Canvas не поддерживает letter-spacing, поэтому рисуем по символу.
        double[] characterAdvances = new double[content.length()];
        double totalWidth = letterSpacing * (content.length() - 1);
        for (int characterIndex = 0; characterIndex < content.length(); characterIndex++) {
            Text probeText = new Text(String.valueOf(content.charAt(characterIndex)));
            probeText.setFont(font);
            characterAdvances[characterIndex] = probeText.getLayoutBounds().getWidth();
            totalWidth += characterAdvances[characterIndex];
        }
        graphics.setTextAlign(TextAlignment.LEFT);
        double penX = centerX - totalWidth / 2.0;
        for (int characterIndex = 0; characterIndex < content.length(); characterIndex++) {
            graphics.fillText(String.valueOf(content.charAt(characterIndex)), penX, centerY);
            penX += characterAdvances[characterIndex] + letterSpacing;
        }
    }
}

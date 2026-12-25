package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import org.fxstudy.oraclefx.ui.internal.art.CardDrawingPrimitives;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;

/**
 * Иллюстрация старшего аркана.
 */
@Deprecated(forRemoval = true)
public final class WheelArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 268, 116, CardPalette.GOLD, 0.32);
        CardDrawingPrimitives.drawCloudPuff(graphics, 66, 112, 28, CardPalette.rgbaColor(180, 170, 240, 0.20));
        CardDrawingPrimitives.drawCloudPuff(graphics, 234, 112, 28, CardPalette.rgbaColor(180, 170, 240, 0.20));
        CardDrawingPrimitives.drawCloudPuff(graphics, 62, 420, 26, CardPalette.rgbaColor(180, 170, 240, 0.16));
        CardDrawingPrimitives.drawCloudPuff(graphics, 238, 420, 26, CardPalette.rgbaColor(180, 170, 240, 0.16));
        double centerX = 150;
        double centerY = 268;
        double radius = 82;
        // Ободья
        CardDrawingPrimitives.drawRing(graphics, centerX, centerY, radius, CardPalette.goldColor(0.95), 4.5);
        CardDrawingPrimitives.drawRing(graphics, centerX, centerY, radius - 12, CardPalette.goldColor(0.55), 2.0);
        CardDrawingPrimitives.drawRing(graphics, centerX, centerY, 28, CardPalette.goldColor(0.85), 2.6);
        CardDrawingPrimitives.drawRing(graphics, centerX, centerY, 20, CardPalette.goldColor(0.4), 1.2);
        // Спицы
        for (int spokeIndex = 0; spokeIndex < 8; spokeIndex++) {
            double angle = spokeIndex * Math.PI / 4 + Math.PI / 8;
            CardDrawingPrimitives.drawLine(
                    graphics,
                    centerX + Math.cos(angle) * 28,
                    centerY + Math.sin(angle) * 28,
                    centerX + Math.cos(angle) * (radius - 12),
                    centerY + Math.sin(angle) * (radius - 12),
                    2.4,
                    CardPalette.goldColor(0.75)
            );
        }
        CardDrawingPrimitives.drawDot(graphics, centerX, centerY, 11, Color.web("#1a1240"));
        CardDrawingPrimitives.drawRing(graphics, centerX, centerY, 11, CardPalette.goldColor(0.95), 2.4);
        CardDrawingPrimitives.drawDot(graphics, centerX, centerY, 4.5, CardPalette.TEAL);
        // Символы на ободе
        CardDrawingPrimitives.drawText(
                graphics,
                "T",
                centerX,
                centerY - radius + 19,
                17,
                FontWeight.BOLD,
                CardPalette.goldColor(0.95),
                0
        );
        CardDrawingPrimitives.drawText(
                graphics,
                "A",
                centerX + radius - 19,
                centerY,
                17,
                FontWeight.BOLD,
                CardPalette.goldColor(0.95),
                0
        );
        CardDrawingPrimitives.drawText(
                graphics,
                "R",
                centerX,
                centerY + radius - 19,
                17,
                FontWeight.BOLD,
                CardPalette.goldColor(0.95),
                0
        );
        CardDrawingPrimitives.drawText(
                graphics,
                "O",
                centerX - radius + 19,
                centerY,
                17,
                FontWeight.BOLD,
                CardPalette.goldColor(0.95),
                0
        );
        for (int symbolIndex = 0; symbolIndex < 4; symbolIndex++) {
            double angle = Math.PI / 4 + symbolIndex * Math.PI / 2;
            double symbolX = centerX + Math.cos(angle) * (radius - 19);
            double symbolY = centerY + Math.sin(angle) * (radius - 19);
            if (symbolIndex % 2 == 0) {
                CardDrawingPrimitives.drawCrescent(graphics, symbolX, symbolY, 7, 30, CardPalette.TEAL);
            } else {
                CardDrawingPrimitives.drawStar(
                        graphics,
                        symbolX,
                        symbolY,
                        4,
                        6,
                        1.6,
                        0,
                        CardPalette.withAlpha(CardPalette.EMBER, 0.9)
                );
            }
        }
        // Сфинкс сверху с мечом
        graphics.setFill(Color.web("#3e7f8f"));
        graphics.fillOval(132, 166, 36, 22);
        CardDrawingPrimitives.drawDot(graphics, 150, 156, 12, Color.web("#e9d9a8"));
        graphics.setFill(Color.web("#2f6680"));
        graphics.fillPolygon(new double[] {136, 150, 164}, new double[] {156, 138, 156}, 3);
        CardDrawingPrimitives.drawLine(graphics, 150, 136, 150, 96, 3.6, CardPalette.STEEL);
        CardDrawingPrimitives.drawLine(graphics, 140, 132, 160, 132, 3.0, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawDot(graphics, 150, 94, 3.2, CardPalette.goldColor(0.95));
        // Змея слева
        CardDrawingPrimitives.drawWavyLine(graphics, 58, 178, 52, 388, 11, 32, Color.web("#b58cff"), 6.0);
        CardDrawingPrimitives.drawDot(graphics, 58, 178, 7, Color.web("#b58cff"));
        CardDrawingPrimitives.drawDot(graphics, 56, 176, 2, CardPalette.DEEP_PLUM);
        // Анубис справа
        graphics.setStroke(Color.web("#3d3558"));
        graphics.setLineWidth(11);
        graphics.beginPath();
        graphics.moveTo(242, 392);
        graphics.quadraticCurveTo(252, 300, 238, 226);
        graphics.stroke();
        CardDrawingPrimitives.drawDot(graphics, 238, 214, 12, CardPalette.MUTED_VIOLET);
        graphics.setFill(CardPalette.MUTED_VIOLET);
        graphics.fillPolygon(new double[] {226, 232, 238}, new double[] {208, 178, 208}, 3);
        graphics.fillPolygon(new double[] {238, 244, 250}, new double[] {208, 178, 208}, 3);
        CardDrawingPrimitives.drawDot(graphics, 238, 214, 2.2, CardPalette.goldColor(0.9));
        CardDrawingPrimitives.drawLine(graphics, 232, 296, 254, 318, 5, CardPalette.goldColor(0.75));
        CardDrawingPrimitives.drawLine(graphics, 244, 380, 262, 388, 5, CardPalette.MUTED_VIOLET);
    }
}

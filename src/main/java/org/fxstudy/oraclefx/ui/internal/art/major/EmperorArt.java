package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import org.fxstudy.oraclefx.ui.internal.art.CardDrawingPrimitives;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;

/**
 * Иллюстрация старшего аркана.
 */
@Deprecated(forRemoval = true)
public final class EmperorArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 250, 130, CardPalette.GOLD, 0.24);
        // Горы
        CardDrawingPrimitives.fillMountain(
                graphics,
                new double[] {22, 72, 112, 146, 184, 222, 278},
                new double[] {330, 248, 300, 232, 288, 254, 330},
                CardPalette.rgbaColor(104, 82, 160, 0.6)
        );
        CardDrawingPrimitives.fillMountain(
                graphics,
                new double[] {48, 104, 150, 204, 264},
                new double[] {332, 278, 302, 268, 332},
                CardPalette.rgbaColor(60, 44, 104, 0.75)
        );
        // Трон
        graphics.setFill(
                new LinearGradient(
                        0,
                        150,
                        0,
                        424,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#5a5478")),
                        new Stop(1, Color.web("#272242"))
                )
        );
        graphics.fillRoundRect(84, 150, 132, 274, 16, 16);
        CardDrawingPrimitives.strokeRoundRect(graphics, 84, 150, 132, 274, 16, 16, CardPalette.goldColor(0.55), 2.0);
        graphics.fillRoundRect(68, 286, 32, 86, 10, 10);
        graphics.fillRoundRect(200, 286, 32, 86, 10, 10);
        CardDrawingPrimitives.strokeRoundRect(graphics, 68, 286, 32, 86, 10, 10, CardPalette.goldColor(0.45), 1.6);
        CardDrawingPrimitives.strokeRoundRect(graphics, 200, 286, 32, 86, 10, 10, CardPalette.goldColor(0.45), 1.6);
        // Бараньи головы на спинке трона
        for (double ramHeadX : new double[] {86, 214}) {
            CardDrawingPrimitives.drawDot(graphics, ramHeadX, 176, 15, Color.web("#8a7a62"));
            CardDrawingPrimitives.drawRing(graphics, ramHeadX, 176, 15, CardPalette.goldColor(0.8), 2.0);
            graphics.setStroke(CardPalette.goldColor(0.9));
            graphics.setLineWidth(3.0);
            graphics.beginPath();
            graphics.arc(ramHeadX - 7, 172, 14, 14, 70, 280);
            graphics.stroke();
            graphics.beginPath();
            graphics.arc(ramHeadX - 7, 178, 14, 14, 290, 280);
            graphics.stroke();
            CardDrawingPrimitives.drawDot(graphics, ramHeadX - 3, 174, 2.2, CardPalette.DEEP_PLUM);
        }
        // Король
        graphics.setFill(
                new LinearGradient(
                        0,
                        222,
                        0,
                        414,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#a63550")),
                        new Stop(1, Color.web("#521a36"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(124, 222);
        graphics.lineTo(176, 222);
        graphics.bezierCurveTo(190, 268, 196, 348, 194, 414);
        graphics.lineTo(106, 414);
        graphics.bezierCurveTo(104, 348, 110, 268, 124, 222);
        graphics.closePath();
        graphics.fill();
        // Золотая отделка и броня на плечах
        graphics.setStroke(CardPalette.goldColor(0.75));
        graphics.setLineWidth(2.4);
        graphics.strokeLine(150, 232, 150, 414);
        graphics.strokeLine(120, 358, 180, 358);
        graphics.setFill(Color.web("#6c6b8c"));
        graphics.fillOval(104, 220, 38, 28);
        graphics.fillOval(158, 220, 38, 28);
        CardDrawingPrimitives.strokeRoundRect(graphics, 104, 220, 38, 28, 14, 14, CardPalette.goldColor(0.65), 1.6);
        CardDrawingPrimitives.strokeRoundRect(graphics, 158, 220, 38, 28, 14, 14, CardPalette.goldColor(0.65), 1.6);
        // Голова, борода, корона
        CardDrawingPrimitives.drawDot(graphics, 150, 198, 18, CardPalette.SKIN);
        graphics.setFill(Color.web("#e9dfcb"));
        graphics.beginPath();
        graphics.moveTo(133, 204);
        graphics.bezierCurveTo(132, 244, 140, 268, 150, 276);
        graphics.bezierCurveTo(160, 268, 168, 244, 167, 204);
        graphics.bezierCurveTo(160, 216, 140, 216, 133, 204);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardPalette.goldColor(0.5));
        graphics.setLineWidth(1.2);
        graphics.strokeLine(150, 222, 150, 270);
        CardDrawingPrimitives.drawCrown(graphics, 150, 186, 0.95, CardPalette.goldColor(0.98), CardPalette.CRIMSON);
        // Держава
        CardDrawingPrimitives.drawGlow(graphics, 116, 330, 24, CardPalette.BRIGHT_GOLD, 0.35);
        CardDrawingPrimitives.drawDot(graphics, 116, 330, 13, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawRing(graphics, 116, 330, 13, CardPalette.goldColor(0.8), 2.0);
        CardDrawingPrimitives.drawLine(graphics, 116, 318, 116, 342, 2.2, Color.web("#7a5520"));
        CardDrawingPrimitives.drawLine(graphics, 108, 327, 124, 327, 2.2, Color.web("#7a5520"));
        // Скипетр-анкх
        CardDrawingPrimitives.drawLine(graphics, 190, 356, 190, 256, 4.5, CardPalette.goldColor(0.9));
        CardDrawingPrimitives.drawRing(graphics, 190, 244, 10, CardPalette.goldColor(0.95), 3.4);
        CardDrawingPrimitives.drawLine(graphics, 178, 270, 202, 270, 3.4, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawDot(graphics, 190, 352, 6, CardPalette.goldColor(0.95));
    }
}

package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import org.fxstudy.oraclefx.ui.internal.art.CardDrawingPrimitives;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;

/**
 * Иллюстрация старшего аркана.
 */
@Deprecated(forRemoval = true)
public final class MoonArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 140, 92, Color.web("#c9b8ff"), 0.36);
        // Луна с профилем
        CardDrawingPrimitives.drawCrescent(graphics, 150, 140, 56, -90, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawDot(graphics, 156, 142, 37, Color.web("#fff3d6"));
        CardDrawingPrimitives.drawDot(graphics, 156, 142, 37, CardPalette.withAlpha(CardPalette.GOLD, 0.25));
        // Профиль лица
        graphics.setStroke(Color.web("#a9854a"));
        graphics.setLineWidth(2.0);
        graphics.strokeArc(138, 132, 18, 10, 200, 100, ArcType.OPEN);
        graphics.beginPath();
        graphics.moveTo(186, 134);
        graphics.quadraticCurveTo(193, 146, 184, 152);
        graphics.quadraticCurveTo(190, 158, 182, 162);
        graphics.stroke();
        graphics.strokeArc(160, 160, 14, 8, 20, 120, ArcType.OPEN);
        // Капли-йоды
        for (int dropIndex = 0; dropIndex < 12; dropIndex++) {
            double dropX = 68.0 + (dropIndex * 59.0 % 165.0);
            double dropY = 192.0 + (dropIndex * 41.0 % 74.0);
            graphics.setFill(CardPalette.goldColor(0.8));
            graphics.fillOval(dropX - 2.2, dropY - 3.2, 4.4, 8.8);
            CardDrawingPrimitives.drawLine(
                    graphics,
                    dropX,
                    dropY - 10,
                    dropX,
                    dropY - 4,
                    1.4,
                    CardPalette.goldColor(0.55)
            );
        }
        // Две башни
        for (double towerX : new double[] {58, 242}) {
            graphics.setFill(Color.web("#2a2148"));
            graphics.fillRect(towerX - 14, 238, 28, 132);
            graphics.fillPolygon(new double[] {towerX - 18, towerX, towerX + 18}, new double[] {238, 214, 238}, 3);
            CardDrawingPrimitives.strokeRoundRect(
                    graphics,
                    towerX - 14,
                    238,
                    28,
                    132,
                    0,
                    0,
                    CardPalette.goldColor(0.4),
                    1.6
            );
            CardDrawingPrimitives.drawDot(graphics, towerX, 274, 5, CardPalette.goldColor(0.85));
            CardDrawingPrimitives.drawLine(graphics, towerX, 286, towerX, 296, 2.0, CardPalette.goldColor(0.6));
        }
        // Холмы и тропа
        CardDrawingPrimitives.fillMountain(
                graphics,
                new double[] {30, 86, 132, 184, 236, 270},
                new double[] {400, 356, 388, 360, 392, 400},
                CardPalette.rgbaColor(52, 44, 96, 0.85)
        );
        graphics.setFill(
                new LinearGradient(
                        0,
                        392,
                        0,
                        458,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#232045")),
                        new Stop(1, Color.web("#12102c"))
                )
        );
        graphics.fillRect(22, 396, 256, 68);
        graphics.setStroke(CardPalette.withAlpha(CardPalette.goldColor(0.55), 0.6));
        graphics.setLineWidth(8);
        graphics.beginPath();
        graphics.moveTo(150, 458);
        graphics.bezierCurveTo(124, 436, 178, 422, 150, 400);
        graphics.stroke();
        // Собака и волк
        MajorArcanaHelpers.drawHowlingCanid(graphics, 92, 388, 1.0, false, CardPalette.CREAM);
        MajorArcanaHelpers.drawHowlingCanid(graphics, 208, 388, 1.0, true, Color.web("#9a90b8"));
        // Озеро и рак
        graphics.setFill(CardPalette.withAlpha(CardPalette.TEAL, 0.34));
        graphics.fillOval(84, 408, 132, 46);
        CardDrawingPrimitives.drawWavyLine(
                graphics,
                96,
                432,
                204,
                432,
                5,
                24,
                CardPalette.withAlpha(CardPalette.TEAL, 0.55),
                2.0
        );
        MajorArcanaHelpers.drawCrayfish(graphics, 150, 432);
        // Звёзды
        for (double[] starData : new double[][] {{46, 108, 4}, {238, 84, 5}, {72, 178, 4}, {244, 190, 4}}) {
            CardDrawingPrimitives.drawStar(
                    graphics,
                    starData[0],
                    starData[1],
                    4,
                    starData[2],
                    starData[2] * 0.28,
                    0,
                    CardPalette.goldColor(0.55)
            );
        }
    }
}

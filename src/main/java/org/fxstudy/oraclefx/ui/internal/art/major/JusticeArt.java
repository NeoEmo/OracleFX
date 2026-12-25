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
public final class JusticeArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 250, 130, Color.web("#b79cff"), 0.26);
        // Занавес
        graphics.setFill(
                new LinearGradient(
                        0,
                        132,
                        0,
                        380,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#4c2b86")),
                        new Stop(1, Color.web("#261548"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(86, 132);
        graphics.lineTo(214, 132);
        graphics.lineTo(208, 360);
        graphics.quadraticCurveTo(150, 386, 92, 360);
        graphics.closePath();
        graphics.fill();
        for (int rayIndex = 0; rayIndex < 5; rayIndex++) {
            CardDrawingPrimitives.drawLine(
                    graphics,
                    102.0 + rayIndex * 24.0,
                    136,
                    106.0 + rayIndex * 22.0,
                    356.0 + (rayIndex == 2.0 ? 16.0 : 0.0),
                    2.0,
                    CardPalette.rgbaColor(20, 10, 50, 0.35)
            );
        }
        graphics.setStroke(CardPalette.goldColor(0.55));
        graphics.setLineWidth(2.2);
        graphics.beginPath();
        graphics.moveTo(86, 132);
        graphics.lineTo(92, 360);
        graphics.quadraticCurveTo(150, 386, 208, 360);
        graphics.lineTo(214, 132);
        graphics.stroke();
        // Колонны
        graphics.setFill(Color.web("#3a3358"));
        graphics.fillRect(50, 144, 30, 286);
        graphics.fillRect(220, 144, 30, 286);
        CardDrawingPrimitives.strokeRoundRect(graphics, 50, 144, 30, 286, 0, 0, CardPalette.goldColor(0.45), 1.6);
        CardDrawingPrimitives.strokeRoundRect(graphics, 220, 144, 30, 286, 0, 0, CardPalette.goldColor(0.45), 1.6);
        graphics.fillRoundRect(44, 134, 42, 12, 4, 4);
        graphics.fillRoundRect(214, 134, 42, 12, 4, 4);
        // Фигура
        graphics.setFill(
                new LinearGradient(
                        0,
                        212,
                        0,
                        432,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#9c334f")),
                        new Stop(1, Color.web("#4b1b3a"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(126, 214);
        graphics.lineTo(174, 214);
        graphics.bezierCurveTo(192, 282, 200, 370, 202, 430);
        graphics.lineTo(98, 430);
        graphics.bezierCurveTo(100, 370, 108, 282, 126, 214);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardPalette.goldColor(0.75));
        graphics.setLineWidth(2.6);
        graphics.strokeLine(150, 216, 150, 430);
        graphics.strokeLine(136, 262, 136, 430);
        graphics.strokeLine(164, 262, 164, 430);
        // Голова и корона
        CardDrawingPrimitives.drawDot(graphics, 150, 194, 17, CardPalette.SKIN);
        graphics.setFill(Color.web("#3a2238"));
        graphics.fillOval(131, 176, 38, 20);
        CardDrawingPrimitives.drawCrown(graphics, 150, 183, 0.85, CardPalette.goldColor(0.98), CardPalette.TEAL);
        // Меч в правой руке
        graphics.setFill(
                new LinearGradient(
                        192,
                        0,
                        204,
                        0,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#8aa8c8")),
                        new Stop(0.5, Color.web("#f7fcff")),
                        new Stop(1, Color.web("#7088ac"))
                )
        );
        graphics.fillPolygon(new double[] {193, 203, 203, 193}, new double[] {160, 172, 262, 262}, 4);
        graphics.fillPolygon(new double[] {193, 198, 203}, new double[] {160, 146, 160}, 3);
        CardDrawingPrimitives.drawLine(graphics, 181, 262, 215, 262, 6, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawLine(graphics, 198, 262, 198, 284, 5, Color.web("#6d431f"));
        CardDrawingPrimitives.drawDot(graphics, 198, 290, 6, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawLine(graphics, 184, 294, 200, 276, 7, CardPalette.SKIN);
        // Весы в левой руке
        CardDrawingPrimitives.drawLine(graphics, 104, 236, 104, 306, 3.6, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawDot(graphics, 104, 232, 6, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawLine(graphics, 66, 252, 142, 252, 3.4, CardPalette.goldColor(0.95));
        for (double panX : new double[] {66, 142}) {
            CardDrawingPrimitives.drawLine(graphics, panX, 252, panX - 14, 300, 1.6, CardPalette.goldColor(0.8));
            CardDrawingPrimitives.drawLine(graphics, panX, 252, panX + 14, 300, 1.6, CardPalette.goldColor(0.8));
            graphics.setStroke(CardPalette.goldColor(0.9));
            graphics.setLineWidth(2.4);
            graphics.strokeArc(panX - 24, 278, 48, 44, 180, 180, ArcType.OPEN);
            CardDrawingPrimitives.drawLine(graphics, panX - 24, 300, panX + 24, 300, 2.0, CardPalette.goldColor(0.75));
        }
        CardDrawingPrimitives.drawLine(graphics, 122, 262, 108, 256, 6, CardPalette.SKIN);
        // Основание
        CardDrawingPrimitives.drawLine(graphics, 52, 434, 248, 434, 2.2, CardPalette.goldColor(0.6));
    }
}

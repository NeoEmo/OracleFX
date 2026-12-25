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
public final class HermitArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 96, 300, 76, Color.web("#b9fff5"), 0.30);
        // Звёзды на тёмном небе
        for (double[] starData :
                new double[][] {{70, 116, 5}, {220, 132, 4}, {246, 210, 5}, {52, 200, 4}, {190, 102, 4}}) {
            CardDrawingPrimitives.drawStar(
                    graphics,
                    starData[0],
                    starData[1],
                    4,
                    starData[2],
                    starData[2] * 0.28,
                    0,
                    CardPalette.goldColor(0.6)
            );
        }
        // Снежная вершина
        CardDrawingPrimitives.fillMountain(
                graphics,
                new double[] {22, 96, 156, 206, 278},
                new double[] {452, 372, 404, 352, 452},
                CardPalette.rgbaColor(178, 186, 220, 0.55)
        );
        CardDrawingPrimitives.fillMountain(
                graphics,
                new double[] {78, 140, 190},
                new double[] {444, 392, 444},
                CardPalette.rgbaColor(236, 238, 250, 0.55)
        );
        // Плащ старца
        graphics.setFill(
                new LinearGradient(
                        0,
                        196,
                        0,
                        440,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#4a4f8c")),
                        new Stop(0.5, Color.web("#2c2d5e")),
                        new Stop(1, Color.web("#171736"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(150, 186);
        graphics.bezierCurveTo(112, 196, 100, 250, 88, 316);
        graphics.bezierCurveTo(80, 366, 78, 404, 76, 438);
        graphics.lineTo(222, 438);
        graphics.bezierCurveTo(220, 400, 214, 356, 206, 310);
        graphics.bezierCurveTo(196, 250, 186, 198, 150, 186);
        graphics.closePath();
        graphics.fill();
        // Складки плаща
        graphics.setStroke(CardPalette.rgbaColor(160, 170, 240, 0.22));
        graphics.setLineWidth(2.4);
        graphics.beginPath();
        graphics.moveTo(132, 270);
        graphics.quadraticCurveTo(118, 350, 112, 434);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(176, 262);
        graphics.quadraticCurveTo(190, 350, 196, 434);
        graphics.stroke();
        // Пояс
        CardDrawingPrimitives.drawLine(graphics, 106, 348, 198, 356, 3.2, CardPalette.goldColor(0.65));
        // Капюшон и лицо
        graphics.setFill(Color.web("#3c427c"));
        graphics.fillOval(118, 172, 64, 62);
        CardDrawingPrimitives.drawDot(graphics, 150, 204, 14, CardPalette.SKIN);
        graphics.setFill(Color.web("#2a2a4d"));
        graphics.fillOval(134, 186, 32, 21);
        // Борода
        graphics.setFill(Color.web("#ebe4d6"));
        graphics.beginPath();
        graphics.moveTo(136, 208);
        graphics.bezierCurveTo(134, 250, 142, 286, 150, 302);
        graphics.bezierCurveTo(158, 286, 166, 250, 164, 208);
        graphics.bezierCurveTo(158, 220, 142, 220, 136, 208);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardPalette.goldColor(0.45));
        graphics.setLineWidth(1.2);
        graphics.strokeLine(150, 226, 150, 294);
        // Рука с фонарём
        CardDrawingPrimitives.drawLine(graphics, 110, 246, 82, 286, 9, Color.web("#4a4f8c"));
        CardDrawingPrimitives.drawDot(graphics, 80, 288, 6, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 80, 292, 92, 306, 2.4, CardPalette.goldColor(0.9));
        CardDrawingPrimitives.drawGlow(graphics, 96, 324, 48, Color.web("#b9fff5"), 0.45);
        graphics.setStroke(CardPalette.goldColor(0.95));
        graphics.setLineWidth(3);
        graphics.strokeRoundRect(80, 306, 32, 40, 8, 8);
        CardDrawingPrimitives.drawLine(graphics, 80, 316, 112, 316, 2.2, CardPalette.goldColor(0.9));
        CardDrawingPrimitives.drawLine(graphics, 80, 336, 112, 336, 2.2, CardPalette.goldColor(0.9));
        CardDrawingPrimitives.drawStar(graphics, 96, 326, 6, 12, 5, 0, Color.web("#fff7d6"));
        CardDrawingPrimitives.drawDot(graphics, 96, 326, 4, CardPalette.TEAL);
        // Посох
        CardDrawingPrimitives.drawLine(graphics, 204, 188, 214, 438, 5, Color.web("#8a5f34"));
        CardDrawingPrimitives.drawLine(graphics, 200, 228, 210, 232, 6, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(
                graphics,
                210,
                232,
                208,
                438,
                4.2,
                CardPalette.withAlpha(CardPalette.goldColor(0.6), 0.7)
        );
        // Снежинки
        for (int snowflakeIndex = 0; snowflakeIndex < 7; snowflakeIndex++) {
            CardDrawingPrimitives.drawDot(
                    graphics,
                    48.0 + (snowflakeIndex * 37.0 % 210.0),
                    116.0 + (snowflakeIndex * 53.0 % 200.0),
                    2.0,
                    CardPalette.rgbaColor(230, 245, 255, 0.4)
            );
        }
    }
}

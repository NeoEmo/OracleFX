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
public final class TowerArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 220, 120, CardPalette.EMBER, 0.34);
        // Грозовые тучи
        CardDrawingPrimitives.drawCloudPuff(graphics, 72, 108, 40, CardPalette.rgbaColor(86, 70, 140, 0.55));
        CardDrawingPrimitives.drawCloudPuff(graphics, 226, 108, 40, CardPalette.rgbaColor(86, 70, 140, 0.55));
        CardDrawingPrimitives.drawCloudPuff(graphics, 150, 96, 34, CardPalette.rgbaColor(70, 56, 120, 0.55));
        // Дождь
        for (int dropIndex = 0; dropIndex < 18; dropIndex++) {
            double dropX = 34.0 + (dropIndex * 47.0 % 230.0);
            double dropY = 118.0 + (dropIndex * 29.0 % 210.0);
            CardDrawingPrimitives.drawLine(
                    graphics,
                    dropX,
                    dropY,
                    dropX - 5,
                    dropY + 16,
                    1.4,
                    CardPalette.withAlpha(CardPalette.STEEL, 0.28)
            );
        }
        // Молния
        CardDrawingPrimitives.drawGlow(graphics, 96, 128, 50, CardPalette.PALE_CREAM, 0.5);
        graphics.setStroke(CardPalette.PALE_CREAM);
        graphics.setLineWidth(5.5);
        graphics.beginPath();
        graphics.moveTo(44, 86);
        graphics.lineTo(86, 126);
        graphics.lineTo(68, 134);
        graphics.lineTo(122, 186);
        graphics.stroke();
        CardDrawingPrimitives.drawLine(graphics, 86, 126, 102, 108, 3.0, CardPalette.GLOW_YELLOW);
        // Башня
        graphics.setFill(
                new LinearGradient(
                        0,
                        170,
                        0,
                        424,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#7a709c")),
                        new Stop(0.5, Color.web("#4c456b")),
                        new Stop(1, Color.web("#2a2448"))
                )
        );
        graphics.fillRect(118, 174, 64, 250);
        CardDrawingPrimitives.strokeRoundRect(graphics, 118, 174, 64, 250, 0, 0, CardPalette.goldColor(0.5), 2.0);
        // Зубцы
        for (int merlonIndex = 0; merlonIndex < 4; merlonIndex++) {
            graphics.fillRect(112.0 + merlonIndex * 18.0, 158, 12, 18);
        }
        // Камни
        graphics.setStroke(CardPalette.rgbaColor(20, 14, 44, 0.35));
        graphics.setLineWidth(1.4);
        for (int stoneIndex = 0; stoneIndex < 7; stoneIndex++) {
            double stoneY = 208.0 + stoneIndex * 28.0;
            graphics.strokeLine(120, stoneY, 180, stoneY);
            graphics.strokeLine(138.0 + (stoneIndex % 2) * 22.0, stoneY, 138.0 + (stoneIndex % 2) * 22.0, stoneY
                    + 28.0);
        }
        // Окна с пламенем
        for (double[] windowCenter : new double[][] {{140, 268}, {140, 336}}) {
            CardDrawingPrimitives.drawGlow(graphics, windowCenter[0], windowCenter[1], 28, Color.web("#ffb057"), 0.6);
            graphics.setFill(Color.web("#ffcf6b"));
            graphics.fillRoundRect(windowCenter[0] - 9, windowCenter[1] - 16, 18, 32, 9, 9);
            CardDrawingPrimitives.drawFlame(
                    graphics,
                    windowCenter[0],
                    windowCenter[1] - 8,
                    18,
                    34,
                    CardPalette.EMBER,
                    Color.web("#fff0b0")
            );
        }
        // Дверь
        graphics.setFill(Color.web("#1a1234"));
        graphics.fillRoundRect(138, 378, 24, 46, 12, 12);
        // Пламя на крыше и справа
        CardDrawingPrimitives.drawFlame(graphics, 150, 186, 46, 76, CardPalette.EMBER, CardPalette.GLOW_YELLOW);
        CardDrawingPrimitives.drawFlame(graphics, 122, 200, 26, 46, Color.web("#ff7a4d"), CardPalette.GLOW_YELLOW);
        CardDrawingPrimitives.drawFlame(graphics, 184, 192, 32, 58, Color.web("#ff7a4d"), CardPalette.GLOW_YELLOW);
        CardDrawingPrimitives.drawFlame(graphics, 192, 300, 28, 52, CardPalette.EMBER, CardPalette.GLOW_YELLOW);
        CardDrawingPrimitives.drawFlame(graphics, 108, 270, 20, 38, CardPalette.EMBER, CardPalette.GLOW_YELLOW);
        for (int emberIndex = 0; emberIndex < 10; emberIndex++) {
            CardDrawingPrimitives.drawDot(
                    graphics,
                    106.0 + (emberIndex * 43.0 % 100.0),
                    140.0 + (emberIndex * 37.0 % 120.0),
                    2.2,
                    CardPalette.withAlpha(CardPalette.EMBER, 0.75)
            );
        }
        // Слетевшая корона
        graphics.save();
        graphics.translate(214, 124);
        graphics.rotate(28);
        CardDrawingPrimitives.drawCrown(graphics, 0, 0, 0.9, CardPalette.goldColor(0.98), CardPalette.CRIMSON);
        graphics.restore();
        // Падающие фигуры
        MajorArcanaHelpers.drawFallingFigure(graphics, 86, 230, 150, Color.web("#c94b63"));
        MajorArcanaHelpers.drawFallingFigure(graphics, 218, 262, -40, Color.web("#b9c8f2"));
        MajorArcanaHelpers.drawFallingFigure(graphics, 106, 210, 120, Color.web("#e9dcc5"));
        // Скала
        CardDrawingPrimitives.fillMountain(
                graphics,
                new double[] {30, 96, 150, 204, 270},
                new double[] {458, 412, 426, 404, 458},
                Color.web("#211a3d")
        );
        CardDrawingPrimitives.drawLine(graphics, 30, 458, 96, 412, 2.0, CardPalette.goldColor(0.35));
    }
}

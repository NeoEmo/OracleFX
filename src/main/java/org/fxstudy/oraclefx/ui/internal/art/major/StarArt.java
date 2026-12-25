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
public final class StarArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 134, 70, CardPalette.SOFT_GOLD, 0.42);
        CardDrawingPrimitives.drawStar(graphics, 150, 134, 8, 38, 15, 0, CardPalette.PALE_CREAM);
        CardDrawingPrimitives.drawStar(graphics, 150, 134, 4, 46, 6, 0, CardPalette.goldColor(0.75));
        double[][] small = {
                {78, 108, 13},
                {106, 160, 9},
                {196, 156, 10},
                {224, 106, 13},
                {88, 206, 8},
                {214, 206, 8},
                {150, 196, 7},
        };
        for (double[] starData : small) {
            CardDrawingPrimitives.drawGlow(
                    graphics,
                    starData[0],
                    starData[1],
                    starData[2] * 2.2,
                    CardPalette.SOFT_GOLD,
                    0.28
            );
            CardDrawingPrimitives.drawStar(
                    graphics,
                    starData[0],
                    starData[1],
                    8,
                    starData[2],
                    starData[2] * 0.38,
                    0,
                    starData[2] > 11 ? CardPalette.goldColor(0.95) : CardPalette.TEAL
            );
        }
        // Пруд справа
        graphics.setFill(CardPalette.withAlpha(CardPalette.TEAL, 0.30));
        graphics.fillOval(162, 372, 116, 78);
        CardDrawingPrimitives.drawWavyLine(
                graphics,
                176,
                404,
                272,
                404,
                5,
                24,
                CardPalette.withAlpha(CardPalette.TEAL, 0.65),
                2.2
        );
        CardDrawingPrimitives.drawWavyLine(
                graphics,
                186,
                424,
                266,
                424,
                4,
                24,
                CardPalette.withAlpha(CardPalette.TEAL, 0.45),
                2.0
        );
        CardDrawingPrimitives.drawRing(graphics, 222, 404, 16, CardPalette.withAlpha(CardPalette.TEAL, 0.5), 1.6);
        // Земля слева
        graphics.setFill(
                new LinearGradient(
                        0,
                        380,
                        0,
                        456,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#2f6a57")),
                        new Stop(1, Color.web("#163138"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(22, 456);
        graphics.lineTo(22, 398);
        graphics.bezierCurveTo(72, 372, 122, 392, 174, 414);
        graphics.bezierCurveTo(160, 432, 148, 446, 140, 456);
        graphics.closePath();
        graphics.fill();
        // Дерево справа с ибисом
        CardDrawingPrimitives.drawLine(graphics, 236, 396, 232, 316, 8, Color.web("#4f3b33"));
        for (double[] fruit : new double[][] {{232, 300, 24}, {212, 318, 18}, {250, 320, 18}}) {
            CardDrawingPrimitives.drawDot(
                    graphics,
                    fruit[0],
                    fruit[1],
                    fruit[2],
                    CardPalette.rgbaColor(36, 92, 74, 0.85)
            );
        }
        // Ибис
        graphics.setFill(CardPalette.IVORY);
        graphics.fillOval(216, 284, 26, 14);
        CardDrawingPrimitives.drawDot(graphics, 240, 282, 7, CardPalette.IVORY);
        CardDrawingPrimitives.drawLine(graphics, 245, 281, 262, 292, 3.0, Color.web("#e6a85c"));
        CardDrawingPrimitives.drawLine(graphics, 226, 298, 226, 310, 1.8, Color.web("#d9a34c"));
        CardDrawingPrimitives.drawLine(graphics, 232, 298, 232, 310, 1.8, Color.web("#d9a34c"));
        CardDrawingPrimitives.drawLeaf(graphics, 222, 288, 15, 190, CardPalette.rgbaColor(240, 240, 255, 0.7));
        // Коленопреклонённая женщина
        // Ноги
        CardDrawingPrimitives.drawLine(graphics, 146, 350, 92, 388, 12, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 92, 388, 128, 414, 11, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 150, 350, 180, 384, 12, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 180, 384, 192, 414, 11, CardPalette.SKIN);
        // Торс
        graphics.setFill(
                new LinearGradient(
                        0,
                        286,
                        0,
                        356,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#f6d6b8")),
                        new Stop(1, Color.web("#d9a77f"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(132, 290);
        graphics.lineTo(158, 288);
        graphics.bezierCurveTo(172, 314, 172, 340, 160, 360);
        graphics.lineTo(132, 354);
        graphics.bezierCurveTo(124, 330, 124, 308, 132, 290);
        graphics.closePath();
        graphics.fill();
        // Голова и волосы
        CardDrawingPrimitives.drawDot(graphics, 140, 270, 14, CardPalette.SKIN);
        graphics.setFill(CardPalette.WARM_GOLD);
        graphics.beginPath();
        graphics.moveTo(126, 268);
        graphics.quadraticCurveTo(128, 248, 144, 252);
        graphics.quadraticCurveTo(162, 252, 160, 276);
        graphics.quadraticCurveTo(150, 264, 142, 282);
        graphics.closePath();
        graphics.fill();
        // Руки с кувшинами
        CardDrawingPrimitives.drawLine(graphics, 136, 300, 96, 314, 8, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 96, 314, 86, 326, 7, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 156, 300, 188, 312, 8, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 188, 312, 200, 322, 7, CardPalette.SKIN);
        MajorArcanaHelpers.drawJug(graphics, 78, 324, -32);
        MajorArcanaHelpers.drawJug(graphics, 208, 322, 34);
        // Потоки воды
        graphics.setStroke(CardPalette.withAlpha(CardPalette.TEAL, 0.9));
        graphics.setLineWidth(3.6);
        graphics.beginPath();
        graphics.moveTo(72, 336);
        graphics.bezierCurveTo(60, 366, 74, 392, 66, 418);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(218, 336);
        graphics.bezierCurveTo(232, 360, 224, 384, 234, 408);
        graphics.stroke();
        for (int dotIndex = 0; dotIndex < 4; dotIndex++) {
            CardDrawingPrimitives.drawDot(
                    graphics,
                    70.0 + dotIndex * 14.0,
                    410.0 + (dotIndex % 2.0) * 10.0,
                    2.4,
                    CardPalette.withAlpha(CardPalette.TEAL, 0.85)
            );
            CardDrawingPrimitives.drawDot(
                    graphics,
                    228.0 + (dotIndex % 2.0) * 12.0,
                    388.0 + dotIndex * 12.0,
                    2.2,
                    CardPalette.withAlpha(CardPalette.TEAL, 0.8)
            );
        }
        // Травинки
        for (int grassIndex = 0; grassIndex < 5; grassIndex++) {
            CardDrawingPrimitives.drawLeaf(
                    graphics,
                    48.0 + grassIndex * 12.0,
                    444,
                    16,
                    -110,
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.65)
            );
        }
    }
}

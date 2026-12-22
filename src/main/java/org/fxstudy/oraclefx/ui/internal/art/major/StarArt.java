package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import org.fxstudy.oraclefx.ui.internal.art.CardRenderUtils;

/**
 * Иллюстрация старшего аркана.
 */
public final class StarArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 134, 70, CardRenderUtils.HEX_FFE6A6, 0.42);
        CardRenderUtils.star(graphics, 150, 134, 8, 38, 15, 0, Color.web(CardRenderUtils.HEX_FFF3C4));
        CardRenderUtils.star(graphics, 150, 134, 4, 46, 6, 0, CardRenderUtils.gold(0.75));
        double[][] small = {
                {78, 108, 13},
                {106, 160, 9},
                {196, 156, 10},
                {224, 106, 13},
                {88, 206, 8},
                {214, 206, 8},
                {150, 196, 7},
        };
        for (double[] s : small) {
            CardRenderUtils.glow(graphics, s[0], s[1], s[2] * 2.2, CardRenderUtils.HEX_FFE6A6, 0.28);
            CardRenderUtils.star(
                    graphics,
                    s[0],
                    s[1],
                    8,
                    s[2],
                    s[2] * 0.38,
                    0,
                    s[2] > 11 ? CardRenderUtils.gold(0.95) : CardRenderUtils.TEAL
            );
        }
        // Пруд справа
        graphics.setFill(CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.30));
        graphics.fillOval(162, 372, 116, 78);
        CardRenderUtils.wavyLine(
                graphics,
                176,
                404,
                272,
                404,
                5,
                24,
                CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.65),
                2.2
        );
        CardRenderUtils.wavyLine(
                graphics,
                186,
                424,
                266,
                424,
                4,
                24,
                CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.45),
                2.0
        );
        CardRenderUtils.ring(graphics, 222, 404, 16, CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.5), 1.6);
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
        CardRenderUtils.line(graphics, 236, 396, 232, 316, 8, Color.web("#4f3b33"));
        for (double[] c : new double[][] {{232, 300, 24}, {212, 318, 18}, {250, 320, 18}}) {
            CardRenderUtils.dot(graphics, c[0], c[1], c[2], CardRenderUtils.rgba(36, 92, 74, 0.85));
        }
        // Ибис
        graphics.setFill(CardRenderUtils.IVORY);
        graphics.fillOval(216, 284, 26, 14);
        CardRenderUtils.dot(graphics, 240, 282, 7, CardRenderUtils.IVORY);
        CardRenderUtils.line(graphics, 245, 281, 262, 292, 3.0, Color.web("#e6a85c"));
        CardRenderUtils.line(graphics, 226, 298, 226, 310, 1.8, Color.web("#d9a34c"));
        CardRenderUtils.line(graphics, 232, 298, 232, 310, 1.8, Color.web("#d9a34c"));
        CardRenderUtils.leaf(graphics, 222, 288, 15, 190, CardRenderUtils.rgba(240, 240, 255, 0.7));
        // Коленопреклонённая женщина
        // Ноги
        CardRenderUtils.line(graphics, 146, 350, 92, 388, 12, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 92, 388, 128, 414, 11, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 150, 350, 180, 384, 12, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 180, 384, 192, 414, 11, CardRenderUtils.SKIN);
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
        CardRenderUtils.dot(graphics, 140, 270, 14, CardRenderUtils.SKIN);
        graphics.setFill(Color.web(CardRenderUtils.HEX_E7B85C));
        graphics.beginPath();
        graphics.moveTo(126, 268);
        graphics.quadraticCurveTo(128, 248, 144, 252);
        graphics.quadraticCurveTo(162, 252, 160, 276);
        graphics.quadraticCurveTo(150, 264, 142, 282);
        graphics.closePath();
        graphics.fill();
        // Руки с кувшинами
        CardRenderUtils.line(graphics, 136, 300, 96, 314, 8, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 96, 314, 86, 326, 7, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 156, 300, 188, 312, 8, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 188, 312, 200, 322, 7, CardRenderUtils.SKIN);
        MajorArcanaHelpers.drawJug(graphics, 78, 324, -32);
        MajorArcanaHelpers.drawJug(graphics, 208, 322, 34);
        // Потоки воды
        graphics.setStroke(CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.9));
        graphics.setLineWidth(3.6);
        graphics.beginPath();
        graphics.moveTo(72, 336);
        graphics.bezierCurveTo(60, 366, 74, 392, 66, 418);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(218, 336);
        graphics.bezierCurveTo(232, 360, 224, 384, 234, 408);
        graphics.stroke();
        for (int i = 0; i < 4; i++) {
            CardRenderUtils.dot(
                    graphics,
                    70.0 + i * 14.0,
                    410.0 + (i % 2.0) * 10.0,
                    2.4,
                    CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.85)
            );
            CardRenderUtils.dot(
                    graphics,
                    228.0 + (i % 2.0) * 12.0,
                    388.0 + i * 12.0,
                    2.2,
                    CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.8)
            );
        }
        // Травинки
        for (int i = 0; i < 5; i++) {
            CardRenderUtils.leaf(
                    graphics,
                    48.0 + i * 12.0,
                    444,
                    16,
                    -110,
                    CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.65)
            );
        }
    }
}

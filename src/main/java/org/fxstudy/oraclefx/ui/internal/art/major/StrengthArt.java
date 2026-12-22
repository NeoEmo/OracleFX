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
public final class StrengthArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 260, 140, "#ffc857", 0.30);
        // Гирлянда с розами
        graphics.setStroke(CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.55));
        graphics.setLineWidth(4);
        graphics.beginPath();
        graphics.moveTo(40, 128);
        graphics.quadraticCurveTo(150, 170, 260, 128);
        graphics.stroke();
        for (int i = 0; i < 7; i++) {
            double u = i / 6.0;
            double x = 40 + 220 * u;
            double y = 128 + 4 * 21 * u * (1 - u);
            CardRenderUtils.leaf(graphics, x - 9, y, 14, 190, CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.8));
            CardRenderUtils.dot(
                    graphics,
                    x,
                    y + 2,
                    5,
                    i % 2 == 0 ? CardRenderUtils.CRIMSON : Color.web(CardRenderUtils.HEX_FFD9E2)
            );
        }
        // Женщина в светлом платье
        graphics.setFill(
                new LinearGradient(
                        0,
                        238,
                        0,
                        424,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fff4e8")),
                        new Stop(1, Color.web("#e7b8c8"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(108, 234);
        graphics.lineTo(138, 234);
        graphics.bezierCurveTo(146, 300, 158, 372, 152, 424);
        graphics.lineTo(76, 424);
        graphics.bezierCurveTo(80, 356, 88, 286, 108, 234);
        graphics.closePath();
        graphics.fill();
        // Цветочный узор на платье
        for (int i = 0; i < 4; i++) {
            CardRenderUtils.dot(
                    graphics,
                    100.0 + i * 9.0,
                    386.0 - i * 30.0,
                    4.2,
                    i % 2 == 0 ? CardRenderUtils.CRIMSON : CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.8)
            );
            CardRenderUtils.leaf(
                    graphics,
                    100.0 + i * 9.0,
                    386.0 - i * 30.0,
                    11,
                    30.0 + i * 40.0,
                    CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.65)
            );
        }
        CardRenderUtils.dot(graphics, 118, 206, 17, CardRenderUtils.SKIN);
        graphics.setFill(Color.web("#b9793f"));
        graphics.beginPath();
        graphics.moveTo(101, 208);
        graphics.quadraticCurveTo(100, 180, 118, 184);
        graphics.quadraticCurveTo(136, 180, 135, 208);
        graphics.quadraticCurveTo(128, 194, 118, 194);
        graphics.quadraticCurveTo(108, 194, 101, 208);
        graphics.closePath();
        graphics.fill();
        // Бесконечность над головой
        CardRenderUtils.glow(graphics, 118, 156, 32, "#ffc857", 0.4);
        graphics.setStroke(CardRenderUtils.gold(0.95));
        graphics.setLineWidth(3.4);
        graphics.strokeOval(88, 145, 32, 19);
        graphics.strokeOval(118, 145, 32, 19);
        // Руки к пасти льва
        CardRenderUtils.line(graphics, 130, 252, 166, 296, 7, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 130, 262, 172, 310, 7, CardRenderUtils.SKIN);
        CardRenderUtils.dot(graphics, 172, 298, 6, CardRenderUtils.SKIN);
        CardRenderUtils.dot(graphics, 176, 312, 6, CardRenderUtils.SKIN);
        // Лев
        CardRenderUtils.glow(graphics, 190, 330, 76, "#ffb347", 0.35);
        graphics.setFill(Color.web("#a96a2c"));
        graphics.fillOval(146, 356, 98, 54);
        // Лапы
        graphics.setFill(Color.web("#c88a3e"));
        graphics.fillRoundRect(154, 392, 18, 36, 9, 9);
        graphics.fillRoundRect(210, 392, 18, 36, 9, 9);
        // Хвост
        graphics.setStroke(Color.web("#c88a3e"));
        graphics.setLineWidth(6);
        graphics.beginPath();
        graphics.moveTo(240, 372);
        graphics.quadraticCurveTo(266, 360, 260, 330);
        graphics.stroke();
        CardRenderUtils.dot(graphics, 260, 326, 8, Color.web("#8a5420"));
        // Грива
        CardRenderUtils.star(graphics, 190, 328, 18, 56, 40, 8, Color.web("#d99a3e"));
        CardRenderUtils.star(graphics, 190, 328, 18, 48, 36, 0, Color.web("#b8772c"));
        CardRenderUtils.dot(graphics, 190, 328, 36, Color.web("#e2ae57"));
        // Морда
        CardRenderUtils.dot(graphics, 190, 328, 23, Color.web(CardRenderUtils.HEX_F0C878));
        CardRenderUtils.dot(graphics, 174, 320, 9, Color.web(CardRenderUtils.HEX_F0C878));
        CardRenderUtils.dot(graphics, 206, 320, 9, Color.web(CardRenderUtils.HEX_F0C878));
        CardRenderUtils.dot(graphics, 181, 322, 3, Color.web(CardRenderUtils.HEX_3A2233));
        CardRenderUtils.dot(graphics, 199, 322, 3, Color.web(CardRenderUtils.HEX_3A2233));
        graphics.setFill(Color.web(CardRenderUtils.HEX_5A3324));
        graphics.fillPolygon(new double[] {185, 195, 190}, new double[] {330, 330, 338}, 3);
        graphics.setStroke(Color.web(CardRenderUtils.HEX_5A3324));
        graphics.setLineWidth(2.2);
        graphics.beginPath();
        graphics.moveTo(190, 338);
        graphics.quadraticCurveTo(182, 346, 176, 340);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(190, 338);
        graphics.quadraticCurveTo(198, 346, 204, 340);
        graphics.stroke();
        // Розы внизу
        for (int i = 0; i < 3; i++) {
            double x = 62.0 + i * 88.0;
            CardRenderUtils.leaf(
                    graphics,
                    x,
                    430,
                    20,
                    i % 2 == 0 ? -40 : 220,
                    CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.8)
            );
            CardRenderUtils.dot(graphics, x, 424, 8, CardRenderUtils.CRIMSON);
            CardRenderUtils.dot(graphics, x - 2, 422, 3, Color.web(CardRenderUtils.HEX_FFD9E2));
        }
        CardRenderUtils.line(graphics, 40, 438, 260, 438, 1.6, CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.45));
    }
}

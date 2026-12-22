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
public final class FoolArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 216, 126, 82, CardRenderUtils.HEX_FFD166, 0.42);
        // Солнце
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6.0;
            CardRenderUtils.line(
                    graphics,
                    216 + Math.cos(a) * 32,
                    126 + Math.sin(a) * 32,
                    216 + Math.cos(a) * 44,
                    126 + Math.sin(a) * 44,
                    2.4,
                    CardRenderUtils.gold(0.55)
            );
        }
        CardRenderUtils.dot(graphics, 216, 126, 27, CardRenderUtils.gold(0.95));
        CardRenderUtils.dot(graphics, 216, 126, 20, Color.web(CardRenderUtils.HEX_FFE6A6));
        // Горы вдали
        CardRenderUtils.mountain(
                graphics,
                new double[] {22, 84, 132, 188, 250, 278},
                new double[] {336, 272, 312, 248, 300, 336},
                CardRenderUtils.rgba(96, 78, 160, 0.55)
        );
        CardRenderUtils.mountain(
                graphics,
                new double[] {60, 122, 168, 218, 278},
                new double[] {336, 286, 320, 276, 336},
                CardRenderUtils.rgba(150, 126, 220, 0.38)
        );
        // Обрыв
        graphics.setFill(
                new LinearGradient(
                        0,
                        330,
                        0,
                        460,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#3c2d63")),
                        new Stop(1, Color.web("#17102f"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(22, 336);
        graphics.lineTo(132, 328);
        graphics.lineTo(126, 372);
        graphics.lineTo(112, 400);
        graphics.lineTo(118, 440);
        graphics.lineTo(22, 456);
        graphics.closePath();
        graphics.fill();
        CardRenderUtils.line(graphics, 22, 336, 132, 328, 3, CardRenderUtils.gold(0.65));
        CardRenderUtils.line(graphics, 132, 328, 126, 372, 2.2, CardRenderUtils.gold(0.45));
        // Фигура странника
        // Плащ
        graphics.setFill(Color.web("#4b2c88"));
        graphics.beginPath();
        graphics.moveTo(116, 250);
        graphics.bezierCurveTo(96, 268, 86, 308, 82, 346);
        graphics.lineTo(118, 348);
        graphics.closePath();
        graphics.fill();
        // Ноги
        CardRenderUtils.line(graphics, 112, 330, 104, 360, 6, Color.web("#e9dcc5"));
        CardRenderUtils.line(graphics, 124, 330, 130, 356, 6, Color.web("#d6c6ad"));
        // Туника
        graphics.setFill(Color.web(CardRenderUtils.HEX_F0E6D2));
        graphics.beginPath();
        graphics.moveTo(110, 250);
        graphics.lineTo(132, 250);
        graphics.lineTo(140, 332);
        graphics.lineTo(104, 332);
        graphics.closePath();
        graphics.fill();
        // Узор на тунике
        CardRenderUtils.dot(graphics, 114, 274, 3.2, CardRenderUtils.CRIMSON);
        CardRenderUtils.dot(graphics, 124, 290, 2.6, CardRenderUtils.TEAL);
        CardRenderUtils.dot(graphics, 112, 306, 2.8, CardRenderUtils.gold(0.9));
        // Голова
        CardRenderUtils.dot(graphics, 122, 232, 16, CardRenderUtils.SKIN);
        // Волосы и колпак
        graphics.setFill(Color.web("#5a3a2a"));
        graphics.fillOval(108, 214, 28, 17);
        graphics.setFill(Color.web("#7d4fc0"));
        graphics.beginPath();
        graphics.moveTo(104, 224);
        graphics.quadraticCurveTo(122, 198, 142, 222);
        graphics.lineTo(139, 228);
        graphics.lineTo(106, 230);
        graphics.closePath();
        graphics.fill();
        CardRenderUtils.leaf(graphics, 132, 212, 22, -52, CardRenderUtils.alpha(CardRenderUtils.CRIMSON, 0.9));
        CardRenderUtils.dot(graphics, 122, 232, 2.2, Color.web(CardRenderUtils.HEX_3A2233));
        // Посох через плечо
        CardRenderUtils.line(graphics, 100, 272, 176, 212, 4, Color.web("#9a6a3a"));
        CardRenderUtils.dot(graphics, 179, 210, 13, Color.web("#3b8f8a"));
        CardRenderUtils.ring(graphics, 179, 210, 13, CardRenderUtils.gold(0.8), 2);
        CardRenderUtils.dot(graphics, 179, 210, 3.5, CardRenderUtils.gold(0.95));
        // Рука к посоху
        CardRenderUtils.line(graphics, 130, 258, 160, 230, 6, CardRenderUtils.SKIN);
        // Вторая рука с белой розой
        CardRenderUtils.line(graphics, 108, 268, 86, 288, 6, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 86, 288, 82, 274, 2.2, CardRenderUtils.EMERALD);
        CardRenderUtils.dot(graphics, 82, 268, 9, CardRenderUtils.IVORY);
        CardRenderUtils.dot(graphics, 82, 268, 4, Color.web(CardRenderUtils.HEX_FFD9E2));
        // Собачка
        graphics.setFill(CardRenderUtils.IVORY);
        graphics.fillOval(180, 350, 42, 22);
        CardRenderUtils.dot(graphics, 220, 346, 11, CardRenderUtils.IVORY);
        graphics.fillPolygon(new double[] {212, 218, 222}, new double[] {338, 326, 340}, 3);
        graphics.fillPolygon(new double[] {224, 232, 230}, new double[] {338, 328, 342}, 3);
        CardRenderUtils.line(graphics, 186, 368, 184, 386, 5, CardRenderUtils.IVORY);
        CardRenderUtils.line(graphics, 208, 368, 210, 386, 5, CardRenderUtils.IVORY);
        CardRenderUtils.line(graphics, 182, 360, 168, 350, 4, CardRenderUtils.IVORY);
        CardRenderUtils.line(graphics, 214, 362, 226, 362, 2.4, CardRenderUtils.CRIMSON);
        CardRenderUtils.dot(graphics, 225, 347, 2.2, Color.web(CardRenderUtils.HEX_2A1A33));
        // Край бездны
        CardRenderUtils.wavyLine(graphics, 150, 404, 262, 416, 7, 28, CardRenderUtils.rgba(190, 170, 250, 0.22), 2.0);
    }
}

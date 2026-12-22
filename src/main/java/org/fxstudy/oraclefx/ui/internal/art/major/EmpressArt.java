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
public final class EmpressArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 250, 140, "#ffb36b", 0.26);
        // Дальние холмы и река
        graphics.setFill(CardRenderUtils.rgba(110, 86, 170, 0.45));
        graphics.fillOval(30, 336, 130, 70);
        graphics.fillOval(150, 328, 130, 80);
        graphics.setFill(CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.40));
        graphics.beginPath();
        graphics.moveTo(196, 350);
        graphics.bezierCurveTo(176, 380, 224, 404, 182, 452);
        graphics.lineTo(244, 452);
        graphics.bezierCurveTo(268, 402, 228, 380, 232, 350);
        graphics.closePath();
        graphics.fill();
        // Пшеница по бокам
        for (int side = 0; side < 2; side++) {
            double baseX = side == 0 ? 66 : 234;
            double dir = side == 0 ? 1 : -1;
            graphics.setStroke(CardRenderUtils.gold(0.75));
            graphics.setLineWidth(2.6);
            graphics.beginPath();
            graphics.moveTo(baseX, 430);
            graphics.quadraticCurveTo(baseX + dir * 14, 340, baseX + dir * 2, 236);
            graphics.stroke();
            for (int i = 0; i < 8; i++) {
                double y = 260.0 + i * 18.0;
                double x = baseX + dir * (8 - i * 0.7);
                graphics.setFill(CardRenderUtils.gold(0.85));
                graphics.fillOval(x - 5, y - 8, 10, 15);
            }
        }
        // Трон-подушка
        graphics.setFill(Color.web("#8f2b55"));
        graphics.fillRoundRect(92, 384, 116, 36, 16, 16);
        graphics.setStroke(CardRenderUtils.gold(0.75));
        graphics.setLineWidth(2.2);
        graphics.strokeLine(98, 402, 202, 402);
        // Платье
        graphics.setFill(
                new LinearGradient(
                        0,
                        224,
                        0,
                        394,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fff2e4")),
                        new Stop(0.55, Color.web("#f4c9d8")),
                        new Stop(1, Color.web("#c98bb0"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(132, 226);
        graphics.bezierCurveTo(100, 248, 74, 330, 82, 392);
        graphics.lineTo(218, 392);
        graphics.bezierCurveTo(226, 330, 200, 248, 168, 226);
        graphics.closePath();
        graphics.fill();
        // Золотые звёзды на платье
        for (int i = 0; i < 5; i++) {
            CardRenderUtils.star(
                    graphics,
                    104.0 + i * 23.0,
                    358.0 - (i % 2.0) * 22.0,
                    4,
                    6,
                    1.6,
                    0,
                    CardRenderUtils.gold(0.65)
            );
        }
        // Голова и волосы
        CardRenderUtils.dot(graphics, 150, 192, 18, CardRenderUtils.SKIN);
        graphics.setFill(Color.web(CardRenderUtils.HEX_E7B85C));
        graphics.beginPath();
        graphics.moveTo(132, 194);
        graphics.quadraticCurveTo(130, 162, 150, 166);
        graphics.quadraticCurveTo(170, 162, 168, 194);
        graphics.quadraticCurveTo(162, 178, 150, 178);
        graphics.quadraticCurveTo(138, 178, 132, 194);
        graphics.closePath();
        graphics.fill();
        // Венец из звёзд
        for (int i = 0; i < 7; i++) {
            double a = Math.toRadians(-150.0 + i * 20.0);
            CardRenderUtils.star(
                    graphics,
                    150 + Math.cos(a) * 29,
                    176 + Math.sin(a) * 24,
                    4,
                    5.5,
                    1.4,
                    0,
                    CardRenderUtils.gold(0.95)
            );
        }
        // Скипетр
        CardRenderUtils.line(graphics, 198, 326, 198, 202, 4.2, CardRenderUtils.gold(0.9));
        CardRenderUtils.glow(graphics, 198, 196, 20, CardRenderUtils.HEX_FFD166, 0.4);
        CardRenderUtils.dot(graphics, 198, 196, 9, CardRenderUtils.gold(0.98));
        CardRenderUtils.ring(graphics, 198, 196, 12, CardRenderUtils.gold(0.6), 1.6);
        // Щит с сердцем и знаком Венеры
        graphics.setFill(CardRenderUtils.CRIMSON);
        graphics.beginPath();
        graphics.moveTo(104, 300);
        graphics.bezierCurveTo(104, 274, 78, 268, 76, 292);
        graphics.bezierCurveTo(74, 314, 96, 330, 104, 342);
        graphics.bezierCurveTo(112, 330, 134, 314, 132, 292);
        graphics.bezierCurveTo(130, 268, 104, 274, 104, 300);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardRenderUtils.gold(0.9));
        graphics.setLineWidth(2.2);
        graphics.stroke();
        CardRenderUtils.ring(graphics, 104, 298, 8, CardRenderUtils.gold(0.95), 2.4);
        CardRenderUtils.line(graphics, 104, 306, 104, 322, 2.6, CardRenderUtils.gold(0.95));
        CardRenderUtils.line(graphics, 97, 315, 111, 315, 2.6, CardRenderUtils.gold(0.95));
    }
}

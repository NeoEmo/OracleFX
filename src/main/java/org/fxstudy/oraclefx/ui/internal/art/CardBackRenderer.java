package org.fxstudy.oraclefx.ui.internal.art;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

final class CardBackRenderer {
    private CardBackRenderer() {
    }

    static void drawBack(GraphicsContext graphics) {
        graphics.setFill(
                new LinearGradient(
                        0,
                        0,
                        0,
                        CardRenderUtils.CARD_HEIGHT,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#2c1a63")),
                        new Stop(0.5, Color.web("#170d3a")),
                        new Stop(1, Color.web("#0b0620"))
                )
        );
        graphics.fillRoundRect(0, 0, CardRenderUtils.CARD_WIDTH, CardRenderUtils.CARD_HEIGHT, 22, 22);

        graphics.save();
        graphics.beginPath();
        CardRenderUtils.roundRectPath(
                graphics,
                1,
                1,
                CardRenderUtils.CARD_WIDTH - 2,
                CardRenderUtils.CARD_HEIGHT - 2,
                21
        );
        graphics.closePath();
        graphics.clip();
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        150,
                        260,
                        190,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, CardRenderUtils.rgba(89, 224, 210, 0.22)),
                        new Stop(0.45, CardRenderUtils.rgba(155, 123, 255, 0.20)),
                        new Stop(1, CardRenderUtils.rgba(10, 6, 26, 0.0))
                )
        );
        graphics.fillRect(0, 0, CardRenderUtils.CARD_WIDTH, CardRenderUtils.CARD_HEIGHT);
        // Узор из звёзд и ромбов
        for (int i = 0; i < 40; i++) {
            double x = 18.0 + (i * 131 % 264);
            double y = 16.0 + (i * 71 % 488);
            if (i % 4 == 0) {
                CardRenderUtils.diamond(graphics, x, y, 4, 7, CardRenderUtils.gold(0.28));
            } else {
                CardRenderUtils.star(
                        graphics,
                        x,
                        y,
                        4,
                        4.5 + (i % 3),
                        1.0,
                        0,
                        CardRenderUtils.gold(0.20 + 0.05 * (i % 3))
                );
            }
        }
        graphics.restore();

        CardRenderUtils.strokeRoundRect(
                graphics,
                7,
                7,
                CardRenderUtils.CARD_WIDTH - 14,
                CardRenderUtils.CARD_HEIGHT - 14,
                18,
                18,
                CardRenderUtils.gold(0.9),
                2.2
        );
        CardRenderUtils.strokeRoundRect(
                graphics,
                15,
                15,
                CardRenderUtils.CARD_WIDTH - 30,
                CardRenderUtils.CARD_HEIGHT - 30,
                12,
                12,
                CardRenderUtils.gold(0.38),
                1.0
        );
        CardRenderUtils.strokeRoundRect(
                graphics,
                24,
                24,
                CardRenderUtils.CARD_WIDTH - 48,
                CardRenderUtils.CARD_HEIGHT - 48,
                8,
                8,
                CardRenderUtils.gold(0.18),
                1.0
        );

        double cx = 150, cy = 260;
        // Мандала: концентрические круги, лучи и полумесяцы
        CardRenderUtils.ring(graphics, cx, cy, 112, CardRenderUtils.gold(0.55), 1.6);
        CardRenderUtils.ring(graphics, cx, cy, 104, CardRenderUtils.gold(0.25), 1.0);
        CardRenderUtils.ring(graphics, cx, cy, 78, CardRenderUtils.gold(0.70), 2.0);
        CardRenderUtils.ring(graphics, cx, cy, 70, CardRenderUtils.gold(0.28), 1.0);
        CardRenderUtils.ring(graphics, cx, cy, 40, CardRenderUtils.gold(0.45), 1.2);

        for (int i = 0; i < 16; i++) {
            double a = Math.toRadians(i * 22.5);
            double r1 = (i % 2 == 0) ? 82 : 84;
            double r2 = (i % 2 == 0) ? 102 : 98;
            CardRenderUtils.line(
                    graphics,
                    cx + Math.cos(a) * r1,
                    cy + Math.sin(a) * r1,
                    cx + Math.cos(a) * r2,
                    cy + Math.sin(a) * r2,
                    (i % 2 == 0) ? 2.0 : 1.2,
                    CardRenderUtils.gold((i % 2 == 0) ? 0.65 : 0.35)
            );
        }
        // Центральная восьмиконечная звезда
        CardRenderUtils.star(graphics, cx, cy, 8, 62, 22, 22.5, CardRenderUtils.gold(0.30));
        CardRenderUtils.star(graphics, cx, cy, 8, 52, 18, 0, CardRenderUtils.gold(0.75));
        CardRenderUtils.star(graphics, cx, cy, 4, 44, 7, 22.5, CardRenderUtils.rgba(89, 224, 210, 0.35));
        CardRenderUtils.ring(graphics, cx, cy, 18, CardRenderUtils.gold(0.85), 1.6);
        CardRenderUtils.dot(graphics, cx, cy, 6.5, CardRenderUtils.gold(0.95));
        CardRenderUtils.dot(graphics, cx, cy, 3.2, Color.web(CardRenderUtils.HEX_TEAL));
        // Полумесяцы сверху и снизу
        CardRenderUtils.crescent(graphics, cx, cy - 148, 26, -90, CardRenderUtils.gold(0.85));
        CardRenderUtils.crescent(graphics, cx, cy + 148, 26, 90, CardRenderUtils.gold(0.85));
        CardRenderUtils.star(graphics, cx, 62, 4, 10, 2.4, 0, CardRenderUtils.gold(0.8));
        CardRenderUtils.star(graphics, cx, 458, 4, 10, 2.4, 0, CardRenderUtils.gold(0.8));
        // Углы
        CardRenderUtils.star(graphics, 44, 58, 4, 9, 2.2, 0, CardRenderUtils.gold(0.55));
        CardRenderUtils.star(graphics, 256, 58, 4, 9, 2.2, 0, CardRenderUtils.gold(0.55));
        CardRenderUtils.star(graphics, 44, 462, 4, 9, 2.2, 0, CardRenderUtils.gold(0.55));
        CardRenderUtils.star(graphics, 256, 462, 4, 9, 2.2, 0, CardRenderUtils.gold(0.55));
        CardRenderUtils.diamond(graphics, 150, 38, 5, 10, CardRenderUtils.gold(0.7));
        CardRenderUtils.diamond(graphics, 150, 482, 5, 10, CardRenderUtils.gold(0.7));
    }
}

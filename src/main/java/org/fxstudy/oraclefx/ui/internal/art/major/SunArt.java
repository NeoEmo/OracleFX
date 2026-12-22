package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import org.fxstudy.oraclefx.ui.internal.art.CardRenderUtils;

/**
 * Иллюстрация старшего аркана.
 */
public final class SunArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 146, 110, CardRenderUtils.HEX_FFD166, 0.46);
        // Лучи
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            double r1 = 58;
            double r2 = (i % 2 == 0) ? 84 : 74;
            CardRenderUtils.line(
                    graphics,
                    150 + Math.cos(a) * r1,
                    146 + Math.sin(a) * r1,
                    150 + Math.cos(a) * r2,
                    146 + Math.sin(a) * r2,
                    3.2,
                    CardRenderUtils.alpha(i % 2 == 0 ? CardRenderUtils.EMBER : CardRenderUtils.gold(1), 0.75)
            );
        }
        CardRenderUtils.dot(graphics, 150, 146, 48, CardRenderUtils.gold(0.98));
        CardRenderUtils.dot(graphics, 150, 146, 41, Color.web("#fff0b8"));
        // Лицо солнца
        graphics.setStroke(Color.web("#8f5a24"));
        graphics.setLineWidth(2.6);
        graphics.strokeArc(129, 134, 16, 12, 200, 100, ArcType.OPEN);
        graphics.strokeArc(155, 134, 16, 12, 200, 100, ArcType.OPEN);
        graphics.beginPath();
        graphics.moveTo(138, 158);
        graphics.quadraticCurveTo(150, 170, 162, 158);
        graphics.stroke();
        CardRenderUtils.dot(graphics, 124, 154, 5, CardRenderUtils.rgba(255, 140, 110, 0.35));
        CardRenderUtils.dot(graphics, 176, 154, 5, CardRenderUtils.rgba(255, 140, 110, 0.35));
        // Подсолнухи
        for (int i = 0; i < 6; i++) {
            double fx = 48.0 + i * 41.0;
            double fy = 322.0 + (i % 2.0) * 12.0;
            CardRenderUtils.line(graphics, fx, 406, fx, fy, 4, CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.85));
            CardRenderUtils.leaf(
                    graphics,
                    fx,
                    fy + 30,
                    22,
                    i % 2 == 0 ? -150 : 30,
                    CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.8)
            );
            CardRenderUtils.leaf(
                    graphics,
                    fx,
                    fy + 46,
                    20,
                    i % 2 == 0 ? 30 : 150,
                    CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.7)
            );
            CardRenderUtils.star(graphics, fx, fy, 12, 18, 9, i * 11.0, CardRenderUtils.EMBER);
            CardRenderUtils.star(graphics, fx, fy, 12, 15, 8, i * 11.0 + 8.0, CardRenderUtils.gold(0.95));
            CardRenderUtils.dot(graphics, fx, fy, 8.5, Color.web("#5a3620"));
            CardRenderUtils.dot(graphics, fx - 2, fy - 2, 2.2, CardRenderUtils.gold(0.7));
        }
        // Стена
        graphics.setFill(
                new LinearGradient(
                        0,
                        366,
                        0,
                        406,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#5e568a")),
                        new Stop(1, Color.web("#3a3362"))
                )
        );
        graphics.fillRect(22, 372, 256, 34);
        graphics.setStroke(CardRenderUtils.rgba(20, 14, 44, 0.35));
        graphics.setLineWidth(1.4);
        for (int i = 0; i < 3; i++) {
            graphics.strokeLine(22, 382.0 + i * 10.0, 278, 382.0 + i * 10.0);
        }
        for (int i = 0; i < 9; i++) {
            graphics.strokeLine(48.0 + i * 28.0, 372, 48.0 + i * 28.0, 406);
        }
        // Земля
        graphics.setFill(
                new LinearGradient(
                        0,
                        406,
                        0,
                        458,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#3f7a52")),
                        new Stop(1, Color.web("#1a3b36"))
                )
        );
        graphics.fillRect(22, 406, 256, 58);
        // Белый конь
        graphics.setFill(
                new LinearGradient(
                        0,
                        328,
                        0,
                        392,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fffdf6")),
                        new Stop(1, Color.web("#d3d6ea"))
                )
        );
        graphics.fillOval(92, 330, 114, 52);
        graphics.beginPath();
        graphics.moveTo(184, 344);
        graphics.lineTo(206, 302);
        graphics.quadraticCurveTo(228, 296, 230, 316);
        graphics.lineTo(212, 352);
        graphics.closePath();
        graphics.fill();
        graphics.fillOval(206, 288, 38, 24);
        CardRenderUtils.fillTriangle(graphics, 228, 292, 240, 278, 242, 300);
        CardRenderUtils.dot(graphics, 230, 299, 2.6, Color.web(CardRenderUtils.HEX_2A1A33));
        CardRenderUtils.line(graphics, 102, 378, 96, 436, 9, Color.web("#e9eaf5"));
        CardRenderUtils.line(graphics, 128, 380, 124, 438, 9, Color.web("#dfe2f0"));
        CardRenderUtils.line(graphics, 172, 380, 178, 436, 9, Color.web("#dfe2f0"));
        CardRenderUtils.line(graphics, 194, 366, 212, 416, 9, Color.web("#d3d6ea"));
        // Грива и сбруя
        for (int i = 0; i < 5; i++) {
            CardRenderUtils.line(
                    graphics,
                    186.0 + i * 4.0,
                    334.0 - i * 6.0,
                    206.0 + i * 3.0,
                    344.0 - i * 4.0,
                    4,
                    CardRenderUtils.gold(0.85)
            );
        }
        CardRenderUtils.line(graphics, 208, 304, 226, 324, 2.4, CardRenderUtils.CRIMSON);
        CardRenderUtils.line(graphics, 222, 312, 240, 306, 2.4, CardRenderUtils.CRIMSON);
        // Ребёнок
        graphics.setFill(Color.web("#f2cfa8"));
        graphics.fillRoundRect(136, 292, 24, 48, 10, 10);
        CardRenderUtils.dot(graphics, 148, 274, 15, CardRenderUtils.SKIN);
        graphics.setFill(Color.web(CardRenderUtils.HEX_E7B85C));
        graphics.fillOval(134, 258, 28, 14);
        CardRenderUtils.line(graphics, 140, 300, 110, 288, 6, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 158, 300, 186, 286, 6, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 140, 336, 132, 370, 7, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 158, 336, 170, 368, 7, CardRenderUtils.SKIN);
        // Красное знамя
        CardRenderUtils.line(graphics, 196, 262, 200, 350, 4.2, Color.web(CardRenderUtils.HEX_3A2233));
        CardRenderUtils.glow(graphics, 226, 282, 42, "#ff8a6b", 0.25);
        graphics.setFill(CardRenderUtils.CRIMSON);
        graphics.beginPath();
        graphics.moveTo(198, 264);
        graphics.bezierCurveTo(222, 252, 246, 274, 272, 260);
        graphics.lineTo(268, 304);
        graphics.bezierCurveTo(242, 316, 222, 296, 199, 306);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardRenderUtils.gold(0.65));
        graphics.setLineWidth(1.8);
        graphics.stroke();
        CardRenderUtils.star(graphics, 234, 284, 4, 9, 2.2, 0, CardRenderUtils.gold(0.9));
    }
}

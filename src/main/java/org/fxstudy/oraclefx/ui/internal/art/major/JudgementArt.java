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
public final class JudgementArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 140, 100, "#ffe0a3", 0.36);
        CardRenderUtils.cloudPuff(graphics, 62, 156, 32, CardRenderUtils.rgba(210, 200, 245, 0.30));
        CardRenderUtils.cloudPuff(graphics, 238, 156, 32, CardRenderUtils.rgba(210, 200, 245, 0.30));
        CardRenderUtils.cloudPuff(graphics, 150, 220, 34, CardRenderUtils.rgba(210, 200, 245, 0.22));
        // Крылья ангела
        graphics.setFill(
                new LinearGradient(
                        0,
                        100,
                        0,
                        190,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fbf7ff")),
                        new Stop(1, Color.web("#b7c4f2"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(136, 150);
        graphics.bezierCurveTo(106, 100, 60, 78, 34, 98);
        graphics.bezierCurveTo(58, 108, 56, 130, 42, 146);
        graphics.bezierCurveTo(70, 146, 82, 168, 78, 184);
        graphics.bezierCurveTo(100, 174, 120, 180, 136, 166);
        graphics.closePath();
        graphics.fill();
        graphics.beginPath();
        graphics.moveTo(164, 150);
        graphics.bezierCurveTo(194, 100, 240, 78, 266, 98);
        graphics.bezierCurveTo(242, 108, 244, 130, 258, 146);
        graphics.bezierCurveTo(230, 146, 218, 168, 222, 184);
        graphics.bezierCurveTo(200, 174, 180, 180, 164, 166);
        graphics.closePath();
        graphics.fill();
        // Одеяние и голова
        graphics.setFill(
                new LinearGradient(
                        0,
                        154,
                        0,
                        250,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#dff5f2")),
                        new Stop(1, Color.web("#7fa8c9"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(132, 158);
        graphics.lineTo(168, 158);
        graphics.bezierCurveTo(182, 188, 190, 220, 192, 250);
        graphics.lineTo(108, 250);
        graphics.bezierCurveTo(110, 220, 118, 188, 132, 158);
        graphics.closePath();
        graphics.fill();
        CardRenderUtils.dot(graphics, 150, 138, 17, CardRenderUtils.SKIN);
        graphics.setFill(Color.web(CardRenderUtils.HEX_E7B85C));
        graphics.fillOval(132, 120, 36, 16);
        CardRenderUtils.ring(graphics, 150, 136, 25, CardRenderUtils.gold(0.85), 2.4);
        // Труба
        CardRenderUtils.glow(graphics, 214, 208, 44, CardRenderUtils.HEX_FFD166, 0.35);
        CardRenderUtils.line(graphics, 166, 148, 212, 194, 6, CardRenderUtils.gold(0.95));
        graphics.setFill(CardRenderUtils.gold(0.95));
        graphics.beginPath();
        graphics.moveTo(206, 188);
        graphics.lineTo(230, 212);
        graphics.lineTo(218, 226);
        graphics.lineTo(196, 202);
        graphics.closePath();
        graphics.fill();
        // Полотнище с крестом
        graphics.setFill(CardRenderUtils.IVORY);
        graphics.beginPath();
        graphics.moveTo(204, 202);
        graphics.lineTo(248, 206);
        graphics.lineTo(244, 278);
        graphics.lineTo(200, 266);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardRenderUtils.CRIMSON);
        graphics.setLineWidth(7);
        graphics.strokeLine(224, 216, 224, 260);
        graphics.strokeLine(210, 238, 238, 242);
        graphics.setStroke(CardRenderUtils.gold(0.5));
        graphics.setLineWidth(1.6);
        graphics.strokePolygon(new double[] {204, 248, 244, 200}, new double[] {202, 206, 278, 266}, 4);
        // Горы и море
        CardRenderUtils.mountain(
                graphics,
                new double[] {22, 66, 104, 142, 22},
                new double[] {330, 262, 300, 270, 330},
                CardRenderUtils.rgba(105, 90, 170, 0.75)
        );
        CardRenderUtils.mountain(
                graphics,
                new double[] {60, 118, 156, 196, 60},
                new double[] {332, 280, 306, 286, 332},
                CardRenderUtils.rgba(72, 58, 128, 0.8)
        );
        graphics.setFill(CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.22));
        graphics.fillRect(22, 322, 256, 36);
        for (int i = 0; i < 4; i++) {
            CardRenderUtils.wavyLine(
                    graphics,
                    134,
                    330.0 + i * 8.0,
                    276,
                    330.0 + i * 8.0,
                    4,
                    22,
                    CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.45 - i * 0.07),
                    2.0
            );
        }
        graphics.setFill(
                new LinearGradient(
                        0,
                        350,
                        0,
                        458,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#28224e")),
                        new Stop(1, Color.web("#12102c"))
                )
        );
        graphics.fillRect(22, 352, 256, 112);
        // Восставшие из гробов
        for (int i = 0; i < 3; i++) {
            double cx = 80.0 + i * 70.0;
            CardRenderUtils.glow(graphics, cx, 412, 46, "#8ff7ec", 0.3);
            // Гроб
            graphics.setFill(Color.web("#3a335a"));
            graphics.fillRoundRect(cx - 36, 420, 72, 28, 8, 8);
            CardRenderUtils.strokeRoundRect(graphics, cx - 36, 420, 72, 28, 8, 8, CardRenderUtils.gold(0.55), 1.8);
            graphics.setFill(Color.web("#15112c"));
            graphics.fillRoundRect(cx - 30, 424, 60, 16, 5, 5);
            // Фигура
            graphics.setFill(Color.web(i == 1 ? CardRenderUtils.HEX_F0E6D2 : "#cdbfe2"));
            graphics.beginPath();
            graphics.moveTo(cx - 12, 426);
            graphics.quadraticCurveTo(cx - 13, 392, cx, 384);
            graphics.quadraticCurveTo(cx + 13, 392, cx + 12, 426);
            graphics.closePath();
            graphics.fill();
            CardRenderUtils.dot(graphics, cx, 374, 11, CardRenderUtils.SKIN);
            CardRenderUtils.line(graphics, cx - 9, 394, cx - 26, 374, 5, CardRenderUtils.SKIN);
            CardRenderUtils.line(graphics, cx + 9, 394, cx + 26, 370, 5, CardRenderUtils.SKIN);
            CardRenderUtils.line(
                    graphics,
                    cx - 3,
                    384,
                    cx - 12,
                    372,
                    4,
                    i == 2 ? CardRenderUtils.CRIMSON : CardRenderUtils.EMERALD
            );
        }
    }
}

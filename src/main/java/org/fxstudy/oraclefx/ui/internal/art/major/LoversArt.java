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
public final class LoversArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 126, 86, "#ffb36b", 0.38);
        CardRenderUtils.cloudPuff(graphics, 66, 132, 30, CardRenderUtils.rgba(220, 210, 245, 0.20));
        CardRenderUtils.cloudPuff(graphics, 234, 132, 30, CardRenderUtils.rgba(220, 210, 245, 0.20));
        // Ангел-солнце с крыльями
        for (int i = 0; i < 14; i++) {
            double a = i * Math.PI * 2 / 14;
            CardRenderUtils.line(
                    graphics,
                    150 + Math.cos(a) * 38,
                    122 + Math.sin(a) * 38,
                    150 + Math.cos(a) * 52,
                    122 + Math.sin(a) * 52,
                    2.2,
                    CardRenderUtils.gold(0.55)
            );
        }
        graphics.setFill(CardRenderUtils.rgba(255, 245, 225, 0.9));
        graphics.beginPath();
        graphics.moveTo(132, 122);
        graphics.quadraticCurveTo(92, 76, 46, 96);
        graphics.quadraticCurveTo(78, 104, 70, 126);
        graphics.quadraticCurveTo(100, 118, 104, 142);
        graphics.quadraticCurveTo(118, 134, 132, 142);
        graphics.closePath();
        graphics.fill();
        graphics.beginPath();
        graphics.moveTo(168, 122);
        graphics.quadraticCurveTo(208, 76, 254, 96);
        graphics.quadraticCurveTo(222, 104, 230, 126);
        graphics.quadraticCurveTo(200, 118, 196, 142);
        graphics.quadraticCurveTo(182, 134, 168, 142);
        graphics.closePath();
        graphics.fill();
        CardRenderUtils.dot(graphics, 150, 122, 30, CardRenderUtils.gold(0.95));
        CardRenderUtils.dot(graphics, 150, 122, 20, CardRenderUtils.SKIN);
        graphics.setFill(CardRenderUtils.gold(0.9));
        graphics.fillOval(132, 103, 36, 18);
        CardRenderUtils.ring(graphics, 150, 122, 32, CardRenderUtils.gold(0.65), 1.8);
        CardRenderUtils.dot(graphics, 144, 121, 1.8, Color.web(CardRenderUtils.HEX_3A2233));
        CardRenderUtils.dot(graphics, 156, 121, 1.8, Color.web(CardRenderUtils.HEX_3A2233));
        CardRenderUtils.line(graphics, 146, 130, 154, 130, 1.6, Color.web("#8f4c58"));
        // Гора между людьми
        CardRenderUtils.mountain(
                graphics,
                new double[] {96, 150, 206},
                new double[] {340, 268, 340},
                CardRenderUtils.rgba(92, 72, 150, 0.75)
        );
        CardRenderUtils.mountain(
                graphics,
                new double[] {118, 150, 182},
                new double[] {310, 272, 310},
                CardRenderUtils.rgba(150, 128, 220, 0.45)
        );
        // Земля
        graphics.setFill(
                new LinearGradient(
                        0,
                        368,
                        0,
                        460,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#2c5c56")),
                        new Stop(1, Color.web("#152b30"))
                )
        );
        graphics.fillRect(22, 374, 256, 90);
        CardRenderUtils.wavyLine(
                graphics,
                22,
                384,
                278,
                384,
                6,
                34,
                CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.35),
                2.2
        );
        // Дерево слева с плодами и змеем
        CardRenderUtils.line(graphics, 62, 380, 64, 268, 9, Color.web("#6b4630"));
        for (double[] c : new double[][] {{62, 250, 27}, {42, 272, 22}, {84, 274, 22}, {62, 284, 24}}) {
            CardRenderUtils.dot(graphics, c[0], c[1], c[2], CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.72));
        }
        CardRenderUtils.wavyLine(graphics, 68, 372, 58, 278, 7, 22, CardRenderUtils.CRIMSON, 4.0);
        CardRenderUtils.dot(graphics, 58, 276, 5, CardRenderUtils.CRIMSON);
        CardRenderUtils.dot(graphics, 44, 286, 4, CardRenderUtils.CRIMSON);
        CardRenderUtils.dot(graphics, 82, 290, 4, CardRenderUtils.CRIMSON);
        // Мужчина
        graphics.setFill(Color.web("#e9ddc9"));
        graphics.fillRoundRect(86, 276, 22, 62, 8, 8);
        CardRenderUtils.line(graphics, 92, 338, 88, 382, 6, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 102, 338, 106, 382, 6, CardRenderUtils.SKIN);
        CardRenderUtils.dot(graphics, 97, 262, 13, CardRenderUtils.SKIN);
        graphics.setFill(Color.web("#4a2c2a"));
        graphics.fillOval(85, 248, 24, 13);
        CardRenderUtils.line(graphics, 106, 290, 88, 314, 6, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 86, 290, 70, 302, 6, CardRenderUtils.SKIN);
        // Женщина
        graphics.setFill(
                new LinearGradient(
                        0,
                        276,
                        0,
                        386,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web(CardRenderUtils.HEX_FFD9E2)),
                        new Stop(1, Color.web("#b46aa0"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(198, 280);
        graphics.lineTo(222, 280);
        graphics.bezierCurveTo(234, 320, 238, 360, 234, 386);
        graphics.lineTo(190, 386);
        graphics.bezierCurveTo(188, 356, 190, 316, 198, 280);
        graphics.closePath();
        graphics.fill();
        CardRenderUtils.dot(graphics, 210, 262, 13, CardRenderUtils.SKIN);
        graphics.setFill(Color.web("#d9a85c"));
        graphics.beginPath();
        graphics.moveTo(197, 262);
        graphics.quadraticCurveTo(196, 240, 210, 244);
        graphics.quadraticCurveTo(224, 240, 223, 262);
        graphics.quadraticCurveTo(216, 250, 210, 250);
        graphics.quadraticCurveTo(202, 250, 197, 262);
        graphics.closePath();
        graphics.fill();
        CardRenderUtils.line(graphics, 196, 294, 214, 318, 6, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 222, 294, 240, 302, 6, CardRenderUtils.SKIN);
        // Дерево справа (огненное)
        CardRenderUtils.line(graphics, 244, 380, 240, 268, 9, Color.web("#5c3b2c"));
        for (double[] c : new double[][] {{240, 246, 25}, {222, 270, 19}, {258, 268, 19}}) {
            CardRenderUtils.dot(graphics, c[0], c[1], c[2], CardRenderUtils.alpha(CardRenderUtils.EMBER, 0.65));
        }
        CardRenderUtils.leaf(
                graphics,
                240,
                252,
                20,
                -40,
                CardRenderUtils.alpha(Color.web(CardRenderUtils.HEX_FFD166), 0.75)
        );
        CardRenderUtils.dot(graphics, 230, 290, 4, CardRenderUtils.EMBER);
        CardRenderUtils.dot(graphics, 252, 286, 4, CardRenderUtils.EMBER);
        // Цветы
        for (int i = 0; i < 5; i++) {
            CardRenderUtils.dot(
                    graphics,
                    58.0 + i * 46.0,
                    416.0 + (i % 2.0) * 14.0,
                    4,
                    i % 2 == 0 ? CardRenderUtils.CRIMSON : CardRenderUtils.gold(0.85)
            );
        }
    }
}

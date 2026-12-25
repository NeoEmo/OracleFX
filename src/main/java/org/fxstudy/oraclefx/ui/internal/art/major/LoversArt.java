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
public final class LoversArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 126, 86, Color.web("#ffb36b"), 0.38);
        CardDrawingPrimitives.drawCloudPuff(graphics, 66, 132, 30, CardPalette.rgbaColor(220, 210, 245, 0.20));
        CardDrawingPrimitives.drawCloudPuff(graphics, 234, 132, 30, CardPalette.rgbaColor(220, 210, 245, 0.20));
        // Ангел-солнце с крыльями
        for (int rayIndex = 0; rayIndex < 14; rayIndex++) {
            double angle = rayIndex * Math.PI * 2 / 14;
            CardDrawingPrimitives.drawLine(
                    graphics,
                    150 + Math.cos(angle) * 38,
                    122 + Math.sin(angle) * 38,
                    150 + Math.cos(angle) * 52,
                    122 + Math.sin(angle) * 52,
                    2.2,
                    CardPalette.goldColor(0.55)
            );
        }
        graphics.setFill(CardPalette.rgbaColor(255, 245, 225, 0.9));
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
        CardDrawingPrimitives.drawDot(graphics, 150, 122, 30, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawDot(graphics, 150, 122, 20, CardPalette.SKIN);
        graphics.setFill(CardPalette.goldColor(0.9));
        graphics.fillOval(132, 103, 36, 18);
        CardDrawingPrimitives.drawRing(graphics, 150, 122, 32, CardPalette.goldColor(0.65), 1.8);
        CardDrawingPrimitives.drawDot(graphics, 144, 121, 1.8, CardPalette.DARK_PLUM);
        CardDrawingPrimitives.drawDot(graphics, 156, 121, 1.8, CardPalette.DARK_PLUM);
        CardDrawingPrimitives.drawLine(graphics, 146, 130, 154, 130, 1.6, Color.web("#8f4c58"));
        // Гора между людьми
        CardDrawingPrimitives.fillMountain(
                graphics,
                new double[] {96, 150, 206},
                new double[] {340, 268, 340},
                CardPalette.rgbaColor(92, 72, 150, 0.75)
        );
        CardDrawingPrimitives.fillMountain(
                graphics,
                new double[] {118, 150, 182},
                new double[] {310, 272, 310},
                CardPalette.rgbaColor(150, 128, 220, 0.45)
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
        CardDrawingPrimitives.drawWavyLine(
                graphics,
                22,
                384,
                278,
                384,
                6,
                34,
                CardPalette.withAlpha(CardPalette.EMERALD, 0.35),
                2.2
        );
        // Дерево слева с плодами и змеем
        CardDrawingPrimitives.drawLine(graphics, 62, 380, 64, 268, 9, Color.web("#6b4630"));
        for (double[] fruit : new double[][] {{62, 250, 27}, {42, 272, 22}, {84, 274, 22}, {62, 284, 24}}) {
            CardDrawingPrimitives.drawDot(
                    graphics,
                    fruit[0],
                    fruit[1],
                    fruit[2],
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.72)
            );
        }
        CardDrawingPrimitives.drawWavyLine(graphics, 68, 372, 58, 278, 7, 22, CardPalette.CRIMSON, 4.0);
        CardDrawingPrimitives.drawDot(graphics, 58, 276, 5, CardPalette.CRIMSON);
        CardDrawingPrimitives.drawDot(graphics, 44, 286, 4, CardPalette.CRIMSON);
        CardDrawingPrimitives.drawDot(graphics, 82, 290, 4, CardPalette.CRIMSON);
        // Мужчина
        graphics.setFill(Color.web("#e9ddc9"));
        graphics.fillRoundRect(86, 276, 22, 62, 8, 8);
        CardDrawingPrimitives.drawLine(graphics, 92, 338, 88, 382, 6, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 102, 338, 106, 382, 6, CardPalette.SKIN);
        CardDrawingPrimitives.drawDot(graphics, 97, 262, 13, CardPalette.SKIN);
        graphics.setFill(Color.web("#4a2c2a"));
        graphics.fillOval(85, 248, 24, 13);
        CardDrawingPrimitives.drawLine(graphics, 106, 290, 88, 314, 6, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 86, 290, 70, 302, 6, CardPalette.SKIN);
        // Женщина
        graphics.setFill(
                new LinearGradient(
                        0,
                        276,
                        0,
                        386,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, CardPalette.PALE_PINK),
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
        CardDrawingPrimitives.drawDot(graphics, 210, 262, 13, CardPalette.SKIN);
        graphics.setFill(Color.web("#d9a85c"));
        graphics.beginPath();
        graphics.moveTo(197, 262);
        graphics.quadraticCurveTo(196, 240, 210, 244);
        graphics.quadraticCurveTo(224, 240, 223, 262);
        graphics.quadraticCurveTo(216, 250, 210, 250);
        graphics.quadraticCurveTo(202, 250, 197, 262);
        graphics.closePath();
        graphics.fill();
        CardDrawingPrimitives.drawLine(graphics, 196, 294, 214, 318, 6, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 222, 294, 240, 302, 6, CardPalette.SKIN);
        // Дерево справа (огненное)
        CardDrawingPrimitives.drawLine(graphics, 244, 380, 240, 268, 9, Color.web("#5c3b2c"));
        for (double[] fruit : new double[][] {{240, 246, 25}, {222, 270, 19}, {258, 268, 19}}) {
            CardDrawingPrimitives.drawDot(
                    graphics,
                    fruit[0],
                    fruit[1],
                    fruit[2],
                    CardPalette.withAlpha(CardPalette.EMBER, 0.65)
            );
        }
        CardDrawingPrimitives.drawLeaf(
                graphics,
                240,
                252,
                20,
                -40,
                CardPalette.withAlpha(CardPalette.BRIGHT_GOLD, 0.75)
        );
        CardDrawingPrimitives.drawDot(graphics, 230, 290, 4, CardPalette.EMBER);
        CardDrawingPrimitives.drawDot(graphics, 252, 286, 4, CardPalette.EMBER);
        // Цветы
        for (int flowerIndex = 0; flowerIndex < 5; flowerIndex++) {
            CardDrawingPrimitives.drawDot(
                    graphics,
                    58.0 + flowerIndex * 46.0,
                    416.0 + (flowerIndex % 2.0) * 14.0,
                    4,
                    flowerIndex % 2 == 0 ? CardPalette.CRIMSON : CardPalette.goldColor(0.85)
            );
        }
    }
}

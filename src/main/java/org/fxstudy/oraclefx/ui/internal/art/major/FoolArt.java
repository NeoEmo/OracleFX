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
public final class FoolArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 216, 126, 82, CardPalette.BRIGHT_GOLD, 0.42);
        // Солнце
        for (int rayIndex = 0; rayIndex < 12; rayIndex++) {
            double angle = rayIndex * Math.PI / 6.0;
            CardDrawingPrimitives.drawLine(
                    graphics,
                    216 + Math.cos(angle) * 32,
                    126 + Math.sin(angle) * 32,
                    216 + Math.cos(angle) * 44,
                    126 + Math.sin(angle) * 44,
                    2.4,
                    CardPalette.goldColor(0.55)
            );
        }
        CardDrawingPrimitives.drawDot(graphics, 216, 126, 27, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawDot(graphics, 216, 126, 20, CardPalette.SOFT_GOLD);
        // Горы вдали
        CardDrawingPrimitives.fillMountain(
                graphics,
                new double[] {22, 84, 132, 188, 250, 278},
                new double[] {336, 272, 312, 248, 300, 336},
                CardPalette.rgbaColor(96, 78, 160, 0.55)
        );
        CardDrawingPrimitives.fillMountain(
                graphics,
                new double[] {60, 122, 168, 218, 278},
                new double[] {336, 286, 320, 276, 336},
                CardPalette.rgbaColor(150, 126, 220, 0.38)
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
        CardDrawingPrimitives.drawLine(graphics, 22, 336, 132, 328, 3, CardPalette.goldColor(0.65));
        CardDrawingPrimitives.drawLine(graphics, 132, 328, 126, 372, 2.2, CardPalette.goldColor(0.45));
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
        CardDrawingPrimitives.drawLine(graphics, 112, 330, 104, 360, 6, Color.web("#e9dcc5"));
        CardDrawingPrimitives.drawLine(graphics, 124, 330, 130, 356, 6, Color.web("#d6c6ad"));
        // Туника
        graphics.setFill(CardPalette.CREAM);
        graphics.beginPath();
        graphics.moveTo(110, 250);
        graphics.lineTo(132, 250);
        graphics.lineTo(140, 332);
        graphics.lineTo(104, 332);
        graphics.closePath();
        graphics.fill();
        // Узор на тунике
        CardDrawingPrimitives.drawDot(graphics, 114, 274, 3.2, CardPalette.CRIMSON);
        CardDrawingPrimitives.drawDot(graphics, 124, 290, 2.6, CardPalette.TEAL);
        CardDrawingPrimitives.drawDot(graphics, 112, 306, 2.8, CardPalette.goldColor(0.9));
        // Голова
        CardDrawingPrimitives.drawDot(graphics, 122, 232, 16, CardPalette.SKIN);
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
        CardDrawingPrimitives.drawLeaf(graphics, 132, 212, 22, -52, CardPalette.withAlpha(CardPalette.CRIMSON, 0.9));
        CardDrawingPrimitives.drawDot(graphics, 122, 232, 2.2, CardPalette.DARK_PLUM);
        // Посох через плечо
        CardDrawingPrimitives.drawLine(graphics, 100, 272, 176, 212, 4, Color.web("#9a6a3a"));
        CardDrawingPrimitives.drawDot(graphics, 179, 210, 13, Color.web("#3b8f8a"));
        CardDrawingPrimitives.drawRing(graphics, 179, 210, 13, CardPalette.goldColor(0.8), 2);
        CardDrawingPrimitives.drawDot(graphics, 179, 210, 3.5, CardPalette.goldColor(0.95));
        // Рука к посоху
        CardDrawingPrimitives.drawLine(graphics, 130, 258, 160, 230, 6, CardPalette.SKIN);
        // Вторая рука с белой розой
        CardDrawingPrimitives.drawLine(graphics, 108, 268, 86, 288, 6, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 86, 288, 82, 274, 2.2, CardPalette.EMERALD);
        CardDrawingPrimitives.drawDot(graphics, 82, 268, 9, CardPalette.IVORY);
        CardDrawingPrimitives.drawDot(graphics, 82, 268, 4, CardPalette.PALE_PINK);
        // Собачка
        graphics.setFill(CardPalette.IVORY);
        graphics.fillOval(180, 350, 42, 22);
        CardDrawingPrimitives.drawDot(graphics, 220, 346, 11, CardPalette.IVORY);
        graphics.fillPolygon(new double[] {212, 218, 222}, new double[] {338, 326, 340}, 3);
        graphics.fillPolygon(new double[] {224, 232, 230}, new double[] {338, 328, 342}, 3);
        CardDrawingPrimitives.drawLine(graphics, 186, 368, 184, 386, 5, CardPalette.IVORY);
        CardDrawingPrimitives.drawLine(graphics, 208, 368, 210, 386, 5, CardPalette.IVORY);
        CardDrawingPrimitives.drawLine(graphics, 182, 360, 168, 350, 4, CardPalette.IVORY);
        CardDrawingPrimitives.drawLine(graphics, 214, 362, 226, 362, 2.4, CardPalette.CRIMSON);
        CardDrawingPrimitives.drawDot(graphics, 225, 347, 2.2, CardPalette.DEEP_PLUM);
        // Край бездны
        CardDrawingPrimitives.drawWavyLine(
                graphics,
                150,
                404,
                262,
                416,
                7,
                28,
                CardPalette.rgbaColor(190, 170, 250, 0.22),
                2.0
        );
    }
}

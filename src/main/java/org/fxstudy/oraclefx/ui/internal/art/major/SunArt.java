package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import org.fxstudy.oraclefx.ui.internal.art.CardDrawingPrimitives;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;

/**
 * Иллюстрация старшего аркана.
 */
@Deprecated(forRemoval = true)
public final class SunArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 146, 110, CardPalette.BRIGHT_GOLD, 0.46);
        // Лучи
        for (int rayIndex = 0; rayIndex < 16; rayIndex++) {
            double angle = rayIndex * Math.PI / 8;
            double innerRadius = 58;
            double outerRadius = (rayIndex % 2 == 0) ? 84 : 74;
            CardDrawingPrimitives.drawLine(
                    graphics,
                    150 + Math.cos(angle) * innerRadius,
                    146 + Math.sin(angle) * innerRadius,
                    150 + Math.cos(angle) * outerRadius,
                    146 + Math.sin(angle) * outerRadius,
                    3.2,
                    CardPalette.withAlpha(rayIndex % 2 == 0 ? CardPalette.EMBER : CardPalette.goldColor(1), 0.75)
            );
        }
        CardDrawingPrimitives.drawDot(graphics, 150, 146, 48, CardPalette.goldColor(0.98));
        CardDrawingPrimitives.drawDot(graphics, 150, 146, 41, Color.web("#fff0b8"));
        // Лицо солнца
        graphics.setStroke(Color.web("#8f5a24"));
        graphics.setLineWidth(2.6);
        graphics.strokeArc(129, 134, 16, 12, 200, 100, ArcType.OPEN);
        graphics.strokeArc(155, 134, 16, 12, 200, 100, ArcType.OPEN);
        graphics.beginPath();
        graphics.moveTo(138, 158);
        graphics.quadraticCurveTo(150, 170, 162, 158);
        graphics.stroke();
        CardDrawingPrimitives.drawDot(graphics, 124, 154, 5, CardPalette.rgbaColor(255, 140, 110, 0.35));
        CardDrawingPrimitives.drawDot(graphics, 176, 154, 5, CardPalette.rgbaColor(255, 140, 110, 0.35));
        // Подсолнухи
        for (int flowerIndex = 0; flowerIndex < 6; flowerIndex++) {
            double flowerX = 48.0 + flowerIndex * 41.0;
            double flowerY = 322.0 + (flowerIndex % 2.0) * 12.0;
            CardDrawingPrimitives.drawLine(
                    graphics,
                    flowerX,
                    406,
                    flowerX,
                    flowerY,
                    4,
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.85)
            );
            CardDrawingPrimitives.drawLeaf(
                    graphics,
                    flowerX,
                    flowerY + 30,
                    22,
                    flowerIndex % 2 == 0 ? -150 : 30,
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.8)
            );
            CardDrawingPrimitives.drawLeaf(
                    graphics,
                    flowerX,
                    flowerY + 46,
                    20,
                    flowerIndex % 2 == 0 ? 30 : 150,
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.7)
            );
            CardDrawingPrimitives.drawStar(graphics, flowerX, flowerY, 12, 18, 9, flowerIndex * 11.0, CardPalette.EMBER);
            CardDrawingPrimitives.drawStar(
                    graphics,
                    flowerX,
                    flowerY,
                    12,
                    15,
                    8,
                    flowerIndex * 11.0 + 8.0,
                    CardPalette.goldColor(0.95)
            );
            CardDrawingPrimitives.drawDot(graphics, flowerX, flowerY, 8.5, Color.web("#5a3620"));
            CardDrawingPrimitives.drawDot(graphics, flowerX - 2, flowerY - 2, 2.2, CardPalette.goldColor(0.7));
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
        graphics.setStroke(CardPalette.rgbaColor(20, 14, 44, 0.35));
        graphics.setLineWidth(1.4);
        for (int groundLineIndex = 0; groundLineIndex < 3; groundLineIndex++) {
            graphics.strokeLine(22, 382.0 + groundLineIndex * 10.0, 278, 382.0 + groundLineIndex * 10.0);
        }
        for (int fieldLineIndex = 0; fieldLineIndex < 9; fieldLineIndex++) {
            graphics.strokeLine(48.0 + fieldLineIndex * 28.0, 372, 48.0 + fieldLineIndex * 28.0, 406);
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
        CardDrawingPrimitives.fillTriangle(graphics, 228, 292, 240, 278, 242, 300);
        CardDrawingPrimitives.drawDot(graphics, 230, 299, 2.6, CardPalette.DEEP_PLUM);
        CardDrawingPrimitives.drawLine(graphics, 102, 378, 96, 436, 9, Color.web("#e9eaf5"));
        CardDrawingPrimitives.drawLine(graphics, 128, 380, 124, 438, 9, Color.web("#dfe2f0"));
        CardDrawingPrimitives.drawLine(graphics, 172, 380, 178, 436, 9, Color.web("#dfe2f0"));
        CardDrawingPrimitives.drawLine(graphics, 194, 366, 212, 416, 9, Color.web("#d3d6ea"));
        // Грива и сбруя
        for (int maneIndex = 0; maneIndex < 5; maneIndex++) {
            CardDrawingPrimitives.drawLine(
                    graphics,
                    186.0 + maneIndex * 4.0,
                    334.0 - maneIndex * 6.0,
                    206.0 + maneIndex * 3.0,
                    344.0 - maneIndex * 4.0,
                    4,
                    CardPalette.goldColor(0.85)
            );
        }
        CardDrawingPrimitives.drawLine(graphics, 208, 304, 226, 324, 2.4, CardPalette.CRIMSON);
        CardDrawingPrimitives.drawLine(graphics, 222, 312, 240, 306, 2.4, CardPalette.CRIMSON);
        // Ребёнок
        graphics.setFill(Color.web("#f2cfa8"));
        graphics.fillRoundRect(136, 292, 24, 48, 10, 10);
        CardDrawingPrimitives.drawDot(graphics, 148, 274, 15, CardPalette.SKIN);
        graphics.setFill(CardPalette.WARM_GOLD);
        graphics.fillOval(134, 258, 28, 14);
        CardDrawingPrimitives.drawLine(graphics, 140, 300, 110, 288, 6, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 158, 300, 186, 286, 6, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 140, 336, 132, 370, 7, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 158, 336, 170, 368, 7, CardPalette.SKIN);
        // Красное знамя
        CardDrawingPrimitives.drawLine(graphics, 196, 262, 200, 350, 4.2, CardPalette.DARK_PLUM);
        CardDrawingPrimitives.drawGlow(graphics, 226, 282, 42, Color.web("#ff8a6b"), 0.25);
        graphics.setFill(CardPalette.CRIMSON);
        graphics.beginPath();
        graphics.moveTo(198, 264);
        graphics.bezierCurveTo(222, 252, 246, 274, 272, 260);
        graphics.lineTo(268, 304);
        graphics.bezierCurveTo(242, 316, 222, 296, 199, 306);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardPalette.goldColor(0.65));
        graphics.setLineWidth(1.8);
        graphics.stroke();
        CardDrawingPrimitives.drawStar(graphics, 234, 284, 4, 9, 2.2, 0, CardPalette.goldColor(0.9));
    }
}

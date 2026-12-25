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
public final class HangedManArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 320, 110, Color.web("#7fe3d4"), 0.24);
        // Дерево
        CardDrawingPrimitives.drawLine(graphics, 150, 112, 150, 446, 16, CardPalette.DARK_BROWN);
        CardDrawingPrimitives.drawLine(graphics, 150, 112, 150, 446, 4, CardPalette.rgbaColor(190, 140, 86, 0.45));
        CardDrawingPrimitives.drawLine(graphics, 72, 124, 228, 124, 14, CardPalette.DARK_BROWN);
        CardDrawingPrimitives.drawLine(graphics, 72, 124, 228, 124, 3.2, CardPalette.rgbaColor(190, 140, 86, 0.4));
        graphics.setFill(Color.web("#2f5a44"));
        graphics.fillOval(136, 432, 28, 12);
        // Листва на балке
        for (int leafIndex = 0; leafIndex < 5; leafIndex++) {
            CardDrawingPrimitives.drawLeaf(
                    graphics,
                    74.0 + leafIndex * 6.0,
                    116,
                    20,
                    -130.0 - leafIndex * 16.0,
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.75)
            );
            CardDrawingPrimitives.drawLeaf(
                    graphics,
                    226.0 - leafIndex * 6.0,
                    116,
                    20,
                    130.0 + leafIndex * 16.0,
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.75)
            );
        }
        for (int leafIndex = 0; leafIndex < 4; leafIndex++) {
            CardDrawingPrimitives.drawLeaf(
                    graphics,
                    150,
                    190.0 + leafIndex * 34.0,
                    18,
                    150.0 + (leafIndex % 2.0) * 40.0,
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.55)
            );
        }
        // Веревка и поднятая нога
        CardDrawingPrimitives.drawLine(graphics, 178, 132, 178, 164, 4, Color.web("#d9b37a"));
        CardDrawingPrimitives.drawLine(graphics, 178, 164, 166, 232, 10, Color.web("#5a8fbe"));
        CardDrawingPrimitives.drawLine(graphics, 172, 166, 168, 180, 7, CardPalette.SKIN);
        // Согнутая вторая нога
        CardDrawingPrimitives.drawLine(graphics, 166, 232, 122, 246, 9, Color.web("#5a8fbe"));
        CardDrawingPrimitives.drawLine(graphics, 122, 246, 166, 276, 9, Color.web("#4f7fae"));
        CardDrawingPrimitives.drawDot(graphics, 170, 280, 7, CardPalette.SKIN);
        // Торс в тунике
        graphics.setFill(
                new LinearGradient(
                        0,
                        232,
                        0,
                        316,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#4f95c4")),
                        new Stop(1, Color.web("#2b4f88"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(152, 230);
        graphics.lineTo(188, 236);
        graphics.bezierCurveTo(190, 270, 194, 296, 190, 318);
        graphics.lineTo(136, 312);
        graphics.bezierCurveTo(140, 286, 140, 258, 152, 230);
        graphics.closePath();
        graphics.fill();
        CardDrawingPrimitives.drawLine(graphics, 144, 244, 186, 250, 3.2, CardPalette.goldColor(0.7));
        // Сложенные за спиной руки
        CardDrawingPrimitives.drawLine(graphics, 138, 308, 108, 330, 7, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 108, 330, 142, 350, 7, CardPalette.SKIN);
        // Голова и ореол
        CardDrawingPrimitives.drawGlow(graphics, 150, 348, 52, CardPalette.SOFT_GOLD, 0.36);
        CardDrawingPrimitives.drawRing(graphics, 150, 348, 34, CardPalette.goldColor(0.85), 2.6);
        CardDrawingPrimitives.drawDot(graphics, 150, 348, 21, CardPalette.SKIN);
        graphics.setFill(Color.web("#c98d4e"));
        graphics.beginPath();
        graphics.moveTo(129, 348);
        graphics.quadraticCurveTo(126, 324, 150, 326);
        graphics.quadraticCurveTo(174, 324, 171, 348);
        graphics.quadraticCurveTo(162, 336, 150, 336);
        graphics.quadraticCurveTo(138, 336, 129, 348);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(Color.web("#5c3345"));
        graphics.setLineWidth(1.8);
        graphics.strokeArc(136, 344, 11, 8, 20, 140, ArcType.OPEN);
        graphics.strokeArc(153, 344, 11, 8, 20, 140, ArcType.OPEN);
        CardDrawingPrimitives.drawLine(graphics, 144, 361, 156, 361, 1.8, Color.web("#8f4c58"));
        // Кошель на балке
        CardDrawingPrimitives.drawLine(graphics, 208, 130, 208, 148, 2.0, CardPalette.goldColor(0.7));
        graphics.setFill(Color.web("#4d3a86"));
        graphics.fillRoundRect(198, 148, 20, 24, 8, 8);
        CardDrawingPrimitives.drawDot(graphics, 208, 158, 3.4, CardPalette.TEAL);
    }
}

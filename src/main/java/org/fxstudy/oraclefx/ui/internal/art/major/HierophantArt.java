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
public final class HierophantArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 250, 130, Color.web("#d9a94f"), 0.28);
        // Колонны
        graphics.setFill(Color.web("#39335a"));
        graphics.fillRect(54, 138, 30, 290);
        graphics.fillRect(216, 138, 30, 290);
        CardDrawingPrimitives.strokeRoundRect(graphics, 54, 138, 30, 290, 0, 0, CardPalette.goldColor(0.45), 1.6);
        CardDrawingPrimitives.strokeRoundRect(graphics, 216, 138, 30, 290, 0, 0, CardPalette.goldColor(0.45), 1.6);
        graphics.fillRoundRect(48, 128, 42, 12, 4, 4);
        graphics.fillRoundRect(210, 128, 42, 12, 4, 4);
        // Мантия
        graphics.setFill(
                new LinearGradient(
                        0,
                        212,
                        0,
                        434,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#9c334c")),
                        new Stop(1, Color.web("#57182f"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(126, 214);
        graphics.lineTo(174, 214);
        graphics.bezierCurveTo(194, 270, 204, 360, 204, 434);
        graphics.lineTo(96, 434);
        graphics.bezierCurveTo(96, 360, 106, 270, 126, 214);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardPalette.goldColor(0.75));
        graphics.setLineWidth(3);
        graphics.strokeLine(150, 218, 150, 430);
        graphics.strokeLine(136, 260, 136, 430);
        graphics.strokeLine(164, 260, 164, 430);
        // Голова и борода
        CardDrawingPrimitives.drawDot(graphics, 150, 190, 17, CardPalette.SKIN);
        graphics.setFill(Color.web("#ebe0cc"));
        graphics.beginPath();
        graphics.moveTo(135, 198);
        graphics.bezierCurveTo(136, 232, 144, 254, 150, 260);
        graphics.bezierCurveTo(156, 254, 164, 232, 165, 198);
        graphics.bezierCurveTo(158, 208, 142, 208, 135, 198);
        graphics.closePath();
        graphics.fill();
        // Тройная корона
        for (int tierIndex = 0; tierIndex < 3; tierIndex++) {
            double tierY = 178.0 - tierIndex * 13.0;
            double tierHalfWidth = 20.0 - tierIndex * 2.0;
            graphics.setFill(CardPalette.goldColor(0.98));
            graphics.fillRoundRect(150 - tierHalfWidth, tierY - 5, tierHalfWidth * 2, 8, 4, 4);
            CardDrawingPrimitives.drawDot(graphics, 150, tierY - 1, 2.4, CardPalette.TEAL);
            CardDrawingPrimitives.drawDot(graphics, 150 - tierHalfWidth + 3, tierY - 1, 2, CardPalette.CRIMSON);
            CardDrawingPrimitives.drawDot(graphics, 150 + tierHalfWidth - 3, tierY - 1, 2, CardPalette.CRIMSON);
        }
        CardDrawingPrimitives.drawDot(graphics, 150, 134, 4, CardPalette.goldColor(0.98));
        CardDrawingPrimitives.drawLine(graphics, 150, 126, 150, 142, 2.6, CardPalette.goldColor(0.95));
        // Благословляющая рука
        CardDrawingPrimitives.drawLine(graphics, 124, 228, 108, 246, 8, Color.web("#7c2740"));
        CardDrawingPrimitives.drawLine(graphics, 108, 246, 102, 234, 6, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 102, 236, 98, 218, 4.2, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 106, 236, 106, 220, 4.2, CardPalette.SKIN);
        // Посох с тройным крестом
        CardDrawingPrimitives.drawLine(graphics, 196, 154, 196, 434, 5, CardPalette.goldColor(0.92));
        CardDrawingPrimitives.drawLine(graphics, 184, 178, 208, 178, 3.6, CardPalette.goldColor(0.92));
        CardDrawingPrimitives.drawLine(graphics, 178, 210, 214, 210, 3.6, CardPalette.goldColor(0.92));
        CardDrawingPrimitives.drawLine(graphics, 172, 242, 220, 242, 3.6, CardPalette.goldColor(0.92));
        // Послушники
        for (int acolyteIndex = 0; acolyteIndex < 2; acolyteIndex++) {
            double acolyteX = acolyteIndex == 0 ? 98 : 202;
            graphics.setFill(Color.web(acolyteIndex == 0 ? "#d9d2ef" : "#cfc6ea"));
            graphics.beginPath();
            graphics.moveTo(acolyteX - 14, 426);
            graphics.quadraticCurveTo(acolyteX - 16, 386, acolyteX, 378);
            graphics.quadraticCurveTo(acolyteX + 16, 386, acolyteX + 14, 426);
            graphics.closePath();
            graphics.fill();
            CardDrawingPrimitives.drawDot(graphics, acolyteX, 370, 10, CardPalette.SKIN);
            graphics.setFill(Color.web("#3a2a4f"));
            graphics.fillOval(acolyteX - 11, 360, 22, 10);
            // Тонзура
            CardDrawingPrimitives.drawDot(graphics, acolyteX, 361, 3.4, CardPalette.SKIN);
            // Срезанная макушка
            CardDrawingPrimitives.drawDot(graphics, acolyteX, 357, 2.2, CardPalette.goldColor(0.75));
        }
        // Ключи
        CardDrawingPrimitives.drawLine(graphics, 122, 416, 178, 442, 3.4, CardPalette.goldColor(0.92));
        CardDrawingPrimitives.drawLine(graphics, 178, 416, 122, 442, 3.4, CardPalette.goldColor(0.92));
        CardDrawingPrimitives.drawRing(graphics, 116, 412, 7, CardPalette.goldColor(0.92), 3);
        CardDrawingPrimitives.drawRing(graphics, 184, 412, 7, CardPalette.goldColor(0.92), 3);
    }
}

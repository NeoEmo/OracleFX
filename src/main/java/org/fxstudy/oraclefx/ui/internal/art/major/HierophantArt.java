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
public final class HierophantArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 250, 130, "#d9a94f", 0.28);
        // Колонны
        graphics.setFill(Color.web("#39335a"));
        graphics.fillRect(54, 138, 30, 290);
        graphics.fillRect(216, 138, 30, 290);
        CardRenderUtils.strokeRoundRect(graphics, 54, 138, 30, 290, 0, 0, CardRenderUtils.gold(0.45), 1.6);
        CardRenderUtils.strokeRoundRect(graphics, 216, 138, 30, 290, 0, 0, CardRenderUtils.gold(0.45), 1.6);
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
        graphics.setStroke(CardRenderUtils.gold(0.75));
        graphics.setLineWidth(3);
        graphics.strokeLine(150, 218, 150, 430);
        graphics.strokeLine(136, 260, 136, 430);
        graphics.strokeLine(164, 260, 164, 430);
        // Голова и борода
        CardRenderUtils.dot(graphics, 150, 190, 17, CardRenderUtils.SKIN);
        graphics.setFill(Color.web("#ebe0cc"));
        graphics.beginPath();
        graphics.moveTo(135, 198);
        graphics.bezierCurveTo(136, 232, 144, 254, 150, 260);
        graphics.bezierCurveTo(156, 254, 164, 232, 165, 198);
        graphics.bezierCurveTo(158, 208, 142, 208, 135, 198);
        graphics.closePath();
        graphics.fill();
        // Тройная корона
        for (int i = 0; i < 3; i++) {
            double y = 178.0 - i * 13.0;
            double w = 20.0 - i * 2.0;
            graphics.setFill(CardRenderUtils.gold(0.98));
            graphics.fillRoundRect(150 - w, y - 5, w * 2, 8, 4, 4);
            CardRenderUtils.dot(graphics, 150, y - 1, 2.4, CardRenderUtils.TEAL);
            CardRenderUtils.dot(graphics, 150 - w + 3, y - 1, 2, CardRenderUtils.CRIMSON);
            CardRenderUtils.dot(graphics, 150 + w - 3, y - 1, 2, CardRenderUtils.CRIMSON);
        }
        CardRenderUtils.dot(graphics, 150, 134, 4, CardRenderUtils.gold(0.98));
        CardRenderUtils.line(graphics, 150, 126, 150, 142, 2.6, CardRenderUtils.gold(0.95));
        // Благословляющая рука
        CardRenderUtils.line(graphics, 124, 228, 108, 246, 8, Color.web("#7c2740"));
        CardRenderUtils.line(graphics, 108, 246, 102, 234, 6, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 102, 236, 98, 218, 4.2, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 106, 236, 106, 220, 4.2, CardRenderUtils.SKIN);
        // Посох с тройным крестом
        CardRenderUtils.line(graphics, 196, 154, 196, 434, 5, CardRenderUtils.gold(0.92));
        CardRenderUtils.line(graphics, 184, 178, 208, 178, 3.6, CardRenderUtils.gold(0.92));
        CardRenderUtils.line(graphics, 178, 210, 214, 210, 3.6, CardRenderUtils.gold(0.92));
        CardRenderUtils.line(graphics, 172, 242, 220, 242, 3.6, CardRenderUtils.gold(0.92));
        // Послушники
        for (int side = 0; side < 2; side++) {
            double x = side == 0 ? 98 : 202;
            graphics.setFill(Color.web(side == 0 ? "#d9d2ef" : "#cfc6ea"));
            graphics.beginPath();
            graphics.moveTo(x - 14, 426);
            graphics.quadraticCurveTo(x - 16, 386, x, 378);
            graphics.quadraticCurveTo(x + 16, 386, x + 14, 426);
            graphics.closePath();
            graphics.fill();
            CardRenderUtils.dot(graphics, x, 370, 10, CardRenderUtils.SKIN);
            graphics.setFill(Color.web("#3a2a4f"));
            graphics.fillOval(x - 11, 360, 22, 10);
            // Тонзура
            CardRenderUtils.dot(graphics, x, 361, 3.4, CardRenderUtils.SKIN);
            // Срезанная макушка
            CardRenderUtils.dot(graphics, x, 357, 2.2, CardRenderUtils.gold(0.75));
        }
        // Ключи
        CardRenderUtils.line(graphics, 122, 416, 178, 442, 3.4, CardRenderUtils.gold(0.92));
        CardRenderUtils.line(graphics, 178, 416, 122, 442, 3.4, CardRenderUtils.gold(0.92));
        CardRenderUtils.ring(graphics, 116, 412, 7, CardRenderUtils.gold(0.92), 3);
        CardRenderUtils.ring(graphics, 184, 412, 7, CardRenderUtils.gold(0.92), 3);
    }
}

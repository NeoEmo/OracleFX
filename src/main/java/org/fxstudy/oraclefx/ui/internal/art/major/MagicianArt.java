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
public final class MagicianArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 202, 120, CardRenderUtils.HEX_TEAL, 0.26);
        // Гирлянда из роз сверху
        graphics.setStroke(CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.55));
        graphics.setLineWidth(4);
        graphics.beginPath();
        graphics.moveTo(44, 100);
        graphics.quadraticCurveTo(150, 140, 256, 100);
        graphics.stroke();
        for (int i = 0; i < 9; i++) {
            double u = i / 8.0;
            double x = 44 + 212 * u;
            double y = 100 + 4 * 20 * u * (1 - u);
            CardRenderUtils.leaf(
                    graphics,
                    x - 10,
                    y,
                    14,
                    200.0 + (i % 2.0) * 40.0,
                    CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.8)
            );
            CardRenderUtils.dot(
                    graphics,
                    x,
                    y + 2,
                    4.2,
                    i % 2 == 0 ? CardRenderUtils.CRIMSON : Color.web(CardRenderUtils.HEX_FFD9E2)
            );
        }
        // Знак бесконечности
        CardRenderUtils.glow(graphics, 150, 112, 44, CardRenderUtils.HEX_TEAL, 0.35);
        graphics.setStroke(CardRenderUtils.TEAL);
        graphics.setLineWidth(4.2);
        graphics.strokeOval(104, 100, 48, 24);
        graphics.strokeOval(148, 100, 48, 24);
        // Стол
        graphics.setFill(Color.web("#2a1650"));
        graphics.fillOval(64, 350, 172, 34);
        graphics.setStroke(CardRenderUtils.gold(0.8));
        graphics.setLineWidth(2.4);
        graphics.strokeOval(64, 350, 172, 34);
        CardRenderUtils.line(graphics, 84, 372, 80, 430, 7, Color.web("#1a0f38"));
        CardRenderUtils.line(graphics, 216, 372, 220, 430, 7, Color.web("#1a0f38"));
        // Мантия
        graphics.setFill(
                new LinearGradient(
                        0,
                        206,
                        0,
                        368,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#f7f0e2")),
                        new Stop(1, Color.web("#b9a8dc"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(128, 210);
        graphics.lineTo(172, 210);
        graphics.bezierCurveTo(188, 250, 198, 310, 208, 360);
        graphics.lineTo(92, 360);
        graphics.bezierCurveTo(102, 310, 112, 250, 128, 210);
        graphics.closePath();
        graphics.fill();
        // Лента-пояс
        graphics.setStroke(CardRenderUtils.CRIMSON);
        graphics.setLineWidth(6);
        graphics.strokeLine(118, 262, 182, 330);
        graphics.strokeLine(182, 262, 118, 330);
        // Голова
        CardRenderUtils.dot(graphics, 150, 182, 18, CardRenderUtils.SKIN);
        graphics.setFill(Color.web("#2b1730"));
        graphics.beginPath();
        graphics.moveTo(132, 180);
        graphics.quadraticCurveTo(150, 154, 168, 180);
        graphics.quadraticCurveTo(152, 168, 132, 180);
        graphics.closePath();
        graphics.fill();
        // Поднятая рука с жезлом
        CardRenderUtils.line(graphics, 128, 222, 108, 188, 7, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 108, 188, 102, 166, 7, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 102, 162, 102, 124, 5, CardRenderUtils.gold(0.95));
        CardRenderUtils.leaf(graphics, 102, 136, 15, -60, CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.9));
        CardRenderUtils.leaf(graphics, 102, 136, 15, 200, CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.9));
        CardRenderUtils.dot(graphics, 102, 122, 3.5, CardRenderUtils.TEAL);
        // Указующая рука
        CardRenderUtils.line(graphics, 172, 224, 194, 292, 7, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 194, 292, 186, 334, 6, CardRenderUtils.SKIN);
        // Предметы на столе
        CardRenderUtils.cupIcon(graphics, 98, 333, 7.0);
        CardRenderUtils.pentacleIcon(graphics, 126, 346, 9.5, 0.8);
        CardRenderUtils.swordIcon(graphics, 154, 338, 46, 0, 0.55);
        CardRenderUtils.wandIcon(graphics, 184, 342, 42, 24, 0.55);
    }
}

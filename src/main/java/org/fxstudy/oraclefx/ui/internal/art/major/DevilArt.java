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
public final class DevilArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 250, 140, "#e0607a", 0.30);
        // Крылья
        graphics.setFill(CardRenderUtils.rgba(42, 20, 58, 0.92));
        graphics.beginPath();
        graphics.moveTo(136, 238);
        graphics.bezierCurveTo(104, 196, 58, 150, 28, 168);
        graphics.bezierCurveTo(46, 188, 30, 208, 48, 226);
        graphics.bezierCurveTo(34, 244, 52, 266, 72, 272);
        graphics.bezierCurveTo(70, 292, 96, 306, 118, 292);
        graphics.closePath();
        graphics.fill();
        graphics.beginPath();
        graphics.moveTo(164, 238);
        graphics.bezierCurveTo(196, 196, 242, 150, 272, 168);
        graphics.bezierCurveTo(254, 188, 270, 208, 252, 226);
        graphics.bezierCurveTo(266, 244, 248, 266, 228, 272);
        graphics.bezierCurveTo(230, 292, 204, 306, 182, 292);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardRenderUtils.alpha(CardRenderUtils.VIOLET, 0.4));
        graphics.setLineWidth(1.6);
        graphics.strokeArc(48, 190, 62, 70, 190, 70, ArcType.OPEN);
        graphics.strokeArc(190, 190, 62, 70, 280, 70, ArcType.OPEN);
        // Тело
        graphics.setFill(
                new LinearGradient(
                        0,
                        232,
                        0,
                        346,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#3a1b4e")),
                        new Stop(1, Color.web("#170b28"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(118, 238);
        graphics.lineTo(182, 238);
        graphics.bezierCurveTo(196, 280, 190, 318, 176, 344);
        graphics.lineTo(124, 344);
        graphics.bezierCurveTo(110, 318, 104, 280, 118, 238);
        graphics.closePath();
        graphics.fill();
        // Руки
        CardRenderUtils.line(graphics, 122, 252, 98, 300, 10, Color.web("#2c163e"));
        CardRenderUtils.line(graphics, 98, 300, 88, 334, 8, Color.web("#5a3448"));
        CardRenderUtils.line(graphics, 178, 252, 204, 288, 10, Color.web("#2c163e"));
        CardRenderUtils.line(graphics, 204, 288, 212, 268, 8, Color.web("#5a3448"));
        // Факел в левой руке
        CardRenderUtils.line(graphics, 88, 332, 74, 366, 5, Color.web(CardRenderUtils.HEX_6B4A2F));
        CardRenderUtils.glow(graphics, 72, 372, 34, CardRenderUtils.HEX_EMBER, 0.5);
        CardRenderUtils.flameShape(
                graphics,
                72,
                384,
                22,
                38,
                CardRenderUtils.EMBER,
                Color.web(CardRenderUtils.HEX_FFE08A)
        );
        // Голова козла
        CardRenderUtils.dot(graphics, 150, 186, 28, Color.web("#4a2a4a"));
        graphics.setFill(Color.web("#5e3658"));
        graphics.fillOval(130, 196, 40, 26);
        // Рога
        graphics.setStroke(CardRenderUtils.gold(0.95));
        graphics.setLineWidth(5);
        graphics.beginPath();
        graphics.moveTo(134, 166);
        graphics.bezierCurveTo(118, 136, 124, 108, 148, 104);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(166, 166);
        graphics.bezierCurveTo(182, 136, 176, 108, 152, 104);
        graphics.stroke();
        // Уши
        graphics.setFill(Color.web("#4a2a4a"));
        graphics.fillPolygon(new double[] {124, 102, 126}, new double[] {184, 172, 198}, 3);
        graphics.fillPolygon(new double[] {176, 198, 174}, new double[] {184, 172, 198}, 3);
        // Перевёрнутая пентаграмма на лбу
        CardRenderUtils.ring(graphics, 150, 180, 13, CardRenderUtils.gold(0.9), 1.8);
        CardRenderUtils.star(graphics, 150, 180, 5, 12, 5, 180, CardRenderUtils.gold(0.95));
        // Глаза и морда
        CardRenderUtils.dot(graphics, 139, 190, 3.8, Color.web("#ff7a59"));
        CardRenderUtils.dot(graphics, 161, 190, 3.8, Color.web("#ff7a59"));
        CardRenderUtils.dot(graphics, 145, 208, 2.2, Color.web(CardRenderUtils.HEX_2A1424));
        CardRenderUtils.dot(graphics, 155, 208, 2.2, Color.web(CardRenderUtils.HEX_2A1424));
        CardRenderUtils.line(graphics, 144, 216, 156, 216, 1.8, Color.web(CardRenderUtils.HEX_2A1424));
        // Постамент
        graphics.setFill(Color.web("#241436"));
        graphics.fillRoundRect(114, 344, 72, 60, 10, 10);
        CardRenderUtils.strokeRoundRect(graphics, 114, 344, 72, 60, 10, 10, CardRenderUtils.gold(0.65), 2.2);
        CardRenderUtils.ring(graphics, 150, 372, 12, CardRenderUtils.gold(0.85), 2.6);
        CardRenderUtils.dot(graphics, 150, 372, 5, CardRenderUtils.TEAL);
        // Цепи и две фигурки
        CardRenderUtils.wavyLine(graphics, 104, 396, 138, 374, 4, 12, CardRenderUtils.gold(0.75), 2.6);
        CardRenderUtils.wavyLine(graphics, 196, 396, 162, 374, 4, 12, CardRenderUtils.gold(0.75), 2.6);
        MajorArcanaHelpers.drawChainedFigure(graphics, 96, 404, false, false);
        MajorArcanaHelpers.drawChainedFigure(graphics, 204, 404, true, true);
        // Искры
        for (int i = 0; i < 8; i++) {
            CardRenderUtils.dot(
                    graphics,
                    48.0 + (i * 43.0 % 204.0),
                    330.0 + (i * 29.0 % 100.0),
                    2.2,
                    CardRenderUtils.alpha(CardRenderUtils.EMBER, 0.45)
            );
        }
    }
}

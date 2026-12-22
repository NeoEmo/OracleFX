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
public final class ChariotArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 260, 130, CardRenderUtils.HEX_STEEL, 0.22);
        // Городская стена вдали
        graphics.setFill(CardRenderUtils.rgba(92, 84, 140, 0.55));
        graphics.fillRect(34, 286, 232, 58);
        for (int i = 0; i < 12; i++) {
            graphics.fillRect(34.0 + i * 20.0, 276, 12, 14);
        }
        CardRenderUtils.line(graphics, 34, 286, 266, 286, 1.6, CardRenderUtils.gold(0.35));
        // Звёздный полог
        graphics.setFill(
                new LinearGradient(
                        0,
                        110,
                        0,
                        176,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#1d2f7a")),
                        new Stop(1, Color.web("#131a4d"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(86, 176);
        graphics.quadraticCurveTo(150, 86, 214, 176);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardRenderUtils.gold(0.9));
        graphics.setLineWidth(2.8);
        graphics.beginPath();
        graphics.moveTo(86, 176);
        graphics.quadraticCurveTo(150, 86, 214, 176);
        graphics.stroke();
        for (int i = 0; i < 8; i++) {
            double x = 108.0 + i * 12.0 + (i % 2.0) * 5.0;
            double y = 140.0 + (i % 3.0) * 12.0;
            CardRenderUtils.star(graphics, x, y, 4, 4.5, 1.2, 0, CardRenderUtils.gold(0.85));
        }
        CardRenderUtils.line(graphics, 88, 176, 88, 280, 4, CardRenderUtils.gold(0.8));
        CardRenderUtils.line(graphics, 212, 176, 212, 280, 4, CardRenderUtils.gold(0.8));
        // Возничий
        graphics.setFill(
                new LinearGradient(
                        0,
                        212,
                        0,
                        286,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#6a76a8")),
                        new Stop(1, Color.web("#2c315e"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(122, 216);
        graphics.lineTo(178, 216);
        graphics.lineTo(190, 284);
        graphics.lineTo(110, 284);
        graphics.closePath();
        graphics.fill();
        graphics.fillOval(106, 212, 38, 26);
        graphics.fillOval(156, 212, 38, 26);
        graphics.setStroke(CardRenderUtils.gold(0.75));
        graphics.setLineWidth(2.0);
        graphics.strokeLine(150, 218, 150, 284);
        CardRenderUtils.strokeRoundRect(graphics, 106, 212, 38, 26, 13, 13, CardRenderUtils.gold(0.6), 1.6);
        CardRenderUtils.strokeRoundRect(graphics, 156, 212, 38, 26, 13, 13, CardRenderUtils.gold(0.6), 1.6);
        CardRenderUtils.dot(graphics, 150, 196, 17, CardRenderUtils.SKIN);
        graphics.setFill(CardRenderUtils.gold(0.95));
        graphics.beginPath();
        graphics.moveTo(128, 192);
        graphics.quadraticCurveTo(150, 162, 172, 192);
        graphics.closePath();
        graphics.fill();
        CardRenderUtils.star(graphics, 150, 184, 4, 6, 1.5, 0, CardRenderUtils.TEAL);
        // Передок колесницы
        graphics.setFill(Color.web("#34205f"));
        graphics.fillRoundRect(92, 276, 116, 86, 14, 14);
        CardRenderUtils.strokeRoundRect(graphics, 92, 276, 116, 86, 14, 14, CardRenderUtils.gold(0.85), 2.6);
        // Крылатый диск
        CardRenderUtils.glow(graphics, 150, 314, 42, CardRenderUtils.HEX_TEAL, 0.35);
        CardRenderUtils.leaf(graphics, 150, 314, 42, 180, CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.8));
        CardRenderUtils.leaf(graphics, 150, 314, 42, 0, CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.8));
        CardRenderUtils.dot(graphics, 150, 314, 17, CardRenderUtils.gold(0.95));
        CardRenderUtils.dot(graphics, 150, 314, 11, Color.web("#3b2a6e"));
        CardRenderUtils.star(graphics, 150, 314, 4, 8, 2.0, 0, CardRenderUtils.gold(0.95));
        // Сфинксы
        MajorArcanaHelpers.drawSphinx(graphics, 92, 404, false, Color.web("#241a44"), CardRenderUtils.gold(0.75));
        MajorArcanaHelpers.drawSphinx(graphics, 208, 404, true, Color.web("#e9e0cd"), Color.web("#3b2a6e"));
        CardRenderUtils.line(graphics, 48, 436, 252, 436, 2.2, CardRenderUtils.gold(0.55));
        CardRenderUtils.line(graphics, 66, 446, 234, 446, 1.4, CardRenderUtils.gold(0.3));
    }
}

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
public final class MoonArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 140, 92, "#c9b8ff", 0.36);
        // Луна с профилем
        CardRenderUtils.crescent(graphics, 150, 140, 56, -90, CardRenderUtils.gold(0.95));
        CardRenderUtils.dot(graphics, 156, 142, 37, Color.web("#fff3d6"));
        CardRenderUtils.dot(graphics, 156, 142, 37, CardRenderUtils.rgba(230, 195, 106, 0.25));
        // Профиль лица
        graphics.setStroke(Color.web("#a9854a"));
        graphics.setLineWidth(2.0);
        graphics.strokeArc(138, 132, 18, 10, 200, 100, ArcType.OPEN);
        graphics.beginPath();
        graphics.moveTo(186, 134);
        graphics.quadraticCurveTo(193, 146, 184, 152);
        graphics.quadraticCurveTo(190, 158, 182, 162);
        graphics.stroke();
        graphics.strokeArc(160, 160, 14, 8, 20, 120, ArcType.OPEN);
        // Капли-йоды
        for (int i = 0; i < 12; i++) {
            double x = 68.0 + (i * 59.0 % 165.0);
            double y = 192.0 + (i * 41.0 % 74.0);
            graphics.setFill(CardRenderUtils.gold(0.8));
            graphics.fillOval(x - 2.2, y - 3.2, 4.4, 8.8);
            CardRenderUtils.line(graphics, x, y - 10, x, y - 4, 1.4, CardRenderUtils.gold(0.55));
        }
        // Две башни
        for (double tx : new double[] {58, 242}) {
            graphics.setFill(Color.web("#2a2148"));
            graphics.fillRect(tx - 14, 238, 28, 132);
            graphics.fillPolygon(new double[] {tx - 18, tx, tx + 18}, new double[] {238, 214, 238}, 3);
            CardRenderUtils.strokeRoundRect(graphics, tx - 14, 238, 28, 132, 0, 0, CardRenderUtils.gold(0.4), 1.6);
            CardRenderUtils.dot(graphics, tx, 274, 5, CardRenderUtils.gold(0.85));
            CardRenderUtils.line(graphics, tx, 286, tx, 296, 2.0, CardRenderUtils.gold(0.6));
        }
        // Холмы и тропа
        CardRenderUtils.mountain(
                graphics,
                new double[] {30, 86, 132, 184, 236, 270},
                new double[] {400, 356, 388, 360, 392, 400},
                CardRenderUtils.rgba(52, 44, 96, 0.85)
        );
        graphics.setFill(
                new LinearGradient(
                        0,
                        392,
                        0,
                        458,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#232045")),
                        new Stop(1, Color.web("#12102c"))
                )
        );
        graphics.fillRect(22, 396, 256, 68);
        graphics.setStroke(CardRenderUtils.alpha(CardRenderUtils.gold(0.55), 0.6));
        graphics.setLineWidth(8);
        graphics.beginPath();
        graphics.moveTo(150, 458);
        graphics.bezierCurveTo(124, 436, 178, 422, 150, 400);
        graphics.stroke();
        // Собака и волк
        MajorArcanaHelpers.howlingCanid(graphics, 92, 388, 1.0, false, Color.web(CardRenderUtils.HEX_F0E6D2));
        MajorArcanaHelpers.howlingCanid(graphics, 208, 388, 1.0, true, Color.web("#9a90b8"));
        // Озеро и рак
        graphics.setFill(CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.34));
        graphics.fillOval(84, 408, 132, 46);
        CardRenderUtils.wavyLine(
                graphics,
                96,
                432,
                204,
                432,
                5,
                24,
                CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.55),
                2.0
        );
        MajorArcanaHelpers.drawCrayfish(graphics, 150, 432);
        // Звёзды
        for (double[] s : new double[][] {{46, 108, 4}, {238, 84, 5}, {72, 178, 4}, {244, 190, 4}}) {
            CardRenderUtils.star(graphics, s[0], s[1], 4, s[2], s[2] * 0.28, 0, CardRenderUtils.gold(0.55));
        }
    }
}

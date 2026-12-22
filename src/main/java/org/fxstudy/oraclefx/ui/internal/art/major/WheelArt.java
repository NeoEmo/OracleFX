package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import org.fxstudy.oraclefx.ui.internal.art.CardRenderUtils;

/**
 * Иллюстрация старшего аркана.
 */
public final class WheelArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 268, 116, CardRenderUtils.HEX_GOLD, 0.32);
        CardRenderUtils.cloudPuff(graphics, 66, 112, 28, CardRenderUtils.rgba(180, 170, 240, 0.20));
        CardRenderUtils.cloudPuff(graphics, 234, 112, 28, CardRenderUtils.rgba(180, 170, 240, 0.20));
        CardRenderUtils.cloudPuff(graphics, 62, 420, 26, CardRenderUtils.rgba(180, 170, 240, 0.16));
        CardRenderUtils.cloudPuff(graphics, 238, 420, 26, CardRenderUtils.rgba(180, 170, 240, 0.16));
        double cx = 150;
        double cy = 268;
        double radius = 82;
        // Ободья
        CardRenderUtils.ring(graphics, cx, cy, radius, CardRenderUtils.gold(0.95), 4.5);
        CardRenderUtils.ring(graphics, cx, cy, radius - 12, CardRenderUtils.gold(0.55), 2.0);
        CardRenderUtils.ring(graphics, cx, cy, 28, CardRenderUtils.gold(0.85), 2.6);
        CardRenderUtils.ring(graphics, cx, cy, 20, CardRenderUtils.gold(0.4), 1.2);
        // Спицы
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + Math.PI / 8;
            CardRenderUtils.line(
                    graphics,
                    cx + Math.cos(a) * 28,
                    cy + Math.sin(a) * 28,
                    cx + Math.cos(a) * (radius - 12),
                    cy + Math.sin(a) * (radius - 12),
                    2.4,
                    CardRenderUtils.gold(0.75)
            );
        }
        CardRenderUtils.dot(graphics, cx, cy, 11, Color.web("#1a1240"));
        CardRenderUtils.ring(graphics, cx, cy, 11, CardRenderUtils.gold(0.95), 2.4);
        CardRenderUtils.dot(graphics, cx, cy, 4.5, CardRenderUtils.TEAL);
        // Символы на ободе
        CardRenderUtils.text(graphics, "T", cx, cy - radius + 19, 17, FontWeight.BOLD, CardRenderUtils.gold(0.95), 0);
        CardRenderUtils.text(graphics, "A", cx + radius - 19, cy, 17, FontWeight.BOLD, CardRenderUtils.gold(0.95), 0);
        CardRenderUtils.text(graphics, "R", cx, cy + radius - 19, 17, FontWeight.BOLD, CardRenderUtils.gold(0.95), 0);
        CardRenderUtils.text(graphics, "O", cx - radius + 19, cy, 17, FontWeight.BOLD, CardRenderUtils.gold(0.95), 0);
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 4 + i * Math.PI / 2;
            double x = cx + Math.cos(a) * (radius - 19);
            double y = cy + Math.sin(a) * (radius - 19);
            if (i % 2 == 0) {
                CardRenderUtils.crescent(graphics, x, y, 7, 30, CardRenderUtils.TEAL);
            } else {
                CardRenderUtils.star(graphics, x, y, 4, 6, 1.6, 0, CardRenderUtils.alpha(CardRenderUtils.EMBER, 0.9));
            }
        }
        // Сфинкс сверху с мечом
        graphics.setFill(Color.web("#3e7f8f"));
        graphics.fillOval(132, 166, 36, 22);
        CardRenderUtils.dot(graphics, 150, 156, 12, Color.web("#e9d9a8"));
        graphics.setFill(Color.web("#2f6680"));
        graphics.fillPolygon(new double[] {136, 150, 164}, new double[] {156, 138, 156}, 3);
        CardRenderUtils.line(graphics, 150, 136, 150, 96, 3.6, CardRenderUtils.STEEL);
        CardRenderUtils.line(graphics, 140, 132, 160, 132, 3.0, CardRenderUtils.gold(0.95));
        CardRenderUtils.dot(graphics, 150, 94, 3.2, CardRenderUtils.gold(0.95));
        // Змея слева
        CardRenderUtils.wavyLine(graphics, 58, 178, 52, 388, 11, 32, Color.web("#b58cff"), 6.0);
        CardRenderUtils.dot(graphics, 58, 178, 7, Color.web("#b58cff"));
        CardRenderUtils.dot(graphics, 56, 176, 2, Color.web(CardRenderUtils.HEX_2A1A33));
        // Анубис справа
        graphics.setStroke(Color.web("#3d3558"));
        graphics.setLineWidth(11);
        graphics.beginPath();
        graphics.moveTo(242, 392);
        graphics.quadraticCurveTo(252, 300, 238, 226);
        graphics.stroke();
        CardRenderUtils.dot(graphics, 238, 214, 12, Color.web(CardRenderUtils.HEX_59507A));
        graphics.setFill(Color.web(CardRenderUtils.HEX_59507A));
        graphics.fillPolygon(new double[] {226, 232, 238}, new double[] {208, 178, 208}, 3);
        graphics.fillPolygon(new double[] {238, 244, 250}, new double[] {208, 178, 208}, 3);
        CardRenderUtils.dot(graphics, 238, 214, 2.2, CardRenderUtils.gold(0.9));
        CardRenderUtils.line(graphics, 232, 296, 254, 318, 5, CardRenderUtils.gold(0.75));
        CardRenderUtils.line(graphics, 244, 380, 262, 388, 5, Color.web(CardRenderUtils.HEX_59507A));
    }
}

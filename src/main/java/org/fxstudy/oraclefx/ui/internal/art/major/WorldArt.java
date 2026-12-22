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
public final class WorldArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardRenderUtils.glow(graphics, 150, 262, 140, "#6fd39a", 0.32);
        // Четыре угловых медальона
        MajorArcanaHelpers.drawWorldCorner(graphics, 58, 112, 0);
        MajorArcanaHelpers.drawWorldCorner(graphics, 242, 112, 1);
        MajorArcanaHelpers.drawWorldCorner(graphics, 58, 420, 2);
        MajorArcanaHelpers.drawWorldCorner(graphics, 242, 420, 3);
        // Лавровый венок
        double cx = 150;
        double cy = 262;
        double rx = 88;
        double ry = 126;
        for (int i = 0; i < 40; i++) {
            double a = i * Math.PI * 2 / 40 - Math.PI / 2;
            double x = cx + Math.cos(a) * rx;
            double y = cy + Math.sin(a) * ry;
            double rot = Math.toDegrees(a) + 90 + (i % 2 == 0 ? 32 : -32);
            CardRenderUtils.leaf(
                    graphics,
                    x,
                    y,
                    30,
                    rot,
                    i % 2 == 0 ? CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.88) : CardRenderUtils.alpha(
                            Color.web("#3f9e78"),
                            0.82
                    )
            );
        }
        graphics.setStroke(CardRenderUtils.gold(0.6));
        graphics.setLineWidth(2.0);
        graphics.strokeOval(cx - rx, cy - ry, rx * 2, ry * 2);
        // Ленты
        graphics.setFill(CardRenderUtils.CRIMSON);
        graphics.fillPolygon(
                new double[] {132, 150, 168, 160, 150, 140},
                new double[] {140, 146, 140, 118, 132, 118},
                6
        );
        graphics.fillPolygon(
                new double[] {132, 150, 168, 160, 150, 140},
                new double[] {384, 378, 384, 408, 394, 408},
                6
        );
        CardRenderUtils.dot(graphics, 150, 138, 5, CardRenderUtils.gold(0.95));
        CardRenderUtils.dot(graphics, 150, 386, 5, CardRenderUtils.gold(0.95));
        // Танцующая фигура
        // Шарф
        graphics.setStroke(CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.9));
        graphics.setLineWidth(7);
        graphics.beginPath();
        graphics.moveTo(118, 292);
        graphics.bezierCurveTo(88, 268, 92, 316, 122, 322);
        graphics.stroke();
        graphics.setStroke(CardRenderUtils.alpha(CardRenderUtils.VIOLET, 0.9));
        graphics.setLineWidth(6);
        graphics.beginPath();
        graphics.moveTo(182, 292);
        graphics.bezierCurveTo(212, 268, 208, 320, 178, 330);
        graphics.stroke();
        graphics.setStroke(CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.75));
        graphics.setLineWidth(4.5);
        graphics.beginPath();
        graphics.moveTo(132, 300);
        graphics.bezierCurveTo(110, 344, 174, 352, 158, 376);
        graphics.stroke();
        // Ноги
        CardRenderUtils.line(graphics, 148, 290, 154, 360, 9, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 154, 360, 160, 374, 7, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 152, 290, 122, 334, 9, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 122, 334, 104, 320, 7, CardRenderUtils.SKIN);
        // Торс
        graphics.setFill(
                new LinearGradient(
                        0,
                        220,
                        0,
                        296,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fbe3c8")),
                        new Stop(1, Color.web("#d9a77f"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(140, 220);
        graphics.lineTo(160, 220);
        graphics.bezierCurveTo(164, 248, 164, 274, 160, 294);
        graphics.lineTo(140, 294);
        graphics.bezierCurveTo(136, 274, 136, 248, 140, 220);
        graphics.closePath();
        graphics.fill();
        // Драпировка на бёдрах
        graphics.setStroke(CardRenderUtils.VIOLET);
        graphics.setLineWidth(8);
        graphics.beginPath();
        graphics.moveTo(136, 286);
        graphics.quadraticCurveTo(152, 304, 166, 288);
        graphics.stroke();
        // Руки с жезлами
        CardRenderUtils.line(graphics, 142, 232, 108, 228, 7, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 158, 232, 192, 222, 7, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 100, 204, 100, 252, 4, CardRenderUtils.gold(0.95));
        CardRenderUtils.line(graphics, 196, 196, 196, 246, 4, CardRenderUtils.gold(0.95));
        CardRenderUtils.dot(graphics, 100, 204, 4.5, CardRenderUtils.TEAL);
        CardRenderUtils.dot(graphics, 196, 196, 4.5, CardRenderUtils.TEAL);
        // Голова и волосы
        CardRenderUtils.dot(graphics, 150, 202, 15, CardRenderUtils.SKIN);
        graphics.setFill(Color.web("#3a2238"));
        graphics.beginPath();
        graphics.moveTo(133, 204);
        graphics.quadraticCurveTo(130, 180, 150, 184);
        graphics.quadraticCurveTo(170, 180, 167, 204);
        graphics.quadraticCurveTo(160, 192, 150, 192);
        graphics.quadraticCurveTo(140, 192, 133, 204);
        graphics.closePath();
        graphics.fill();
    }
}

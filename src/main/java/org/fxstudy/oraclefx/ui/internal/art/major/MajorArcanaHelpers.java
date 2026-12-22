package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import org.fxstudy.oraclefx.ui.internal.art.CardRenderUtils;

/**
 * Общие вспомогательные фигуры для иллюстраций старших арканов.
 */
public final class MajorArcanaHelpers {
    private MajorArcanaHelpers() {
    }

    public static void drawSphinx(
            GraphicsContext graphics,
            double cx,
            double cy,
            boolean light,
            Color body,
            Color detail
    ) {
        graphics.setFill(body);
        graphics.fillOval(cx - 36, cy - 16, 62, 34);
        graphics.fillOval(cx - 8, cy - 38, 40, 38);
        graphics.fillOval(cx - 22, cy - 38, 34, 28);
        // Лапы
        graphics.fillRoundRect(cx - 34, cy + 6, 16, 26, 8, 8);
        graphics.fillRoundRect(cx + 4, cy + 6, 16, 26, 8, 8);
        // Голова
        CardRenderUtils.dot(graphics, cx, cy - 22, 16, body);
        // Немес (полосатый платок)
        graphics.setStroke(detail);
        graphics.setLineWidth(2.2);
        for (int i = -1; i <= 1; i++) {
            graphics.strokeLine(cx - 17, cy - 30 + i * 6, cx - 26, cy - 8 + i * 6);
            graphics.strokeLine(cx + 17, cy - 30 + i * 6, cx + 26, cy - 8 + i * 6);
        }
        graphics.strokeArc(cx - 17, cy - 42, 34, 32, 0, 180, ArcType.OPEN);
        CardRenderUtils.dot(graphics, cx - 6, cy - 23, 2.0, light ? Color.web("#5a3a8a") : CardRenderUtils.gold(0.95));
        CardRenderUtils.dot(graphics, cx + 6, cy - 23, 2.0, light ? Color.web("#5a3a8a") : CardRenderUtils.gold(0.95));
        // Ошейник
        graphics.setStroke(CardRenderUtils.gold(0.85));
        graphics.setLineWidth(2.6);
        graphics.strokeArc(cx - 16, cy - 10, 32, 14, 200, 140, ArcType.OPEN);
    }

    public static void drawChainedFigure(GraphicsContext graphics, double cx, double cy, boolean female, boolean tail) {
        graphics.setFill(Color.web(female ? "#d8c8e8" : "#c8b8a8"));
        graphics.beginPath();
        graphics.moveTo(cx - 13, cy + 30);
        graphics.quadraticCurveTo(cx - 14, cy - 6, cx, cy - 10);
        graphics.quadraticCurveTo(cx + 14, cy - 6, cx + 13, cy + 30);
        graphics.closePath();
        graphics.fill();
        CardRenderUtils.dot(graphics, cx, cy - 18, 10, CardRenderUtils.SKIN);
        graphics.setFill(Color.web(CardRenderUtils.HEX_3A2233));
        graphics.fillOval(cx - 11, cy - 32, 22, 12);
        if (!female) {
            graphics.setStroke(CardRenderUtils.gold(0.85));
            graphics.setLineWidth(2.6);
            graphics.beginPath();
            graphics.moveTo(cx - 8, cy - 28);
            graphics.quadraticCurveTo(cx - 18, cy - 40, cx - 12, cy - 44);
            graphics.stroke();
            graphics.beginPath();
            graphics.moveTo(cx + 8, cy - 28);
            graphics.quadraticCurveTo(cx + 18, cy - 40, cx + 12, cy - 44);
            graphics.stroke();
        }
        if (tail) {
            CardRenderUtils.wavyLine(graphics, cx + 10, cy + 22, cx + 26, cy + 12, 4, 10, CardRenderUtils.CRIMSON, 3.0);
            CardRenderUtils.dot(graphics, cx + 27, cy + 10, 3.2, CardRenderUtils.CRIMSON);
        }
        // Ошейник
        CardRenderUtils.line(graphics, cx - 8, cy - 8, cx + 8, cy - 8, 2.6, CardRenderUtils.gold(0.9));
    }

    public static void fallingFigure(GraphicsContext graphics, double cx, double cy, double rot, Color robe) {
        graphics.save();
        graphics.translate(cx, cy);
        graphics.rotate(rot);
        graphics.setFill(robe);
        graphics.beginPath();
        graphics.moveTo(-11, -18);
        graphics.lineTo(11, -18);
        graphics.lineTo(16, 22);
        graphics.lineTo(-16, 22);
        graphics.closePath();
        graphics.fill();
        CardRenderUtils.dot(graphics, 0, -30, 11, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, -10, -14, -30, -34, 5, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, 10, -14, 30, 0, 5, CardRenderUtils.SKIN);
        CardRenderUtils.line(graphics, -8, 22, -18, 46, 6, robe);
        CardRenderUtils.line(graphics, 8, 22, 16, 44, 6, robe);
        graphics.restore();
    }

    public static void drawJug(GraphicsContext graphics, double cx, double cy, double tilt) {
        graphics.save();
        graphics.translate(cx, cy);
        graphics.rotate(tilt);
        graphics.setFill(CardRenderUtils.gold(0.92));
        graphics.beginPath();
        graphics.moveTo(-9, -16);
        graphics.lineTo(9, -16);
        graphics.lineTo(12, 4);
        graphics.quadraticCurveTo(10, 16, 0, 16);
        graphics.quadraticCurveTo(-10, 16, -12, 4);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardRenderUtils.gold(0.85));
        graphics.setLineWidth(3);
        graphics.strokeArc(8, -8, 14, 20, -90, 180, ArcType.OPEN);
        CardRenderUtils.line(graphics, -7, -18, 7, -18, 3.2, CardRenderUtils.gold(0.95));
        graphics.restore();
    }

    public static void howlingCanid(
            GraphicsContext graphics,
            double cx,
            double baseY,
            double s,
            boolean right,
            Color body
    ) {
        graphics.save();
        graphics.translate(cx, baseY);
        graphics.scale(right ? -s : s, s);
        graphics.setFill(body);
        graphics.fillOval(-34, -34, 62, 30);
        graphics.fillOval(10, -58, 28, 44);
        graphics.fillOval(22, -72, 24, 18);
        graphics.fillPolygon(new double[] {28, 34, 42}, new double[] {-70, -86, -68}, 3);
        graphics.fillPolygon(new double[] {38, 46, 50}, new double[] {-68, -82, -62}, 3);
        // Лапы
        graphics.fillRoundRect(-32, -14, 12, 30, 6, 6);
        graphics.fillRoundRect(-14, -14, 12, 30, 6, 6);
        graphics.fillRoundRect(10, -14, 12, 30, 6, 6);
        graphics.fillRoundRect(22, -14, 12, 30, 6, 6);
        // Хвост
        graphics.setStroke(body);
        graphics.setLineWidth(7 * s);
        graphics.beginPath();
        graphics.moveTo(-32, -26);
        graphics.quadraticCurveTo(-54, -34, -50, -14);
        graphics.stroke();
        CardRenderUtils.dot(graphics, 40, -70, 2.4, Color.web(CardRenderUtils.HEX_2A1A33));
        graphics.restore();
    }

    public static void drawCrayfish(GraphicsContext graphics, double cx, double cy) {
        CardRenderUtils.glow(graphics, cx, cy, 24, CardRenderUtils.HEX_EMBER, 0.3);
        graphics.setFill(CardRenderUtils.EMBER);
        graphics.fillOval(cx - 10, cy - 7, 20, 14);
        graphics.fillOval(cx - 6, cy + 4, 12, 10);
        CardRenderUtils.line(graphics, cx - 8, cy - 4, cx - 22, cy - 12, 3, CardRenderUtils.EMBER);
        CardRenderUtils.line(graphics, cx + 8, cy - 4, cx + 22, cy - 12, 3, CardRenderUtils.EMBER);
        CardRenderUtils.dot(graphics, cx - 24, cy - 14, 5, CardRenderUtils.EMBER);
        CardRenderUtils.dot(graphics, cx + 24, cy - 14, 5, CardRenderUtils.EMBER);
        CardRenderUtils.dot(graphics, cx - 4, cy - 4, 1.8, Color.web(CardRenderUtils.HEX_2A1A33));
        CardRenderUtils.dot(graphics, cx + 4, cy - 4, 1.8, Color.web(CardRenderUtils.HEX_2A1A33));
    }

    public static void drawWorldCorner(GraphicsContext graphics, double cx, double cy, int kind) {
        CardRenderUtils.cloudPuff(graphics, cx, cy + 4, 28, CardRenderUtils.rgba(190, 180, 240, 0.22));
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        cx,
                        cy,
                        25,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, CardRenderUtils.rgba(58, 42, 110, 0.92)),
                        new Stop(1, CardRenderUtils.rgba(24, 16, 58, 0.92))
                )
        );
        graphics.fillOval(cx - 25, cy - 25, 50, 50);
        CardRenderUtils.ring(graphics, cx, cy, 25, CardRenderUtils.gold(0.8), 2.2);
        CardRenderUtils.ring(graphics, cx, cy, 20, CardRenderUtils.gold(0.3), 1.0);
        switch (kind) {
            case 0 -> {
                // Ангел/человек
                CardRenderUtils.dot(graphics, cx, cy - 9, 6, CardRenderUtils.SKIN);
                graphics.setFill(CardRenderUtils.IVORY);
                graphics.fillRoundRect(cx - 6, cy - 3, 12, 15, 5, 5);
                CardRenderUtils.leaf(
                        graphics,
                        cx - 4,
                        cy + 1,
                        15,
                        200,
                        CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.85)
                );
                CardRenderUtils.leaf(
                        graphics,
                        cx + 4,
                        cy + 1,
                        15,
                        -20,
                        CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.85)
                );
            }
            case 1 -> {
                // Орёл
                graphics.setFill(CardRenderUtils.IVORY);
                graphics.fillOval(cx - 5, cy - 5, 10, 16);
                CardRenderUtils.dot(graphics, cx, cy - 9, 4.5, CardRenderUtils.IVORY);
                CardRenderUtils.leaf(
                        graphics,
                        cx - 3,
                        cy - 2,
                        20,
                        200,
                        CardRenderUtils.alpha(CardRenderUtils.gold(0.9), 0.9)
                );
                CardRenderUtils.leaf(
                        graphics,
                        cx + 3,
                        cy - 2,
                        20,
                        -20,
                        CardRenderUtils.alpha(CardRenderUtils.gold(0.9), 0.9)
                );
                CardRenderUtils.line(graphics, cx + 4, cy - 9, cx + 10, cy - 6, 2, CardRenderUtils.gold(0.9));
            }
            case 2 -> {
                // Бык
                CardRenderUtils.dot(graphics, cx, cy + 4, 9, Color.web("#c9a06c"));
                graphics.setStroke(CardRenderUtils.gold(0.9));
                graphics.setLineWidth(3);
                graphics.beginPath();
                graphics.moveTo(cx - 9, cy - 2);
                graphics.quadraticCurveTo(cx - 18, cy - 8, cx - 13, cy - 16);
                graphics.stroke();
                graphics.beginPath();
                graphics.moveTo(cx + 9, cy - 2);
                graphics.quadraticCurveTo(cx + 18, cy - 8, cx + 13, cy - 16);
                graphics.stroke();
                CardRenderUtils.dot(graphics, cx - 3, cy + 2, 1.8, Color.web(CardRenderUtils.HEX_2A1A33));
                CardRenderUtils.dot(graphics, cx + 3, cy + 2, 1.8, Color.web(CardRenderUtils.HEX_2A1A33));
            }
            default -> {
                // Лев
                CardRenderUtils.star(graphics, cx, cy, 14, 16, 11, 0, Color.web("#d99a3e"));
                CardRenderUtils.dot(graphics, cx, cy, 10, Color.web(CardRenderUtils.HEX_F0C878));
                CardRenderUtils.dot(graphics, cx - 3, cy - 2, 1.8, Color.web(CardRenderUtils.HEX_3A2233));
                CardRenderUtils.dot(graphics, cx + 3, cy - 2, 1.8, Color.web(CardRenderUtils.HEX_3A2233));
                CardRenderUtils.line(
                        graphics,
                        cx - 2,
                        cy + 4,
                        cx + 2,
                        cy + 4,
                        1.6,
                        Color.web(CardRenderUtils.HEX_5A3324)
                );
            }
        }
    }
}

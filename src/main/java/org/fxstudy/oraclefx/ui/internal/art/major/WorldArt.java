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
public final class WorldArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 262, 140, Color.web("#6fd39a"), 0.32);
        // Четыре угловых медальона
        MajorArcanaHelpers.drawWorldCorner(graphics, 58, 112, 0);
        MajorArcanaHelpers.drawWorldCorner(graphics, 242, 112, 1);
        MajorArcanaHelpers.drawWorldCorner(graphics, 58, 420, 2);
        MajorArcanaHelpers.drawWorldCorner(graphics, 242, 420, 3);
        // Лавровый венок
        double centerX = 150;
        double centerY = 262;
        double radiusX = 88;
        double radiusY = 126;
        for (int leafIndex = 0; leafIndex < 40; leafIndex++) {
            double angle = leafIndex * Math.PI * 2 / 40 - Math.PI / 2;
            double leafX = centerX + Math.cos(angle) * radiusX;
            double leafY = centerY + Math.sin(angle) * radiusY;
            double rotationDegrees = Math.toDegrees(angle) + 90 + (leafIndex % 2 == 0 ? 32 : -32);
            CardDrawingPrimitives.drawLeaf(
                    graphics,
                    leafX,
                    leafY,
                    30,
                    rotationDegrees,
                    leafIndex % 2 == 0
                    ? CardPalette.withAlpha(CardPalette.EMERALD, 0.88)
                    : CardPalette.withAlpha(Color.web("#3f9e78"), 0.82)
            );
        }
        graphics.setStroke(CardPalette.goldColor(0.6));
        graphics.setLineWidth(2.0);
        graphics.strokeOval(centerX - radiusX, centerY - radiusY, radiusX * 2, radiusY * 2);
        // Ленты
        graphics.setFill(CardPalette.CRIMSON);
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
        CardDrawingPrimitives.drawDot(graphics, 150, 138, 5, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawDot(graphics, 150, 386, 5, CardPalette.goldColor(0.95));
        // Танцующая фигура
        // Шарф
        graphics.setStroke(CardPalette.withAlpha(CardPalette.TEAL, 0.9));
        graphics.setLineWidth(7);
        graphics.beginPath();
        graphics.moveTo(118, 292);
        graphics.bezierCurveTo(88, 268, 92, 316, 122, 322);
        graphics.stroke();
        graphics.setStroke(CardPalette.withAlpha(CardPalette.VIOLET, 0.9));
        graphics.setLineWidth(6);
        graphics.beginPath();
        graphics.moveTo(182, 292);
        graphics.bezierCurveTo(212, 268, 208, 320, 178, 330);
        graphics.stroke();
        graphics.setStroke(CardPalette.withAlpha(CardPalette.TEAL, 0.75));
        graphics.setLineWidth(4.5);
        graphics.beginPath();
        graphics.moveTo(132, 300);
        graphics.bezierCurveTo(110, 344, 174, 352, 158, 376);
        graphics.stroke();
        // Ноги
        CardDrawingPrimitives.drawLine(graphics, 148, 290, 154, 360, 9, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 154, 360, 160, 374, 7, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 152, 290, 122, 334, 9, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 122, 334, 104, 320, 7, CardPalette.SKIN);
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
        graphics.setStroke(CardPalette.VIOLET);
        graphics.setLineWidth(8);
        graphics.beginPath();
        graphics.moveTo(136, 286);
        graphics.quadraticCurveTo(152, 304, 166, 288);
        graphics.stroke();
        // Руки с жезлами
        CardDrawingPrimitives.drawLine(graphics, 142, 232, 108, 228, 7, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 158, 232, 192, 222, 7, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 100, 204, 100, 252, 4, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawLine(graphics, 196, 196, 196, 246, 4, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawDot(graphics, 100, 204, 4.5, CardPalette.TEAL);
        CardDrawingPrimitives.drawDot(graphics, 196, 196, 4.5, CardPalette.TEAL);
        // Голова и волосы
        CardDrawingPrimitives.drawDot(graphics, 150, 202, 15, CardPalette.SKIN);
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

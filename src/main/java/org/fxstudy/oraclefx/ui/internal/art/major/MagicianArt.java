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
public final class MagicianArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 202, 120, CardPalette.TEAL, 0.26);
        // Гирлянда из роз сверху
        graphics.setStroke(CardPalette.withAlpha(CardPalette.EMERALD, 0.55));
        graphics.setLineWidth(4);
        graphics.beginPath();
        graphics.moveTo(44, 100);
        graphics.quadraticCurveTo(150, 140, 256, 100);
        graphics.stroke();
        for (int garlandPointIndex = 0; garlandPointIndex < 9; garlandPointIndex++) {
            double progress = garlandPointIndex / 8.0;
            double pointX = 44 + 212 * progress;
            double archY = 100 + 4 * 20 * progress * (1 - progress);
            CardDrawingPrimitives.drawLeaf(
                    graphics,
                    pointX - 10,
                    archY,
                    14,
                    200.0 + (garlandPointIndex % 2.0) * 40.0,
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.8)
            );
            CardDrawingPrimitives.drawDot(
                    graphics,
                    pointX,
                    archY + 2,
                    4.2,
                    garlandPointIndex % 2 == 0 ? CardPalette.CRIMSON : CardPalette.PALE_PINK
            );
        }
        // Знак бесконечности
        CardDrawingPrimitives.drawGlow(graphics, 150, 112, 44, CardPalette.TEAL, 0.35);
        graphics.setStroke(CardPalette.TEAL);
        graphics.setLineWidth(4.2);
        graphics.strokeOval(104, 100, 48, 24);
        graphics.strokeOval(148, 100, 48, 24);
        // Стол
        graphics.setFill(Color.web("#2a1650"));
        graphics.fillOval(64, 350, 172, 34);
        graphics.setStroke(CardPalette.goldColor(0.8));
        graphics.setLineWidth(2.4);
        graphics.strokeOval(64, 350, 172, 34);
        CardDrawingPrimitives.drawLine(graphics, 84, 372, 80, 430, 7, Color.web("#1a0f38"));
        CardDrawingPrimitives.drawLine(graphics, 216, 372, 220, 430, 7, Color.web("#1a0f38"));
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
        graphics.setStroke(CardPalette.CRIMSON);
        graphics.setLineWidth(6);
        graphics.strokeLine(118, 262, 182, 330);
        graphics.strokeLine(182, 262, 118, 330);
        // Голова
        CardDrawingPrimitives.drawDot(graphics, 150, 182, 18, CardPalette.SKIN);
        graphics.setFill(Color.web("#2b1730"));
        graphics.beginPath();
        graphics.moveTo(132, 180);
        graphics.quadraticCurveTo(150, 154, 168, 180);
        graphics.quadraticCurveTo(152, 168, 132, 180);
        graphics.closePath();
        graphics.fill();
        // Поднятая рука с жезлом
        CardDrawingPrimitives.drawLine(graphics, 128, 222, 108, 188, 7, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 108, 188, 102, 166, 7, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 102, 162, 102, 124, 5, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawLeaf(graphics, 102, 136, 15, -60, CardPalette.withAlpha(CardPalette.EMERALD, 0.9));
        CardDrawingPrimitives.drawLeaf(graphics, 102, 136, 15, 200, CardPalette.withAlpha(CardPalette.EMERALD, 0.9));
        CardDrawingPrimitives.drawDot(graphics, 102, 122, 3.5, CardPalette.TEAL);
        // Указующая рука
        CardDrawingPrimitives.drawLine(graphics, 172, 224, 194, 292, 7, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 194, 292, 186, 334, 6, CardPalette.SKIN);
        // Предметы на столе
        CardDrawingPrimitives.drawCupIcon(graphics, 98, 333, 7.0);
        CardDrawingPrimitives.drawPentacleIcon(graphics, 126, 346, 9.5, 0.8);
        CardDrawingPrimitives.drawSwordIcon(graphics, 154, 338, 46, 0, 0.55);
        CardDrawingPrimitives.drawWandIcon(graphics, 184, 342, 42, 24, 0.55);
    }
}

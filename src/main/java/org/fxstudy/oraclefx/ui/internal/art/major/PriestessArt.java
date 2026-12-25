package org.fxstudy.oraclefx.ui.internal.art.major;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.FontWeight;
import org.fxstudy.oraclefx.ui.internal.art.CardDrawingPrimitives;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;

/**
 * Иллюстрация старшего аркана.
 */
@Deprecated(forRemoval = true)
public final class PriestessArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 250, 130, Color.web("#8f9bff"), 0.26);
        // Занавес между колоннами
        graphics.setFill(
                new LinearGradient(
                        0,
                        136,
                        0,
                        360,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#25356e")),
                        new Stop(1, Color.web("#141b46"))
                )
        );
        graphics.fillRect(92, 136, 116, 226);
        // Гранаты на занавесе
        for (int columnIndex = 0; columnIndex < 7; columnIndex++) {
            for (int rowIndex = 0; rowIndex < 8; rowIndex++) {
                double pomegranateX = 102.0 + columnIndex * 16.0 + (rowIndex % 2.0) * 8.0;
                double pomegranateY = 152.0 + rowIndex * 26.0;
                if (pomegranateX < 202) {
                    CardDrawingPrimitives.drawDot(
                            graphics,
                            pomegranateX,
                            pomegranateY,
                            3.0,
                            CardPalette.withAlpha(
                                    (columnIndex + rowIndex) % 3 == 0 ? CardPalette.TEAL : CardPalette.CRIMSON,
                                    0.55
                            )
                    );
                    CardDrawingPrimitives.drawDot(
                            graphics,
                            pomegranateX - 0.8,
                            pomegranateY - 0.8,
                            1.0,
                            CardPalette.goldColor(0.55)
                    );
                }
            }
        }
        // Колонны
        graphics.setFill(Color.web("#1c1738"));
        graphics.fillRect(52, 138, 40, 298);
        graphics.setFill(Color.web("#bfb3de"));
        graphics.fillRect(208, 138, 40, 298);
        graphics.setFill(Color.web("#6b628a"));
        graphics.fillRoundRect(46, 126, 52, 14, 5, 5);
        graphics.fillRoundRect(46, 434, 52, 14, 5, 5);
        graphics.fillRoundRect(202, 126, 52, 14, 5, 5);
        graphics.fillRoundRect(202, 434, 52, 14, 5, 5);
        CardDrawingPrimitives.strokeRoundRect(graphics, 52, 138, 40, 298, 0, 0, CardPalette.goldColor(0.45), 1.6);
        CardDrawingPrimitives.strokeRoundRect(graphics, 208, 138, 40, 298, 0, 0, CardPalette.goldColor(0.45), 1.6);
        CardDrawingPrimitives.drawCrescent(graphics, 72, 162, 12, -90, CardPalette.goldColor(0.85));
        CardDrawingPrimitives.drawDot(graphics, 228, 162, 9, CardPalette.goldColor(0.85));
        for (int rayIndex = 0; rayIndex < 8; rayIndex++) {
            double angle = rayIndex * Math.PI / 4;
            CardDrawingPrimitives.drawLine(
                    graphics,
                    228 + Math.cos(angle) * 11,
                    162 + Math.sin(angle) * 11,
                    228 + Math.cos(angle) * 15,
                    162 + Math.sin(angle) * 15,
                    1.6,
                    CardPalette.goldColor(0.7)
            );
        }
        CardDrawingPrimitives.drawText(graphics, "B", 72, 300, 24, FontWeight.BOLD, CardPalette.goldColor(0.62), 0);
        CardDrawingPrimitives.drawText(
                graphics,
                "J",
                228,
                300,
                24,
                FontWeight.BOLD,
                CardPalette.rgbaColor(35, 25, 60, 0.75),
                0
        );
        // Сидящая жрица
        graphics.setFill(
                new LinearGradient(
                        0,
                        230,
                        0,
                        440,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#6aa9ff")),
                        new Stop(1, Color.web("#2a3f9a"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(132, 232);
        graphics.bezierCurveTo(104, 270, 88, 360, 96, 432);
        graphics.lineTo(204, 432);
        graphics.bezierCurveTo(212, 360, 196, 270, 168, 232);
        graphics.closePath();
        graphics.fill();
        // Светлая накидка на плечах
        graphics.setFill(CardPalette.rgbaColor(240, 240, 255, 0.88));
        graphics.beginPath();
        graphics.moveTo(150, 196);
        graphics.bezierCurveTo(122, 206, 108, 240, 100, 280);
        graphics.lineTo(126, 296);
        graphics.bezierCurveTo(132, 262, 140, 240, 150, 232);
        graphics.bezierCurveTo(160, 240, 168, 262, 174, 296);
        graphics.lineTo(200, 280);
        graphics.bezierCurveTo(192, 240, 178, 206, 150, 196);
        graphics.closePath();
        graphics.fill();
        CardDrawingPrimitives.drawDot(graphics, 150, 204, 17, CardPalette.SKIN);
        graphics.setFill(Color.web("#1c2c5c"));
        graphics.beginPath();
        graphics.moveTo(133, 202);
        graphics.quadraticCurveTo(150, 180, 167, 202);
        graphics.lineTo(170, 232);
        graphics.quadraticCurveTo(150, 246, 130, 232);
        graphics.closePath();
        graphics.fill();
        // Корона из рогов/полумесяцев
        CardDrawingPrimitives.drawCrescent(graphics, 150, 184, 20, -90, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawDot(graphics, 150, 160, 4.5, CardPalette.TEAL);
        // Свиток на коленях
        graphics.setFill(CardPalette.IVORY);
        graphics.fillRoundRect(114, 336, 72, 18, 5, 5);
        graphics.setStroke(CardPalette.goldColor(0.8));
        graphics.setLineWidth(3);
        graphics.strokeLine(114, 345, 104, 340);
        graphics.strokeLine(186, 345, 196, 340);
        CardDrawingPrimitives.drawLine(graphics, 126, 341, 178, 341, 1.4, CardPalette.rgbaColor(60, 45, 100, 0.7));
        CardDrawingPrimitives.drawLine(graphics, 126, 347, 170, 347, 1.4, CardPalette.rgbaColor(60, 45, 100, 0.7));
        // Полумесяц у ног
        CardDrawingPrimitives.drawGlow(graphics, 150, 424, 42, CardPalette.TEAL, 0.32);
        CardDrawingPrimitives.drawCrescent(graphics, 150, 422, 22, -90, CardPalette.goldColor(0.95));
    }
}

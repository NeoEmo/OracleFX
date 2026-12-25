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
public final class EmpressArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 250, 140, Color.web("#ffb36b"), 0.26);
        // Дальние холмы и река
        graphics.setFill(CardPalette.rgbaColor(110, 86, 170, 0.45));
        graphics.fillOval(30, 336, 130, 70);
        graphics.fillOval(150, 328, 130, 80);
        graphics.setFill(CardPalette.withAlpha(CardPalette.TEAL, 0.40));
        graphics.beginPath();
        graphics.moveTo(196, 350);
        graphics.bezierCurveTo(176, 380, 224, 404, 182, 452);
        graphics.lineTo(244, 452);
        graphics.bezierCurveTo(268, 402, 228, 380, 232, 350);
        graphics.closePath();
        graphics.fill();
        // Пшеница по бокам
        for (int side = 0; side < 2; side++) {
            double baseX = side == 0 ? 66 : 234;
            double direction = side == 0 ? 1 : -1;
            graphics.setStroke(CardPalette.goldColor(0.75));
            graphics.setLineWidth(2.6);
            graphics.beginPath();
            graphics.moveTo(baseX, 430);
            graphics.quadraticCurveTo(baseX + direction * 14, 340, baseX + direction * 2, 236);
            graphics.stroke();
            for (int beadIndex = 0; beadIndex < 8; beadIndex++) {
                double beadY = 260.0 + beadIndex * 18.0;
                double beadX = baseX + direction * (8 - beadIndex * 0.7);
                graphics.setFill(CardPalette.goldColor(0.85));
                graphics.fillOval(beadX - 5, beadY - 8, 10, 15);
            }
        }
        // Трон-подушка
        graphics.setFill(Color.web("#8f2b55"));
        graphics.fillRoundRect(92, 384, 116, 36, 16, 16);
        graphics.setStroke(CardPalette.goldColor(0.75));
        graphics.setLineWidth(2.2);
        graphics.strokeLine(98, 402, 202, 402);
        // Платье
        graphics.setFill(
                new LinearGradient(
                        0,
                        224,
                        0,
                        394,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fff2e4")),
                        new Stop(0.55, Color.web("#f4c9d8")),
                        new Stop(1, Color.web("#c98bb0"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(132, 226);
        graphics.bezierCurveTo(100, 248, 74, 330, 82, 392);
        graphics.lineTo(218, 392);
        graphics.bezierCurveTo(226, 330, 200, 248, 168, 226);
        graphics.closePath();
        graphics.fill();
        // Золотые звёзды на платье
        for (int starIndex = 0; starIndex < 5; starIndex++) {
            CardDrawingPrimitives.drawStar(
                    graphics,
                    104.0 + starIndex * 23.0,
                    358.0 - (starIndex % 2.0) * 22.0,
                    4,
                    6,
                    1.6,
                    0,
                    CardPalette.goldColor(0.65)
            );
        }
        // Голова и волосы
        CardDrawingPrimitives.drawDot(graphics, 150, 192, 18, CardPalette.SKIN);
        graphics.setFill(CardPalette.WARM_GOLD);
        graphics.beginPath();
        graphics.moveTo(132, 194);
        graphics.quadraticCurveTo(130, 162, 150, 166);
        graphics.quadraticCurveTo(170, 162, 168, 194);
        graphics.quadraticCurveTo(162, 178, 150, 178);
        graphics.quadraticCurveTo(138, 178, 132, 194);
        graphics.closePath();
        graphics.fill();
        // Венец из звёзд
        for (int crownStarIndex = 0; crownStarIndex < 7; crownStarIndex++) {
            double angle = Math.toRadians(-150.0 + crownStarIndex * 20.0);
            CardDrawingPrimitives.drawStar(
                    graphics,
                    150 + Math.cos(angle) * 29,
                    176 + Math.sin(angle) * 24,
                    4,
                    5.5,
                    1.4,
                    0,
                    CardPalette.goldColor(0.95)
            );
        }
        // Скипетр
        CardDrawingPrimitives.drawLine(graphics, 198, 326, 198, 202, 4.2, CardPalette.goldColor(0.9));
        CardDrawingPrimitives.drawGlow(graphics, 198, 196, 20, CardPalette.BRIGHT_GOLD, 0.4);
        CardDrawingPrimitives.drawDot(graphics, 198, 196, 9, CardPalette.goldColor(0.98));
        CardDrawingPrimitives.drawRing(graphics, 198, 196, 12, CardPalette.goldColor(0.6), 1.6);
        // Щит с сердцем и знаком Венеры
        graphics.setFill(CardPalette.CRIMSON);
        graphics.beginPath();
        graphics.moveTo(104, 300);
        graphics.bezierCurveTo(104, 274, 78, 268, 76, 292);
        graphics.bezierCurveTo(74, 314, 96, 330, 104, 342);
        graphics.bezierCurveTo(112, 330, 134, 314, 132, 292);
        graphics.bezierCurveTo(130, 268, 104, 274, 104, 300);
        graphics.closePath();
        graphics.fill();
        graphics.setStroke(CardPalette.goldColor(0.9));
        graphics.setLineWidth(2.2);
        graphics.stroke();
        CardDrawingPrimitives.drawRing(graphics, 104, 298, 8, CardPalette.goldColor(0.95), 2.4);
        CardDrawingPrimitives.drawLine(graphics, 104, 306, 104, 322, 2.6, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawLine(graphics, 97, 315, 111, 315, 2.6, CardPalette.goldColor(0.95));
    }
}

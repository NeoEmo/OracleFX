package org.fxstudy.oraclefx.ui.internal.art;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

final class CardBackRenderer {
    private CardBackRenderer() {
    }

    static void drawBack(GraphicsContext graphics) {
        graphics.setFill(
                new LinearGradient(
                        0,
                        0,
                        0,
                        CardGeometry.CARD_HEIGHT,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#2c1a63")),
                        new Stop(0.5, Color.web("#170d3a")),
                        new Stop(1, Color.web("#0b0620"))
                )
        );
        graphics.fillRoundRect(0, 0, CardGeometry.CARD_WIDTH, CardGeometry.CARD_HEIGHT, 22, 22);

        graphics.save();
        graphics.beginPath();
        CardDrawingPrimitives.traceRoundRectPath(
                graphics,
                1,
                1,
                CardGeometry.CARD_WIDTH - 2,
                CardGeometry.CARD_HEIGHT - 2,
                21
        );
        graphics.closePath();
        graphics.clip();
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        150,
                        260,
                        190,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, CardPalette.withAlpha(CardPalette.TEAL, 0.22)),
                        new Stop(0.45, CardPalette.withAlpha(CardPalette.VIOLET, 0.20)),
                        new Stop(1, CardPalette.rgbaColor(10, 6, 26, 0.0))
                )
        );
        graphics.fillRect(0, 0, CardGeometry.CARD_WIDTH, CardGeometry.CARD_HEIGHT);
        // Узор из звёзд и ромбов
        for (int starIndex = 0; starIndex < 40; starIndex++) {
            double starX = 18.0 + (starIndex * 131 % 264);
            double starY = 16.0 + (starIndex * 71 % 488);
            if (starIndex % 4 == 0) {
                CardDrawingPrimitives.drawDiamond(graphics, starX, starY, 4, 7, CardPalette.goldColor(0.28));
            } else {
                CardDrawingPrimitives.drawStar(
                        graphics,
                        starX,
                        starY,
                        4,
                        4.5 + (starIndex % 3),
                        1.0,
                        0,
                        CardPalette.goldColor(0.20 + 0.05 * (starIndex % 3))
                );
            }
        }
        graphics.restore();

        CardDrawingPrimitives.strokeRoundRect(
                graphics,
                7,
                7,
                CardGeometry.CARD_WIDTH - 14,
                CardGeometry.CARD_HEIGHT - 14,
                18,
                18,
                CardPalette.goldColor(0.9),
                2.2
        );
        CardDrawingPrimitives.strokeRoundRect(
                graphics,
                15,
                15,
                CardGeometry.CARD_WIDTH - 30,
                CardGeometry.CARD_HEIGHT - 30,
                12,
                12,
                CardPalette.goldColor(0.38),
                1.0
        );
        CardDrawingPrimitives.strokeRoundRect(
                graphics,
                24,
                24,
                CardGeometry.CARD_WIDTH - 48,
                CardGeometry.CARD_HEIGHT - 48,
                8,
                8,
                CardPalette.goldColor(0.18),
                1.0
        );

        double centerX = 150, centerY = 260;
        // Мандала: концентрические круги, лучи и полумесяцы
        CardDrawingPrimitives.drawRing(graphics, centerX, centerY, 112, CardPalette.goldColor(0.55), 1.6);
        CardDrawingPrimitives.drawRing(graphics, centerX, centerY, 104, CardPalette.goldColor(0.25), 1.0);
        CardDrawingPrimitives.drawRing(graphics, centerX, centerY, 78, CardPalette.goldColor(0.70), 2.0);
        CardDrawingPrimitives.drawRing(graphics, centerX, centerY, 70, CardPalette.goldColor(0.28), 1.0);
        CardDrawingPrimitives.drawRing(graphics, centerX, centerY, 40, CardPalette.goldColor(0.45), 1.2);

        for (int rayIndex = 0; rayIndex < 16; rayIndex++) {
            double angle = Math.toRadians(rayIndex * 22.5);
            double innerRadius = (rayIndex % 2 == 0) ? 82 : 84;
            double outerRadius = (rayIndex % 2 == 0) ? 102 : 98;
            CardDrawingPrimitives.drawLine(
                    graphics,
                    centerX + Math.cos(angle) * innerRadius,
                    centerY + Math.sin(angle) * innerRadius,
                    centerX + Math.cos(angle) * outerRadius,
                    centerY + Math.sin(angle) * outerRadius,
                    (rayIndex % 2 == 0) ? 2.0 : 1.2,
                    CardPalette.goldColor((rayIndex % 2 == 0) ? 0.65 : 0.35)
            );
        }
        // Центральная восьмиконечная звезда
        CardDrawingPrimitives.drawStar(graphics, centerX, centerY, 8, 62, 22, 22.5, CardPalette.goldColor(0.30));
        CardDrawingPrimitives.drawStar(graphics, centerX, centerY, 8, 52, 18, 0, CardPalette.goldColor(0.75));
        CardDrawingPrimitives.drawStar(
                graphics,
                centerX,
                centerY,
                4,
                44,
                7,
                22.5,
                CardPalette.withAlpha(CardPalette.TEAL, 0.35)
        );
        CardDrawingPrimitives.drawRing(graphics, centerX, centerY, 18, CardPalette.goldColor(0.85), 1.6);
        CardDrawingPrimitives.drawDot(graphics, centerX, centerY, 6.5, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawDot(graphics, centerX, centerY, 3.2, CardPalette.TEAL);
        // Полумесяцы сверху и снизу
        CardDrawingPrimitives.drawCrescent(graphics, centerX, centerY - 148, 26, -90, CardPalette.goldColor(0.85));
        CardDrawingPrimitives.drawCrescent(graphics, centerX, centerY + 148, 26, 90, CardPalette.goldColor(0.85));
        CardDrawingPrimitives.drawStar(graphics, centerX, 62, 4, 10, 2.4, 0, CardPalette.goldColor(0.8));
        CardDrawingPrimitives.drawStar(graphics, centerX, 458, 4, 10, 2.4, 0, CardPalette.goldColor(0.8));
        // Углы
        CardDrawingPrimitives.drawStar(graphics, 44, 58, 4, 9, 2.2, 0, CardPalette.goldColor(0.55));
        CardDrawingPrimitives.drawStar(graphics, 256, 58, 4, 9, 2.2, 0, CardPalette.goldColor(0.55));
        CardDrawingPrimitives.drawStar(graphics, 44, 462, 4, 9, 2.2, 0, CardPalette.goldColor(0.55));
        CardDrawingPrimitives.drawStar(graphics, 256, 462, 4, 9, 2.2, 0, CardPalette.goldColor(0.55));
        CardDrawingPrimitives.drawDiamond(graphics, 150, 38, 5, 10, CardPalette.goldColor(0.7));
        CardDrawingPrimitives.drawDiamond(graphics, 150, 482, 5, 10, CardPalette.goldColor(0.7));
    }
}

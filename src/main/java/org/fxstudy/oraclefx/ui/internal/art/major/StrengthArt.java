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
public final class StrengthArt implements CardArt {
    @Override
    public void draw(GraphicsContext graphics) {
        CardDrawingPrimitives.drawGlow(graphics, 150, 260, 140, Color.web("#ffc857"), 0.30);
        // Гирлянда с розами
        graphics.setStroke(CardPalette.withAlpha(CardPalette.EMERALD, 0.55));
        graphics.setLineWidth(4);
        graphics.beginPath();
        graphics.moveTo(40, 128);
        graphics.quadraticCurveTo(150, 170, 260, 128);
        graphics.stroke();
        for (int leafIndex = 0; leafIndex < 7; leafIndex++) {
            double progress = leafIndex / 6.0;
            double leafX = 40 + 220 * progress;
            double archY = 128 + 4 * 21 * progress * (1 - progress);
            CardDrawingPrimitives.drawLeaf(
                    graphics,
                    leafX - 9,
                    archY,
                    14,
                    190,
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.8)
            );
            CardDrawingPrimitives.drawDot(
                    graphics,
                    leafX,
                    archY + 2,
                    5,
                    leafIndex % 2 == 0 ? CardPalette.CRIMSON : CardPalette.PALE_PINK
            );
        }
        // Женщина в светлом платье
        graphics.setFill(
                new LinearGradient(
                        0,
                        238,
                        0,
                        424,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#fff4e8")),
                        new Stop(1, Color.web("#e7b8c8"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(108, 234);
        graphics.lineTo(138, 234);
        graphics.bezierCurveTo(146, 300, 158, 372, 152, 424);
        graphics.lineTo(76, 424);
        graphics.bezierCurveTo(80, 356, 88, 286, 108, 234);
        graphics.closePath();
        graphics.fill();
        // Цветочный узор на платье
        for (int flowerIndex = 0; flowerIndex < 4; flowerIndex++) {
            CardDrawingPrimitives.drawDot(
                    graphics,
                    100.0 + flowerIndex * 9.0,
                    386.0 - flowerIndex * 30.0,
                    4.2,
                    flowerIndex % 2 == 0 ? CardPalette.CRIMSON : CardPalette.withAlpha(CardPalette.EMERALD, 0.8)
            );
            CardDrawingPrimitives.drawLeaf(
                    graphics,
                    100.0 + flowerIndex * 9.0,
                    386.0 - flowerIndex * 30.0,
                    11,
                    30.0 + flowerIndex * 40.0,
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.65)
            );
        }
        CardDrawingPrimitives.drawDot(graphics, 118, 206, 17, CardPalette.SKIN);
        graphics.setFill(Color.web("#b9793f"));
        graphics.beginPath();
        graphics.moveTo(101, 208);
        graphics.quadraticCurveTo(100, 180, 118, 184);
        graphics.quadraticCurveTo(136, 180, 135, 208);
        graphics.quadraticCurveTo(128, 194, 118, 194);
        graphics.quadraticCurveTo(108, 194, 101, 208);
        graphics.closePath();
        graphics.fill();
        // Бесконечность над головой
        CardDrawingPrimitives.drawGlow(graphics, 118, 156, 32, Color.web("#ffc857"), 0.4);
        graphics.setStroke(CardPalette.goldColor(0.95));
        graphics.setLineWidth(3.4);
        graphics.strokeOval(88, 145, 32, 19);
        graphics.strokeOval(118, 145, 32, 19);
        // Руки к пасти льва
        CardDrawingPrimitives.drawLine(graphics, 130, 252, 166, 296, 7, CardPalette.SKIN);
        CardDrawingPrimitives.drawLine(graphics, 130, 262, 172, 310, 7, CardPalette.SKIN);
        CardDrawingPrimitives.drawDot(graphics, 172, 298, 6, CardPalette.SKIN);
        CardDrawingPrimitives.drawDot(graphics, 176, 312, 6, CardPalette.SKIN);
        // Лев
        CardDrawingPrimitives.drawGlow(graphics, 190, 330, 76, Color.web("#ffb347"), 0.35);
        graphics.setFill(Color.web("#a96a2c"));
        graphics.fillOval(146, 356, 98, 54);
        // Лапы
        graphics.setFill(Color.web("#c88a3e"));
        graphics.fillRoundRect(154, 392, 18, 36, 9, 9);
        graphics.fillRoundRect(210, 392, 18, 36, 9, 9);
        // Хвост
        graphics.setStroke(Color.web("#c88a3e"));
        graphics.setLineWidth(6);
        graphics.beginPath();
        graphics.moveTo(240, 372);
        graphics.quadraticCurveTo(266, 360, 260, 330);
        graphics.stroke();
        CardDrawingPrimitives.drawDot(graphics, 260, 326, 8, Color.web("#8a5420"));
        // Грива
        CardDrawingPrimitives.drawStar(graphics, 190, 328, 18, 56, 40, 8, Color.web("#d99a3e"));
        CardDrawingPrimitives.drawStar(graphics, 190, 328, 18, 48, 36, 0, Color.web("#b8772c"));
        CardDrawingPrimitives.drawDot(graphics, 190, 328, 36, Color.web("#e2ae57"));
        // Морда
        CardDrawingPrimitives.drawDot(graphics, 190, 328, 23, CardPalette.HONEY_GOLD);
        CardDrawingPrimitives.drawDot(graphics, 174, 320, 9, CardPalette.HONEY_GOLD);
        CardDrawingPrimitives.drawDot(graphics, 206, 320, 9, CardPalette.HONEY_GOLD);
        CardDrawingPrimitives.drawDot(graphics, 181, 322, 3, CardPalette.DARK_PLUM);
        CardDrawingPrimitives.drawDot(graphics, 199, 322, 3, CardPalette.DARK_PLUM);
        graphics.setFill(CardPalette.DARK_BRONZE);
        graphics.fillPolygon(new double[] {185, 195, 190}, new double[] {330, 330, 338}, 3);
        graphics.setStroke(CardPalette.DARK_BRONZE);
        graphics.setLineWidth(2.2);
        graphics.beginPath();
        graphics.moveTo(190, 338);
        graphics.quadraticCurveTo(182, 346, 176, 340);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(190, 338);
        graphics.quadraticCurveTo(198, 346, 204, 340);
        graphics.stroke();
        // Розы внизу
        for (int roseIndex = 0; roseIndex < 3; roseIndex++) {
            double roseX = 62.0 + roseIndex * 88.0;
            CardDrawingPrimitives.drawLeaf(
                    graphics,
                    roseX,
                    430,
                    20,
                    roseIndex % 2 == 0 ? -40 : 220,
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.8)
            );
            CardDrawingPrimitives.drawDot(graphics, roseX, 424, 8, CardPalette.CRIMSON);
            CardDrawingPrimitives.drawDot(graphics, roseX - 2, 422, 3, CardPalette.PALE_PINK);
        }
        CardDrawingPrimitives.drawLine(
                graphics,
                40,
                438,
                260,
                438,
                1.6,
                CardPalette.withAlpha(CardPalette.EMERALD, 0.45)
        );
    }
}

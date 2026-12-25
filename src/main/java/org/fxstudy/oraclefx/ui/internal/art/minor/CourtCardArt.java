package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.ui.internal.art.CardDrawingPrimitives;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;
import org.fxstudy.oraclefx.ui.internal.art.CardVisuals;

/**
 * Придворные карты: каркас, трон и атрибуты.
 */
@Deprecated(forRemoval = true)
public final class CourtCardArt {
    private CourtCardArt() {
    }

    public static void drawCourtCard(GraphicsContext graphics, Card card, Color accent) {
        SuitBackdropArt.drawSuitBackdrop(graphics, CardVisuals.cardSuit(card));
        // 0 Паж, 1 Рыцарь, 2 Королева, 3 Король
        int courtRank = CardVisuals.courtRank(card);
        double centerX = 150;
        CardDrawingPrimitives.drawGlow(graphics, centerX, 250, 130, accent, 0.26);
        drawCourtThrone(graphics, card, centerX, accent);
        // Мантия и плечи
        double shoulderY = courtRank == 0 ? 310 : 300;
        graphics.setFill(
                new LinearGradient(
                        0,
                        shoulderY,
                        0,
                        450,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, CardPalette.mixColors(accent, Color.web("#2a1655"), 0.35)),
                        new Stop(1, Color.web("#170c36"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(centerX - 16, 262);
        graphics.bezierCurveTo(centerX - 56, shoulderY - 6, centerX - 68, shoulderY + 62, centerX - 78, 444);
        graphics.lineTo(centerX + 78, 444);
        graphics.bezierCurveTo(centerX + 68, shoulderY + 62, centerX + 56, shoulderY - 6, centerX + 16, 262);
        graphics.closePath();
        graphics.fill();
        // Золотая отделка мантии
        graphics.setStroke(CardPalette.goldColor(0.75));
        graphics.setLineWidth(2.2);
        graphics.beginPath();
        graphics.moveTo(centerX - 16, 262);
        graphics.bezierCurveTo(centerX - 40, shoulderY - 2, centerX - 56, shoulderY + 30, centerX - 62, 444);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(centerX + 16, 262);
        graphics.bezierCurveTo(centerX + 40, shoulderY - 2, centerX + 56, shoulderY + 30, centerX + 62, 444);
        graphics.stroke();
        // Королевский/рыцарский декор плеч
        if (courtRank == 1) {
            graphics.setFill(CardPalette.withAlpha(CardPalette.STEEL, 0.75));
            graphics.fillOval(centerX - 72, shoulderY + 4, 42, 34);
            graphics.fillOval(centerX + 30, shoulderY + 4, 42, 34);
            graphics.setStroke(CardPalette.goldColor(0.7));
            graphics.setLineWidth(1.6);
            graphics.strokeOval(centerX - 72, shoulderY + 4, 42, 34);
            graphics.strokeOval(centerX + 30, shoulderY + 4, 42, 34);
        }
        CourtFaceArt.drawCourtHead(graphics, card, courtRank, centerX, accent);
        // Украшение на груди: символ масти
        CardDrawingPrimitives.drawGlow(graphics, centerX, 352, 46, accent, 0.35);
        switch (CardVisuals.cardSuit(card)) {
            case PENTACLES -> CardDrawingPrimitives.drawPentacleIcon(graphics, centerX, 352, 27, 1.2);
            case CUPS -> CardDrawingPrimitives.drawCupIcon(graphics, centerX, 354, 13.0);
            case WANDS -> CardDrawingPrimitives.drawWandIcon(graphics, centerX, 354, 56, -8, 1.15);
            case SWORDS -> CardDrawingPrimitives.drawSwordIcon(graphics, centerX, 354, 66, 0, 1.2);
        }
        drawCourtScepter(graphics, centerX, courtRank, accent);
        graphics.setFill(CardPalette.rgbaColor(10, 6, 26, 0.55));
        graphics.fillRoundRect(56, 432, 188, 18, 9, 9);
        CardDrawingPrimitives.drawLine(graphics, 68, 432, 232, 432, 1.0, CardPalette.goldColor(0.35));
    }

    private static void drawCourtThrone(GraphicsContext graphics, Card card, double centerX, Color accent) {
        // Тронная арка
        graphics.setFill(
                new LinearGradient(
                        0,
                        100,
                        0,
                        440,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, CardPalette.withAlpha(accent, 0.20)),
                        new Stop(1, CardPalette.rgbaColor(8, 4, 20, 0.15))
                )
        );
        graphics.fillRoundRect(66, 104, 168, 336, 60, 60);
        CardDrawingPrimitives.strokeRoundRect(graphics, 66, 104, 168, 336, 60, 60, CardPalette.goldColor(0.6), 2.0);
        CardDrawingPrimitives.strokeRoundRect(graphics, 75, 113, 150, 318, 52, 52, CardPalette.goldColor(0.25), 1.0);
        CardDrawingPrimitives.drawStar(graphics, centerX, 104, 4, 11, 2.6, 0, CardPalette.goldColor(0.85));
        CardDrawingPrimitives.drawStar(graphics, 78, 168, 4, 6, 1.4, 0, CardPalette.goldColor(0.55));
        CardDrawingPrimitives.drawStar(graphics, 222, 168, 4, 6, 1.4, 0, CardPalette.goldColor(0.55));
        // Символы масти на фоне
        switch (CardVisuals.cardSuit(card)) {
            case CUPS -> {
                CardDrawingPrimitives.drawCrescent(
                        graphics,
                        100,
                        190,
                        16,
                        -20,
                        CardPalette.withAlpha(CardPalette.TEAL, 0.45)
                );
                CardDrawingPrimitives.drawRing(
                        graphics,
                        204,
                        388,
                        18,
                        CardPalette.withAlpha(CardPalette.TEAL, 0.28),
                        1.5
                );
            }
            case WANDS -> {
                for (int rayIndex = 0; rayIndex < 5; rayIndex++) {
                    double angle = Math.toRadians(rayIndex * 72.0 - 90.0);
                    CardDrawingPrimitives.drawLine(
                            graphics,
                            centerX + Math.cos(angle) * 76,
                            330 + Math.sin(angle) * 76,
                            centerX + Math.cos(angle) * 96,
                            330 + Math.sin(angle) * 96,
                            2,
                            CardPalette.withAlpha(CardPalette.EMBER, 0.35)
                    );
                }
            }
            case SWORDS -> {
                // у мечей облака только в верхней части — низ оставляем чистым под мантию
            }
            case PENTACLES -> {
                for (int leafIndex = 0; leafIndex < 4; leafIndex++) {
                    CardDrawingPrimitives.drawLeaf(
                            graphics,
                            88.0 + leafIndex * 6.0,
                            390.0 - leafIndex * 16.0,
                            15,
                            leafIndex % 2 == 0 ? -30 : 30,
                            CardPalette.withAlpha(CardPalette.EMERALD, 0.4)
                    );
                    CardDrawingPrimitives.drawLeaf(
                            graphics,
                            212.0 - leafIndex * 6.0,
                            390.0 - leafIndex * 16.0,
                            15,
                            leafIndex % 2 == 0 ? 30 : -30,
                            CardPalette.withAlpha(CardPalette.EMERALD, 0.4)
                    );
                }
            }
        }
    }

    private static void drawCourtScepter(GraphicsContext graphics, double centerX, int courtRank, Color accent) {
        // Скипетр/атрибут в руке (для Короля и Королевы)
        if (courtRank >= 2) {
            double direction = courtRank == 2 ? -1 : 1;
            double scepterX = centerX + direction * 82;
            CardDrawingPrimitives.drawLine(graphics, scepterX, 282, scepterX, 404, 5, CardPalette.goldColor(0.85));
            CardDrawingPrimitives.drawGlow(graphics, scepterX, 276, 20, accent, 0.45);
            if (courtRank == 2) {
                CardDrawingPrimitives.drawCrescent(graphics, scepterX, 272, 14, 0, CardPalette.TEAL);
            } else {
                CardDrawingPrimitives.drawStar(graphics, scepterX, 272, 4, 16, 4, 0, CardPalette.goldColor(0.98));
                CardDrawingPrimitives.drawDot(graphics, scepterX, 272, 5, accent);
            }
            CardDrawingPrimitives.drawDot(graphics, scepterX, 400, 5.5, CardPalette.goldColor(0.95));
        }
        // Лента-подпись под фигурой
    }
}

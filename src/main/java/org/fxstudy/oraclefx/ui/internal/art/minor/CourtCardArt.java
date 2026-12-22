package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.ui.internal.art.CardRenderUtils;

/**
 * Придворные карты: каркас, трон и атрибуты.
 */
public final class CourtArt {
    private CourtArt() {
    }

    public static void drawCourt(GraphicsContext graphics, Card card, Color accent) {
        SuitBackdropArt.drawSuitBackdrop(graphics, CardRenderUtils.suit(card));
        // 0 Page, 1 Knight, 2 Queen, 3 King
        int rank = CardRenderUtils.courtRank(card);
        double cx = 150;
        CardRenderUtils.glow(graphics, cx, 250, 130, CardRenderUtils.accentHex(accent), 0.26);
        drawCourtThrone(graphics, card, cx, accent);
        // Мантия и плечи
        double shoulderY = rank == 0 ? 310 : 300;
        graphics.setFill(
                new LinearGradient(
                        0,
                        shoulderY,
                        0,
                        450,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, CardRenderUtils.mix(accent, Color.web("#2a1655"), 0.35)),
                        new Stop(1, Color.web("#170c36"))
                )
        );
        graphics.beginPath();
        graphics.moveTo(cx - 16, 262);
        graphics.bezierCurveTo(cx - 56, shoulderY - 6, cx - 68, shoulderY + 62, cx - 78, 444);
        graphics.lineTo(cx + 78, 444);
        graphics.bezierCurveTo(cx + 68, shoulderY + 62, cx + 56, shoulderY - 6, cx + 16, 262);
        graphics.closePath();
        graphics.fill();
        // Золотая отделка мантии
        graphics.setStroke(CardRenderUtils.gold(0.75));
        graphics.setLineWidth(2.2);
        graphics.beginPath();
        graphics.moveTo(cx - 16, 262);
        graphics.bezierCurveTo(cx - 40, shoulderY - 2, cx - 56, shoulderY + 30, cx - 62, 444);
        graphics.stroke();
        graphics.beginPath();
        graphics.moveTo(cx + 16, 262);
        graphics.bezierCurveTo(cx + 40, shoulderY - 2, cx + 56, shoulderY + 30, cx + 62, 444);
        graphics.stroke();
        // Королевский/рыцарский декор плеч
        if (rank == 1) {
            graphics.setFill(CardRenderUtils.alpha(CardRenderUtils.STEEL, 0.75));
            graphics.fillOval(cx - 72, shoulderY + 4, 42, 34);
            graphics.fillOval(cx + 30, shoulderY + 4, 42, 34);
            graphics.setStroke(CardRenderUtils.gold(0.7));
            graphics.setLineWidth(1.6);
            graphics.strokeOval(cx - 72, shoulderY + 4, 42, 34);
            graphics.strokeOval(cx + 30, shoulderY + 4, 42, 34);
        }
        CourtFaceArt.drawCourtHead(graphics, card, rank, cx, accent);
        // Украшение на груди: символ масти
        CardRenderUtils.glow(graphics, cx, 352, 46, CardRenderUtils.accentHex(accent), 0.35);
        switch (CardRenderUtils.suit(card)) {
            case PENTACLES -> CardRenderUtils.pentacleIcon(graphics, cx, 352, 27, 1.2);
            case CUPS -> CardRenderUtils.cupIcon(graphics, cx, 354, 13.0);
            case WANDS -> CardRenderUtils.wandIcon(graphics, cx, 354, 56, -8, 1.15);
            case SWORDS -> CardRenderUtils.swordIcon(graphics, cx, 354, 66, 0, 1.2);
        }
        drawCourtScepter(graphics, cx, rank, accent);
        graphics.setFill(CardRenderUtils.rgba(10, 6, 26, 0.55));
        graphics.fillRoundRect(56, 432, 188, 18, 9, 9);
        CardRenderUtils.line(graphics, 68, 432, 232, 432, 1.0, CardRenderUtils.gold(0.35));
    }

    private static void drawCourtThrone(GraphicsContext graphics, Card card, double cx, Color accent) {
        // Тронная арка
        graphics.setFill(
                new LinearGradient(
                        0,
                        100,
                        0,
                        440,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, CardRenderUtils.alpha(accent, 0.20)),
                        new Stop(1, CardRenderUtils.rgba(8, 4, 20, 0.15))
                )
        );
        graphics.fillRoundRect(66, 104, 168, 336, 60, 60);
        CardRenderUtils.strokeRoundRect(graphics, 66, 104, 168, 336, 60, 60, CardRenderUtils.gold(0.6), 2.0);
        CardRenderUtils.strokeRoundRect(graphics, 75, 113, 150, 318, 52, 52, CardRenderUtils.gold(0.25), 1.0);
        CardRenderUtils.star(graphics, cx, 104, 4, 11, 2.6, 0, CardRenderUtils.gold(0.85));
        CardRenderUtils.star(graphics, 78, 168, 4, 6, 1.4, 0, CardRenderUtils.gold(0.55));
        CardRenderUtils.star(graphics, 222, 168, 4, 6, 1.4, 0, CardRenderUtils.gold(0.55));
        // Символы масти на фоне
        switch (CardRenderUtils.suit(card)) {
            case CUPS -> {
                CardRenderUtils.crescent(graphics, 100, 190, 16, -20, CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.45));
                CardRenderUtils.ring(graphics, 204, 388, 18, CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.28), 1.5);
            }
            case WANDS -> {
                for (int i = 0; i < 5; i++) {
                    double a = Math.toRadians(i * 72.0 - 90.0);
                    CardRenderUtils.line(
                            graphics,
                            cx + Math.cos(a) * 76,
                            330 + Math.sin(a) * 76,
                            cx + Math.cos(a) * 96,
                            330 + Math.sin(a) * 96,
                            2,
                            CardRenderUtils.alpha(CardRenderUtils.EMBER, 0.35)
                    );
                }
            }
            case SWORDS -> {
                // у мечей облака только в верхней части — низ оставляем чистым под мантию
            }
            case PENTACLES -> {
                for (int i = 0; i < 4; i++) {
                    CardRenderUtils.leaf(
                            graphics,
                            88.0 + i * 6.0,
                            390.0 - i * 16.0,
                            15,
                            i % 2 == 0 ? -30 : 30,
                            CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.4)
                    );
                    CardRenderUtils.leaf(
                            graphics,
                            212.0 - i * 6.0,
                            390.0 - i * 16.0,
                            15,
                            i % 2 == 0 ? 30 : -30,
                            CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.4)
                    );
                }
            }
        }
    }

    private static void drawCourtScepter(GraphicsContext graphics, double cx, int rank, Color accent) {
        // Скипетр/атрибут в руке (для Короля и Королевы)
        if (rank >= 2) {
            double side = rank == 2 ? -1 : 1;
            double x = cx + side * 82;
            CardRenderUtils.line(graphics, x, 282, x, 404, 5, CardRenderUtils.gold(0.85));
            CardRenderUtils.glow(graphics, x, 276, 20, CardRenderUtils.accentHex(accent), 0.45);
            if (rank == 2) {
                CardRenderUtils.crescent(graphics, x, 272, 14, 0, CardRenderUtils.TEAL);
            } else {
                CardRenderUtils.star(graphics, x, 272, 4, 16, 4, 0, CardRenderUtils.gold(0.98));
                CardRenderUtils.dot(graphics, x, 272, 5, accent);
            }
            CardRenderUtils.dot(graphics, x, 400, 5.5, CardRenderUtils.gold(0.95));
        }
        // Лента-подпись под фигурой
    }
}

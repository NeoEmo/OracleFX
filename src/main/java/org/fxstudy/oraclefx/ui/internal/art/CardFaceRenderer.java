package org.fxstudy.oraclefx.ui.internal.art;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.FontWeight;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.ui.internal.art.major.MajorArcanaRenderer;
import org.fxstudy.oraclefx.ui.internal.art.minor.MinorArcanaRenderer;

@Deprecated(forRemoval = true)
final class CardFaceRenderer {
    private CardFaceRenderer() {
    }

    static void drawCard(GraphicsContext graphics, Card card) {
        Color accent = CardVisuals.accentColor(card);
        drawCardBase(graphics, accent);
        graphics.save();
        // Внутренняя область иллюстрации
        graphics.beginPath();
        graphics.rect(22, 76, 256, 388);
        graphics.closePath();
        graphics.clip();
        if (CardVisuals.isMajorArcana(card)) {
            MajorArcanaRenderer.drawMajorArcana(graphics, CardVisuals.cardNumber(card));
        } else if (CardVisuals.cardNumber(card) <= 10) {
            if (CardVisuals.cardNumber(card) == 1) {
                MinorArcanaRenderer.drawAce(graphics, CardVisuals.cardSuit(card), accent);
            } else {
                MinorArcanaRenderer.drawNumberedCard(
                        graphics,
                        CardVisuals.cardSuit(card),
                        CardVisuals.cardNumber(card),
                        accent
                );
            }
        } else {
            MinorArcanaRenderer.drawCourtCard(graphics, card, accent);
        }
        graphics.restore();
        drawFrameOverlay(graphics, card);
    }

    static void drawCardBase(GraphicsContext graphics, Color accent) {
        Paint basePaint = new LinearGradient(
                0,
                0,
                0,
                CardGeometry.CARD_HEIGHT,
                false,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#241750")),
                new Stop(0.45, Color.web("#160e36")),
                new Stop(1, Color.web("#0a061a"))
        );
        graphics.setFill(basePaint);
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
                        250,
                        230,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, CardPalette.withAlpha(accent, 0.30)),
                        new Stop(0.55, CardPalette.withAlpha(accent, 0.10)),
                        new Stop(1, CardPalette.withAlpha(accent, 0.0))
                )
        );
        graphics.fillRect(0, 0, CardGeometry.CARD_WIDTH, CardGeometry.CARD_HEIGHT);
        // Лёгкая звёздная пыль
        for (int dustIndex = 0; dustIndex < 26; dustIndex++) {
            double dustX = 16.0 + (dustIndex * 97 % 268);
            double dustY = 18.0 + (dustIndex * 53 % 484);
            CardDrawingPrimitives.drawDot(
                    graphics,
                    dustX,
                    dustY,
                    0.7 + (dustIndex % 3) * 0.35,
                    CardPalette.withAlpha(accent, 0.16 + 0.04 * (dustIndex % 4))
            );
        }
        graphics.restore();
    }

    static void drawFrameOverlay(GraphicsContext graphics, Card card) {
        // Тонкая вуаль под верхней и нижней подписью
        graphics.setFill(
                new LinearGradient(
                        0,
                        0,
                        0,
                        80,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(9, 5, 22, 0.92)),
                        new Stop(1, Color.rgb(9, 5, 22, 0.0))
                )
        );
        graphics.fillRect(12, 12, 276, 68);
        graphics.setFill(
                new LinearGradient(
                        0,
                        450,
                        0,
                        508,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(9, 5, 22, 0.0)),
                        new Stop(1, Color.rgb(9, 5, 22, 0.94))
                )
        );
        graphics.fillRect(12, 450, 276, 60);
        // Двойная золотая рамка
        CardDrawingPrimitives.strokeRoundRect(
                graphics,
                7,
                7,
                CardGeometry.CARD_WIDTH - 14,
                CardGeometry.CARD_HEIGHT - 14,
                18,
                18,
                CardPalette.goldColor(0.9),
                2.0
        );
        CardDrawingPrimitives.strokeRoundRect(
                graphics,
                14,
                14,
                CardGeometry.CARD_WIDTH - 28,
                CardGeometry.CARD_HEIGHT - 28,
                12,
                12,
                CardPalette.goldColor(0.36),
                1.0
        );
        // Уголки
        CardDrawingPrimitives.drawStar(graphics, 159, 28, 4, 5.2, 1.3, 0, CardPalette.goldColor(0.8));
        CardDrawingPrimitives.drawStar(
                graphics,
                CardGeometry.CARD_WIDTH - 159,
                28,
                4,
                5.2,
                1.3,
                0,
                CardPalette.goldColor(0.8)
        );
        // Нижняя пара — по бокам от названия, чтобы не накладываться на подпись
        CardDrawingPrimitives.drawStar(graphics, 30, 491, 4, 4.5, 1.15, 0, CardPalette.goldColor(0.8));
        CardDrawingPrimitives.drawStar(
                graphics,
                CardGeometry.CARD_WIDTH - 30,
                491,
                4,
                4.5,
                1.15,
                0,
                CardPalette.goldColor(0.8)
        );
        // Боковые ромбики
        CardDrawingPrimitives.drawDiamond(graphics, 15, 180, 4, 8, CardPalette.goldColor(0.55));
        CardDrawingPrimitives.drawDiamond(graphics, 15, 340, 4, 8, CardPalette.goldColor(0.55));
        CardDrawingPrimitives.drawDiamond(
                graphics,
                CardGeometry.CARD_WIDTH - 15,
                180,
                4,
                8,
                CardPalette.goldColor(0.55)
        );
        CardDrawingPrimitives.drawDiamond(
                graphics,
                CardGeometry.CARD_WIDTH - 15,
                340,
                4,
                8,
                CardPalette.goldColor(0.55)
        );
        // Верхний разделитель
        CardDrawingPrimitives.drawLine(graphics, 44, 68, 118, 68, 1.0, CardPalette.goldColor(0.45));
        CardDrawingPrimitives.drawLine(graphics, 182, 68, 256, 68, 1.0, CardPalette.goldColor(0.45));
        CardDrawingPrimitives.drawStar(graphics, 150, 68, 4, 5.0, 1.2, 0, CardPalette.goldColor(0.85));
        // Нижний разделитель
        CardDrawingPrimitives.drawLine(graphics, 44, 470, 118, 470, 1.0, CardPalette.goldColor(0.45));
        CardDrawingPrimitives.drawLine(graphics, 182, 470, 256, 470, 1.0, CardPalette.goldColor(0.45));
        CardDrawingPrimitives.drawStar(graphics, 150, 470, 4, 5.0, 1.2, 0, CardPalette.goldColor(0.85));
        // Верхний ранг
        String topLabel = CardVisuals.cardTopLabel(card, InterfaceLanguage.RU);
        double topFontSize = CardVisuals.isCourtCard(card) ? 13.0 : 21.0;
        CardDrawingPrimitives.drawText(
                graphics,
                topLabel,
                150,
                47,
                topFontSize,
                FontWeight.BOLD,
                CardPalette.goldColor(0.97),
                0.10
        );
        if (!CardVisuals.isMajorArcana(card)) {
            // Маленькие значки масти по бокам от ранга
            CardDrawingPrimitives.drawMiniSuit(graphics, CardVisuals.cardSuit(card), 84, 47, 0.55);
            CardDrawingPrimitives.drawMiniSuit(graphics, CardVisuals.cardSuit(card), 216, 47, 0.55);
        }
        // Название карты
        String captionText = CardVisuals.cardCaption(card, InterfaceLanguage.RU);
        double captionFontSize = 15.0;
        while (captionFontSize > 9.0 && captionText.length() * captionFontSize * 0.70 > 228) {
            captionFontSize -= 0.5;
        }
        CardDrawingPrimitives.drawText(
                graphics,
                captionText,
                150,
                491,
                captionFontSize,
                FontWeight.BOLD,
                CardPalette.goldColor(0.97),
                0.06
        );
    }
}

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
import org.fxstudy.oraclefx.ui.internal.art.major.MajorArcanaRenderer;
import org.fxstudy.oraclefx.ui.internal.art.minor.MinorArcanaRenderer;

final class CardFaceRenderer {
    private CardFaceRenderer() {
    }

    static void drawCard(GraphicsContext graphics, Card card) {
        Color accent = CardRenderUtils.accentFor(card);
        drawBase(graphics, accent);
        graphics.save();
        // Внутренняя область иллюстрации
        graphics.beginPath();
        graphics.rect(22, 76, 256, 388);
        graphics.closePath();
        graphics.clip();
        if (CardRenderUtils.isMajor(card)) {
            MajorArcanaRenderer.drawMajor(graphics, CardRenderUtils.number(card));
        } else if (CardRenderUtils.number(card) <= 10) {
            if (CardRenderUtils.number(card) == 1) {
                MinorArcanaRenderer.drawAce(graphics, CardRenderUtils.suit(card), accent);
            } else {
                MinorArcanaRenderer.drawPips(graphics, CardRenderUtils.suit(card), CardRenderUtils.number(card), accent);
            }
        } else {
            MinorArcanaRenderer.drawCourt(graphics, card, accent);
        }
        graphics.restore();
        drawFrameOverlay(graphics, card);
    }

    static void drawBase(GraphicsContext graphics, Color accent) {
        Paint base = new LinearGradient(
                0,
                0,
                0,
                CardRenderUtils.CARD_HEIGHT,
                false,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#241750")),
                new Stop(0.45, Color.web("#160e36")),
                new Stop(1, Color.web("#0a061a"))
        );
        graphics.setFill(base);
        graphics.fillRoundRect(0, 0, CardRenderUtils.CARD_WIDTH, CardRenderUtils.CARD_HEIGHT, 22, 22);

        graphics.save();
        graphics.beginPath();
        CardRenderUtils.roundRectPath(
                graphics,
                1,
                1,
                CardRenderUtils.CARD_WIDTH - 2,
                CardRenderUtils.CARD_HEIGHT - 2,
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
                        new Stop(0, CardRenderUtils.alpha(accent, 0.30)),
                        new Stop(0.55, CardRenderUtils.alpha(accent, 0.10)),
                        new Stop(1, CardRenderUtils.alpha(accent, 0.0))
                )
        );
        graphics.fillRect(0, 0, CardRenderUtils.CARD_WIDTH, CardRenderUtils.CARD_HEIGHT);
        // Лёгкая звёздная пыль
        for (int i = 0; i < 26; i++) {
            double x = 16.0 + (i * 97 % 268);
            double y = 18.0 + (i * 53 % 484);
            CardRenderUtils.dot(
                    graphics,
                    x,
                    y,
                    0.7 + (i % 3) * 0.35,
                    CardRenderUtils.alpha(accent, 0.16 + 0.04 * (i % 4))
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
        CardRenderUtils.strokeRoundRect(
                graphics,
                7,
                7,
                CardRenderUtils.CARD_WIDTH - 14,
                CardRenderUtils.CARD_HEIGHT - 14,
                18,
                18,
                CardRenderUtils.gold(0.9),
                2.0
        );
        CardRenderUtils.strokeRoundRect(
                graphics,
                14,
                14,
                CardRenderUtils.CARD_WIDTH - 28,
                CardRenderUtils.CARD_HEIGHT - 28,
                12,
                12,
                CardRenderUtils.gold(0.36),
                1.0
        );
        // Уголки
        CardRenderUtils.star(graphics, 159, 28, 4, 5.2, 1.3, 0, CardRenderUtils.gold(0.8));
        CardRenderUtils.star(graphics, CardRenderUtils.CARD_WIDTH - 159, 28, 4, 5.2, 1.3, 0, CardRenderUtils.gold(0.8));
        // Нижняя пара — по бокам от названия, чтобы не накладываться на подпись
        CardRenderUtils.star(graphics, 30, 491, 4, 4.5, 1.15, 0, CardRenderUtils.gold(0.8));
        CardRenderUtils.star(graphics, CardRenderUtils.CARD_WIDTH - 30, 491, 4, 4.5, 1.15, 0, CardRenderUtils.gold(0.8));
        // Боковые ромбики
        CardRenderUtils.diamond(graphics, 15, 180, 4, 8, CardRenderUtils.gold(0.55));
        CardRenderUtils.diamond(graphics, 15, 340, 4, 8, CardRenderUtils.gold(0.55));
        CardRenderUtils.diamond(graphics, CardRenderUtils.CARD_WIDTH - 15, 180, 4, 8, CardRenderUtils.gold(0.55));
        CardRenderUtils.diamond(graphics, CardRenderUtils.CARD_WIDTH - 15, 340, 4, 8, CardRenderUtils.gold(0.55));
        // Верхний разделитель
        CardRenderUtils.line(graphics, 44, 68, 118, 68, 1.0, CardRenderUtils.gold(0.45));
        CardRenderUtils.line(graphics, 182, 68, 256, 68, 1.0, CardRenderUtils.gold(0.45));
        CardRenderUtils.star(graphics, 150, 68, 4, 5.0, 1.2, 0, CardRenderUtils.gold(0.85));
        // Нижний разделитель
        CardRenderUtils.line(graphics, 44, 470, 118, 470, 1.0, CardRenderUtils.gold(0.45));
        CardRenderUtils.line(graphics, 182, 470, 256, 470, 1.0, CardRenderUtils.gold(0.45));
        CardRenderUtils.star(graphics, 150, 470, 4, 5.0, 1.2, 0, CardRenderUtils.gold(0.85));
        // Верхний ранг
        String top = CardRenderUtils.topLabel(card);
        double topSize = CardRenderUtils.court(card) ? 13.0 : 21.0;
        CardRenderUtils.text(graphics, top, 150, 47, topSize, FontWeight.BOLD, CardRenderUtils.gold(0.97), 0.10);
        if (!CardRenderUtils.isMajor(card)) {
            // Маленькие значки масти по бокам от ранга
            CardRenderUtils.drawMiniSuit(graphics, CardRenderUtils.suit(card), 84, 47, 0.55);
            CardRenderUtils.drawMiniSuit(graphics, CardRenderUtils.suit(card), 216, 47, 0.55);
        }
        // Название карты
        String caption = CardRenderUtils.caption(card);
        double size = 15.0;
        while (size > 9.0 && caption.length() * size * 0.70 > 228) {
            size -= 0.5;
        }
        CardRenderUtils.text(graphics, caption, 150, 491, size, FontWeight.BOLD, CardRenderUtils.gold(0.97), 0.06);
    }
}

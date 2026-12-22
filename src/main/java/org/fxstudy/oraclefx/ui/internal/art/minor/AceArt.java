package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import org.fxstudy.oraclefx.logic.model.card.Suit;
import org.fxstudy.oraclefx.ui.internal.art.CardRenderUtils;

/**
 * Иллюстрации тузов (расклад на одну карту).
 */
public final class AceArt {
    private AceArt() {
    }

    public static void drawAce(GraphicsContext graphics, Suit suit, Color accent) {
        SuitBackdropArt.drawSuitBackdrop(graphics, suit);
        double cx = 150;
        double cy = 262;
        CardRenderUtils.glow(graphics, cx, cy, 118, CardRenderUtils.accentHex(accent), 0.34);
        switch (suit) {
            case CUPS -> drawAceCups(graphics);
            case WANDS -> drawAceWands(graphics);
            case SWORDS -> drawAceSwords(graphics);
            case PENTACLES -> drawAcePentacles(graphics);
        }
    }

    private static void drawAceCups(GraphicsContext graphics) {
        CardRenderUtils.cloudPuff(graphics, 150, 128, 54, CardRenderUtils.rgba(220, 210, 245, 0.22));
        // Голубь с облаткой
        CardRenderUtils.dove(graphics, 150, 128, 0.9, CardRenderUtils.IVORY);
        CardRenderUtils.dot(graphics, 150, 150, 8, CardRenderUtils.gold(0.95));
        CardRenderUtils.ring(graphics, 150, 150, 8, CardRenderUtils.gold(0.9), 1.4);
        // Потоки воды
        for (int i = 0; i < 5; i++) {
            double sx = 114.0 + i * 18.0;
            CardRenderUtils.wavyLine(
                    graphics,
                    sx,
                    248,
                    sx - 14 + i * 7,
                    378,
                    6,
                    9,
                    CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.72 - i * 0.07),
                    2.4
            );
        }
        CardRenderUtils.cupIcon(graphics, 150, 210, 29.0);
        // Лотос у подножия
        CardRenderUtils.lotus(graphics, 150, 392, 1.25, Color.web("#ffc0d4"), CardRenderUtils.TEAL);
        CardRenderUtils.wavyLine(
                graphics,
                42,
                426,
                258,
                426,
                8,
                8,
                CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.5),
                2.4
        );
        CardRenderUtils.wavyLine(
                graphics,
                62,
                442,
                238,
                442,
                8,
                8,
                CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.32),
                2.0
        );
    }

    private static void drawAceWands(GraphicsContext graphics) {
        CardRenderUtils.cloudPuff(graphics, 108, 140, 46, CardRenderUtils.rgba(220, 210, 245, 0.20));
        // Рука из облака держит жезл
        graphics.setFill(CardRenderUtils.SKIN);
        graphics.fillRoundRect(104, 120, 38, 26, 12, 12);
        graphics.setStroke(CardRenderUtils.SKIN);
        graphics.setLineWidth(8);
        graphics.strokeLine(138, 124, 158, 136);
        graphics.strokeLine(136, 144, 160, 146);
        CardRenderUtils.wandIcon(graphics, 150, 262, 180, -8, 2.7);
        for (int i = 0; i < 8; i++) {
            double x = 78.0 + (i * 53.0 % 150.0);
            double y = 100.0 + (i * 61.0 % 90.0);
            CardRenderUtils.leaf(
                    graphics,
                    x,
                    y,
                    16,
                    (i % 2 == 0 ? -35 : 25),
                    CardRenderUtils.alpha(CardRenderUtils.EMBER, 0.8)
            );
        }
        for (int i = 0; i < 7; i++) {
            double x = 88.0 + (i * 47.0 % 130.0);
            double y = 340.0 + (i * 29.0 % 90.0);
            CardRenderUtils.star(graphics, x, y, 4, 5, 1.2, 0, CardRenderUtils.gold(0.55));
        }
    }

    private static void drawAceSwords(GraphicsContext graphics) {
        CardRenderUtils.cloudPuff(graphics, 96, 136, 44, CardRenderUtils.rgba(220, 210, 245, 0.22));
        CardRenderUtils.cloudPuff(graphics, 214, 150, 40, CardRenderUtils.rgba(220, 210, 245, 0.18));
        // Корона и ветви
        CardRenderUtils.crown(graphics, 150, 148, 1.0, CardRenderUtils.gold(0.95), null, false);
        CardRenderUtils.swordIcon(graphics, 150, 272, 214, 0, 2.9);
        CardRenderUtils.branch(graphics, 54, 386, 84, 200, CardRenderUtils.TEAL, 12);
        CardRenderUtils.branch(graphics, 246, 386, 216, 200, CardRenderUtils.TEAL, 12);
        CardRenderUtils.star(graphics, 150, 112, 4, 9, 2.2, 0, CardRenderUtils.gold(0.85));
    }

    private static void drawAcePentacles(GraphicsContext graphics) {
        // Садовая арка
        graphics.setStroke(CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.55));
        graphics.setLineWidth(3.2);
        graphics.strokeArc(46, 96, 208, 300, 0, 180, ArcType.OPEN);
        for (int i = 0; i < 14; i++) {
            double a = Math.toRadians(180 + i * 180 / 13.0);
            double x = 150 + Math.cos(a) * 104;
            double y = 246 + Math.sin(a) * 150;
            CardRenderUtils.dot(
                    graphics,
                    x,
                    y,
                    4,
                    i % 2 == 0 ? CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.7) : CardRenderUtils.gold(0.6)
            );
        }
        CardRenderUtils.pentacleIcon(graphics, 150, 268, 62, 2.5);
        for (int i = 0; i < 6; i++) {
            double x = 62.0 + (i * 71.0 % 176.0);
            double y = 398.0 + (i % 2.0) * 16.0;
            CardRenderUtils.leaf(graphics, x, y, 16, i * 34.0, CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.65));
        }
        CardRenderUtils.wavyLine(
                graphics,
                36,
                436,
                264,
                436,
                10,
                7,
                CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.5),
                2.2
        );
    }
}

package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import org.fxstudy.oraclefx.logic.model.card.Suit;
import org.fxstudy.oraclefx.ui.internal.art.CardDrawingPrimitives;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;

/**
 * Иллюстрации тузов (расклад на одну карту).
 */
@Deprecated(forRemoval = true)
public final class AceArt {
    private AceArt() {
    }

    public static void drawAce(GraphicsContext graphics, Suit suit, Color accent) {
        SuitBackdropArt.drawSuitBackdrop(graphics, suit);
        double centerX = 150;
        double centerY = 262;
        CardDrawingPrimitives.drawGlow(graphics, centerX, centerY, 118, accent, 0.34);
        switch (suit) {
            case CUPS -> drawAceCups(graphics);
            case WANDS -> drawAceWands(graphics);
            case SWORDS -> drawAceSwords(graphics);
            case PENTACLES -> drawAcePentacles(graphics);
        }
    }

    private static void drawAceCups(GraphicsContext graphics) {
        CardDrawingPrimitives.drawCloudPuff(graphics, 150, 128, 54, CardPalette.rgbaColor(220, 210, 245, 0.22));
        // Голубь с облаткой
        CardDrawingPrimitives.drawDove(graphics, 150, 128, 0.9, CardPalette.IVORY);
        CardDrawingPrimitives.drawDot(graphics, 150, 150, 8, CardPalette.goldColor(0.95));
        CardDrawingPrimitives.drawRing(graphics, 150, 150, 8, CardPalette.goldColor(0.9), 1.4);
        // Потоки воды
        for (int streamIndex = 0; streamIndex < 5; streamIndex++) {
            double streamX = 114.0 + streamIndex * 18.0;
            CardDrawingPrimitives.drawWavyLine(
                    graphics,
                    streamX,
                    248,
                    streamX - 14 + streamIndex * 7,
                    378,
                    6,
                    9,
                    CardPalette.withAlpha(CardPalette.TEAL, 0.72 - streamIndex * 0.07),
                    2.4
            );
        }
        CardDrawingPrimitives.drawCupIcon(graphics, 150, 210, 29.0);
        // Лотос у подножия
        CardDrawingPrimitives.drawLotus(graphics, 150, 392, 1.25, Color.web("#ffc0d4"), CardPalette.TEAL);
        CardDrawingPrimitives.drawWavyLine(
                graphics,
                42,
                426,
                258,
                426,
                8,
                8,
                CardPalette.withAlpha(CardPalette.TEAL, 0.5),
                2.4
        );
        CardDrawingPrimitives.drawWavyLine(
                graphics,
                62,
                442,
                238,
                442,
                8,
                8,
                CardPalette.withAlpha(CardPalette.TEAL, 0.32),
                2.0
        );
    }

    private static void drawAceWands(GraphicsContext graphics) {
        CardDrawingPrimitives.drawCloudPuff(graphics, 108, 140, 46, CardPalette.rgbaColor(220, 210, 245, 0.20));
        // Рука из облака держит жезл
        graphics.setFill(CardPalette.SKIN);
        graphics.fillRoundRect(104, 120, 38, 26, 12, 12);
        graphics.setStroke(CardPalette.SKIN);
        graphics.setLineWidth(8);
        graphics.strokeLine(138, 124, 158, 136);
        graphics.strokeLine(136, 144, 160, 146);
        CardDrawingPrimitives.drawWandIcon(graphics, 150, 262, 180, -8, 2.7);
        for (int leafIndex = 0; leafIndex < 8; leafIndex++) {
            double leafX = 78.0 + (leafIndex * 53.0 % 150.0);
            double leafY = 100.0 + (leafIndex * 61.0 % 90.0);
            CardDrawingPrimitives.drawLeaf(
                    graphics,
                    leafX,
                    leafY,
                    16,
                    (leafIndex % 2 == 0 ? -35 : 25),
                    CardPalette.withAlpha(CardPalette.EMBER, 0.8)
            );
        }
        for (int starIndex = 0; starIndex < 7; starIndex++) {
            double starX = 88.0 + (starIndex * 47.0 % 130.0);
            double starY = 340.0 + (starIndex * 29.0 % 90.0);
            CardDrawingPrimitives.drawStar(graphics, starX, starY, 4, 5, 1.2, 0, CardPalette.goldColor(0.55));
        }
    }

    private static void drawAceSwords(GraphicsContext graphics) {
        CardDrawingPrimitives.drawCloudPuff(graphics, 96, 136, 44, CardPalette.rgbaColor(220, 210, 245, 0.22));
        CardDrawingPrimitives.drawCloudPuff(graphics, 214, 150, 40, CardPalette.rgbaColor(220, 210, 245, 0.18));
        // Корона и ветви
        CardDrawingPrimitives.drawCrown(graphics, 150, 148, 1.0, CardPalette.goldColor(0.95), null);
        CardDrawingPrimitives.drawSwordIcon(graphics, 150, 272, 214, 0, 2.9);
        CardDrawingPrimitives.drawBranch(graphics, 54, 386, 84, 200, CardPalette.TEAL, 12);
        CardDrawingPrimitives.drawBranch(graphics, 246, 386, 216, 200, CardPalette.TEAL, 12);
        CardDrawingPrimitives.drawStar(graphics, 150, 112, 4, 9, 2.2, 0, CardPalette.goldColor(0.85));
    }

    private static void drawAcePentacles(GraphicsContext graphics) {
        // Садовая арка
        graphics.setStroke(CardPalette.withAlpha(CardPalette.EMERALD, 0.55));
        graphics.setLineWidth(3.2);
        graphics.strokeArc(46, 96, 208, 300, 0, 180, ArcType.OPEN);
        for (int dotIndex = 0; dotIndex < 14; dotIndex++) {
            double angle = Math.toRadians(180 + dotIndex * 180 / 13.0);
            double dotX = 150 + Math.cos(angle) * 104;
            double dotY = 246 + Math.sin(angle) * 150;
            CardDrawingPrimitives.drawDot(
                    graphics,
                    dotX,
                    dotY,
                    4,
                    dotIndex % 2 == 0 ? CardPalette.withAlpha(CardPalette.EMERALD, 0.7) : CardPalette.goldColor(0.6)
            );
        }
        CardDrawingPrimitives.drawPentacleIcon(graphics, 150, 268, 62, 2.5);
        for (int leafIndex = 0; leafIndex < 6; leafIndex++) {
            double leafX = 62.0 + (leafIndex * 71.0 % 176.0);
            double leafY = 398.0 + (leafIndex % 2.0) * 16.0;
            CardDrawingPrimitives.drawLeaf(
                    graphics,
                    leafX,
                    leafY,
                    16,
                    leafIndex * 34.0,
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.65)
            );
        }
        CardDrawingPrimitives.drawWavyLine(
                graphics,
                36,
                436,
                264,
                436,
                10,
                7,
                CardPalette.withAlpha(CardPalette.EMERALD, 0.5),
                2.2
        );
    }
}

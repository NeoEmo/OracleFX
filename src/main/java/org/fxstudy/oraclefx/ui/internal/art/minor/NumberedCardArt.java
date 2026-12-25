package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.logic.model.card.Suit;
import org.fxstudy.oraclefx.ui.internal.art.CardDrawingPrimitives;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;

/**
 * Числовые раскладки младших арканов.
 */
@Deprecated(forRemoval = true)
public final class NumberedCardArt {
    private NumberedCardArt() {
    }

    public static void drawNumberedCard(GraphicsContext graphics, Suit suit, int cardNumber, Color accent) {
        SuitBackdropArt.drawSuitBackdrop(graphics, suit);
        CardDrawingPrimitives.drawGlow(graphics, 150, 262, 150, accent, 0.20);

        int[][] pipRows = switch (cardNumber) {
            case 2 -> new int[][] {{1}, {1}};
            case 3 -> new int[][] {{1}, {2}};
            case 4 -> new int[][] {{2}, {2}};
            case 5 -> new int[][] {{2}, {1}, {2}};
            case 6 -> new int[][] {{2}, {2}, {2}};
            case 7 -> new int[][] {{2}, {1}, {2}, {2}};
            case 8 -> new int[][] {{2}, {2}, {2}, {2}};
            case 9 -> new int[][] {{4}, {1}, {4}};
            case 10 -> new int[][] {{4}, {2}, {4}};
            default -> new int[][] {{1}};
        };
        int rowCount = pipRows.length;
        int maxColumnCount = 0;
        for (int[] row : pipRows) {
            maxColumnCount = Math.max(maxColumnCount, row[0]);
        }
        // Чем меньше значков на карте, тем крупнее каждый из них — чтобы ряд не «тонул» в пустом поле
        double pipScale = switch (cardNumber) {
            case 2, 3 -> 1.33;
            case 4 -> 1.30;
            case 5, 6 -> 1.26;
            case 7, 8 -> 1.06;
            default -> 0.96;
        };
        // чаши и так миниатюрнее остальных знаков
        double cupScale = pipScale * 1.15;
        double columnStep;
        if (maxColumnCount >= 4) {
            columnStep = 51;
        } else if (maxColumnCount == 3) {
            columnStep = 70;
        } else if (maxColumnCount == 2) {
            columnStep = 88;
        } else {
            columnStep = 0;
        }
        double pipTopY = 138;
        double pipBottomY = 392;
        double rowStep = rowCount == 1 ? 0 : (pipBottomY - pipTopY) / (rowCount - 1);

        int wandSeed = 0;
        for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
            int pipCount = pipRows[rowIndex][0];
            double centerY = pipTopY + rowIndex * rowStep;
            for (int columnIndex = 0; columnIndex < pipCount; columnIndex++) {
                double centerX = 150 + (columnIndex - (pipCount - 1) / 2.0) * columnStep;
                switch (suit) {
                    case PENTACLES -> CardDrawingPrimitives.drawPentacleIcon(
                            graphics,
                            centerX,
                            centerY,
                            18.5 * pipScale,
                            pipScale
                    );
                    case CUPS -> CardDrawingPrimitives.drawCupIcon(graphics, centerX, centerY, 11.5 * cupScale);
                    case WANDS -> CardDrawingPrimitives.drawWandIcon(
                            graphics,
                            centerX,
                            centerY,
                            44 * pipScale,
                            wandTiltDegrees(wandSeed),
                            pipScale * 1.22
                    );
                    case SWORDS -> CardDrawingPrimitives.drawSwordIcon(
                            graphics,
                            centerX,
                            centerY,
                            50 * pipScale,
                            0,
                            pipScale
                    );
                }
                wandSeed++;
            }
        }
        // Декоративная линия «земли» под раскладкой
        switch (suit) {
            case PENTACLES -> CardDrawingPrimitives.drawWavyLine(
                    graphics,
                    40,
                    438,
                    260,
                    438,
                    9,
                    6,
                    CardPalette.withAlpha(CardPalette.EMERALD, 0.35),
                    2.0
            );
            case CUPS -> CardDrawingPrimitives.drawWavyLine(
                    graphics,
                    40,
                    440,
                    260,
                    440,
                    9,
                    7,
                    CardPalette.withAlpha(CardPalette.TEAL, 0.38),
                    2.2
            );
            case WANDS -> {
                for (int starIndex = 0; starIndex < 5; starIndex++) {
                    CardDrawingPrimitives.drawStar(
                            graphics,
                            70.0 + starIndex * 40.0,
                            434.0 + (starIndex % 2.0) * 5.0,
                            4,
                            4.5,
                            1.1,
                            0,
                            CardPalette.withAlpha(CardPalette.EMBER, 0.5)
                    );
                }
            }
            case SWORDS -> {
                CardDrawingPrimitives.drawLine(
                        graphics,
                        70,
                        438,
                        230,
                        438,
                        1.4,
                        CardPalette.withAlpha(CardPalette.STEEL, 0.35)
                );
                CardDrawingPrimitives.drawDiamond(
                        graphics,
                        150,
                        438,
                        5,
                        9,
                        CardPalette.withAlpha(CardPalette.STEEL, 0.55)
                );
            }
        }
    }

    static double wandTiltDegrees(int wandSeed) {
        return switch (wandSeed % 4) {
            case 0 -> -7;
            case 1 -> 6;
            case 2 -> -4;
            default -> 8;
        };
    }
}

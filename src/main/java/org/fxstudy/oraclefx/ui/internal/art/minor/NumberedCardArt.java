package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.logic.model.card.Suit;
import org.fxstudy.oraclefx.ui.internal.art.CardRenderUtils;

/**
 * Числовые раскладки младших арканов.
 */
public final class PipsArt {
    private PipsArt() {
    }

    public static void drawPips(GraphicsContext graphics, Suit suit, int number, Color accent) {
        SuitBackdropArt.drawSuitBackdrop(graphics, suit);
        CardRenderUtils.glow(graphics, 150, 262, 150, CardRenderUtils.accentHex(accent), 0.20);

        int[][] rows = switch (number) {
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
        int rowCount = rows.length;
        int maxCols = 0;
        for (int[] r : rows) {
            maxCols = Math.max(maxCols, r[0]);
        }
        // Чем меньше значков на карте, тем крупнее каждый из них — чтобы ряд не «тонул» в пустом поле
        double pipScale = switch (number) {
            case 2, 3 -> 1.33;
            case 4 -> 1.30;
            case 5, 6 -> 1.26;
            case 7, 8 -> 1.06;
            default -> 0.96;
        };
        // чаши и так миниатюрнее остальных знаков
        double cupScale = pipScale * 1.15;
        double colStep;
        if (maxCols >= 4) {
            colStep = 51;
        } else if (maxCols == 3) {
            colStep = 70;
        } else if (maxCols == 2) {
            colStep = 88;
        } else {
            colStep = 0;
        }
        double topY = 138;
        double bottomY = 392;
        double yStep = rowCount == 1 ? 0 : (bottomY - topY) / (rowCount - 1);

        int seed = 0;
        for (int r = 0; r < rowCount; r++) {
            int count = rows[r][0];
            double y = topY + r * yStep;
            for (int c = 0; c < count; c++) {
                double x = 150 + (c - (count - 1) / 2.0) * colStep;
                switch (suit) {
                    case PENTACLES -> CardRenderUtils.pentacleIcon(graphics, x, y, 18.5 * pipScale, pipScale);
                    case CUPS -> CardRenderUtils.cupIcon(graphics, x, y, 11.5 * cupScale);
                    case WANDS -> CardRenderUtils.wandIcon(
                            graphics,
                            x,
                            y,
                            44 * pipScale,
                            wandAngle(seed),
                            pipScale * 1.22
                    );
                    case SWORDS -> CardRenderUtils.swordIcon(graphics, x, y, 50 * pipScale, 0, pipScale);
                }
                seed++;
            }
        }
        // Декоративная линия «земли» под раскладкой
        switch (suit) {
            case PENTACLES -> CardRenderUtils.wavyLine(
                    graphics,
                    40,
                    438,
                    260,
                    438,
                    9,
                    6,
                    CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.35),
                    2.0
            );
            case CUPS -> CardRenderUtils.wavyLine(
                    graphics,
                    40,
                    440,
                    260,
                    440,
                    9,
                    7,
                    CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.38),
                    2.2
            );
            case WANDS -> {
                for (int i = 0; i < 5; i++) {
                    CardRenderUtils.star(
                            graphics,
                            70.0 + i * 40.0,
                            434.0 + (i % 2.0) * 5.0,
                            4,
                            4.5,
                            1.1,
                            0,
                            CardRenderUtils.alpha(CardRenderUtils.EMBER, 0.5)
                    );
                }
            }
            case SWORDS -> {
                CardRenderUtils.line(
                        graphics,
                        70,
                        438,
                        230,
                        438,
                        1.4,
                        CardRenderUtils.alpha(CardRenderUtils.STEEL, 0.35)
                );
                CardRenderUtils.diamond(graphics, 150, 438, 5, 9, CardRenderUtils.alpha(CardRenderUtils.STEEL, 0.55));
            }
        }
    }

    static double wandAngle(int seed) {
        return switch (seed % 4) {
            case 0 -> -7;
            case 1 -> 6;
            case 2 -> -4;
            default -> 8;
        };
    }
}

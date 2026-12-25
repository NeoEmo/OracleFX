package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.canvas.GraphicsContext;
import org.fxstudy.oraclefx.logic.model.card.Suit;
import org.fxstudy.oraclefx.ui.internal.art.CardDrawingPrimitives;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;

/**
 * Фон и декоративные элементы масти.
 */
@Deprecated(forRemoval = true)
public final class SuitBackdropArt {
    private SuitBackdropArt() {
    }

    static void drawSuitBackdrop(GraphicsContext graphics, Suit suit) {
        switch (suit) {
            case CUPS -> {
                for (int waveIndex = 0; waveIndex < 5; waveIndex++) {
                    double waveY = 392.0 + waveIndex * 14.0;
                    CardDrawingPrimitives.drawWavyLine(
                            graphics,
                            24,
                            waveY,
                            252,
                            waveY,
                            11,
                            8,
                            CardPalette.withAlpha(CardPalette.TEAL, 0.20 - waveIndex * 0.03),
                            2.0
                    );
                }
                for (int rippleIndex = 0; rippleIndex < 9; rippleIndex++) {
                    double rippleX = 42.0 + (rippleIndex * 67.0 % 210.0);
                    double rippleY = 100.0 + (rippleIndex * 41.0 % 240.0);
                    CardDrawingPrimitives.drawRing(
                            graphics,
                            rippleX,
                            rippleY,
                            4.0 + (rippleIndex % 3.0) * 2.0,
                            CardPalette.withAlpha(CardPalette.TEAL, 0.16),
                            1.0
                    );
                }
            }
            case WANDS -> {
                for (int sparkIndex = 0; sparkIndex < 14; sparkIndex++) {
                    double sparkX = 32.0 + (sparkIndex * 71.0 % 235.0);
                    double sparkY = 100.0 + (sparkIndex * 53.0 % 330.0);
                    CardDrawingPrimitives.drawDot(
                            graphics,
                            sparkX,
                            sparkY,
                            1.6 + (sparkIndex % 3),
                            CardPalette.withAlpha(CardPalette.EMBER, 0.22)
                    );
                }
                graphics.setStroke(CardPalette.withAlpha(CardPalette.EMBER, 0.10));
                graphics.setLineWidth(18);
                for (int beamIndex = 0; beamIndex < 3; beamIndex++) {
                    graphics.strokeLine(40.0 + beamIndex * 30.0, 440, 190.0 + beamIndex * 35.0, 90);
                }
            }
            case SWORDS -> {
                graphics.setStroke(CardPalette.withAlpha(CardPalette.STEEL, 0.10));
                for (int lineIndex = 0; lineIndex < 5; lineIndex++) {
                    graphics.setLineWidth(6.0 - lineIndex);
                    graphics.strokeLine(20, 150.0 + lineIndex * 46.0, 280, 40.0 + lineIndex * 46.0);
                }
                CardDrawingPrimitives.drawCloudPuff(
                        graphics,
                        78,
                        120,
                        46,
                        CardPalette.withAlpha(CardPalette.STEEL, 0.10)
                );
            }
            case PENTACLES -> {
                for (int waveIndex = 0; waveIndex < 5; waveIndex++) {
                    double waveY = 400.0 + waveIndex * 12.0;
                    CardDrawingPrimitives.drawWavyLine(
                            graphics,
                            22,
                            waveY,
                            254,
                            waveY,
                            9,
                            6,
                            CardPalette.withAlpha(CardPalette.EMERALD, 0.16 - waveIndex * 0.022),
                            2.0
                    );
                }
                for (int starIndex = 0; starIndex < 7; starIndex++) {
                    double starX = 40.0 + (starIndex * 59.0 % 220.0);
                    double starY = 102.0 + (starIndex * 67.0 % 110.0);
                    CardDrawingPrimitives.drawStar(graphics, starX, starY, 4, 4.5, 1.1, 0, CardPalette.goldColor(0.22));
                }
            }
        }
    }
}

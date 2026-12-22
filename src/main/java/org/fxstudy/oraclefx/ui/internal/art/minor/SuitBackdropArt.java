package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.canvas.GraphicsContext;
import org.fxstudy.oraclefx.logic.model.card.Suit;
import org.fxstudy.oraclefx.ui.internal.art.CardRenderUtils;

/**
 * Фон и декоративные элементы масти.
 */
public final class SuitBackdropArt {
    private SuitBackdropArt() {
    }

    static void drawSuitBackdrop(GraphicsContext graphics, Suit suit) {
        switch (suit) {
            case CUPS -> {
                for (int i = 0; i < 5; i++) {
                    double y = 392.0 + i * 14.0;
                    CardRenderUtils.wavyLine(
                            graphics,
                            24,
                            y,
                            252,
                            y,
                            11,
                            8,
                            CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.20 - i * 0.03),
                            2.0
                    );
                }
                for (int i = 0; i < 9; i++) {
                    double x = 42.0 + (i * 67.0 % 210.0);
                    double y = 100.0 + (i * 41.0 % 240.0);
                    CardRenderUtils.ring(
                            graphics,
                            x,
                            y,
                            4.0 + (i % 3.0) * 2.0,
                            CardRenderUtils.alpha(CardRenderUtils.TEAL, 0.16),
                            1.0
                    );
                }
            }
            case WANDS -> {
                for (int i = 0; i < 14; i++) {
                    double x = 32.0 + (i * 71.0 % 235.0);
                    double y = 100.0 + (i * 53.0 % 330.0);
                    CardRenderUtils.dot(
                            graphics,
                            x,
                            y,
                            1.6 + (i % 3),
                            CardRenderUtils.alpha(CardRenderUtils.EMBER, 0.22)
                    );
                }
                graphics.setStroke(CardRenderUtils.alpha(CardRenderUtils.EMBER, 0.10));
                graphics.setLineWidth(18);
                for (int i = 0; i < 3; i++) {
                    graphics.strokeLine(40.0 + i * 30.0, 440, 190.0 + i * 35.0, 90);
                }
            }
            case SWORDS -> {
                graphics.setStroke(CardRenderUtils.alpha(CardRenderUtils.STEEL, 0.10));
                for (int i = 0; i < 5; i++) {
                    graphics.setLineWidth(6.0 - i);
                    graphics.strokeLine(20, 150.0 + i * 46.0, 280, 40.0 + i * 46.0);
                }
                CardRenderUtils.cloudPuff(graphics, 78, 120, 46, CardRenderUtils.alpha(CardRenderUtils.STEEL, 0.10));
            }
            case PENTACLES -> {
                for (int i = 0; i < 5; i++) {
                    double y = 400.0 + i * 12.0;
                    CardRenderUtils.wavyLine(
                            graphics,
                            22,
                            y,
                            254,
                            y,
                            9,
                            6,
                            CardRenderUtils.alpha(CardRenderUtils.EMERALD, 0.16 - i * 0.022),
                            2.0
                    );
                }
                for (int i = 0; i < 7; i++) {
                    double x = 40.0 + (i * 59.0 % 220.0);
                    double y = 102.0 + (i * 67.0 % 110.0);
                    CardRenderUtils.star(graphics, x, y, 4, 4.5, 1.1, 0, CardRenderUtils.gold(0.22));
                }
            }
        }
    }
}

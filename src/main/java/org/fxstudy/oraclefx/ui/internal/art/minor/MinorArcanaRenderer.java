package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.card.Suit;

/**
 * Диспетчер отрисовки младших арканов.
 */
public final class MinorArcanaRenderer {
    private MinorArcanaRenderer() {
    }

    public static void drawAce(GraphicsContext graphics, Suit suit, Color accent) {
        AceArt.drawAce(graphics, suit, accent);
    }

    public static void drawPips(GraphicsContext graphics, Suit suit, int number, Color accent) {
        PipsArt.drawPips(graphics, suit, number, accent);
    }

    public static void drawCourt(GraphicsContext graphics, Card card, Color accent) {
        CourtArt.drawCourt(graphics, card, accent);
    }
}

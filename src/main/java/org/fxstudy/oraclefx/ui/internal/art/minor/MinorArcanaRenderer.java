package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.card.Suit;

/**
 * Диспетчер отрисовки младших арканов.
 */
@Deprecated(forRemoval = true)
public final class MinorArcanaRenderer {
    private MinorArcanaRenderer() {
    }

    public static void drawAce(GraphicsContext graphics, Suit suit, Color accent) {
        AceArt.drawAce(graphics, suit, accent);
    }

    public static void drawNumberedCard(GraphicsContext graphics, Suit suit, int cardNumber, Color accent) {
        NumberedCardArt.drawNumberedCard(graphics, suit, cardNumber, accent);
    }

    public static void drawCourtCard(GraphicsContext graphics, Card card, Color accent) {
        CourtCardArt.drawCourtCard(graphics, card, accent);
    }
}

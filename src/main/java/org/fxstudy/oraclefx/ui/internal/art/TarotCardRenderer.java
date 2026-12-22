package org.fxstudy.oraclefx.ui.internal.art;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import org.fxstudy.oraclefx.logic.model.card.Card;

/**
 * Публичный фасад отрисовки карт Таро.
 */
public final class TarotCardRenderer {
    public static final double CARD_WIDTH = CardRenderUtils.CARD_WIDTH;
    public static final double CARD_HEIGHT = CardRenderUtils.CARD_HEIGHT;
    public static final double CARD_ASPECT_RATIO = CardRenderUtils.CARD_ASPECT_RATIO;

    private TarotCardRenderer() {
    }

    public static Image render(Card card, double pixelWidth, double pixelHeight) {
        int width = Math.max(8, (int) Math.round(pixelWidth));
        int height = Math.max(8, (int) Math.round(pixelHeight));
        Canvas canvas = new Canvas(width, height);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.scale(width / CARD_WIDTH, height / CARD_HEIGHT);
        graphics.setFillRule(FillRule.NON_ZERO);
        graphics.setLineCap(StrokeLineCap.ROUND);
        graphics.setLineJoin(StrokeLineJoin.ROUND);
        CardFaceRenderer.drawCard(graphics, card);
        return CardRenderUtils.snapshot(canvas);
    }

    public static Image renderBack(double pixelWidth, double pixelHeight) {
        int width = Math.max(8, (int) Math.round(pixelWidth));
        int height = Math.max(8, (int) Math.round(pixelHeight));
        Canvas canvas = new Canvas(width, height);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.scale(width / CARD_WIDTH, height / CARD_HEIGHT);
        graphics.setFillRule(FillRule.NON_ZERO);
        graphics.setLineCap(StrokeLineCap.ROUND);
        graphics.setLineJoin(StrokeLineJoin.ROUND);
        CardBackRenderer.drawBack(graphics);
        return CardRenderUtils.snapshot(canvas);
    }

    public static Color accentColor(Card card) {
        return CardRenderUtils.accentFor(card);
    }
}

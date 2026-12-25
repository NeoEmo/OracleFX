package org.fxstudy.oraclefx.ui.internal.art;

import java.util.Objects;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;

/**
 * Публичный фасад отрисовки карт Таро: лицо карты собирается из PNG-ассета
 * и рантайм-подписей, рубашка остаётся процедурной.
 */
public final class TarotCardRenderer {
    public static final double CARD_WIDTH = CardGeometry.CARD_WIDTH;
    public static final double CARD_HEIGHT = CardGeometry.CARD_HEIGHT;
    public static final double CARD_ASPECT_RATIO = CardGeometry.CARD_ASPECT_RATIO;

    private TarotCardRenderer() {
    }

    /**
     * Русский вариант отрисовки лица для устаревших и служебных инструментов.
     */
    public static Image render(Card card, double pixelWidth, double pixelHeight) {
        return render(card, pixelWidth, pixelHeight, InterfaceLanguage.RU);
    }

    public static Image render(Card card, double pixelWidth, double pixelHeight, InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        Image cardFaceAsset = CardFaceAssetCache.load(card.id());
        Canvas canvas = createCanvas(pixelWidth, pixelHeight);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.drawImage(cardFaceAsset, 0, 0, CARD_WIDTH, CARD_HEIGHT);
        CardFaceLabels.draw(graphics, card, language);
        return snapshot(canvas);
    }

    public static Image renderBack(double pixelWidth, double pixelHeight) {
        Canvas canvas = createCanvas(pixelWidth, pixelHeight);
        CardBackRenderer.drawBack(canvas.getGraphicsContext2D());
        return snapshot(canvas);
    }

    public static Color accentColor(Card card) {
        return CardVisuals.accentColor(card);
    }

    private static Canvas createCanvas(double pixelWidth, double pixelHeight) {
        int canvasWidth = Math.max(8, (int) Math.round(pixelWidth));
        int canvasHeight = Math.max(8, (int) Math.round(pixelHeight));
        Canvas canvas = new Canvas(canvasWidth, canvasHeight);
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.scale(canvasWidth / CARD_WIDTH, canvasHeight / CARD_HEIGHT);
        graphics.setFillRule(FillRule.NON_ZERO);
        graphics.setLineCap(StrokeLineCap.ROUND);
        graphics.setLineJoin(StrokeLineJoin.ROUND);
        return canvas;
    }

    private static Image snapshot(Canvas canvas) {
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        return canvas.snapshot(parameters, null);
    }
}

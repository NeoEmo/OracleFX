package org.fxstudy.oraclefx.ui.internal.art;

import java.util.Objects;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.FontWeight;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;

/**
 * Рисует ранги, значки масти и подпись карты поверх PNG-ассета.
 * Используется и рантайм-рендерером, и утилитой сборки mockup-карт.
 */
public final class CardFaceLabels {
    private static final double CARD_CENTER_X = CardGeometry.CARD_WIDTH / 2.0;
    private static final double TOP_ROW_CENTER_Y = 47.0;
    private static final double CAPTION_CENTER_Y = 491.0;
    private static final double REGULAR_TOP_LABEL_FONT_SIZE = 21.0;
    private static final double COURT_TOP_LABEL_FONT_SIZE = 13.0;
    private static final double TOP_LABEL_LETTER_SPACING = 0.10;
    private static final double MINI_SUIT_LEFT_X = 84.0;
    private static final double MINI_SUIT_RIGHT_X = 216.0;
    private static final double MINI_SUIT_SCALE = 0.55;
    private static final double CAPTION_FONT_SIZE = 15.0;
    private static final double MIN_CAPTION_FONT_SIZE = 9.0;
    private static final double CAPTION_FONT_SIZE_STEP = 0.5;
    private static final double CAPTION_MAX_WIDTH = 228.0;
    private static final double CAPTION_LETTER_SPACING = 0.06;
    private static final double LABEL_ALPHA = 0.97;

    private CardFaceLabels() {
    }

    /**
     * Русский вариант отрисовки подписей для устаревших и служебных инструментов.
     */
    public static void draw(GraphicsContext graphics, Card card) {
        draw(graphics, card, InterfaceLanguage.RU);
    }

    public static void draw(GraphicsContext graphics, Card card, InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        String topLabel = CardVisuals.cardTopLabel(card, language);
        double topFontSize = CardVisuals.isCourtCard(card) ? COURT_TOP_LABEL_FONT_SIZE : REGULAR_TOP_LABEL_FONT_SIZE;
        CardDrawingPrimitives.drawText(
                graphics,
                topLabel,
                CARD_CENTER_X,
                TOP_ROW_CENTER_Y,
                topFontSize,
                FontWeight.BOLD,
                CardPalette.goldColor(LABEL_ALPHA),
                TOP_LABEL_LETTER_SPACING
        );
        if (!CardVisuals.isMajorArcana(card)) {
            CardDrawingPrimitives.drawMiniSuit(
                    graphics,
                    CardVisuals.cardSuit(card),
                    MINI_SUIT_LEFT_X,
                    TOP_ROW_CENTER_Y,
                    MINI_SUIT_SCALE
            );
            CardDrawingPrimitives.drawMiniSuit(
                    graphics,
                    CardVisuals.cardSuit(card),
                    MINI_SUIT_RIGHT_X,
                    TOP_ROW_CENTER_Y,
                    MINI_SUIT_SCALE
            );
        }
        String captionText = CardVisuals.cardCaption(card, language);
        double captionFontSize = CAPTION_FONT_SIZE;
        while (captionFontSize > MIN_CAPTION_FONT_SIZE
                && CardDrawingPrimitives.measureTextWidth(
                        captionText,
                        captionFontSize,
                        FontWeight.BOLD,
                        CAPTION_LETTER_SPACING
        ) > CAPTION_MAX_WIDTH) {
            captionFontSize -= CAPTION_FONT_SIZE_STEP;
        }
        CardDrawingPrimitives.drawText(
                graphics,
                captionText,
                CARD_CENTER_X,
                CAPTION_CENTER_Y,
                captionFontSize,
                FontWeight.BOLD,
                CardPalette.goldColor(LABEL_ALPHA),
                CAPTION_LETTER_SPACING
        );
    }
}

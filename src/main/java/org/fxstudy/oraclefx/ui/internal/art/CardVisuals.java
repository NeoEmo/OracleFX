package org.fxstudy.oraclefx.ui.internal.art;

import java.util.Locale;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.card.MajorArcana;
import org.fxstudy.oraclefx.logic.model.card.MinorArcana;
import org.fxstudy.oraclefx.logic.model.card.Suit;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;

/**
 * Визуальные метаданные карты: номер, масть, подписи и акцентный цвет.
 */
public final class CardVisuals {
    private static final String[] ROMAN_NUMERALS = {
            "0",
            "I",
            "II",
            "III",
            "IV",
            "V",
            "VI",
            "VII",
            "VIII",
            "IX",
            "X",
            "XI",
            "XII",
            "XIII",
            "XIV",
            "XV",
            "XVI",
            "XVII",
            "XVIII",
            "XIX",
            "XX",
            "XXI",
    };

    private CardVisuals() {
    }

    public static boolean isMajorArcana(Card card) {
        return card instanceof MajorArcana;
    }

    public static int cardNumber(Card card) {
        return switch (card) {
            case MajorArcana major -> major.number();
            case MinorArcana minor -> minor.rank().ordinal() + 1;
        };
    }

    public static Suit cardSuit(Card card) {
        return ((MinorArcana) card).suit();
    }

    public static boolean isCourtCard(Card card) {
        return card instanceof MinorArcana minor && minor.rank().isCourt();
    }

    public static int courtRank(Card card) {
        return ((MinorArcana) card).rank().courtIndex();
    }

    public static String cardCaption(Card card) {
        String cardName = TarotCatalog.standard(InterfaceLanguage.RU).cardName(card.id());
        if (card instanceof MajorArcana) {
            return cardName.replaceFirst("^[0-9IVXLC]+\\.\\s*", "").toUpperCase(Locale.ROOT);
        }
        return cardName.toUpperCase(Locale.ROOT);
    }

    public static String cardTopLabel(Card card) {
        if (isMajorArcana(card)) {
            return ROMAN_NUMERALS[cardNumber(card)];
        }
        int arcanaNumber = cardNumber(card);
        if (arcanaNumber <= 10) {
            return arcanaNumber == 1 ? "ТУЗ" : ROMAN_NUMERALS[arcanaNumber];
        }
        String cardName = TarotCatalog.standard(InterfaceLanguage.RU).cardName(card.id());
        return cardName.substring(0, cardName.indexOf(' ')).toUpperCase(Locale.ROOT);
    }

    public static Color accentColor(Card card) {
        if (isMajorArcana(card)) {
            int accentIndex = Math.max(0, Math.min(CardPalette.MAJOR_ARCANA_ACCENTS.length - 1, cardNumber(card)));
            return CardPalette.MAJOR_ARCANA_ACCENTS[accentIndex];
        }
        return switch (cardSuit(card)) {
            case PENTACLES -> CardPalette.PENTACLE_GOLD;
            case WANDS -> CardPalette.EMBER;
            case CUPS -> CardPalette.TEAL;
            case SWORDS -> CardPalette.PERIWINKLE;
        };
    }
}

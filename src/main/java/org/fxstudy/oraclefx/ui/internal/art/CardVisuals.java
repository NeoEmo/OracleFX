package org.fxstudy.oraclefx.ui.internal.art;

import java.util.Locale;
import java.util.Objects;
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

    /**
     * Подпись карты в нижней части лица на выбранном языке.
     */
    public static String cardCaption(Card card, InterfaceLanguage language) {
        Objects.requireNonNull(card, "card");
        String cardName = TarotCatalog.standard(Objects.requireNonNull(language, "language")).cardName(card.id());
        if (card instanceof MajorArcana) {
            return cardName.replaceFirst("^[0-9IVXLC]+\\.\\s*", "").toUpperCase(Locale.ROOT);
        }
        return cardName.toUpperCase(Locale.ROOT);
    }

    /**
     * Верхняя метка карты: римские цифры для старших арканов и чисел 2–10,
     * первое слово названия для туза и карт двора на выбранном языке.
     */
    public static String cardTopLabel(Card card, InterfaceLanguage language) {
        Objects.requireNonNull(card, "card");
        Objects.requireNonNull(language, "language");
        if (isMajorArcana(card)) {
            return ROMAN_NUMERALS[cardNumber(card)];
        }
        int arcanaNumber = cardNumber(card);
        if (arcanaNumber == 1 || isCourtCard(card)) {
            return firstWord(cardName(card, language));
        }
        return ROMAN_NUMERALS[arcanaNumber];
    }

    /**
     * Русский вариант подписи для устаревших и служебных инструментов.
     */
    public static String cardCaption(Card card) {
        return cardCaption(card, InterfaceLanguage.RU);
    }

    /**
     * Русский вариант верхней метки для устаревших и служебных инструментов.
     */
    public static String cardTopLabel(Card card) {
        return cardTopLabel(card, InterfaceLanguage.RU);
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

    private static String cardName(Card card, InterfaceLanguage language) {
        return TarotCatalog.standard(language).cardName(card.id());
    }

    private static String firstWord(String cardName) {
        int spaceIndex = cardName.indexOf(' ');
        String firstWord = spaceIndex < 0 ? cardName : cardName.substring(0, spaceIndex);
        return firstWord.toUpperCase(Locale.ROOT);
    }
}

package org.fxstudy.oraclefx.ui.internal.art;

import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.card.MajorArcana;
import org.fxstudy.oraclefx.logic.model.card.MinorArcana;
import org.fxstudy.oraclefx.logic.model.card.Rank;
import org.fxstudy.oraclefx.logic.model.card.Suit;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CardVisualsTest {
    @Test
    void majorArcanaCaptionsAndRomanTopLabelsMatchLanguage() {
        Card fool = new MajorArcana(0);
        Card magician = new MajorArcana(1);
        Card judgement = new MajorArcana(20);

        Assertions.assertEquals("ШУТ", CardVisuals.cardCaption(fool, InterfaceLanguage.RU));
        Assertions.assertEquals("THE FOOL", CardVisuals.cardCaption(fool, InterfaceLanguage.EN));
        Assertions.assertEquals("МАГ", CardVisuals.cardCaption(magician, InterfaceLanguage.RU));
        Assertions.assertEquals("THE MAGICIAN", CardVisuals.cardCaption(magician, InterfaceLanguage.EN));
        Assertions.assertEquals("СУД", CardVisuals.cardCaption(judgement, InterfaceLanguage.RU));
        Assertions.assertEquals("JUDGEMENT", CardVisuals.cardCaption(judgement, InterfaceLanguage.EN));

        Assertions.assertEquals("0", CardVisuals.cardTopLabel(fool, InterfaceLanguage.RU));
        Assertions.assertEquals("0", CardVisuals.cardTopLabel(fool, InterfaceLanguage.EN));
        Assertions.assertEquals("I", CardVisuals.cardTopLabel(magician, InterfaceLanguage.RU));
        Assertions.assertEquals("I", CardVisuals.cardTopLabel(magician, InterfaceLanguage.EN));
        Assertions.assertEquals("XX", CardVisuals.cardTopLabel(judgement, InterfaceLanguage.EN));
    }

    @Test
    void acesDeriveTopLabelFromLocalizedNameInsteadOfHardcodedRussian() {
        Card pentaclesAce = new MinorArcana(Suit.PENTACLES, Rank.ACE);
        Card cupsAce = new MinorArcana(Suit.CUPS, Rank.ACE);

        Assertions.assertEquals("ТУЗ", CardVisuals.cardTopLabel(pentaclesAce, InterfaceLanguage.RU));
        Assertions.assertEquals("ACE", CardVisuals.cardTopLabel(pentaclesAce, InterfaceLanguage.EN));
        Assertions.assertEquals("ТУЗ ПЕНТАКЛЕЙ", CardVisuals.cardCaption(pentaclesAce, InterfaceLanguage.RU));
        Assertions.assertEquals("ACE OF PENTACLES", CardVisuals.cardCaption(pentaclesAce, InterfaceLanguage.EN));

        Assertions.assertEquals("ТУЗ", CardVisuals.cardTopLabel(cupsAce, InterfaceLanguage.RU));
        Assertions.assertEquals("ACE", CardVisuals.cardTopLabel(cupsAce, InterfaceLanguage.EN));
    }

    @Test
    void numberedMinorsKeepRomanTopLabelsAndLocalizedCaptions() {
        Card two = new MinorArcana(Suit.WANDS, Rank.TWO);
        Card ten = new MinorArcana(Suit.SWORDS, Rank.TEN);

        Assertions.assertEquals("II", CardVisuals.cardTopLabel(two, InterfaceLanguage.RU));
        Assertions.assertEquals("II", CardVisuals.cardTopLabel(two, InterfaceLanguage.EN));
        Assertions.assertEquals("X", CardVisuals.cardTopLabel(ten, InterfaceLanguage.RU));
        Assertions.assertEquals("X", CardVisuals.cardTopLabel(ten, InterfaceLanguage.EN));
        Assertions.assertEquals("2 ЖЕЗЛОВ", CardVisuals.cardCaption(two, InterfaceLanguage.RU));
        Assertions.assertEquals("TWO OF WANDS", CardVisuals.cardCaption(two, InterfaceLanguage.EN));
        Assertions.assertEquals("10 МЕЧЕЙ", CardVisuals.cardCaption(ten, InterfaceLanguage.RU));
        Assertions.assertEquals("TEN OF SWORDS", CardVisuals.cardCaption(ten, InterfaceLanguage.EN));
    }

    @Test
    void courtCardsDeriveTopLabelFromLocalizedRank() {
        Card page = new MinorArcana(Suit.PENTACLES, Rank.PAGE);
        Card knight = new MinorArcana(Suit.WANDS, Rank.KNIGHT);
        Card queen = new MinorArcana(Suit.CUPS, Rank.QUEEN);
        Card king = new MinorArcana(Suit.SWORDS, Rank.KING);

        Assertions.assertEquals("ПАЖ", CardVisuals.cardTopLabel(page, InterfaceLanguage.RU));
        Assertions.assertEquals("PAGE", CardVisuals.cardTopLabel(page, InterfaceLanguage.EN));
        Assertions.assertEquals("РЫЦАРЬ", CardVisuals.cardTopLabel(knight, InterfaceLanguage.RU));
        Assertions.assertEquals("KNIGHT", CardVisuals.cardTopLabel(knight, InterfaceLanguage.EN));
        Assertions.assertEquals("КОРОЛЕВА", CardVisuals.cardTopLabel(queen, InterfaceLanguage.RU));
        Assertions.assertEquals("QUEEN", CardVisuals.cardTopLabel(queen, InterfaceLanguage.EN));
        Assertions.assertEquals("КОРОЛЬ", CardVisuals.cardTopLabel(king, InterfaceLanguage.RU));
        Assertions.assertEquals("KING", CardVisuals.cardTopLabel(king, InterfaceLanguage.EN));

        Assertions.assertEquals("ПАЖ ПЕНТАКЛЕЙ", CardVisuals.cardCaption(page, InterfaceLanguage.RU));
        Assertions.assertEquals("PAGE OF PENTACLES", CardVisuals.cardCaption(page, InterfaceLanguage.EN));
        Assertions.assertEquals("КОРОЛЬ МЕЧЕЙ", CardVisuals.cardCaption(king, InterfaceLanguage.RU));
        Assertions.assertEquals("KING OF SWORDS", CardVisuals.cardCaption(king, InterfaceLanguage.EN));
    }

    @Test
    void everyCardHasNonBlankLocalizedLabelsInBothLanguages() {
        for (Card card : DeckKind.FULL.buildCards()) {
            for (InterfaceLanguage language : InterfaceLanguage.values()) {
                Assertions.assertFalse(CardVisuals.cardCaption(card, language).isBlank(), card + " " + language);
                Assertions.assertFalse(CardVisuals.cardTopLabel(card, language).isBlank(), card + " " + language);
            }
        }
    }

    @Test
    void defaultOverloadsKeepRussianLabelsForUtilities() {
        Card ace = new MinorArcana(Suit.PENTACLES, Rank.ACE);

        Assertions.assertEquals(CardVisuals.cardTopLabel(ace, InterfaceLanguage.RU), CardVisuals.cardTopLabel(ace));
        Assertions.assertNotEquals("ACE", CardVisuals.cardTopLabel(ace, InterfaceLanguage.RU));
        Assertions.assertEquals("ACE", CardVisuals.cardTopLabel(ace, InterfaceLanguage.EN));
        Assertions.assertEquals(CardVisuals.cardCaption(ace, InterfaceLanguage.RU), CardVisuals.cardCaption(ace));
    }
}

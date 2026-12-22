package org.fxstudy.oraclefx.logic.model.card;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CardTest {
    @Test
    void majorArcanaIdsMatchNumbers() {
        Assertions.assertEquals(0, new MajorArcana(0).id());
        Assertions.assertEquals(21, new MajorArcana(21).id());
        Assertions.assertNotEquals(new MajorArcana(1), new MajorArcana(2));
    }

    @Test
    void majorArcanaRejectsOutOfRangeNumbers() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new MajorArcana(-1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new MajorArcana(22));
    }

    @Test
    void minorArcanaMapsPipsAndCourtToIds() {
        Assertions.assertEquals(22, new MinorArcana(Suit.PENTACLES, Rank.ACE).id());
        Assertions.assertEquals(31, new MinorArcana(Suit.PENTACLES, Rank.TEN).id());
        Assertions.assertEquals(32, new MinorArcana(Suit.WANDS, Rank.ACE).id());
        Assertions.assertEquals(52, new MinorArcana(Suit.SWORDS, Rank.ACE).id());
        Assertions.assertEquals(61, new MinorArcana(Suit.SWORDS, Rank.TEN).id());
        Assertions.assertEquals(62, new MinorArcana(Suit.PENTACLES, Rank.PAGE).id());
        Assertions.assertEquals(65, new MinorArcana(Suit.SWORDS, Rank.PAGE).id());
        Assertions.assertEquals(66, new MinorArcana(Suit.PENTACLES, Rank.KNIGHT).id());
        Assertions.assertEquals(74, new MinorArcana(Suit.PENTACLES, Rank.KING).id());
        Assertions.assertEquals(77, new MinorArcana(Suit.SWORDS, Rank.KING).id());
    }

    @Test
    void allIdsAreUniqueAndCoverFullDeck() {
        boolean[] seen = new boolean[78];
        for (int arcanaNumber = 0; arcanaNumber < 22; arcanaNumber++) {
            seen[new MajorArcana(arcanaNumber).id()] = true;
        }
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                seen[new MinorArcana(suit, rank).id()] = true;
            }
        }
        for (int cardId = 0; cardId < seen.length; cardId++) {
            Assertions.assertTrue(seen[cardId], "Не встретился id " + cardId);
        }
    }
}

package org.fxstudy.oraclefx.ui.internal;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CardSceneLayoutTest {
    private static final double EXPECTED_DELTA = 1e-6;
    private static final double DEAL_STAGGER_SECONDS = 0.11;
    private static final CardSceneLayout WIDE_LAYOUT = new CardSceneLayout(1000.0, 700.0);

    @Test
    void placesSingleCardAtSceneCenter() {
        SlotPlacement placement = single(WIDE_LAYOUT.placements(1, DEAL_STAGGER_SECONDS));

        Assertions.assertEquals(0, placement.slotIndex());
        Assertions.assertEquals(715.0, placement.centerX(), EXPECTED_DELTA);
        Assertions.assertEquals(329.0, placement.centerY(), EXPECTED_DELTA);
        Assertions.assertEquals(278.861538, placement.width(), EXPECTED_DELTA);
        Assertions.assertEquals(
                placement.width() / CardSceneLayout.CARD_ASPECT_RATIO,
                placement.height(),
                EXPECTED_DELTA
        );
        Assertions.assertEquals(-2.5, placement.rotationDegrees(), EXPECTED_DELTA);
        Assertions.assertEquals(1, placement.zOrder());
        Assertions.assertEquals(0.0, placement.delaySeconds(), EXPECTED_DELTA);
    }

    @Test
    void placesPairSymmetricallyAroundSceneCenter() {
        List<SlotPlacement> placements = WIDE_LAYOUT.placements(2, DEAL_STAGGER_SECONDS);

        Assertions.assertEquals(2, placements.size());
        SlotPlacement leftCard = placements.get(0);
        SlotPlacement rightCard = placements.get(1);
        Assertions.assertEquals(579.148148, leftCard.centerX(), EXPECTED_DELTA);
        Assertions.assertEquals(850.851852, rightCard.centerX(), EXPECTED_DELTA);
        Assertions.assertTrue(leftCard.centerX() < rightCard.centerX(), "левая карта левее правой");
        Assertions.assertEquals(leftCard.centerY(), rightCard.centerY(), EXPECTED_DELTA);
        Assertions.assertEquals(335.0, leftCard.centerY(), EXPECTED_DELTA);
        Assertions.assertEquals(242.592593, leftCard.width(), EXPECTED_DELTA);
        Assertions.assertEquals(leftCard.width(), rightCard.width(), EXPECTED_DELTA);
        Assertions.assertEquals(leftCard.height(), rightCard.height(), EXPECTED_DELTA);
        Assertions.assertTrue(leftCard.width() > 0.0 && leftCard.height() > 0.0, "размеры карт положительные");
        Assertions.assertEquals(-4.5, leftCard.rotationDegrees(), EXPECTED_DELTA);
        Assertions.assertEquals(4.5, rightCard.rotationDegrees(), EXPECTED_DELTA);
        Assertions.assertEquals(1, leftCard.zOrder());
        Assertions.assertEquals(2, rightCard.zOrder());
        Assertions.assertEquals(0.0, leftCard.delaySeconds(), EXPECTED_DELTA);
        Assertions.assertEquals(DEAL_STAGGER_SECONDS, rightCard.delaySeconds(), EXPECTED_DELTA);
    }

    @Test
    void placesTripleWithCenterCardAboveSides() {
        List<SlotPlacement> placements = WIDE_LAYOUT.placements(3, DEAL_STAGGER_SECONDS);

        Assertions.assertEquals(3, placements.size());
        SlotPlacement leftCard = placements.get(0);
        SlotPlacement centerCard = placements.get(1);
        SlotPlacement rightCard = placements.get(2);
        Assertions.assertTrue(leftCard.centerX() < centerCard.centerX(), "левая карта левее центральной");
        Assertions.assertTrue(centerCard.centerX() < rightCard.centerX(), "центральная карта левее правой");
        Assertions.assertEquals(537.591549, leftCard.centerX(), EXPECTED_DELTA);
        Assertions.assertEquals(715.0, centerCard.centerX(), EXPECTED_DELTA);
        Assertions.assertEquals(892.408451, rightCard.centerX(), EXPECTED_DELTA);
        Assertions.assertEquals(343.0, leftCard.centerY(), EXPECTED_DELTA);
        Assertions.assertEquals(319.0, centerCard.centerY(), EXPECTED_DELTA);
        Assertions.assertEquals(343.0, rightCard.centerY(), EXPECTED_DELTA);
        Assertions.assertEquals(188.732394, leftCard.width(), EXPECTED_DELTA);
        Assertions.assertEquals(leftCard.width(), centerCard.width(), EXPECTED_DELTA);
        Assertions.assertEquals(leftCard.width(), rightCard.width(), EXPECTED_DELTA);
        Assertions.assertEquals(placements.get(0).height(), leftCard.height(), EXPECTED_DELTA);
        Assertions.assertTrue(leftCard.width() > 0.0 && leftCard.height() > 0.0, "размеры карт положительные");
        Assertions.assertEquals(-7.0, leftCard.rotationDegrees(), EXPECTED_DELTA);
        Assertions.assertEquals(0.0, centerCard.rotationDegrees(), EXPECTED_DELTA);
        Assertions.assertEquals(7.0, rightCard.rotationDegrees(), EXPECTED_DELTA);
        Assertions.assertEquals(1, leftCard.zOrder());
        Assertions.assertEquals(3, centerCard.zOrder(), "центральная карта поверх боковых");
        Assertions.assertEquals(2, rightCard.zOrder());
        Assertions.assertEquals(0.0, leftCard.delaySeconds(), EXPECTED_DELTA);
        Assertions.assertEquals(DEAL_STAGGER_SECONDS, centerCard.delaySeconds(), EXPECTED_DELTA);
        Assertions.assertEquals(2.0 * DEAL_STAGGER_SECONDS, rightCard.delaySeconds(), EXPECTED_DELTA);
    }

    @Test
    void keepsDeckAndCardSizesPositiveOnSmallScene() {
        CardSceneLayout smallLayout = new CardSceneLayout(300.0, 200.0);

        Assertions.assertEquals(158.0, smallLayout.zoneWidth(), EXPECTED_DELTA);
        Assertions.assertEquals(140.0, smallLayout.availableHeight(), EXPECTED_DELTA);
        Assertions.assertEquals(84.0, smallLayout.defaultDeckWidth(), EXPECTED_DELTA);
        Assertions.assertEquals(341.0, WIDE_LAYOUT.auraRadius(), EXPECTED_DELTA);
        Assertions.assertTrue(WIDE_LAYOUT.defaultDeckWidth() > 0.0, "ширина колоды положительная");
        for (int cardCount = 1; cardCount <= 3; cardCount++) {
            for (SlotPlacement placement : smallLayout.placements(cardCount, DEAL_STAGGER_SECONDS)) {
                Assertions.assertTrue(placement.width() > 0.0, "ширина карты положительная");
                Assertions.assertTrue(placement.height() > 0.0, "высота карты положительная");
            }
        }
    }

    @Test
    void isDeterministicForSameSceneSize() {
        CardSceneLayout sameLayout = new CardSceneLayout(1000.0, 700.0);

        Assertions.assertEquals(WIDE_LAYOUT.defaultDeckWidth(), sameLayout.defaultDeckWidth(), EXPECTED_DELTA);
        Assertions.assertEquals(WIDE_LAYOUT.auraRadius(), sameLayout.auraRadius(), EXPECTED_DELTA);
        for (int cardCount = 1; cardCount <= 3; cardCount++) {
            Assertions.assertEquals(
                    WIDE_LAYOUT.placements(cardCount, DEAL_STAGGER_SECONDS),
                    sameLayout.placements(cardCount, DEAL_STAGGER_SECONDS)
            );
        }
    }

    private static SlotPlacement single(List<SlotPlacement> placements) {
        Assertions.assertEquals(1, placements.size());
        return placements.get(0);
    }
}

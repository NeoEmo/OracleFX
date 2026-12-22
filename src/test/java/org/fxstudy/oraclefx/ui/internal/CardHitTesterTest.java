package org.fxstudy.oraclefx.ui.internal;

import java.util.List;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.logic.model.card.MajorArcana;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CardHitTesterTest {
    private static final Color ACCENT = Color.web("#9b7bff");

    @Test
    void respectsCardRotation() {
        Slot slot = slot(0, 100.0, 100.0, 80.0, 120.0, 90.0, 1);

        Assertions.assertTrue(CardHitTester.contains(slot, 100.0, 135.0), "точка внутри повёрнутой карты");
        Assertions.assertTrue(CardHitTester.contains(slot, 40.0, 100.0), "длинная сторона повёрнутой карты");
        Assertions.assertFalse(
                CardHitTester.contains(slot, 100.0, 155.0),
                "точка за короткой стороной повёрнутой карты"
        );
        Assertions.assertFalse(CardHitTester.contains(slot, 170.0, 100.0), "точка за длинной стороной повёрнутой карты");
    }

    @Test
    void respectsScaledCardSize() {
        Slot slot = slot(0, 200.0, 200.0, 160.0, 240.0, 0.0, 1);

        Assertions.assertTrue(CardHitTester.contains(slot, 275.0, 200.0), "точка внутри увеличенной карты");
        Assertions.assertTrue(CardHitTester.contains(slot, 200.0, 315.0), "точка внутри увеличенной карты по высоте");
        Assertions.assertFalse(CardHitTester.contains(slot, 285.0, 200.0), "точка за увеличенной картой по ширине");
        Assertions.assertFalse(CardHitTester.contains(slot, 200.0, 325.0), "точка за увеличенной картой по высоте");
    }

    @Test
    void topmostSlotWinsByZOrderAndSlotIndex() {
        Slot lower = slot(0, 100.0, 100.0, 120.0, 160.0, 0.0, 1);
        Slot upper = slot(1, 100.0, 100.0, 120.0, 160.0, 0.0, 3);
        Slot middle = slot(2, 100.0, 100.0, 120.0, 160.0, 0.0, 2);

        Assertions.assertEquals(1, CardHitTester.topmostSlotIndex(List.of(lower, upper, middle), 100.0, 100.0));
        Assertions.assertEquals(
                2,
                CardHitTester.topmostSlotIndex(
                        List.of(lower, slot(2, 100.0, 100.0, 120.0, 160.0, 0.0, 1)),
                        100.0,
                        100.0
                )
        );
        Assertions.assertEquals(-1, CardHitTester.topmostSlotIndex(List.of(lower, upper), 500.0, 500.0));
    }

    @Test
    void hitTestingIncludesLiftedHoverGeometry() {
        Slot slot = slot(0, 200.0, 200.0, 160.0, 240.0, 0.0, 1);
        slot.setHoverProgress(1.0);

        Assertions.assertTrue(CardHitTester.contains(slot, 200.0, 72.0), "верхний край приподнятой карты");
        Assertions.assertTrue(CardHitTester.contains(slot, 118.0, 200.0), "боковой край увеличенной карты");
        Assertions.assertFalse(CardHitTester.contains(slot, 200.0, 69.0), "выше приподнятой карты");
        Assertions.assertFalse(CardHitTester.contains(slot, 116.0, 200.0), "левее увеличенной карты");
    }

    @Test
    void hitTestingUsesPressedScaleAndSink() {
        Slot slot = slot(0, 200.0, 200.0, 160.0, 240.0, 0.0, 1);
        slot.setPressProgress(1.0);

        Assertions.assertTrue(CardHitTester.contains(slot, 275.0, 202.0), "внутри сжатой и погружённой карты");
        Assertions.assertFalse(CardHitTester.contains(slot, 200.0, 82.0), "выше сжатой погружённой карты");
        Assertions.assertFalse(CardHitTester.contains(slot, 279.0, 200.0), "правее сжатой карты");
    }

    @Test
    void hitTestingCombinesRotationWithHoverLift() {
        Slot slot = slot(0, 100.0, 100.0, 80.0, 120.0, 90.0, 1);
        slot.setHoverProgress(1.0);

        Assertions.assertTrue(CardHitTester.contains(slot, 100.0, 53.0), "повёрнутая приподнятая карта");
        Assertions.assertFalse(CardHitTester.contains(slot, 100.0, 51.0), "за повёрнутой приподнятой картой");
    }

    @Test
    void stickySlotAcceptsBaseOrVisualGeometry() {
        Slot slot = slot(0, 200.0, 200.0, 160.0, 240.0, 0.0, 1);
        slot.setHoverProgress(1.0);

        Assertions.assertEquals(-1, CardHitTester.topmostSlotIndex(List.of(slot), 200.0, 319.5));
        Assertions.assertEquals(0, CardHitTester.topmostSlotIndex(List.of(slot), 200.0, 319.5, 0));
        Assertions.assertEquals(-1, CardHitTester.topmostSlotIndex(List.of(slot), 200.0, 320.5, 0));
    }

    @Test
    void revealedSlotIgnoresHoverAndPressGeometry() {
        Slot slot = slot(0, 200.0, 200.0, 160.0, 240.0, 0.0, 1);
        slot.assignCard(new MajorArcana(0), ACCENT);
        slot.markRevealed();
        slot.setHoverProgress(1.0);
        slot.setPressProgress(1.0);

        Assertions.assertTrue(CardHitTester.contains(slot, 200.0, 80.0), "верхняя граница раскрытой карты без подъёма");
        Assertions.assertFalse(CardHitTester.contains(slot, 200.0, 76.0), "раскрытая карта не приподнимается");
    }

    private static Slot slot(
            int slotIndex,
            double centerX,
            double centerY,
            double width,
            double height,
            double rotationDegrees,
            int zOrder
    ) {
        Slot slot = new Slot(slotIndex, ACCENT);
        slot.place(centerX, centerY, width, height, rotationDegrees, zOrder, 0.0);
        return slot;
    }
}

package org.fxstudy.oraclefx.logic.service.settings;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ReadingButtonBindingsTest {
    @Test
    void defaultsReproduceCurrentFourButtons() {
        ReadingButtonBindings defaults = ReadingButtonBindings.defaults();

        Assertions.assertEquals(ReadingButtonBindings.SLOT_COUNT, defaults.all().size());
        Assertions.assertEquals(
                List.of(
                        new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL),
                        new ReadingButtonBinding(ReadingId.DAILY, DeckKind.MAJOR_ARCANA),
                        new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.FULL),
                        new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA)
                ),
                defaults.all()
        );
        Assertions.assertEquals(ReadingButtonBindings.defaults(), new ReadingButtonBindings(defaults.all()));
    }

    @Test
    void withBindingUpdatesImmutableCopyWithUniquePair() {
        ReadingButtonBindings defaults = ReadingButtonBindings.defaults();
        ReadingButtonBinding unique = new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.FULL);

        ReadingButtonBindings updated = defaults.withBinding(0, unique);

        Assertions.assertEquals(new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL), defaults.binding(0));
        Assertions.assertEquals(unique, updated.binding(0));
        Assertions.assertEquals(
                new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA),
                updated.binding(3)
        );
        Assertions.assertNotEquals(defaults, updated);
    }

    @Test
    void rejectsDuplicatePairsInConstructorAndWithBinding() {
        ReadingButtonBindings defaults = ReadingButtonBindings.defaults();
        ReadingButtonBinding duplicateOfSlotThree =
                new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA);
        List<ReadingButtonBinding> duplicates = new ArrayList<>(defaults.all());
        duplicates.set(0, duplicateOfSlotThree);

        Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadingButtonBindings(duplicates));
        Assertions.assertThrows(IllegalArgumentException.class, () -> defaults.withBinding(0, duplicateOfSlotThree));
        Assertions.assertThrows(IllegalArgumentException.class, () -> defaults.withBinding(
                1,
                new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL)
        ));
        Assertions.assertEquals(defaults, new ReadingButtonBindings(defaults.all()));
    }

    @Test
    void detectsPairsOccupiedByOtherSlots() {
        ReadingButtonBindings defaults = ReadingButtonBindings.defaults();
        ReadingButtonBinding dailyFull = new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL);
        ReadingButtonBinding dailyMajor = new ReadingButtonBinding(ReadingId.DAILY, DeckKind.MAJOR_ARCANA);
        ReadingButtonBinding yesNoFull = new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.FULL);

        Assertions.assertFalse(defaults.isPairOccupiedByOtherSlot(0, dailyFull));
        Assertions.assertTrue(defaults.isPairOccupiedByOtherSlot(1, dailyFull));
        Assertions.assertTrue(defaults.isPairOccupiedByOtherSlot(0, dailyMajor));
        Assertions.assertFalse(defaults.isPairOccupiedByOtherSlot(0, yesNoFull));
        Assertions.assertThrows(IllegalArgumentException.class, () -> defaults.isPairOccupiedByOtherSlot(-1, dailyFull));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.isPairOccupiedByOtherSlot(0, null));
    }

    @Test
    void detectsReadingWithoutFreeCompatibleDeckInSlot() {
        ReadingButtonBindings defaults = ReadingButtonBindings.defaults();

        Assertions.assertTrue(defaults.hasFreeCompatibleDeckForReading(0, ReadingId.DAILY));
        Assertions.assertFalse(defaults.hasFreeCompatibleDeckForReading(2, ReadingId.DAILY));
        Assertions.assertTrue(defaults.hasFreeCompatibleDeckForReading(2, ReadingId.YES_NO));
        Assertions.assertTrue(defaults.hasFreeCompatibleDeckForReading(3, ReadingId.THREE_CARD));
        Assertions.assertThrows(IllegalArgumentException.class, () -> defaults.hasFreeCompatibleDeckForReading(
                ReadingButtonBindings.SLOT_COUNT,
                ReadingId.DAILY
        ));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.hasFreeCompatibleDeckForReading(0, null));
    }

    @Test
    void detectsDeckOccupiedByOtherSlotForCurrentReading() {
        ReadingButtonBindings defaults = ReadingButtonBindings.defaults();

        Assertions.assertTrue(defaults.isDeckOccupiedByOtherSlot(2, ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA));
        Assertions.assertFalse(defaults.isDeckOccupiedByOtherSlot(2, ReadingId.THREE_CARD, DeckKind.FULL));
        Assertions.assertTrue(defaults.isDeckOccupiedByOtherSlot(1, ReadingId.DAILY, DeckKind.FULL));
        Assertions.assertFalse(defaults.isDeckOccupiedByOtherSlot(1, ReadingId.DAILY, DeckKind.MAJOR_ARCANA));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.isDeckOccupiedByOtherSlot(
                0,
                ReadingId.DAILY,
                null
        ));
    }

    @Test
    void choosesPreferredFreeCompatibleDeckOrFirstFreeFallback() {
        ReadingButtonBindings defaults = ReadingButtonBindings.defaults();

        Assertions.assertEquals(
                Optional.of(DeckKind.FULL),
                defaults.chooseFreeCompatibleDeck(0, ReadingId.DAILY, DeckKind.MAJOR_ARCANA),
                "занятая предпочтительная колода заменяется первой свободной"
        );
        Assertions.assertEquals(Optional.of(DeckKind.FULL), defaults.chooseFreeCompatibleDeck(0, ReadingId.DAILY, null));
        Assertions.assertEquals(Optional.empty(), defaults.chooseFreeCompatibleDeck(2, ReadingId.DAILY, DeckKind.FULL));

        ReadingButtonBindings withBothDecksFree = defaults
            .withBinding(2, new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.FULL))
            .withBinding(3, new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA));
        Assertions.assertEquals(
                Optional.of(DeckKind.MAJOR_ARCANA),
                withBothDecksFree.chooseFreeCompatibleDeck(0, ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA),
                "свободная предпочтительная колода сохраняется"
        );
        Assertions.assertEquals(
                Optional.of(DeckKind.FULL),
                withBothDecksFree.chooseFreeCompatibleDeck(0, ReadingId.THREE_CARD, null),
                "без предпочтения выбирается первая поддержанная свободная колода"
        );
    }

    @Test
    void rejectsWrongSlotCountInvalidSlotsAndNulls() {
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingButtonBindings(null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadingButtonBindings(List.of(
                new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL)
        )));
        List<ReadingButtonBinding> withNull = new ArrayList<>(ReadingButtonBindings.defaults().all());
        withNull.set(2, null);
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadingButtonBindings(withNull));
        ReadingButtonBindings defaults = ReadingButtonBindings.defaults();
        Assertions.assertThrows(IllegalArgumentException.class, () -> defaults.binding(-1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> defaults.binding(ReadingButtonBindings.SLOT_COUNT));
        Assertions.assertThrows(IllegalArgumentException.class, () -> defaults.withBinding(
                ReadingButtonBindings.SLOT_COUNT,
                new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.FULL)
        ));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.withBinding(0, null));
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingButtonBinding(null, DeckKind.FULL));
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingButtonBinding(ReadingId.DAILY, null));
    }
}

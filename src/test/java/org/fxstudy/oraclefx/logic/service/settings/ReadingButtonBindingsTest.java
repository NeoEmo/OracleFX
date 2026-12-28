package org.fxstudy.oraclefx.logic.service.settings;

import java.util.ArrayList;
import java.util.List;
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

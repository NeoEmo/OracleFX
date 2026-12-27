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
    void withBindingUpdatesImmutableCopyAndAllowsDuplicates() {
        ReadingButtonBindings defaults = ReadingButtonBindings.defaults();
        ReadingButtonBinding duplicate = new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA);

        ReadingButtonBindings updated = defaults.withBinding(0, duplicate);

        Assertions.assertEquals(new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL), defaults.binding(0));
        Assertions.assertEquals(duplicate, updated.binding(0));
        Assertions.assertEquals(duplicate, updated.binding(3));
        Assertions.assertNotEquals(defaults, updated);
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
                defaults.binding(0)
        ));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.withBinding(0, null));
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingButtonBinding(null, DeckKind.FULL));
        Assertions.assertThrows(NullPointerException.class, () -> new ReadingButtonBinding(ReadingId.DAILY, null));
    }
}

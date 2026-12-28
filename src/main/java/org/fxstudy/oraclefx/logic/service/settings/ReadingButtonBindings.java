package org.fxstudy.oraclefx.logic.service.settings;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;

/**
 * Неизменяемый снимок привязок четырёх кнопок гаданий главного окна.
 * Порядок слотов совпадает с магическими слотами 0–3; пары «гадание + колода»
 * должны быть уникальными.
 */
public record ReadingButtonBindings(List<ReadingButtonBinding> all) {
    public static final int SLOT_COUNT = 4;
    private static final ReadingButtonBindings DEFAULTS = new ReadingButtonBindings(List.of(
            new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL),
            new ReadingButtonBinding(ReadingId.DAILY, DeckKind.MAJOR_ARCANA),
            new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.FULL),
            new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA)
    ));

    public ReadingButtonBindings {
        Objects.requireNonNull(all, "all");
        if (all.size() != SLOT_COUNT) {
            throw new IllegalArgumentException("Ожидалось привязок кнопок: "
                    + SLOT_COUNT
                    + ", получено: "
                    + all.size());
        }
        Set<ReadingButtonBinding> seen = new HashSet<>();
        for (ReadingButtonBinding binding : all) {
            if (binding == null) {
                throw new IllegalArgumentException("Привязка кнопки не должна быть null");
            }
            if (!seen.add(binding)) {
                throw new IllegalArgumentException("Привязка кнопки дублируется: " + binding);
            }
        }
        all = List.copyOf(all);
    }

    public static ReadingButtonBindings defaults() {
        return DEFAULTS;
    }

    public ReadingButtonBinding binding(int slotIndex) {
        requireSlotIndex(slotIndex);
        return all.get(slotIndex);
    }

    public ReadingButtonBindings withBinding(int slotIndex, ReadingButtonBinding binding) {
        requireSlotIndex(slotIndex);
        Objects.requireNonNull(binding, "binding");
        ArrayList<ReadingButtonBinding> updated = new ArrayList<>(all);
        updated.set(slotIndex, binding);
        return new ReadingButtonBindings(updated);
    }

    private static void requireSlotIndex(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= SLOT_COUNT) {
            throw new IllegalArgumentException("Недопустимый слот кнопки гадания: " + slotIndex);
        }
    }
}

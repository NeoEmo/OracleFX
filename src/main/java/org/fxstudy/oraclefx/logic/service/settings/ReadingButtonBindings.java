package org.fxstudy.oraclefx.logic.service.settings;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.service.content.ReadingRegistry;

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

    /**
     * Проверяет, занята ли пара «гадание + колода» другим слотом.
     */
    public boolean isPairOccupiedByOtherSlot(int slotIndex, ReadingButtonBinding candidate) {
        requireSlotIndex(slotIndex);
        Objects.requireNonNull(candidate, "candidate");
        for (int otherSlotIndex = 0; otherSlotIndex < SLOT_COUNT; otherSlotIndex++) {
            if (otherSlotIndex != slotIndex && binding(otherSlotIndex).equals(candidate)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Проверяет, осталась ли у гадания хотя бы одна свободная для слота
     * совместимая колода.
     */
    public boolean hasFreeCompatibleDeckForReading(int slotIndex, ReadingId readingId) {
        requireSlotIndex(slotIndex);
        Objects.requireNonNull(readingId, "readingId");
        for (DeckKind deckKind : ReadingRegistry.standard().supportedDecks(readingId)) {
            ReadingButtonBinding candidate = new ReadingButtonBinding(readingId, deckKind);
            if (!isPairOccupiedByOtherSlot(slotIndex, candidate)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Проверяет, занята ли совместимая с гаданием колода другим слотом.
     * Несовместимая с гаданием колода не считается занятой, чтобы UI мог
     * отличить несовместимую пару от занятой.
     */
    public boolean isDeckOccupiedByOtherSlot(int slotIndex, ReadingId readingId, DeckKind deckKind) {
        requireSlotIndex(slotIndex);
        Objects.requireNonNull(readingId, "readingId");
        Objects.requireNonNull(deckKind, "deckKind");
        if (!ReadingRegistry.standard().isCompatible(readingId, deckKind)) {
            return false;
        }
        return isPairOccupiedByOtherSlot(slotIndex, new ReadingButtonBinding(readingId, deckKind));
    }

    /**
     * Подбирает свободную совместимую колоду для гадания в слоте: сначала
     * предпочтительную (если она совместима и свободна), затем первую
     * свободную из поддерживаемых реестром.
     */
    public Optional<DeckKind> chooseFreeCompatibleDeck(int slotIndex, ReadingId readingId, DeckKind preferredDeck) {
        requireSlotIndex(slotIndex);
        Objects.requireNonNull(readingId, "readingId");
        List<DeckKind> supportedDecks = ReadingRegistry.standard().supportedDecks(readingId);
        if (preferredDeck != null && supportedDecks.contains(preferredDeck)) {
            ReadingButtonBinding preferred = new ReadingButtonBinding(readingId, preferredDeck);
            if (!isPairOccupiedByOtherSlot(slotIndex, preferred)) {
                return Optional.of(preferredDeck);
            }
        }
        for (DeckKind deckKind : supportedDecks) {
            ReadingButtonBinding candidate = new ReadingButtonBinding(readingId, deckKind);
            if (!isPairOccupiedByOtherSlot(slotIndex, candidate)) {
                return Optional.of(deckKind);
            }
        }
        return Optional.empty();
    }

    private static void requireSlotIndex(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= SLOT_COUNT) {
            throw new IllegalArgumentException("Недопустимый слот кнопки гадания: " + slotIndex);
        }
    }
}

package org.fxstudy.oraclefx.controller;

import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;

/**
 * Позиционная раскладка магических слотов окна настроек: четыре вкладки
 * занимают слоты 0–3, а первые шесть элементов активной вкладки — слоты 4–9.
 */
final class SettingsMagicSlots {
    static final int TAB_COUNT = SettingsTab.values().length;
    static final int CONTROL_SLOT_OFFSET = TAB_COUNT;
    static final int MAX_CONTROL_TARGETS = KeyBindingAction.MAGIC_SLOT_COUNT - TAB_COUNT;

    private SettingsMagicSlots() {
    }

    static int tabSlotIndex(SettingsTab tab) {
        Objects.requireNonNull(tab, "tab");
        return tab.ordinal();
    }

    static OptionalInt controlSlotIndex(int controlIndex) {
        if (controlIndex < 0 || controlIndex >= MAX_CONTROL_TARGETS) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(CONTROL_SLOT_OFFSET + controlIndex);
    }

    static <T> List<T> limitedControls(List<T> orderedControls) {
        Objects.requireNonNull(orderedControls, "orderedControls");
        int controlLimit = Math.min(orderedControls.size(), MAX_CONTROL_TARGETS);
        return List.copyOf(orderedControls.subList(0, controlLimit));
    }
}

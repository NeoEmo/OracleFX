package org.fxstudy.oraclefx.controller;

import java.util.List;
import java.util.OptionalInt;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SettingsMagicSlotsTest {
    @Test
    void mapsFourTabsLeftToRightToSlotsZeroThroughThree() {
        Assertions.assertEquals(4, SettingsMagicSlots.TAB_COUNT);
        Assertions.assertEquals(0, SettingsMagicSlots.tabSlotIndex(SettingsTab.SOUND));
        Assertions.assertEquals(1, SettingsMagicSlots.tabSlotIndex(SettingsTab.GRAPHICS));
        Assertions.assertEquals(2, SettingsMagicSlots.tabSlotIndex(SettingsTab.CONTROLS));
        Assertions.assertEquals(3, SettingsMagicSlots.tabSlotIndex(SettingsTab.APPLICATION));
    }

    @Test
    void mapsUpToSixActiveTabControlsToSlotsFourThroughNine() {
        Assertions.assertEquals(6, SettingsMagicSlots.MAX_CONTROL_TARGETS);
        for (int controlIndex = 0; controlIndex < 6; controlIndex++) {
            Assertions.assertEquals(
                    OptionalInt.of(4 + controlIndex),
                    SettingsMagicSlots.controlSlotIndex(controlIndex),
                    "control index " + controlIndex
            );
        }
        Assertions.assertEquals(OptionalInt.empty(), SettingsMagicSlots.controlSlotIndex(-1));
        Assertions.assertEquals(OptionalInt.empty(), SettingsMagicSlots.controlSlotIndex(6));
        Assertions.assertEquals(
                KeyBindingAction.MAGIC_SLOT_COUNT,
                SettingsMagicSlots.TAB_COUNT + SettingsMagicSlots.MAX_CONTROL_TARGETS
        );
    }

    @Test
    void limitsActiveTabControlsToFirstSixInOrder() {
        List<String> controls = List.of("first", "second", "third", "fourth", "fifth", "sixth", "seventh");

        Assertions.assertEquals(
                List.of("first", "second", "third", "fourth", "fifth", "sixth"),
                SettingsMagicSlots.limitedControls(controls)
        );
        Assertions.assertEquals(List.of("only"), SettingsMagicSlots.limitedControls(List.of("only")));
        Assertions.assertEquals(List.of(), SettingsMagicSlots.limitedControls(List.of()));
        Assertions.assertThrows(NullPointerException.class, () -> SettingsMagicSlots.limitedControls(null));
        Assertions.assertThrows(NullPointerException.class, () -> SettingsMagicSlots.tabSlotIndex(null));
    }
}

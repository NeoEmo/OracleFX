package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class KeyBindingsTest {
    @Test
    void defaultsBindAllFourteenActionsToDocumentedKeys() {
        KeyBindings defaults = KeyBindings.defaults();

        Assertions.assertEquals(Optional.of(KeyCode.DIGIT1), defaults.keyFor(KeyBindingAction.MAGIC_SLOT_1));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT2), defaults.keyFor(KeyBindingAction.MAGIC_SLOT_2));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT3), defaults.keyFor(KeyBindingAction.MAGIC_SLOT_3));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT4), defaults.keyFor(KeyBindingAction.MAGIC_SLOT_4));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT5), defaults.keyFor(KeyBindingAction.MAGIC_SLOT_5));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT6), defaults.keyFor(KeyBindingAction.MAGIC_SLOT_6));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT7), defaults.keyFor(KeyBindingAction.MAGIC_SLOT_7));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT8), defaults.keyFor(KeyBindingAction.MAGIC_SLOT_8));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT9), defaults.keyFor(KeyBindingAction.MAGIC_SLOT_9));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT0), defaults.keyFor(KeyBindingAction.MAGIC_SLOT_0));
        Assertions.assertEquals(Optional.of(KeyCode.TAB), defaults.keyFor(KeyBindingAction.FOCUS_TRAVERSAL));
        Assertions.assertEquals(Optional.of(KeyCode.ESCAPE), defaults.keyFor(KeyBindingAction.BACK));
        Assertions.assertEquals(Optional.of(KeyCode.ENTER), defaults.keyFor(KeyBindingAction.CONFIRM));
        Assertions.assertEquals(Optional.of(KeyCode.F11), defaults.keyFor(KeyBindingAction.TOGGLE_FULLSCREEN));
        Assertions.assertEquals("toggle-fullscreen", KeyBindingAction.TOGGLE_FULLSCREEN.code());
        Assertions.assertEquals("keyBinding.action.toggleFullscreen", KeyBindingAction.TOGGLE_FULLSCREEN.messageKey());
        Assertions.assertEquals(KeyBindingAction.TOGGLE_FULLSCREEN, KeyBindingAction.fromCode("toggle-fullscreen"));
    }

    @Test
    void exposesTenPositionalMagicSlotsInOneToZeroOrderWithStableIndices() {
        List<KeyBindingAction> magicSlots =
                Arrays.stream(KeyBindingAction.values()).filter(KeyBindingAction::isMagicSlot).toList();

        Assertions.assertEquals(
                List.of(
                        KeyBindingAction.MAGIC_SLOT_1,
                        KeyBindingAction.MAGIC_SLOT_2,
                        KeyBindingAction.MAGIC_SLOT_3,
                        KeyBindingAction.MAGIC_SLOT_4,
                        KeyBindingAction.MAGIC_SLOT_5,
                        KeyBindingAction.MAGIC_SLOT_6,
                        KeyBindingAction.MAGIC_SLOT_7,
                        KeyBindingAction.MAGIC_SLOT_8,
                        KeyBindingAction.MAGIC_SLOT_9,
                        KeyBindingAction.MAGIC_SLOT_0
                ),
                magicSlots
        );
        Assertions.assertEquals(KeyBindingAction.MAGIC_SLOT_COUNT, magicSlots.size());
        for (int slotIndex = 0; slotIndex < KeyBindingAction.MAGIC_SLOT_COUNT; slotIndex++) {
            Assertions.assertEquals(slotIndex, magicSlots.get(slotIndex).magicSlotIndex());
            Assertions.assertEquals(
                    Optional.of(magicSlots.get(slotIndex)),
                    KeyBindingAction.forMagicSlotIndex(slotIndex)
            );
        }
        Assertions.assertEquals(Optional.empty(), KeyBindingAction.forMagicSlotIndex(-1));
        Assertions.assertEquals(Optional.empty(), KeyBindingAction.forMagicSlotIndex(KeyBindingAction.MAGIC_SLOT_COUNT));
        for (KeyBindingAction action :
                List.of(
                        KeyBindingAction.FOCUS_TRAVERSAL,
                        KeyBindingAction.BACK,
                        KeyBindingAction.CONFIRM,
                        KeyBindingAction.TOGGLE_FULLSCREEN
        )) {
            Assertions.assertFalse(action.isMagicSlot(), action.name());
            Assertions.assertThrows(IllegalStateException.class, action::magicSlotIndex);
        }
    }

    @Test
    void exposesUniqueStableCodesAndNonBlankMessageKeys() {
        Set<String> codes = new HashSet<>();
        Set<String> messageKeys = new HashSet<>();
        for (KeyBindingAction action : KeyBindingAction.values()) {
            Assertions.assertFalse(action.code().isBlank(), action.name());
            Assertions.assertTrue(codes.add(action.code()), "duplicate code: " + action.code());
            Assertions.assertFalse(action.messageKey().isBlank(), action.name());
            Assertions.assertTrue(messageKeys.add(action.messageKey()), "duplicate key: " + action.messageKey());
        }
        Assertions.assertEquals(KeyBindingAction.MAGIC_SLOT_1, KeyBindingAction.fromCode("magic-slot-1"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> KeyBindingAction.fromCode("unknown"));
        Assertions.assertThrows(NullPointerException.class, () -> KeyBindingAction.fromCode(null));
    }

    @Test
    void looksUpActionsByKeyAndReturnsEmptyWhenUnboundOrFree() {
        KeyBindings defaults = KeyBindings.defaults();

        Assertions.assertEquals(Optional.of(KeyBindingAction.MAGIC_SLOT_1), defaults.actionFor(KeyCode.DIGIT1));
        Assertions.assertEquals(Optional.of(KeyBindingAction.BACK), defaults.actionFor(KeyCode.ESCAPE));
        Assertions.assertEquals(Optional.empty(), defaults.actionFor(KeyCode.Q));
        Assertions.assertEquals(
                Optional.empty(),
                defaults.withoutKey(KeyBindingAction.MAGIC_SLOT_1).keyFor(KeyBindingAction.MAGIC_SLOT_1)
        );
    }

    @Test
    void detectsConflictsWithoutReportingTheSameActionOrFreeKeys() {
        KeyBindings defaults = KeyBindings.defaults();

        Assertions.assertEquals(
                Optional.of(KeyBindingAction.MAGIC_SLOT_2),
                defaults.conflictingAction(KeyBindingAction.MAGIC_SLOT_1, KeyCode.DIGIT2)
        );
        Assertions.assertEquals(
                Optional.empty(),
                defaults.conflictingAction(KeyBindingAction.MAGIC_SLOT_1, KeyCode.DIGIT1)
        );
        Assertions.assertEquals(Optional.empty(), defaults.conflictingAction(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q));
    }

    @Test
    void assignsFreeKeyToImmutableCopyWithoutChangingOriginal() {
        KeyBindings defaults = KeyBindings.defaults();

        KeyBindings changed = defaults.withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);

        Assertions.assertEquals(Optional.of(KeyCode.Q), changed.keyFor(KeyBindingAction.MAGIC_SLOT_1));
        Assertions.assertEquals(Optional.of(KeyBindingAction.MAGIC_SLOT_1), changed.actionFor(KeyCode.Q));
        Assertions.assertEquals(Optional.empty(), changed.actionFor(KeyCode.DIGIT1));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT2), changed.keyFor(KeyBindingAction.MAGIC_SLOT_2));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT1), defaults.keyFor(KeyBindingAction.MAGIC_SLOT_1));
        Assertions.assertNotEquals(defaults, changed);
    }

    @Test
    void rejectsAssigningKeyOwnedByAnotherAction() {
        KeyBindings defaults = KeyBindings.defaults();

        IllegalArgumentException conflict = Assertions.assertThrows(IllegalArgumentException.class, () -> defaults.withKey(
                KeyBindingAction.MAGIC_SLOT_1,
                KeyCode.DIGIT2
        ));

        Assertions.assertTrue(conflict.getMessage().contains("MAGIC_SLOT_2"), conflict.getMessage());
        Assertions.assertEquals(KeyBindings.defaults(), defaults);
    }

    @Test
    void reassigningSameKeyToSameActionKeepsEquivalentSnapshot() {
        KeyBindings defaults = KeyBindings.defaults();

        KeyBindings same = defaults.withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.DIGIT1);

        Assertions.assertEquals(defaults, same);
        Assertions.assertEquals(defaults.hashCode(), same.hashCode());
    }

    @Test
    void replacesConflictingActionByUnbindingItAndFreeingOldKeyOfTarget() {
        KeyBindings custom = KeyBindings.defaults().withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);

        KeyBindings replaced = custom.withReplacedKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.DIGIT2);

        Assertions.assertEquals(Optional.of(KeyCode.DIGIT2), replaced.keyFor(KeyBindingAction.MAGIC_SLOT_1));
        Assertions.assertEquals(Optional.empty(), replaced.keyFor(KeyBindingAction.MAGIC_SLOT_2));
        Assertions.assertEquals(
                Optional.empty(),
                replaced
                    .actionFor(KeyCode.DIGIT2)
                    .filter(action -> action != KeyBindingAction.MAGIC_SLOT_1)
        );
        Assertions.assertEquals(Optional.empty(), replaced.actionFor(KeyCode.Q));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT3), replaced.keyFor(KeyBindingAction.MAGIC_SLOT_3));
        Assertions.assertEquals(Optional.of(KeyCode.Q), custom.keyFor(KeyBindingAction.MAGIC_SLOT_1));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT2), custom.keyFor(KeyBindingAction.MAGIC_SLOT_2));
    }

    @Test
    void unbindsSingleActionAndAllowsRebindingItLater() {
        KeyBindings defaults = KeyBindings.defaults();

        KeyBindings unbound = defaults.withoutKey(KeyBindingAction.FOCUS_TRAVERSAL);

        Assertions.assertEquals(Optional.empty(), unbound.keyFor(KeyBindingAction.FOCUS_TRAVERSAL));
        Assertions.assertEquals(Optional.empty(), unbound.actionFor(KeyCode.TAB));
        Assertions.assertEquals(Optional.of(KeyCode.ESCAPE), unbound.keyFor(KeyBindingAction.BACK));
        Assertions.assertEquals(Optional.of(KeyCode.TAB), defaults.keyFor(KeyBindingAction.FOCUS_TRAVERSAL));
        KeyBindings rebound = unbound.withKey(KeyBindingAction.FOCUS_TRAVERSAL, KeyCode.F2);
        Assertions.assertEquals(Optional.of(KeyCode.F2), rebound.keyFor(KeyBindingAction.FOCUS_TRAVERSAL));
    }

    @Test
    void resetsModifiedSnapshotToDefaultsWithoutChangingIt() {
        KeyBindings modified =
                KeyBindings
            .defaults()
            .withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q)
            .withoutKey(KeyBindingAction.BACK);

        KeyBindings reset = modified.withDefaults();

        Assertions.assertEquals(KeyBindings.defaults(), reset);
        Assertions.assertEquals(Optional.of(KeyCode.Q), modified.keyFor(KeyBindingAction.MAGIC_SLOT_1));
        Assertions.assertEquals(Optional.empty(), modified.keyFor(KeyBindingAction.BACK));
    }

    @Test
    void acceptsOnlyConcreteNonModifierKeys() {
        for (KeyCode bindable :
                List.of(
                        KeyCode.DIGIT1,
                        KeyCode.DIGIT0,
                        KeyCode.A,
                        KeyCode.TAB,
                        KeyCode.ESCAPE,
                        KeyCode.ENTER,
                        KeyCode.F1,
                        KeyCode.F12,
                        KeyCode.SPACE,
                        KeyCode.LEFT
        )) {
            Assertions.assertTrue(KeyBindings.isBindableKey(bindable), bindable.name());
        }
        for (KeyCode rejected : List.of(KeyCode.SHIFT, KeyCode.CONTROL, KeyCode.ALT, KeyCode.META, KeyCode.UNDEFINED)) {
            Assertions.assertFalse(KeyBindings.isBindableKey(rejected), rejected.name());
            Assertions.assertThrows(IllegalArgumentException.class, () -> KeyBindings
                .defaults()
                .withKey(KeyBindingAction.MAGIC_SLOT_1, rejected));
            Assertions.assertThrows(IllegalArgumentException.class, () -> KeyBindings
                .defaults()
                .withReplacedKey(KeyBindingAction.MAGIC_SLOT_1, rejected));
        }
    }

    @Test
    void rejectsNullArguments() {
        KeyBindings defaults = KeyBindings.defaults();

        Assertions.assertThrows(NullPointerException.class, () -> defaults.keyFor(null));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.actionFor(null));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.conflictingAction(null, KeyCode.Q));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.conflictingAction(
                KeyBindingAction.MAGIC_SLOT_1,
                null
        ));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.withKey(null, KeyCode.Q));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.withKey(KeyBindingAction.MAGIC_SLOT_1, null));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.withReplacedKey(null, KeyCode.Q));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.withReplacedKey(
                KeyBindingAction.MAGIC_SLOT_1,
                null
        ));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.withoutKey(null));
        Assertions.assertThrows(NullPointerException.class, () -> KeyBindings.isBindableKey(null));
    }

    @Test
    void snapshotEqualityComparesEveryActionBinding() {
        KeyBindings first =
                KeyBindings
            .defaults()
            .withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q)
            .withoutKey(KeyBindingAction.BACK);
        KeyBindings same =
                KeyBindings
            .defaults()
            .withoutKey(KeyBindingAction.BACK)
            .withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        KeyBindings differentKey =
                KeyBindings
            .defaults()
            .withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.W)
            .withoutKey(KeyBindingAction.BACK);
        KeyBindings differentUnbound = KeyBindings.defaults().withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);

        Assertions.assertEquals(first, same);
        Assertions.assertEquals(first.hashCode(), same.hashCode());
        Assertions.assertNotEquals(first, differentKey);
        Assertions.assertNotEquals(first, differentUnbound);
    }
}

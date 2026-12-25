package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Objects;
import java.util.Optional;
import javafx.scene.input.KeyCode;

/**
 * Перенастраиваемое действие управления: десять позиционных магических слотов
 * (1–9, 0) и три клавиши навигации.
 */
public enum KeyBindingAction {
    MAGIC_SLOT_1("magic-slot-1", "keyBinding.action.magicSlot1", 0, KeyCode.DIGIT1),
    MAGIC_SLOT_2("magic-slot-2", "keyBinding.action.magicSlot2", 1, KeyCode.DIGIT2),
    MAGIC_SLOT_3("magic-slot-3", "keyBinding.action.magicSlot3", 2, KeyCode.DIGIT3),
    MAGIC_SLOT_4("magic-slot-4", "keyBinding.action.magicSlot4", 3, KeyCode.DIGIT4),
    MAGIC_SLOT_5("magic-slot-5", "keyBinding.action.magicSlot5", 4, KeyCode.DIGIT5),
    MAGIC_SLOT_6("magic-slot-6", "keyBinding.action.magicSlot6", 5, KeyCode.DIGIT6),
    MAGIC_SLOT_7("magic-slot-7", "keyBinding.action.magicSlot7", 6, KeyCode.DIGIT7),
    MAGIC_SLOT_8("magic-slot-8", "keyBinding.action.magicSlot8", 7, KeyCode.DIGIT8),
    MAGIC_SLOT_9("magic-slot-9", "keyBinding.action.magicSlot9", 8, KeyCode.DIGIT9),
    MAGIC_SLOT_0("magic-slot-0", "keyBinding.action.magicSlot0", 9, KeyCode.DIGIT0),
    FOCUS_TRAVERSAL("focus-traversal", "keyBinding.action.focusTraversal", -1, KeyCode.TAB),
    BACK("back", "keyBinding.action.back", -1, KeyCode.ESCAPE),
    CONFIRM("confirm", "keyBinding.action.confirm", -1, KeyCode.ENTER),;
    public static final int MAGIC_SLOT_COUNT = 10;
    private final String code;
    private final String messageKey;
    private final int magicSlotIndex;
    private final KeyCode defaultKey;

    KeyBindingAction(String code, String messageKey, int magicSlotIndex, KeyCode defaultKey) {
        this.code = code;
        this.messageKey = messageKey;
        this.magicSlotIndex = magicSlotIndex;
        this.defaultKey = defaultKey;
    }

    public String code() {
        return code;
    }

    public String messageKey() {
        return messageKey;
    }

    public boolean isMagicSlot() {
        return magicSlotIndex >= 0;
    }

    /**
     * Позиционный индекс магического слота 0–9 для будущего слоя магических кнопок.
     */
    public int magicSlotIndex() {
        if (!isMagicSlot()) {
            throw new IllegalStateException("Действие не является магическим слотом: " + name());
        }
        return magicSlotIndex;
    }

    public KeyCode defaultKey() {
        return defaultKey;
    }

    public static Optional<KeyBindingAction> forMagicSlotIndex(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= MAGIC_SLOT_COUNT) {
            return Optional.empty();
        }
        for (KeyBindingAction action : values()) {
            if (action.magicSlotIndex == slotIndex) {
                return Optional.of(action);
            }
        }
        return Optional.empty();
    }

    public static KeyBindingAction fromCode(String storedCode) {
        Objects.requireNonNull(storedCode, "storedCode");
        String normalizedCode = storedCode.trim();
        for (KeyBindingAction action : values()) {
            if (action.code.equalsIgnoreCase(normalizedCode)) {
                return action;
            }
        }
        throw new IllegalArgumentException("Неизвестный код действия управления: " + storedCode);
    }
}

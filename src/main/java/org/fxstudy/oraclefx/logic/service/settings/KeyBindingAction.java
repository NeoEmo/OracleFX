package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import javafx.scene.input.KeyCode;

/**
 * Перенастраиваемое действие управления: десять позиционных магических слотов
 * (1–9, 0), три клавиши навигации и переключение полного экрана ({@code F11}) —
 * всего 14 действий.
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
    FOCUS_TRAVERSAL("focus-traversal", "keyBinding.action.focusTraversal", KeyCode.TAB),
    BACK("back", "keyBinding.action.back", KeyCode.ESCAPE),
    CONFIRM("confirm", "keyBinding.action.confirm", KeyCode.ENTER),
    TOGGLE_FULLSCREEN("toggle-fullscreen", "keyBinding.action.toggleFullscreen", KeyCode.F11),;
    public static final int MAGIC_SLOT_COUNT = 10;
    private final String code;
    private final String messageKey;
    private final OptionalInt magicSlotIndex;
    private final KeyCode defaultKey;

    KeyBindingAction(String code, String messageKey, int slotIndex, KeyCode defaultKey) {
        this(code, messageKey, OptionalInt.of(slotIndex), defaultKey);
    }

    KeyBindingAction(String code, String messageKey, KeyCode defaultKey) {
        this(code, messageKey, OptionalInt.empty(), defaultKey);
    }

    private KeyBindingAction(String code, String messageKey, OptionalInt magicSlotIndex, KeyCode defaultKey) {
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
        return magicSlotIndex.isPresent();
    }

    /**
     * Позиционный индекс магического слота 0–9 для магических кнопок.
     */
    public int magicSlotIndex() {
        return magicSlotIndex.orElseThrow(() -> new IllegalStateException(
                "Действие не является магическим слотом: " + name()
        ));
    }

    public KeyCode defaultKey() {
        return defaultKey;
    }

    public static Optional<KeyBindingAction> forMagicSlotIndex(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= MAGIC_SLOT_COUNT) {
            return Optional.empty();
        }
        for (KeyBindingAction action : values()) {
            if (action.magicSlotIndex.isPresent() && action.magicSlotIndex.getAsInt() == slotIndex) {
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

package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javafx.scene.input.KeyCode;

/**
 * Неизменяемый снимок раскладки клавиш: каждому действию назначена одна
 * конкретная клавиша или не назначено ничего. Клавиши действий не повторяются.
 */
public final class KeyBindings {
    private final Map<KeyBindingAction, KeyCode> keys;

    private KeyBindings(Map<KeyBindingAction, KeyCode> keys) {
        this.keys = keys;
    }

    public static KeyBindings defaults() {
        EnumMap<KeyBindingAction, KeyCode> defaultKeys = new EnumMap<>(KeyBindingAction.class);
        for (KeyBindingAction action : KeyBindingAction.values()) {
            defaultKeys.put(action, action.defaultKey());
        }
        return new KeyBindings(Collections.unmodifiableMap(defaultKeys));
    }

    /**
     * Допустима ли клавиша для назначения: конкретная, не модификатор и не UNDEFINED.
     */
    public static boolean isBindableKey(KeyCode key) {
        Objects.requireNonNull(key, "key");
        return key != KeyCode.UNDEFINED && !key.isModifierKey();
    }

    public Optional<KeyCode> keyFor(KeyBindingAction action) {
        Objects.requireNonNull(action, "action");
        return Optional.ofNullable(keys.get(action));
    }

    public Optional<KeyBindingAction> actionFor(KeyCode key) {
        Objects.requireNonNull(key, "key");
        for (Map.Entry<KeyBindingAction, KeyCode> entry : keys.entrySet()) {
            if (key.equals(entry.getValue())) {
                return Optional.of(entry.getKey());
            }
        }
        return Optional.empty();
    }

    /**
     * Возвращает другое действие, уже занявшее клавишу, или пусто, если клавиша свободна
     * либо назначена этому же действию.
     */
    public Optional<KeyBindingAction> conflictingAction(KeyBindingAction action, KeyCode key) {
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(key, "key");
        for (Map.Entry<KeyBindingAction, KeyCode> entry : keys.entrySet()) {
            if (entry.getKey() != action && key.equals(entry.getValue())) {
                return Optional.of(entry.getKey());
            }
        }
        return Optional.empty();
    }

    /**
     * Назначает свободную клавишу действию. Конфликт с другим действием отклоняется.
     */
    public KeyBindings withKey(KeyBindingAction action, KeyCode key) {
        Objects.requireNonNull(action, "action");
        requireBindableKey(key);
        Optional<KeyBindingAction> conflictingAction = conflictingAction(action, key);
        if (conflictingAction.isPresent()) {
            throw new IllegalArgumentException("Клавиша "
                    + key
                    + " уже назначена действию "
                    + conflictingAction.get());
        }
        EnumMap<KeyBindingAction, KeyCode> updated = copyKeys();
        updated.put(action, key);
        return new KeyBindings(Collections.unmodifiableMap(updated));
    }

    /**
     * Назначает клавишу действию и снимает её с конфликтующего действия.
     */
    public KeyBindings withReplacedKey(KeyBindingAction action, KeyCode key) {
        Objects.requireNonNull(action, "action");
        requireBindableKey(key);
        EnumMap<KeyBindingAction, KeyCode> updated = copyKeys();
        for (KeyBindingAction candidate : KeyBindingAction.values()) {
            if (candidate != action && key.equals(updated.get(candidate))) {
                updated.remove(candidate);
            }
        }
        updated.put(action, key);
        return new KeyBindings(Collections.unmodifiableMap(updated));
    }

    public KeyBindings withoutKey(KeyBindingAction action) {
        Objects.requireNonNull(action, "action");
        EnumMap<KeyBindingAction, KeyCode> updated = copyKeys();
        updated.remove(action);
        return new KeyBindings(Collections.unmodifiableMap(updated));
    }

    public KeyBindings withDefaults() {
        return defaults();
    }

    /**
     * Создаёт снимок из разобранных привязок (значение {@code null} — не назначено).
     * Дубликаты клавиш и недопустимые клавиши отклоняются.
     */
    static KeyBindings fromMap(Map<KeyBindingAction, KeyCode> bindings) {
        Objects.requireNonNull(bindings, "bindings");
        EnumMap<KeyBindingAction, KeyCode> validated = new EnumMap<>(KeyBindingAction.class);
        EnumMap<KeyCode, KeyBindingAction> occupiedKeys = new EnumMap<>(KeyCode.class);
        for (Map.Entry<KeyBindingAction, KeyCode> entry : bindings.entrySet()) {
            KeyBindingAction action = Objects.requireNonNull(entry.getKey(), "binding action");
            KeyCode key = entry.getValue();
            if (key == null) {
                continue;
            }
            requireBindableKey(key);
            KeyBindingAction previousAction = occupiedKeys.put(key, action);
            if (previousAction != null) {
                throw new IllegalArgumentException(
                        "Клавиша " + key + " назначена нескольким действиям: " + previousAction + " и " + action
                );
            }
            validated.put(action, key);
        }
        return new KeyBindings(Collections.unmodifiableMap(validated));
    }

    private EnumMap<KeyBindingAction, KeyCode> copyKeys() {
        EnumMap<KeyBindingAction, KeyCode> copy = new EnumMap<>(KeyBindingAction.class);
        copy.putAll(keys);
        return copy;
    }

    private static void requireBindableKey(KeyCode key) {
        Objects.requireNonNull(key, "key");
        if (!isBindableKey(key)) {
            throw new IllegalArgumentException("Клавиша не подходит для назначения: " + key);
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof KeyBindings otherBindings)) {
            return false;
        }
        return keys.equals(otherBindings.keys);
    }

    @Override
    public int hashCode() {
        return keys.hashCode();
    }

    @Override
    public String toString() {
        return "KeyBindings" + keys;
    }
}

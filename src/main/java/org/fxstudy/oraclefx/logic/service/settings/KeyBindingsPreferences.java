package org.fxstudy.oraclefx.logic.service.settings;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.prefs.Preferences;
import javafx.scene.input.KeyCode;

/**
 * Сохраняет раскладку клавиш в пользовательских настройках через {@link Preferences}.
 * Отсутствующее значение означает клавишу по умолчанию, явное «NONE» — не назначено,
 * повреждённые значения откатываются к умолчанию, а конфликтующие ключи — ко всей
 * раскладке по умолчанию.
 */
public final class KeyBindingsPreferences {
    public static final String KEY_PREFIX = "controls.key.";
    public static final String UNBOUND_VALUE = "NONE";
    private final Preferences preferences;

    public KeyBindingsPreferences(Preferences preferences) {
        this.preferences = Objects.requireNonNull(preferences, "preferences");
    }

    public static KeyBindingsPreferences applicationDefaults() {
        return new KeyBindingsPreferences(Preferences.userNodeForPackage(KeyBindingsPreferences.class));
    }

    public static String preferenceKey(KeyBindingAction action) {
        Objects.requireNonNull(action, "action");
        return KEY_PREFIX + action.code();
    }

    public KeyBindings load() {
        try {
            EnumMap<KeyBindingAction, KeyCode> loaded = new EnumMap<>(KeyBindingAction.class);
            Set<KeyCode> usedKeys = new HashSet<>();
            for (KeyBindingAction action : KeyBindingAction.values()) {
                KeyCode key = loadKey(action);
                if (key == null) {
                    continue;
                }
                if (!usedKeys.add(key)) {
                    return KeyBindings.defaults();
                }
                loaded.put(action, key);
            }
            return KeyBindings.fromMap(loaded);
        } catch (IllegalStateException | IllegalArgumentException | SecurityException _) {
            return KeyBindings.defaults();
        }
    }

    public void save(KeyBindings bindings) {
        Objects.requireNonNull(bindings, "bindings");
        try {
            for (KeyBindingAction action : KeyBindingAction.values()) {
                String storedValue = bindings.keyFor(action).map(KeyCode::name).orElse(UNBOUND_VALUE);
                preferences.put(preferenceKey(action), storedValue);
            }
        } catch (IllegalStateException | SecurityException _) {
            // Настройки недоступны: выбранная раскладка продолжает действовать в текущем сеансе.
        }
    }

    private KeyCode loadKey(KeyBindingAction action) {
        String storedValue = preferences.get(preferenceKey(action), null);
        if (storedValue == null) {
            return action.defaultKey();
        }
        String normalizedValue = storedValue.trim();
        if (normalizedValue.isEmpty()) {
            return action.defaultKey();
        }
        if (UNBOUND_VALUE.equalsIgnoreCase(normalizedValue)) {
            return null;
        }
        try {
            KeyCode key = KeyCode.valueOf(normalizedValue.toUpperCase(Locale.ROOT));
            if (!KeyBindings.isBindableKey(key)) {
                return action.defaultKey();
            }
            return key;
        } catch (IllegalArgumentException _) {
            return action.defaultKey();
        }
    }
}

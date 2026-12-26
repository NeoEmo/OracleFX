package org.fxstudy.oraclefx.logic.service.settings;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.scene.input.KeyCode;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class KeyBindingsPreferencesTest {
    private Preferences node;

    @BeforeEach
    void createIsolatedNode() {
        node = Preferences.userRoot().node("oraclefx-key-bindings-preferences-test-" + UUID.randomUUID());
    }

    @AfterEach
    void removeIsolatedNode() throws BackingStoreException {
        node.removeNode();
    }

    @Test
    void defaultsWhenNothingIsStored() {
        KeyBindingsPreferences preferences = new KeyBindingsPreferences(node);

        Assertions.assertEquals(KeyBindings.defaults(), preferences.load());
    }

    @Test
    void savesAndLoadsEveryActionIncludingUnboundActions() {
        KeyBindings selected = KeyBindings
            .defaults()
            .withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q)
            .withoutKey(KeyBindingAction.MAGIC_SLOT_2)
            .withKey(KeyBindingAction.MAGIC_SLOT_3, KeyCode.DIGIT2)
            .withReplacedKey(KeyBindingAction.MAGIC_SLOT_4, KeyCode.TAB)
            .withKey(KeyBindingAction.BACK, KeyCode.B)
            .withKey(KeyBindingAction.CONFIRM, KeyCode.F4)
            .withKey(KeyBindingAction.TOGGLE_FULLSCREEN, KeyCode.F10);
        KeyBindingsPreferences firstLaunch = new KeyBindingsPreferences(node);

        firstLaunch.save(selected);

        KeyBindingsPreferences nextLaunch = new KeyBindingsPreferences(node);
        Assertions.assertEquals(selected, nextLaunch.load());
        Assertions.assertEquals(
                KeyBindingsPreferences.UNBOUND_VALUE,
                node.get(KeyBindingsPreferences.preferenceKey(KeyBindingAction.MAGIC_SLOT_2), null)
        );
        Assertions.assertEquals(
                KeyBindingsPreferences.UNBOUND_VALUE,
                node.get(KeyBindingsPreferences.preferenceKey(KeyBindingAction.FOCUS_TRAVERSAL), null)
        );
    }

    @Test
    void treatsMissingValueAsDefaultAndExplicitNoneAsUnbound() {
        node.put(KeyBindingsPreferences.preferenceKey(KeyBindingAction.MAGIC_SLOT_1), " none ");

        KeyBindings loaded = new KeyBindingsPreferences(node).load();

        Assertions.assertEquals(Optional.empty(), loaded.keyFor(KeyBindingAction.MAGIC_SLOT_1));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT2), loaded.keyFor(KeyBindingAction.MAGIC_SLOT_2));
        Assertions.assertEquals(Optional.of(KeyCode.TAB), loaded.keyFor(KeyBindingAction.FOCUS_TRAVERSAL));
    }

    @Test
    void fallsBackToDefaultForInvalidStoredKeyValues() {
        for (String invalidValue : List.of("", "   ", "NOT_A_KEY", "SHIFT", "CONTROL", "UNDEFINED", "DIGIT10")) {
            node.put(KeyBindingsPreferences.preferenceKey(KeyBindingAction.MAGIC_SLOT_1), invalidValue);

            KeyBindings loaded = new KeyBindingsPreferences(node).load();

            Assertions.assertEquals(KeyBindings.defaults(), loaded, "invalid value: «" + invalidValue + "»");
        }
    }

    @Test
    void keepsValidStoredBindingsWhileCorruptedActionFallsBackToDefault() {
        node.put(KeyBindingsPreferences.preferenceKey(KeyBindingAction.MAGIC_SLOT_1), "q");
        node.put(KeyBindingsPreferences.preferenceKey(KeyBindingAction.MAGIC_SLOT_2), "broken");
        node.put(KeyBindingsPreferences.preferenceKey(KeyBindingAction.FOCUS_TRAVERSAL), "f2");

        KeyBindings loaded = new KeyBindingsPreferences(node).load();

        Assertions.assertEquals(Optional.of(KeyCode.Q), loaded.keyFor(KeyBindingAction.MAGIC_SLOT_1));
        Assertions.assertEquals(Optional.of(KeyCode.DIGIT2), loaded.keyFor(KeyBindingAction.MAGIC_SLOT_2));
        Assertions.assertEquals(Optional.of(KeyCode.F2), loaded.keyFor(KeyBindingAction.FOCUS_TRAVERSAL));
    }

    @Test
    void rollsBackEntireLayoutToDefaultsWhenStoredKeysCollide() {
        node.put(KeyBindingsPreferences.preferenceKey(KeyBindingAction.MAGIC_SLOT_3), "q");
        node.put(KeyBindingsPreferences.preferenceKey(KeyBindingAction.MAGIC_SLOT_1), "ENTER");

        KeyBindings loaded = new KeyBindingsPreferences(node).load();

        Assertions.assertEquals(KeyBindings.defaults(), loaded);

        node.put(KeyBindingsPreferences.preferenceKey(KeyBindingAction.MAGIC_SLOT_1), "Q");
        node.put(KeyBindingsPreferences.preferenceKey(KeyBindingAction.MAGIC_SLOT_2), "q");

        Assertions.assertEquals(KeyBindings.defaults(), new KeyBindingsPreferences(node).load());
    }

    @Test
    void rejectsNullBindingsOnSave() {
        KeyBindingsPreferences preferences = new KeyBindingsPreferences(node);

        Assertions.assertThrows(NullPointerException.class, () -> preferences.save(null));
    }

    @Test
    void fallsBackWithoutThrowingWhenPreferencesNodeIsUnavailable() throws Exception {
        Preferences removedNode = node.node("removed");
        removedNode.removeNode();
        KeyBindingsPreferences preferences = new KeyBindingsPreferences(removedNode);

        Assertions.assertEquals(KeyBindings.defaults(), preferences.load());
        Assertions.assertDoesNotThrow(() -> preferences.save(KeyBindings
            .defaults()
            .withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q)
        ));
    }

    @Test
    void keyBindingsLanguageAndSoundPreferencesDoNotOverwriteEachOther() {
        InterfaceLanguagePreferences languagePreferences = new InterfaceLanguagePreferences(node);
        SoundSettingsPreferences soundPreferences = new SoundSettingsPreferences(node);
        KeyBindingsPreferences keyBindingsPreferences = new KeyBindingsPreferences(node);
        SoundSettings selectedSound = new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        KeyBindings selectedBindings =
                KeyBindings
            .defaults()
            .withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q)
            .withoutKey(KeyBindingAction.BACK);

        languagePreferences.save(InterfaceLanguage.EN);
        soundPreferences.save(selectedSound);
        keyBindingsPreferences.save(selectedBindings);

        Assertions.assertEquals(InterfaceLanguage.EN, languagePreferences.load());
        Assertions.assertEquals(selectedSound, soundPreferences.load());
        Assertions.assertEquals(selectedBindings, keyBindingsPreferences.load());

        keyBindingsPreferences.save(KeyBindings.defaults());
        Assertions.assertEquals(InterfaceLanguage.EN, languagePreferences.load());
        Assertions.assertEquals(selectedSound, soundPreferences.load());
        Assertions.assertEquals(KeyBindings.defaults(), keyBindingsPreferences.load());

        languagePreferences.save(InterfaceLanguage.RU);
        soundPreferences.save(SoundSettings.defaults());
        Assertions.assertEquals(KeyBindings.defaults(), keyBindingsPreferences.load());
    }

    @Test
    void exposesDistinctStablePreferenceKeysForEveryAction() {
        Set<String> keys = new HashSet<>();
        for (KeyBindingAction action : KeyBindingAction.values()) {
            String key = KeyBindingsPreferences.preferenceKey(action);
            Assertions.assertTrue(key.startsWith(KeyBindingsPreferences.KEY_PREFIX), key);
            Assertions.assertTrue(key.endsWith("." + action.code()), key);
            Assertions.assertEquals(14, KeyBindingAction.values().length);
            Assertions.assertTrue(keys.add(key), "duplicate preference key: " + key);
        }
        Assertions.assertThrows(NullPointerException.class, () -> KeyBindingsPreferences.preferenceKey(null));
    }

    @Test
    void rejectsNullPreferences() {
        Assertions.assertThrows(NullPointerException.class, () -> new KeyBindingsPreferences(null));
    }
}

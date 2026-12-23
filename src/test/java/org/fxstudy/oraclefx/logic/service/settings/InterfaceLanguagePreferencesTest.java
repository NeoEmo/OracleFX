package org.fxstudy.oraclefx.logic.service.settings;

import java.util.UUID;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InterfaceLanguagePreferencesTest {
    private Preferences node;

    @BeforeEach
    void createIsolatedNode() {
        node = Preferences.userRoot().node("oraclefx-preferences-test-" + UUID.randomUUID());
    }

    @AfterEach
    void removeIsolatedNode() throws BackingStoreException {
        node.removeNode();
    }

    @Test
    void defaultsToRussianWhenNothingIsStored() {
        InterfaceLanguagePreferences preferences = new InterfaceLanguagePreferences(node);

        Assertions.assertEquals(InterfaceLanguage.RU, preferences.load());
    }

    @Test
    void savesAndLoadsSelectedLanguage() {
        InterfaceLanguagePreferences firstLaunch = new InterfaceLanguagePreferences(node);
        firstLaunch.save(InterfaceLanguage.EN);

        InterfaceLanguagePreferences nextLaunch = new InterfaceLanguagePreferences(node);
        Assertions.assertEquals(InterfaceLanguage.EN, nextLaunch.load());
    }

    @Test
    void fallsBackToRussianWhenStoredValueIsCorrupted() {
        node.put(InterfaceLanguagePreferences.LANGUAGE_KEY, "not-a-language");

        InterfaceLanguagePreferences preferences = new InterfaceLanguagePreferences(node);
        Assertions.assertEquals(InterfaceLanguage.RU, preferences.load());
    }

    @Test
    void rejectsNullLanguageOnSave() {
        InterfaceLanguagePreferences preferences = new InterfaceLanguagePreferences(node);

        Assertions.assertThrows(NullPointerException.class, () -> preferences.save(null));
    }
}

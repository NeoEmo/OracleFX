package org.fxstudy.oraclefx.logic.service.settings;

import java.util.UUID;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.scene.input.KeyCode;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ApplicationSettingsPreferencesTest {
    private Preferences node;

    @BeforeEach
    void createIsolatedNode() {
        node = Preferences.userRoot().node("oraclefx-application-preferences-test-" + UUID.randomUUID());
    }

    @AfterEach
    void removeIsolatedNode() throws BackingStoreException {
        node.removeNode();
    }

    @Test
    void defaultsToFiftyMillisWhenNothingIsStored() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);

        Assertions.assertEquals(ApplicationSettings.defaults(), preferences.load());
        Assertions.assertEquals(50, preferences.load().typingFrameMillis());
        Assertions.assertFalse(preferences.isFixed());
    }

    @Test
    void savesAndLoadsTypingSpeedAcrossInstances() {
        ApplicationSettings selected = ApplicationSettings.defaults().withTypingFrameMillis(75);
        ApplicationSettingsPreferences firstLaunch = new ApplicationSettingsPreferences(node);
        firstLaunch.save(selected);

        ApplicationSettingsPreferences nextLaunch = new ApplicationSettingsPreferences(node);
        Assertions.assertEquals(selected, nextLaunch.load());
        Assertions.assertEquals("75", node.get(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, null));
    }

    @Test
    void acceptsBoundaryAndTrimmedStoredValues() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);

        node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, "10");
        Assertions.assertEquals(10, preferences.load().typingFrameMillis());

        node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, "100");
        Assertions.assertEquals(100, preferences.load().typingFrameMillis());

        node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, " 75 ");
        Assertions.assertEquals(75, preferences.load().typingFrameMillis());
    }

    @Test
    void fallsBackToFiftyForCorruptedOrOutOfRangeValues() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);

        for (String corruptedValue :
                new String[] {"", "   ", "not-a-number", "50.5", "null", "0", "-1", "9", "101", "99999999999999999999"}) {
            node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, corruptedValue);
            Assertions.assertEquals(
                    50,
                    preferences.load().typingFrameMillis(),
                    "повреждённое значение: '" + corruptedValue + "'"
            );
        }
    }

    @Test
    void rejectsNullSettingsOnSave() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);

        Assertions.assertThrows(NullPointerException.class, () -> preferences.save(null));
    }

    @Test
    void fallsBackWithoutThrowingWhenPreferencesNodeIsUnavailable() throws Exception {
        Preferences removedNode = node.node("removed");
        removedNode.removeNode();
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(removedNode);

        Assertions.assertEquals(ApplicationSettings.defaults(), preferences.load());
        Assertions.assertDoesNotThrow(() -> preferences.save(ApplicationSettings.defaults().withTypingFrameMillis(80)));
    }

    @Test
    void applicationSettingsDoNotOverwriteOtherPreferenceStores() {
        InterfaceLanguagePreferences languagePreferences = new InterfaceLanguagePreferences(node);
        SoundSettingsPreferences soundPreferences = new SoundSettingsPreferences(node);
        KeyBindingsPreferences keyBindingsPreferences = new KeyBindingsPreferences(node);
        GraphicsSettingsPreferences graphicsPreferences = new GraphicsSettingsPreferences(node);
        ApplicationSettingsPreferences applicationPreferences = new ApplicationSettingsPreferences(node);
        InterfaceLanguage language = InterfaceLanguage.EN;
        SoundSettings sound = new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        KeyBindings keyBindings = KeyBindings.defaults().withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        GraphicsSettings graphics = GraphicsSettings.defaults().withParticlesEnabled(false);
        ApplicationSettings application = ApplicationSettings.defaults().withTypingFrameMillis(80);

        languagePreferences.save(language);
        soundPreferences.save(sound);
        keyBindingsPreferences.save(keyBindings);
        graphicsPreferences.save(graphics);
        applicationPreferences.save(application);

        Assertions.assertEquals(application, applicationPreferences.load());
        Assertions.assertEquals(language, languagePreferences.load());
        Assertions.assertEquals(sound, soundPreferences.load());
        Assertions.assertEquals(keyBindings, keyBindingsPreferences.load());
        Assertions.assertEquals(graphics, graphicsPreferences.load());

        graphicsPreferences.save(GraphicsSettings.defaults());
        Assertions.assertEquals(application, applicationPreferences.load());
        Assertions.assertEquals("80", node.get(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, null));
    }

    @Test
    void fixedPreferencesDoNotTouchSystemStore() {
        Preferences otherNode = node.node("other");
        ApplicationSettings fixedSettings = ApplicationSettings.defaults().withTypingFrameMillis(30);
        ApplicationSettingsPreferences preferences = ApplicationSettingsPreferences.fixed(fixedSettings);

        Assertions.assertTrue(preferences.isFixed());
        Assertions.assertEquals(fixedSettings, preferences.load());
        preferences.save(ApplicationSettings.defaults().withTypingFrameMillis(90));

        Assertions.assertEquals(fixedSettings, preferences.load());
        Assertions.assertNull(node.get(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, null));
        Assertions.assertNull(otherNode.get(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, null));
    }
}

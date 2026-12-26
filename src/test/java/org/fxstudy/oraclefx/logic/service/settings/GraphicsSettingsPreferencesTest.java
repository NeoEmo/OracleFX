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

class GraphicsSettingsPreferencesTest {
    private Preferences node;

    @BeforeEach
    void createIsolatedNode() {
        node = Preferences.userRoot().node("oraclefx-graphics-preferences-test-" + UUID.randomUUID());
    }

    @AfterEach
    void removeIsolatedNode() throws BackingStoreException {
        node.removeNode();
    }

    @Test
    void defaultsToEnabledParticlesWhenNothingIsStored() {
        GraphicsSettingsPreferences preferences = new GraphicsSettingsPreferences(node);

        Assertions.assertEquals(GraphicsSettings.defaults(), preferences.load());
    }

    @Test
    void savesAndLoadsDisabledParticlesAndMagicButtonOptions() {
        GraphicsSettings selected = GraphicsSettings
            .defaults()
            .withParticlesEnabled(false)
            .withMagicButtonsVisible(false)
            .withMagicButtonsSizePercent(140);
        GraphicsSettingsPreferences firstLaunch = new GraphicsSettingsPreferences(node);
        firstLaunch.save(selected);

        GraphicsSettingsPreferences nextLaunch = new GraphicsSettingsPreferences(node);
        Assertions.assertEquals(selected, nextLaunch.load());
    }

    @Test
    void fallsBackForCorruptedMagicButtonVisibilityAndSize() {
        node.put(GraphicsSettingsPreferences.MAGIC_BUTTONS_VISIBLE_KEY, "maybe");
        node.put(GraphicsSettingsPreferences.MAGIC_BUTTONS_SIZE_KEY, "not-a-number");
        GraphicsSettings loaded = new GraphicsSettingsPreferences(node).load();
        Assertions.assertTrue(loaded.magicButtonsVisible());
        Assertions.assertEquals(GraphicsSettings.DEFAULT_MAGIC_BUTTONS_SIZE_PERCENT, loaded.magicButtonsSizePercent());

        for (String outOfRange : new String[] {"59", "141", "0", "-1", ""}) {
            node.put(GraphicsSettingsPreferences.MAGIC_BUTTONS_SIZE_KEY, outOfRange);
            Assertions.assertEquals(
                    GraphicsSettings.DEFAULT_MAGIC_BUTTONS_SIZE_PERCENT,
                    new GraphicsSettingsPreferences(node).load().magicButtonsSizePercent(),
                    "размер вне диапазона: '" + outOfRange + "'"
            );
        }

        node.put(GraphicsSettingsPreferences.MAGIC_BUTTONS_SIZE_KEY, " 125 ");
        node.put(GraphicsSettingsPreferences.MAGIC_BUTTONS_VISIBLE_KEY, " FALSE ");
        GraphicsSettings valid = new GraphicsSettingsPreferences(node).load();
        Assertions.assertEquals(125, valid.magicButtonsSizePercent());
        Assertions.assertFalse(valid.magicButtonsVisible());
    }

    @Test
    void acceptsTrimmedAndCaseInsensitiveStoredBooleans() {
        node.put(GraphicsSettingsPreferences.PARTICLES_ENABLED_KEY, "  FALSE ");
        Assertions.assertFalse(new GraphicsSettingsPreferences(node).load().particlesEnabled());

        node.put(GraphicsSettingsPreferences.PARTICLES_ENABLED_KEY, "TrUe");
        Assertions.assertTrue(new GraphicsSettingsPreferences(node).load().particlesEnabled());
    }

    @Test
    void fallsBackToDefaultsForCorruptedStoredValue() {
        for (String corruptedValue : new String[] {"", "   ", "maybe", "1", "yes", "null"}) {
            node.put(GraphicsSettingsPreferences.PARTICLES_ENABLED_KEY, corruptedValue);
            Assertions.assertEquals(
                    GraphicsSettings.defaults(),
                    new GraphicsSettingsPreferences(node).load(),
                    "повреждённое значение частиц: '" + corruptedValue + "'"
            );
        }
    }

    @Test
    void rejectsNullSettingsOnSave() {
        GraphicsSettingsPreferences preferences = new GraphicsSettingsPreferences(node);

        Assertions.assertThrows(NullPointerException.class, () -> preferences.save(null));
    }

    @Test
    void fallsBackWithoutThrowingWhenPreferencesNodeIsUnavailable() throws Exception {
        Preferences removedNode = node.node("removed");
        removedNode.removeNode();
        GraphicsSettingsPreferences preferences = new GraphicsSettingsPreferences(removedNode);

        Assertions.assertEquals(GraphicsSettings.defaults(), preferences.load());
        Assertions.assertDoesNotThrow(() -> preferences.save(GraphicsSettings.defaults().withParticlesEnabled(false)));
    }

    @Test
    void graphicsSettingsDoNotOverwriteOtherPreferenceStores() {
        InterfaceLanguagePreferences languagePreferences = new InterfaceLanguagePreferences(node);
        SoundSettingsPreferences soundPreferences = new SoundSettingsPreferences(node);
        KeyBindingsPreferences keyBindingsPreferences = new KeyBindingsPreferences(node);
        GraphicsSettingsPreferences graphicsPreferences = new GraphicsSettingsPreferences(node);
        InterfaceLanguage language = InterfaceLanguage.EN;
        SoundSettings sound = new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        KeyBindings keyBindings = KeyBindings.defaults().withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        GraphicsSettings graphics = GraphicsSettings
            .defaults()
            .withParticlesEnabled(false)
            .withMagicButtonsVisible(false)
            .withMagicButtonsSizePercent(80);

        languagePreferences.save(language);
        soundPreferences.save(sound);
        keyBindingsPreferences.save(keyBindings);
        graphicsPreferences.save(graphics);

        Assertions.assertEquals(graphics, graphicsPreferences.load());
        Assertions.assertEquals(language, languagePreferences.load());
        Assertions.assertEquals(sound, soundPreferences.load());
        Assertions.assertEquals(keyBindings, keyBindingsPreferences.load());

        languagePreferences.save(InterfaceLanguage.RU);
        soundPreferences.save(SoundSettings.defaults().withMuted(false));
        keyBindingsPreferences.save(KeyBindings.defaults());

        Assertions.assertEquals(graphics, graphicsPreferences.load());
    }
}

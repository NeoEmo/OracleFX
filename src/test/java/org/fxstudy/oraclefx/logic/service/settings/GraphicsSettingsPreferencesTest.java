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
    void savesAndLoadsCardAnimationsAndSmoothScrollIndependently() {
        GraphicsSettingsPreferences preferences = new GraphicsSettingsPreferences(node);
        GraphicsSettings withoutCardAnimations = GraphicsSettings.defaults().withCardAnimationsEnabled(false);
        preferences.save(withoutCardAnimations);
        Assertions.assertEquals(withoutCardAnimations, preferences.load());

        GraphicsSettings withoutSmoothScroll = GraphicsSettings.defaults().withSmoothScrollEnabled(false);
        preferences.save(withoutSmoothScroll);
        Assertions.assertEquals(withoutSmoothScroll, preferences.load());

        GraphicsSettings allDisabled = GraphicsSettings
            .defaults()
            .withParticlesEnabled(false)
            .withCardAnimationsEnabled(false)
            .withSmoothScrollEnabled(false);
        preferences.save(allDisabled);
        GraphicsSettings loaded = preferences.load();
        Assertions.assertFalse(loaded.particlesEnabled());
        Assertions.assertTrue(loaded.magicButtonsVisible());
        Assertions.assertEquals(GraphicsSettings.DEFAULT_MAGIC_BUTTONS_SIZE_PERCENT, loaded.magicButtonsSizePercent());
        Assertions.assertFalse(loaded.cardAnimationsEnabled());
        Assertions.assertFalse(loaded.smoothScrollEnabled());
    }

    @Test
    void fallsBackToEnabledForMissingOrCorruptedAnimationFlags() {
        GraphicsSettingsPreferences preferences = new GraphicsSettingsPreferences(node);
        Assertions.assertTrue(preferences.load().cardAnimationsEnabled());
        Assertions.assertTrue(preferences.load().smoothScrollEnabled());
        Assertions.assertTrue(preferences.load().oracleAnimationsEnabled());
        Assertions.assertTrue(preferences.load().magicButtonFloatEnabled());

        for (String corruptedValue : new String[] {"", "   ", "maybe", "1", "yes", "null"}) {
            node.put(GraphicsSettingsPreferences.CARD_ANIMATIONS_ENABLED_KEY, corruptedValue);
            node.put(GraphicsSettingsPreferences.SMOOTH_SCROLL_ENABLED_KEY, corruptedValue);
            node.put(GraphicsSettingsPreferences.ORACLE_ANIMATIONS_ENABLED_KEY, corruptedValue);
            node.put(GraphicsSettingsPreferences.MAGIC_BUTTON_FLOAT_ENABLED_KEY, corruptedValue);
            GraphicsSettings loaded = preferences.load();
            Assertions.assertTrue(loaded.cardAnimationsEnabled(), "анимации карт: '" + corruptedValue + "'");
            Assertions.assertTrue(loaded.smoothScrollEnabled(), "плавная прокрутка: '" + corruptedValue + "'");
            Assertions.assertTrue(loaded.oracleAnimationsEnabled(), "анимация Оракула: '" + corruptedValue + "'");
            Assertions.assertTrue(
                    loaded.magicButtonFloatEnabled(),
                    "левитация магических кнопок: '" + corruptedValue + "'"
            );
        }
    }

    @Test
    void savesAndLoadsInteractiveObjectsAndBackgroundEventsIndependently() {
        GraphicsSettingsPreferences preferences = new GraphicsSettingsPreferences(node);
        Assertions.assertTrue(preferences.load().interactiveObjectsEnabled());
        Assertions.assertTrue(preferences.load().backgroundEventsEnabled());

        GraphicsSettings withoutObjects = GraphicsSettings.defaults().withInteractiveObjectsEnabled(false);
        preferences.save(withoutObjects);
        Assertions.assertEquals(withoutObjects, preferences.load());
        Assertions.assertTrue(preferences.load().backgroundEventsEnabled());

        GraphicsSettings withoutBackground = GraphicsSettings.defaults().withBackgroundEventsEnabled(false);
        preferences.save(withoutBackground);
        Assertions.assertEquals(withoutBackground, preferences.load());
        Assertions.assertTrue(preferences.load().interactiveObjectsEnabled());

        GraphicsSettings bothDisabled =
                GraphicsSettings.defaults().withInteractiveObjectsEnabled(false).withBackgroundEventsEnabled(false);
        preferences.save(bothDisabled);
        Assertions.assertEquals(bothDisabled, preferences.load());
    }

    @Test
    void fallsBackToEnabledForCorruptedInteractionFlags() {
        for (String corruptedValue : new String[] {"", "   ", "maybe", "1", "yes", "null"}) {
            node.put(GraphicsSettingsPreferences.INTERACTIVE_OBJECTS_ENABLED_KEY, corruptedValue);
            node.put(GraphicsSettingsPreferences.BACKGROUND_EVENTS_ENABLED_KEY, corruptedValue);
            GraphicsSettings loaded = new GraphicsSettingsPreferences(node).load();
            Assertions.assertTrue(loaded.interactiveObjectsEnabled(), "интерактивные объекты: '"
                    + corruptedValue
                    + "'");
            Assertions.assertTrue(loaded.backgroundEventsEnabled(), "фоновые события: '" + corruptedValue + "'");
        }
        node.put(GraphicsSettingsPreferences.INTERACTIVE_OBJECTS_ENABLED_KEY, " FALSE ");
        node.put(GraphicsSettingsPreferences.BACKGROUND_EVENTS_ENABLED_KEY, "false");
        GraphicsSettings loaded = new GraphicsSettingsPreferences(node).load();
        Assertions.assertFalse(loaded.interactiveObjectsEnabled());
        Assertions.assertFalse(loaded.backgroundEventsEnabled());
    }

    @Test
    void savesAndLoadsOracleAnimationsAndMagicButtonFloatIndependently() {
        GraphicsSettingsPreferences preferences = new GraphicsSettingsPreferences(node);
        GraphicsSettings withoutOracleAnimations = GraphicsSettings.defaults().withOracleAnimationsEnabled(false);
        preferences.save(withoutOracleAnimations);
        Assertions.assertEquals(withoutOracleAnimations, preferences.load());

        GraphicsSettings withoutMagicButtonFloat = GraphicsSettings.defaults().withMagicButtonFloatEnabled(false);
        preferences.save(withoutMagicButtonFloat);
        Assertions.assertEquals(withoutMagicButtonFloat, preferences.load());

        GraphicsSettings bothDisabled =
                GraphicsSettings.defaults().withOracleAnimationsEnabled(false).withMagicButtonFloatEnabled(false);
        preferences.save(bothDisabled);
        GraphicsSettings loaded = preferences.load();
        Assertions.assertFalse(loaded.oracleAnimationsEnabled());
        Assertions.assertFalse(loaded.magicButtonFloatEnabled());
        Assertions.assertTrue(loaded.particlesEnabled());
        Assertions.assertTrue(loaded.cardAnimationsEnabled());
        Assertions.assertTrue(loaded.smoothScrollEnabled());
    }

    @Test
    void savesAndLoadsDetailedOracleVariantAndDefaultsToFast() {
        GraphicsSettingsPreferences preferences = new GraphicsSettingsPreferences(node);
        Assertions.assertEquals(OracleVariant.FAST, preferences.load().oracleVariant());

        GraphicsSettings detailed = GraphicsSettings.defaults().withOracleVariant(OracleVariant.DETAILED);
        preferences.save(detailed);
        Assertions.assertEquals(detailed, preferences.load());
        Assertions.assertEquals(OracleVariant.DETAILED, new GraphicsSettingsPreferences(node).load().oracleVariant());

        GraphicsSettings detailedWithoutOracleAnimations =
                detailed.withOracleAnimationsEnabled(false).withParticlesEnabled(false);
        preferences.save(detailedWithoutOracleAnimations);
        GraphicsSettings loaded = preferences.load();
        Assertions.assertEquals(detailedWithoutOracleAnimations, loaded);
        Assertions.assertEquals(OracleVariant.DETAILED, loaded.oracleVariant());
    }

    @Test
    void fallsBackToFastForMissingOrCorruptedOracleVariant() {
        GraphicsSettingsPreferences preferences = new GraphicsSettingsPreferences(node);

        for (String corruptedValue : new String[] {"", "   ", "maybe", "1", "detailed-ish", "null"}) {
            node.put(GraphicsSettingsPreferences.ORACLE_VARIANT_KEY, corruptedValue);
            Assertions.assertEquals(
                    OracleVariant.FAST,
                    preferences.load().oracleVariant(),
                    "вариант Оракула: '" + corruptedValue + "'"
            );
        }

        node.put(GraphicsSettingsPreferences.ORACLE_VARIANT_KEY, " detailed ");
        Assertions.assertEquals(OracleVariant.DETAILED, preferences.load().oracleVariant());

        node.put(GraphicsSettingsPreferences.ORACLE_VARIANT_KEY, "FasT");
        Assertions.assertEquals(OracleVariant.FAST, preferences.load().oracleVariant());
    }

    @Test
    void savesAndLoadsEveryWindowModeAndDefaultsToMaximized() {
        GraphicsSettingsPreferences preferences = new GraphicsSettingsPreferences(node);
        Assertions.assertEquals(WindowMode.MAXIMIZED, preferences.load().windowMode());

        for (WindowMode mode : WindowMode.values()) {
            GraphicsSettings selected = GraphicsSettings.defaults().withWindowMode(mode);
            preferences.save(selected);
            Assertions.assertEquals(selected, preferences.load(), "режим окна: " + mode);
            Assertions.assertEquals(
                    mode,
                    new GraphicsSettingsPreferences(node).load().windowMode(),
                    "режим окна: " + mode
            );
            Assertions.assertEquals(
                    mode.storageValue(),
                    node.get(GraphicsSettingsPreferences.WINDOW_MODE_KEY, null),
                    "сохранённый код режима: " + mode
            );
        }
    }

    @Test
    void fallsBackToMaximizedForMissingOrCorruptedWindowMode() {
        GraphicsSettingsPreferences preferences = new GraphicsSettingsPreferences(node);

        for (String corruptedValue : new String[] {"", "   ", "maybe", "1", "window-800x600", "null"}) {
            node.put(GraphicsSettingsPreferences.WINDOW_MODE_KEY, corruptedValue);
            Assertions.assertEquals(
                    WindowMode.MAXIMIZED,
                    preferences.load().windowMode(),
                    "режим окна: '" + corruptedValue + "'"
            );
        }

        node.put(GraphicsSettingsPreferences.WINDOW_MODE_KEY, " window-1600x900 ");
        Assertions.assertEquals(WindowMode.WINDOW_1600x900, preferences.load().windowMode());

        node.put(GraphicsSettingsPreferences.WINDOW_MODE_KEY, "FULLSCREEN");
        Assertions.assertEquals(WindowMode.FULLSCREEN, preferences.load().windowMode());
    }

    @Test
    void keepsWindowModeIndependentFromOtherGraphicsSettings() {
        GraphicsSettingsPreferences preferences = new GraphicsSettingsPreferences(node);
        GraphicsSettings selected =
                GraphicsSettings.defaults().withParticlesEnabled(false).withWindowMode(WindowMode.WINDOW_1280x720);

        preferences.save(selected);
        GraphicsSettings loaded = preferences.load();

        Assertions.assertEquals(WindowMode.WINDOW_1280x720, loaded.windowMode());
        Assertions.assertFalse(loaded.particlesEnabled());
        Assertions.assertTrue(loaded.cardAnimationsEnabled());
        Assertions.assertEquals(OracleVariant.FAST, loaded.oracleVariant());
    }

    @Test
    void readsLegacyStoreWithoutNewKeysUsingDefaults() {
        node.put(GraphicsSettingsPreferences.PARTICLES_ENABLED_KEY, "false");
        node.put(GraphicsSettingsPreferences.MAGIC_BUTTONS_VISIBLE_KEY, "false");
        node.put(GraphicsSettingsPreferences.MAGIC_BUTTONS_SIZE_KEY, "80");

        GraphicsSettings loaded = new GraphicsSettingsPreferences(node).load();

        Assertions.assertFalse(loaded.particlesEnabled());
        Assertions.assertFalse(loaded.magicButtonsVisible());
        Assertions.assertEquals(80, loaded.magicButtonsSizePercent());
        Assertions.assertTrue(loaded.cardAnimationsEnabled());
        Assertions.assertTrue(loaded.smoothScrollEnabled());
        Assertions.assertTrue(loaded.oracleAnimationsEnabled());
        Assertions.assertTrue(loaded.magicButtonFloatEnabled());
        Assertions.assertEquals(OracleVariant.FAST, loaded.oracleVariant());
        Assertions.assertEquals(WindowMode.MAXIMIZED, loaded.windowMode());
    }

    @Test
    void acceptsTrimmedAndCaseInsensitiveStoredBooleans() {
        node.put(GraphicsSettingsPreferences.PARTICLES_ENABLED_KEY, "  FALSE ");
        Assertions.assertFalse(new GraphicsSettingsPreferences(node).load().particlesEnabled());

        node.put(GraphicsSettingsPreferences.PARTICLES_ENABLED_KEY, "TrUe");
        Assertions.assertTrue(new GraphicsSettingsPreferences(node).load().particlesEnabled());

        node.put(GraphicsSettingsPreferences.CARD_ANIMATIONS_ENABLED_KEY, " False ");
        node.put(GraphicsSettingsPreferences.SMOOTH_SCROLL_ENABLED_KEY, "FALSE");
        node.put(GraphicsSettingsPreferences.ORACLE_ANIMATIONS_ENABLED_KEY, "false");
        node.put(GraphicsSettingsPreferences.MAGIC_BUTTON_FLOAT_ENABLED_KEY, " FALSE ");
        GraphicsSettings animations = new GraphicsSettingsPreferences(node).load();
        Assertions.assertFalse(animations.cardAnimationsEnabled());
        Assertions.assertFalse(animations.smoothScrollEnabled());
        Assertions.assertFalse(animations.oracleAnimationsEnabled());
        Assertions.assertFalse(animations.magicButtonFloatEnabled());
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

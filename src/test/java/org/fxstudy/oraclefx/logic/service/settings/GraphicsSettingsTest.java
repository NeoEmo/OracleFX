package org.fxstudy.oraclefx.logic.service.settings;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class GraphicsSettingsTest {
    @Test
    void defaultsEnableParticlesAndMagicButtonsAtNormalSize() {
        GraphicsSettings defaults = GraphicsSettings.defaults();

        Assertions.assertTrue(GraphicsSettings.DEFAULT_PARTICLES_ENABLED);
        Assertions.assertTrue(defaults.particlesEnabled());
        Assertions.assertTrue(GraphicsSettings.DEFAULT_MAGIC_BUTTONS_VISIBLE);
        Assertions.assertTrue(defaults.magicButtonsVisible());
        Assertions.assertEquals(GraphicsSettings.DEFAULT_MAGIC_BUTTONS_SIZE_PERCENT, defaults.magicButtonsSizePercent());
        Assertions.assertEquals(1.0, defaults.magicButtonsScale(), 1.0e-9);
        Assertions.assertTrue(GraphicsSettings.DEFAULT_CARD_ANIMATIONS_ENABLED);
        Assertions.assertTrue(defaults.cardAnimationsEnabled());
        Assertions.assertTrue(GraphicsSettings.DEFAULT_SMOOTH_SCROLL_ENABLED);
        Assertions.assertTrue(defaults.smoothScrollEnabled());
        Assertions.assertTrue(GraphicsSettings.DEFAULT_ORACLE_ANIMATIONS_ENABLED);
        Assertions.assertTrue(defaults.oracleAnimationsEnabled());
        Assertions.assertTrue(GraphicsSettings.DEFAULT_MAGIC_BUTTON_FLOAT_ENABLED);
        Assertions.assertTrue(defaults.magicButtonFloatEnabled());
        Assertions.assertEquals(OracleVariant.FAST, GraphicsSettings.DEFAULT_ORACLE_VARIANT);
        Assertions.assertEquals(OracleVariant.FAST, defaults.oracleVariant());
        Assertions.assertEquals(WindowMode.MAXIMIZED, GraphicsSettings.DEFAULT_WINDOW_MODE);
        Assertions.assertEquals(WindowMode.MAXIMIZED, defaults.windowMode());
        Assertions.assertTrue(GraphicsSettings.DEFAULT_INTERACTIVE_OBJECTS_ENABLED);
        Assertions.assertTrue(defaults.interactiveObjectsEnabled());
        Assertions.assertTrue(GraphicsSettings.DEFAULT_BACKGROUND_EVENTS_ENABLED);
        Assertions.assertTrue(defaults.backgroundEventsEnabled());
    }

    @Test
    void interactiveObjectsAndBackgroundEventsAreIndependentFlags() {
        GraphicsSettings original = GraphicsSettings.defaults();

        GraphicsSettings withoutObjects = original.withInteractiveObjectsEnabled(false);
        GraphicsSettings withoutBackground = original.withBackgroundEventsEnabled(false);
        GraphicsSettings none = withoutObjects.withBackgroundEventsEnabled(false);

        Assertions.assertFalse(withoutObjects.interactiveObjectsEnabled());
        Assertions.assertTrue(withoutObjects.backgroundEventsEnabled());
        Assertions.assertTrue(withoutBackground.interactiveObjectsEnabled());
        Assertions.assertFalse(withoutBackground.backgroundEventsEnabled());
        Assertions.assertFalse(none.interactiveObjectsEnabled());
        Assertions.assertFalse(none.backgroundEventsEnabled());
        Assertions.assertTrue(original.interactiveObjectsEnabled());
        Assertions.assertTrue(original.backgroundEventsEnabled());
        Assertions.assertTrue(withoutObjects.particlesEnabled());
        Assertions.assertTrue(withoutObjects.oracleAnimationsEnabled());
        Assertions.assertTrue(withoutBackground.particlesEnabled());
        Assertions.assertTrue(withoutBackground.oracleAnimationsEnabled());
    }

    @Test
    void keepsInteractionFlagsWhenOtherSettingsChange() {
        GraphicsSettings custom =
                GraphicsSettings.defaults().withInteractiveObjectsEnabled(false).withBackgroundEventsEnabled(false);

        GraphicsSettings particlesRestored = custom.withParticlesEnabled(true);
        GraphicsSettings oracleRestored = custom.withOracleAnimationsEnabled(true);
        GraphicsSettings variantChanged = custom.withOracleVariant(OracleVariant.DETAILED);
        GraphicsSettings windowChanged = custom.withWindowMode(WindowMode.FULLSCREEN);

        for (GraphicsSettings updated :
                new GraphicsSettings[] {particlesRestored, oracleRestored, variantChanged, windowChanged}) {
            Assertions.assertFalse(updated.interactiveObjectsEnabled());
            Assertions.assertFalse(updated.backgroundEventsEnabled());
        }
    }

    @Test
    void legacyConstructorsEnableNewAnimationFlagsByDefault() {
        GraphicsSettings particlesOnly = new GraphicsSettings(false);
        GraphicsSettings legacy = new GraphicsSettings(false, false, 80);
        GraphicsSettings legacyFiveArgs = new GraphicsSettings(false, false, 80, false, false);

        Assertions.assertFalse(particlesOnly.particlesEnabled());
        Assertions.assertTrue(particlesOnly.cardAnimationsEnabled());
        Assertions.assertTrue(particlesOnly.smoothScrollEnabled());
        Assertions.assertTrue(particlesOnly.oracleAnimationsEnabled());
        Assertions.assertTrue(particlesOnly.magicButtonFloatEnabled());
        Assertions.assertEquals(OracleVariant.FAST, particlesOnly.oracleVariant());
        Assertions.assertFalse(legacy.particlesEnabled());
        Assertions.assertFalse(legacy.magicButtonsVisible());
        Assertions.assertEquals(80, legacy.magicButtonsSizePercent());
        Assertions.assertTrue(legacy.cardAnimationsEnabled());
        Assertions.assertTrue(legacy.smoothScrollEnabled());
        Assertions.assertTrue(legacy.oracleAnimationsEnabled());
        Assertions.assertTrue(legacy.magicButtonFloatEnabled());
        Assertions.assertFalse(legacyFiveArgs.cardAnimationsEnabled());
        Assertions.assertFalse(legacyFiveArgs.smoothScrollEnabled());
        Assertions.assertTrue(legacyFiveArgs.oracleAnimationsEnabled());
        Assertions.assertTrue(legacyFiveArgs.magicButtonFloatEnabled());
        Assertions.assertEquals(OracleVariant.FAST, legacy.oracleVariant());
        Assertions.assertEquals(OracleVariant.FAST, legacyFiveArgs.oracleVariant());
        Assertions.assertEquals(WindowMode.MAXIMIZED, particlesOnly.windowMode());
        Assertions.assertEquals(WindowMode.MAXIMIZED, legacy.windowMode());
        Assertions.assertEquals(WindowMode.MAXIMIZED, legacyFiveArgs.windowMode());
        Assertions.assertTrue(particlesOnly.interactiveObjectsEnabled());
        Assertions.assertTrue(particlesOnly.backgroundEventsEnabled());
        Assertions.assertTrue(legacy.interactiveObjectsEnabled());
        Assertions.assertTrue(legacy.backgroundEventsEnabled());
        Assertions.assertTrue(legacyFiveArgs.interactiveObjectsEnabled());
        Assertions.assertTrue(legacyFiveArgs.backgroundEventsEnabled());
    }

    @Test
    void createsImmutableCopyWithUpdatedParticlesFlag() {
        GraphicsSettings original = GraphicsSettings.defaults();

        GraphicsSettings disabled = original.withParticlesEnabled(false);
        GraphicsSettings enabledAgain = disabled.withParticlesEnabled(true);

        Assertions.assertFalse(disabled.particlesEnabled());
        Assertions.assertTrue(enabledAgain.particlesEnabled());
        Assertions.assertTrue(original.particlesEnabled());
        Assertions.assertNotSame(original, disabled);
    }

    @Test
    void keepsMagicButtonSettingsWhenParticlesToggleChanges() {
        GraphicsSettings custom =
                GraphicsSettings.defaults().withMagicButtonsVisible(false).withMagicButtonsSizePercent(140);

        GraphicsSettings updated = custom.withParticlesEnabled(false);

        Assertions.assertFalse(updated.particlesEnabled());
        Assertions.assertFalse(updated.magicButtonsVisible());
        Assertions.assertEquals(140, updated.magicButtonsSizePercent());
        Assertions.assertTrue(custom.particlesEnabled());
    }

    @Test
    void createsImmutableCopiesForMagicButtonVisibilityAndSize() {
        GraphicsSettings original = GraphicsSettings.defaults();

        GraphicsSettings hidden = original.withMagicButtonsVisible(false);
        GraphicsSettings enlarged = original.withMagicButtonsSizePercent(125);

        Assertions.assertFalse(hidden.magicButtonsVisible());
        Assertions.assertTrue(original.magicButtonsVisible());
        Assertions.assertEquals(125, enlarged.magicButtonsSizePercent());
        Assertions.assertEquals(1.25, enlarged.magicButtonsScale(), 1.0e-9);
        Assertions.assertEquals(100, original.magicButtonsSizePercent());
    }

    @Test
    void createsImmutableCopiesForCardAnimationsAndSmoothScroll() {
        GraphicsSettings original = GraphicsSettings.defaults();

        GraphicsSettings withoutCardAnimations = original.withCardAnimationsEnabled(false);
        GraphicsSettings withoutSmoothScroll = original.withSmoothScrollEnabled(false);
        GraphicsSettings none = withoutCardAnimations.withSmoothScrollEnabled(false);

        Assertions.assertFalse(withoutCardAnimations.cardAnimationsEnabled());
        Assertions.assertTrue(withoutCardAnimations.smoothScrollEnabled());
        Assertions.assertTrue(withoutSmoothScroll.cardAnimationsEnabled());
        Assertions.assertFalse(withoutSmoothScroll.smoothScrollEnabled());
        Assertions.assertFalse(none.cardAnimationsEnabled());
        Assertions.assertFalse(none.smoothScrollEnabled());
        Assertions.assertTrue(original.cardAnimationsEnabled());
        Assertions.assertTrue(original.smoothScrollEnabled());
    }

    @Test
    void createsImmutableCopiesForOracleAnimationsAndMagicButtonFloat() {
        GraphicsSettings original = GraphicsSettings.defaults();

        GraphicsSettings withoutOracleAnimations = original.withOracleAnimationsEnabled(false);
        GraphicsSettings withoutMagicButtonFloat = original.withMagicButtonFloatEnabled(false);
        GraphicsSettings none = withoutOracleAnimations.withMagicButtonFloatEnabled(false);

        Assertions.assertFalse(withoutOracleAnimations.oracleAnimationsEnabled());
        Assertions.assertTrue(withoutOracleAnimations.magicButtonFloatEnabled());
        Assertions.assertTrue(withoutMagicButtonFloat.oracleAnimationsEnabled());
        Assertions.assertFalse(withoutMagicButtonFloat.magicButtonFloatEnabled());
        Assertions.assertFalse(none.oracleAnimationsEnabled());
        Assertions.assertFalse(none.magicButtonFloatEnabled());
        Assertions.assertTrue(original.oracleAnimationsEnabled());
        Assertions.assertTrue(original.magicButtonFloatEnabled());
        Assertions.assertTrue(withoutOracleAnimations.cardAnimationsEnabled());
        Assertions.assertTrue(withoutOracleAnimations.smoothScrollEnabled());
        Assertions.assertTrue(withoutMagicButtonFloat.cardAnimationsEnabled());
        Assertions.assertTrue(withoutMagicButtonFloat.smoothScrollEnabled());
    }

    @Test
    void keepsAllOtherFlagsWhenOneSettingChanges() {
        GraphicsSettings custom = GraphicsSettings
            .defaults()
            .withParticlesEnabled(false)
            .withMagicButtonsVisible(false)
            .withMagicButtonsSizePercent(75)
            .withCardAnimationsEnabled(false)
            .withSmoothScrollEnabled(false)
            .withOracleAnimationsEnabled(false)
            .withMagicButtonFloatEnabled(false);

        GraphicsSettings particlesRestored = custom.withParticlesEnabled(true);
        GraphicsSettings oracleRestored = custom.withOracleAnimationsEnabled(true);

        Assertions.assertTrue(particlesRestored.particlesEnabled());
        Assertions.assertFalse(particlesRestored.magicButtonsVisible());
        Assertions.assertEquals(75, particlesRestored.magicButtonsSizePercent());
        Assertions.assertFalse(particlesRestored.cardAnimationsEnabled());
        Assertions.assertFalse(particlesRestored.smoothScrollEnabled());
        Assertions.assertFalse(particlesRestored.oracleAnimationsEnabled());
        Assertions.assertFalse(particlesRestored.magicButtonFloatEnabled());
        Assertions.assertFalse(custom.particlesEnabled());
        Assertions.assertTrue(oracleRestored.oracleAnimationsEnabled());
        Assertions.assertFalse(oracleRestored.magicButtonFloatEnabled());
        Assertions.assertFalse(oracleRestored.particlesEnabled());
        Assertions.assertFalse(oracleRestored.magicButtonsVisible());
        Assertions.assertEquals(75, oracleRestored.magicButtonsSizePercent());
        Assertions.assertFalse(oracleRestored.cardAnimationsEnabled());
        Assertions.assertFalse(oracleRestored.smoothScrollEnabled());
    }

    @Test
    void createsImmutableCopyForOracleVariantAndPreservesItAcrossOtherToggles() {
        GraphicsSettings original = GraphicsSettings.defaults();

        GraphicsSettings detailed = original.withOracleVariant(OracleVariant.DETAILED);
        GraphicsSettings detailedWithoutAnimations = detailed.withOracleAnimationsEnabled(false);
        GraphicsSettings fastAgain = detailed.withOracleVariant(OracleVariant.FAST);

        Assertions.assertEquals(OracleVariant.DETAILED, detailed.oracleVariant());
        Assertions.assertEquals(OracleVariant.FAST, original.oracleVariant());
        Assertions.assertNotSame(original, detailed);
        Assertions.assertEquals(OracleVariant.DETAILED, detailedWithoutAnimations.oracleVariant());
        Assertions.assertFalse(detailedWithoutAnimations.oracleAnimationsEnabled());
        Assertions.assertTrue(detailedWithoutAnimations.particlesEnabled());
        Assertions.assertEquals(OracleVariant.DETAILED, detailed.withParticlesEnabled(false).oracleVariant());
        Assertions.assertEquals(OracleVariant.DETAILED, detailed.withMagicButtonsVisible(false).oracleVariant());
        Assertions.assertEquals(OracleVariant.DETAILED, detailed.withMagicButtonsSizePercent(75).oracleVariant());
        Assertions.assertEquals(OracleVariant.DETAILED, detailed.withCardAnimationsEnabled(false).oracleVariant());
        Assertions.assertEquals(OracleVariant.DETAILED, detailed.withSmoothScrollEnabled(false).oracleVariant());
        Assertions.assertEquals(OracleVariant.DETAILED, detailed.withMagicButtonFloatEnabled(false).oracleVariant());
        Assertions.assertEquals(OracleVariant.FAST, fastAgain.oracleVariant());
        Assertions.assertThrows(NullPointerException.class, () -> original.withOracleVariant(null));
    }

    @Test
    void parsesOracleVariantFromStoredValueWithFastFallback() {
        Assertions.assertEquals(OracleVariant.FAST, OracleVariant.parse("FAST"));
        Assertions.assertEquals(OracleVariant.DETAILED, OracleVariant.parse("DETAILED"));
        Assertions.assertEquals(OracleVariant.DETAILED, OracleVariant.parse("  detailed "));
        Assertions.assertEquals(OracleVariant.FAST, OracleVariant.parse("fast"));
        Assertions.assertEquals(OracleVariant.FAST, OracleVariant.parse(null));
        for (String corrupted : new String[] {"", "   ", "maybe", "1", "detailed-ish"}) {
            Assertions.assertEquals(OracleVariant.FAST, OracleVariant.parse(corrupted), "значение: '"
                    + corrupted
                    + "'");
        }
    }

    @Test
    void createsImmutableCopyForWindowModeAndPreservesItAcrossOtherToggles() {
        GraphicsSettings original = GraphicsSettings.defaults();

        GraphicsSettings preset = original.withWindowMode(WindowMode.WINDOW_1600x900);
        GraphicsSettings fullscreen = preset.withWindowMode(WindowMode.FULLSCREEN);
        GraphicsSettings maximizedAgain = fullscreen.withWindowMode(WindowMode.MAXIMIZED);

        Assertions.assertEquals(WindowMode.WINDOW_1600x900, preset.windowMode());
        Assertions.assertEquals(WindowMode.FULLSCREEN, fullscreen.windowMode());
        Assertions.assertEquals(WindowMode.MAXIMIZED, maximizedAgain.windowMode());
        Assertions.assertEquals(WindowMode.MAXIMIZED, original.windowMode());
        Assertions.assertNotSame(original, preset);
        Assertions.assertEquals(WindowMode.WINDOW_1600x900, preset.withParticlesEnabled(false).windowMode());
        Assertions.assertEquals(WindowMode.WINDOW_1600x900, preset.withMagicButtonsVisible(false).windowMode());
        Assertions.assertEquals(WindowMode.WINDOW_1600x900, preset.withMagicButtonsSizePercent(75).windowMode());
        Assertions.assertEquals(WindowMode.WINDOW_1600x900, preset.withCardAnimationsEnabled(false).windowMode());
        Assertions.assertEquals(WindowMode.WINDOW_1600x900, preset.withSmoothScrollEnabled(false).windowMode());
        Assertions.assertEquals(WindowMode.WINDOW_1600x900, preset.withOracleAnimationsEnabled(false).windowMode());
        Assertions.assertEquals(WindowMode.WINDOW_1600x900, preset.withMagicButtonFloatEnabled(false).windowMode());
        Assertions.assertEquals(
                WindowMode.WINDOW_1600x900,
                preset.withOracleVariant(OracleVariant.DETAILED).windowMode()
        );
        Assertions.assertEquals(
                OracleVariant.DETAILED,
                preset.withOracleVariant(OracleVariant.DETAILED).withWindowMode(WindowMode.FULLSCREEN).oracleVariant()
        );
        Assertions.assertThrows(NullPointerException.class, () -> original.withWindowMode(null));
    }

    @Test
    void acceptsBoundaryAndRejectsOutOfRangeMagicButtonSizes() {
        Assertions.assertDoesNotThrow(() -> new GraphicsSettings(
                true,
                true,
                GraphicsSettings.MIN_MAGIC_BUTTONS_SIZE_PERCENT
        ));
        Assertions.assertDoesNotThrow(() -> new GraphicsSettings(
                true,
                true,
                GraphicsSettings.MAX_MAGIC_BUTTONS_SIZE_PERCENT
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new GraphicsSettings(
                true,
                true,
                GraphicsSettings.MIN_MAGIC_BUTTONS_SIZE_PERCENT - 1
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new GraphicsSettings(
                true,
                true,
                GraphicsSettings.MAX_MAGIC_BUTTONS_SIZE_PERCENT + 1
        ));
    }
}

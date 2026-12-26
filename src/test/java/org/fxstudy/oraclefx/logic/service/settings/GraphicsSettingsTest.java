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
    }

    @Test
    void legacyConstructorsEnableNewAnimationFlagsByDefault() {
        GraphicsSettings particlesOnly = new GraphicsSettings(false);
        GraphicsSettings legacy = new GraphicsSettings(false, false, 80);

        Assertions.assertFalse(particlesOnly.particlesEnabled());
        Assertions.assertTrue(particlesOnly.cardAnimationsEnabled());
        Assertions.assertTrue(particlesOnly.smoothScrollEnabled());
        Assertions.assertFalse(legacy.particlesEnabled());
        Assertions.assertFalse(legacy.magicButtonsVisible());
        Assertions.assertEquals(80, legacy.magicButtonsSizePercent());
        Assertions.assertTrue(legacy.cardAnimationsEnabled());
        Assertions.assertTrue(legacy.smoothScrollEnabled());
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
    void keepsAllOtherFlagsWhenOneSettingChanges() {
        GraphicsSettings custom = GraphicsSettings
            .defaults()
            .withParticlesEnabled(false)
            .withMagicButtonsVisible(false)
            .withMagicButtonsSizePercent(75)
            .withCardAnimationsEnabled(false)
            .withSmoothScrollEnabled(false);

        GraphicsSettings particlesRestored = custom.withParticlesEnabled(true);

        Assertions.assertTrue(particlesRestored.particlesEnabled());
        Assertions.assertFalse(particlesRestored.magicButtonsVisible());
        Assertions.assertEquals(75, particlesRestored.magicButtonsSizePercent());
        Assertions.assertFalse(particlesRestored.cardAnimationsEnabled());
        Assertions.assertFalse(particlesRestored.smoothScrollEnabled());
        Assertions.assertFalse(custom.particlesEnabled());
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

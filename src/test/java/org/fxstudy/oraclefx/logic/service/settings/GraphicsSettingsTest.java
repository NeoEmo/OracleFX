package org.fxstudy.oraclefx.logic.service.settings;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class GraphicsSettingsTest {
    @Test
    void defaultsEnableParticles() {
        GraphicsSettings defaults = GraphicsSettings.defaults();

        Assertions.assertTrue(GraphicsSettings.DEFAULT_PARTICLES_ENABLED);
        Assertions.assertTrue(defaults.particlesEnabled());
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
}

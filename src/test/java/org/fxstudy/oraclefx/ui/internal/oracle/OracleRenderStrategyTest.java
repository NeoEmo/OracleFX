package org.fxstudy.oraclefx.ui.internal.oracle;

import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OracleRenderStrategyTest {
    @Test
    void selectsStrategyByOracleVariant() {
        OracleRenderStrategy fast = OracleRenderStrategy.forVariant(OracleVariant.FAST);
        OracleRenderStrategy detailed = OracleRenderStrategy.forVariant(OracleVariant.DETAILED);

        Assertions.assertEquals(OracleVariant.FAST, fast.variant());
        Assertions.assertEquals(OracleVariant.DETAILED, detailed.variant());
        Assertions.assertNotSame(fast, detailed);
        Assertions.assertSame(fast, OracleRenderStrategy.forVariant(OracleVariant.FAST));
        Assertions.assertSame(detailed, OracleRenderStrategy.forVariant(OracleVariant.DETAILED));
    }

    @Test
    void detailedStrategyCachesParticleDependentBackdropButFastDoesNot() {
        Assertions.assertFalse(OracleRenderStrategy.forVariant(OracleVariant.FAST).staticBackdropDependsOnParticles());
        Assertions.assertTrue(OracleRenderStrategy
            .forVariant(OracleVariant.DETAILED)
            .staticBackdropDependsOnParticles()
        );
    }

    @Test
    void rejectsNullVariant() {
        Assertions.assertThrows(NullPointerException.class, () -> OracleRenderStrategy.forVariant(null));
    }

    @Test
    void invalidatesStaticLayerCacheOnSizeVariantAndParticleChanges() {
        OracleStaticLayerState state = new OracleStaticLayerState();
        Assertions.assertTrue(state.isDirty(OracleVariant.FAST, 760, 900, false));

        state.markRendered(OracleVariant.FAST, 760, 900, false);
        Assertions.assertFalse(state.isDirty(OracleVariant.FAST, 760, 900, false));
        Assertions.assertTrue(state.isDirty(OracleVariant.DETAILED, 760, 900, false));
        Assertions.assertTrue(state.isDirty(OracleVariant.FAST, 800, 900, false));
        Assertions.assertTrue(state.isDirty(OracleVariant.FAST, 760, 940, false));
        Assertions.assertTrue(state.isDirty(OracleVariant.FAST, 760, 900, true));

        state.markRendered(OracleVariant.DETAILED, 800, 940, true);
        Assertions.assertFalse(state.isDirty(OracleVariant.DETAILED, 800, 940, true));
        Assertions.assertTrue(state.isDirty(OracleVariant.DETAILED, 800, 940, false));

        state.invalidate();
        Assertions.assertTrue(state.isDirty(OracleVariant.DETAILED, 800, 940, true));
    }
}

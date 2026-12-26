package org.fxstudy.oraclefx.ui.internal.oracle;

import java.util.Objects;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;

/**
 * Отслеживает актуальность кешированного статичного слоя сцены Оракула:
 * слой пересоздаётся при изменении размера, варианта рендера или влияющих на
 * него настроек частиц.
 */
public final class OracleStaticLayerState {
    private Key renderedKey;

    public boolean isDirty(OracleVariant variant, double width, double height, boolean particlesInStaticLayer) {
        Objects.requireNonNull(variant, "variant");
        return renderedKey == null || !renderedKey.matches(variant, width, height, particlesInStaticLayer);
    }

    public void markRendered(OracleVariant variant, double width, double height, boolean particlesInStaticLayer) {
        Objects.requireNonNull(variant, "variant");
        renderedKey = Key.of(variant, width, height, particlesInStaticLayer);
    }

    public void invalidate() {
        renderedKey = null;
    }

    private record Key(OracleVariant variant, long width, long height, boolean particlesInStaticLayer) {
        static Key of(OracleVariant variant, double width, double height, boolean particlesInStaticLayer) {
            return new Key(variant, Math.round(width), Math.round(height), particlesInStaticLayer);
        }

        boolean matches(
                OracleVariant candidateVariant,
                double candidateWidth,
                double candidateHeight,
                boolean candidateParticles
        ) {
            return variant == candidateVariant
                    && width == Math.round(candidateWidth)
                    && height == Math.round(candidateHeight)
                    && particlesInStaticLayer == candidateParticles;
        }
    }
}

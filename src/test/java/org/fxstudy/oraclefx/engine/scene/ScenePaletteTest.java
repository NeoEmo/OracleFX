package org.fxstudy.oraclefx.engine.scene;

import javafx.scene.paint.Color;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ScenePaletteTest {
    @Test
    void exposesBrandColorsWithCurrentValues() {
        Assertions.assertEquals(Color.web("#e6c36a"), ScenePalette.GOLD);
        Assertions.assertEquals(Color.web("#59e0d2"), ScenePalette.TEAL);
        Assertions.assertEquals(Color.web("#fff3c4"), ScenePalette.PALE_CREAM);
        Assertions.assertEquals(Color.web("#ffe6a6"), ScenePalette.SOFT_GOLD);
        Assertions.assertEquals(Color.web("#9b7bff"), ScenePalette.VIOLET);
        Assertions.assertEquals(Color.web("#f6dfa0"), ScenePalette.TEXT_GOLD);
    }

    @Test
    void withAlphaClampsOpacityAndPreservesRgb() {
        Color transparent = ScenePalette.withAlpha(ScenePalette.GOLD, -0.5);
        Color opaque = ScenePalette.withAlpha(ScenePalette.TEAL, 1.5);
        Color translucent = ScenePalette.withAlpha(ScenePalette.VIOLET, 0.42);

        Assertions.assertEquals(0.0, transparent.getOpacity(), 1.0e-9);
        Assertions.assertEquals(1.0, opaque.getOpacity(), 1.0e-9);
        Assertions.assertEquals(0.42, translucent.getOpacity(), 1.0e-6);
        Assertions.assertEquals(ScenePalette.VIOLET.getRed(), translucent.getRed());
        Assertions.assertEquals(ScenePalette.VIOLET.getGreen(), translucent.getGreen());
        Assertions.assertEquals(ScenePalette.VIOLET.getBlue(), translucent.getBlue());
        Assertions.assertThrows(NullPointerException.class, () -> ScenePalette.withAlpha(null, 0.5));
    }

    @Test
    void goldColorAndRgbaClampAlpha() {
        Assertions.assertEquals(ScenePalette.withAlpha(ScenePalette.GOLD, 0.3), ScenePalette.goldColor(0.3));
        Assertions.assertEquals(0.0, ScenePalette.goldColor(-1.0).getOpacity(), 1.0e-9);
        Assertions.assertEquals(1.0, ScenePalette.goldColor(2.0).getOpacity(), 1.0e-9);
        Assertions.assertEquals(Color.rgb(10, 20, 30, 0.4), ScenePalette.rgba(10, 20, 30, 0.4));
        Assertions.assertEquals(0.0, ScenePalette.rgba(10, 20, 30, -1.0).getOpacity(), 1.0e-9);
        Assertions.assertEquals(1.0, ScenePalette.rgba(10, 20, 30, 2.0).getOpacity(), 1.0e-9);
    }

    @Test
    void mixesColorsWithClampedAmountAndAlpha() {
        Color mixed = ScenePalette.mix(Color.BLACK, Color.WHITE, 0.25);
        Assertions.assertEquals(0.25, mixed.getRed(), 1.0e-9);
        Assertions.assertEquals(0.25, mixed.getGreen(), 1.0e-9);
        Assertions.assertEquals(0.25, mixed.getBlue(), 1.0e-9);
        Assertions.assertEquals(1.0, mixed.getOpacity(), 1.0e-9);

        Color translucent = new Color(0.0, 0.0, 0.0, 0.2);
        Color opaque = new Color(1.0, 1.0, 1.0, 0.8);
        Color alphaMixed = ScenePalette.mix(translucent, opaque, 0.5);
        Assertions.assertEquals(0.5, alphaMixed.getOpacity(), 1.0e-9);
        Assertions.assertEquals(0.5, alphaMixed.getRed(), 1.0e-9);

        Assertions.assertEquals(Color.BLACK, ScenePalette.mix(Color.BLACK, Color.WHITE, -1.0));
        Assertions.assertEquals(Color.WHITE, ScenePalette.mix(Color.BLACK, Color.WHITE, 2.0));
        Assertions.assertThrows(NullPointerException.class, () -> ScenePalette.mix(null, Color.WHITE, 0.5));
        Assertions.assertThrows(NullPointerException.class, () -> ScenePalette.mix(Color.BLACK, null, 0.5));
    }
}

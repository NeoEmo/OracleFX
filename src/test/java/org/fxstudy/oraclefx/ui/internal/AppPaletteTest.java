package org.fxstudy.oraclefx.ui.internal;

import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.engine.scene.ScenePalette;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class AppPaletteTest {
    @Test
    void exposesBrandColorsWithCurrentValues() {
        Assertions.assertEquals(Color.web("#e6c36a"), AppPalette.GOLD);
        Assertions.assertEquals(Color.web("#59e0d2"), AppPalette.TEAL);
        Assertions.assertEquals(Color.web("#fff3c4"), AppPalette.PALE_CREAM);
        Assertions.assertEquals(Color.web("#ffe6a6"), AppPalette.SOFT_GOLD);
        Assertions.assertEquals(Color.web("#9b7bff"), AppPalette.VIOLET);
        Assertions.assertEquals(Color.web("#f6dfa0"), AppPalette.TEXT_GOLD);
    }

    @Test
    void clampsAlphaToValidRange() {
        Color transparent = AppPalette.withAlpha(AppPalette.GOLD, -0.5);
        Color opaque = AppPalette.withAlpha(AppPalette.TEAL, 1.5);
        Color translucent = AppPalette.withAlpha(AppPalette.VIOLET, 0.42);

        Assertions.assertEquals(0.0, transparent.getOpacity());
        Assertions.assertEquals(1.0, opaque.getOpacity());
        Assertions.assertTrue(Math.abs(0.42 - translucent.getOpacity()) < 1.0e-6, "прозрачность сохранена");
        Assertions.assertEquals(AppPalette.VIOLET.getRed(), translucent.getRed());
        Assertions.assertEquals(AppPalette.VIOLET.getGreen(), translucent.getGreen());
        Assertions.assertEquals(AppPalette.VIOLET.getBlue(), translucent.getBlue());
    }

    @Test
    void cardPaletteComposesAppPaletteBrandColors() {
        Assertions.assertSame(AppPalette.GOLD, CardPalette.GOLD);
        Assertions.assertSame(AppPalette.TEAL, CardPalette.TEAL);
        Assertions.assertSame(AppPalette.SOFT_GOLD, CardPalette.SOFT_GOLD);
        Assertions.assertSame(AppPalette.PALE_CREAM, CardPalette.PALE_CREAM);
        Assertions.assertSame(AppPalette.VIOLET, CardPalette.VIOLET);
    }

    @Test
    void cardPaletteAlphaOperationsDelegateToAppPalette() {
        Assertions.assertEquals(AppPalette.withAlpha(AppPalette.GOLD, 0.42), CardPalette.goldColor(0.42));
        Assertions.assertEquals(
                AppPalette.withAlpha(AppPalette.TEAL, 0.2),
                CardPalette.withAlpha(CardPalette.TEAL, 0.2)
        );
        Assertions.assertEquals(0.0, CardPalette.goldColor(-1.0).getOpacity());
        Assertions.assertEquals(1.0, CardPalette.goldColor(2.0).getOpacity());
    }

    @Test
    void cardPaletteColorConversionsDelegateToScenePalette() {
        Assertions.assertEquals(ScenePalette.rgba(10, 20, 30, 0.4), CardPalette.rgbaColor(10, 20, 30, 0.4));
        Assertions.assertEquals(
                ScenePalette.mix(Color.BLACK, Color.WHITE, 0.25),
                CardPalette.mixColors(Color.BLACK, Color.WHITE, 0.25)
        );
        Assertions.assertEquals(1.0, CardPalette.rgbaColor(10, 20, 30, 2.0).getOpacity());
        Assertions.assertEquals(Color.WHITE, CardPalette.mixColors(Color.BLACK, Color.WHITE, 2.0));
    }
}

package org.fxstudy.oraclefx.logic.service.audio;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ShuffleFadeTest {
    private final ShuffleFade fade = new ShuffleFade();

    @Test
    void staysFullUntilHalfOfAnimation() {
        Assertions.assertEquals(1.0, fade.volumeFactor(-1.0));
        Assertions.assertEquals(1.0, fade.volumeFactor(0.0));
        Assertions.assertEquals(1.0, fade.volumeFactor(0.25));
        Assertions.assertEquals(1.0, fade.volumeFactor(0.5));
    }

    @Test
    void smoothlyFadesToSilenceAtAnimationEnd() {
        Assertions.assertEquals(0.5, fade.volumeFactor(0.75), 1.0e-9);
        Assertions.assertEquals(0.0, fade.volumeFactor(1.0));
        Assertions.assertEquals(0.0, fade.volumeFactor(1.5));
        Assertions.assertEquals(0.84375, fade.volumeFactor(0.625), 1.0e-9);
    }

    @Test
    void neverIncreasesDuringFade() {
        double previousFactor = fade.volumeFactor(0.5);
        for (int stepIndex = 1; stepIndex <= 50; stepIndex++) {
            double progress = 0.5 + stepIndex * 0.01;
            double factor = fade.volumeFactor(progress);
            Assertions.assertTrue(factor <= previousFactor, "Затухание должно быть монотонным");
            previousFactor = factor;
        }
    }
}

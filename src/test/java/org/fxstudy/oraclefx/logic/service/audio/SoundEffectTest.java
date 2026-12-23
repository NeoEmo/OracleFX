package org.fxstudy.oraclefx.logic.service.audio;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SoundEffectTest {
    @Test
    void mapsEveryEffectToExistingUniqueWavResource() {
        Set<String> resourcePaths = new HashSet<>();
        for (SoundEffect effect : SoundEffect.values()) {
            String resourcePath = effect.resourcePath();
            Assertions.assertTrue(resourcePath.endsWith(".wav"), "Эффект должен ссылаться на WAV: " + effect);
            Assertions.assertNotNull(
                    SoundEffectTest.class.getResource(resourcePath),
                    "Нет ресурса для эффекта " + effect + ": " + resourcePath
            );
            Assertions.assertTrue(
                    resourcePaths.add(resourcePath),
                    "Путь ресурса должен быть уникальным: " + resourcePath
            );
        }
        Assertions.assertEquals(SoundEffect.values().length, resourcePaths.size());
    }

    @Test
    void providesTwoDistinctCardFlipVariants() {
        Assertions.assertNotEquals(SoundEffect.CARD_FLIP.resourcePath(), SoundEffect.CARD_FLIP_ALTERNATE.resourcePath());
        Assertions.assertTrue(SoundEffect.CARD_FLIP.resourcePath().contains("card-flip.wav"));
        Assertions.assertTrue(SoundEffect.CARD_FLIP_ALTERNATE.resourcePath().contains("card-flip-2.wav"));
    }
}

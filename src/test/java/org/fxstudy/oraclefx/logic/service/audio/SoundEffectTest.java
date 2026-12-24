package org.fxstudy.oraclefx.logic.service.audio;

import java.util.HashSet;
import java.util.Set;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SoundEffectTest {
    @Test
    void mapsEveryEffectToExistingUniqueWavResource() {
        Set<String> resourcePaths = new HashSet<>();
        for (SoundEffect effect : SoundEffect.values()) {
            String resourcePath = effect.resourcePath();
            Assertions.assertTrue(resourcePath.endsWith(".wav"), "Эффект должен ссылаться на WAV: " + effect);
            Assertions.assertTrue(
                    resourcePath.startsWith(ResourcePaths.SFX_DIRECTORY),
                    "Эффект должен лежать в каталоге SFX: " + resourcePath
            );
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
        Assertions.assertEquals(ResourcePaths.sfx("cardSound/card-flip.wav"), SoundEffect.CARD_FLIP.resourcePath());
        Assertions.assertEquals(
                ResourcePaths.sfx("cardSound/card-flip-2.wav"),
                SoundEffect.CARD_FLIP_ALTERNATE.resourcePath()
        );
    }
}

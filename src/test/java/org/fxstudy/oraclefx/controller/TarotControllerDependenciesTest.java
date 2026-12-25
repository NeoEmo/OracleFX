package org.fxstudy.oraclefx.controller;

import org.fxstudy.oraclefx.logic.service.audio.MusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffects;
import org.fxstudy.oraclefx.logic.service.link.LinkOpener;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TarotControllerDependenciesTest {
    @Test
    void applicationDefaultsProvideDependenciesAndPositiveTypingInterval() {
        TarotControllerDependencies dependencies = TarotControllerDependencies.applicationDefaults();

        Assertions.assertNotNull(dependencies.languagePreferences());
        Assertions.assertNotNull(dependencies.soundPreferences());
        Assertions.assertNotNull(dependencies.tarotService());
        Assertions.assertNotNull(dependencies.oracleTextService());
        Assertions.assertEquals(50L, dependencies.typingFrameMillis());
        Assertions.assertNotNull(dependencies.linkOpener());
        Assertions.assertNotNull(dependencies.linkFallback());
        Assertions.assertNotNull(dependencies.soundEffects());
        Assertions.assertNotNull(dependencies.musicEngine());
    }

    @Test
    void rejectsZeroAndNegativeTypingFrameMillis() {
        TarotControllerDependencies defaults = TarotControllerDependencies.applicationDefaults();

        IllegalArgumentException zeroException =
                Assertions.assertThrows(IllegalArgumentException.class, () -> withTypingFrameMillis(defaults, 0L));
        Assertions.assertTrue(zeroException.getMessage().contains("положительным"));
        Assertions.assertTrue(zeroException.getMessage().contains("0"));

        IllegalArgumentException negativeException =
                Assertions.assertThrows(IllegalArgumentException.class, () -> withTypingFrameMillis(defaults, -5L));
        Assertions.assertTrue(negativeException.getMessage().contains("положительным"));
        Assertions.assertTrue(negativeException.getMessage().contains("-5"));
    }

    @Test
    void withLinkOpenerAndAudioReplaceOnlyRequestedDependencies() {
        TarotControllerDependencies defaults = TarotControllerDependencies.applicationDefaults();
        LinkOpener linkOpener = location -> {};
        TarotControllerDependencies withLink = defaults.withLinkOpener(linkOpener);
        SoundEffects soundEffects = SilentSoundEffects.INSTANCE;
        MusicEngine musicEngine = SilentMusicEngine.INSTANCE;
        TarotControllerDependencies withAudio = withLink.withAudio(soundEffects, musicEngine);

        Assertions.assertSame(linkOpener, withAudio.linkOpener());
        Assertions.assertSame(defaults.languagePreferences(), withAudio.languagePreferences());
        Assertions.assertSame(defaults.soundPreferences(), withAudio.soundPreferences());
        Assertions.assertSame(defaults.tarotService(), withAudio.tarotService());
        Assertions.assertSame(defaults.oracleTextService(), withAudio.oracleTextService());
        Assertions.assertEquals(defaults.typingFrameMillis(), withAudio.typingFrameMillis());
        Assertions.assertSame(defaults.linkFallback(), withAudio.linkFallback());
        Assertions.assertSame(soundEffects, withAudio.soundEffects());
        Assertions.assertSame(musicEngine, withAudio.musicEngine());
    }

    private static TarotControllerDependencies withTypingFrameMillis(
            TarotControllerDependencies source,
            long typingFrameMillis
    ) {
        return new TarotControllerDependencies(
                source.languagePreferences(),
                source.soundPreferences(),
                source.tarotService(),
                source.oracleTextService(),
                typingFrameMillis,
                source.linkOpener(),
                source.linkFallback(),
                source.soundEffects(),
                source.musicEngine()
        );
    }
}

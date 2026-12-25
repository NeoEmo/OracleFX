package org.fxstudy.oraclefx.controller;

import java.util.concurrent.atomic.AtomicInteger;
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
        Assertions.assertNotNull(dependencies.keyBindingsPreferences());
        Assertions.assertNotNull(dependencies.graphicsPreferences());
        Assertions.assertNotNull(dependencies.tarotService());
        Assertions.assertNotNull(dependencies.oracleTextService());
        Assertions.assertEquals(50L, dependencies.typingFrameMillis());
        Assertions.assertNotNull(dependencies.linkOpener());
        Assertions.assertNotNull(dependencies.linkFallback());
        Assertions.assertNotNull(dependencies.soundEffects());
        Assertions.assertNotNull(dependencies.musicEngine());
        Assertions.assertNotNull(dependencies.exitAction());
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
        Assertions.assertSame(defaults.keyBindingsPreferences(), withAudio.keyBindingsPreferences());
        Assertions.assertSame(defaults.graphicsPreferences(), withAudio.graphicsPreferences());
        Assertions.assertSame(defaults.tarotService(), withAudio.tarotService());
        Assertions.assertSame(defaults.oracleTextService(), withAudio.oracleTextService());
        Assertions.assertEquals(defaults.typingFrameMillis(), withAudio.typingFrameMillis());
        Assertions.assertSame(defaults.linkFallback(), withAudio.linkFallback());
        Assertions.assertSame(soundEffects, withAudio.soundEffects());
        Assertions.assertSame(musicEngine, withAudio.musicEngine());
        Assertions.assertSame(defaults.exitAction(), withAudio.exitAction());
    }

    @Test
    void canonicalConstructorKeepsProvidedDependencies() {
        TarotControllerDependencies defaults = TarotControllerDependencies.applicationDefaults();
        AtomicInteger exitRequests = new AtomicInteger();
        Runnable exitAction = exitRequests::incrementAndGet;
        TarotControllerDependencies dependencies = new TarotControllerDependencies(
                defaults.languagePreferences(),
                defaults.soundPreferences(),
                defaults.keyBindingsPreferences(),
                defaults.graphicsPreferences(),
                defaults.tarotService(),
                defaults.oracleTextService(),
                defaults.typingFrameMillis(),
                defaults.linkOpener(),
                defaults.linkFallback(),
                defaults.soundEffects(),
                defaults.musicEngine(),
                exitAction
        );

        Assertions.assertSame(defaults.languagePreferences(), dependencies.languagePreferences());
        Assertions.assertSame(defaults.soundPreferences(), dependencies.soundPreferences());
        Assertions.assertSame(defaults.keyBindingsPreferences(), dependencies.keyBindingsPreferences());
        Assertions.assertSame(defaults.graphicsPreferences(), dependencies.graphicsPreferences());
        Assertions.assertSame(defaults.tarotService(), dependencies.tarotService());
        Assertions.assertSame(defaults.oracleTextService(), dependencies.oracleTextService());
        Assertions.assertEquals(defaults.typingFrameMillis(), dependencies.typingFrameMillis());
        Assertions.assertSame(defaults.linkOpener(), dependencies.linkOpener());
        Assertions.assertSame(defaults.linkFallback(), dependencies.linkFallback());
        Assertions.assertSame(defaults.soundEffects(), dependencies.soundEffects());
        Assertions.assertSame(defaults.musicEngine(), dependencies.musicEngine());
        Assertions.assertSame(exitAction, dependencies.exitAction());

        dependencies.exitAction().run();
        Assertions.assertEquals(1, exitRequests.get());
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

    @Test
    void legacyConstructorUsesDefaultExitAction() {
        TarotControllerDependencies defaults = TarotControllerDependencies.applicationDefaults();
        TarotControllerDependencies legacy = new TarotControllerDependencies(
                defaults.languagePreferences(),
                defaults.soundPreferences(),
                defaults.tarotService(),
                defaults.typingFrameMillis(),
                defaults.linkOpener(),
                defaults.linkFallback(),
                defaults.soundEffects(),
                defaults.musicEngine()
        );

        Assertions.assertNotNull(legacy.exitAction());
        Assertions.assertNotNull(legacy.keyBindingsPreferences());
        Assertions.assertNotNull(legacy.graphicsPreferences());
    }
}

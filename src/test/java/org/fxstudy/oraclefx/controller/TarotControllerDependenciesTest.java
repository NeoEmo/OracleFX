package org.fxstudy.oraclefx.controller;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.prefs.Preferences;
import org.fxstudy.oraclefx.logic.service.audio.MusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffects;
import org.fxstudy.oraclefx.logic.service.content.YesNoContent;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.content.YesNoSeedLoader;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.link.LinkOpener;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettings;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettingsPreferences;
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
        Assertions.assertNotNull(dependencies.applicationPreferences());
        Assertions.assertNotNull(dependencies.clipboardWriter());
        Assertions.assertNotNull(dependencies.exportFileChooser());
        Assertions.assertNotNull(dependencies.clock());
        Assertions.assertFalse(dependencies.applicationPreferences().isFixed());
        Assertions.assertEquals(
                ApplicationSettings.DEFAULT_TYPING_FRAME_MILLIS,
                dependencies.initialTypingFrameMillis(ApplicationSettings.defaults())
        );
    }

    @Test
    void applicationDefaultsWithRepositoryPassesExactRepositoryIntoTarotService() {
        AtomicInteger contentCalls = new AtomicInteger();
        YesNoContentRepository repository = new YesNoContentRepository() {
            @Override
            public YesNoContent content(InterfaceLanguage language) {
                contentCalls.incrementAndGet();
                return YesNoSeedLoader.loadStandard().content(language);
            }
        };

        TarotControllerDependencies dependencies = TarotControllerDependencies.applicationDefaults(repository);

        Assertions.assertEquals(
                YesNoSeedLoader.loadStandard().content(InterfaceLanguage.RU).labels(),
                dependencies.tarotService().yesNoLabels(InterfaceLanguage.RU)
        );
        Assertions.assertEquals(1, contentCalls.get());
        Assertions.assertThrows(NullPointerException.class, () -> TarotControllerDependencies.applicationDefaults(
                (YesNoContentRepository) null
        ));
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
        Assertions.assertSame(defaults.applicationPreferences(), withAudio.applicationPreferences());
        Assertions.assertSame(defaults.tarotService(), withAudio.tarotService());
        Assertions.assertSame(defaults.oracleTextService(), withAudio.oracleTextService());
        Assertions.assertEquals(defaults.typingFrameMillis(), withAudio.typingFrameMillis());
        Assertions.assertSame(defaults.linkFallback(), withAudio.linkFallback());
        Assertions.assertSame(soundEffects, withAudio.soundEffects());
        Assertions.assertSame(musicEngine, withAudio.musicEngine());
        Assertions.assertSame(defaults.exitAction(), withAudio.exitAction());
        Assertions.assertSame(defaults.clipboardWriter(), withAudio.clipboardWriter());
        Assertions.assertSame(defaults.exportFileChooser(), withAudio.exportFileChooser());
        Assertions.assertSame(defaults.clock(), withAudio.clock());
    }

    @Test
    void withReadingExportDependenciesReplacesOnlyRequestedDependencies() {
        TarotControllerDependencies defaults = TarotControllerDependencies.applicationDefaults();
        Consumer<String> clipboardWriter = text -> {};
        TarotControllerDependencies.ExportFileChooser fileChooser =
                (owner, title, suggestedFileName, filterDescription) -> Optional.of(Path.of("reading.txt"));
        Clock clock = Clock.fixed(Instant.parse("2026-12-26T10:15:30Z"), ZoneOffset.UTC);

        TarotControllerDependencies updated =
                defaults.withClipboardWriter(clipboardWriter).withExportFileChooser(fileChooser).withClock(clock);

        Assertions.assertSame(clipboardWriter, updated.clipboardWriter());
        Assertions.assertSame(fileChooser, updated.exportFileChooser());
        Assertions.assertSame(clock, updated.clock());
        Assertions.assertSame(defaults.languagePreferences(), updated.languagePreferences());
        Assertions.assertSame(defaults.soundPreferences(), updated.soundPreferences());
        Assertions.assertSame(defaults.keyBindingsPreferences(), updated.keyBindingsPreferences());
        Assertions.assertSame(defaults.graphicsPreferences(), updated.graphicsPreferences());
        Assertions.assertSame(defaults.tarotService(), updated.tarotService());
        Assertions.assertSame(defaults.oracleTextService(), updated.oracleTextService());
        Assertions.assertEquals(defaults.typingFrameMillis(), updated.typingFrameMillis());
        Assertions.assertSame(defaults.linkOpener(), updated.linkOpener());
        Assertions.assertSame(defaults.linkFallback(), updated.linkFallback());
        Assertions.assertSame(defaults.soundEffects(), updated.soundEffects());
        Assertions.assertSame(defaults.musicEngine(), updated.musicEngine());
        Assertions.assertSame(defaults.exitAction(), updated.exitAction());
        Assertions.assertSame(defaults.applicationPreferences(), updated.applicationPreferences());

        TarotControllerDependencies afterAudio =
                updated.withAudio(SilentSoundEffects.INSTANCE, SilentMusicEngine.INSTANCE);
        Assertions.assertSame(clipboardWriter, afterAudio.clipboardWriter());
        Assertions.assertSame(fileChooser, afterAudio.exportFileChooser());
        Assertions.assertSame(clock, afterAudio.clock());
    }

    @Test
    void rejectsNullReadingExportDependencies() {
        TarotControllerDependencies defaults = TarotControllerDependencies.applicationDefaults();

        Assertions.assertThrows(NullPointerException.class, () -> defaults.withClipboardWriter(null));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.withExportFileChooser(null));
        Assertions.assertThrows(NullPointerException.class, () -> defaults.withClock(null));
    }

    @Test
    void canonicalConstructorKeepsProvidedDependencies() {
        TarotControllerDependencies defaults = TarotControllerDependencies.applicationDefaults();
        AtomicInteger exitRequests = new AtomicInteger();
        Runnable exitAction = exitRequests::incrementAndGet;
        ApplicationSettingsPreferences applicationPreferences =
                ApplicationSettingsPreferences.fixed(ApplicationSettings.defaults().withTypingFrameMillis(70));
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
                exitAction,
                applicationPreferences
        );

        Assertions.assertSame(defaults.languagePreferences(), dependencies.languagePreferences());
        Assertions.assertSame(defaults.soundPreferences(), dependencies.soundPreferences());
        Assertions.assertSame(defaults.keyBindingsPreferences(), dependencies.keyBindingsPreferences());
        Assertions.assertSame(defaults.graphicsPreferences(), dependencies.graphicsPreferences());
        Assertions.assertSame(applicationPreferences, dependencies.applicationPreferences());
        Assertions.assertSame(defaults.tarotService(), dependencies.tarotService());
        Assertions.assertSame(defaults.oracleTextService(), dependencies.oracleTextService());
        Assertions.assertEquals(defaults.typingFrameMillis(), dependencies.typingFrameMillis());
        Assertions.assertSame(defaults.linkOpener(), dependencies.linkOpener());
        Assertions.assertSame(defaults.linkFallback(), dependencies.linkFallback());
        Assertions.assertSame(defaults.soundEffects(), dependencies.soundEffects());
        Assertions.assertSame(defaults.musicEngine(), dependencies.musicEngine());
        Assertions.assertSame(exitAction, dependencies.exitAction());
        Assertions.assertNotNull(dependencies.clipboardWriter());
        Assertions.assertNotNull(dependencies.exportFileChooser());
        Assertions.assertNotNull(dependencies.clock());

        dependencies.exitAction().run();
        Assertions.assertEquals(1, exitRequests.get());
    }

    @Test
    void canonicalConstructorKeepsProvidedReadingExportDependencies() {
        TarotControllerDependencies defaults = TarotControllerDependencies.applicationDefaults();
        Consumer<String> clipboardWriter = text -> {};
        TarotControllerDependencies.ExportFileChooser fileChooser =
                (owner, title, suggestedFileName, filterDescription) -> Optional.empty();
        Clock clock = Clock.fixed(Instant.parse("2026-12-26T10:15:30Z"), ZoneOffset.UTC);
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
                defaults.exitAction(),
                defaults.applicationPreferences(),
                clipboardWriter,
                fileChooser,
                clock
        );

        Assertions.assertSame(clipboardWriter, dependencies.clipboardWriter());
        Assertions.assertSame(fileChooser, dependencies.exportFileChooser());
        Assertions.assertSame(clock, dependencies.clock());
        Assertions.assertSame(defaults.applicationPreferences(), dependencies.applicationPreferences());
    }

    @Test
    void legacyConstructorsUseFixedApplicationSettingsDerivedFromTypingInterval() {
        TarotControllerDependencies defaults = TarotControllerDependencies.applicationDefaults();
        TarotControllerDependencies exact = withTypingFrameMillis(defaults, 75L);

        Assertions.assertTrue(exact.applicationPreferences().isFixed());
        Assertions.assertEquals(75, exact.applicationPreferences().load().typingFrameMillis());
        Assertions.assertEquals(75L, exact.initialTypingFrameMillis(exact.applicationPreferences().load()));

        TarotControllerDependencies accelerated = withTypingFrameMillis(defaults, 8L);
        Assertions.assertTrue(accelerated.applicationPreferences().isFixed());
        Assertions.assertEquals(
                ApplicationSettings.MIN_TYPING_FRAME_MILLIS,
                accelerated.applicationPreferences().load().typingFrameMillis()
        );
        Assertions.assertEquals(
                8L,
                accelerated.initialTypingFrameMillis(accelerated.applicationPreferences().load()),
                "ускоренный тестовый интервал сохраняется для печати"
        );

        TarotControllerDependencies slowed = withTypingFrameMillis(defaults, 200L);
        Assertions.assertTrue(slowed.applicationPreferences().isFixed());
        Assertions.assertEquals(
                ApplicationSettings.MAX_TYPING_FRAME_MILLIS,
                slowed.applicationPreferences().load().typingFrameMillis()
        );
        Assertions.assertEquals(
                200L,
                slowed.initialTypingFrameMillis(slowed.applicationPreferences().load()),
                "замедленный тестовый интервал сохраняется для печати"
        );
    }

    @Test
    void storedApplicationSettingsDriveInitialIntervalForProductionPreferences() throws Exception {
        Preferences node = Preferences.userRoot().node("oraclefx-dependencies-test-" + UUID.randomUUID());
        try {
            ApplicationSettingsPreferences applicationPreferences = new ApplicationSettingsPreferences(node);
            ApplicationSettings saved = ApplicationSettings.defaults().withTypingFrameMillis(80);
            applicationPreferences.save(saved);
            TarotControllerDependencies defaults = TarotControllerDependencies.applicationDefaults();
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
                    defaults.exitAction(),
                    applicationPreferences
            );

            ApplicationSettings loaded = dependencies.applicationPreferences().load();
            Assertions.assertEquals(saved, loaded);
            Assertions.assertFalse(dependencies.applicationPreferences().isFixed());
            Assertions.assertEquals(80L, dependencies.initialTypingFrameMillis(loaded));
        } finally {
            node.removeNode();
        }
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

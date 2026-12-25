package org.fxstudy.oraclefx.controller;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;
import org.fxstudy.oraclefx.logic.service.audio.MusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffects;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.link.LinkOpener;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;

/**
 * Явный набор зависимостей контроллера и фабрика дефолтов приложения.
 */
public record TarotControllerDependencies(
        InterfaceLanguagePreferences languagePreferences,
        SoundSettingsPreferences soundPreferences,
        TarotService tarotService,
        OracleTextService oracleTextService,
        long typingFrameMillis,
        LinkOpener linkOpener,
        Consumer<String> linkFallback,
        SoundEffects soundEffects,
        MusicEngine musicEngine
) {
    private static final long DEFAULT_TYPING_FRAME_MILLIS = 50L;
    private static final LinkOpener UNAVAILABLE_LINK_OPENER =
            location -> {
        throw new IllegalStateException("Link opener is not configured");
    };

    public TarotControllerDependencies {
        Objects.requireNonNull(languagePreferences, "languagePreferences");
        Objects.requireNonNull(soundPreferences, "soundPreferences");
        Objects.requireNonNull(tarotService, "tarotService");
        Objects.requireNonNull(oracleTextService, "oracleTextService");
        if (typingFrameMillis <= 0L) {
            throw new IllegalArgumentException("Интервал печати должен быть положительным: " + typingFrameMillis);
        }
        Objects.requireNonNull(linkOpener, "linkOpener");
        Objects.requireNonNull(linkFallback, "linkFallback");
        Objects.requireNonNull(soundEffects, "soundEffects");
        Objects.requireNonNull(musicEngine, "musicEngine");
    }

    public TarotControllerDependencies(
            InterfaceLanguagePreferences languagePreferences,
            SoundSettingsPreferences soundPreferences,
            TarotService tarotService,
            long typingFrameMillis,
            LinkOpener linkOpener,
            Consumer<String> linkFallback,
            SoundEffects soundEffects,
            MusicEngine musicEngine
    ) {
        this(
                languagePreferences,
                soundPreferences,
                tarotService,
                new OracleTextService(RandomGenerator.getDefault()),
                typingFrameMillis,
                linkOpener,
                linkFallback,
                soundEffects,
                musicEngine
        );
    }

    public static TarotControllerDependencies applicationDefaults() {
        return new TarotControllerDependencies(
                InterfaceLanguagePreferences.applicationDefaults(),
                SoundSettingsPreferences.applicationDefaults(),
                new TarotService(),
                new OracleTextService(RandomGenerator.getDefault()),
                DEFAULT_TYPING_FRAME_MILLIS,
                UNAVAILABLE_LINK_OPENER,
                ClipboardLinkFallback.INSTANCE,
                SilentSoundEffects.INSTANCE,
                SilentMusicEngine.INSTANCE
        );
    }

    public TarotControllerDependencies withLinkOpener(LinkOpener updatedLinkOpener) {
        return new TarotControllerDependencies(
                languagePreferences,
                soundPreferences,
                tarotService,
                oracleTextService,
                typingFrameMillis,
                updatedLinkOpener,
                linkFallback,
                soundEffects,
                musicEngine
        );
    }

    public TarotControllerDependencies withAudio(SoundEffects updatedSoundEffects, MusicEngine updatedMusicEngine) {
        return new TarotControllerDependencies(
                languagePreferences,
                soundPreferences,
                tarotService,
                oracleTextService,
                typingFrameMillis,
                linkOpener,
                linkFallback,
                updatedSoundEffects,
                updatedMusicEngine
        );
    }
}

package org.fxstudy.oraclefx.controller;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;
import javafx.application.Platform;
import org.fxstudy.oraclefx.logic.service.audio.MusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffects;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.link.LinkOpener;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettings;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;

/**
 * Явный набор зависимостей контроллера и фабрика дефолтов приложения.
 */
public record TarotControllerDependencies(
        InterfaceLanguagePreferences languagePreferences,
        SoundSettingsPreferences soundPreferences,
        KeyBindingsPreferences keyBindingsPreferences,
        GraphicsSettingsPreferences graphicsPreferences,
        TarotService tarotService,
        OracleTextService oracleTextService,
        long typingFrameMillis,
        LinkOpener linkOpener,
        Consumer<String> linkFallback,
        SoundEffects soundEffects,
        MusicEngine musicEngine,
        Runnable exitAction,
        ApplicationSettingsPreferences applicationPreferences
) {
    private static final long DEFAULT_TYPING_FRAME_MILLIS = ApplicationSettings.DEFAULT_TYPING_FRAME_MILLIS;
    private static final LinkOpener UNAVAILABLE_LINK_OPENER =
            location -> {
        throw new IllegalStateException("Link opener is not configured");
    };
    private static final Runnable DEFAULT_EXIT_ACTION = Platform::exit;

    public TarotControllerDependencies {
        Objects.requireNonNull(languagePreferences, "languagePreferences");
        Objects.requireNonNull(soundPreferences, "soundPreferences");
        Objects.requireNonNull(keyBindingsPreferences, "keyBindingsPreferences");
        Objects.requireNonNull(graphicsPreferences, "graphicsPreferences");
        Objects.requireNonNull(tarotService, "tarotService");
        Objects.requireNonNull(oracleTextService, "oracleTextService");
        if (typingFrameMillis <= 0L) {
            throw new IllegalArgumentException("Интервал печати должен быть положительным: " + typingFrameMillis);
        }
        Objects.requireNonNull(linkOpener, "linkOpener");
        Objects.requireNonNull(linkFallback, "linkFallback");
        Objects.requireNonNull(soundEffects, "soundEffects");
        Objects.requireNonNull(musicEngine, "musicEngine");
        Objects.requireNonNull(exitAction, "exitAction");
        Objects.requireNonNull(applicationPreferences, "applicationPreferences");
    }

    public TarotControllerDependencies(
            InterfaceLanguagePreferences languagePreferences,
            SoundSettingsPreferences soundPreferences,
            KeyBindingsPreferences keyBindingsPreferences,
            GraphicsSettingsPreferences graphicsPreferences,
            TarotService tarotService,
            OracleTextService oracleTextService,
            long typingFrameMillis,
            LinkOpener linkOpener,
            Consumer<String> linkFallback,
            SoundEffects soundEffects,
            MusicEngine musicEngine,
            Runnable exitAction
    ) {
        this(
                languagePreferences,
                soundPreferences,
                keyBindingsPreferences,
                graphicsPreferences,
                tarotService,
                oracleTextService,
                typingFrameMillis,
                linkOpener,
                linkFallback,
                soundEffects,
                musicEngine,
                exitAction,
                ApplicationSettingsPreferences.fixed(legacyApplicationSettings(typingFrameMillis))
        );
    }

    public TarotControllerDependencies(
            InterfaceLanguagePreferences languagePreferences,
            SoundSettingsPreferences soundPreferences,
            KeyBindingsPreferences keyBindingsPreferences,
            TarotService tarotService,
            OracleTextService oracleTextService,
            long typingFrameMillis,
            LinkOpener linkOpener,
            Consumer<String> linkFallback,
            SoundEffects soundEffects,
            MusicEngine musicEngine,
            Runnable exitAction
    ) {
        this(
                languagePreferences,
                soundPreferences,
                keyBindingsPreferences,
                GraphicsSettingsPreferences.applicationDefaults(),
                tarotService,
                oracleTextService,
                typingFrameMillis,
                linkOpener,
                linkFallback,
                soundEffects,
                musicEngine,
                exitAction
        );
    }

    public TarotControllerDependencies(
            InterfaceLanguagePreferences languagePreferences,
            SoundSettingsPreferences soundPreferences,
            TarotService tarotService,
            OracleTextService oracleTextService,
            long typingFrameMillis,
            LinkOpener linkOpener,
            Consumer<String> linkFallback,
            SoundEffects soundEffects,
            MusicEngine musicEngine,
            Runnable exitAction
    ) {
        this(
                languagePreferences,
                soundPreferences,
                KeyBindingsPreferences.applicationDefaults(),
                GraphicsSettingsPreferences.applicationDefaults(),
                tarotService,
                oracleTextService,
                typingFrameMillis,
                linkOpener,
                linkFallback,
                soundEffects,
                musicEngine,
                exitAction
        );
    }

    public TarotControllerDependencies(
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
        this(
                languagePreferences,
                soundPreferences,
                tarotService,
                oracleTextService,
                typingFrameMillis,
                linkOpener,
                linkFallback,
                soundEffects,
                musicEngine,
                DEFAULT_EXIT_ACTION
        );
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
                musicEngine,
                DEFAULT_EXIT_ACTION
        );
    }

    public static TarotControllerDependencies applicationDefaults() {
        return new TarotControllerDependencies(
                InterfaceLanguagePreferences.applicationDefaults(),
                SoundSettingsPreferences.applicationDefaults(),
                KeyBindingsPreferences.applicationDefaults(),
                GraphicsSettingsPreferences.applicationDefaults(),
                new TarotService(),
                new OracleTextService(RandomGenerator.getDefault()),
                DEFAULT_TYPING_FRAME_MILLIS,
                UNAVAILABLE_LINK_OPENER,
                ClipboardLinkFallback.INSTANCE,
                SilentSoundEffects.INSTANCE,
                SilentMusicEngine.INSTANCE,
                DEFAULT_EXIT_ACTION,
                ApplicationSettingsPreferences.applicationDefaults()
        );
    }

    /**
     * Начальный интервал печати: старые конструкторы сохраняют переданный
     * фиксированный интервал (включая ускоренные/замедленные тестовые значения),
     * а production-настройки применяют сохранённое значение из {@code applicationPreferences}.
     */
    public long initialTypingFrameMillis(ApplicationSettings loadedSettings) {
        Objects.requireNonNull(loadedSettings, "loadedSettings");
        return applicationPreferences.isFixed() ? typingFrameMillis : loadedSettings.typingFrameMillis();
    }

    public TarotControllerDependencies withLinkOpener(LinkOpener updatedLinkOpener) {
        return new TarotControllerDependencies(
                languagePreferences,
                soundPreferences,
                keyBindingsPreferences,
                graphicsPreferences,
                tarotService,
                oracleTextService,
                typingFrameMillis,
                updatedLinkOpener,
                linkFallback,
                soundEffects,
                musicEngine,
                exitAction,
                applicationPreferences
        );
    }

    public TarotControllerDependencies withAudio(SoundEffects updatedSoundEffects, MusicEngine updatedMusicEngine) {
        return new TarotControllerDependencies(
                languagePreferences,
                soundPreferences,
                keyBindingsPreferences,
                graphicsPreferences,
                tarotService,
                oracleTextService,
                typingFrameMillis,
                linkOpener,
                linkFallback,
                updatedSoundEffects,
                updatedMusicEngine,
                exitAction,
                applicationPreferences
        );
    }

    private static ApplicationSettings legacyApplicationSettings(long typingFrameMillis) {
        int clampedMillis;
        if (typingFrameMillis < ApplicationSettings.MIN_TYPING_FRAME_MILLIS) {
            clampedMillis = ApplicationSettings.MIN_TYPING_FRAME_MILLIS;
        } else if (typingFrameMillis > ApplicationSettings.MAX_TYPING_FRAME_MILLIS) {
            clampedMillis = ApplicationSettings.MAX_TYPING_FRAME_MILLIS;
        } else {
            clampedMillis = (int) typingFrameMillis;
        }
        return ApplicationSettings.defaults().withTypingFrameMillis(clampedMillis);
    }
}

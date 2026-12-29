package org.fxstudy.oraclefx.controller;

import java.io.File;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;
import javafx.application.Platform;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.fxstudy.oraclefx.logic.service.audio.MusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffects;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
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
        ApplicationSettingsPreferences applicationPreferences,
        Consumer<String> clipboardWriter,
        ExportFileChooser exportFileChooser,
        Clock clock
) {
    private static final long DEFAULT_TYPING_FRAME_MILLIS = ApplicationSettings.DEFAULT_TYPING_FRAME_MILLIS;
    private static final LinkOpener UNAVAILABLE_LINK_OPENER =
            location -> {
        throw new IllegalStateException("Link opener is not configured");
    };
    private static final Runnable DEFAULT_EXIT_ACTION = Platform::exit;
    private static final Consumer<String> SYSTEM_CLIPBOARD_WRITER = TarotControllerDependencies::copyToSystemClipboard;
    private static final ExportFileChooser DEFAULT_EXPORT_FILE_CHOOSER = TarotControllerDependencies::chooseExportFile;
    private static final Clock DEFAULT_CLOCK = Clock.systemDefaultZone();

    /**
     * Выбор файла для экспорта предсказания; подменяется в тестах и UI-smoke.
     */
    @FunctionalInterface
    public interface ExportFileChooser {
        Optional<Path> chooseSaveTarget(Window owner, String title, String suggestedFileName, String filterDescription);
    }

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
        Objects.requireNonNull(clipboardWriter, "clipboardWriter");
        Objects.requireNonNull(exportFileChooser, "exportFileChooser");
        Objects.requireNonNull(clock, "clock");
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
            Runnable exitAction,
            ApplicationSettingsPreferences applicationPreferences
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
                applicationPreferences,
                SYSTEM_CLIPBOARD_WRITER,
                DEFAULT_EXPORT_FILE_CHOOSER,
                DEFAULT_CLOCK
        );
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
            Runnable exitAction,
            ApplicationSettingsPreferences applicationPreferences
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
                exitAction,
                applicationPreferences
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
        return defaultsWithTarotService(new TarotService());
    }

    /**
     * Дефолты приложения с общим репозиторием контента «Да или Нет»,
     * прогретым в композиционном корне запуска.
     */
    public static TarotControllerDependencies applicationDefaults(YesNoContentRepository yesNoContentRepository) {
        Objects.requireNonNull(yesNoContentRepository, "yesNoContentRepository");
        return defaultsWithTarotService(
                new TarotService(RandomGenerator.getDefault(), InterfaceLanguage.RU, yesNoContentRepository)
        );
    }

    private static TarotControllerDependencies defaultsWithTarotService(TarotService tarotService) {
        return new TarotControllerDependencies(
                InterfaceLanguagePreferences.applicationDefaults(),
                SoundSettingsPreferences.applicationDefaults(),
                KeyBindingsPreferences.applicationDefaults(),
                GraphicsSettingsPreferences.applicationDefaults(),
                tarotService,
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
                applicationPreferences,
                clipboardWriter,
                exportFileChooser,
                clock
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
                applicationPreferences,
                clipboardWriter,
                exportFileChooser,
                clock
        );
    }

    public TarotControllerDependencies withClipboardWriter(Consumer<String> updatedClipboardWriter) {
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
                soundEffects,
                musicEngine,
                exitAction,
                applicationPreferences,
                updatedClipboardWriter,
                exportFileChooser,
                clock
        );
    }

    public TarotControllerDependencies withExportFileChooser(ExportFileChooser updatedExportFileChooser) {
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
                soundEffects,
                musicEngine,
                exitAction,
                applicationPreferences,
                clipboardWriter,
                updatedExportFileChooser,
                clock
        );
    }

    public TarotControllerDependencies withClock(Clock updatedClock) {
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
                soundEffects,
                musicEngine,
                exitAction,
                applicationPreferences,
                clipboardWriter,
                exportFileChooser,
                updatedClock
        );
    }

    private static void copyToSystemClipboard(String text) {
        Objects.requireNonNull(text, "text");
        ClipboardContent content = new ClipboardContent();
        content.putString(text);
        if (!Clipboard.getSystemClipboard().setContent(content)) {
            throw new IllegalStateException("Clipboard is unavailable");
        }
    }

    private static Optional<Path> chooseExportFile(
            Window owner,
            String title,
            String suggestedFileName,
            String filterDescription
    ) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        if (suggestedFileName != null && !suggestedFileName.isBlank()) {
            chooser.setInitialFileName(suggestedFileName);
        }
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(filterDescription, "*.txt"));
        File chosenFile = chooser.showSaveDialog(owner);
        return Optional.ofNullable(chosenFile).map(File::toPath);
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

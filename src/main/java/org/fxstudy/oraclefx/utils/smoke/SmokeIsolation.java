package org.fxstudy.oraclefx.utils.smoke;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.logging.AppLog;
import org.fxstudy.oraclefx.logic.service.logging.LoggingService;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.utils.LinkOpenerRecorder;
import org.fxstudy.oraclefx.utils.RecordingMusicEngine;
import org.fxstudy.oraclefx.utils.RecordingSoundEffects;

/**
 * Общая изоляция smoke-прогонов (UI-smoke и полного сквозного прогона):
 * отдельный узел {@link Preferences} с обёртками настроек, временный каталог
 * данных с историей и H2-контентом, подмена путей системными свойствами,
 * отдельный файл лога с установкой/восстановлением {@link LoggingService},
 * записывающие подмены звука/музыки/ссылок и счётчик запросов выхода.
 * Временные данные, свойства и узел Preferences восстанавливаются и удаляются;
 * лог остаётся там, где его разместил вызывающий контекст.
 */
public final class SmokeIsolation {
    private static final String LOG_FILE_NAME = "oraclefx.log";
    private final Path outputDirectory;
    private final String isolatedPreferencesNodeName;
    private final Preferences isolatedPreferencesNode;
    private final InterfaceLanguagePreferences languagePreferences;
    private final SoundSettingsPreferences soundPreferences;
    private final KeyBindingsPreferences keyBindingsPreferences;
    private final GraphicsSettingsPreferences graphicsPreferences;
    private final ApplicationSettingsPreferences applicationPreferences;
    private final LinkOpenerRecorder linkOpenerRecorder = new LinkOpenerRecorder();
    private final RecordingSoundEffects soundEffects = new RecordingSoundEffects();
    private final RecordingMusicEngine musicEngine = new RecordingMusicEngine();
    private final AtomicInteger exitRequests = new AtomicInteger();
    private final String previousHistoryFile;
    private final String previousContentFile;
    private final String previousLogFile;
    private final Path dataDirectory;
    private final Path historyFile;
    private final Path contentFile;
    private final Path logFile;
    private final YesNoContentRepository contentRepository;
    private final LoggingService previousLoggingService;
    private LoggingService installedLoggingService;

    private SmokeIsolation(
            Path outputDirectory,
            String preferencesNodePrefix,
            String dataDirectoryPrefix,
            SmokeLogLocation logLocation
    ) throws IOException {
        this.outputDirectory = outputDirectory;
        this.isolatedPreferencesNodeName = preferencesNodePrefix + UUID.randomUUID();
        this.isolatedPreferencesNode = Preferences.userRoot().node(isolatedPreferencesNodeName);
        this.languagePreferences = new InterfaceLanguagePreferences(isolatedPreferencesNode);
        this.soundPreferences = new SoundSettingsPreferences(isolatedPreferencesNode);
        this.keyBindingsPreferences = new KeyBindingsPreferences(isolatedPreferencesNode);
        this.graphicsPreferences = new GraphicsSettingsPreferences(isolatedPreferencesNode);
        this.applicationPreferences = new ApplicationSettingsPreferences(isolatedPreferencesNode);
        this.previousHistoryFile = System.getProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY);
        this.previousContentFile = System.getProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY);
        this.previousLogFile = System.getProperty(LoggingService.FILE_OVERRIDE_PROPERTY);
        this.dataDirectory = Files.createDirectories(outputDirectory.resolve(dataDirectoryPrefix + UUID.randomUUID()));
        this.historyFile = dataDirectory.resolve("history.json");
        this.contentFile = dataDirectory.resolve("content.mv.db");
        this.logFile = logLocation == SmokeLogLocation.OUTPUT_DIRECTORY
                ? outputDirectory.resolve(LOG_FILE_NAME)
                : dataDirectory.resolve(LOG_FILE_NAME);
        System.setProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, historyFile.toString());
        System.setProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY, contentFile.toString());
        System.setProperty(LoggingService.FILE_OVERRIDE_PROPERTY, logFile.toString());
        this.contentRepository = YesNoContentRepository.applicationDefaults();
        this.previousLoggingService = AppLog.current();
        this.installedLoggingService = LoggingService.applicationDefaults();
        AppLog.install(installedLoggingService);
    }

    public static SmokeIsolation open(
            Path outputDirectory,
            String preferencesNodePrefix,
            String dataDirectoryPrefix,
            SmokeLogLocation logLocation
    ) throws IOException {
        return new SmokeIsolation(outputDirectory, preferencesNodePrefix, dataDirectoryPrefix, logLocation);
    }

    public Path outputDirectory() {
        return outputDirectory;
    }

    public String isolatedPreferencesNodeName() {
        return isolatedPreferencesNodeName;
    }

    public InterfaceLanguagePreferences languagePreferences() {
        return languagePreferences;
    }

    public SoundSettingsPreferences soundPreferences() {
        return soundPreferences;
    }

    public KeyBindingsPreferences keyBindingsPreferences() {
        return keyBindingsPreferences;
    }

    public GraphicsSettingsPreferences graphicsPreferences() {
        return graphicsPreferences;
    }

    public ApplicationSettingsPreferences applicationPreferences() {
        return applicationPreferences;
    }

    public LinkOpenerRecorder linkOpenerRecorder() {
        return linkOpenerRecorder;
    }

    public RecordingSoundEffects soundEffects() {
        return soundEffects;
    }

    public RecordingMusicEngine musicEngine() {
        return musicEngine;
    }

    public AtomicInteger exitRequests() {
        return exitRequests;
    }

    public Path dataDirectory() {
        return dataDirectory;
    }

    public Path historyFile() {
        return historyFile;
    }

    public Path contentFile() {
        return contentFile;
    }

    public Path logFile() {
        return logFile;
    }

    public YesNoContentRepository contentRepository() {
        return contentRepository;
    }

    public void restoreLogging() {
        if (installedLoggingService != null) {
            AppLog.install(previousLoggingService);
            installedLoggingService.close();
            installedLoggingService = null;
        }
        restoreProperty(LoggingService.FILE_OVERRIDE_PROPERTY, previousLogFile);
    }

    public void restoreHistoryFileProperty() {
        restoreProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, previousHistoryFile);
    }

    public void restoreContentFileProperty() {
        restoreProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY, previousContentFile);
    }

    public void restoreDataFileProperties() {
        restoreHistoryFileProperty();
        restoreContentFileProperty();
    }

    public void cleanupIsolatedData() {
        deleteRecursively(dataDirectory);
    }

    public void removeIsolatedPreferences() throws BackingStoreException {
        isolatedPreferencesNode.removeNode();
    }

    public static void deleteRecursively(Path root) {
        if (root == null || !Files.exists(root)) {
            return;
        }
        try (var paths = Files.walk(root)) {
            paths
                .sorted(Comparator.reverseOrder())
                .forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException ignored) {
                        // Временный каталог мог не удалиться сразу на Windows из-за занятого файла.
                    }
                });
        } catch (IOException ignored) {
            // Очистка временного каталога не должна влиять на результат smoke-прогона.
        }
    }

    private static void restoreProperty(String key, String previousValue) {
        if (previousValue == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, previousValue);
        }
    }
}

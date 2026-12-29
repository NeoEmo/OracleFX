package org.fxstudy.oraclefx.utils.uismoke;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.scene.Scene;
import org.fxstudy.oraclefx.controller.TarotController;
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
 * Контекст одного прогона UI-smoke: каталог кадров, изолированные Preferences, recorder'ы,
 * ссылки на сцену/контроллер и временное хранилище истории с очисткой.
 */
public final class UiSmokeContext {
    private final Path outputDirectory;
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
    private final Path isolatedHistoryDirectory;
    private final Path isolatedHistoryFile;
    private final Path isolatedContentFile;
    private final YesNoContentRepository contentRepository;
    private final Path isolatedLogFile;
    private final LoggingService previousLoggingService;
    private LoggingService installedLoggingService;
    private final AtomicReference<Scene> sceneReference = new AtomicReference<>();
    private final AtomicReference<TarotController> controllerReference = new AtomicReference<>();

    private UiSmokeContext(Path outputDirectory) throws IOException {
        this.outputDirectory = outputDirectory;
        this.isolatedPreferencesNode = Preferences.userRoot().node("oraclefx-ui-smoke-" + UUID.randomUUID());
        this.languagePreferences = new InterfaceLanguagePreferences(isolatedPreferencesNode);
        this.soundPreferences = new SoundSettingsPreferences(isolatedPreferencesNode);
        this.keyBindingsPreferences = new KeyBindingsPreferences(isolatedPreferencesNode);
        this.graphicsPreferences = new GraphicsSettingsPreferences(isolatedPreferencesNode);
        this.applicationPreferences = new ApplicationSettingsPreferences(isolatedPreferencesNode);
        this.previousHistoryFile = System.getProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY);
        this.previousContentFile = System.getProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY);
        this.previousLogFile = System.getProperty(LoggingService.FILE_OVERRIDE_PROPERTY);
        this.isolatedHistoryDirectory = Files.createDirectories(outputDirectory.resolve("history-"
                + UUID.randomUUID()));
        this.isolatedHistoryFile = isolatedHistoryDirectory.resolve("history.json");
        this.isolatedContentFile = isolatedHistoryDirectory.resolve("content.mv.db");
        this.isolatedLogFile = isolatedHistoryDirectory.resolve("oraclefx.log");
        System.setProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, isolatedHistoryFile.toString());
        System.setProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY, isolatedContentFile.toString());
        System.setProperty(LoggingService.FILE_OVERRIDE_PROPERTY, isolatedLogFile.toString());
        this.contentRepository = YesNoContentRepository.applicationDefaults();
        this.installedLoggingService = LoggingService.applicationDefaults();
        this.previousLoggingService = AppLog.install(installedLoggingService);
    }

    public static UiSmokeContext open(Path outputDirectory) throws IOException {
        return new UiSmokeContext(outputDirectory);
    }

    public Path outputDirectory() {
        return outputDirectory;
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

    public AtomicReference<Scene> sceneReference() {
        return sceneReference;
    }

    public AtomicReference<TarotController> controllerReference() {
        return controllerReference;
    }

    public Path contentFile() {
        return isolatedContentFile;
    }

    public YesNoContentRepository contentRepository() {
        return contentRepository;
    }

    public Path logFile() {
        return isolatedLogFile;
    }

    public void restoreHistoryFileProperty() {
        if (previousHistoryFile == null) {
            System.clearProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY);
        } else {
            System.setProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, previousHistoryFile);
        }
    }

    public void restoreContentFileProperty() {
        if (previousContentFile == null) {
            System.clearProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY);
        } else {
            System.setProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY, previousContentFile);
        }
    }

    public void restoreLogging() {
        if (installedLoggingService != null) {
            AppLog.install(previousLoggingService);
            installedLoggingService.close();
            installedLoggingService = null;
        }
        if (previousLogFile == null) {
            System.clearProperty(LoggingService.FILE_OVERRIDE_PROPERTY);
        } else {
            System.setProperty(LoggingService.FILE_OVERRIDE_PROPERTY, previousLogFile);
        }
    }

    public void deleteIsolatedHistoryDirectory() {
        deleteRecursively(isolatedHistoryDirectory);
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
                        // Временный каталог smoke мог не удалиться на Windows из-за занятого файла.
                    }
                });
        } catch (IOException ignored) {
            // Очистка временного каталога не должна влиять на результат smoke.
        }
    }
}

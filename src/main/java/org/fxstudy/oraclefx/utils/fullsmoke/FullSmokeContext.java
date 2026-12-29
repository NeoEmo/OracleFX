package org.fxstudy.oraclefx.utils.fullsmoke;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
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
import org.fxstudy.oraclefx.utils.uismoke.ClipboardWriterRecorder;
import org.fxstudy.oraclefx.utils.uismoke.ExportChooserRecorder;

/**
 * Изолированное окружение полного сквозного прогона: отдельный узел
 * {@link Preferences}, отдельный каталог данных с историей, H2-контентом и
 * экспортом, отдельный лог {@code oraclefx.log} в каталоге прогона и
 * записывающие подмены буфера обмена, диалога экспорта, ссылок и звука.
 * После прогона свойства и сервис логирования восстанавливаются, а временные
 * данные и узел Preferences удаляются; лог прогона остаётся на диске.
 */
public final class FullSmokeContext {
    public static final long RANDOM_SEED = 42L;
    public static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-12-29T12:00:00Z"), ZoneOffset.UTC);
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
    private final ClipboardWriterRecorder clipboardWriter = new ClipboardWriterRecorder();
    private final ExportChooserRecorder exportChooser = new ExportChooserRecorder();
    private final AtomicInteger exitRequests = new AtomicInteger();
    private final AtomicReference<Stage> stageReference = new AtomicReference<>();
    private final AtomicReference<Scene> sceneReference = new AtomicReference<>();
    private final AtomicReference<TarotController> controllerReference = new AtomicReference<>();
    private final String previousHistoryFile;
    private final String previousContentFile;
    private final String previousLogFile;
    private final Path dataDirectory;
    private final Path historyFile;
    private final Path contentFile;
    private final Path exportDirectory;
    private final Path logFile;
    private final YesNoContentRepository contentRepository;
    private final OracleTextService oracleTextService;
    private final LoggingService previousLoggingService;
    private LoggingService installedLoggingService;

    private FullSmokeContext(Path outputDirectory) throws IOException {
        this.outputDirectory = outputDirectory;
        this.isolatedPreferencesNodeName = "oraclefx-full-smoke-" + UUID.randomUUID();
        this.isolatedPreferencesNode = Preferences.userRoot().node(isolatedPreferencesNodeName);
        this.languagePreferences = new InterfaceLanguagePreferences(isolatedPreferencesNode);
        this.soundPreferences = new SoundSettingsPreferences(isolatedPreferencesNode);
        this.keyBindingsPreferences = new KeyBindingsPreferences(isolatedPreferencesNode);
        this.graphicsPreferences = new GraphicsSettingsPreferences(isolatedPreferencesNode);
        this.applicationPreferences = new ApplicationSettingsPreferences(isolatedPreferencesNode);
        this.previousHistoryFile = System.getProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY);
        this.previousContentFile = System.getProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY);
        this.previousLogFile = System.getProperty(LoggingService.FILE_OVERRIDE_PROPERTY);
        this.dataDirectory = Files.createDirectories(outputDirectory.resolve("data-" + UUID.randomUUID()));
        this.historyFile = dataDirectory.resolve("history.json");
        this.contentFile = dataDirectory.resolve("content.mv.db");
        this.exportDirectory = Files.createDirectories(dataDirectory.resolve("export"));
        this.logFile = outputDirectory.resolve("oraclefx.log");
        System.setProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, historyFile.toString());
        System.setProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY, contentFile.toString());
        System.setProperty(LoggingService.FILE_OVERRIDE_PROPERTY, logFile.toString());
        this.contentRepository = YesNoContentRepository.applicationDefaults();
        this.oracleTextService = new OracleTextService(new Random(RANDOM_SEED));
        this.previousLoggingService = AppLog.current();
        if (previousLoggingService == null) {
            AppLog.initialize();
            this.installedLoggingService = AppLog.current();
        } else {
            this.installedLoggingService = LoggingService.applicationDefaults();
            AppLog.install(installedLoggingService);
        }
    }

    public static FullSmokeContext open(Path outputDirectory) throws IOException {
        Files.createDirectories(outputDirectory);
        return new FullSmokeContext(outputDirectory);
    }

    public Path outputDirectory() {
        return outputDirectory;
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

    public Path exportDirectory() {
        return exportDirectory;
    }

    public Path logFile() {
        return logFile;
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

    public YesNoContentRepository contentRepository() {
        return contentRepository;
    }

    public OracleTextService oracleTextService() {
        return oracleTextService;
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

    public ClipboardWriterRecorder clipboardWriter() {
        return clipboardWriter;
    }

    public ExportChooserRecorder exportChooser() {
        return exportChooser;
    }

    public AtomicInteger exitRequests() {
        return exitRequests;
    }

    public AtomicReference<Stage> stageReference() {
        return stageReference;
    }

    public AtomicReference<Scene> sceneReference() {
        return sceneReference;
    }

    public AtomicReference<TarotController> controllerReference() {
        return controllerReference;
    }

    public Clock clock() {
        return FIXED_CLOCK;
    }

    public void restoreLogging() {
        if (installedLoggingService != null) {
            AppLog.install(previousLoggingService);
            installedLoggingService.close();
            installedLoggingService = null;
        }
        restoreProperty(LoggingService.FILE_OVERRIDE_PROPERTY, previousLogFile);
    }

    public void restoreDataFileProperties() {
        restoreProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, previousHistoryFile);
        restoreProperty(YesNoContentRepository.FILE_OVERRIDE_PROPERTY, previousContentFile);
    }

    public void cleanupIsolatedData() {
        deleteRecursively(dataDirectory);
    }

    public void removeIsolatedPreferences() throws BackingStoreException {
        isolatedPreferencesNode.removeNode();
    }

    public void close() throws BackingStoreException {
        restoreLogging();
        restoreDataFileProperties();
        cleanupIsolatedData();
        removeIsolatedPreferences();
    }

    private static void restoreProperty(String key, String previousValue) {
        if (previousValue == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, previousValue);
        }
    }

    private static void deleteRecursively(Path root) {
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
            // Очистка временного каталога не должна влиять на результат прогона.
        }
    }
}

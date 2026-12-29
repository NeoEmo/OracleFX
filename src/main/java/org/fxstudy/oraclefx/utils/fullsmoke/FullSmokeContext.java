package org.fxstudy.oraclefx.utils.fullsmoke;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.prefs.BackingStoreException;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.utils.LinkOpenerRecorder;
import org.fxstudy.oraclefx.utils.RecordingMusicEngine;
import org.fxstudy.oraclefx.utils.RecordingSoundEffects;
import org.fxstudy.oraclefx.utils.smoke.SmokeIsolation;
import org.fxstudy.oraclefx.utils.smoke.SmokeLogLocation;
import org.fxstudy.oraclefx.utils.uismoke.ClipboardWriterRecorder;
import org.fxstudy.oraclefx.utils.uismoke.ExportChooserRecorder;

/**
 * Изолированное окружение полного сквозного прогона: общая smoke-изоляция
 * ({@link SmokeIsolation}) с отдельным узлом {@link java.util.prefs.Preferences},
 * каталогом данных с историей и H2-контентом, логом
 * {@code target/full-smoke/oraclefx.log} и записывающими подменами, а также
 * отдельный каталог экспорта, записывающие буфер обмена/диалог экспорта и
 * ссылки на сцену, окно и контроллер. После прогона свойства и сервис
 * логирования восстанавливаются, временные данные и узел Preferences
 * удаляются; лог прогона остаётся на диске.
 */
public final class FullSmokeContext {
    public static final long RANDOM_SEED = 42L;
    public static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-12-29T12:00:00Z"), ZoneOffset.UTC);
    private final SmokeIsolation isolation;
    private final ClipboardWriterRecorder clipboardWriter = new ClipboardWriterRecorder();
    private final ExportChooserRecorder exportChooser = new ExportChooserRecorder();
    private final AtomicReference<Stage> stageReference = new AtomicReference<>();
    private final AtomicReference<Scene> sceneReference = new AtomicReference<>();
    private final AtomicReference<TarotController> controllerReference = new AtomicReference<>();
    private final Path exportDirectory;
    private final OracleTextService oracleTextService;

    private FullSmokeContext(Path outputDirectory) throws IOException {
        this.isolation = SmokeIsolation.open(
                outputDirectory,
                "oraclefx-full-smoke-",
                "data-",
                SmokeLogLocation.OUTPUT_DIRECTORY
        );
        this.exportDirectory = Files.createDirectories(isolation.dataDirectory().resolve("export"));
        this.oracleTextService = new OracleTextService(new Random(RANDOM_SEED));
    }

    public static FullSmokeContext open(Path outputDirectory) throws IOException {
        Files.createDirectories(outputDirectory);
        return new FullSmokeContext(outputDirectory);
    }

    public Path outputDirectory() {
        return isolation.outputDirectory();
    }

    public Path dataDirectory() {
        return isolation.dataDirectory();
    }

    public Path historyFile() {
        return isolation.historyFile();
    }

    public Path contentFile() {
        return isolation.contentFile();
    }

    public Path exportDirectory() {
        return exportDirectory;
    }

    public Path logFile() {
        return isolation.logFile();
    }

    public String isolatedPreferencesNodeName() {
        return isolation.isolatedPreferencesNodeName();
    }

    public InterfaceLanguagePreferences languagePreferences() {
        return isolation.languagePreferences();
    }

    public SoundSettingsPreferences soundPreferences() {
        return isolation.soundPreferences();
    }

    public KeyBindingsPreferences keyBindingsPreferences() {
        return isolation.keyBindingsPreferences();
    }

    public GraphicsSettingsPreferences graphicsPreferences() {
        return isolation.graphicsPreferences();
    }

    public ApplicationSettingsPreferences applicationPreferences() {
        return isolation.applicationPreferences();
    }

    public YesNoContentRepository contentRepository() {
        return isolation.contentRepository();
    }

    public OracleTextService oracleTextService() {
        return oracleTextService;
    }

    public LinkOpenerRecorder linkOpenerRecorder() {
        return isolation.linkOpenerRecorder();
    }

    public RecordingSoundEffects soundEffects() {
        return isolation.soundEffects();
    }

    public RecordingMusicEngine musicEngine() {
        return isolation.musicEngine();
    }

    public ClipboardWriterRecorder clipboardWriter() {
        return clipboardWriter;
    }

    public ExportChooserRecorder exportChooser() {
        return exportChooser;
    }

    public AtomicInteger exitRequests() {
        return isolation.exitRequests();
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
        isolation.restoreLogging();
    }

    public void restoreDataFileProperties() {
        isolation.restoreDataFileProperties();
    }

    public void cleanupIsolatedData() {
        isolation.cleanupIsolatedData();
    }

    public void removeIsolatedPreferences() throws BackingStoreException {
        isolation.removeIsolatedPreferences();
    }

    public void close() throws BackingStoreException {
        restoreLogging();
        restoreDataFileProperties();
        cleanupIsolatedData();
        removeIsolatedPreferences();
    }
}

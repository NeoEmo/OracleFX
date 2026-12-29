package org.fxstudy.oraclefx.utils.uismoke;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.prefs.BackingStoreException;
import javafx.scene.Scene;
import org.fxstudy.oraclefx.controller.TarotController;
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

/**
 * Контекст одного прогона UI-smoke: общая smoke-изоляция
 * ({@link SmokeIsolation}) с каталогом кадров, изолированными Preferences,
 * recorder'ами, временным хранилищем истории/контента/лога и ссылками на
 * сцену/контроллер.
 */
public final class UiSmokeContext {
    private final SmokeIsolation isolation;
    private final AtomicReference<Scene> sceneReference = new AtomicReference<>();
    private final AtomicReference<TarotController> controllerReference = new AtomicReference<>();

    private UiSmokeContext(Path outputDirectory) throws IOException {
        this.isolation = SmokeIsolation.open(
                outputDirectory,
                "oraclefx-ui-smoke-",
                "history-",
                SmokeLogLocation.DATA_DIRECTORY
        );
    }

    public static UiSmokeContext open(Path outputDirectory) throws IOException {
        return new UiSmokeContext(outputDirectory);
    }

    public Path outputDirectory() {
        return isolation.outputDirectory();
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

    public LinkOpenerRecorder linkOpenerRecorder() {
        return isolation.linkOpenerRecorder();
    }

    public RecordingSoundEffects soundEffects() {
        return isolation.soundEffects();
    }

    public RecordingMusicEngine musicEngine() {
        return isolation.musicEngine();
    }

    public AtomicInteger exitRequests() {
        return isolation.exitRequests();
    }

    public AtomicReference<Scene> sceneReference() {
        return sceneReference;
    }

    public AtomicReference<TarotController> controllerReference() {
        return controllerReference;
    }

    public Path contentFile() {
        return isolation.contentFile();
    }

    public YesNoContentRepository contentRepository() {
        return isolation.contentRepository();
    }

    public Path logFile() {
        return isolation.logFile();
    }

    public void restoreHistoryFileProperty() {
        isolation.restoreHistoryFileProperty();
    }

    public void restoreContentFileProperty() {
        isolation.restoreContentFileProperty();
    }

    public void restoreLogging() {
        isolation.restoreLogging();
    }

    public void deleteIsolatedHistoryDirectory() {
        isolation.cleanupIsolatedData();
    }

    public void removeIsolatedPreferences() throws BackingStoreException {
        isolation.removeIsolatedPreferences();
    }

    public static void deleteRecursively(Path root) {
        SmokeIsolation.deleteRecursively(root);
    }
}

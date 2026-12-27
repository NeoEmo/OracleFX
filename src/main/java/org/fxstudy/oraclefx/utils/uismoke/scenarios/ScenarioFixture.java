package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.scene.Scene;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.utils.LinkOpenerRecorder;
import org.fxstudy.oraclefx.utils.RecordingSoundEffects;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeContext;

/**
 * Общий fixture одного прогона сценариев UI-smoke: главная сцена, контроллер, каталог кадров,
 * локализованные сообщения, детерминированный сервис Оракула и изолированный контекст harness.
 * Группы сценариев получают fixture композицией, без наследования.
 */
public record ScenarioFixture(
        Scene scene,
        TarotController controller,
        Path outputDirectory,
        Messages russian,
        Messages english,
        OracleTextService oracleService,
        UiSmokeContext context
) {
    public InterfaceLanguagePreferences languagePreferences() {
        return context.languagePreferences();
    }

    public SoundSettingsPreferences soundPreferences() {
        return context.soundPreferences();
    }

    public KeyBindingsPreferences keyBindingsPreferences() {
        return context.keyBindingsPreferences();
    }

    public GraphicsSettingsPreferences graphicsPreferences() {
        return context.graphicsPreferences();
    }

    public ApplicationSettingsPreferences applicationPreferences() {
        return context.applicationPreferences();
    }

    public Path contentFile() {
        return context.contentFile();
    }

    public LinkOpenerRecorder linkOpenerRecorder() {
        return context.linkOpenerRecorder();
    }

    public RecordingSoundEffects soundEffects() {
        return context.soundEffects();
    }

    public AtomicInteger exitRequests() {
        return context.exitRequests();
    }
}

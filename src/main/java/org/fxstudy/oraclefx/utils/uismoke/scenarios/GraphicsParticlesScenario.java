package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.nio.file.Path;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import org.fxstudy.oraclefx.controller.SettingsTab;
import org.fxstudy.oraclefx.controller.SettingsWindow;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettings;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * Группа сценариев UI-smoke.
 */
public final class GraphicsParticlesScenario {
    private static void runGraphicsParticlesFlow(
            Scene scene,
            TarotController controller,
            Messages russian,
            Messages english,
            GraphicsSettingsPreferences isolatedGraphicsPreferences,
            Path outputDirectory
    ) throws Exception {
        UiSmokeAssert.assertEquals(
                GraphicsSettings.defaults(),
                isolatedGraphicsPreferences.load(),
                "настройки графики по умолчанию в изолированном хранилище"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    GraphicsSettings.defaults(),
                    controller.graphicsSettings(),
                    "графика по умолчанию"
            );
            UiSmokeAssert.assertEquals(
                    true,
                    controller.oracle.isParticlesEnabled(),
                    "частицы Оракула включены по умолчанию"
            );
            UiSmokeAssert.assertEquals(
                    true,
                    controller.tarot.isParticlesEnabled(),
                    "частицы карт включены по умолчанию"
            );
            return null;
        });

        ScenarioSupport.openSettingsWindowViaMenu(controller);
        WritableImage[] disabledFrames = new WritableImage[2];
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.GRAPHICS);
            settingsWindow.scene().getRoot().applyCss();
            settingsWindow.scene().getRoot().layout();
            CheckBox particlesToggle =
                    ScenarioSupport.settingsCheckBoxInFx(controller, ScenarioSupport.PARTICLES_TOGGLE_ID);
            UiSmokeAssert.assertEquals(
                    russian.particlesLabel(),
                    particlesToggle.getText(),
                    "русская подпись тумблера частиц"
            );
            UiSmokeAssert.assertEquals(true, particlesToggle.isSelected(), "тумблер частиц включён по умолчанию");
            disabledFrames[0] = scene.snapshot(null);
            particlesToggle.fire();
            UiSmokeAssert.assertEquals(false, particlesToggle.isSelected(), "тумблер частиц снят");
            disabledFrames[1] = scene.snapshot(null);
            return null;
        });
        FxDriver.save(disabledFrames[0], outputDirectory.resolve("15-particles-enabled.png"));
        FxDriver.save(disabledFrames[1], outputDirectory.resolve("15-particles-disabled.png"));
        UiSmokeAssert.assertHasContent(disabledFrames[0], "сцена с включёнными частицами");
        UiSmokeAssert.assertHasContent(disabledFrames[1], "сцена с выключенными частицами");
        UiSmokeAssert.assertFramesDiffer(disabledFrames[0], disabledFrames[1], "отключение частиц меняет кадр");
        UiSmokeAssert.assertEquals(
                GraphicsSettings.defaults().withParticlesEnabled(false),
                isolatedGraphicsPreferences.load(),
                "выключение частиц сохранено в изолированном хранилище"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    GraphicsSettings.defaults().withParticlesEnabled(false),
                    controller.graphicsSettings(),
                    "выключение частиц применено сразу"
            );
            UiSmokeAssert.assertEquals(false, controller.oracle.isParticlesEnabled(), "частицы Оракула выключены сразу");
            UiSmokeAssert.assertEquals(false, controller.tarot.isParticlesEnabled(), "искры карт выключены сразу");
            UiSmokeAssert.assertEquals(true, controller.settingsWindow().isShowing(), "окно настроек осталось открытым");
            return null;
        });

        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
            CheckBox particlesToggle =
                    ScenarioSupport.settingsCheckBoxInFx(controller, ScenarioSupport.PARTICLES_TOGGLE_ID);
            UiSmokeAssert.assertEquals(english.particlesLabel(), particlesToggle.getText(), "английская подпись частиц");
            UiSmokeAssert.assertEquals(false, particlesToggle.isSelected(), "смена языка не сбросила тумблер частиц");
            return null;
        });
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.GRAPHICS);
            CheckBox particlesToggle =
                    ScenarioSupport.settingsCheckBoxInFx(controller, ScenarioSupport.PARTICLES_TOGGLE_ID);
            UiSmokeAssert.assertEquals(
                    russian.particlesLabel(),
                    particlesToggle.getText(),
                    "русская подпись частиц после смены языка"
            );
            UiSmokeAssert.assertEquals(false, particlesToggle.isSelected(), "возврат языка не сбросил тумблер частиц");
            return null;
        });

        WritableImage[] restoredFrames = new WritableImage[2];
        FxDriver.onFxThread(() -> {
            CheckBox particlesToggle =
                    ScenarioSupport.settingsCheckBoxInFx(controller, ScenarioSupport.PARTICLES_TOGGLE_ID);
            restoredFrames[0] = scene.snapshot(null);
            particlesToggle.fire();
            UiSmokeAssert.assertEquals(true, particlesToggle.isSelected(), "тумблер частиц включён повторно");
            restoredFrames[1] = scene.snapshot(null);
            return null;
        });
        FxDriver.save(restoredFrames[1], outputDirectory.resolve("15-particles-enabled-again.png"));
        UiSmokeAssert.assertFramesDiffer(restoredFrames[0], restoredFrames[1], "возврат частиц меняет кадр");
        UiSmokeAssert.assertEquals(
                GraphicsSettings.defaults(),
                isolatedGraphicsPreferences.load(),
                "возврат частиц сохранён в изолированном хранилище"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    GraphicsSettings.defaults(),
                    controller.graphicsSettings(),
                    "частицы снова включены"
            );
            UiSmokeAssert.assertEquals(true, controller.oracle.isParticlesEnabled(), "частицы Оракула вернулись");
            UiSmokeAssert.assertEquals(true, controller.tarot.isParticlesEnabled(), "искры карт вернулись");
            return null;
        });

        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто после сценария частиц",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.restoreDefaultWindowSize(scene);
    }

    public static void run(ScenarioFixture fixture) throws Exception {
        runGraphicsParticlesFlow(
                fixture.scene(),
                fixture.controller(),
                fixture.russian(),
                fixture.english(),
                fixture.graphicsPreferences(),
                fixture.outputDirectory()
        );
    }

    private GraphicsParticlesScenario() {
    }
}

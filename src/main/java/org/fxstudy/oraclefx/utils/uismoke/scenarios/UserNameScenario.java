package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.stage.Modality;
import javafx.stage.StageStyle;
import javafx.stage.WindowEvent;
import org.fxstudy.oraclefx.controller.SettingsTab;
import org.fxstudy.oraclefx.controller.SettingsWindow;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.controller.UserNameSetupWindow;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * Сценарии UI-smoke для имени пользователя: обязательное окно знакомства при
 * первом запуске, валидация, изменение в настройках, смена языка и подстановка
 * в приветствие и ответ на вопрос.
 */
public final class UserNameScenario {
    private static final String SETTINGS_EDIT_USER_NAME = "Мария";

    private UserNameScenario() {
    }

    public static void runFirstRun(ScenarioFixture fixture) throws Exception {
        Scene scene = fixture.scene();
        TarotController controller = fixture.controller();
        Messages russian = fixture.russian();
        FxDriver.waitUntil(
                "обязательное окно знакомства показано при первом запуске",
                () -> FxDriver.onFxThread(() -> controller.userNameSetupWindow() != null
                && controller.userNameSetupWindow().isShowing()),
                FxDriver.STARTUP_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            UserNameSetupWindow setupWindow = controller.userNameSetupWindow();
            UiSmokeAssert.assertEquals(
                    Modality.WINDOW_MODAL,
                    setupWindow.stage().getModality(),
                    "модальность окна знакомства"
            );
            UiSmokeAssert.assertEquals(
                    StageStyle.TRANSPARENT,
                    setupWindow.stage().getStyle(),
                    "окно знакомства без системной обёртки"
            );
            UiSmokeAssert.assertEquals(
                    scene.getWindow(),
                    setupWindow.stage().getOwner(),
                    "владелец окна знакомства — главное окно"
            );
            UiSmokeAssert.assertEquals(
                    russian.userNameWindowTitle(),
                    setupWindow.findNodeById(UserNameSetupWindow.HEADER_ID) instanceof Label header ? header.getText() : null,
                    "заголовок окна знакомства"
            );
            UiSmokeAssert.assertEquals(
                    russian.userNameHeading(),
                    ((Label) setupWindow.findNodeById(UserNameSetupWindow.HEADING_ID)).getText(),
                    "заголовок-вопрос окна знакомства"
            );
            UiSmokeAssert.assertEquals(
                    russian.userNameIntro(),
                    ((Label) setupWindow.findNodeById(UserNameSetupWindow.INTRO_ID)).getText(),
                    "пояснение окна знакомства"
            );
            UiSmokeAssert.assertEquals(
                    russian.userNameConfirmLabel(),
                    setupWindow.confirmButton().getText(),
                    "кнопка подтверждения имени"
            );
            UiSmokeAssert.assertEquals(
                    russian.userNamePlaceholder(),
                    setupWindow.userNameField().getPromptText(),
                    "подсказка поля имени"
            );
            setupWindow.stage().fireEvent(new WindowEvent(setupWindow.stage(), WindowEvent.WINDOW_CLOSE_REQUEST));
            return null;
        });
        UiSmokeAssert.assertEquals(
                true,
                FxDriver.onFxThread(() -> controller.userNameSetupWindow().isShowing()),
                "окно знакомства не закрывается запросом закрытия без имени"
        );
        FxDriver.onFxThread(() -> {
            UserNameSetupWindow setupWindow = controller.userNameSetupWindow();
            setupWindow.userNameField().setText("   ");
            setupWindow.confirmButton().fire();
            return null;
        });
        assertUserNameErrorInFx(controller, russian, "пустое имя в окне знакомства");
        UiSmokeAssert.assertEquals(
                true,
                FxDriver.onFxThread(() -> controller.userNameSetupWindow().isShowing()),
                "окно знакомства остаётся открытым при пустом имени"
        );
        UiSmokeAssert.assertEquals(
                Optional.empty(),
                fixture.applicationPreferences().load().userName(),
                "пустое имя не сохранено"
        );
        FxDriver.onFxThread(() -> {
            UserNameSetupWindow setupWindow = controller.userNameSetupWindow();
            setupWindow.userNameField().setText("x".repeat(33));
            setupWindow.confirmButton().fire();
            return null;
        });
        assertUserNameErrorInFx(controller, russian, "слишком длинное имя в окне знакомства");
        UiSmokeAssert.assertEquals(
                Optional.empty(),
                fixture.applicationPreferences().load().userName(),
                "слишком длинное имя не сохранено"
        );
        WritableImage setupFrame = FxDriver.onFxThread(() -> controller.userNameSetupWindow().scene().snapshot(null));
        FxDriver.save(setupFrame, fixture.outputDirectory().resolve("00-user-name-setup.png"));
        UiSmokeAssert.assertHasContent(setupFrame, "окно знакомства с ошибкой валидации");
        FxDriver.onFxThread(() -> {
            UserNameSetupWindow setupWindow = controller.userNameSetupWindow();
            setupWindow.userNameField().setText("  " + ScenarioSupport.SMOKE_USER_NAME + "  ");
            setupWindow.confirmButton().fire();
            return null;
        });
        FxDriver.waitUntil(
                "окно знакомства закрыто после ввода имени",
                () -> FxDriver.onFxThread(() -> !controller.userNameSetupWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                Optional.of(ScenarioSupport.SMOKE_USER_NAME),
                FxDriver.onFxThread(() -> controller.applicationSettings().userName()),
                "имя применено в настройках приложения"
        );
        UiSmokeAssert.assertEquals(
                Optional.of(ScenarioSupport.SMOKE_USER_NAME),
                fixture.applicationPreferences().load().userName(),
                "имя сохранено в изолированном хранилище"
        );
        OracleTextVariants oracleText = fixture.oracleService().variants(InterfaceLanguage.RU);
        List<String> expectedWelcome = ScenarioSupport.personalizedVariants(russian, oracleText.welcome());
        FxDriver.waitUntil(
                "приветствие Оракула обращается к пользователю по имени",
                () -> FxDriver.onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    return expectedWelcome.contains(chatText)
                    && chatText.contains(ScenarioSupport.SMOKE_USER_NAME)
                    && !chatText.contains("{name}");
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    public static void runSettingsEdit(ScenarioFixture fixture) throws Exception {
        Scene scene = fixture.scene();
        TarotController controller = fixture.controller();
        Messages russian = fixture.russian();
        Messages english = fixture.english();
        ScenarioSupport.openSettingsWindowViaMenu(controller);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.APPLICATION);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            UiSmokeAssert.assertEquals(
                    russian.settingsUserNameLabel(),
                    ScenarioSupport.labelInFx(controller, SettingsWindow.USER_NAME_CAPTION_ID).getText(),
                    "подпись имени пользователя в настройках"
            );
            TextField userNameField = settingsUserNameFieldInFx(controller);
            UiSmokeAssert.assertEquals(
                    ScenarioSupport.SMOKE_USER_NAME,
                    userNameField.getText(),
                    "поле имени показывает сохранённое имя"
            );
            return null;
        });
        FxDriver.onFxThread(() -> {
            TextField userNameField = settingsUserNameFieldInFx(controller);
            userNameField.setText("   ");
            userNameField.fireEvent(new ActionEvent());
            return null;
        });
        FxDriver.onFxThread(() -> {
            Label errorLabel = ScenarioSupport.labelInFx(controller, SettingsWindow.USER_NAME_ERROR_ID);
            UiSmokeAssert.assertEquals(true, errorLabel.isVisible(), "ошибка пустого имени в настройках видна");
            UiSmokeAssert.assertEquals(
                    russian.userNameError(),
                    errorLabel.getText(),
                    "текст ошибки пустого имени в настройках"
            );
            return null;
        });
        UiSmokeAssert.assertEquals(
                Optional.of(ScenarioSupport.SMOKE_USER_NAME),
                fixture.applicationPreferences().load().userName(),
                "пустое имя из настроек не сохранилось"
        );
        FxDriver.onFxThread(() -> {
            TextField userNameField = settingsUserNameFieldInFx(controller);
            userNameField.setText("  " + SETTINGS_EDIT_USER_NAME + "  ");
            userNameField.fireEvent(new ActionEvent());
            return null;
        });
        UiSmokeAssert.assertEquals(
                Optional.of(SETTINGS_EDIT_USER_NAME),
                FxDriver.onFxThread(() -> controller.applicationSettings().userName()),
                "новое имя применено сразу"
        );
        UiSmokeAssert.assertEquals(
                Optional.of(SETTINGS_EDIT_USER_NAME),
                fixture.applicationPreferences().load().userName(),
                "новое имя сохранено сразу"
        );
        FxDriver.onFxThread(() -> {
            TextField userNameField = settingsUserNameFieldInFx(controller);
            UiSmokeAssert.assertEquals(
                    SETTINGS_EDIT_USER_NAME,
                    userNameField.getText(),
                    "поле имени обрезало пробелы и сохранило имя"
            );
            Label errorLabel = ScenarioSupport.labelInFx(controller, SettingsWindow.USER_NAME_ERROR_ID);
            UiSmokeAssert.assertEquals(false, errorLabel.isVisible(), "ошибка имени скрыта после сохранения");
            return null;
        });
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.APPLICATION);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            UiSmokeAssert.assertEquals(
                    english.settingsUserNameLabel(),
                    ScenarioSupport.labelInFx(controller, SettingsWindow.USER_NAME_CAPTION_ID).getText(),
                    "английская подпись имени пользователя"
            );
            UiSmokeAssert.assertEquals(
                    SETTINGS_EDIT_USER_NAME,
                    settingsUserNameFieldInFx(controller).getText(),
                    "смена языка сохранила имя в поле"
            );
            return null;
        });
        UiSmokeAssert.assertEquals(
                Optional.of(SETTINGS_EDIT_USER_NAME),
                fixture.applicationPreferences().load().userName(),
                "смена языка не изменила сохранённое имя"
        );
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        FxDriver.onFxThread(() -> {
            SettingsWindow settingsWindow = controller.settingsWindow();
            settingsWindow.selectTab(SettingsTab.APPLICATION);
            FxDriver.forceSettingsLayoutInFx(settingsWindow);
            UiSmokeAssert.assertEquals(
                    russian.settingsUserNameLabel(),
                    ScenarioSupport.labelInFx(controller, SettingsWindow.USER_NAME_CAPTION_ID).getText(),
                    "русская подпись имени пользователя после возврата языка"
            );
            UiSmokeAssert.assertEquals(
                    SETTINGS_EDIT_USER_NAME,
                    settingsUserNameFieldInFx(controller).getText(),
                    "возврат языка сохранил имя в поле"
            );
            TextField userNameField = settingsUserNameFieldInFx(controller);
            userNameField.setText("  " + ScenarioSupport.SMOKE_USER_NAME + "  ");
            userNameField.fireEvent(new ActionEvent());
            return null;
        });
        UiSmokeAssert.assertEquals(
                Optional.of(ScenarioSupport.SMOKE_USER_NAME),
                fixture.applicationPreferences().load().userName(),
                "имя восстановлено в настройках"
        );
        UiSmokeAssert.assertEquals(
                Optional.of(ScenarioSupport.SMOKE_USER_NAME),
                FxDriver.onFxThread(() -> controller.applicationSettings().userName()),
                "имя восстановлено в контроллере"
        );
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    ScenarioSupport.SMOKE_USER_NAME,
                    settingsUserNameFieldInFx(controller).getText(),
                    "поле имени показывает восстановленное имя"
            );
            return null;
        });
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто после изменения имени",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.RU,
                fixture.languagePreferences().load(),
                "изменение имени не сбросило русский язык"
        );
        UiSmokeAssert.assertEquals(
                Optional.of(ScenarioSupport.SMOKE_USER_NAME),
                fixture.applicationPreferences().load().userName(),
                "изменение имени сохранилось в изолированном хранилище"
        );
        FxDriver.checkUncaughtError();
        if (controller.questionField == null) {
            throw new IllegalStateException("Поле вопроса отсутствует после изменения имени");
        }
        FxDriver.forceLayout(scene);
    }

    private static void assertUserNameErrorInFx(TarotController controller, Messages messages, String description)
            throws Exception {
        FxDriver.onFxThread(() -> {
            UserNameSetupWindow setupWindow = controller.userNameSetupWindow();
            UiSmokeAssert.assertEquals(true, setupWindow.isShowing(), description + ": окно остаётся открытым");
            UiSmokeAssert.assertEquals(true, setupWindow.errorLabel().isVisible(), description + ": ошибка видна");
            UiSmokeAssert.assertEquals(
                    messages.userNameError(),
                    setupWindow.errorLabel().getText(),
                    description + ": текст ошибки"
            );
            return null;
        });
    }

    private static TextField settingsUserNameFieldInFx(TarotController controller) {
        Node node = ScenarioSupport.settingsNodeInFx(controller, SettingsWindow.USER_NAME_FIELD_ID);
        if (!(node instanceof TextField textField)) {
            throw new IllegalStateException("Поле имени в настройках должно быть TextField");
        }
        return textField;
    }
}

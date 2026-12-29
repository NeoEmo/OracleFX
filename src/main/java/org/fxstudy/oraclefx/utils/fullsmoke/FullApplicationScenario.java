package org.fxstudy.oraclefx.utils.fullsmoke;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.WindowEvent;
import org.fxstudy.oraclefx.controller.HistoryWindow;
import org.fxstudy.oraclefx.controller.SettingsTab;
import org.fxstudy.oraclefx.controller.SettingsWindow;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.controller.UserNameSetupWindow;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryEntry;
import org.fxstudy.oraclefx.logic.service.history.ReadingKind;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettings;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBinding;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBindings;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.fxstudy.oraclefx.logic.service.settings.WindowMode;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;
import org.fxstudy.oraclefx.utils.uismoke.scenarios.ScenarioSupport;

/**
 * Сквозной сценарий полного прохождения приложения в одном запуске:
 * первый запуск и окно имени, меню и ссылки, все вкладки настроек, четыре
 * слота гаданий (дневное на обеих колодах, три карты, «Да или Нет»), вопрос,
 * история, копирование/экспорт, смена языка, сброс колоды, магические кнопки и
 * клавиатура. Сценарий не использует хрупкие снимки сцены и пишет в лог только
 * production-код; после прогона {@link FullSmokeLogValidator} проверяет лог.
 */
public final class FullApplicationScenario {
    public static final String USER_NAME = "ТайныйПользователь7731";
    public static final String CHANGED_USER_NAME = "НовоеИмя7731";
    public static final String QUESTION = "СекретныйВопрос-7731: исполнится ли желание?";
    private static final int ONE_CARD_COUNT = 1;
    private static final int THREE_CARD_COUNT = 3;
    private static final int READING_SLOT_COUNT = 4;
    private static final int YES_NO_SLOT = 3;
    private static final int MAGIC_MAIN_TARGET_COUNT = 7;

    private FullApplicationScenario() {
    }

    public static void run(FullSmokeContext context, FullSmokeEvidence evidence) throws Exception {
        Stage stage = context.stageReference().get();
        Scene scene = context.sceneReference().get();
        TarotController controller = context.controllerReference().get();
        OracleTextService oracleService = context.oracleTextService();
        OracleTextVariants russianOracle = oracleService.variants(InterfaceLanguage.RU);
        Messages russian = new Messages(InterfaceLanguage.RU, Optional.of(USER_NAME));
        evidence.addUserName(USER_NAME);
        evidence.addUserName(CHANGED_USER_NAME);
        evidence.addQuestion(QUESTION);

        FxDriver.waitUntil(
                "главное окно и первое окно знакомства показаны",
                () -> FxDriver.onFxThread(() -> stage.isShowing()
                && controller.userNameSetupWindow() != null
                && controller.userNameSetupWindow().isShowing()),
                FxDriver.STARTUP_TIMEOUT_MS
        );
        completeUserNameSetup(controller, russian, russianOracle);
        verifyMenuAndLinks(context, scene, controller);
        configureSettingsTabs(context, scene, controller, russian, evidence);
        runAllReadingButtonsAndQuestion(context, scene, controller, russianOracle, russian, evidence);
        verifyHistoryWindowAndClear(context, controller, russian);
        verifyMagicButtonsAndKeyboard(context, scene, controller, russian);
        verifyExitMenuAction(context, controller);
        FxDriver.checkUncaughtError();
    }

    private static void completeUserNameSetup(
            TarotController controller,
            Messages russian,
            OracleTextVariants russianOracle
    ) throws Exception {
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
                    russian.userNameWindowTitle(),
                    ((Label) setupWindow.findNodeById(UserNameSetupWindow.HEADER_ID)).getText(),
                    "заголовок окна знакомства"
            );
            setupWindow.stage().fireEvent(new WindowEvent(setupWindow.stage(), WindowEvent.WINDOW_CLOSE_REQUEST));
            return null;
        });
        UiSmokeAssert.assertEquals(
                true,
                FxDriver.onFxThread(() -> controller.userNameSetupWindow().isShowing()),
                "окно знакомства не закрывается запросом закрытия ОС"
        );
        FxDriver.onFxThread(() -> {
            UserNameSetupWindow setupWindow = controller.userNameSetupWindow();
            setupWindow.userNameField().setText("   ");
            setupWindow.confirmButton().fire();
            return null;
        });
        FxDriver.onFxThread(() -> {
            UserNameSetupWindow setupWindow = controller.userNameSetupWindow();
            UiSmokeAssert.assertEquals(true, setupWindow.errorLabel().isVisible(), "ошибка пустого имени видна");
            UiSmokeAssert.assertEquals(
                    russian.userNameError(),
                    setupWindow.errorLabel().getText(),
                    "текст ошибки пустого имени"
            );
            return null;
        });
        UiSmokeAssert.assertEquals(
                Optional.empty(),
                FxDriver.onFxThread(() -> controller.applicationSettings().userName()),
                "пустое имя не сохранено"
        );
        FxDriver.onFxThread(() -> {
            UserNameSetupWindow setupWindow = controller.userNameSetupWindow();
            setupWindow.userNameField().setText("  " + USER_NAME + "  ");
            setupWindow.confirmButton().fire();
            return null;
        });
        FxDriver.waitUntil(
                "окно знакомства закрыто после ввода имени",
                () -> FxDriver.onFxThread(() -> !controller.userNameSetupWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                Optional.of(USER_NAME),
                FxDriver.onFxThread(() -> controller.applicationSettings().userName()),
                "имя применено после окна знакомства"
        );
        List<String> expectedWelcome = ScenarioSupport.personalizedVariants(russian, russianOracle.welcome());
        FxDriver.waitUntil(
                "приветствие Оракула обращается к пользователю по имени",
                () -> FxDriver.onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    return expectedWelcome.contains(chatText)
                    && chatText.contains(USER_NAME)
                    && !chatText.contains("{name}");
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertText(
                russian.menuButtonLabel(),
                FxDriver.onFxThread(() -> controller.settingsMenu.getText()),
                "русская подпись кнопки меню"
        );
    }

    private static void verifyMenuAndLinks(FullSmokeContext context, Scene scene, TarotController controller)
            throws Exception {
        ScenarioSupport.openAppMenu(controller);
        UiSmokeAssert.assertEquals(
                true,
                FxDriver.onFxThread(() -> controller.appMenu().isOpen()),
                "меню открыто кликом"
        );
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "меню закрыто по ESC",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "меню открыто по ESC в главном окне",
                () -> FxDriver.onFxThread(() -> controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        ScenarioSupport.openAppMenu(controller);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.appMenuButtonInFx(
                    controller,
                    ScenarioSupport.LINK_ITEM_ID_PREFIX + ExternalLink.GITHUB.code()
            ).fire();
            return null;
        });
        FxDriver.waitUntil(
                "меню закрыто после перехода по ссылке",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                List.of(ExternalLink.GITHUB.url()),
                context.linkOpenerRecorder().openedLocations(),
                "opener получил точный URL ссылки GitHub"
        );
    }

    private static void configureSettingsTabs(
            FullSmokeContext context,
            Scene scene,
            TarotController controller,
            Messages russian,
            FullSmokeEvidence evidence
    ) throws Exception {
        ScenarioSupport.openSettingsWindowViaMenu(controller);
        configureSoundTab(context, controller);
        configureGraphicsTab(context, controller);
        configureControlsTab(context, controller);
        configureApplicationTab(context, scene, controller, russian, evidence);
        closeSettings(controller);
    }

    private static void configureSoundTab(FullSmokeContext context, TarotController controller) throws Exception {
        selectSettingsTab(controller, SettingsTab.SOUND);
        FxDriver.onFxThread(() -> {
            ScenarioSupport
                .settingsRadioButtonInFx(
                        controller,
                        ScenarioSupport.THEME_ITEM_ID_PREFIX + MusicTheme.FORTUNE_TELLERS_CHAMBER.code()
                )
                .fire();
            return null;
        });
        ScenarioSupport.setMusicVolume(controller, 55);
        ScenarioSupport.setSfxVolume(controller, 45);
        ScenarioSupport.toggleMute(controller);
        String expectedAfterMute =
                FxDriver.onFxThread(() -> new SoundSettings(55, 45, true, MusicTheme.FORTUNE_TELLERS_CHAMBER)
            .toString());
        UiSmokeAssert.assertEquals(
                true,
                FxDriver.onFxThread(() -> context.soundPreferences().load().muted()),
                "mute сохранён: " + expectedAfterMute
        );
        ScenarioSupport.toggleMute(controller);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsCheckBoxInFx(controller, ScenarioSupport.ORACLE_SPEECH_ITEM_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                false,
                FxDriver.onFxThread(() -> context.soundPreferences().load().oracleSpeechEnabled()),
                "выключение речи Оракула сохранено"
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsCheckBoxInFx(controller, ScenarioSupport.ORACLE_SPEECH_ITEM_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                new SoundSettings(55, 45, false, MusicTheme.FORTUNE_TELLERS_CHAMBER),
                FxDriver.onFxThread(() -> context.soundPreferences().load()),
                "итоговые настройки звука сохранены"
        );
    }

    private static void configureGraphicsTab(FullSmokeContext context, TarotController controller) throws Exception {
        selectSettingsTab(controller, SettingsTab.GRAPHICS);
        toggleGraphics(controller, SettingsWindow.PARTICLES_TOGGLE_ID, "частицы");
        toggleGraphics(controller, SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID, "анимации карт");
        toggleGraphics(controller, SettingsWindow.ORACLE_ANIMATIONS_TOGGLE_ID, "анимация Оракула");
        toggleGraphics(controller, SettingsWindow.MAGIC_BUTTON_FLOAT_TOGGLE_ID, "левитация магических кнопок");
        toggleGraphics(controller, SettingsWindow.SMOOTH_SCROLL_TOGGLE_ID, "плавная прокрутка");
        toggleGraphics(controller, SettingsWindow.INTERACTIVE_OBJECTS_TOGGLE_ID, "интерактивные объекты");
        toggleGraphics(controller, SettingsWindow.BACKGROUND_EVENTS_TOGGLE_ID, "фоновые события");
        GraphicsSettings expected = FxDriver.onFxThread(() -> controller.graphicsSettings());
        UiSmokeAssert.assertEquals(false, expected.particlesEnabled(), "частицы выключены");
        UiSmokeAssert.assertEquals(false, expected.cardAnimationsEnabled(), "анимации карт выключены");
        UiSmokeAssert.assertEquals(false, expected.oracleAnimationsEnabled(), "анимация Оракула выключена");
        UiSmokeAssert.assertEquals(false, expected.magicButtonFloatEnabled(), "левитация выключена");
        UiSmokeAssert.assertEquals(false, expected.smoothScrollEnabled(), "плавная прокрутка выключена");
        UiSmokeAssert.assertEquals(false, expected.interactiveObjectsEnabled(), "интерактивные объекты выключены");
        UiSmokeAssert.assertEquals(false, expected.backgroundEventsEnabled(), "фоновые события выключены");

        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_DETAILED_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                OracleVariant.DETAILED,
                FxDriver.onFxThread(() -> context.graphicsPreferences().load().oracleVariant()),
                "детальный вариант Оракула сохранён"
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_FAST_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                OracleVariant.FAST,
                FxDriver.onFxThread(() -> context.graphicsPreferences().load().oracleVariant()),
                "быстрый вариант Оракула сохранён"
        );

        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsRadioButtonInFx(controller, SettingsWindow.WINDOW_MODE_1280X720_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                WindowMode.WINDOW_1280x720,
                FxDriver.onFxThread(() -> context.graphicsPreferences().load().windowMode()),
                "режим окна 1280x720 сохранён"
        );
        FxDriver.waitUntil(
                "окно применило режим 1280x720",
                () -> FxDriver.onFxThread(() -> {
                    Stage stage = context.stageReference().get();
                    return !stage.isMaximized();
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );

        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                false,
                FxDriver.onFxThread(() -> context.graphicsPreferences().load().magicButtonsVisible()),
                "магические кнопки скрыты"
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                true,
                FxDriver.onFxThread(() -> context.graphicsPreferences().load().magicButtonsVisible()),
                "магические кнопки возвращены"
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID).setValue(125.0);
            return null;
        });
        UiSmokeAssert.assertEquals(
                125,
                FxDriver.onFxThread(() -> context.graphicsPreferences().load().magicButtonsSizePercent()),
                "размер магических кнопок 125% сохранён"
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.sliderInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_SLIDER_ID).setValue(100.0);
            return null;
        });
        UiSmokeAssert.assertEquals(
                100,
                FxDriver.onFxThread(() -> context.graphicsPreferences().load().magicButtonsSizePercent()),
                "размер магических кнопок 100% восстановлен"
        );
    }

    private static void toggleGraphics(TarotController controller, String toggleId, String description) throws Exception {
        FxDriver.onFxThread(() -> {
            CheckBox checkBox = ScenarioSupport.settingsCheckBoxInFx(controller, toggleId);
            checkBox.fire();
            UiSmokeAssert.assertEquals(false, checkBox.isSelected(), description + " выключены");
            return null;
        });
    }

    private static void configureControlsTab(FullSmokeContext context, TarotController controller) throws Exception {
        selectSettingsTab(controller, SettingsTab.CONTROLS);
        ScenarioSupport.startKeyBindingCapture(controller, KeyBindingAction.MAGIC_SLOT_1);
        ScenarioSupport.pressSettingsKey(controller, KeyCode.Q);
        UiSmokeAssert.assertEquals(
                Optional.of(KeyCode.Q),
                FxDriver.onFxThread(() -> controller.keyBindings().keyFor(KeyBindingAction.MAGIC_SLOT_1)),
                "клавиша магического слота переназначена"
        );
        UiSmokeAssert.assertEquals(
                Optional.of(KeyCode.Q),
                FxDriver.onFxThread(() -> context
                    .keyBindingsPreferences()
                    .load()
                    .keyFor(KeyBindingAction.MAGIC_SLOT_1)),
                "переназначенная клавиша сохранена"
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                KeyBindings.defaults(),
                FxDriver.onFxThread(() -> context.keyBindingsPreferences().load()),
                "раскладка клавиш сброшена к значениям по умолчанию"
        );
    }

    private static void configureApplicationTab(
            FullSmokeContext context,
            Scene scene,
            TarotController controller,
            Messages russian,
            FullSmokeEvidence evidence
    ) throws Exception {
        selectSettingsTab(controller, SettingsTab.APPLICATION);
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.EN,
                FxDriver.onFxThread(() -> context.languagePreferences().load()),
                "английский язык сохранён"
        );
        UiSmokeAssert.assertEquals(
                new Messages(InterfaceLanguage.EN, Optional.of(USER_NAME)).menuButtonLabel(),
                FxDriver.onFxThread(() -> controller.settingsMenu.getText()),
                "интерфейс переключился на английский"
        );
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(
                InterfaceLanguage.RU,
                FxDriver.onFxThread(() -> context.languagePreferences().load()),
                "русский язык сохранён"
        );
        UiSmokeAssert.assertEquals(
                russian.menuButtonLabel(),
                FxDriver.onFxThread(() -> controller.settingsMenu.getText()),
                "интерфейс вернулся на русский"
        );

        FxDriver.onFxThread(() -> {
            ScenarioSupport.sliderInFx(controller, SettingsWindow.TYPING_SPEED_SLIDER_ID).setValue(20.0);
            return null;
        });
        UiSmokeAssert.assertEquals(
                20,
                FxDriver.onFxThread(() -> context.applicationPreferences().load().typingFrameMillis()),
                "скорость печати 20 мс сохранена"
        );
        FxDriver.onFxThread(() -> {
            ScenarioSupport.sliderInFx(controller, SettingsWindow.TYPING_SPEED_SLIDER_ID).setValue(10.0);
            return null;
        });
        UiSmokeAssert.assertEquals(
                10,
                FxDriver.onFxThread(() -> context.applicationPreferences().load().typingFrameMillis()),
                "скорость печати 10 мс сохранена"
        );

        FxDriver.onFxThread(() -> {
            TextField userNameField =
                    (TextField) ScenarioSupport.settingsNodeInFx(controller, SettingsWindow.USER_NAME_FIELD_ID);
            userNameField.setText("  " + CHANGED_USER_NAME + "  ");
            userNameField.fireEvent(new ActionEvent());
            return null;
        });
        UiSmokeAssert.assertEquals(
                Optional.of(CHANGED_USER_NAME),
                FxDriver.onFxThread(() -> context.applicationPreferences().load().userName()),
                "новое имя пользователя сохранено с обрезкой пробелов"
        );
        UiSmokeAssert.assertEquals(
                Optional.of(CHANGED_USER_NAME),
                FxDriver.onFxThread(() -> controller.applicationSettings().userName()),
                "новое имя применено в контроллере"
        );
        evidence.addUserName(CHANGED_USER_NAME);

        ReadingButtonBindings defaults = ReadingButtonBindings.defaults();
        selectDeckSlotValue(controller, 0, DeckKind.MAJOR_ARCANA);
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    true,
                    ScenarioSupport.labelInFx(controller, SettingsWindow.READING_SLOT_MESSAGE_ID).isVisible(),
                    "занятая пара показывает сообщение"
            );
            UiSmokeAssert.assertEquals(
                    defaults,
                    context.applicationPreferences().load().buttonBindings(),
                    "занятая пара не изменила привязки"
            );
            return null;
        });
        selectReadingSlotValue(controller, YES_NO_SLOT, ReadingId.YES_NO);
        ReadingButtonBindings expectedBindings =
                defaults.withBinding(YES_NO_SLOT, new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA));
        UiSmokeAssert.assertEquals(
                expectedBindings,
                FxDriver.onFxThread(() -> context.applicationPreferences().load().buttonBindings()),
                "слот 4 перенастроен на «Да или Нет» со старшими арканами"
        );
        UiSmokeAssert.assertEquals(
                russian.readingButtonLabel(new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA)),
                FxDriver.onFxThread(() -> controller.majorArcanaThreeButton.getText()),
                "подпись кнопки слота 4 обновилась сразу"
        );
        FxDriver.forceLayout(scene);
    }

    private static void selectSettingsTab(TarotController controller, SettingsTab tab) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(tab);
            FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
            return null;
        });
    }

    private static void selectReadingSlotValue(TarotController controller, int slotIndex, ReadingId readingId)
            throws Exception {
        FxDriver.onFxThread(() -> {
            ComboBox<ReadingId> combo =
                    ScenarioSupport.comboBoxInFx(
                            controller,
                            SettingsWindow.READING_SLOT_READING_COMBO_ID_PREFIX + slotIndex
            );
            combo.setValue(readingId);
            combo.fireEvent(new ActionEvent());
            return null;
        });
    }

    private static void selectDeckSlotValue(TarotController controller, int slotIndex, DeckKind deckKind)
            throws Exception {
        FxDriver.onFxThread(() -> {
            ComboBox<DeckKind> combo =
                    ScenarioSupport.comboBoxInFx(
                            controller,
                            SettingsWindow.READING_SLOT_DECK_COMBO_ID_PREFIX + slotIndex
            );
            combo.setValue(deckKind);
            combo.fireEvent(new ActionEvent());
            return null;
        });
    }

    private static void closeSettings(TarotController controller) throws Exception {
        ScenarioSupport.pressSettingsKey(controller, KeyCode.ESCAPE);
        FxDriver.waitUntil(
                "окно настроек закрыто по ESC",
                () -> FxDriver.onFxThread(() -> !controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void runAllReadingButtonsAndQuestion(
            FullSmokeContext context,
            Scene scene,
            TarotController controller,
            OracleTextVariants russianOracle,
            Messages russian,
            FullSmokeEvidence evidence
    ) throws Exception {
        UiSmokeAssert.assertEquals(
                0,
                FxDriver.onFxThread(() -> controller.historyService().size()),
                "история пуста перед гаданиями"
        );

        fireButton(controller, tarot -> tarot.fullDeckOneButton);
        ScenarioSupport.waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        FxDriver.fireSlotClick(scene, controller, 0);
        waitForReadingComplete(controller, russianOracle);
        String dailyFullCards = readText(controller.card);
        String dailyFullPrediction = readText(controller.prediction);
        assertDailyPrediction(dailyFullPrediction, russian, "дневное гадание на полной колоде");
        assertCounter(scene, russian, DeckKind.FULL, 77, "счётчик после дневного гадания на полной колоде");
        assertHistory(controller, 1, Optional.of(ReadingId.DAILY), "дневное гадание на полной колоде");
        assertActiveDeck(context, controller, DeckKind.FULL, "активная колода после дневного гадания на полной");
        evidence.addReading(dailyFullCards, dailyFullPrediction);

        fireButton(controller, tarot -> tarot.majorArcanaOneButton);
        ScenarioSupport.waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        assertCounter(scene, russian, DeckKind.MAJOR_ARCANA, 22, "счётчик старших арканов до выбора карты");
        assertActiveDeck(context, controller, DeckKind.MAJOR_ARCANA, "старт дневного гадания на старших арканах");
        FxDriver.fireSlotClick(scene, controller, 0);
        waitForReadingComplete(controller, russianOracle);
        String dailyMajorCards = readText(controller.card);
        String dailyMajorPrediction = readText(controller.prediction);
        assertDailyPrediction(dailyMajorPrediction, russian, "дневное гадание на старших арканах");
        assertCounter(scene, russian, DeckKind.MAJOR_ARCANA, 21, "счётчик после дневного гадания на старших арканах");
        assertHistory(controller, 2, Optional.of(ReadingId.DAILY), "дневное гадание на старших арканах");
        evidence.addReading(dailyMajorCards, dailyMajorPrediction);

        fireButton(controller, tarot -> tarot.fullDeckThreeButton);
        ScenarioSupport.waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        assertCounter(scene, russian, DeckKind.FULL, 77, "счётчик полной колоды до трёх карт");
        assertActiveDeck(context, controller, DeckKind.FULL, "старт расклада на три карты");
        revealThreeCards(scene, controller, List.of(1, 0, 2), russianOracle);
        String threeCards = readText(controller.card);
        String threePrediction = readText(controller.prediction);
        UiSmokeAssert.assertEquals(3, threeCards.split("\\n\\s*\\n").length, "три названия карт в области карт");
        assertCounter(scene, russian, DeckKind.FULL, 74, "счётчик после расклада на три карты");
        assertHistory(controller, 3, Optional.of(ReadingId.THREE_CARD), "расклад на три карты");
        evidence.addReading(threeCards, threePrediction);

        fireButton(controller, tarot -> tarot.majorArcanaThreeButton);
        UiSmokeAssert.assertEquals(
                russian.readingButtonLabel(new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA)),
                FxDriver.onFxThread(() -> controller.majorArcanaThreeButton.getText()),
                "кнопка слота 4 запускает «Да или Нет» на старших арканах"
        );
        ScenarioSupport.waitForAwaitingCovered(controller, THREE_CARD_COUNT);
        assertCounter(scene, russian, DeckKind.MAJOR_ARCANA, 21, "счётчик старших арканов до «Да или Нет»");
        assertActiveDeck(context, controller, DeckKind.MAJOR_ARCANA, "старт «Да или Нет» на старших арканах");
        revealThreeCards(scene, controller, List.of(2, 0, 1), russianOracle);
        String yesNoCards = readText(controller.card);
        String yesNoPrediction = readText(controller.prediction);
        UiSmokeAssert.assertEquals(true, yesNoPrediction.contains("Итог: "), "предсказание «Да или Нет» содержит итог");
        UiSmokeAssert.assertEquals(true, Files.isRegularFile(context.contentFile()), "H2-база контента создана");
        assertCounter(scene, russian, DeckKind.MAJOR_ARCANA, 18, "счётчик после «Да или Нет»");
        assertHistory(controller, 4, Optional.of(ReadingId.YES_NO), "гадание «Да или Нет»");
        evidence.addReading(yesNoCards, yesNoPrediction);

        FxDriver.onFxThread(() -> {
            controller.resetDeckButton.fire();
            return null;
        });
        FxDriver.waitUntil(
                "сброс колоды после «Да или Нет»",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase() == TarotPhase.EMPTY
                && !controller.hasActiveReading()
                && controller.card.getText().isEmpty()
                && controller.prediction.getText().isEmpty()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertCounter(scene, russian, DeckKind.MAJOR_ARCANA, 22, "сброс сохранил активную колоду старших арканов");
        assertActiveDeck(context, controller, DeckKind.MAJOR_ARCANA, "активная колода после сброса");

        FxDriver.onFxThread(() -> {
            controller.questionField.setText(QUESTION);
            controller.handleQuestion(new ActionEvent());
            return null;
        });
        ScenarioSupport.waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        assertActiveDeck(context, controller, DeckKind.FULL, "вопрос переключил активную колоду на полную");
        FxDriver.fireSlotClick(scene, controller, 0);
        waitForReadingComplete(controller, russianOracle);
        String questionCards = readText(controller.card);
        String questionPrediction = readText(controller.prediction);
        UiSmokeAssert.assertEquals(true, questionPrediction.contains(QUESTION), "ответ содержит текст вопроса");
        UiSmokeAssert.assertEquals(
                true,
                questionPrediction.contains(CHANGED_USER_NAME),
                "ответ обращается к пользователю по новому имени"
        );
        assertCounter(scene, russian, DeckKind.FULL, 77, "счётчик после вопроса");
        UiSmokeAssert.assertEquals(
                5,
                FxDriver.onFxThread(() -> controller.historyService().size()),
                "вопрос добавил пятую запись истории"
        );
        ReadingHistoryEntry questionEntry = FxDriver.onFxThread(() -> controller
            .historyService()
            .entries()
            .getFirst());
        UiSmokeAssert.assertEquals(ReadingKind.QUESTION, questionEntry.kind(), "вид записи вопроса");
        UiSmokeAssert.assertEquals(Optional.of(QUESTION), questionEntry.question(), "вопрос в записи истории");
        evidence.addReading(questionCards, questionPrediction);

        FxDriver.onFxThread(() -> {
            controller.copyPredictionButton.fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                1,
                context.clipboardWriter().texts().size(),
                "копирование записало один текст в изолированный буфер"
        );
        String clipboardText = context.clipboardWriter().texts().getFirst();
        UiSmokeAssert.assertEquals(
                true,
                clipboardText.contains(QUESTION) && clipboardText.contains(questionPrediction),
                "текст копирования содержит вопрос и предсказание"
        );
        evidence.addClipboard(clipboardText);

        Path exportTarget = context.exportDirectory().resolve("full-smoke-export");
        context.exportChooser().setTarget(exportTarget);
        FxDriver.onFxThread(() -> {
            controller.exportPredictionButton.fire();
            return null;
        });
        Path exportedFile = context.exportDirectory().resolve("full-smoke-export.txt");
        if (!Files.isRegularFile(exportedFile)) {
            throw new IllegalStateException("Экспорт не создал файл в изолированном каталоге: " + exportedFile);
        }
        UiSmokeAssert.assertEquals(
                clipboardText,
                Files.readString(exportedFile, StandardCharsets.UTF_8),
                "экспортированный файл совпадает с текстом копирования"
        );

        ScenarioSupport.openSettingsWindowViaMenu(controller);
        selectSettingsTab(controller, SettingsTab.APPLICATION);
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.EN);
        String englishPrediction = readText(controller.prediction);
        UiSmokeAssert.assertEquals(
                false,
                englishPrediction.equals(questionPrediction),
                "смена языка пересобрала завершённый ответ на вопрос"
        );
        UiSmokeAssert.assertEquals(true, englishPrediction.contains(QUESTION), "английский ответ содержит вопрос");
        ScenarioSupport.selectLanguage(controller, InterfaceLanguage.RU);
        UiSmokeAssert.assertEquals(
                questionPrediction,
                readText(controller.prediction),
                "возврат на русский восстановил предсказание вопроса"
        );
        closeSettings(controller);
    }

    private static void revealThreeCards(
            Scene scene,
            TarotController controller,
            List<Integer> slotOrder,
            OracleTextVariants oracleText
    ) throws Exception {
        FxDriver.fireSlotClick(scene, controller, slotOrder.get(0));
        ScenarioSupport.waitForRevealedAndAwaiting(controller, slotOrder.get(0));
        FxDriver.fireSlotClick(scene, controller, slotOrder.get(1));
        ScenarioSupport.waitForRevealedAndAwaiting(controller, slotOrder.get(1));
        FxDriver.fireSlotClick(scene, controller, slotOrder.get(2));
        waitForReadingComplete(controller, oracleText);
    }

    private static void waitForReadingComplete(TarotController controller, OracleTextVariants oracleText)
            throws Exception {
        FxDriver.waitUntil(
                "завершение расклада",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase()) == TarotPhase.COMPLETE,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitUntil(
                "вступление Оракула после расклада",
                () -> oracleText.intro().contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitUntilTextStable(
                controller,
                tarotController -> tarotController.prediction.getText(),
                "",
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void verifyHistoryWindowAndClear(
            FullSmokeContext context,
            TarotController controller,
            Messages russian
    ) throws Exception {
        openHistoryWindow(controller);
        FxDriver.onFxThread(() -> {
            HistoryWindow historyWindow = controller.historyWindow();
            UiSmokeAssert.assertEquals(5, historyWindow.entryButtons().size(), "пять записей в окне истории");
            ReadingHistoryEntry selected = historyWindow.selectedEntry();
            UiSmokeAssert.assertEquals(Optional.of(QUESTION), selected.question(), "выбрана запись вопроса");
            Label questionLabel = (Label) historyWindow.findNodeById(HistoryWindow.DETAILS_QUESTION_ID);
            UiSmokeAssert.assertEquals(QUESTION, questionLabel.getText(), "окно истории показывает текст вопроса");
            return null;
        });
        FxDriver.fireSceneKey(controller.historyWindow().scene(), KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "окно истории закрыто по ESC",
                () -> FxDriver.onFxThread(() -> !controller.historyWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );

        ScenarioSupport.openSettingsWindowViaMenu(controller);
        selectSettingsTab(controller, SettingsTab.APPLICATION);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_BUTTON_ID).fire();
            return null;
        });
        FxDriver.onFxThread(() -> {
            Node overlay = ScenarioSupport.settingsNodeInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_OVERLAY_ID);
            UiSmokeAssert.assertEquals(true, overlay.isVisible(), "подтверждение очистки истории видно");
            UiSmokeAssert.assertEquals(
                    russian.clearHistoryConfirmTitle(),
                    ScenarioSupport.labelInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_TITLE_ID).getText(),
                    "заголовок подтверждения очистки истории"
            );
            ScenarioSupport.settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_BUTTON_ID).fire();
            return null;
        });
        UiSmokeAssert.assertEquals(
                0,
                FxDriver.onFxThread(() -> controller.historyService().size()),
                "история очищена подтверждением"
        );
        FxDriver.onFxThread(() -> {
            Node overlay = ScenarioSupport.settingsNodeInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_OVERLAY_ID);
            UiSmokeAssert.assertEquals(false, overlay.isVisible(), "подтверждение очистки скрыто");
            return null;
        });
        closeSettings(controller);
        openHistoryWindow(controller);
        FxDriver.onFxThread(() -> {
            HistoryWindow historyWindow = controller.historyWindow();
            UiSmokeAssert.assertEquals(0, historyWindow.entryButtons().size(), "окно истории пусто после очистки");
            Node empty = historyWindow.findNodeById(HistoryWindow.EMPTY_ID);
            UiSmokeAssert.assertEquals(true, empty != null && empty.isVisible(), "пустое состояние истории видно");
            return null;
        });
        FxDriver.fireSceneKey(controller.historyWindow().scene(), KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "окно истории закрыто после очистки",
                () -> FxDriver.onFxThread(() -> !controller.historyWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void openHistoryWindow(TarotController controller) throws Exception {
        ScenarioSupport.openAppMenu(controller);
        FxDriver.onFxThread(() -> {
            ScenarioSupport.appMenuButtonInFx(controller, ScenarioSupport.MENU_HISTORY_ITEM_ID).fire();
            return null;
        });
        FxDriver.waitUntil(
                "окно истории открыто",
                () -> FxDriver.onFxThread(() -> controller.historyWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    private static void verifyMagicButtonsAndKeyboard(
            FullSmokeContext context,
            Scene scene,
            TarotController controller,
            Messages russian
    ) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.resetDeckButton.fire();
            return null;
        });
        FxDriver.waitUntil(
                "сброс перед проверкой магических кнопок",
                () -> FxDriver.onFxThread(() -> controller.tarot.phase() == TarotPhase.EMPTY
                && !controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        assertCounter(scene, russian, DeckKind.FULL, 78, "счётчик после сброса перед магическими кнопками");
        ScenarioSupport.waitForMagicTargets(
                controller,
                MAGIC_MAIN_TARGET_COUNT,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "магические кнопки главного окна"
        );
        UiSmokeAssert.assertEquals(
                true,
                FxDriver.onFxThread(() -> controller.magicButtonCenter(0).isPresent()),
                "магическая кнопка слота 0 доступна"
        );

        fireMagicButtonMouseClick(scene, controller, 0);
        ScenarioSupport.waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "клик по магической кнопке запустил и ESC отменил гадание",
                () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            controller.resetDeckButton.fire();
            return null;
        });
        ScenarioSupport.waitForMagicTargets(
                controller,
                MAGIC_MAIN_TARGET_COUNT,
                ScenarioSupport.MAIN_MAGIC_SLOTS,
                "магические кнопки после отмены"
        );
        FxDriver.fireSceneKey(scene, KeyCode.DIGIT1, false);
        ScenarioSupport.waitForAwaitingCovered(controller, ONE_CARD_COUNT);
        assertCounter(scene, russian, DeckKind.FULL, 78, "клавиша магического слота 0 запустила дневное гадание");
        FxDriver.fireSceneKey(scene, KeyCode.ESCAPE, false);
        FxDriver.waitUntil(
                "клавиатурная отмена гадания",
                () -> FxDriver.onFxThread(() -> !controller.hasActiveReading()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                true,
                context.soundEffects().events().contains("ui-click"),
                "звуковой слой получил события кликов"
        );
        UiSmokeAssert.assertEquals(
                true,
                context
                    .musicEngine()
                    .appliedSettings()
                    .contains(new SoundSettings(55, 45, false, MusicTheme.FORTUNE_TELLERS_CHAMBER)),
                "музыкальный движок получил итоговые настройки звука"
        );
    }

    private static void verifyExitMenuAction(FullSmokeContext context, TarotController controller) throws Exception {
        ScenarioSupport.openAppMenu(controller);
        int exitsBefore = context.exitRequests().get();
        FxDriver.onFxThread(() -> {
            ScenarioSupport.appMenuButtonInFx(controller, ScenarioSupport.MENU_EXIT_ITEM_ID).fire();
            return null;
        });
        FxDriver.waitUntil(
                "меню закрыто после выхода",
                () -> FxDriver.onFxThread(() -> !controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        UiSmokeAssert.assertEquals(
                exitsBefore + 1,
                context.exitRequests().get(),
                "пункт Выход меню вызывает действие завершения"
        );
    }

    private static void fireMagicButtonMouseClick(Scene scene, TarotController controller, int slotIndex)
            throws Exception {
        FxDriver.onFxThread(() -> {
            Point2D center = ScenarioSupport
                .requiredMagicOverlay(controller)
                .buttonCenter(slotIndex)
                .orElseThrow(() -> new IllegalStateException("Нет магической кнопки в слоте " + slotIndex));
            Node eventTarget = controller.fullDeckOneButton;
            Event.fireEvent(
                    eventTarget,
                    FxDriver.createMouseEvent(
                            eventTarget,
                            MouseEvent.MOUSE_PRESSED,
                            center.getX(),
                            center.getY(),
                            MouseButton.PRIMARY,
                            true
                    )
            );
            Event.fireEvent(
                    eventTarget,
                    FxDriver.createMouseEvent(
                            eventTarget,
                            MouseEvent.MOUSE_RELEASED,
                            center.getX(),
                            center.getY(),
                            MouseButton.PRIMARY,
                            false
                    )
            );
            return null;
        });
    }

    private static void fireButton(TarotController controller, Function<TarotController, Button> buttonProvider)
            throws Exception {
        FxDriver.onFxThread(() -> {
            buttonProvider.apply(controller).fire();
            return null;
        });
    }

    private static String readText(TextArea textArea) throws Exception {
        return FxDriver.onFxThread(textArea::getText);
    }

    private static void assertCounter(
            Scene scene,
            Messages messages,
            DeckKind deckKind,
            int remaining,
            String description
    ) throws Exception {
        ScenarioSupport.assertDeckCounter(
                scene,
                messages.deckCounter(deckKind, remaining, deckKind.size()),
                description
        );
    }

    private static void assertHistory(
            TarotController controller,
            int expectedSize,
            Optional<ReadingId> expectedReadingId,
            String description
    ) throws Exception {
        UiSmokeAssert.assertEquals(
                expectedSize,
                FxDriver.onFxThread(() -> controller.historyService().size()),
                description + ": размер истории"
        );
        ReadingHistoryEntry entry = FxDriver.onFxThread(() -> controller.historyService().entries().getFirst());
        UiSmokeAssert.assertEquals(expectedReadingId, entry.readingId(), description + ": readingId записи истории");
        UiSmokeAssert.assertEquals(true, !entry.cardIds().isEmpty(), description + ": карты в истории отсутствуют");
    }

    private static void assertActiveDeck(
            FullSmokeContext context,
            TarotController controller,
            DeckKind expectedDeck,
            String description
    ) throws Exception {
        UiSmokeAssert.assertEquals(
                expectedDeck,
                FxDriver.onFxThread(() -> controller.applicationSettings().activeDeck()),
                description + ": активная колода в контроллере"
        );
        UiSmokeAssert.assertEquals(
                expectedDeck,
                FxDriver.onFxThread(() -> context.applicationPreferences().load().activeDeck()),
                description + ": активная колода сохранена в изолированных Preferences"
        );
    }

    private static void assertDailyPrediction(String prediction, Messages messages, String description) {
        for (String section :
                List.of(
                        messages.dailyEnergyLabel(),
                        messages.dailyAttentionLabel(),
                        messages.dailyAdviceLabel(),
                        messages.dailyPossibilitiesLabel(),
                        messages.dailyLessonLabel()
        )) {
            UiSmokeAssert.assertEquals(
                    true,
                    prediction.contains(section + ": "),
                    description + ": нет секции «" + section + "»"
            );
        }
    }

    private static void assertText(String expected, String actual, String description) {
        UiSmokeAssert.assertEquals(expected, actual, description);
    }
}

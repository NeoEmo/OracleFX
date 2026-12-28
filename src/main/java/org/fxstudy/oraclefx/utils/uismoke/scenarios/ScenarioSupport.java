package org.fxstudy.oraclefx.utils.uismoke.scenarios;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import java.util.ResourceBundle;
import java.util.prefs.Preferences;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Orientation;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ScrollPane.ScrollBarPolicy;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.control.Tab;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.fxstudy.oraclefx.controller.SettingsTab;
import org.fxstudy.oraclefx.controller.SettingsWindow;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.controller.TarotControllerDependencies;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.DailyPredictionVariant;
import org.fxstudy.oraclefx.logic.model.prediction.OracleTextVariants;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettings;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBindings;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.WindowMode;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.KeySymbol;
import org.fxstudy.oraclefx.ui.internal.SlotRevealState;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.ui.internal.magic.MagicButtonOverlay;
import org.fxstudy.oraclefx.utils.RecordingSoundEffects;
import org.fxstudy.oraclefx.utils.UiSmoke;
import org.fxstudy.oraclefx.utils.uismoke.FxDriver;
import org.fxstudy.oraclefx.utils.uismoke.UiSmokeAssert;

/**
 * Общие константы, ассерты и утилиты сценариев UI-smoke.
 */
public final class ScenarioSupport {
    public static final int SCENE_WIDTH = 1400;
    public static final int SCENE_HEIGHT = 800;
    public static final long RANDOM_SEED = 42L;
    public static final long TYPING_FRAME_MILLIS = 8L;
    public static final String QUESTION = "Будет ли успех?";
    public static final String EMPTY_QUESTION_INPUT = "      ";
    public static final int EMPTY_QUESTION_SETTLE_DELAY_MS = 180;
    public static final System.Logger LOGGER = System.getLogger(UiSmoke.class.getName());
    public static final int INITIAL_ANIMATION_DELAY_MS = 250;
    public static final int DEAL_ANIMATION_START_DELAY_MS = 80;
    public static final int DEAL_ANIMATION_STEP_DELAY_MS = 250;
    public static final int RESET_DELAY_MS = 150;
    public static final int CANCEL_STALE_CALLBACK_DELAY_MS = 700;
    public static final double FIT_TOLERANCE_PIXELS = 0.5;
    public static final double LAYOUT_TOLERANCE_PIXELS = 1.0;
    public static final double LABEL_VISIBLE_OPACITY = 0.99;
    public static final int ONE_CARD_COUNT = 1;
    public static final int THREE_CARD_COUNT = 3;
    public static final int FULL_DECK_SIZE = 78;
    public static final int MAJOR_DECK_SIZE = 22;
    public static final String SMOKE_USER_NAME = "Даня";
    public static final double LABEL_OVER_SLOT_TOLERANCE_PIXELS = 80.0;
    public static final double FREE_SPACE_POINT_INSET_PIXELS = 4.0;
    public static final long TYPING_PROGRESS_DELAY_MS = 100L;
    public static final long SKIP_STABILITY_DELAY_MS = 250L;
    public static final long SLOW_TYPING_FRAME_MILLIS = 200L;
    public static final long SLOW_REVEAL_SETTLE_DELAY_MS = 800L;
    public static final long SLOW_SKIP_STABILITY_DELAY_MS = 350L;
    public static final long LANGUAGE_SWITCH_TYPING_FRAME_MILLIS = 150L;
    public static final long ORACLE_SPEECH_TYPING_FRAME_MILLIS = 200L;
    public static final long LANGUAGE_SWITCH_FLIP_SETTLE_DELAY_MS = 700L;
    public static final long LANGUAGE_SWITCH_STABILITY_DELAY_MS = 450L;
    public static final long SHUFFLE_MID_DELAY_MS = 220L;
    public static final long SHUFFLE_LATE_DELAY_MS = 260L;
    public static final long FLIP_MID_DELAY_MS = 180L;
    public static final long SHUFFLE_CANCEL_SETTLE_DELAY_MS = 1400L;
    public static final long HOVER_SETTLE_DELAY_MS = 240L;
    public static final long PRESS_SETTLE_DELAY_MS = 90L;
    public static final long MAGIC_BOB_DELAY_MS = 320L;
    public static final List<Integer> MAIN_MAGIC_SLOTS = List.of(0, 1, 2, 3, 4, 5, 6);
    public static final List<Integer> COMPLETED_READING_MAGIC_SLOTS = List.of(0, 1, 2, 3, 4, 5, 6, 7, 8);
    public static final List<Integer> THREE_CARD_MAGIC_SLOTS = List.of(0, 1, 2);
    public static final int SETTINGS_TAB_TARGET_COUNT = 4;
    public static final String RESHUFFLE_PROMPT_SEPARATOR = " ";
    public static final String FULL_DECK_ONE_BUTTON_SELECTOR = "#fullDeckOneButton";
    public static final String MAJOR_ARCANA_ONE_BUTTON_SELECTOR = "#majorArcanaOneButton";
    public static final String FULL_DECK_THREE_BUTTON_SELECTOR = "#fullDeckThreeButton";
    public static final String MAJOR_ARCANA_THREE_BUTTON_SELECTOR = "#majorArcanaThreeButton";
    public static final String RESET_DECK_BUTTON_SELECTOR = "#resetDeckButton";
    public static final String APP_MENU_PANEL_ID = "app-menu-panel";
    public static final String MENU_SETTINGS_ITEM_ID = "menu-settings";
    public static final String MENU_HISTORY_ITEM_ID = "menu-history";
    public static final String MENU_EXIT_ITEM_ID = "menu-exit";
    public static final String MENU_SEPARATOR_ID = "menu-separator";
    public static final String LANGUAGE_ITEM_ID_PREFIX = "language-";
    public static final String THEME_ITEM_ID_PREFIX = "theme-";
    public static final String LINK_ITEM_ID_PREFIX = "link-";
    public static final String MUTE_ITEM_ID = "mute-toggle";
    public static final String ORACLE_SPEECH_ITEM_ID = "oracleSpeechToggle";
    public static final String MUSIC_THEME_CAPTION_ID = "musicThemeCaption";
    public static final String MUSIC_VOLUME_SLIDER_ID = "musicVolumeSlider";
    public static final String SFX_VOLUME_SLIDER_ID = "sfxVolumeSlider";
    public static final String MUSIC_VOLUME_CAPTION_ID = "musicVolumeCaption";
    public static final String SFX_VOLUME_CAPTION_ID = "sfxVolumeCaption";
    public static final String MUSIC_VOLUME_VALUE_ID = "musicVolumeValue";
    public static final String SFX_VOLUME_VALUE_ID = "sfxVolumeValue";
    public static final String SETTINGS_WINDOW_TITLE_ID = "settings-window-title";
    public static final String SETTINGS_TABS_ID = "settings-tabs";
    public static final String SETTINGS_EXIT_BUTTON_ID = "settings-exit-button";
    public static final String SETTINGS_CLOSE_BUTTON_ID = "settings-close-button";
    public static final String LANGUAGE_CAPTION_ID = "settings-language-caption";
    public static final String PARTICLES_TOGGLE_ID = "particlesToggle";
    public static final int APP_MENU_ENTRY_COUNT = 7;
    public static final TarotCatalog RUSSIAN_CATALOG = TarotCatalog.standard(InterfaceLanguage.RU);
    public static final TarotCatalog ENGLISH_CATALOG = TarotCatalog.standard(InterfaceLanguage.EN);

    public static long countEvents(RecordingSoundEffects soundEffects, String eventName) {
        return soundEffects.events().stream().filter(eventName::equals).count();
    }

    public static void startKeyBindingCapture(TarotController controller, KeyBindingAction action) throws Exception {
        FxDriver.onFxThread(() -> {
            controlsKeyButtonInFx(controller, action).fire();
            return null;
        });
    }

    public static void pressSettingsKey(TarotController controller, KeyCode keyCode) throws Exception {
        FxDriver.onFxThread(() -> {
            Event.fireEvent(
                    controller.settingsWindow().scene().getRoot(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", keyCode, false, false, false, false)
            );
            return null;
        });
    }

    public static void assertConflictOverlayInFx(
            TarotController controller,
            Messages messages,
            KeyCode conflictingKey,
            KeyBindingAction conflictingAction,
            String description
    ) {
        Node overlay = settingsNodeInFx(controller, SettingsWindow.CONTROLS_CONFLICT_OVERLAY_ID);
        UiSmokeAssert.assertEquals(true, overlay.isVisible(), description + ": подтверждение видимо");
        UiSmokeAssert.assertEquals(true, overlay.isManaged(), description + ": подтверждение участвует в раскладке");
        UiSmokeAssert.assertEquals(
                messages.keyBindingConflictTitle(),
                labelInFx(controller, SettingsWindow.CONTROLS_CONFLICT_TITLE_ID).getText(),
                description + ": заголовок"
        );
        UiSmokeAssert.assertEquals(
                messages.keyBindingConflictMessage(
                        KeySymbol.symbolFor(conflictingKey),
                        messages.keyBindingActionLabel(conflictingAction)
                ),
                labelInFx(controller, SettingsWindow.CONTROLS_CONFLICT_MESSAGE_ID).getText(),
                description + ": текст"
        );
        Button replaceButton = settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_REPLACE_ID);
        Button cancelButton = settingsButtonInFx(controller, SettingsWindow.CONTROLS_CONFLICT_CANCEL_ID);
        UiSmokeAssert.assertEquals(
                true,
                replaceButton.isFocusTraversable(),
                description + ": Заменить доступна с клавиатуры"
        );
        UiSmokeAssert.assertEquals(
                true,
                cancelButton.isFocusTraversable(),
                description + ": Отмена доступна с клавиатуры"
        );
        UiSmokeAssert.assertEquals(
                true,
                replaceButton.isDefaultButton(),
                description + ": Заменить — кнопка по умолчанию"
        );
        UiSmokeAssert.assertEquals(
                messages.keyBindingReplaceLabel(),
                replaceButton.getText(),
                description + ": Заменить"
        );
        UiSmokeAssert.assertEquals(messages.keyBindingCancelLabel(), cancelButton.getText(), description + ": Отмена");
    }

    public static void assertKeyBindingsControlsInFx(
            TarotController controller,
            Messages messages,
            KeyBindings keyBindings,
            String description
    ) {
        UiSmokeAssert.assertEquals(
                14,
                KeyBindingAction.values().length,
                description + ": число переназначаемых действий"
        );
        for (KeyBindingAction action : KeyBindingAction.values()) {
            String actionLabelId = SettingsWindow.CONTROLS_ACTION_LABEL_ID_PREFIX + action.code();
            UiSmokeAssert.assertEquals(
                    messages.keyBindingActionLabel(action),
                    labelInFx(controller, actionLabelId).getText(),
                    description + ": действие " + action.code()
            );
            Button keyButton =
                    settingsButtonInFx(controller, SettingsWindow.CONTROLS_KEY_BUTTON_ID_PREFIX + action.code());
            String expectedKeyText =
                    keyBindings.keyFor(action).map(KeySymbol::symbolFor).orElse(messages.keyBindingUnassigned());
            UiSmokeAssert.assertEquals(expectedKeyText, keyButton.getText(), description
                    + ": клавиша "
                    + action.code());
            UiSmokeAssert.assertEquals(true, keyButton.isFocusTraversable(), description + ": фокус " + action.code());
        }
        UiSmokeAssert.assertEquals(
                messages.keyBindingResetDefaultsLabel(),
                settingsButtonInFx(controller, SettingsWindow.CONTROLS_RESET_BUTTON_ID).getText(),
                description + ": кнопка сброса по умолчанию"
        );
        Node overlay = settingsNodeInFx(controller, SettingsWindow.CONTROLS_CONFLICT_OVERLAY_ID);
        UiSmokeAssert.assertEquals(false, overlay.isVisible(), description + ": подтверждение конфликта скрыто");
        Node captureStatus = settingsNodeInFx(controller, SettingsWindow.CONTROLS_CAPTURE_STATUS_ID);
        UiSmokeAssert.assertEquals(false, captureStatus.isVisible(), description + ": статус захвата скрыт");
        UiSmokeAssert.assertEquals(false, captureStatus.isManaged(), description
                + ": статус захвата не занимает место");
    }

    public static Button controlsKeyButtonInFx(TarotController controller, KeyBindingAction action) {
        return settingsButtonInFx(controller, SettingsWindow.CONTROLS_KEY_BUTTON_ID_PREFIX + action.code());
    }

    public static List<String> preferenceValues(Preferences preferences, List<String> keys) {
        List<String> values = new ArrayList<>();
        for (String key : keys) {
            values.add(preferences.get(key, null));
        }
        return values;
    }

    public static void assertAppMenuStructureInFx(TarotController controller, Messages messages) {
        UiSmokeAssert.assertEquals(messages.menuButtonLabel(), controller.settingsMenu.getText(), "подпись кнопки меню");
        if (!controller.settingsMenu.getItems().isEmpty()) {
            throw new IllegalStateException("У MenuButton остались стандартные пункты popup-меню");
        }
        VBox menuPanel = controller.appMenu().panel();
        UiSmokeAssert.assertEquals(APP_MENU_PANEL_ID, menuPanel.getId(), "идентификатор панели меню");
        UiSmokeAssert.assertEquals(
                1,
                menuPanel.getChildrenUnmodifiable().size(),
                "панель меню содержит прокручиваемую область"
        );
        if (!(menuPanel.getChildrenUnmodifiable().get(0) instanceof ScrollPane scrollPane)) {
            throw new IllegalStateException("Панель меню должна содержать ScrollPane");
        }
        UiSmokeAssert.assertEquals(
                ScrollPane.ScrollBarPolicy.NEVER,
                scrollPane.getHbarPolicy(),
                "горизонтальная полоса меню скрыта"
        );
        UiSmokeAssert.assertEquals(
                ScrollPane.ScrollBarPolicy.NEVER,
                scrollPane.getVbarPolicy(),
                "вертикальная полоса меню скрыта"
        );
        VBox menuContent = controller.appMenu().content();
        int entryCount = menuContent.getChildrenUnmodifiable().size();
        UiSmokeAssert.assertEquals(APP_MENU_ENTRY_COUNT, entryCount, "состав панели меню");
        Node settingsEntry = menuContent.getChildrenUnmodifiable().get(0);
        assertMenuItemInFx(settingsEntry, MENU_SETTINGS_ITEM_ID, messages.menuSettingsLabel(), "Настройки");
        Node historyEntry = menuContent.getChildrenUnmodifiable().get(1);
        assertMenuItemInFx(historyEntry, MENU_HISTORY_ITEM_ID, messages.menuHistoryLabel(), "История");
        Node exitEntry = menuContent.getChildrenUnmodifiable().get(2);
        assertMenuItemInFx(exitEntry, MENU_EXIT_ITEM_ID, messages.exitLabel(), "Выход");
        Node separatorEntry = menuContent.getChildrenUnmodifiable().get(3);
        if (!(separatorEntry instanceof Separator separator) || !MENU_SEPARATOR_ID.equals(separator.getId())) {
            throw new IllegalStateException("Четвёртый элемент меню должен быть разделителем #" + MENU_SEPARATOR_ID);
        }
        ExternalLink[] links = ExternalLink.values();
        for (int linkIndex = 0; linkIndex < links.length; linkIndex++) {
            ExternalLink link = links[linkIndex];
            Node linkEntry = menuContent.getChildrenUnmodifiable().get(4 + linkIndex);
            assertMenuItemInFx(linkEntry, LINK_ITEM_ID_PREFIX + link.code(), messages.linkLabel(link), link.code());
        }
    }

    public static void assertMenuItemInFx(Node entry, String expectedId, String expectedText, String description) {
        if (!(entry instanceof Button button)) {
            throw new IllegalStateException("Пункт меню " + description + " должен быть кнопкой");
        }
        UiSmokeAssert.assertEquals(expectedId, button.getId(), "идентификатор пункта меню " + description);
        UiSmokeAssert.assertEquals(expectedText, button.getText(), "подпись пункта меню " + description);
    }

    public static void assertSettingsWindowLabelsInFx(TarotController controller, Messages messages, String description) {
        SettingsWindow settingsWindow = controller.settingsWindow();
        UiSmokeAssert.assertEquals(
                messages.settingsWindowTitle(),
                settingsWindow.stage().getTitle(),
                description + ": заголовок"
        );
        UiSmokeAssert.assertEquals(
                messages.settingsWindowTitle(),
                labelInFx(controller, SETTINGS_WINDOW_TITLE_ID).getText(),
                description + ": заголовок окна"
        );
        List<String> tabTexts = new ArrayList<>();
        for (Tab tab : settingsWindow.tabPane().getTabs()) {
            tabTexts.add(tab.getText());
        }
        UiSmokeAssert.assertEquals(
                List.of(
                        messages.settingsSoundTabLabel(),
                        messages.settingsGraphicsTabLabel(),
                        messages.settingsControlsTabLabel(),
                        messages.settingsApplicationTabLabel()
                ),
                tabTexts,
                description + ": вкладки окна настроек"
        );
        UiSmokeAssert.assertEquals(
                messages.musicThemeLabel(),
                labelInFx(controller, MUSIC_THEME_CAPTION_ID).getText(),
                description + ": подпись музыкальной темы"
        );
        UiSmokeAssert.assertEquals(
                messages.musicVolumeLabel(),
                labelInFx(controller, MUSIC_VOLUME_CAPTION_ID).getText(),
                description + ": подпись громкости музыки"
        );
        UiSmokeAssert.assertEquals(
                messages.sfxVolumeLabel(),
                labelInFx(controller, SFX_VOLUME_CAPTION_ID).getText(),
                description + ": подпись громкости эффектов"
        );
        UiSmokeAssert.assertEquals(
                messages.muteLabel(),
                settingsCheckBoxInFx(controller, MUTE_ITEM_ID).getText(),
                description + ": подпись mute"
        );
        UiSmokeAssert.assertEquals(
                messages.oracleSpeechLabel(),
                settingsCheckBoxInFx(controller, ORACLE_SPEECH_ITEM_ID).getText(),
                description + ": подпись речи Оракула"
        );
        UiSmokeAssert.assertEquals(
                messages.languageLabel(),
                labelInFx(controller, LANGUAGE_CAPTION_ID).getText(),
                description + ": подпись выбора языка"
        );
        UiSmokeAssert.assertEquals(
                messages.particlesLabel(),
                settingsCheckBoxInFx(controller, PARTICLES_TOGGLE_ID).getText(),
                description + ": подпись тумблера частиц"
        );
        UiSmokeAssert.assertEquals(
                messages.interactiveObjectsLabel(),
                settingsCheckBoxInFx(controller, SettingsWindow.INTERACTIVE_OBJECTS_TOGGLE_ID).getText(),
                description + ": подпись тумблера интерактивных объектов"
        );
        UiSmokeAssert.assertEquals(
                messages.backgroundEventsLabel(),
                settingsCheckBoxInFx(controller, SettingsWindow.BACKGROUND_EVENTS_TOGGLE_ID).getText(),
                description + ": подпись тумблера фоновых событий"
        );
        UiSmokeAssert.assertEquals(
                messages.magicButtonsLabel(),
                settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTONS_TOGGLE_ID).getText(),
                description + ": подпись магических кнопок"
        );
        UiSmokeAssert.assertEquals(
                messages.magicButtonsSizeLabel(),
                labelInFx(controller, SettingsWindow.MAGIC_BUTTONS_SIZE_CAPTION_ID).getText(),
                description + ": подпись размера магических кнопок"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.section.animations"),
                labelInFx(controller, SettingsWindow.ANIMATIONS_SECTION_CAPTION_ID).getText(),
                description + ": заголовок раздела анимаций"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.cardAnimations"),
                settingsCheckBoxInFx(controller, SettingsWindow.CARD_ANIMATIONS_TOGGLE_ID).getText(),
                description + ": подпись анимаций карт"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.oracleAnimations"),
                settingsCheckBoxInFx(controller, SettingsWindow.ORACLE_ANIMATIONS_TOGGLE_ID).getText(),
                description + ": подпись анимации Оракула"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.magicButtonFloat"),
                settingsCheckBoxInFx(controller, SettingsWindow.MAGIC_BUTTON_FLOAT_TOGGLE_ID).getText(),
                description + ": подпись левитации магических кнопок"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.smoothScroll"),
                settingsCheckBoxInFx(controller, SettingsWindow.SMOOTH_SCROLL_TOGGLE_ID).getText(),
                description + ": подпись плавной прокрутки"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.oracleVariant.fast"),
                settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_FAST_ID).getText(),
                description + ": вариант Оракула Быстрая"
        );
        UiSmokeAssert.assertEquals(
                resourceText(messages.language(), "settings.graphics.oracleVariant.detailed"),
                settingsRadioButtonInFx(controller, SettingsWindow.ORACLE_VARIANT_DETAILED_ID).getText(),
                description + ": вариант Оракула Детальная"
        );
        for (WindowMode windowMode : WindowMode.values()) {
            String radioId = switch (windowMode) {
                case MAXIMIZED -> SettingsWindow.WINDOW_MODE_MAXIMIZED_ID;
                case WINDOW_1280x720 -> SettingsWindow.WINDOW_MODE_1280X720_ID;
                case WINDOW_1600x900 -> SettingsWindow.WINDOW_MODE_1600X900_ID;
                case WINDOW_1920x1080 -> SettingsWindow.WINDOW_MODE_1920X1080_ID;
                case FULLSCREEN -> SettingsWindow.WINDOW_MODE_FULLSCREEN_ID;
            };
            UiSmokeAssert.assertEquals(
                    messages.windowModeLabel(windowMode),
                    settingsRadioButtonInFx(controller, radioId).getText(),
                    description + ": режим окна " + windowMode
            );
        }
        UiSmokeAssert.assertEquals(
                messages.typingSpeedLabel(),
                labelInFx(controller, SettingsWindow.TYPING_SPEED_CAPTION_ID).getText(),
                description + ": подпись скорости печати"
        );
        UiSmokeAssert.assertEquals(
                messages.settingsUserNameLabel(),
                labelInFx(controller, SettingsWindow.USER_NAME_CAPTION_ID).getText(),
                description + ": подпись имени пользователя"
        );
        UiSmokeAssert.assertEquals(
                messages.userNamePlaceholder(),
                ((TextField) settingsNodeInFx(controller, SettingsWindow.USER_NAME_FIELD_ID)).getPromptText(),
                description + ": подсказка поля имени пользователя"
        );
        UiSmokeAssert.assertEquals(
                messages.readingButtonsLabel(),
                labelInFx(controller, SettingsWindow.READING_BUTTONS_CAPTION_ID).getText(),
                description + ": заголовок кнопок гаданий"
        );
        for (int slotIndex = 0; slotIndex < ReadingButtonBindings.SLOT_COUNT; slotIndex++) {
            UiSmokeAssert.assertEquals(
                    messages.readingSlotLabel(slotIndex),
                    labelInFx(controller, SettingsWindow.READING_SLOT_LABEL_ID_PREFIX + slotIndex).getText(),
                    description + ": подпись слота кнопки " + slotIndex
            );
        }
        UiSmokeAssert.assertEquals(
                messages.clearHistoryLabel(),
                settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_BUTTON_ID).getText(),
                description + ": кнопка очистки истории"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmTitle(),
                labelInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_TITLE_ID).getText(),
                description + ": заголовок подтверждения очистки истории"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmMessage(),
                labelInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_MESSAGE_ID).getText(),
                description + ": текст подтверждения очистки истории"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmAcceptLabel(),
                settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CONFIRM_BUTTON_ID).getText(),
                description + ": кнопка подтверждения очистки истории"
        );
        UiSmokeAssert.assertEquals(
                messages.clearHistoryConfirmCancelLabel(),
                settingsButtonInFx(controller, SettingsWindow.CLEAR_HISTORY_CANCEL_BUTTON_ID).getText(),
                description + ": кнопка отмены очистки истории"
        );
        assertKeyBindingsControlsInFx(
                controller,
                messages,
                controller.keyBindings(),
                description + ": вкладка Управление"
        );
        UiSmokeAssert.assertEquals(
                messages.exitLabel(),
                settingsButtonInFx(controller, SETTINGS_EXIT_BUTTON_ID).getText(),
                description + ": кнопка Выход"
        );
        for (MusicTheme musicTheme : MusicTheme.values()) {
            UiSmokeAssert.assertEquals(
                    messages.musicThemeName(musicTheme),
                    settingsRadioButtonInFx(controller, THEME_ITEM_ID_PREFIX + musicTheme.code()).getText(),
                    description + ": музыкальная тема " + musicTheme
            );
        }
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            UiSmokeAssert.assertEquals(
                    language.nativeName(),
                    settingsRadioButtonInFx(controller, LANGUAGE_ITEM_ID_PREFIX + language.code()).getText(),
                    description + ": язык " + language
            );
        }
    }

    public static void openAppMenu(TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            if (!controller.appMenu().isOpen()) {
                clickMenuTriggerInFx(controller);
            }
            return null;
        });
        FxDriver.waitUntil(
                "открытое меню приложения",
                () -> FxDriver.onFxThread(() -> controller.appMenu().isOpen()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    public static void clickMenuTriggerInFx(TarotController controller) {
        Node trigger = controller.settingsMenu;
        double centerX = trigger.getLayoutBounds().getWidth() * 0.5;
        double centerY = trigger.getLayoutBounds().getHeight() * 0.5;
        Event.fireEvent(
                trigger,
                FxDriver.createMouseEvent(
                        trigger,
                        MouseEvent.MOUSE_PRESSED,
                        centerX,
                        centerY,
                        MouseButton.PRIMARY,
                        false
                )
        );
        Event.fireEvent(
                trigger,
                FxDriver.createMouseEvent(
                        trigger,
                        MouseEvent.MOUSE_RELEASED,
                        centerX,
                        centerY,
                        MouseButton.PRIMARY,
                        false
                )
        );
        Event.fireEvent(trigger, FxDriver.createMouseClick(trigger, centerX, centerY));
    }

    public static void openSettingsWindowFromOpenMenu(TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            if (!controller.appMenu().isOpen()) {
                clickMenuTriggerInFx(controller);
            }
            return null;
        });
        FxDriver.onFxThread(() -> {
            appMenuButtonInFx(controller, MENU_SETTINGS_ITEM_ID).fire();
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек открыто",
                () -> FxDriver.onFxThread(() -> controller.settingsWindow().isShowing()),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    public static void openSettingsWindowViaMenu(TarotController controller) throws Exception {
        openAppMenu(controller);
        openSettingsWindowFromOpenMenu(controller);
    }

    public static void assertNoShowingPopupWindowInFx(String description) {
        for (Window window : Window.getWindows()) {
            if (window instanceof PopupWindow popupWindow && popupWindow.isShowing()) {
                throw new IllegalStateException(description + ": открыт отдельный popup-window " + popupWindow);
            }
        }
    }

    public static void assertResetCleanInFx(
            Scene scene,
            TarotController controller,
            Messages messages,
            String description
    ) {
        UiSmokeAssert.assertEquals("", controller.card.getText(), description + ": область карт очищена");
        UiSmokeAssert.assertEquals("", controller.prediction.getText(), description + ": предсказание очищено");
        UiSmokeAssert.assertEquals("", controller.questionField.getText(), description + ": поле вопроса очищено");
        UiSmokeAssert.assertEquals(
                messages.questionPlaceholder(),
                controller.questionField.getPromptText(),
                description + ": подсказка поля вопроса"
        );
        UiSmokeAssert.assertEquals(TarotPhase.EMPTY, controller.tarot.phase(), description + ": фаза сцены карт");
        UiSmokeAssert.assertEquals(0, controller.tarot.slotCount(), description + ": сцена карт пуста");
        UiSmokeAssert.assertEquals(-1, controller.tarot.hoveredSlotIndex(), description + ": hover сброшен");
        UiSmokeAssert.assertEquals(-1, controller.tarot.pressedSlotIndex(), description + ": нажатие сброшено");
        Node canvas = FxDriver.canvasNodeInFx(scene);
        assertDefaultMagicCursorValueInFx(canvas.getCursor(), description + ": курсор по умолчанию");
        UiSmokeAssert.assertEquals(
                true,
                controller.oracle.isCalm(),
                description + ": Оракул спокоен сразу после сброса"
        );
    }

    public static void assertResetSettlesCleanly(
            Scene scene,
            TarotController controller,
            Messages messages,
            DeckKind expectedDeck,
            int totalDeckSize,
            OracleTextVariants oracleText,
            String description
    ) throws Exception {
        FxDriver.waitUntil(
                description + ": приветствие снова напечатано",
                () -> personalizedVariants(messages, oracleText.welcome())
                    .contains(FxDriver.onFxThread(() -> controller.chat.getText())),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.waitUntil(
                description + ": Оракул вернулся в спокойное состояние",
                () -> FxDriver.onFxThread(controller.oracle::isCalm),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        String settledChat = FxDriver.onFxThread(() -> controller.chat.getText());
        Thread.sleep(CANCEL_STALE_CALLBACK_DELAY_MS);
        FxDriver.checkUncaughtError();
        UiSmokeAssert.assertEquals(
                settledChat,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                description + ": запоздавший колбэк не изменил чат"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.card.getText()),
                description + ": запоздавший колбэк не добавил карту"
        );
        UiSmokeAssert.assertEquals(
                "",
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                description + ": запоздавший колбэк не добавил предсказание"
        );
        UiSmokeAssert.assertEquals(
                TarotPhase.EMPTY,
                FxDriver.onFxThread(() -> controller.tarot.phase()),
                description + ": фаза сцены карт осталась пустой"
        );
        UiSmokeAssert.assertEquals(
                0,
                FxDriver.onFxThread(() -> controller.tarot.slotCount()),
                description + ": запоздавший колбэк не раздал карты"
        );
        UiSmokeAssert.assertEquals(0, positionLabels(scene).size(), description
                + ": запоздавшие подписи не появились");
        UiSmokeAssert.assertEquals(
                true,
                FxDriver.onFxThread(controller.oracle::isCalm),
                description + ": Оракул остался спокоен после ожидания"
        );
        assertDeckCounter(
                scene,
                messages.deckCounter(expectedDeck, totalDeckSize, totalDeckSize),
                description + ": счётчик не изменился после ожидания"
        );
    }

    public static void assertReadingPreserved(
            TarotController controller,
            String cardBefore,
            String predictionBefore,
            String chatBefore,
            TarotPhase phaseBefore,
            int slotCountBefore,
            String deckCounterBefore,
            String description
    ) throws Exception {
        UiSmokeAssert.assertEquals(
                cardBefore,
                FxDriver.onFxThread(() -> controller.card.getText()),
                description + ": карта"
        );
        UiSmokeAssert.assertEquals(
                predictionBefore,
                FxDriver.onFxThread(() -> controller.prediction.getText()),
                description + ": предсказание"
        );
        UiSmokeAssert.assertEquals(
                chatBefore,
                FxDriver.onFxThread(() -> controller.chat.getText()),
                description + ": чат"
        );
        UiSmokeAssert.assertEquals(phaseBefore, FxDriver.onFxThread(controller.tarot::phase), description + ": фаза");
        UiSmokeAssert.assertEquals(
                slotCountBefore,
                FxDriver.onFxThread(controller.tarot::slotCount),
                description + ": число карт"
        );
        UiSmokeAssert.assertEquals(
                deckCounterBefore,
                FxDriver.onFxThread(() -> controller.deckCounter.getText()),
                description + ": счётчик колоды"
        );
    }

    public static void restoreDefaultWindowSize(Scene scene) throws Exception {
        Stage stage = FxDriver.onFxThread(() -> {
            if (scene.getWindow() instanceof Stage mainStage) {
                return mainStage;
            }
            throw new IllegalStateException("Сцена UI smoke не привязана к окну");
        });
        FxDriver.onFxThread(() -> {
            stage.setMaximized(false);
            stage.setWidth(SCENE_WIDTH);
            stage.setHeight(SCENE_HEIGHT);
            return null;
        });
        FxDriver.waitUntil(
                "окно возвращено к исходному размеру",
                () -> FxDriver.onFxThread(() -> Math.abs(stage.getWidth() - SCENE_WIDTH) <= LAYOUT_TOLERANCE_PIXELS
                && Math.abs(stage.getHeight() - SCENE_HEIGHT) <= LAYOUT_TOLERANCE_PIXELS),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.forceLayout(scene);
    }

    public static MagicButtonOverlay requiredMagicOverlay(TarotController controller) {
        MagicButtonOverlay overlay = controller.magicOverlay();
        if (overlay == null) {
            throw new IllegalStateException("Слой магических кнопок не создан");
        }
        return overlay;
    }

    public static void waitForMagicTargets(
            TarotController controller,
            int expectedCount,
            List<Integer> expectedSlots,
            String description
    ) throws Exception {
        FxDriver.waitUntil(description, () -> FxDriver.onFxThread(() -> {
            MagicButtonOverlay overlay = controller.magicOverlay();
            if (overlay == null) {
                return false;
            }
            overlay.refreshNow();
            if (overlay.buttonCount() != expectedCount) {
                return false;
            }
            if (!overlay.visibleSlotIndices().equals(expectedSlots)) {
                return false;
            }
            for (Integer slotIndex : expectedSlots) {
                if (overlay.buttonCenter(slotIndex).isEmpty()) {
                    return false;
                }
            }
            return true;
        }), FxDriver.SCENARIO_TIMEOUT_MS);
    }

    public static void waitForWelcomeText(TarotController controller, OracleTextVariants oracleText) throws Exception {
        waitForWelcomeText(controller, oracleText, new Messages(InterfaceLanguage.RU));
    }

    public static void waitForWelcomeText(TarotController controller, OracleTextVariants oracleText, Messages messages)
            throws Exception {
        FxDriver.waitUntil(
                "приветствие Оракула напечатано",
                () -> FxDriver.onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    return !chatText.isBlank()
                    && personalizedVariants(messages, oracleText.welcome()).contains(chatText);
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    public static void restoreHistoryFileProperty(String previousHistoryFile) {
        if (previousHistoryFile == null) {
            System.clearProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY);
        } else {
            System.setProperty(ReadingHistoryService.FILE_OVERRIDE_PROPERTY, previousHistoryFile);
        }
    }

    public static String resourceText(InterfaceLanguage language, String key) {
        Locale locale = language == InterfaceLanguage.EN ? Locale.ENGLISH : Locale.ROOT;
        return ResourceBundle.getBundle(ResourcePaths.MESSAGES_BUNDLE, locale).getString(key);
    }

    public static ScrollPane settingsTabScrollPaneInFx(TarotController controller, SettingsTab tab) {
        Node node = controller.settingsWindow().findNodeById(SettingsWindow.TAB_SCROLL_ID_PREFIX + tab.code());
        if (!(node instanceof ScrollPane scrollPane)) {
            throw new IllegalStateException("Не найден ScrollPane вкладки настроек: " + tab);
        }
        return scrollPane;
    }

    public static void assertGraphicsSectionOrderInFx(TarotController controller) {
        VBox content = controller.settingsWindow().graphicsTabContent();
        List<Node> sections = content.getChildrenUnmodifiable();
        UiSmokeAssert.assertEquals(4, sections.size(), "число секций вкладки Графика");
        assertSectionCaption(sections.get(0), SettingsWindow.WINDOW_SECTION_CAPTION_ID, "первая секция Графика");
        assertSectionCaption(sections.get(1), SettingsWindow.ANIMATIONS_SECTION_CAPTION_ID, "вторая секция Графика");
        assertSectionCaption(sections.get(2), SettingsWindow.ORACLE_SECTION_CAPTION_ID, "третья секция Графика");
        assertSectionCaption(
                sections.get(3),
                SettingsWindow.MAGIC_BUTTONS_SECTION_CAPTION_ID,
                "четвёртая секция Графика"
        );
        List<String> windowSectionIds = new ArrayList<>();
        for (Node child : ((VBox) sections.get(0)).getChildrenUnmodifiable()) {
            windowSectionIds.add(child.getId());
        }
        UiSmokeAssert.assertEquals(
                List.of(
                        SettingsWindow.WINDOW_SECTION_CAPTION_ID,
                        SettingsWindow.WINDOW_MODE_MAXIMIZED_ID,
                        SettingsWindow.WINDOW_MODE_1280X720_ID,
                        SettingsWindow.WINDOW_MODE_1600X900_ID,
                        SettingsWindow.WINDOW_MODE_1920X1080_ID,
                        SettingsWindow.WINDOW_MODE_FULLSCREEN_ID
                ),
                windowSectionIds,
                "состав секции Окно: пресеты, затем Полный экран"
        );
    }

    public static void assertSectionCaption(Node section, String expectedCaptionId, String description) {
        if (!(section instanceof VBox sectionBox) || sectionBox.getChildrenUnmodifiable().isEmpty()) {
            throw new IllegalStateException(description + ": секция должна быть непустым VBox");
        }
        UiSmokeAssert.assertEquals(
                expectedCaptionId,
                sectionBox.getChildrenUnmodifiable().getFirst().getId(),
                description + ": заголовок секции"
        );
    }

    public static boolean isScrollableInFx(ScrollPane scrollPane) {
        Node content = scrollPane.getContent();
        return content != null
                && scrollPane.getViewportBounds().getHeight() > 0.0
                && content.getBoundsInLocal().getHeight() > scrollPane.getViewportBounds().getHeight() + 5.0;
    }

    public static boolean isNodeVisibleInScrollPaneInFx(ScrollPane scrollPane, Node node) {
        if (node == null) {
            return false;
        }
        Node viewport = scrollPane.lookup(".viewport");
        if (viewport == null) {
            return false;
        }
        Bounds viewportBounds = boundsInScene(viewport);
        if (viewportBounds.getWidth() <= 0.0 || viewportBounds.getHeight() <= 0.0) {
            return false;
        }
        Bounds nodeBounds = boundsInScene(node);
        return nodeBounds.getMinY() >= viewportBounds.getMinY() - LAYOUT_TOLERANCE_PIXELS
                && nodeBounds.getMaxY() <= viewportBounds.getMaxY() + LAYOUT_TOLERANCE_PIXELS
                && nodeBounds.getMinX() >= viewportBounds.getMinX() - LAYOUT_TOLERANCE_PIXELS
                && nodeBounds.getMaxX() <= viewportBounds.getMaxX() + LAYOUT_TOLERANCE_PIXELS;
    }

    public static void setSettingsStageHeight(TarotController controller, double height) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().stage().setHeight(height);
            return null;
        });
        FxDriver.waitUntil(
                "окно настроек приняло высоту " + height,
                () -> FxDriver.onFxThread(() -> Math.abs(controller.settingsWindow().scene().getHeight() - height) <= 24.0),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        FxDriver.onFxThread(() -> {
            FxDriver.forceSettingsLayoutInFx(controller.settingsWindow());
            return null;
        });
    }

    public static void assertExportMagicSlotsInFx(TarotController controller) {
        MagicButtonOverlay overlay = requiredMagicOverlay(controller);
        UiSmokeAssert.assertEquals(9, overlay.buttonCount(), "число магических кнопок после завершения гадания");
        UiSmokeAssert.assertEquals(
                COMPLETED_READING_MAGIC_SLOTS,
                overlay.visibleSlotIndices(),
                "слоты магических кнопок после завершения гадания"
        );
        Node copyButton = controller.copyPredictionButton;
        Node exportButton = controller.exportPredictionButton;
        UiSmokeAssert.assertEquals(false, copyButton.isDisabled(), "кнопка Копировать активна после гадания");
        UiSmokeAssert.assertEquals(false, exportButton.isDisabled(), "кнопка Экспорт активна после гадания");
        double radius = overlay.buttonRadius();
        Bounds copyBounds = boundsInScene(copyButton);
        Bounds exportBounds = boundsInScene(exportButton);
        Point2D copyCenter = overlay.buttonCenter(7).orElseThrow();
        Point2D exportCenter = overlay.buttonCenter(8).orElseThrow();
        Point2D questionCenter = overlay.buttonCenter(5).orElseThrow();
        if (copyCenter.getY() + radius > copyBounds.getMinY() + LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    "Магическая кнопка копирования (слот 7) должна быть над кнопкой Копировать: center="
                    + copyCenter
                    + ", target="
                    + copyBounds
            );
        }
        if (exportCenter.getY() + radius > exportBounds.getMinY() + LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    "Магическая кнопка экспорта (слот 8) перекрывает кнопку Экспорт: center=" + exportCenter + ", target=" + exportBounds
            );
        }
        if (circleIntersectsBounds(questionCenter, radius, exportBounds)) {
            throw new IllegalStateException(
                    "Магическая кнопка вопроса (слот 5) перекрывает кнопку Экспорт: center="
                    + questionCenter
                    + ", target="
                    + exportBounds
            );
        }
        Bounds questionBounds = boundsInScene(controller.questionField);
        if (questionCenter.getX() <= questionBounds.getMinX() + questionBounds.getWidth() * 0.5) {
            throw new IllegalStateException(
                    "Магическая кнопка вопроса (слот 5) должна быть над правой частью поля вопроса: center=" + questionCenter
            );
        }
        if (copyCenter.distance(exportCenter) < radius * 2.0 - LAYOUT_TOLERANCE_PIXELS
                || copyCenter.distance(questionCenter) < radius * 2.0 - LAYOUT_TOLERANCE_PIXELS
                || exportCenter.distance(questionCenter) < radius * 2.0 - LAYOUT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    "Магические кнопки копирования, экспорта и вопроса перекрывают друг друга: "
                    + copyCenter
                    + ", "
                    + exportCenter
                    + ", "
                    + questionCenter
            );
        }
    }

    private static boolean circleIntersectsBounds(Point2D center, double radius, Bounds bounds) {
        double closestX = Math.clamp(center.getX(), bounds.getMinX(), bounds.getMaxX());
        double closestY = Math.clamp(center.getY(), bounds.getMinY(), bounds.getMaxY());
        double deltaX = center.getX() - closestX;
        double deltaY = center.getY() - closestY;
        double effectiveRadius = Math.max(0.0, radius - LAYOUT_TOLERANCE_PIXELS);
        return deltaX * deltaX + deltaY * deltaY < effectiveRadius * effectiveRadius;
    }

    public static OracleTextService deterministicOracleService() {
        return new OracleTextService(new Random(RANDOM_SEED));
    }

    public static ApplicationSettingsPreferences fixedSmokeApplicationPreferences() {
        return ApplicationSettingsPreferences.fixed(ApplicationSettings.defaults().withUserName(SMOKE_USER_NAME));
    }

    public static List<String> personalizedVariants(Messages messages, List<String> templates) {
        List<String> personalized = new ArrayList<>(templates.size());
        for (String template : templates) {
            personalized.add(messages.applyUserName(template));
        }
        return List.copyOf(personalized);
    }

    public static boolean isPartialOracleVariant(String text, List<String> variants) {
        if (text.isEmpty()) {
            return false;
        }
        for (String variant : variants) {
            if (variant.startsWith(text) && text.length() < variant.length()) {
                return true;
            }
        }
        return false;
    }

    public static void waitForAwaitingCovered(TarotController controller, int expectedSlotCount) throws Exception {
        FxDriver.waitUntil(
                "ожидание выбора обложек: " + expectedSlotCount,
                () -> FxDriver.onFxThread(() -> {
                    if (controller.tarot.phase() != TarotPhase.AWAITING_CHOICE
                    || controller.tarot.slotCount() != expectedSlotCount) {
                        return false;
                    }
                    for (int slotIndex = 0; slotIndex < expectedSlotCount; slotIndex++) {
                        if (controller.tarot.slotState(slotIndex) != SlotRevealState.COVERED) {
                            return false;
                        }
                    }
                    return true;
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    public static void waitForRevealedAndAwaiting(TarotController controller, int revealedSlotIndex) throws Exception {
        FxDriver.waitUntil(
                "раскрытие слота " + revealedSlotIndex,
                () -> FxDriver.onFxThread(() -> {
                    if (controller.tarot.phase() != TarotPhase.AWAITING_CHOICE) {
                        return false;
                    }
                    return controller.tarot.slotState(revealedSlotIndex) == SlotRevealState.REVEALED;
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    public static void waitForCompletedSpread(
            TarotController controller,
            OracleTextVariants oracleText,
            String previousPredictionText
    ) throws Exception {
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
                previousPredictionText,
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    public static void waitForSimultaneousIntroAndPrediction(TarotController controller, OracleTextVariants oracleText)
            throws Exception {
        FxDriver.waitUntil(
                "одновременный запуск вступления и предсказания",
                () -> FxDriver.onFxThread(() -> {
                    String chatText = controller.chat.getText();
                    String predictionText = controller.prediction.getText();
                    return !predictionText.isBlank() && isPartialOracleVariant(chatText, oracleText.intro());
                }),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
    }

    public static Bounds boundsInScene(Node node) {
        Objects.requireNonNull(node, "node");
        return node.localToScene(node.getLayoutBounds());
    }

    public static void assertPositionLabel(Scene scene, TarotController controller, String expectedText, int slotIndex)
            throws Exception {
        List<Label> labels = positionLabels(scene);
        Label foundLabel = null;
        for (Label label : labels) {
            if (label.isMouseTransparent()
                    && !label.isFocusTraversable()
                    && !label.isPickOnBounds()
                    && expectedText.equals(label.getText())) {
                foundLabel = label;
                break;
            }
        }
        if (foundLabel == null) {
            throw new IllegalStateException("Не найдена парящая подпись позиции: " + expectedText);
        }
        final Label positionLabel = foundLabel;
        FxDriver.waitUntil(
                "видимая парящая подпись позиции " + expectedText,
                () -> FxDriver.onFxThread(() -> positionLabel.isVisible()
                && positionLabel.getOpacity() >= LABEL_VISIBLE_OPACITY
                && positionLabel.getWidth() > LAYOUT_TOLERANCE_PIXELS
                && positionLabel.getHeight() > LAYOUT_TOLERANCE_PIXELS),
                FxDriver.SCENARIO_TIMEOUT_MS
        );
        double labelCenterX = FxDriver.onFxThread(() -> positionLabel.getLayoutX()
                + positionLabel.prefWidth(-1) * 0.5);
        int closestSlot = -1;
        double closestDistance = Double.MAX_VALUE;
        int slotCount = FxDriver.onFxThread(() -> controller.tarot.slotCount());
        for (int candidateIndex = 0; candidateIndex < slotCount; candidateIndex++) {
            int candidateSlotIndex = candidateIndex;
            Point2D candidateCenter = FxDriver.onFxThread(() -> controller.tarot.slotCenter(candidateSlotIndex));
            double distance = Math.abs(candidateCenter.getX() - labelCenterX);
            if (distance < closestDistance) {
                closestDistance = distance;
                closestSlot = candidateIndex;
            }
        }
        if (closestSlot != slotIndex || closestDistance > LABEL_OVER_SLOT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    "Подпись «"
                    + expectedText
                    + "» не над выбранным слотом "
                    + slotIndex
                    + ": ближайший слот "
                    + closestSlot
                    + ", расстояние "
                    + closestDistance
            );
        }
    }

    public static List<Label> positionLabels(Scene scene) throws Exception {
        return FxDriver.onFxThread(() -> positionLabelsInFx(scene));
    }

    public static List<Label> positionLabelsInFx(Scene scene) {
        List<Label> labels = new ArrayList<>();
        for (Node node : scene.getRoot().lookupAll(".position-label")) {
            if (node instanceof Label label) {
                labels.add(label);
            }
        }
        return labels;
    }

    public static void assertDefaultMagicCursor(Node canvasNode, String description) throws Exception {
        Cursor cursor = FxDriver.onFxThread(canvasNode::getCursor);
        assertDefaultMagicCursorValueInFx(cursor, description);
    }

    public static void assertDefaultMagicCursorValueInFx(Cursor cursor, String description) {
        Cursor expectedCursor = AppCursors.defaultCursor();
        if (!Objects.equals(expectedCursor, cursor)) {
            throw new IllegalStateException(
                    "Неожиданный курсор: " + description + ": ожидался " + expectedCursor + ", получен " + cursor
            );
        }
        if (cursor instanceof ImageCursor imageCursor) {
            assertMagicCursorImageInFx(imageCursor, description);
        } else if (!Cursor.DEFAULT.equals(cursor)) {
            throw new IllegalStateException(
                    "Курсор по умолчанию должен быть магическим ImageCursor или fallback-стрелкой: "
                    + description
                    + ", получен "
                    + cursor
            );
        }
    }

    public static void assertInteractiveCursorValueInFx(Cursor cursor, String description) {
        Cursor expectedCursor = AppCursors.interactiveCursor();
        if (!Objects.equals(expectedCursor, cursor)) {
            throw new IllegalStateException(
                    "Неожиданный курсор: " + description + ": ожидался " + expectedCursor + ", получен " + cursor
            );
        }
        if (cursor instanceof ImageCursor imageCursor) {
            assertMagicCursorImageInFx(imageCursor, description);
        } else if (!Cursor.HAND.equals(cursor)) {
            throw new IllegalStateException(
                    "Интерактивный курсор должен быть магическим ImageCursor или fallback-рукой: " + description + ", получен " + cursor
            );
        }
    }

    public static void assertMagicCursorImageInFx(ImageCursor imageCursor, String description) {
        assertMagicCursorImageInFx(imageCursor, description, AppCursors.HOTSPOT_X_PIXELS, AppCursors.HOTSPOT_Y_PIXELS);
    }

    public static void assertMagicCursorImageInFx(
            ImageCursor imageCursor,
            String description,
            double expectedHotspotX,
            double expectedHotspotY
    ) {
        Image cursorImage = imageCursor.getImage();
        if (cursorImage == null || cursorImage.isError()) {
            throw new IllegalStateException("Изображение магического курсора недоступно: " + description);
        }
        if (Math.abs(imageCursor.getHotspotX() - expectedHotspotX) > 0.001
                || Math.abs(imageCursor.getHotspotY() - expectedHotspotY) > 0.001) {
            throw new IllegalStateException(
                    "Неверный hotspot магического курсора: "
                    + imageCursor.getHotspotX()
                    + ", "
                    + imageCursor.getHotspotY()
                    + ": "
                    + description
            );
        }
        if (Math.abs(cursorImage.getWidth() - AppCursors.IMAGE_SIZE_PIXELS) > 0.5
                || Math.abs(cursorImage.getHeight() - AppCursors.IMAGE_SIZE_PIXELS) > 0.5) {
            throw new IllegalStateException(
                    "Неверный размер изображения магического курсора: "
                    + cursorImage.getWidth()
                    + "x"
                    + cursorImage.getHeight()
                    + ": "
                    + description
            );
        }
    }

    public static void assertAppMenuCursorsInFx(TarotController controller, String description) {
        assertInteractiveCursorValueInFx(controller.settingsMenu.getCursor(), description + ": кнопка меню");
        List<Node> menuItemNodes = new ArrayList<>(controller.appMenu().panel().lookupAll(".app-menu-item"));
        if (menuItemNodes.isEmpty()) {
            throw new IllegalStateException(description + ": не найдены пункты меню .app-menu-item");
        }
        for (Node menuItemNode : menuItemNodes) {
            assertInteractiveCursorValueInFx(menuItemNode.getCursor(), description + ": пункт меню");
        }
    }

    public static Label deckCounterLabelInFx(Scene scene, String description) {
        Node counterNode = scene.lookup("#deckCounter");
        if (!(counterNode instanceof Label counterLabel)) {
            throw new IllegalStateException("Не найден счётчик активной колоды #deckCounter: " + description);
        }
        return counterLabel;
    }

    public static void assertDeckCounter(Scene scene, String expectedText, String description) throws Exception {
        Label counterLabel = FxDriver.onFxThread(() -> deckCounterLabelInFx(scene, description));
        boolean isCounterVisible =
                FxDriver.onFxThread(() -> counterLabel.isVisible() && !counterLabel.getText().isBlank());
        if (!isCounterVisible) {
            throw new IllegalStateException("Счётчик активной колоды не виден: " + description);
        }
        UiSmokeAssert.assertEquals(expectedText, FxDriver.onFxThread(counterLabel::getText), description);
    }

    public static void assertPredictionRemainsScrollable(TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            Node scrollPaneNode = controller.prediction.lookup(".scroll-pane");
            if (!(scrollPaneNode instanceof ScrollPane scrollPane)
                    || scrollPane.getVbarPolicy() == ScrollBarPolicy.NEVER) {
                throw new IllegalStateException("Область предсказания перестала быть прокручиваемой");
            }
            return null;
        });
    }

    public static void assertCardTextFitsWithoutVerticalScrollBar(TarotController controller, String description)
            throws Exception {
        FxDriver.onFxThread(() -> {
            TextArea card = controller.card;
            assertNoVisibleVerticalScrollBar(card, description);
            assertCardContentFitsViewport(card, description);
            if (card.getScrollTop() != 0.0) {
                throw new IllegalStateException("Область карт прокручена вниз: " + description);
            }
            return null;
        });
    }

    public static void assertNoVisibleVerticalScrollBar(TextArea card, String description) {
        for (Node node : card.lookupAll(".scroll-bar")) {
            if (node instanceof ScrollBar scrollBar && scrollBar.getOrientation() == Orientation.VERTICAL) {
                boolean isVisible = scrollBar.isVisible()
                        && scrollBar.getOpacity() > 0.0
                        && scrollBar.getWidth() > 0.0
                        && scrollBar.getHeight() > 0.0;
                if (isVisible) {
                    throw new IllegalStateException("В области карт виден вертикальный скроллбар: " + description);
                }
            }
        }
    }

    public static void assertCardContentFitsViewport(TextArea card, String description) {
        Node contentNode = card.lookup(".content");
        Node viewportNode = card.lookup(".scroll-pane .viewport");
        if (!(contentNode instanceof Region content) || !(viewportNode instanceof Region viewport)) {
            throw new IllegalStateException("Не найдены узлы содержимого области карт: " + description);
        }
        double contentHeight = content.getLayoutBounds().getHeight();
        double viewportHeight = viewport.getLayoutBounds().getHeight();
        if (contentHeight > viewportHeight + FIT_TOLERANCE_PIXELS) {
            throw new IllegalStateException(
                    "Текст области карт обрезан ("
                    + description
                    + "): содержимое "
                    + contentHeight
                    + " больше видимой области "
                    + viewportHeight
            );
        }
    }

    public static Button findButton(Scene scene, String selector) {
        Node node = scene.lookup(selector);
        if (!(node instanceof Button button)) {
            throw new IllegalStateException("Не найдена кнопка: " + selector);
        }
        return button;
    }

    public static void assertLanguageUi(
            Scene scene,
            TarotController controller,
            Messages expectedMessages,
            String expectedQuestionPrompt,
            String expectedDeckCounter,
            String description
    ) throws Exception {
        assertDeckCounter(scene, expectedDeckCounter, description);
        ReadingButtonBindings defaultBindings = ReadingButtonBindings.defaults();
        UiSmokeAssert.assertEquals(
                expectedMessages.readingButtonLabel(defaultBindings.binding(0)),
                buttonText(scene, FULL_DECK_ONE_BUTTON_SELECTOR),
                description
        );
        UiSmokeAssert.assertEquals(
                expectedMessages.readingButtonLabel(defaultBindings.binding(1)),
                buttonText(scene, MAJOR_ARCANA_ONE_BUTTON_SELECTOR),
                description
        );
        UiSmokeAssert.assertEquals(
                expectedMessages.readingButtonLabel(defaultBindings.binding(2)),
                buttonText(scene, FULL_DECK_THREE_BUTTON_SELECTOR),
                description
        );
        UiSmokeAssert.assertEquals(
                expectedMessages.readingButtonLabel(defaultBindings.binding(3)),
                buttonText(scene, MAJOR_ARCANA_THREE_BUTTON_SELECTOR),
                description
        );
        UiSmokeAssert.assertEquals(
                expectedMessages.resetDeckLabel(),
                buttonText(scene, RESET_DECK_BUTTON_SELECTOR),
                description
        );
        UiSmokeAssert.assertEquals(
                expectedMessages.menuButtonLabel(),
                FxDriver.onFxThread(() -> controller.settingsMenu.getText()),
                description
        );
        UiSmokeAssert.assertEquals(
                expectedQuestionPrompt,
                FxDriver.onFxThread(() -> controller.questionField.getPromptText()),
                description
        );
        FxDriver.onFxThread(() -> {
            assertAppMenuStructureInFx(controller, expectedMessages);
            assertSettingsWindowLabelsInFx(controller, expectedMessages, description);
            return null;
        });
    }

    public static Button appMenuButtonInFx(TarotController controller, String itemId) {
        Node node = controller.appMenu().panel().lookup("#" + itemId);
        if (!(node instanceof Button button)) {
            throw new IllegalStateException("Не найден пункт меню приложения: #" + itemId);
        }
        return button;
    }

    public static Node settingsNodeInFx(TarotController controller, String nodeId) {
        SettingsWindow settingsWindow = controller.settingsWindow();
        Node node = settingsWindow.findNodeById(nodeId);
        if (node != null) {
            return node;
        }
        for (SettingsTab tab : SettingsTab.values()) {
            Node content = settingsWindow.tabContent(tab);
            if (content != null) {
                node = content.lookup("#" + nodeId);
                if (node != null) {
                    return node;
                }
            }
        }
        throw new IllegalStateException("Не найден элемент окна настроек: #" + nodeId);
    }

    public static Button settingsButtonInFx(TarotController controller, String buttonId) {
        Node node = settingsNodeInFx(controller, buttonId);
        if (!(node instanceof Button button)) {
            throw new IllegalStateException("Не найдена кнопка окна настроек: #" + buttonId);
        }
        return button;
    }

    public static CheckBox settingsCheckBoxInFx(TarotController controller, String checkBoxId) {
        Node node = settingsNodeInFx(controller, checkBoxId);
        if (!(node instanceof CheckBox checkBox)) {
            throw new IllegalStateException("Не найден флажок окна настроек: #" + checkBoxId);
        }
        return checkBox;
    }

    public static RadioButton settingsRadioButtonInFx(TarotController controller, String radioButtonId) {
        Node node = settingsNodeInFx(controller, radioButtonId);
        if (!(node instanceof RadioButton radioButton)) {
            throw new IllegalStateException("Не найдена радиокнопка окна настроек: #" + radioButtonId);
        }
        return radioButton;
    }

    public static Slider sliderInFx(TarotController controller, String sliderId) {
        Node node = settingsNodeInFx(controller, sliderId);
        if (!(node instanceof Slider slider)) {
            throw new IllegalStateException("Не найден ползунок окна настроек: #" + sliderId);
        }
        return slider;
    }

    @SuppressWarnings("unchecked")
    public static <T> ComboBox<T> comboBoxInFx(TarotController controller, String comboBoxId) {
        Node node = settingsNodeInFx(controller, comboBoxId);
        if (!(node instanceof ComboBox<?> comboBox)) {
            throw new IllegalStateException("Не найден выпадающий список окна настроек: #" + comboBoxId);
        }
        return (ComboBox<T>) comboBox;
    }

    public static Label labelInFx(TarotController controller, String labelId) {
        Node node = settingsNodeInFx(controller, labelId);
        if (!(node instanceof Label label)) {
            throw new IllegalStateException("Не найдена подпись окна настроек: #" + labelId);
        }
        return label;
    }

    public static String buttonText(Scene scene, String selector) throws Exception {
        Node node = FxDriver.onFxThread(() -> scene.lookup(selector));
        if (!(node instanceof Button button)) {
            throw new IllegalStateException("Не найдена кнопка: " + selector);
        }
        return FxDriver.onFxThread(button::getText);
    }

    public static void assertSelectedLanguage(TarotController controller, InterfaceLanguage expectedLanguage)
            throws Exception {
        for (InterfaceLanguage languageOption : InterfaceLanguage.values()) {
            boolean isSelected = FxDriver.onFxThread(() -> settingsRadioButtonInFx(
                    controller,
                    LANGUAGE_ITEM_ID_PREFIX + languageOption.code()
            )
                .isSelected());
            UiSmokeAssert.assertEquals(
                    languageOption == expectedLanguage,
                    isSelected,
                    "отметка активного языка " + expectedLanguage
            );
        }
    }

    public static void selectLanguage(TarotController controller, InterfaceLanguage language) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.APPLICATION);
            settingsRadioButtonInFx(controller, LANGUAGE_ITEM_ID_PREFIX + language.code()).fire();
            return null;
        });
    }

    public static void setMusicVolume(TarotController controller, double volumePercent) throws Exception {
        FxDriver.onFxThread(() -> {
            sliderInFx(controller, MUSIC_VOLUME_SLIDER_ID).setValue(volumePercent);
            return null;
        });
    }

    public static void setSfxVolume(TarotController controller, double volumePercent) throws Exception {
        FxDriver.onFxThread(() -> {
            sliderInFx(controller, SFX_VOLUME_SLIDER_ID).setValue(volumePercent);
            return null;
        });
    }

    public static void toggleMute(TarotController controller) throws Exception {
        FxDriver.onFxThread(() -> {
            controller.settingsWindow().selectTab(SettingsTab.SOUND);
            settingsCheckBoxInFx(controller, MUTE_ITEM_ID).fire();
            return null;
        });
    }

    public static void assertSoundControls(TarotController controller, SoundSettings expected, String description)
            throws Exception {
        FxDriver.onFxThread(() -> {
            UiSmokeAssert.assertEquals(
                    (double) expected.musicVolumePercent(),
                    sliderInFx(controller, MUSIC_VOLUME_SLIDER_ID).getValue(),
                    description + ": громкость музыки"
            );
            UiSmokeAssert.assertEquals(
                    (double) expected.sfxVolumePercent(),
                    sliderInFx(controller, SFX_VOLUME_SLIDER_ID).getValue(),
                    description + ": громкость эффектов"
            );
            UiSmokeAssert.assertEquals(
                    expected.musicVolumePercent() + "%",
                    labelInFx(controller, MUSIC_VOLUME_VALUE_ID).getText(),
                    description + ": подпись громкости музыки"
            );
            UiSmokeAssert.assertEquals(
                    expected.sfxVolumePercent() + "%",
                    labelInFx(controller, SFX_VOLUME_VALUE_ID).getText(),
                    description + ": подпись громкости эффектов"
            );
            for (MusicTheme musicTheme : MusicTheme.values()) {
                RadioButton themeItem = settingsRadioButtonInFx(controller, THEME_ITEM_ID_PREFIX + musicTheme.code());
                UiSmokeAssert.assertEquals(
                        musicTheme == expected.musicTheme(),
                        themeItem.isSelected(),
                        description + ": выбранная музыкальная тема " + musicTheme
                );
            }
            CheckBox muteItem = settingsCheckBoxInFx(controller, MUTE_ITEM_ID);
            UiSmokeAssert.assertEquals(expected.muted(), muteItem.isSelected(), description + ": mute");
            CheckBox speechItem = settingsCheckBoxInFx(controller, ORACLE_SPEECH_ITEM_ID);
            UiSmokeAssert.assertEquals(
                    expected.oracleSpeechEnabled(),
                    speechItem.isSelected(),
                    description + ": речь Оракула"
            );
            return null;
        });
    }

    public static int cardIdByName(TarotCatalog catalog, String cardName) {
        for (Card card : DeckKind.FULL.buildCards()) {
            if (catalog.cardName(card.id()).equals(cardName)) {
                return card.id();
            }
        }
        throw new IllegalStateException("Не найдена карта по названию: " + cardName);
    }

    public static int variantIndex(List<String> variants, String text, String description) {
        int index = variants.indexOf(text);
        if (index < 0) {
            throw new IllegalStateException(description + ": текст не входит в варианты: " + text);
        }
        return index;
    }

    public static int dailyVariantIndex(
            TarotCatalog catalog,
            Messages messages,
            int cardId,
            String prediction,
            String description
    ) {
        List<DailyPredictionVariant> variants = catalog.dailyPredictionVariants(cardId);
        for (int variantIndex = 0; variantIndex < variants.size(); variantIndex++) {
            if (messages.dailyPrediction(variants.get(variantIndex)).equals(prediction)) {
                return variantIndex;
            }
        }
        throw new IllegalStateException(description + ": дневное предсказание не входит в варианты: " + prediction);
    }

    public static int dailyVariantIndexByPrefix(
            TarotCatalog catalog,
            Messages messages,
            int cardId,
            String prefix,
            String description
    ) {
        List<DailyPredictionVariant> variants = catalog.dailyPredictionVariants(cardId);
        for (int variantIndex = 0; variantIndex < variants.size(); variantIndex++) {
            if (messages.dailyPrediction(variants.get(variantIndex)).startsWith(prefix)) {
                return variantIndex;
            }
        }
        throw new IllegalStateException(description + ": префикс не подходит ни одному дневному варианту: " + prefix);
    }

    public static String formatDailyPrediction(TarotCatalog catalog, Messages messages, int cardId, int variantIndex) {
        return messages.dailyPrediction(catalog.dailyPrediction(cardId, variantIndex));
    }

    public static void assertDailySections(
            String prediction,
            Messages messages,
            DailyPredictionVariant variant,
            String description
    ) {
        assertTextPart(prediction, messages.dailyEnergyLabel() + ": " + variant.energy(), description);
        assertTextPart(prediction, messages.dailyAttentionLabel() + ": " + variant.attention(), description);
        assertTextPart(prediction, messages.dailyAdviceLabel() + ": " + variant.advice(), description);
        assertTextPart(prediction, messages.dailyPossibilitiesLabel() + ": " + variant.possibilities(), description);
        assertTextPart(prediction, messages.dailyLessonLabel() + ": " + variant.lesson(), description);
    }

    private static void assertTextPart(String prediction, String expectedPart, String description) {
        if (!prediction.contains(expectedPart)) {
            throw new IllegalStateException(description + ": в предсказании нет секции «" + expectedPart + "»");
        }
    }

    public static int questionVariantIndex(
            TarotCatalog catalog,
            Messages messages,
            String question,
            int cardId,
            String prediction
    ) {
        List<String> variants = catalog.userPredictionVariants(cardId);
        for (int variantIndex = 0; variantIndex < variants.size(); variantIndex++) {
            if (messages.questionAnswer(question, variants.get(variantIndex)).equals(prediction)) {
                return variantIndex;
            }
        }
        throw new IllegalStateException("Предсказание вопроса не входит в варианты: " + prediction);
    }

    /**
     * Открывает изолированный контроллер на отдельном узле {@link Preferences}
     * и показывает его окно; каждый сценарий передаёт собственный узел, чтобы
     * настройки сценариев не смешивались.
     */
    public static ControllerSession openIsolatedController(Preferences node, String stageTitle) throws Exception {
        Objects.requireNonNull(node, "node");
        Objects.requireNonNull(stageTitle, "stageTitle");
        return FxDriver.onFxThread(() -> {
            OracleTextService oracleTextService = deterministicOracleService();
            FXMLLoader loader = new FXMLLoader(ScenarioSupport.class.getResource(ResourcePaths.FXML_VIEW));
            loader.setControllerFactory(controllerType -> {
                if (controllerType == TarotController.class) {
                    TarotControllerDependencies dependencies = new TarotControllerDependencies(
                            new InterfaceLanguagePreferences(node),
                            new SoundSettingsPreferences(node),
                            new KeyBindingsPreferences(node),
                            new GraphicsSettingsPreferences(node),
                            new TarotService(new Random(RANDOM_SEED)),
                            oracleTextService,
                            TYPING_FRAME_MILLIS,
                                location -> {},
                                location -> {},
                            SilentSoundEffects.INSTANCE,
                            SilentMusicEngine.INSTANCE,
                                () -> {},
                            new ApplicationSettingsPreferences(node)
                    );
                    return new TarotController(dependencies);
                }
                throw new IllegalStateException("Неожиданный контроллер FXML: " + controllerType.getName());
            });
            Parent root = loader.load();
            TarotController controller = loader.getController();
            Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT);
            scene.getStylesheets().add(ScenarioSupport.class.getResource(ResourcePaths.STYLES_CSS).toExternalForm());
            scene.getStylesheets().add(ScenarioSupport.class.getResource(ResourcePaths.THEME_CSS).toExternalForm());
            AppCursors.applyDefaultCursor(scene);
            Stage stage = new Stage();
            stage.setTitle(stageTitle);
            stage.setScene(scene);
            stage.show();
            return new ControllerSession(stage, scene, controller);
        });
    }

    /**
     * Закрывает окно изолированного контроллера, не завершая JavaFX runtime.
     */
    public static void closeIsolatedController(ControllerSession session) throws Exception {
        Objects.requireNonNull(session, "session");
        FxDriver.onFxThread(() -> {
            Platform.setImplicitExit(false);
            Stage stage = session.stage();
            stage.setScene(null);
            stage.close();
            return null;
        });
    }

    private ScenarioSupport() {
    }
}

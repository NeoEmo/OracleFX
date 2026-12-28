package org.fxstudy.oraclefx.controller;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingDefinition;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.service.content.ReadingRegistry;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettings;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettings;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBinding;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBindings;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.fxstudy.oraclefx.logic.service.settings.WindowMode;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.SmoothScroller;
import org.fxstudy.oraclefx.ui.internal.magic.KeyboardNavigationService;

/**
 * Модальное окно настроек приложения с вкладками «Звук», «Графика»,
 * «Управление» и «Приложение». Содержимое вкладок строится кодом и
 * стилизуется темой главного окна; вкладки доступны для расширения
 * следующими тикетами, а подписи обновляются на лету при смене языка.
 * Окно использует классическую клавиатурную навигацию без магических кнопок.
 */
public final class SettingsWindow {
    public static final String HEADER_ID = "settings-window-title";
    public static final String CLOSE_BUTTON_ID = "settings-close-button";
    public static final String TAB_PANE_ID = "settings-tabs";
    public static final String EXIT_BUTTON_ID = "settings-exit-button";
    public static final String CONTROLS_PANEL_ID = "controls-panel";
    public static final String CONTROLS_SCROLL_ID = "controls-scroll";
    public static final String CONTROLS_ACTION_LIST_ID = "controls-action-list";
    public static final String CONTROLS_ROW_ID_PREFIX = "controls-row-";
    public static final String CONTROLS_ACTION_LABEL_ID_PREFIX = "controls-action-";
    public static final String CONTROLS_KEY_BUTTON_ID_PREFIX = "controls-key-";
    public static final String CONTROLS_CAPTURE_STATUS_ID = "controls-capture-status";
    public static final String CONTROLS_RESET_BUTTON_ID = "controls-reset-defaults";
    public static final String CONTROLS_CONFLICT_OVERLAY_ID = "controls-conflict-overlay";
    public static final String CONTROLS_CONFLICT_TITLE_ID = "controls-conflict-title";
    public static final String CONTROLS_CONFLICT_MESSAGE_ID = "controls-conflict-message";
    public static final String CONTROLS_CONFLICT_REPLACE_ID = "controls-conflict-replace";
    public static final String CONTROLS_CONFLICT_CANCEL_ID = "controls-conflict-cancel";
    private static final String WINDOW_STYLE_CLASS = "settings-window-root";
    private static final String HEADER_BAR_STYLE_CLASS = "settings-window-header-bar";
    private static final String HEADER_STYLE_CLASS = "settings-window-header";
    private static final String CLOSE_BUTTON_STYLE_CLASS = "settings-window-close-button";
    private static final String CLOSE_ICON_STYLE_CLASS = "settings-window-close-icon";
    private static final String TAB_PANE_STYLE_CLASS = "settings-tabs";
    private static final String TAB_CONTENT_STYLE_CLASS = "settings-tab-content";
    private static final String TAB_SCROLL_STYLE_CLASS = "settings-tab-scroll";
    private static final String RADIO_STYLE_CLASS = "settings-radio";
    private static final String CHECK_STYLE_CLASS = "settings-check";
    private static final String VOLUME_CONTROL_STYLE_CLASS = "settings-volume-control";
    private static final String VOLUME_CAPTION_STYLE_CLASS = "settings-volume-caption";
    private static final String VOLUME_VALUE_STYLE_CLASS = "settings-volume-value";
    private static final String SLIDER_STYLE_CLASS = "settings-slider";
    private static final String SECTION_CAPTION_STYLE_CLASS = "settings-section-caption";
    private static final String GRAPHICS_SECTION_STYLE_CLASS = "settings-section";
    private static final String ANIMATIONS_GRID_STYLE_CLASS = "settings-animations-grid";
    private static final String FOOTER_STYLE_CLASS = "settings-window-footer";
    private static final String EXIT_BUTTON_STYLE_CLASS = "settings-exit-button";
    private static final String READING_ROW_STYLE_CLASS = "settings-reading-row";
    private static final String READING_LABEL_STYLE_CLASS = "settings-reading-slot-label";
    private static final String COMBO_STYLE_CLASS = "settings-combo-box";
    private static final double READING_SLOT_LABEL_MIN_WIDTH = 86.0;
    private static final double READING_ROW_SPACING = 10.0;
    private static final double CONFIRM_BUTTONS_SPACING = 10.0;
    private static final double CONFIRM_CARD_SPACING = 12.0;
    private static final int COMBO_VISIBLE_ROW_COUNT = 4;
    private static final String TAB_ID_PREFIX = "settings-tab-";
    private static final String TAB_CONTENT_ID_PREFIX = "settings-content-";
    public static final String TAB_SCROLL_ID_PREFIX = "settings-scroll-";
    private static final String LANGUAGE_ITEM_ID_PREFIX = "language-";
    private static final String THEME_ITEM_ID_PREFIX = "theme-";
    public static final String PARTICLES_TOGGLE_ID = "particlesToggle";
    public static final String CARD_ANIMATIONS_TOGGLE_ID = "cardAnimationsToggle";
    public static final String ORACLE_ANIMATIONS_TOGGLE_ID = "oracleAnimationsToggle";
    public static final String MAGIC_BUTTON_FLOAT_TOGGLE_ID = "magicButtonFloatToggle";
    public static final String SMOOTH_SCROLL_TOGGLE_ID = "smoothScrollToggle";
    public static final String INTERACTIVE_OBJECTS_TOGGLE_ID = "interactiveObjectsToggle";
    public static final String BACKGROUND_EVENTS_TOGGLE_ID = "backgroundEventsToggle";
    public static final String ANIMATIONS_TOGGLE_GRID_ID = "animationsToggleGrid";
    public static final String ANIMATIONS_SECTION_CAPTION_ID = "animationsSectionCaption";
    public static final String ORACLE_SECTION_CAPTION_ID = "oracleSectionCaption";
    public static final String ORACLE_VARIANT_FAST_ID = "oracleVariantFast";
    public static final String ORACLE_VARIANT_DETAILED_ID = "oracleVariantDetailed";
    public static final String MAGIC_BUTTONS_SECTION_CAPTION_ID = "magicButtonsSectionCaption";
    public static final String MAGIC_BUTTONS_TOGGLE_ID = "magicButtonsToggle";
    public static final String MAGIC_BUTTONS_SIZE_CAPTION_ID = "magicButtonsSizeCaption";
    public static final String MAGIC_BUTTONS_SIZE_SLIDER_ID = "magicButtonsSizeSlider";
    public static final String MAGIC_BUTTONS_SIZE_VALUE_ID = "magicButtonsSizeValue";
    public static final String WINDOW_SECTION_CAPTION_ID = "windowSectionCaption";
    public static final String WINDOW_MODE_MAXIMIZED_ID = "windowModeMaximized";
    public static final String WINDOW_MODE_1280X720_ID = "windowMode1280x720";
    public static final String WINDOW_MODE_1600X900_ID = "windowMode1600x900";
    public static final String WINDOW_MODE_1920X1080_ID = "windowMode1920x1080";
    public static final String WINDOW_MODE_FULLSCREEN_ID = "windowModeFullscreen";
    public static final String TYPING_SPEED_CAPTION_ID = "typingSpeedCaption";
    public static final String TYPING_SPEED_SLIDER_ID = "typingSpeedSlider";
    public static final String TYPING_SPEED_VALUE_ID = "typingSpeedValue";
    public static final String USER_NAME_CAPTION_ID = "userNameCaption";
    public static final String USER_NAME_FIELD_ID = "settingsUserNameField";
    public static final String USER_NAME_ERROR_ID = "settingsUserNameError";
    public static final String READING_BUTTONS_CAPTION_ID = "readingButtonsCaption";
    public static final String READING_SLOT_LABEL_ID_PREFIX = "readingSlotLabel-";
    public static final String READING_SLOT_READING_COMBO_ID_PREFIX = "readingSlotReading-";
    public static final String READING_SLOT_DECK_COMBO_ID_PREFIX = "readingSlotDeck-";
    public static final String READING_SLOT_MESSAGE_ID = "readingSlotMessage";
    public static final String CLEAR_HISTORY_BUTTON_ID = "settings-clear-history-button";
    public static final String CLEAR_HISTORY_CONFIRM_OVERLAY_ID = "settings-clear-history-confirm-overlay";
    public static final String CLEAR_HISTORY_CONFIRM_TITLE_ID = "settings-clear-history-confirm-title";
    public static final String CLEAR_HISTORY_CONFIRM_MESSAGE_ID = "settings-clear-history-confirm-message";
    public static final String CLEAR_HISTORY_CONFIRM_BUTTON_ID = "settings-clear-history-confirm";
    public static final String CLEAR_HISTORY_CANCEL_BUTTON_ID = "settings-clear-history-cancel";
    public static final String CLEAR_HISTORY_CONFIRM_ACCEPT_ID = CLEAR_HISTORY_CONFIRM_BUTTON_ID;
    public static final String CLEAR_HISTORY_CONFIRM_CANCEL_ID = CLEAR_HISTORY_CANCEL_BUTTON_ID;
    private static final String MUTE_ITEM_ID = "mute-toggle";
    private static final String ORACLE_SPEECH_ITEM_ID = "oracleSpeechToggle";
    private static final String MUSIC_THEME_CAPTION_ID = "musicThemeCaption";
    private static final String MUSIC_VOLUME_CAPTION_ID = "musicVolumeCaption";
    private static final String SFX_VOLUME_CAPTION_ID = "sfxVolumeCaption";
    private static final String MUSIC_VOLUME_VALUE_ID = "musicVolumeValue";
    private static final String SFX_VOLUME_VALUE_ID = "sfxVolumeValue";
    private static final String MUSIC_VOLUME_SLIDER_ID = "musicVolumeSlider";
    private static final String SFX_VOLUME_SLIDER_ID = "sfxVolumeSlider";
    private static final String LANGUAGE_CAPTION_ID = "settings-language-caption";
    private static final String ANIMATIONS_SECTION_LABEL_KEY = "settings.graphics.section.animations";
    private static final String ORACLE_SECTION_LABEL_KEY = "settings.graphics.section.oracle";
    private static final String ORACLE_VARIANT_FAST_LABEL_KEY = "settings.graphics.oracleVariant.fast";
    private static final String ORACLE_VARIANT_DETAILED_LABEL_KEY = "settings.graphics.oracleVariant.detailed";
    private static final String MAGIC_BUTTONS_SECTION_LABEL_KEY = "settings.graphics.section.magicButtons";
    private static final String WINDOW_SECTION_LABEL_KEY = "settings.graphics.section.window";
    private static final String CARD_ANIMATIONS_LABEL_KEY = "settings.graphics.cardAnimations";
    private static final String ORACLE_ANIMATIONS_LABEL_KEY = "settings.graphics.oracleAnimations";
    private static final String MAGIC_BUTTON_FLOAT_LABEL_KEY = "settings.graphics.magicButtonFloat";
    private static final String SMOOTH_SCROLL_LABEL_KEY = "settings.graphics.smoothScroll";
    private static final String TAB_HEADER_STYLE_CLASS = "tab";
    private static final String TAB_HEADER_FOCUS_PROPERTY = "oraclefx.settings.tabHeaderFocusInstalled";
    private static final double WINDOW_WIDTH = 680.0;
    private static final double WINDOW_HEIGHT = 680.0;
    private static final double MIN_WINDOW_WIDTH = 600.0;
    private static final double MIN_WINDOW_HEIGHT = 440.0;
    private static final double CLOSE_BUTTON_DIAMETER = 32.0;
    private static final double CLOSE_ICON_ARM_RADIUS = 6.0;
    private static final double CLOSE_ICON_STROKE_WIDTH = 2.2;
    private static final double VOLUME_BLOCK_INCREMENT = 5.0;
    private static final double VOLUME_MAJOR_TICK_UNIT = 25.0;
    private static final double MAGIC_BUTTON_SIZE_BLOCK_INCREMENT = 5.0;
    private static final double MAGIC_BUTTON_SIZE_MAJOR_TICK_UNIT = 20.0;
    private static final double TYPING_SPEED_BLOCK_INCREMENT = 5.0;
    private static final double TYPING_SPEED_MAJOR_TICK_UNIT = 20.0;
    private static final double VOLUME_SLIDER_PREF_WIDTH = 240.0;
    private static final double VOLUME_VALUE_MIN_WIDTH = 44.0;
    private static final double VOLUME_ROW_SPACING = 8.0;
    private final SettingsWindowActions actions;
    private final TransparentModalWindow modalWindow;
    private final Scene scene;
    private final VBox root;
    private final StackPane headerBar;
    private final Label headerLabel;
    private final Button closeButton;
    private final SVGPath closeIcon;
    private final TabPane tabPane;
    private final Map<SettingsTab, Tab> tabs = new EnumMap<>(SettingsTab.class);
    private final Map<SettingsTab, VBox> tabContents = new EnumMap<>(SettingsTab.class);
    private final Map<SettingsTab, ScrollPane> tabScrollPanes = new EnumMap<>(SettingsTab.class);
    private final Map<SettingsTab, SmoothScroller> tabScrollers = new EnumMap<>(SettingsTab.class);
    private final Map<SettingsTab, Node> tabHeaderNodes = new EnumMap<>(SettingsTab.class);
    private final Map<InterfaceLanguage, RadioButton> languageButtons = new EnumMap<>(InterfaceLanguage.class);
    private final Map<MusicTheme, RadioButton> themeButtons = new EnumMap<>(MusicTheme.class);
    private final Map<OracleVariant, RadioButton> oracleVariantButtons = new EnumMap<>(OracleVariant.class);
    private final Map<WindowMode, RadioButton> windowModeButtons = new EnumMap<>(WindowMode.class);
    private final ToggleGroup languageToggleGroup = new ToggleGroup();
    private final ToggleGroup musicThemeToggleGroup = new ToggleGroup();
    private final ToggleGroup oracleVariantToggleGroup = new ToggleGroup();
    private final ToggleGroup windowModeToggleGroup = new ToggleGroup();
    private final Label musicThemeCaption;
    private final Label musicVolumeCaption;
    private final Label sfxVolumeCaption;
    private final Label musicVolumeValue;
    private final Label sfxVolumeValue;
    private final Slider musicVolumeSlider;
    private final Slider sfxVolumeSlider;
    private final CheckBox muteCheckBox;
    private final CheckBox oracleSpeechCheckBox;
    private final CheckBox particlesCheckBox;
    private final CheckBox cardAnimationsCheckBox;
    private final CheckBox oracleAnimationsCheckBox;
    private final CheckBox magicButtonFloatCheckBox;
    private final CheckBox smoothScrollCheckBox;
    private final CheckBox interactiveObjectsCheckBox;
    private final CheckBox backgroundEventsCheckBox;
    private final Label animationsSectionCaption;
    private final Label oracleSectionCaption;
    private final Label magicButtonsSectionCaption;
    private final Label windowSectionCaption;
    private final CheckBox magicButtonsCheckBox;
    private final Label magicButtonsSizeCaption;
    private final Label magicButtonsSizeValue;
    private final Slider magicButtonsSizeSlider;
    private final Label languageCaption;
    private final Label typingSpeedCaption;
    private final Label typingSpeedValue;
    private final Slider typingSpeedSlider;
    private final Label userNameCaption;
    private final TextField userNameField;
    private final Label userNameError;
    private final Label readingButtonsCaption;
    private final Label readingSlotMessage;
    private final List<Label> readingSlotLabels = new ArrayList<>();
    private final List<ComboBox<ReadingId>> readingSlotCombos = new ArrayList<>();
    private final List<ComboBox<DeckKind>> deckSlotCombos = new ArrayList<>();
    private final Button clearHistoryButton;
    private final StackPane clearHistoryConfirmOverlay;
    private final Label clearHistoryConfirmTitle;
    private final Label clearHistoryConfirmMessage;
    private final Button clearHistoryConfirmButton;
    private final Button clearHistoryCancelButton;
    private final Button exitButton;
    private final KeyBindingsPanel keyBindingsPanel;
    private boolean isRefreshing;
    private boolean isConfirmingClearHistory;
    private boolean smoothScrollEnabled;
    private Messages messages;
    private ReadingButtonBindings readingButtonBindings = ReadingButtonBindings.defaults();
    private ReadingSlotMessage readingSlotMessageKind;
    private Runnable onHidden = () -> {};

    private enum ReadingSlotMessage {
        OCCUPIED,
        NO_FREE_DECK,
    }

    SettingsWindow(
            SettingsWindowActions actions,
            SoundSettings initialSettings,
            GraphicsSettings initialGraphicsSettings,
            ApplicationSettings initialApplicationSettings,
            KeyBindings initialKeyBindings,
            InterfaceLanguage initialLanguage
    ) {
        this.actions = Objects.requireNonNull(actions, "actions");
        GraphicsSettings graphicsSettings = Objects.requireNonNull(initialGraphicsSettings, "initialGraphicsSettings");
        ApplicationSettings applicationSettings =
                Objects.requireNonNull(initialApplicationSettings, "initialApplicationSettings");
        this.readingButtonBindings = applicationSettings.buttonBindings();
        Messages initialMessages = new Messages(Objects.requireNonNull(initialLanguage, "initialLanguage"));
        this.messages = initialMessages;
        KeyBindingsActions panelActions = actions::onKeyBindingsChanged;
        this.smoothScrollEnabled = graphicsSettings.smoothScrollEnabled();
        this.keyBindingsPanel = new KeyBindingsPanel(panelActions, initialMessages, initialKeyBindings);
        this.keyBindingsPanel.setSmoothScrollEnabled(this.smoothScrollEnabled);
        SoundSettings soundSettings = Objects.requireNonNull(initialSettings, "initialSettings");
        root = new VBox();
        root.getStyleClass().add(WINDOW_STYLE_CLASS);
        headerLabel = new Label();
        headerLabel.setId(HEADER_ID);
        headerLabel.getStyleClass().add(HEADER_STYLE_CLASS);
        headerLabel.setMaxWidth(Double.MAX_VALUE);
        headerLabel.setAlignment(Pos.CENTER);
        closeIcon = createCloseIcon();
        closeButton = new Button();
        closeButton.setId(CLOSE_BUTTON_ID);
        closeButton.getStyleClass().add(CLOSE_BUTTON_STYLE_CLASS);
        closeButton.setGraphic(closeIcon);
        closeButton.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        closeButton.setFocusTraversable(true);
        closeButton.setMinSize(CLOSE_BUTTON_DIAMETER, CLOSE_BUTTON_DIAMETER);
        closeButton.setPrefSize(CLOSE_BUTTON_DIAMETER, CLOSE_BUTTON_DIAMETER);
        closeButton.setAccessibleText(initialMessages.settingsCloseLabel());
        closeButton.setTooltip(new Tooltip(initialMessages.settingsCloseLabel()));
        closeButton.setOnAction(event -> hide());
        AppCursors.applyInteractiveCursor(closeButton);
        headerBar = new StackPane(headerLabel, closeButton);
        headerBar.getStyleClass().add(HEADER_BAR_STYLE_CLASS);
        headerBar.setAlignment(Pos.CENTER);
        StackPane.setAlignment(headerLabel, Pos.CENTER);
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
        tabPane = new TabPane();
        tabPane.setId(TAB_PANE_ID);
        tabPane.getStyleClass().add(TAB_PANE_STYLE_CLASS);
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        musicThemeCaption = new Label();
        musicThemeCaption.setId(MUSIC_THEME_CAPTION_ID);
        musicThemeCaption.getStyleClass().add(SECTION_CAPTION_STYLE_CLASS);
        musicVolumeCaption = createVolumeCaption(MUSIC_VOLUME_CAPTION_ID);
        musicVolumeValue = createVolumeValue(MUSIC_VOLUME_VALUE_ID);
        musicVolumeSlider = createVolumeSlider(MUSIC_VOLUME_SLIDER_ID, soundSettings.musicVolumePercent());
        musicVolumeSlider
            .valueProperty()
            .addListener((observable, oldValue, newValue) -> notifyMusicVolumeChanged(newValue.doubleValue()));
        sfxVolumeCaption = createVolumeCaption(SFX_VOLUME_CAPTION_ID);
        sfxVolumeValue = createVolumeValue(SFX_VOLUME_VALUE_ID);
        sfxVolumeSlider = createVolumeSlider(SFX_VOLUME_SLIDER_ID, soundSettings.sfxVolumePercent());
        sfxVolumeSlider
            .valueProperty()
            .addListener((observable, oldValue, newValue) -> notifySfxVolumeChanged(newValue.doubleValue()));
        muteCheckBox = new CheckBox();
        muteCheckBox.setId(MUTE_ITEM_ID);
        muteCheckBox.getStyleClass().add(CHECK_STYLE_CLASS);
        muteCheckBox.setOnAction(event -> actions.onMuteToggleRequested());
        AppCursors.applyInteractiveCursor(muteCheckBox);
        oracleSpeechCheckBox = new CheckBox();
        oracleSpeechCheckBox.setId(ORACLE_SPEECH_ITEM_ID);
        oracleSpeechCheckBox.getStyleClass().add(CHECK_STYLE_CLASS);
        oracleSpeechCheckBox.setOnAction(event -> actions.onOracleSpeechToggleRequested());
        AppCursors.applyInteractiveCursor(oracleSpeechCheckBox);
        languageCaption = new Label();
        languageCaption.setId(LANGUAGE_CAPTION_ID);
        languageCaption.getStyleClass().add(SECTION_CAPTION_STYLE_CLASS);
        animationsSectionCaption = createSectionCaption(ANIMATIONS_SECTION_CAPTION_ID);
        oracleSectionCaption = createSectionCaption(ORACLE_SECTION_CAPTION_ID);
        magicButtonsSectionCaption = createSectionCaption(MAGIC_BUTTONS_SECTION_CAPTION_ID);
        windowSectionCaption = createSectionCaption(WINDOW_SECTION_CAPTION_ID);
        particlesCheckBox = new CheckBox();
        particlesCheckBox.setId(PARTICLES_TOGGLE_ID);
        particlesCheckBox.getStyleClass().add(CHECK_STYLE_CLASS);
        particlesCheckBox.setSelected(graphicsSettings.particlesEnabled());
        particlesCheckBox.setOnAction(event -> actions.onParticlesToggleRequested());
        AppCursors.applyInteractiveCursor(particlesCheckBox);
        cardAnimationsCheckBox = new CheckBox();
        cardAnimationsCheckBox.setId(CARD_ANIMATIONS_TOGGLE_ID);
        cardAnimationsCheckBox.getStyleClass().add(CHECK_STYLE_CLASS);
        cardAnimationsCheckBox.setSelected(graphicsSettings.cardAnimationsEnabled());
        cardAnimationsCheckBox.setOnAction(event -> actions.onCardAnimationsToggleRequested());
        AppCursors.applyInteractiveCursor(cardAnimationsCheckBox);
        oracleAnimationsCheckBox = new CheckBox();
        oracleAnimationsCheckBox.setId(ORACLE_ANIMATIONS_TOGGLE_ID);
        oracleAnimationsCheckBox.getStyleClass().add(CHECK_STYLE_CLASS);
        oracleAnimationsCheckBox.setSelected(graphicsSettings.oracleAnimationsEnabled());
        oracleAnimationsCheckBox.setOnAction(event -> actions.onOracleAnimationsToggleRequested());
        AppCursors.applyInteractiveCursor(oracleAnimationsCheckBox);
        magicButtonFloatCheckBox = new CheckBox();
        magicButtonFloatCheckBox.setId(MAGIC_BUTTON_FLOAT_TOGGLE_ID);
        magicButtonFloatCheckBox.getStyleClass().add(CHECK_STYLE_CLASS);
        magicButtonFloatCheckBox.setSelected(graphicsSettings.magicButtonFloatEnabled());
        magicButtonFloatCheckBox.setOnAction(event -> actions.onMagicButtonFloatToggleRequested());
        AppCursors.applyInteractiveCursor(magicButtonFloatCheckBox);
        smoothScrollCheckBox = new CheckBox();
        smoothScrollCheckBox.setId(SMOOTH_SCROLL_TOGGLE_ID);
        smoothScrollCheckBox.getStyleClass().add(CHECK_STYLE_CLASS);
        smoothScrollCheckBox.setSelected(graphicsSettings.smoothScrollEnabled());
        smoothScrollCheckBox.setOnAction(event -> actions.onSmoothScrollToggleRequested());
        AppCursors.applyInteractiveCursor(smoothScrollCheckBox);
        interactiveObjectsCheckBox = new CheckBox();
        interactiveObjectsCheckBox.setId(INTERACTIVE_OBJECTS_TOGGLE_ID);
        interactiveObjectsCheckBox.getStyleClass().add(CHECK_STYLE_CLASS);
        interactiveObjectsCheckBox.setSelected(graphicsSettings.interactiveObjectsEnabled());
        interactiveObjectsCheckBox.setOnAction(event -> actions.onInteractiveObjectsToggleRequested());
        AppCursors.applyInteractiveCursor(interactiveObjectsCheckBox);
        backgroundEventsCheckBox = new CheckBox();
        backgroundEventsCheckBox.setId(BACKGROUND_EVENTS_TOGGLE_ID);
        backgroundEventsCheckBox.getStyleClass().add(CHECK_STYLE_CLASS);
        backgroundEventsCheckBox.setSelected(graphicsSettings.backgroundEventsEnabled());
        backgroundEventsCheckBox.setOnAction(event -> actions.onBackgroundEventsToggleRequested());
        AppCursors.applyInteractiveCursor(backgroundEventsCheckBox);
        magicButtonsCheckBox = new CheckBox();
        magicButtonsCheckBox.setId(MAGIC_BUTTONS_TOGGLE_ID);
        magicButtonsCheckBox.getStyleClass().add(CHECK_STYLE_CLASS);
        magicButtonsCheckBox.setSelected(graphicsSettings.magicButtonsVisible());
        magicButtonsCheckBox.setOnAction(event -> actions.onMagicButtonsToggleRequested());
        AppCursors.applyInteractiveCursor(magicButtonsCheckBox);
        magicButtonsSizeCaption = createVolumeCaption(MAGIC_BUTTONS_SIZE_CAPTION_ID);
        magicButtonsSizeValue = createVolumeValue(MAGIC_BUTTONS_SIZE_VALUE_ID);
        magicButtonsSizeSlider = new Slider(
                GraphicsSettings.MIN_MAGIC_BUTTONS_SIZE_PERCENT,
                GraphicsSettings.MAX_MAGIC_BUTTONS_SIZE_PERCENT,
                graphicsSettings.magicButtonsSizePercent()
        );
        magicButtonsSizeSlider.setId(MAGIC_BUTTONS_SIZE_SLIDER_ID);
        magicButtonsSizeSlider.setBlockIncrement(MAGIC_BUTTON_SIZE_BLOCK_INCREMENT);
        magicButtonsSizeSlider.setMajorTickUnit(MAGIC_BUTTON_SIZE_MAJOR_TICK_UNIT);
        magicButtonsSizeSlider.setMinorTickCount(0);
        magicButtonsSizeSlider.setPrefWidth(VOLUME_SLIDER_PREF_WIDTH);
        magicButtonsSizeSlider.getStyleClass().add(SLIDER_STYLE_CLASS);
        magicButtonsSizeSlider
            .valueProperty()
            .addListener((observable, oldValue, newValue) -> notifyMagicButtonsSizeChanged(newValue.doubleValue()));
        AppCursors.applyInteractiveCursor(magicButtonsSizeSlider);
        typingSpeedCaption = createVolumeCaption(TYPING_SPEED_CAPTION_ID);
        typingSpeedValue = createVolumeValue(TYPING_SPEED_VALUE_ID);
        typingSpeedSlider = new Slider(
                ApplicationSettings.MIN_TYPING_FRAME_MILLIS,
                ApplicationSettings.MAX_TYPING_FRAME_MILLIS,
                applicationSettings.typingFrameMillis()
        );
        typingSpeedSlider.setId(TYPING_SPEED_SLIDER_ID);
        typingSpeedSlider.setBlockIncrement(TYPING_SPEED_BLOCK_INCREMENT);
        typingSpeedSlider.setMajorTickUnit(TYPING_SPEED_MAJOR_TICK_UNIT);
        typingSpeedSlider.setMinorTickCount(0);
        typingSpeedSlider.setPrefWidth(VOLUME_SLIDER_PREF_WIDTH);
        typingSpeedSlider.getStyleClass().add(SLIDER_STYLE_CLASS);
        typingSpeedSlider
            .valueProperty()
            .addListener((observable, oldValue, newValue) -> notifyTypingSpeedChanged(newValue.doubleValue()));
        AppCursors.applyInteractiveCursor(typingSpeedSlider);
        userNameCaption = new Label();
        userNameCaption.setId(USER_NAME_CAPTION_ID);
        userNameCaption.getStyleClass().add(SECTION_CAPTION_STYLE_CLASS);
        userNameField = new TextField();
        userNameField.setId(USER_NAME_FIELD_ID);
        userNameField.setMaxWidth(Double.MAX_VALUE);
        userNameField.setFocusTraversable(true);
        userNameField.getStyleClass().add("settings-user-name-field");
        userNameField.setOnAction(event -> {
            commitUserNameField();
            event.consume();
        });
        userNameField
            .focusedProperty()
            .addListener((observable, wasFocused, isFocused) -> {
                if (!isFocused && !isRefreshing) {
                    handleUserNameFocusLost();
                }
            });
        AppCursors.applyTextCursor(userNameField);
        userNameError = new Label();
        userNameError.setId(USER_NAME_ERROR_ID);
        userNameError.getStyleClass().add("settings-inline-error");
        userNameError.setWrapText(true);
        userNameError.setMaxWidth(Double.MAX_VALUE);
        userNameError.setVisible(false);
        userNameError.setManaged(false);
        readingButtonsCaption = createSectionCaption(READING_BUTTONS_CAPTION_ID);
        readingSlotMessage = new Label();
        readingSlotMessage.setId(READING_SLOT_MESSAGE_ID);
        readingSlotMessage.getStyleClass().add("settings-reading-message");
        readingSlotMessage.setWrapText(true);
        readingSlotMessage.setMaxWidth(Double.MAX_VALUE);
        readingSlotMessage.setVisible(false);
        readingSlotMessage.setManaged(false);
        createReadingSlotControls();
        clearHistoryButton = new Button();
        clearHistoryButton.setId(CLEAR_HISTORY_BUTTON_ID);
        clearHistoryButton.getStyleClass().add("settings-clear-history-button");
        clearHistoryButton.setMaxWidth(Double.MAX_VALUE);
        clearHistoryButton.setOnAction(event -> showClearHistoryConfirmation());
        AppCursors.applyInteractiveCursor(clearHistoryButton);
        clearHistoryConfirmTitle = new Label();
        clearHistoryConfirmTitle.setId(CLEAR_HISTORY_CONFIRM_TITLE_ID);
        clearHistoryConfirmTitle.getStyleClass().add("settings-confirm-title");
        clearHistoryConfirmTitle.setMaxWidth(Double.MAX_VALUE);
        clearHistoryConfirmMessage = new Label();
        clearHistoryConfirmMessage.setId(CLEAR_HISTORY_CONFIRM_MESSAGE_ID);
        clearHistoryConfirmMessage.getStyleClass().add("settings-confirm-message");
        clearHistoryConfirmMessage.setWrapText(true);
        clearHistoryConfirmMessage.setMaxWidth(380.0);
        clearHistoryCancelButton = new Button();
        clearHistoryCancelButton.setId(CLEAR_HISTORY_CANCEL_BUTTON_ID);
        clearHistoryCancelButton.getStyleClass().add("settings-confirm-cancel");
        clearHistoryCancelButton.setOnAction(event -> cancelClearHistoryConfirmation());
        AppCursors.applyInteractiveCursor(clearHistoryCancelButton);
        clearHistoryConfirmButton = new Button();
        clearHistoryConfirmButton.setId(CLEAR_HISTORY_CONFIRM_BUTTON_ID);
        clearHistoryConfirmButton.getStyleClass().add("settings-confirm-accept");
        clearHistoryConfirmButton.setOnAction(event -> confirmClearHistory());
        AppCursors.applyInteractiveCursor(clearHistoryConfirmButton);
        HBox clearHistoryConfirmButtons =
                new HBox(CONFIRM_BUTTONS_SPACING, clearHistoryCancelButton, clearHistoryConfirmButton);
        clearHistoryConfirmButtons.setAlignment(Pos.CENTER_RIGHT);
        clearHistoryConfirmButtons.getStyleClass().add("settings-confirm-buttons");
        VBox clearHistoryConfirmCard = new VBox(
                CONFIRM_CARD_SPACING,
                clearHistoryConfirmTitle,
                clearHistoryConfirmMessage,
                clearHistoryConfirmButtons
        );
        clearHistoryConfirmCard.getStyleClass().add("settings-confirm-card");
        clearHistoryConfirmCard.setMaxWidth(440.0);
        clearHistoryConfirmCard.setMaxHeight(Region.USE_PREF_SIZE);
        clearHistoryConfirmOverlay = new StackPane(clearHistoryConfirmCard);
        clearHistoryConfirmOverlay.setId(CLEAR_HISTORY_CONFIRM_OVERLAY_ID);
        clearHistoryConfirmOverlay.getStyleClass().add("settings-confirm-overlay");
        clearHistoryConfirmOverlay.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        clearHistoryConfirmOverlay.setVisible(false);
        clearHistoryConfirmOverlay.setManaged(false);
        StackPane.setAlignment(clearHistoryConfirmCard, Pos.CENTER);
        exitButton = new Button();
        exitButton.setId(EXIT_BUTTON_ID);
        exitButton.getStyleClass().add(EXIT_BUTTON_STYLE_CLASS);
        exitButton.setOnAction(event -> actions.onExitRequested());
        AppCursors.applyInteractiveCursor(exitButton);
        buildTabs();
        tabPane
            .getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, previousTab, selectedTab) -> {
                SettingsTab selectedSettingsTab = tabFor(selectedTab);
                if (selectedSettingsTab != SettingsTab.CONTROLS) {
                    keyBindingsPanel.cancelPendingInteraction();
                }
                if (selectedSettingsTab != null) {
                    resetTabScroll(selectedSettingsTab);
                }
            });
        HBox footer = new HBox();
        footer.getStyleClass().add(FOOTER_STYLE_CLASS);
        footer.setAlignment(Pos.CENTER);
        exitButton.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(exitButton, Priority.ALWAYS);
        footer.getChildren().add(exitButton);
        tabPane.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        StackPane tabStack = new StackPane(tabPane, clearHistoryConfirmOverlay);
        tabStack.getStyleClass().add("settings-tab-stack");
        tabStack.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        VBox.setVgrow(tabStack, Priority.ALWAYS);
        root.getChildren().addAll(headerBar, tabStack, footer);
        scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        AppCursors.applyDefaultCursor(scene);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (keyBindingsPanel.handleKeyPressed(event)) {
                event.consume();
                return;
            }
            if (keyBindingsPanel.isConfirmingConflict()) {
                return;
            }
            if (event.getCode() == KeyCode.PAGE_UP || event.getCode() == KeyCode.PAGE_DOWN) {
                int pageDirection = event.getCode() == KeyCode.PAGE_DOWN ? 1 : -1;
                scrollActiveTabByPage(pageDirection);
                event.consume();
            }
        });
        scene
            .focusOwnerProperty()
            .addListener((observable, previousFocus, newFocus) -> {
                if (newFocus != null) {
                    scrollTabToFocusedNode(newFocus);
                }
            });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> {
            if (keyBindingsPanel.handleKeyReleased(event)) {
                event.consume();
            }
        });
        modalWindow = new TransparentModalWindow(scene, WINDOW_WIDTH, WINDOW_HEIGHT, MIN_WINDOW_WIDTH, MIN_WINDOW_HEIGHT, event -> hide());
        modalWindow.installHeaderDrag(headerBar, closeButton);
        SettingsKeyboardContext keyboardContext = new SettingsKeyboardContext(this, keyBindingsPanel);
        new KeyboardNavigationService(scene, keyBindingsPanel::keyBindings, slotIndex -> false, () -> isConfirmingClearHistory()
                ? clearHistoryConfirmFocusTargets()
                : keyboardContext.focusTargets(), () -> handleKeyboardBack(keyboardContext), keyboardContext::handleConfirm, event -> keyBindingsPanel.isCapturing());
    }

    private boolean handleKeyboardBack(SettingsKeyboardContext keyboardContext) {
        if (isConfirmingClearHistory()) {
            cancelClearHistoryConfirmation();
            return true;
        }
        return keyboardContext.handleBack();
    }

    public void show(Window owner) {
        Objects.requireNonNull(owner, "owner");
        boolean wasShowing = modalWindow.isShowing();
        if (!wasShowing) {
            keyBindingsPanel.resetScrollPosition();
            resetTabScrollPositions();
        }
        modalWindow.show(owner);
        if (!wasShowing) {
            relayoutContent();
            applyTabCursors();
            tabPane.requestFocus();
        }
    }

    public void hide() {
        resetClearHistoryConfirmation();
        keyBindingsPanel.cancelPendingInteraction();
        if (modalWindow.isShowing()) {
            modalWindow.hide();
            onHidden.run();
        }
    }

    public void close() {
        hide();
    }

    void setOnHidden(Runnable listener) {
        onHidden = Objects.requireNonNull(listener, "listener");
    }

    boolean isConfirmingClearHistory() {
        return isConfirmingClearHistory;
    }

    List<Node> clearHistoryConfirmFocusTargets() {
        if (!isConfirmingClearHistory) {
            return List.of();
        }
        return List.of(clearHistoryCancelButton, clearHistoryConfirmButton);
    }

    void cancelClearHistoryConfirmation() {
        if (!isConfirmingClearHistory) {
            return;
        }
        resetClearHistoryConfirmation();
        if (modalWindow.isShowing() && clearHistoryButton.getScene() != null) {
            clearHistoryButton.requestFocus();
        }
    }

    private void showClearHistoryConfirmation() {
        isConfirmingClearHistory = true;
        clearHistoryConfirmOverlay.setVisible(true);
        clearHistoryConfirmOverlay.setManaged(true);
        if (modalWindow.isShowing()) {
            root.applyCss();
            root.layout();
        }
        clearHistoryCancelButton.requestFocus();
        Platform.runLater(() -> {
            if (isConfirmingClearHistory) {
                clearHistoryCancelButton.requestFocus();
            }
        });
    }

    private void confirmClearHistory() {
        if (!isConfirmingClearHistory) {
            return;
        }
        resetClearHistoryConfirmation();
        actions.onClearHistoryRequested();
        if (modalWindow.isShowing() && clearHistoryButton.getScene() != null) {
            clearHistoryButton.requestFocus();
        }
    }

    private void resetClearHistoryConfirmation() {
        isConfirmingClearHistory = false;
        clearHistoryConfirmOverlay.setVisible(false);
        clearHistoryConfirmOverlay.setManaged(false);
    }

    public boolean isShowing() {
        return modalWindow.isShowing();
    }

    public Stage stage() {
        return modalWindow.stage();
    }

    public Scene scene() {
        return scene;
    }

    public TabPane tabPane() {
        return tabPane;
    }

    public VBox tabContent(SettingsTab tab) {
        Objects.requireNonNull(tab, "tab");
        return tabContents.get(tab);
    }

    public ScrollPane tabScrollPane(SettingsTab tab) {
        Objects.requireNonNull(tab, "tab");
        return tabScrollPanes.get(tab);
    }

    public VBox soundTabContent() {
        return tabContent(SettingsTab.SOUND);
    }

    public VBox graphicsTabContent() {
        return tabContent(SettingsTab.GRAPHICS);
    }

    public VBox controlsTabContent() {
        return tabContent(SettingsTab.CONTROLS);
    }

    public VBox applicationTabContent() {
        return tabContent(SettingsTab.APPLICATION);
    }

    KeyBindingsPanel keyBindingsPanel() {
        return keyBindingsPanel;
    }

    /**
     * Ищет элемент окна настроек по идентификатору, включая вкладки, ещё не
     * подключённые к скину выбранной вкладки.
     */
    public Node findNodeById(String nodeId) {
        Objects.requireNonNull(nodeId, "nodeId");
        Node node = root.lookup("#" + nodeId);
        if (node != null) {
            return node;
        }
        node = keyBindingsPanel.nodeById(nodeId);
        if (node != null) {
            return node;
        }
        for (VBox content : tabContents.values()) {
            node = content.lookup("#" + nodeId);
            if (node != null) {
                return node;
            }
        }
        for (ScrollPane scrollPane : tabScrollPanes.values()) {
            if (nodeId.equals(scrollPane.getId())) {
                return scrollPane;
            }
        }
        return null;
    }

    public void selectTab(SettingsTab tab) {
        Objects.requireNonNull(tab, "tab");
        Tab targetTab = tabs.get(tab);
        if (tabPane.getSelectionModel().getSelectedItem() != targetTab) {
            tabPane.getSelectionModel().select(targetTab);
        } else {
            resetTabScroll(tab);
        }
        if (modalWindow.isShowing()) {
            relayoutContent();
        }
    }

    void activateTab(SettingsTab tab) {
        Objects.requireNonNull(tab, "tab");
        selectTab(tab);
        Node tabHeader = tabHeaderNodes.get(tab);
        if (tabHeader != null && modalWindow.isShowing()) {
            tabHeader.requestFocus();
        }
    }

    public void refresh(
            Messages messages,
            InterfaceLanguage language,
            SoundSettings soundSettings,
            GraphicsSettings graphicsSettings,
            ApplicationSettings applicationSettings,
            KeyBindings keyBindings
    ) {
        Objects.requireNonNull(messages, "messages");
        Objects.requireNonNull(language, "language");
        Objects.requireNonNull(soundSettings, "soundSettings");
        Objects.requireNonNull(graphicsSettings, "graphicsSettings");
        Objects.requireNonNull(applicationSettings, "applicationSettings");
        Objects.requireNonNull(keyBindings, "keyBindings");
        this.messages = messages;
        stage().setTitle(messages.settingsWindowTitle());
        headerLabel.setText(messages.settingsWindowTitle());
        closeButton.setAccessibleText(messages.settingsCloseLabel());
        closeButton.setTooltip(new Tooltip(messages.settingsCloseLabel()));
        tabs.get(SettingsTab.SOUND).setText(messages.settingsSoundTabLabel());
        tabs.get(SettingsTab.GRAPHICS).setText(messages.settingsGraphicsTabLabel());
        tabs.get(SettingsTab.CONTROLS).setText(messages.settingsControlsTabLabel());
        tabs.get(SettingsTab.APPLICATION).setText(messages.settingsApplicationTabLabel());
        for (Map.Entry<MusicTheme, RadioButton> entry : themeButtons.entrySet()) {
            entry.getValue().setText(messages.musicThemeName(entry.getKey()));
        }
        musicThemeCaption.setText(messages.musicThemeLabel());
        musicVolumeCaption.setText(messages.musicVolumeLabel());
        sfxVolumeCaption.setText(messages.sfxVolumeLabel());
        muteCheckBox.setText(messages.muteLabel());
        oracleSpeechCheckBox.setText(messages.oracleSpeechLabel());
        languageCaption.setText(messages.languageLabel());
        typingSpeedCaption.setText(messages.typingSpeedLabel());
        refreshUserNameSection(messages, applicationSettings);
        particlesCheckBox.setText(messages.particlesLabel());
        cardAnimationsCheckBox.setText(localizedText(language, CARD_ANIMATIONS_LABEL_KEY));
        oracleAnimationsCheckBox.setText(localizedText(language, ORACLE_ANIMATIONS_LABEL_KEY));
        magicButtonFloatCheckBox.setText(localizedText(language, MAGIC_BUTTON_FLOAT_LABEL_KEY));
        smoothScrollCheckBox.setText(localizedText(language, SMOOTH_SCROLL_LABEL_KEY));
        interactiveObjectsCheckBox.setText(messages.interactiveObjectsLabel());
        backgroundEventsCheckBox.setText(messages.backgroundEventsLabel());
        animationsSectionCaption.setText(localizedText(language, ANIMATIONS_SECTION_LABEL_KEY));
        oracleSectionCaption.setText(localizedText(language, ORACLE_SECTION_LABEL_KEY));
        for (Map.Entry<OracleVariant, RadioButton> entry : oracleVariantButtons.entrySet()) {
            entry.getValue().setText(localizedText(language, oracleVariantLabelKey(entry.getKey())));
        }
        magicButtonsSectionCaption.setText(localizedText(language, MAGIC_BUTTONS_SECTION_LABEL_KEY));
        magicButtonsCheckBox.setText(messages.magicButtonsLabel());
        magicButtonsSizeCaption.setText(messages.magicButtonsSizeLabel());
        windowSectionCaption.setText(localizedText(language, WINDOW_SECTION_LABEL_KEY));
        for (Map.Entry<WindowMode, RadioButton> entry : windowModeButtons.entrySet()) {
            entry.getValue().setText(messages.windowModeLabel(entry.getKey()));
        }
        clearHistoryButton.setText(messages.clearHistoryLabel());
        clearHistoryConfirmTitle.setText(messages.clearHistoryConfirmTitle());
        clearHistoryConfirmMessage.setText(messages.clearHistoryConfirmMessage());
        clearHistoryConfirmButton.setText(messages.clearHistoryConfirmAcceptLabel());
        clearHistoryCancelButton.setText(messages.clearHistoryConfirmCancelLabel());
        keyBindingsPanel.refresh(messages, keyBindings);
        exitButton.setText(messages.exitLabel());
        refreshLanguageSelection(language);
        refreshMusicThemeSelection(soundSettings.musicTheme());
        refreshMuteSelection(soundSettings.muted());
        refreshOracleSpeechToggle(soundSettings.oracleSpeechEnabled());
        refreshParticlesSelection(graphicsSettings.particlesEnabled());
        refreshCardAnimationsSelection(graphicsSettings.cardAnimationsEnabled());
        refreshOracleAnimationsSelection(graphicsSettings.oracleAnimationsEnabled());
        refreshMagicButtonFloatSelection(graphicsSettings.magicButtonFloatEnabled());
        refreshSmoothScrollSelection(graphicsSettings.smoothScrollEnabled());
        refreshInteractiveObjectsSelection(graphicsSettings.interactiveObjectsEnabled());
        refreshBackgroundEventsSelection(graphicsSettings.backgroundEventsEnabled());
        refreshOracleVariantSelection(graphicsSettings.oracleVariant());
        refreshWindowModeSelection(graphicsSettings.windowMode());
        refreshMagicButtonsSelection(graphicsSettings.magicButtonsVisible());
        setSmoothScrollEnabled(graphicsSettings.smoothScrollEnabled());
        refreshVolumeValueLabels(messages, soundSettings);
        isRefreshing = true;
        try {
            musicVolumeSlider.setValue(soundSettings.musicVolumePercent());
            sfxVolumeSlider.setValue(soundSettings.sfxVolumePercent());
            magicButtonsSizeSlider.setValue(graphicsSettings.magicButtonsSizePercent());
            typingSpeedSlider.setValue(applicationSettings.typingFrameMillis());
        } finally {
            isRefreshing = false;
        }
        refreshMagicButtonsSize(messages, graphicsSettings.magicButtonsSizePercent());
        refreshTypingSpeed(messages, applicationSettings.typingFrameMillis());
        refreshReadingButtonControls(applicationSettings);
        if (modalWindow.isShowing()) {
            relayoutContent();
        }
    }

    public void refreshLanguageSelection(InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        for (Map.Entry<InterfaceLanguage, RadioButton> entry : languageButtons.entrySet()) {
            entry.getValue().setText(entry.getKey().nativeName());
            entry.getValue().setSelected(entry.getKey() == language);
        }
    }

    public void refreshMusicThemeSelection(MusicTheme musicTheme) {
        Objects.requireNonNull(musicTheme, "musicTheme");
        for (Map.Entry<MusicTheme, RadioButton> entry : themeButtons.entrySet()) {
            entry.getValue().setSelected(entry.getKey() == musicTheme);
        }
    }

    public void refreshMuteSelection(boolean muted) {
        muteCheckBox.setSelected(muted);
    }

    public void refreshOracleSpeechToggle(boolean enabled) {
        oracleSpeechCheckBox.setSelected(enabled);
    }

    void refreshParticlesSelection(boolean particlesEnabled) {
        particlesCheckBox.setSelected(particlesEnabled);
    }

    void refreshCardAnimationsSelection(boolean cardAnimationsEnabled) {
        cardAnimationsCheckBox.setSelected(cardAnimationsEnabled);
    }

    void refreshOracleAnimationsSelection(boolean oracleAnimationsEnabled) {
        oracleAnimationsCheckBox.setSelected(oracleAnimationsEnabled);
    }

    void refreshMagicButtonFloatSelection(boolean magicButtonFloatEnabled) {
        magicButtonFloatCheckBox.setSelected(magicButtonFloatEnabled);
    }

    void refreshSmoothScrollSelection(boolean smoothScrollEnabled) {
        smoothScrollCheckBox.setSelected(smoothScrollEnabled);
    }

    void refreshInteractiveObjectsSelection(boolean interactiveObjectsEnabled) {
        interactiveObjectsCheckBox.setSelected(interactiveObjectsEnabled);
    }

    void refreshBackgroundEventsSelection(boolean backgroundEventsEnabled) {
        backgroundEventsCheckBox.setSelected(backgroundEventsEnabled);
    }

    void refreshOracleVariantSelection(OracleVariant oracleVariant) {
        Objects.requireNonNull(oracleVariant, "oracleVariant");
        for (Map.Entry<OracleVariant, RadioButton> entry : oracleVariantButtons.entrySet()) {
            entry.getValue().setSelected(entry.getKey() == oracleVariant);
        }
    }

    public void refreshWindowModeSelection(WindowMode windowMode) {
        Objects.requireNonNull(windowMode, "windowMode");
        for (Map.Entry<WindowMode, RadioButton> entry : windowModeButtons.entrySet()) {
            entry.getValue().setSelected(entry.getKey() == windowMode);
        }
    }

    void setSmoothScrollEnabled(boolean smoothScrollEnabled) {
        this.smoothScrollEnabled = smoothScrollEnabled;
        keyBindingsPanel.setSmoothScrollEnabled(smoothScrollEnabled);
        for (SmoothScroller scroller : tabScrollers.values()) {
            scroller.setSmoothScrollEnabled(smoothScrollEnabled);
        }
    }

    void refreshMagicButtonsSelection(boolean magicButtonsVisible) {
        magicButtonsCheckBox.setSelected(magicButtonsVisible);
    }

    void refreshMagicButtonsSize(Messages messages, int sizePercent) {
        Objects.requireNonNull(messages, "messages");
        magicButtonsSizeValue.setText(messages.volumePercent(sizePercent));
        if (Math.abs(magicButtonsSizeSlider.getValue() - sizePercent) > 0.01) {
            isRefreshing = true;
            try {
                magicButtonsSizeSlider.setValue(sizePercent);
            } finally {
                isRefreshing = false;
            }
        }
    }

    void refreshTypingSpeed(Messages messages, int frameMillis) {
        Objects.requireNonNull(messages, "messages");
        typingSpeedValue.setText(messages.typingSpeedValue(frameMillis));
        if (Math.abs(typingSpeedSlider.getValue() - frameMillis) > 0.01) {
            isRefreshing = true;
            try {
                typingSpeedSlider.setValue(frameMillis);
            } finally {
                isRefreshing = false;
            }
        }
    }

    public void refreshVolumeValueLabels(Messages messages, SoundSettings soundSettings) {
        Objects.requireNonNull(messages, "messages");
        Objects.requireNonNull(soundSettings, "soundSettings");
        musicVolumeValue.setText(messages.volumePercent(soundSettings.musicVolumePercent()));
        sfxVolumeValue.setText(messages.volumePercent(soundSettings.sfxVolumePercent()));
    }

    SettingsTab activeTab() {
        Tab selectedTab = tabPane.getSelectionModel().getSelectedItem();
        for (Map.Entry<SettingsTab, Tab> entry : tabs.entrySet()) {
            if (entry.getValue() == selectedTab) {
                return entry.getKey();
            }
        }
        return SettingsTab.SOUND;
    }

    private SettingsTab tabFor(Tab selectedTab) {
        if (selectedTab == null) {
            return null;
        }
        for (Map.Entry<SettingsTab, Tab> entry : tabs.entrySet()) {
            if (entry.getValue() == selectedTab) {
                return entry.getKey();
            }
        }
        return null;
    }

    private void scrollActiveTabByPage(int pageDirection) {
        SettingsTab active = activeTab();
        if (active == SettingsTab.CONTROLS) {
            keyBindingsPanel.scrollByPage(pageDirection);
            return;
        }
        SmoothScroller scroller = tabScrollers.get(active);
        if (scroller != null) {
            scroller.scrollByPage(pageDirection);
        }
    }

    private void scrollTabToFocusedNode(Node focusedNode) {
        for (Map.Entry<SettingsTab, ScrollPane> entry : tabScrollPanes.entrySet()) {
            VBox content = tabContents.get(entry.getKey());
            if (content == null || !isDescendantOf(content, focusedNode)) {
                continue;
            }
            SmoothScroller scroller = tabScrollers.get(entry.getKey());
            if (scroller != null) {
                scroller.scrollToNode(focusedNode);
            }
            return;
        }
    }

    private static boolean isDescendantOf(Node ancestor, Node node) {
        for (Node current = node; current != null; current = current.getParent()) {
            if (current == ancestor) {
                return true;
            }
        }
        return false;
    }

    private void resetTabScrollPositions() {
        for (SettingsTab tab : tabScrollPanes.keySet()) {
            resetTabScroll(tab);
        }
    }

    private void resetTabScroll(SettingsTab tab) {
        SmoothScroller scroller = tabScrollers.get(tab);
        if (scroller != null) {
            scroller.scrollToStart();
        }
    }

    public Node tabHeader(SettingsTab tab) {
        Objects.requireNonNull(tab, "tab");
        return tabHeaderNodes.get(tab);
    }

    Optional<SettingsTab> tabForHeaderNode(Node candidate) {
        if (candidate == null) {
            return Optional.empty();
        }
        for (Map.Entry<SettingsTab, Node> entry : tabHeaderNodes.entrySet()) {
            if (entry.getValue() == candidate) {
                return Optional.of(entry.getKey());
            }
        }
        return Optional.empty();
    }

    Node exitButtonNode() {
        return exitButton;
    }

    Node closeButtonNode() {
        return closeButton;
    }

    List<Node> activeTabFocusTargets() {
        List<Node> focusTargets = new ArrayList<>();
        switch (activeTab()) {
            case SOUND -> {
                for (MusicTheme musicTheme : MusicTheme.values()) {
                    focusTargets.add(themeButtons.get(musicTheme));
                }
                focusTargets.add(musicVolumeSlider);
                focusTargets.add(sfxVolumeSlider);
                focusTargets.add(muteCheckBox);
                focusTargets.add(oracleSpeechCheckBox);
            }
            case GRAPHICS -> {
                for (WindowMode windowMode : WindowMode.values()) {
                    focusTargets.add(windowModeButtons.get(windowMode));
                }
                focusTargets.add(particlesCheckBox);
                focusTargets.add(cardAnimationsCheckBox);
                focusTargets.add(oracleAnimationsCheckBox);
                focusTargets.add(magicButtonFloatCheckBox);
                focusTargets.add(smoothScrollCheckBox);
                focusTargets.add(interactiveObjectsCheckBox);
                focusTargets.add(backgroundEventsCheckBox);
                focusTargets.add(oracleVariantButtons.get(OracleVariant.FAST));
                focusTargets.add(oracleVariantButtons.get(OracleVariant.DETAILED));
                focusTargets.add(magicButtonsCheckBox);
                focusTargets.add(magicButtonsSizeSlider);
            }
            case CONTROLS -> focusTargets.addAll(keyBindingsPanel.focusTargets());
            case APPLICATION -> {
                focusTargets.add(userNameField);
                for (InterfaceLanguage language : InterfaceLanguage.values()) {
                    focusTargets.add(languageButtons.get(language));
                }
                focusTargets.add(typingSpeedSlider);
                for (int slotIndex = 0; slotIndex < ReadingButtonBindings.SLOT_COUNT; slotIndex++) {
                    focusTargets.add(readingSlotCombos.get(slotIndex));
                    focusTargets.add(deckSlotCombos.get(slotIndex));
                }
                focusTargets.add(clearHistoryButton);
            }
        }
        return List.copyOf(focusTargets);
    }

    private void buildTabs() {
        for (SettingsTab settingsTab : SettingsTab.values()) {
            VBox content = new VBox();
            content.setId(TAB_CONTENT_ID_PREFIX + settingsTab.code());
            content.getStyleClass().add(TAB_CONTENT_STYLE_CLASS);
            populateTab(settingsTab, content);
            Node tabContentNode = content;
            if (settingsTab != SettingsTab.CONTROLS) {
                ScrollPane scrollPane = new ScrollPane(content);
                scrollPane.setId(TAB_SCROLL_ID_PREFIX + settingsTab.code());
                scrollPane.getStyleClass().add(TAB_SCROLL_STYLE_CLASS);
                scrollPane.setFitToWidth(true);
                scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
                scrollPane.setPannable(false);
                scrollPane.setFocusTraversable(false);
                tabScrollPanes.put(settingsTab, scrollPane);
                tabScrollers.put(settingsTab, new SmoothScroller(scrollPane, smoothScrollEnabled));
                tabContentNode = scrollPane;
            }
            Tab tab = new Tab();
            tab.setId(TAB_ID_PREFIX + settingsTab.code());
            tab.setContent(tabContentNode);
            tab.setClosable(false);
            tabs.put(settingsTab, tab);
            tabContents.put(settingsTab, content);
            tabPane.getTabs().add(tab);
        }
    }

    private void populateTab(SettingsTab settingsTab, VBox content) {
        switch (settingsTab) {
            case SOUND -> populateSoundTab(content);
            case GRAPHICS -> populateGraphicsTab(content);
            case CONTROLS -> {
                Node controlsView = keyBindingsPanel.view();
                VBox.setVgrow(controlsView, Priority.ALWAYS);
                content.getChildren().add(controlsView);
            }
            case APPLICATION -> populateApplicationTab(content);
            default -> throw new IllegalStateException("Неизвестная вкладка настроек: " + settingsTab);
        }
    }

    private void populateSoundTab(VBox content) {
        content.getChildren().add(musicThemeCaption);
        for (MusicTheme musicTheme : MusicTheme.values()) {
            RadioButton button = createRadioButton(THEME_ITEM_ID_PREFIX + musicTheme.code());
            button.setToggleGroup(musicThemeToggleGroup);
            button.setOnAction(event -> actions.onMusicThemeSelected(musicTheme));
            themeButtons.put(musicTheme, button);
            content.getChildren().add(button);
        }
        content.getChildren().add(createVolumeControl(musicVolumeCaption, musicVolumeSlider, musicVolumeValue));
        content.getChildren().add(createVolumeControl(sfxVolumeCaption, sfxVolumeSlider, sfxVolumeValue));
        content.getChildren().add(muteCheckBox);
        content.getChildren().add(oracleSpeechCheckBox);
    }

    private void populateGraphicsTab(VBox content) {
        createWindowModeButtons();
        content
            .getChildren()
            .add(
                    createGraphicsSection(
                            windowSectionCaption,
                            windowModeButtons.get(WindowMode.MAXIMIZED),
                            windowModeButtons.get(WindowMode.WINDOW_1280x720),
                            windowModeButtons.get(WindowMode.WINDOW_1600x900),
                            windowModeButtons.get(WindowMode.WINDOW_1920x1080),
                            windowModeButtons.get(WindowMode.FULLSCREEN)
                    )
            );
        VBox animationsSection = createGraphicsSection(animationsSectionCaption);
        animationsSection.getChildren().add(createAnimationsToggleGrid());
        content.getChildren().add(animationsSection);
        createOracleVariantButtons();
        content
            .getChildren()
            .add(
                    createGraphicsSection(
                            oracleSectionCaption,
                            oracleVariantButtons.get(OracleVariant.FAST),
                            oracleVariantButtons.get(OracleVariant.DETAILED)
                    )
            );
        content
            .getChildren()
            .add(
                    createGraphicsSection(
                            magicButtonsSectionCaption,
                            magicButtonsCheckBox,
                            createVolumeControl(magicButtonsSizeCaption, magicButtonsSizeSlider, magicButtonsSizeValue)
                    )
            );
    }

    private void createWindowModeButtons() {
        for (WindowMode windowMode : WindowMode.values()) {
            RadioButton button = createRadioButton(windowModeButtonId(windowMode));
            button.setToggleGroup(windowModeToggleGroup);
            button.setOnAction(event -> actions.onWindowModeSelected(windowMode));
            windowModeButtons.put(windowMode, button);
        }
    }

    private static String windowModeButtonId(WindowMode windowMode) {
        return switch (windowMode) {
            case MAXIMIZED -> WINDOW_MODE_MAXIMIZED_ID;
            case WINDOW_1280x720 -> WINDOW_MODE_1280X720_ID;
            case WINDOW_1600x900 -> WINDOW_MODE_1600X900_ID;
            case WINDOW_1920x1080 -> WINDOW_MODE_1920X1080_ID;
            case FULLSCREEN -> WINDOW_MODE_FULLSCREEN_ID;
        };
    }

    private void createOracleVariantButtons() {
        for (OracleVariant variant : OracleVariant.values()) {
            RadioButton button = createRadioButton(oracleVariantButtonId(variant));
            button.setToggleGroup(oracleVariantToggleGroup);
            button.setOnAction(event -> actions.onOracleVariantSelected(variant));
            oracleVariantButtons.put(variant, button);
        }
    }

    private static String oracleVariantButtonId(OracleVariant variant) {
        return switch (variant) {
            case FAST -> ORACLE_VARIANT_FAST_ID;
            case DETAILED -> ORACLE_VARIANT_DETAILED_ID;
        };
    }

    private static String oracleVariantLabelKey(OracleVariant variant) {
        return switch (variant) {
            case FAST -> ORACLE_VARIANT_FAST_LABEL_KEY;
            case DETAILED -> ORACLE_VARIANT_DETAILED_LABEL_KEY;
        };
    }

    private void populateApplicationTab(VBox content) {
        content.getChildren().add(userNameCaption);
        content.getChildren().add(userNameField);
        content.getChildren().add(userNameError);
        content.getChildren().add(languageCaption);
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            RadioButton button = createRadioButton(LANGUAGE_ITEM_ID_PREFIX + language.code());
            button.setToggleGroup(languageToggleGroup);
            button.setOnAction(event -> actions.onLanguageSelected(language));
            languageButtons.put(language, button);
            content.getChildren().add(button);
        }
        content.getChildren().add(createVolumeControl(typingSpeedCaption, typingSpeedSlider, typingSpeedValue));
        content.getChildren().add(readingButtonsCaption);
        for (int slotIndex = 0; slotIndex < ReadingButtonBindings.SLOT_COUNT; slotIndex++) {
            HBox row = new HBox(
                    READING_ROW_SPACING,
                    readingSlotLabels.get(slotIndex),
                    readingSlotCombos.get(slotIndex),
                    deckSlotCombos.get(slotIndex)
            );
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add(READING_ROW_STYLE_CLASS);
            HBox.setHgrow(readingSlotCombos.get(slotIndex), Priority.ALWAYS);
            HBox.setHgrow(deckSlotCombos.get(slotIndex), Priority.ALWAYS);
            content.getChildren().add(row);
        }
        content.getChildren().add(readingSlotMessage);
        content.getChildren().add(clearHistoryButton);
    }

    private void createReadingSlotControls() {
        for (int slotIndex = 0; slotIndex < ReadingButtonBindings.SLOT_COUNT; slotIndex++) {
            int slot = slotIndex;
            Label label = new Label();
            label.setId(READING_SLOT_LABEL_ID_PREFIX + slot);
            label.getStyleClass().add(READING_LABEL_STYLE_CLASS);
            label.setMinWidth(READING_SLOT_LABEL_MIN_WIDTH);
            ComboBox<ReadingId> readingCombo = createReadingCombo(slot);
            ComboBox<DeckKind> deckCombo = createDeckCombo(slot);
            readingCombo.setOnAction(event -> {
                if (!isRefreshing) {
                    handleReadingSelectionChanged(slot);
                }
            });
            deckCombo.setOnAction(event -> {
                if (!isRefreshing) {
                    handleDeckSelectionChanged(slot);
                }
            });
            readingSlotLabels.add(label);
            readingSlotCombos.add(readingCombo);
            deckSlotCombos.add(deckCombo);
        }
    }

    private static List<ReadingId> readingIds() {
        return ReadingRegistry.standard().definitions().stream().map(ReadingDefinition::readingId).toList();
    }

    private ComboBox<ReadingId> createReadingCombo(int slotIndex) {
        ComboBox<ReadingId> combo = new ComboBox<>();
        combo.setId(READING_SLOT_READING_COMBO_ID_PREFIX + slotIndex);
        combo.getStyleClass().add(COMBO_STYLE_CLASS);
        combo.setMaxWidth(Double.MAX_VALUE);
        combo.setFocusTraversable(true);
        combo.setVisibleRowCount(COMBO_VISIBLE_ROW_COUNT);
        combo.setConverter(new StringConverter<>() {
            @Override
            public String toString(ReadingId readingId) {
                return readingId == null ? "" : messages.readingName(readingId);
            }

            @Override
            public ReadingId fromString(String text) {
                return null;
            }
        });
        combo.setCellFactory(listView -> createReadingCell(slotIndex));
        combo.setButtonCell(createReadingCell(slotIndex));
        AppCursors.applyInteractiveCursor(combo);
        return combo;
    }

    private ComboBox<DeckKind> createDeckCombo(int slotIndex) {
        ComboBox<DeckKind> combo = new ComboBox<>();
        combo.setId(READING_SLOT_DECK_COMBO_ID_PREFIX + slotIndex);
        combo.getStyleClass().add(COMBO_STYLE_CLASS);
        combo.setMaxWidth(Double.MAX_VALUE);
        combo.setFocusTraversable(true);
        combo.setVisibleRowCount(COMBO_VISIBLE_ROW_COUNT);
        combo.setConverter(new StringConverter<>() {
            @Override
            public String toString(DeckKind deckKind) {
                return deckKind == null ? "" : messages.deckName(deckKind);
            }

            @Override
            public DeckKind fromString(String text) {
                return null;
            }
        });
        combo.setCellFactory(listView -> createDeckCell(slotIndex));
        combo.setButtonCell(createDeckCell(slotIndex));
        AppCursors.applyInteractiveCursor(combo);
        return combo;
    }

    private ListCell<ReadingId> createReadingCell(int slotIndex) {
        return new ListCell<>() {
            @Override
            protected void updateItem(ReadingId item, boolean empty) {
                super.updateItem(item, empty);
                setCursor(AppCursors.interactiveCursor());
                if (empty || item == null) {
                    applyOptionCellState(this, null, false);
                    return;
                }
                boolean unavailable = !hasFreeCompatibleDeckForReading(slotIndex, item);
                String label = messages.readingName(item);
                applyOptionCellState(
                        this,
                        unavailable ? messages.readingSlotNoFreeDeckOption(label) : label,
                        unavailable
                );
            }
        };
    }

    private ListCell<DeckKind> createDeckCell(int slotIndex) {
        return new ListCell<>() {
            @Override
            protected void updateItem(DeckKind item, boolean empty) {
                super.updateItem(item, empty);
                setCursor(AppCursors.interactiveCursor());
                if (empty || item == null) {
                    applyOptionCellState(this, null, false);
                    return;
                }
                boolean occupied = isDeckOccupiedByOtherSlot(slotIndex, item);
                String label = messages.deckName(item);
                applyOptionCellState(this, occupied ? messages.readingSlotOccupiedOption(label) : label, occupied);
            }
        };
    }

    private void applyOptionCellState(ListCell<?> cell, String text, boolean unavailable) {
        cell.setText(text);
        cell.setDisable(unavailable);
        if (unavailable) {
            if (!cell.getStyleClass().contains("settings-combo-option-unavailable")) {
                cell.getStyleClass().add("settings-combo-option-unavailable");
            }
        } else {
            cell.getStyleClass().remove("settings-combo-option-unavailable");
        }
    }

    private void refreshReadingComboDisplay(ComboBox<ReadingId> combo) {
        ListCell<ReadingId> buttonCell = combo.getButtonCell();
        if (buttonCell != null) {
            ReadingId value = combo.getValue();
            applyOptionCellState(buttonCell, value == null ? "" : messages.readingName(value), false);
        }
    }

    private void refreshDeckComboDisplay(ComboBox<DeckKind> combo) {
        ListCell<DeckKind> buttonCell = combo.getButtonCell();
        if (buttonCell != null) {
            DeckKind value = combo.getValue();
            applyOptionCellState(buttonCell, value == null ? "" : messages.deckName(value), false);
        }
    }

    private void refreshReadingButtonControls(ApplicationSettings applicationSettings) {
        refreshReadingButtonControls(applicationSettings.buttonBindings());
    }

    private void refreshReadingButtonControls(ReadingButtonBindings bindings) {
        isRefreshing = true;
        try {
            readingButtonsCaption.setText(messages.readingButtonsLabel());
            readingButtonBindings = bindings;
            List<ReadingId> availableReadings = readingIds();
            for (int slotIndex = 0; slotIndex < ReadingButtonBindings.SLOT_COUNT; slotIndex++) {
                ReadingButtonBinding binding = bindings.binding(slotIndex);
                readingSlotLabels.get(slotIndex).setText(messages.readingSlotLabel(slotIndex));
                ComboBox<ReadingId> readingCombo = readingSlotCombos.get(slotIndex);
                ComboBox<DeckKind> deckCombo = deckSlotCombos.get(slotIndex);
                readingCombo.setItems(FXCollections.observableArrayList(availableReadings));
                readingCombo.setValue(binding.readingId());
                deckCombo.setItems(FXCollections.observableArrayList(ReadingRegistry
                    .standard()
                    .supportedDecks(binding.readingId())
                ));
                deckCombo.setValue(binding.deckKind());
                refreshReadingComboDisplay(readingCombo);
                refreshDeckComboDisplay(deckCombo);
            }
            refreshReadingSlotMessage();
        } finally {
            isRefreshing = false;
        }
    }

    private void refreshReadingSlotMessage() {
        if (readingSlotMessageKind == null) {
            readingSlotMessage.setText("");
            readingSlotMessage.setVisible(false);
            readingSlotMessage.setManaged(false);
            return;
        }
        readingSlotMessage.setText(
                switch (readingSlotMessageKind) {
                    case OCCUPIED -> messages.readingSlotOccupiedHint();
                    case NO_FREE_DECK -> messages.readingSlotNoFreeDeckHint();
                }
        );
        readingSlotMessage.setVisible(true);
        readingSlotMessage.setManaged(true);
    }

    private void showReadingSlotMessage(ReadingSlotMessage messageKind) {
        readingSlotMessageKind = Objects.requireNonNull(messageKind, "messageKind");
        refreshReadingSlotMessage();
        if (modalWindow != null && modalWindow.isShowing()) {
            root.applyCss();
            root.layout();
        }
    }

    private boolean isPairOccupiedByOtherSlot(int slotIndex, ReadingButtonBinding candidate) {
        for (int otherSlot = 0; otherSlot < ReadingButtonBindings.SLOT_COUNT; otherSlot++) {
            if (otherSlot != slotIndex && readingButtonBindings.binding(otherSlot).equals(candidate)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasFreeCompatibleDeckForReading(int slotIndex, ReadingId readingId) {
        for (DeckKind deckKind : ReadingRegistry.standard().supportedDecks(readingId)) {
            if (!isPairOccupiedByOtherSlot(slotIndex, new ReadingButtonBinding(readingId, deckKind))) {
                return true;
            }
        }
        return false;
    }

    private ReadingId currentReadingForSlot(int slotIndex) {
        if (slotIndex < readingSlotCombos.size()) {
            ReadingId value = readingSlotCombos.get(slotIndex).getValue();
            if (value != null) {
                return value;
            }
        }
        return readingButtonBindings.binding(slotIndex).readingId();
    }

    private boolean isDeckOccupiedByOtherSlot(int slotIndex, DeckKind deckKind) {
        ReadingId readingId = currentReadingForSlot(slotIndex);
        if (!ReadingRegistry.standard().isCompatible(readingId, deckKind)) {
            return false;
        }
        return isPairOccupiedByOtherSlot(slotIndex, new ReadingButtonBinding(readingId, deckKind));
    }

    private DeckKind chooseFreeCompatibleDeck(int slotIndex, ReadingId readingId, DeckKind preferredDeck) {
        List<DeckKind> supportedDecks = ReadingRegistry.standard().supportedDecks(readingId);
        if (preferredDeck != null && supportedDecks.contains(preferredDeck)) {
            ReadingButtonBinding preferred = new ReadingButtonBinding(readingId, preferredDeck);
            if (!isPairOccupiedByOtherSlot(slotIndex, preferred)) {
                return preferredDeck;
            }
        }
        for (DeckKind deckKind : supportedDecks) {
            ReadingButtonBinding candidate = new ReadingButtonBinding(readingId, deckKind);
            if (!isPairOccupiedByOtherSlot(slotIndex, candidate)) {
                return deckKind;
            }
        }
        return null;
    }

    private void handleReadingSelectionChanged(int slotIndex) {
        ComboBox<ReadingId> readingCombo = readingSlotCombos.get(slotIndex);
        ReadingId readingId = readingCombo.getValue();
        if (readingId == null) {
            refreshReadingButtonControls(readingButtonBindings);
            return;
        }
        if (readingId == readingButtonBindings.binding(slotIndex).readingId()) {
            refreshReadingButtonControls(readingButtonBindings);
            return;
        }
        DeckKind selectedDeck = chooseFreeCompatibleDeck(slotIndex, readingId, deckSlotCombos
            .get(slotIndex)
            .getValue());
        if (selectedDeck == null) {
            refreshReadingButtonControls(readingButtonBindings);
            showReadingSlotMessage(ReadingSlotMessage.NO_FREE_DECK);
            return;
        }
        applyReadingButtonBinding(slotIndex, new ReadingButtonBinding(readingId, selectedDeck));
    }

    private void handleDeckSelectionChanged(int slotIndex) {
        ReadingId readingId = readingSlotCombos.get(slotIndex).getValue();
        DeckKind deckKind = deckSlotCombos.get(slotIndex).getValue();
        if (readingId == null || deckKind == null) {
            refreshReadingButtonControls(readingButtonBindings);
            return;
        }
        ReadingButtonBinding candidate;
        try {
            candidate = new ReadingButtonBinding(readingId, deckKind);
        } catch (IllegalArgumentException _) {
            refreshReadingButtonControls(readingButtonBindings);
            showReadingSlotMessage(ReadingSlotMessage.NO_FREE_DECK);
            return;
        }
        if (isPairOccupiedByOtherSlot(slotIndex, candidate)) {
            refreshReadingButtonControls(readingButtonBindings);
            showReadingSlotMessage(ReadingSlotMessage.OCCUPIED);
            return;
        }
        if (candidate.equals(readingButtonBindings.binding(slotIndex))) {
            refreshReadingButtonControls(readingButtonBindings);
            return;
        }
        applyReadingButtonBinding(slotIndex, candidate);
    }

    private void applyReadingButtonBinding(int slotIndex, ReadingButtonBinding binding) {
        ReadingButtonBindings updated;
        try {
            updated = readingButtonBindings.withBinding(slotIndex, binding);
        } catch (IllegalArgumentException _) {
            refreshReadingButtonControls(readingButtonBindings);
            showReadingSlotMessage(ReadingSlotMessage.OCCUPIED);
            return;
        }
        readingButtonBindings = updated;
        readingSlotMessageKind = null;
        refreshReadingButtonControls(updated);
        actions.onReadingButtonBindingChanged(slotIndex, binding);
    }

    private RadioButton createRadioButton(String buttonId) {
        RadioButton button = new RadioButton();
        button.setId(buttonId);
        button.getStyleClass().add(RADIO_STYLE_CLASS);
        AppCursors.applyInteractiveCursor(button);
        return button;
    }

    private Label createSectionCaption(String captionId) {
        Label caption = new Label();
        caption.setId(captionId);
        caption.getStyleClass().add(SECTION_CAPTION_STYLE_CLASS);
        return caption;
    }

    private VBox createGraphicsSection(Label caption, Node... controls) {
        VBox section = new VBox();
        section.getStyleClass().add(GRAPHICS_SECTION_STYLE_CLASS);
        section.getChildren().add(caption);
        section.getChildren().addAll(controls);
        return section;
    }

    private GridPane createAnimationsToggleGrid() {
        GridPane grid = new GridPane();
        grid.setId(ANIMATIONS_TOGGLE_GRID_ID);
        grid.getStyleClass().add(ANIMATIONS_GRID_STYLE_CLASS);
        for (int columnIndex = 0; columnIndex < 2; columnIndex++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(50.0);
            column.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(column);
        }
        List<CheckBox> toggles = List.of(
                particlesCheckBox,
                cardAnimationsCheckBox,
                oracleAnimationsCheckBox,
                magicButtonFloatCheckBox,
                smoothScrollCheckBox,
                interactiveObjectsCheckBox,
                backgroundEventsCheckBox
        );
        for (int toggleIndex = 0; toggleIndex < toggles.size(); toggleIndex++) {
            CheckBox toggle = toggles.get(toggleIndex);
            toggle.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(toggle, Priority.ALWAYS);
            grid.add(toggle, toggleIndex % 2, toggleIndex / 2);
        }
        return grid;
    }

    private Label createVolumeCaption(String captionId) {
        Label caption = new Label();
        caption.setId(captionId);
        caption.getStyleClass().add(VOLUME_CAPTION_STYLE_CLASS);
        return caption;
    }

    private Label createVolumeValue(String valueId) {
        Label value = new Label();
        value.setId(valueId);
        value.setAlignment(Pos.CENTER_RIGHT);
        value.setMinWidth(VOLUME_VALUE_MIN_WIDTH);
        value.getStyleClass().add(VOLUME_VALUE_STYLE_CLASS);
        return value;
    }

    private Slider createVolumeSlider(String sliderId, int initialValue) {
        Slider slider = new Slider(SoundSettings.MIN_VOLUME_PERCENT, SoundSettings.MAX_VOLUME_PERCENT, initialValue);
        slider.setId(sliderId);
        slider.setBlockIncrement(VOLUME_BLOCK_INCREMENT);
        slider.setMajorTickUnit(VOLUME_MAJOR_TICK_UNIT);
        slider.setMinorTickCount(0);
        slider.setPrefWidth(VOLUME_SLIDER_PREF_WIDTH);
        slider.getStyleClass().add(SLIDER_STYLE_CLASS);
        AppCursors.applyInteractiveCursor(slider);
        return slider;
    }

    private VBox createVolumeControl(Label caption, Slider slider, Label value) {
        HBox sliderRow = new HBox(VOLUME_ROW_SPACING, slider, value);
        sliderRow.setAlignment(Pos.CENTER_LEFT);
        VBox control = new VBox(VOLUME_ROW_SPACING, caption, sliderRow);
        control.getStyleClass().add(VOLUME_CONTROL_STYLE_CLASS);
        return control;
    }

    private void notifyMusicVolumeChanged(double volumePercent) {
        if (!isRefreshing) {
            actions.onMusicVolumeChanged(volumePercent);
        }
    }

    private void notifySfxVolumeChanged(double volumePercent) {
        if (!isRefreshing) {
            actions.onSfxVolumeChanged(volumePercent);
        }
    }

    private void notifyMagicButtonsSizeChanged(double sizePercent) {
        if (!isRefreshing) {
            actions.onMagicButtonsSizeChanged(sizePercent);
        }
    }

    private void notifyTypingSpeedChanged(double frameMillis) {
        if (!isRefreshing) {
            actions.onTypingSpeedChanged(frameMillis);
        }
    }

    void refreshUserNameSection(Messages messages, ApplicationSettings applicationSettings) {
        Objects.requireNonNull(messages, "messages");
        Objects.requireNonNull(applicationSettings, "applicationSettings");
        userNameCaption.setText(messages.settingsUserNameLabel());
        userNameField.setPromptText(messages.userNamePlaceholder());
        String userName = applicationSettings.userName().orElse("");
        if (!userNameField.isFocused() && !userName.equals(userNameField.getText())) {
            userNameField.setText(userName);
        }
        clearUserNameError();
    }

    private void handleUserNameFocusLost() {
        if (modalWindow != null && modalWindow.isShowing()) {
            commitUserNameField();
        }
    }

    private void commitUserNameField() {
        String normalized;
        try {
            normalized = ApplicationSettings.normalizeUserName(userNameField.getText());
        } catch (IllegalArgumentException exception) {
            showUserNameError(messages.userNameError());
            return;
        }
        userNameField.setText(normalized);
        clearUserNameError();
        actions.onUserNameChanged(normalized);
    }

    private void showUserNameError(String message) {
        userNameError.setText(message);
        userNameError.setVisible(true);
        userNameError.setManaged(true);
        if (modalWindow.isShowing()) {
            root.applyCss();
            root.layout();
        }
    }

    private void clearUserNameError() {
        userNameError.setText("");
        userNameError.setVisible(false);
        userNameError.setManaged(false);
    }

    private void relayoutContent() {
        root.applyCss();
        root.layout();
        configureTabHeaders();
    }

    private void applyTabCursors() {
        for (Node tabHeader : tabHeaderNodes.values()) {
            AppCursors.applyInteractiveCursor(tabHeader);
        }
    }

    private void configureTabHeaders() {
        if (root.getScene() == null) {
            return;
        }
        List<Node> headers = new ArrayList<>();
        for (Node candidate : root.lookupAll("." + TAB_HEADER_STYLE_CLASS)) {
            if (candidate.getStyleClass().contains(TAB_HEADER_STYLE_CLASS)) {
                headers.add(candidate);
            }
        }
        headers.sort(Comparator.comparingDouble(this::tabHeaderMinX));
        SettingsTab[] orderedTabs = SettingsTab.values();
        int headerCount = Math.min(headers.size(), orderedTabs.length);
        for (int headerIndex = 0; headerIndex < headerCount; headerIndex++) {
            Node header = headers.get(headerIndex);
            tabHeaderNodes.put(orderedTabs[headerIndex], header);
            configureTabHeader(header);
        }
    }

    private double tabHeaderMinX(Node header) {
        Bounds bounds = header.localToScene(header.getBoundsInLocal());
        return bounds == null ? Double.MAX_VALUE : bounds.getMinX();
    }

    private void configureTabHeader(Node header) {
        header.setFocusTraversable(true);
        if (Boolean.TRUE.equals(header.getProperties().get(TAB_HEADER_FOCUS_PROPERTY))) {
            return;
        }
        header.getProperties().put(TAB_HEADER_FOCUS_PROPERTY, Boolean.TRUE);
        header.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> header.requestFocus());
        header.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.isConsumed() || event.getCode() != KeyCode.SPACE) {
                return;
            }
            tabForHeaderNode(header).ifPresent(this::selectTab);
            event.consume();
        });
    }

    private static String localizedText(InterfaceLanguage language, String key) {
        Locale locale = language == InterfaceLanguage.EN ? Locale.ENGLISH : Locale.ROOT;
        return ResourceBundle.getBundle(ResourcePaths.MESSAGES_BUNDLE, locale).getString(key);
    }

    private static SVGPath createCloseIcon() {
        double armRadius = CLOSE_ICON_ARM_RADIUS;
        SVGPath icon = new SVGPath();
        icon.setContent(String.format(
                Locale.ROOT,
                "M %.2f %.2f L %.2f %.2f M %.2f %.2f L %.2f %.2f",
                -armRadius,
                -armRadius,
                armRadius,
                armRadius,
                armRadius,
                -armRadius,
                -armRadius,
                armRadius
        ));
        icon.getStyleClass().add(CLOSE_ICON_STYLE_CLASS);
        icon.setFill(Color.TRANSPARENT);
        icon.setStrokeWidth(CLOSE_ICON_STROKE_WIDTH);
        icon.setStrokeLineCap(StrokeLineCap.ROUND);
        icon.setStrokeLineJoin(StrokeLineJoin.ROUND);
        icon.setMouseTransparent(true);
        return icon;
    }
}

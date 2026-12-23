package org.fxstudy.oraclefx.controller;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Control;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.OracleText;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.model.spread.SpreadSession;
import org.fxstudy.oraclefx.logic.service.audio.MusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.OracleBlipRhythm;
import org.fxstudy.oraclefx.logic.service.audio.OracleBlipVariation;
import org.fxstudy.oraclefx.logic.service.audio.SilentMusicEngine;
import org.fxstudy.oraclefx.logic.service.audio.SilentSoundEffects;
import org.fxstudy.oraclefx.logic.service.audio.SoundEffects;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.game.TarotService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.logic.service.link.LinkOpener;
import org.fxstudy.oraclefx.logic.service.link.ResilientLinkOpener;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettingsPreferences;
import org.fxstudy.oraclefx.ui.OracleView;
import org.fxstudy.oraclefx.ui.TarotView;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.AutoHeightTextArea;
import org.fxstudy.oraclefx.ui.internal.Typewriter;

public class TarotController {
    private static final long TYPING_FRAME_MILLIS = 50L;
    private static final String LANGUAGE_ITEM_ID_PREFIX = "language-";
    private static final String THEME_ITEM_ID_PREFIX = "theme-";
    private static final String LINK_ITEM_ID_PREFIX = "link-";
    private static final String MUSIC_VOLUME_ITEM_ID = "music-volume-item";
    private static final String SFX_VOLUME_ITEM_ID = "sfx-volume-item";
    private static final String MUSIC_VOLUME_CAPTION_ID = "musicVolumeCaption";
    private static final String SFX_VOLUME_CAPTION_ID = "sfxVolumeCaption";
    private static final String MUSIC_VOLUME_VALUE_ID = "musicVolumeValue";
    private static final String SFX_VOLUME_VALUE_ID = "sfxVolumeValue";
    private static final String MUSIC_VOLUME_SLIDER_ID = "musicVolumeSlider";
    private static final String SFX_VOLUME_SLIDER_ID = "sfxVolumeSlider";
    private static final String MUTE_ITEM_ID = "mute-toggle";
    private static final double VOLUME_BLOCK_INCREMENT = 5.0;
    private static final double VOLUME_MAJOR_TICK_UNIT = 25.0;
    private static final double VOLUME_SLIDER_PREF_WIDTH = 190.0;
    private static final double VOLUME_VALUE_MIN_WIDTH = 44.0;
    private static final double VOLUME_ROW_SPACING = 8.0;
    private static final double SETTINGS_MENU_WINDOW_MARGIN = 16.0;
    private static final String CARDS_TEXT_SEPARATOR = "\n\n";
    private static final String RESHUFFLE_PROMPT_SEPARATOR = " ";
    private static final LinkOpener UNAVAILABLE_LINK_OPENER =
            location -> {
        throw new IllegalStateException("Link opener is not configured");
    };
    public TextArea chat;
    public TextArea prediction;
    public TextArea card;
    public TextField questionField;
    @FXML
    public Button fullDeckOneButton;
    @FXML
    public Button majorArcanaOneButton;
    @FXML
    public Button fullDeckThreeButton;
    @FXML
    public Button majorArcanaThreeButton;
    @FXML
    public Button resetDeckButton;
    @FXML
    public MenuButton settingsMenu;
    @FXML
    public Label deckCounter;
    @FXML
    public OracleView oracle;
    @FXML
    public TarotView tarot;
    private final TarotService tarotService;
    private final long typingFrameMillis;
    private final InterfaceLanguagePreferences languagePreferences;
    private final SoundSettingsPreferences soundPreferences;
    private final ResilientLinkOpener linkOpener;
    private final SoundEffects soundEffects;
    private final MusicEngine musicEngine;
    private final Random oracleBlipRandom = new Random();
    private final Map<InterfaceLanguage, RadioMenuItem> languageItems = new EnumMap<>(InterfaceLanguage.class);
    private final Map<MusicTheme, RadioMenuItem> themeItems = new EnumMap<>(MusicTheme.class);
    private final Map<ExternalLink, MenuItem> linkItems = new EnumMap<>(ExternalLink.class);
    private final ToggleGroup languageToggleGroup = new ToggleGroup();
    private final ToggleGroup musicThemeToggleGroup = new ToggleGroup();
    private Slider musicVolumeSlider;
    private Slider sfxVolumeSlider;
    private Label musicVolumeCaption;
    private Label sfxVolumeCaption;
    private Label musicVolumeValue;
    private Label sfxVolumeValue;
    private CheckMenuItem muteItem;
    private SoundSettings soundSettings;
    private InterfaceLanguage language;
    private Messages messages;
    private OracleText oracleText;
    private Typewriter chatTypewriter;
    private Typewriter cardTypewriter;
    private Typewriter predictionTypewriter;
    private OracleBlipRhythm oracleBlipRhythm;
    private DeckKind activeDeck = DeckKind.FULL;
    private SpreadSession currentSession;
    private long interactionGeneration;
    private boolean isQuestionPromptAccepted;

    public TarotController() {
        this(
                InterfaceLanguagePreferences.applicationDefaults(),
                SoundSettingsPreferences.applicationDefaults(),
                new TarotService(),
                TYPING_FRAME_MILLIS,
                UNAVAILABLE_LINK_OPENER,
                TarotController::copyLinkToClipboard,
                SilentSoundEffects.INSTANCE
        );
    }

    public TarotController(InterfaceLanguagePreferences languagePreferences) {
        this(languagePreferences, SoundSettingsPreferences.applicationDefaults());
    }

    public TarotController(InterfaceLanguagePreferences languagePreferences, SoundSettingsPreferences soundPreferences) {
        this(
                languagePreferences,
                soundPreferences,
                new TarotService(),
                TYPING_FRAME_MILLIS,
                UNAVAILABLE_LINK_OPENER,
                TarotController::copyLinkToClipboard,
                SilentSoundEffects.INSTANCE
        );
    }

    public TarotController(
            InterfaceLanguagePreferences languagePreferences,
            SoundSettingsPreferences soundPreferences,
            LinkOpener linkOpener
    ) {
        this(
                languagePreferences,
                soundPreferences,
                new TarotService(),
                TYPING_FRAME_MILLIS,
                linkOpener,
                TarotController::copyLinkToClipboard,
                SilentSoundEffects.INSTANCE
        );
    }

    public TarotController(
            InterfaceLanguagePreferences languagePreferences,
            SoundSettingsPreferences soundPreferences,
            LinkOpener linkOpener,
            SoundEffects soundEffects
    ) {
        this(
                languagePreferences,
                soundPreferences,
                new TarotService(),
                TYPING_FRAME_MILLIS,
                linkOpener,
                TarotController::copyLinkToClipboard,
                soundEffects
        );
    }

    public TarotController(
            InterfaceLanguagePreferences languagePreferences,
            SoundSettingsPreferences soundPreferences,
            LinkOpener linkOpener,
            SoundEffects soundEffects,
            MusicEngine musicEngine
    ) {
        this(
                languagePreferences,
                soundPreferences,
                new TarotService(),
                TYPING_FRAME_MILLIS,
                linkOpener,
                TarotController::copyLinkToClipboard,
                soundEffects,
                musicEngine
        );
    }

    public TarotController(
            InterfaceLanguagePreferences languagePreferences,
            TarotService tarotService,
            long typingFrameMillis
    ) {
        this(
                languagePreferences,
                SoundSettingsPreferences.applicationDefaults(),
                tarotService,
                typingFrameMillis,
                UNAVAILABLE_LINK_OPENER,
                TarotController::copyLinkToClipboard,
                SilentSoundEffects.INSTANCE
        );
    }

    public TarotController(
            InterfaceLanguagePreferences languagePreferences,
            SoundSettingsPreferences soundPreferences,
            TarotService tarotService,
            long typingFrameMillis,
            LinkOpener linkOpener
    ) {
        this(
                languagePreferences,
                soundPreferences,
                tarotService,
                typingFrameMillis,
                linkOpener,
                TarotController::copyLinkToClipboard,
                SilentSoundEffects.INSTANCE
        );
    }

    public TarotController(
            InterfaceLanguagePreferences languagePreferences,
            SoundSettingsPreferences soundPreferences,
            TarotService tarotService,
            long typingFrameMillis,
            LinkOpener linkOpener,
            Consumer<String> linkFallback
    ) {
        this(
                languagePreferences,
                soundPreferences,
                tarotService,
                typingFrameMillis,
                linkOpener,
                linkFallback,
                SilentSoundEffects.INSTANCE
        );
    }

    public TarotController(
            InterfaceLanguagePreferences languagePreferences,
            SoundSettingsPreferences soundPreferences,
            TarotService tarotService,
            long typingFrameMillis,
            LinkOpener linkOpener,
            Consumer<String> linkFallback,
            SoundEffects soundEffects
    ) {
        this(
                languagePreferences,
                soundPreferences,
                tarotService,
                typingFrameMillis,
                linkOpener,
                linkFallback,
                soundEffects,
                SilentMusicEngine.INSTANCE
        );
    }

    public TarotController(
            InterfaceLanguagePreferences languagePreferences,
            SoundSettingsPreferences soundPreferences,
            TarotService tarotService,
            long typingFrameMillis,
            LinkOpener linkOpener,
            Consumer<String> linkFallback,
            SoundEffects soundEffects,
            MusicEngine musicEngine
    ) {
        this.languagePreferences = Objects.requireNonNull(languagePreferences, "languagePreferences");
        this.soundPreferences = Objects.requireNonNull(soundPreferences, "soundPreferences");
        this.tarotService = Objects.requireNonNull(tarotService, "tarotService");
        this.typingFrameMillis = typingFrameMillis;
        this.linkOpener = new ResilientLinkOpener(linkOpener, linkFallback);
        this.soundEffects = Objects.requireNonNull(soundEffects, "soundEffects");
        this.musicEngine = Objects.requireNonNull(musicEngine, "musicEngine");
    }

    public void initialize() {
        language = languagePreferences.load();
        soundSettings = soundPreferences.load();
        soundEffects.applySettings(soundSettings);
        musicEngine.start(soundSettings);
        messages = new Messages(language);
        oracleText = OracleTextService.load(messages);
        applyCursorPolicy();
        configureSettingsMenu();
        installQuestionLengthLimit();
        refreshInterfaceTexts();
        AutoHeightTextArea cardAutoHeight = new AutoHeightTextArea(card);
        cardAutoHeight.install();
        oracleBlipRhythm = new OracleBlipRhythm(oracleBlipRandom);
        Runnable typingTick = oracle == null ? null : oracle::speak;
        chatTypewriter = new Typewriter(chat, this::onChatTypingTick, typingFrameMillis);
        cardTypewriter = new Typewriter(card, typingTick, typingFrameMillis);
        predictionTypewriter = new Typewriter(prediction, typingTick, typingFrameMillis);
        if (tarot != null) {
            tarot.setOnCardClicked(this::handleCardClicked);
            tarot.setOnCardDealt(slotIndex -> soundEffects.playCardDrop());
        }
        welcome();
    }

    private void applyCursorPolicy() {
        AppCursors.applyInteractiveCursor(fullDeckOneButton);
        AppCursors.applyInteractiveCursor(majorArcanaOneButton);
        AppCursors.applyInteractiveCursor(fullDeckThreeButton);
        AppCursors.applyInteractiveCursor(majorArcanaThreeButton);
        AppCursors.applyInteractiveCursor(resetDeckButton);
        AppCursors.applyInteractiveCursor(settingsMenu);
        AppCursors.applyTextCursor(questionField);
        AppCursors.applyTextCursor(chat);
        AppCursors.applyTextCursor(card);
        AppCursors.applyTextCursor(prediction);
    }

    private void installQuestionLengthLimit() {
        questionField
            .textProperty()
            .addListener((observable, oldText, newText) -> {
                if (newText != null && newText.length() > QuestionText.MAX_LENGTH) {
                    questionField.setText(newText.substring(0, QuestionText.MAX_LENGTH));
                }
            });
    }

    private void configureSettingsMenu() {
        settingsMenu
            .showingProperty()
            .addListener((observable, wasShowing, isShowing) -> {
                if (isShowing) {
                    Platform.runLater(this::keepSettingsMenuInsideWindow);
                }
            });
        settingsMenu.getItems().clear();
        languageItems.clear();
        themeItems.clear();
        linkItems.clear();
        for (InterfaceLanguage languageOption : InterfaceLanguage.values()) {
            RadioMenuItem item = new RadioMenuItem(languageOption.nativeName());
            item.setId(LANGUAGE_ITEM_ID_PREFIX + languageOption.code());
            item.setToggleGroup(languageToggleGroup);
            item.setOnAction(event -> {
                soundEffects.playUiClick();
                changeLanguage(languageOption);
            });
            languageItems.put(languageOption, item);
            settingsMenu.getItems().add(item);
        }
        settingsMenu.getItems().add(new SeparatorMenuItem());
        for (MusicTheme musicTheme : MusicTheme.values()) {
            RadioMenuItem item = new RadioMenuItem();
            item.setId(THEME_ITEM_ID_PREFIX + musicTheme.code());
            item.setToggleGroup(musicThemeToggleGroup);
            item.setOnAction(event -> {
                soundEffects.playUiClick();
                changeMusicTheme(musicTheme);
            });
            themeItems.put(musicTheme, item);
            settingsMenu.getItems().add(item);
        }
        settingsMenu.getItems().add(new SeparatorMenuItem());
        musicVolumeCaption = createVolumeCaption(MUSIC_VOLUME_CAPTION_ID);
        musicVolumeValue = createVolumeValue(MUSIC_VOLUME_VALUE_ID);
        musicVolumeSlider = createVolumeSlider(MUSIC_VOLUME_SLIDER_ID, soundSettings.musicVolumePercent());
        musicVolumeSlider
            .valueProperty()
            .addListener((observable, oldValue, newValue) -> changeMusicVolume(newValue.doubleValue()));
        settingsMenu
            .getItems()
            .add(createVolumeMenuItem(MUSIC_VOLUME_ITEM_ID, musicVolumeCaption, musicVolumeSlider, musicVolumeValue));
        sfxVolumeCaption = createVolumeCaption(SFX_VOLUME_CAPTION_ID);
        sfxVolumeValue = createVolumeValue(SFX_VOLUME_VALUE_ID);
        sfxVolumeSlider = createVolumeSlider(SFX_VOLUME_SLIDER_ID, soundSettings.sfxVolumePercent());
        sfxVolumeSlider
            .valueProperty()
            .addListener((observable, oldValue, newValue) -> changeSfxVolume(newValue.doubleValue()));
        settingsMenu
            .getItems()
            .add(createVolumeMenuItem(SFX_VOLUME_ITEM_ID, sfxVolumeCaption, sfxVolumeSlider, sfxVolumeValue));
        muteItem = new CheckMenuItem();
        muteItem.setId(MUTE_ITEM_ID);
        muteItem.setOnAction(event -> {
            soundEffects.playUiClick();
            changeMuted(!soundSettings.muted());
        });
        settingsMenu.getItems().add(muteItem);
        settingsMenu.getItems().add(new SeparatorMenuItem());
        for (ExternalLink link : ExternalLink.values()) {
            MenuItem item = new MenuItem();
            item.setId(LINK_ITEM_ID_PREFIX + link.code());
            item.setOnAction(event -> {
                soundEffects.playUiClick();
                linkOpener.open(link);
            });
            linkItems.put(link, item);
            settingsMenu.getItems().add(item);
        }
    }

    private void keepSettingsMenuInsideWindow() {
        if (settingsMenu == null
                || !settingsMenu.isShowing()
                || settingsMenu.getScene() == null
                || settingsMenu.getScene().getWindow() == null) {
            return;
        }
        ContextMenu menuPopup = findOwnSettingsMenuPopup();
        if (!hasLaidOutPopup(menuPopup)) {
            Platform.runLater(this::keepSettingsMenuInsideWindow);
            return;
        }
        clampPopupInsideWindow(menuPopup, settingsMenu.getScene().getWindow());
        applySettingsMenuCursors(menuPopup);
    }

    private void applySettingsMenuCursors(ContextMenu menuPopup) {
        Scene popupScene = menuPopup.getScene();
        if (popupScene == null) {
            return;
        }
        Parent popupRoot = popupScene.getRoot();
        if (popupRoot == null) {
            return;
        }
        popupRoot.applyCss();
        popupRoot.layout();
        AppCursors.applyDefaultCursor(popupScene);
        for (Node menuItemNode : popupRoot.lookupAll(".menu-item")) {
            AppCursors.applyInteractiveCursor(menuItemNode);
        }
        AppCursors.applyInteractiveCursor(popupRoot.lookup("#" + MUSIC_VOLUME_SLIDER_ID));
        AppCursors.applyInteractiveCursor(popupRoot.lookup("#" + SFX_VOLUME_SLIDER_ID));
    }

    private ContextMenu findOwnSettingsMenuPopup() {
        for (Window window : Window.getWindows()) {
            if (window instanceof ContextMenu contextMenu && contextMenu.isShowing()) {
                for (MenuItem menuItem : settingsMenu.getItems()) {
                    if (contextMenu.getItems().contains(menuItem)) {
                        return contextMenu;
                    }
                }
            }
        }
        return null;
    }

    private boolean hasLaidOutPopup(ContextMenu menuPopup) {
        return menuPopup != null
                && menuPopup.getScene() != null
                && menuPopup.getScene().getRoot() != null
                && menuPopup.getWidth() > 0.0
                && menuPopup.getHeight() > 0.0
                && menuPopup.getScene().getRoot().getLayoutBounds().getWidth() > 0.0
                && menuPopup.getScene().getRoot().getLayoutBounds().getHeight() > 0.0;
    }

    private void clampPopupInsideWindow(ContextMenu menuPopup, Window ownerWindow) {
        double minimumX = ownerWindow.getX() + SETTINGS_MENU_WINDOW_MARGIN;
        double maximumX =
                ownerWindow.getX() + ownerWindow.getWidth() - menuPopup.getWidth() - SETTINGS_MENU_WINDOW_MARGIN;
        double targetX = clampCoordinate(menuPopup.getX(), minimumX, maximumX);
        if (targetX != menuPopup.getX()) {
            double anchorOffsetX = menuPopup.getAnchorX() - menuPopup.getX();
            menuPopup.setAnchorX(targetX + anchorOffsetX);
        }
        double minimumY = ownerWindow.getY() + SETTINGS_MENU_WINDOW_MARGIN;
        double maximumY =
                ownerWindow.getY() + ownerWindow.getHeight() - menuPopup.getHeight() - SETTINGS_MENU_WINDOW_MARGIN;
        double targetY = clampCoordinate(menuPopup.getY(), minimumY, maximumY);
        if (targetY != menuPopup.getY()) {
            double anchorOffsetY = menuPopup.getAnchorY() - menuPopup.getY();
            menuPopup.setAnchorY(targetY + anchorOffsetY);
        }
    }

    private static double clampCoordinate(double coordinate, double minimum, double maximum) {
        if (maximum < minimum) {
            return minimum;
        }
        return Math.max(minimum, Math.min(coordinate, maximum));
    }

    private Label createVolumeCaption(String captionId) {
        Label caption = new Label();
        caption.setId(captionId);
        caption.getStyleClass().add("settings-volume-caption");
        return caption;
    }

    private Label createVolumeValue(String valueId) {
        Label value = new Label();
        value.setId(valueId);
        value.setAlignment(Pos.CENTER_RIGHT);
        value.setMinWidth(VOLUME_VALUE_MIN_WIDTH);
        value.getStyleClass().add("settings-volume-value");
        return value;
    }

    private Slider createVolumeSlider(String sliderId, int initialValue) {
        Slider slider = new Slider(SoundSettings.MIN_VOLUME_PERCENT, SoundSettings.MAX_VOLUME_PERCENT, initialValue);
        slider.setId(sliderId);
        slider.setBlockIncrement(VOLUME_BLOCK_INCREMENT);
        slider.setMajorTickUnit(VOLUME_MAJOR_TICK_UNIT);
        slider.setMinorTickCount(0);
        slider.setPrefWidth(VOLUME_SLIDER_PREF_WIDTH);
        slider.getStyleClass().add("settings-slider");
        AppCursors.applyInteractiveCursor(slider);
        return slider;
    }

    private CustomMenuItem createVolumeMenuItem(String itemId, Label caption, Slider slider, Label value) {
        HBox sliderRow = new HBox(VOLUME_ROW_SPACING, slider, value);
        sliderRow.setAlignment(Pos.CENTER_LEFT);
        VBox content = new VBox(VOLUME_ROW_SPACING, caption, sliderRow);
        content.getStyleClass().add("settings-volume-control");
        AppCursors.applyInteractiveCursor(content);
        AppCursors.applyInteractiveCursor(slider);
        CustomMenuItem item = new CustomMenuItem(content, false);
        item.setId(itemId);
        return item;
    }

    private void changeLanguage(InterfaceLanguage selectedLanguage) {
        if (language == selectedLanguage) {
            refreshLanguageSelection();
            return;
        }
        language = selectedLanguage;
        messages = new Messages(language);
        oracleText = OracleTextService.load(messages);
        languagePreferences.save(language);
        refreshInterfaceTexts();
    }

    private void changeMusicTheme(MusicTheme selectedTheme) {
        Objects.requireNonNull(selectedTheme, "selectedTheme");
        if (selectedTheme == soundSettings.musicTheme()) {
            refreshThemeSelection();
            return;
        }
        updateSoundSettings(soundSettings.withMusicTheme(selectedTheme));
        refreshThemeSelection();
    }

    private void changeMusicVolume(double sliderValue) {
        int volumePercent = normalizeVolume(sliderValue);
        if (volumePercent != soundSettings.musicVolumePercent()) {
            updateSoundSettings(soundSettings.withMusicVolumePercent(volumePercent));
        }
        refreshVolumeValueLabels();
    }

    private void changeSfxVolume(double sliderValue) {
        int volumePercent = normalizeVolume(sliderValue);
        if (volumePercent != soundSettings.sfxVolumePercent()) {
            updateSoundSettings(soundSettings.withSfxVolumePercent(volumePercent));
        }
        refreshVolumeValueLabels();
    }

    private void changeMuted(boolean muted) {
        if (muted == soundSettings.muted()) {
            refreshMuteSelection();
            return;
        }
        updateSoundSettings(soundSettings.withMuted(muted));
        refreshMuteSelection();
    }

    private int normalizeVolume(double sliderValue) {
        return (int) Math.round(sliderValue);
    }

    private void updateSoundSettings(SoundSettings updatedSettings) {
        soundSettings = updatedSettings;
        soundPreferences.save(updatedSettings);
        soundEffects.applySettings(updatedSettings);
        musicEngine.applySettings(updatedSettings);
    }

    private void refreshInterfaceTexts() {
        fullDeckOneButton.setText(messages.fullDeckOneLabel());
        majorArcanaOneButton.setText(messages.majorArcanaOneLabel());
        fullDeckThreeButton.setText(messages.fullDeckThreeLabel());
        majorArcanaThreeButton.setText(messages.majorArcanaThreeLabel());
        resetDeckButton.setText(messages.resetDeckLabel());
        settingsMenu.setText(messages.settingsMenuLabel());
        refreshDeckCounter();
        refreshSettingsMenuTexts();
        refreshQuestionPrompt();
    }

    private void refreshSettingsMenuTexts() {
        for (Map.Entry<InterfaceLanguage, RadioMenuItem> entry : languageItems.entrySet()) {
            entry.getValue().setText(entry.getKey().nativeName());
        }
        for (Map.Entry<MusicTheme, RadioMenuItem> entry : themeItems.entrySet()) {
            entry.getValue().setText(messages.musicThemeName(entry.getKey()));
        }
        musicVolumeCaption.setText(messages.musicVolumeLabel());
        sfxVolumeCaption.setText(messages.sfxVolumeLabel());
        muteItem.setText(messages.muteLabel());
        for (Map.Entry<ExternalLink, MenuItem> entry : linkItems.entrySet()) {
            entry.getValue().setText(messages.linkLabel(entry.getKey()));
        }
        refreshLanguageSelection();
        refreshThemeSelection();
        refreshMuteSelection();
        refreshVolumeValueLabels();
        musicVolumeSlider.setValue(soundSettings.musicVolumePercent());
        sfxVolumeSlider.setValue(soundSettings.sfxVolumePercent());
    }

    private void refreshVolumeValueLabels() {
        musicVolumeValue.setText(messages.volumePercent(soundSettings.musicVolumePercent()));
        sfxVolumeValue.setText(messages.volumePercent(soundSettings.sfxVolumePercent()));
    }

    private void refreshDeckCounter() {
        deckCounter.setText(messages.deckCounter(
                activeDeck,
                tarotService.remainingCardCount(activeDeck),
                tarotService.totalCardCount(activeDeck)
        ));
    }

    private void selectActiveDeck(DeckKind deckKind) {
        activeDeck = Objects.requireNonNull(deckKind, "deckKind");
        refreshDeckCounter();
    }

    private void refreshLanguageSelection() {
        for (Map.Entry<InterfaceLanguage, RadioMenuItem> entry : languageItems.entrySet()) {
            entry.getValue().setSelected(entry.getKey() == language);
        }
    }

    private void refreshThemeSelection() {
        for (Map.Entry<MusicTheme, RadioMenuItem> entry : themeItems.entrySet()) {
            entry.getValue().setSelected(entry.getKey() == soundSettings.musicTheme());
        }
    }

    private void refreshMuteSelection() {
        muteItem.setSelected(soundSettings.muted());
    }

    private void refreshQuestionPrompt() {
        if (questionField == null) {
            return;
        }
        questionField.setPromptText(
                isQuestionPromptAccepted ? messages.questionPrompt() : messages.questionPlaceholder()
        );
    }

    private static void copyLinkToClipboard(String location) {
        try {
            ClipboardContent content = new ClipboardContent();
            content.putString(location);
            Clipboard.getSystemClipboard().setContent(content);
        } catch (RuntimeException _) {
            // Fallback недоступен: ошибка открытия ссылки не должна ронять приложение.
        }
    }

    @FXML
    protected void welcome() {
        chat.setEditable(false);
        startOracleSpeech(oracleText.welcome());
    }

    private void onChatTypingTick() {
        if (oracle != null) {
            oracle.speak();
        }
        if (oracleBlipRhythm.onTypedCharacter()) {
            OracleBlipVariation variation = OracleBlipVariation.random(oracleBlipRandom);
            soundEffects.playOracleBlip(variation.volumeFactor(), variation.rate());
        }
    }

    private void startOracleSpeech(String text) {
        resetOracleBlip();
        chatTypewriter.type(text, null);
    }

    private void resetOracleBlip() {
        if (oracleBlipRhythm != null) {
            oracleBlipRhythm.reset();
        }
        soundEffects.stopOracleBlip();
    }

    @FXML
    protected void pressFullOne() {
        soundEffects.playUiClick();
        launchSpread(DeckKind.FULL, SpreadSize.ONE);
    }

    @FXML
    protected void pressMajorArcanaOne() {
        soundEffects.playUiClick();
        launchSpread(DeckKind.MAJOR_ARCANA, SpreadSize.ONE);
    }

    @FXML
    protected void pressFullThree() {
        soundEffects.playUiClick();
        launchSpread(DeckKind.FULL, SpreadSize.THREE);
    }

    @FXML
    protected void pressMajorArcanaThree() {
        soundEffects.playUiClick();
        launchSpread(DeckKind.MAJOR_ARCANA, SpreadSize.THREE);
    }

    private void launchSpread(DeckKind deckKind, SpreadSize spreadSize) {
        selectActiveDeck(deckKind);
        beginNewInteraction();
        SpreadSession session = tarotService.startSpread(deckKind, spreadSize);
        currentSession = session;
        refreshDeckCounter();
        String firstPrompt =
                spreadSize == SpreadSize.THREE
                ? oracleText.promptForPosition(SpreadPosition.PAST)
                : oracleText.drawPrompt();
        presentSession(session, spreadSize.count(), firstPrompt);
    }

    @FXML
    protected void pressResetDeck() {
        soundEffects.playUiClick();
        soundEffects.stopCardShuffle();
        interactionGeneration++;
        currentSession = null;
        isQuestionPromptAccepted = false;
        if (tarot != null) {
            tarot.clear();
        }
        clearTypewriters();
        if (questionField != null) {
            questionField.clear();
        }
        refreshQuestionPrompt();
        tarotService.resetDecks();
        refreshDeckCounter();
        welcome();
        if (oracle != null) {
            oracle.reset();
        }
        soundEffects.playReset();
    }

    private void clearTypewriters() {
        if (chatTypewriter != null) {
            chatTypewriter.clear();
        }
        if (cardTypewriter != null) {
            cardTypewriter.clear();
        }
        if (predictionTypewriter != null) {
            predictionTypewriter.clear();
        }
        resetOracleBlip();
    }

    @FXML
    protected void handleSceneClick(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY || event.isConsumed()) {
            return;
        }
        if (settingsMenu != null && settingsMenu.isShowing()) {
            return;
        }
        if (!isFreeSpaceClickTarget(event.getTarget())) {
            return;
        }
        skipActiveTypewriters();
    }

    private boolean isFreeSpaceClickTarget(Object eventTarget) {
        if (!(eventTarget instanceof Node targetNode)) {
            return false;
        }
        for (Node currentNode = targetNode; currentNode != null; currentNode = currentNode.getParent()) {
            if (currentNode instanceof Control) {
                return false;
            }
        }
        return true;
    }

    private void skipActiveTypewriters() {
        boolean hasSkippedRun;
        do {
            boolean hasSkippedChat = skipIfTyping(chatTypewriter);
            boolean hasSkippedCard = skipIfTyping(cardTypewriter);
            boolean hasSkippedPrediction = skipIfTyping(predictionTypewriter);
            hasSkippedRun = hasSkippedChat || hasSkippedCard || hasSkippedPrediction;
        } while (hasSkippedRun);
    }

    private boolean skipIfTyping(Typewriter typewriter) {
        if (typewriter == null || !typewriter.isTyping()) {
            return false;
        }
        typewriter.skip();
        if (typewriter == chatTypewriter) {
            resetOracleBlip();
        }
        return true;
    }

    public void handleQuestion(ActionEvent event) {
        QuestionText question = QuestionText.fromInput(questionField.getText());
        if (question.isEmpty()) {
            questionField.requestFocus();
            return;
        }
        soundEffects.playUiClick();
        selectActiveDeck(DeckKind.FULL);
        questionField.clear();
        isQuestionPromptAccepted = true;
        questionField.setPromptText(messages.questionPrompt());
        Messages launchMessages = messages;
        beginNewInteraction();
        SpreadSession session = tarotService.startQuestion(question.text(), launchMessages);
        currentSession = session;
        refreshDeckCounter();
        presentSession(session, SpreadSize.ONE.count(), oracleText.drawPrompt());
    }

    private void presentSession(SpreadSession session, int cardCount, String firstPrompt) {
        long sessionGeneration = interactionGeneration;
        if (session.hasAutoShuffled() && tarot != null) {
            tarot.shuffle(() -> {
                if (sessionGeneration != interactionGeneration || currentSession != session) {
                    return;
                }
                soundEffects.stopCardShuffle();
                dealAndPrompt(session, cardCount, firstPrompt);
            });
            soundEffects.playCardShuffle(TarotView.SHUFFLE_DURATION_SECONDS);
            return;
        }
        dealAndPrompt(session, cardCount, firstPrompt);
    }

    private void dealAndPrompt(SpreadSession session, int cardCount, String firstPrompt) {
        if (tarot != null) {
            tarot.dealFaceDown(cardCount);
        }
        String prompt = session.hasAutoShuffled()
                ? oracleText.reshufflePhrase() + RESHUFFLE_PROMPT_SEPARATOR + firstPrompt
                : firstPrompt;
        startOracleSpeech(prompt);
    }

    private void beginNewInteraction() {
        interactionGeneration++;
        currentSession = null;
        soundEffects.stopCardShuffle();
        if (chatTypewriter != null) {
            chatTypewriter.cancel();
        }
        resetOracleBlip();
        if (cardTypewriter != null) {
            cardTypewriter.clear();
        }
        if (predictionTypewriter != null) {
            predictionTypewriter.clear();
        }
    }

    private void handleCardClicked(int slotIndex) {
        SpreadSession session = currentSession;
        if (session == null || session.isComplete()) {
            return;
        }
        soundEffects.playCardPick();
        long sessionGeneration = interactionGeneration;
        int positionIndex = session.nextPositionIndex();
        Card drawnCard = session.drawNext();
        refreshDeckCounter();
        updateChatPromptAfterDraw(session);

        RevealCoordinator revealCoordinator =
                new RevealCoordinator(() -> completeReveal(session, sessionGeneration, slotIndex, positionIndex));
        startCardReveal(session, sessionGeneration, slotIndex, drawnCard, revealCoordinator);
        appendDrawnCardName(session, sessionGeneration, positionIndex, drawnCard, revealCoordinator);
    }

    private void updateChatPromptAfterDraw(SpreadSession session) {
        chatTypewriter.cancel();
        if (session.isComplete()) {
            chatTypewriter.clear();
            resetOracleBlip();
        } else {
            SpreadPosition nextPosition = SpreadPosition.byIndex(session.nextPositionIndex());
            startOracleSpeech(oracleText.promptForPosition(nextPosition));
        }
    }

    private void completeReveal(SpreadSession session, long sessionGeneration, int slotIndex, int positionIndex) {
        if (isStaleInteraction(session, sessionGeneration)) {
            return;
        }
        if (tarot != null) {
            tarot.finishReveal();
            if (session.totalPositions() == SpreadSize.THREE.count()) {
                tarot.showPositionLabel(slotIndex, oracleText.labelForPosition(SpreadPosition.byIndex(positionIndex)));
            }
        }
        if (session.isComplete()) {
            completeReading(session);
        }
    }

    private void completeReading(SpreadSession session) {
        Reading reading = session.complete();
        if (oracle != null) {
            oracle.vision();
        }
        soundEffects.playPredictionReveal();
        startOracleSpeech(oracleText.intro());
        predictionTypewriter.type(reading.prediction(), null);
    }

    private void startCardReveal(
            SpreadSession session,
            long sessionGeneration,
            int slotIndex,
            Card drawnCard,
            RevealCoordinator revealCoordinator
    ) {
        if (tarot == null) {
            revealCoordinator.markFlipFinished();
            return;
        }
        soundEffects.playCardFlip();
        tarot.revealCard(slotIndex, drawnCard, () -> {
            if (!isStaleInteraction(session, sessionGeneration)) {
                revealCoordinator.markFlipFinished();
            }
        });
    }

    private void appendDrawnCardName(
            SpreadSession session,
            long sessionGeneration,
            int positionIndex,
            Card drawnCard,
            RevealCoordinator revealCoordinator
    ) {
        String cardName = tarotService.cardName(drawnCard);
        String namePrefix = positionIndex == SpreadPosition.PAST.index() ? "" : CARDS_TEXT_SEPARATOR;
        cardTypewriter.append(namePrefix + cardName, () -> {
            if (!isStaleInteraction(session, sessionGeneration)) {
                revealCoordinator.markNameFinished();
            }
        });
    }

    private boolean isStaleInteraction(SpreadSession session, long sessionGeneration) {
        return sessionGeneration != interactionGeneration || currentSession != session;
    }
}

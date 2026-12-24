package org.fxstudy.oraclefx.controller;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.fxstudy.oraclefx.ui.internal.AppCursors;

/**
 * Строит и обновляет единое меню настроек, удерживает его popup внутри окна
 * и применяет курсоры к пунктам и содержимому меню.
 */
final class SettingsMenu {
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
    private static final int SETTINGS_MENU_LAYOUT_RETRY_LIMIT = 120;
    private final MenuButton settingsMenu;
    private final SettingsMenuActions actions;
    private final Map<InterfaceLanguage, RadioMenuItem> languageItems = new EnumMap<>(InterfaceLanguage.class);
    private final Map<MusicTheme, RadioMenuItem> themeItems = new EnumMap<>(MusicTheme.class);
    private final Map<ExternalLink, MenuItem> linkItems = new EnumMap<>(ExternalLink.class);
    private final ToggleGroup languageToggleGroup = new ToggleGroup();
    private final ToggleGroup musicThemeToggleGroup = new ToggleGroup();
    private final Label musicVolumeCaption;
    private final Label sfxVolumeCaption;
    private final Label musicVolumeValue;
    private final Label sfxVolumeValue;
    private final Slider musicVolumeSlider;
    private final Slider sfxVolumeSlider;
    private final CheckMenuItem muteItem;

    SettingsMenu(MenuButton settingsMenu, SoundSettings initialSettings, SettingsMenuActions actions) {
        this.settingsMenu = Objects.requireNonNull(settingsMenu, "settingsMenu");
        this.actions = Objects.requireNonNull(actions, "actions");
        SoundSettings soundSettings = Objects.requireNonNull(initialSettings, "initialSettings");
        settingsMenu
            .showingProperty()
            .addListener((observable, wasShowing, isShowing) -> {
                if (isShowing) {
                    Platform.runLater(() -> keepSettingsMenuInsideWindow(SETTINGS_MENU_LAYOUT_RETRY_LIMIT));
                }
            });
        settingsMenu.getItems().clear();
        for (InterfaceLanguage languageOption : InterfaceLanguage.values()) {
            RadioMenuItem item = new RadioMenuItem(languageOption.nativeName());
            item.setId(LANGUAGE_ITEM_ID_PREFIX + languageOption.code());
            item.setToggleGroup(languageToggleGroup);
            item.setOnAction(event -> actions.onLanguageSelected(languageOption));
            languageItems.put(languageOption, item);
            settingsMenu.getItems().add(item);
        }
        settingsMenu.getItems().add(new SeparatorMenuItem());
        for (MusicTheme musicTheme : MusicTheme.values()) {
            RadioMenuItem item = new RadioMenuItem();
            item.setId(THEME_ITEM_ID_PREFIX + musicTheme.code());
            item.setToggleGroup(musicThemeToggleGroup);
            item.setOnAction(event -> actions.onMusicThemeSelected(musicTheme));
            themeItems.put(musicTheme, item);
            settingsMenu.getItems().add(item);
        }
        settingsMenu.getItems().add(new SeparatorMenuItem());
        musicVolumeCaption = createVolumeCaption(MUSIC_VOLUME_CAPTION_ID);
        musicVolumeValue = createVolumeValue(MUSIC_VOLUME_VALUE_ID);
        musicVolumeSlider = createVolumeSlider(MUSIC_VOLUME_SLIDER_ID, soundSettings.musicVolumePercent());
        musicVolumeSlider
            .valueProperty()
            .addListener((observable, oldValue, newValue) -> actions.onMusicVolumeChanged(newValue.doubleValue()));
        settingsMenu
            .getItems()
            .add(createVolumeMenuItem(MUSIC_VOLUME_ITEM_ID, musicVolumeCaption, musicVolumeSlider, musicVolumeValue));
        sfxVolumeCaption = createVolumeCaption(SFX_VOLUME_CAPTION_ID);
        sfxVolumeValue = createVolumeValue(SFX_VOLUME_VALUE_ID);
        sfxVolumeSlider = createVolumeSlider(SFX_VOLUME_SLIDER_ID, soundSettings.sfxVolumePercent());
        sfxVolumeSlider
            .valueProperty()
            .addListener((observable, oldValue, newValue) -> actions.onSfxVolumeChanged(newValue.doubleValue()));
        settingsMenu
            .getItems()
            .add(createVolumeMenuItem(SFX_VOLUME_ITEM_ID, sfxVolumeCaption, sfxVolumeSlider, sfxVolumeValue));
        muteItem = new CheckMenuItem();
        muteItem.setId(MUTE_ITEM_ID);
        muteItem.setOnAction(event -> actions.onMuteToggleRequested());
        settingsMenu.getItems().add(muteItem);
        settingsMenu.getItems().add(new SeparatorMenuItem());
        for (ExternalLink link : ExternalLink.values()) {
            MenuItem item = new MenuItem();
            item.setId(LINK_ITEM_ID_PREFIX + link.code());
            item.setOnAction(event -> actions.onLinkSelected(link));
            linkItems.put(link, item);
            settingsMenu.getItems().add(item);
        }
    }

    void refresh(Messages messages, InterfaceLanguage language, SoundSettings soundSettings) {
        Objects.requireNonNull(messages, "messages");
        Objects.requireNonNull(language, "language");
        Objects.requireNonNull(soundSettings, "soundSettings");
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
        refreshLanguageSelection(language);
        refreshMusicThemeSelection(soundSettings.musicTheme());
        refreshMuteSelection(soundSettings.muted());
        refreshVolumeValueLabels(messages, soundSettings);
        musicVolumeSlider.setValue(soundSettings.musicVolumePercent());
        sfxVolumeSlider.setValue(soundSettings.sfxVolumePercent());
    }

    void refreshLanguageSelection(InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        for (Map.Entry<InterfaceLanguage, RadioMenuItem> entry : languageItems.entrySet()) {
            entry.getValue().setSelected(entry.getKey() == language);
        }
    }

    void refreshMusicThemeSelection(MusicTheme musicTheme) {
        Objects.requireNonNull(musicTheme, "musicTheme");
        for (Map.Entry<MusicTheme, RadioMenuItem> entry : themeItems.entrySet()) {
            entry.getValue().setSelected(entry.getKey() == musicTheme);
        }
    }

    void refreshMuteSelection(boolean muted) {
        muteItem.setSelected(muted);
    }

    void refreshVolumeValueLabels(Messages messages, SoundSettings soundSettings) {
        Objects.requireNonNull(messages, "messages");
        Objects.requireNonNull(soundSettings, "soundSettings");
        musicVolumeValue.setText(messages.volumePercent(soundSettings.musicVolumePercent()));
        sfxVolumeValue.setText(messages.volumePercent(soundSettings.sfxVolumePercent()));
    }

    private void keepSettingsMenuInsideWindow(int remainingAttempts) {
        if (!settingsMenu.isShowing()
                || settingsMenu.getScene() == null
                || settingsMenu.getScene().getWindow() == null) {
            return;
        }
        ContextMenu menuPopup = findOwnSettingsMenuPopup();
        if (!hasLaidOutPopup(menuPopup)) {
            if (remainingAttempts > 1) {
                Platform.runLater(() -> keepSettingsMenuInsideWindow(remainingAttempts - 1));
            } else if (menuPopup != null) {
                applySettingsMenuCursors(menuPopup);
            }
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
        CustomMenuItem item = new CustomMenuItem(content, false);
        item.setId(itemId);
        return item;
    }
}

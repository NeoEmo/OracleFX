package org.fxstudy.oraclefx.controller;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.random.RandomGenerator;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.fxstudy.oraclefx.launcher.WindowModeApplier;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.QuestionText;
import org.fxstudy.oraclefx.logic.model.prediction.Reading;
import org.fxstudy.oraclefx.logic.service.content.OracleTextService;
import org.fxstudy.oraclefx.logic.service.export.ReadingExportWriter;
import org.fxstudy.oraclefx.logic.service.export.ReadingTextFormatter;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.i18n.OracleInteractionSubject;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.logic.service.link.ResilientLinkOpener;
import org.fxstudy.oraclefx.logic.service.logging.AppLog;
import org.fxstudy.oraclefx.logic.service.settings.ApplicationSettings;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettings;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBinding;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBindings;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;
import org.fxstudy.oraclefx.logic.service.settings.WindowMode;
import org.fxstudy.oraclefx.ui.OracleSpeechBubble;
import org.fxstudy.oraclefx.ui.OracleView;
import org.fxstudy.oraclefx.ui.TarotView;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.AutoHeightTextArea;
import org.fxstudy.oraclefx.ui.internal.interaction.OracleHitTester;
import org.fxstudy.oraclefx.ui.internal.interaction.OracleInteractionLogic;
import org.fxstudy.oraclefx.ui.internal.interaction.OracleReaction;
import org.fxstudy.oraclefx.ui.internal.magic.KeyboardNavigationService;
import org.fxstudy.oraclefx.ui.internal.magic.MagicButtonOverlay;

public class TarotController implements AppMenuActions, SettingsWindowActions, ReadingFlowActions {
    private static final String PREDICTION_STATUS_ERROR_STYLE_CLASS = "prediction-status-error";
    public OracleSpeechBubble chat;
    public TextArea prediction;
    public TextArea card;
    public TextField questionField;
    @FXML
    public Button copyPredictionButton;
    @FXML
    public Button exportPredictionButton;
    @FXML
    public Label predictionExportStatus;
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
    private final TarotControllerDependencies dependencies;
    private final ResilientLinkOpener linkOpener;
    private final List<Consumer<KeyBindings>> keyBindingsListeners = new ArrayList<>();
    private AppMenu appMenu;
    private SettingsWindow settingsWindow;
    private HistoryWindow historyWindow;
    private UserNameSetupWindow userNameSetupWindow;
    private ReadingHistoryService historyService;
    private ReadingFlowCoordinator readingFlow;
    private OracleInteractionLogic interactionLogic;
    private MainMagicContext magicContext;
    private MagicButtonOverlay magicOverlay;
    private WindowModeApplier windowModeApplier;
    private boolean windowModeListenerInstalled;
    private SoundSettings soundSettings;
    private GraphicsSettings graphicsSettings;
    private ApplicationSettings applicationSettings;
    private KeyBindings keyBindings;
    private InterfaceLanguage language;
    private Messages messages;

    public TarotController() {
        this(TarotControllerDependencies.applicationDefaults());
    }

    public TarotController(TarotControllerDependencies dependencies) {
        this.dependencies = Objects.requireNonNull(dependencies, "dependencies");
        this.linkOpener = new ResilientLinkOpener(dependencies.linkOpener(), dependencies.linkFallback());
    }

    public void initialize() {
        if (chat != null) {
            chat.setId(OracleSpeechBubble.ID);
        }
        language = dependencies.languagePreferences().load();
        soundSettings = dependencies.soundPreferences().load();
        keyBindings = dependencies.keyBindingsPreferences().load();
        graphicsSettings = dependencies.graphicsPreferences().load();
        applicationSettings = dependencies.applicationPreferences().load();
        dependencies.soundEffects().applySettings(soundSettings);
        dependencies.musicEngine().start(soundSettings);
        messages = new Messages(language, applicationSettings.userName());
        LongSupplier clockMillis = dependencies.clock()::millis;
        RandomGenerator sceneRandom = RandomGenerator.getDefault();
        interactionLogic = new OracleInteractionLogic(clockMillis, sceneRandom);
        if (oracle != null) {
            oracle.configureAmbientEventDependencies(clockMillis, sceneRandom);
        }
        dependencies.tarotService().setLanguage(language);
        if (tarot != null) {
            tarot.setLanguage(language);
        }
        applyGraphicsSettings(graphicsSettings, false);
        OracleTextService oracleTextService = dependencies.oracleTextService();
        applyCursorPolicy();
        appMenu = new AppMenu(settingsMenu, this);
        appMenu.setSmoothScrollEnabled(graphicsSettings.smoothScrollEnabled());
        settingsWindow = new SettingsWindow(
                this,
                soundSettings,
                graphicsSettings,
                applicationSettings,
                keyBindings,
                language
        );
        settingsWindow.setOnHidden(() -> {
            appMenu.focusTrigger();
            refreshMagicOverlay();
            Platform.runLater(() -> {
                appMenu.focusTrigger();
                refreshMagicOverlay();
            });
        });
        historyService = ReadingHistoryService.applicationDefaults();
        historyWindow = new HistoryWindow(historyService, dependencies.tarotService(), messages, this::keyBindings);
        historyWindow.setOnHidden(() -> {
            appMenu.focusTrigger();
            refreshMagicOverlay();
            Platform.runLater(() -> {
                appMenu.focusTrigger();
                refreshMagicOverlay();
            });
        });
        installQuestionLengthLimit();
        readingFlow = new ReadingFlowCoordinator(
                dependencies,
                this,
                oracle,
                tarot,
                chat,
                card,
                prediction,
                messages,
                oracleTextService,
                historyService,
                dependencies.initialTypingFrameMillis(applicationSettings),
                applicationSettings.activeDeck()
        );
        readingFlow.setOracleSpeechEnabled(soundSettings.oracleSpeechEnabled());
        if (oracle != null) {
            oracle.setAmbientBlockedCheck(this::isAmbientSceneBlocked);
        }
        magicContext = new MainMagicContext(this, appMenu, settingsWindow, readingFlow, this::refreshMagicOverlay);
        settingsMenu
            .sceneProperty()
            .addListener((observable, oldScene, newScene) -> {
                if (newScene != null) {
                    attachMagicNavigation(newScene);
                }
            });
        if (settingsMenu.getScene() != null) {
            attachMagicNavigation(settingsMenu.getScene());
        }
        refreshInterfaceTexts();
        AutoHeightTextArea cardAutoHeight = new AutoHeightTextArea(card);
        cardAutoHeight.install();
        userNameSetupWindow = new UserNameSetupWindow(messages, this::confirmUserName);
        welcome();
        scheduleUserNameSetupIfNeeded();
    }

    public MagicButtonOverlay magicOverlay() {
        return magicOverlay;
    }

    public Optional<Point2D> magicButtonCenter(int slotIndex) {
        return magicOverlay == null ? Optional.empty() : magicOverlay.buttonCenter(slotIndex);
    }

    public boolean hasActiveReading() {
        return readingFlow != null && readingFlow.hasActiveReading();
    }

    private void attachMagicNavigation(Scene scene) {
        if (magicOverlay != null) {
            return;
        }
        magicOverlay = new MagicButtonOverlay(scene, magicContext, this::keyBindings, this::graphicsSettings);
        appMenu.setOnVisibilityChanged(this::refreshMagicOverlay);
        installWindowModeListener(scene);
        new KeyboardNavigationService(
                scene,
                this::keyBindings,
                magicOverlay::activateSlot,
                magicContext::focusTargets,
                magicContext::handleBack,
                magicContext::handleConfirm,
                event -> settingsWindow.isShowing(),
                this::toggleFullscreen
        );
        magicOverlay.refreshNow();
    }

    private void installWindowModeListener(Scene scene) {
        if (windowModeListenerInstalled) {
            return;
        }
        windowModeListenerInstalled = true;
        scene
            .windowProperty()
            .addListener((observable, oldWindow, newWindow) -> attachWindowModeApplier(newWindow));
        attachWindowModeApplier(scene.getWindow());
    }

    private void attachWindowModeApplier(Window window) {
        if (!(window instanceof Stage stage)) {
            return;
        }
        windowModeApplier = new WindowModeApplier(stage);
        WindowMode savedMode = graphicsSettings == null ? WindowMode.defaultMode() : graphicsSettings.windowMode();
        if (savedMode != WindowMode.defaultMode()) {
            windowModeApplier.apply(savedMode);
        }
    }

    private WindowModeApplier windowModeApplier() {
        if (windowModeApplier == null) {
            Scene scene = settingsMenu != null ? settingsMenu.getScene() : null;
            Window window = scene != null ? scene.getWindow() : null;
            if (window instanceof Stage stage) {
                windowModeApplier = new WindowModeApplier(stage);
            }
        }
        return windowModeApplier;
    }

    private void refreshMagicOverlay() {
        if (magicOverlay != null) {
            magicOverlay.refreshNow();
        }
    }

    public AppMenu appMenu() {
        return appMenu;
    }

    /**
     * Кнопка «Меню» верхней панели: триггер выпадающего меню и цель фокуса.
     */
    public MenuButton menuTrigger() {
        return settingsMenu;
    }

    public SettingsWindow settingsWindow() {
        return settingsWindow;
    }

    public HistoryWindow historyWindow() {
        return historyWindow;
    }

    public UserNameSetupWindow userNameSetupWindow() {
        return userNameSetupWindow;
    }

    public ReadingHistoryService historyService() {
        return historyService;
    }

    public KeyBindings keyBindings() {
        return keyBindings;
    }

    public SoundSettings soundSettings() {
        return soundSettings;
    }

    public GraphicsSettings graphicsSettings() {
        return graphicsSettings;
    }

    public ApplicationSettings applicationSettings() {
        return applicationSettings;
    }

    public void addKeyBindingsListener(Consumer<KeyBindings> listener) {
        keyBindingsListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void removeKeyBindingsListener(Consumer<KeyBindings> listener) {
        keyBindingsListeners.remove(Objects.requireNonNull(listener, "listener"));
    }

    private void applyCursorPolicy() {
        AppCursors.applyInteractiveCursor(fullDeckOneButton);
        AppCursors.applyInteractiveCursor(majorArcanaOneButton);
        AppCursors.applyInteractiveCursor(fullDeckThreeButton);
        AppCursors.applyInteractiveCursor(majorArcanaThreeButton);
        AppCursors.applyInteractiveCursor(resetDeckButton);
        AppCursors.applyInteractiveCursor(copyPredictionButton);
        AppCursors.applyInteractiveCursor(exportPredictionButton);
        AppCursors.applyInteractiveCursor(settingsMenu);
        AppCursors.applyTextCursor(questionField);
        AppCursors.applyReadOnlyTextAreaPolicy(card);
        AppCursors.applyReadOnlyTextAreaPolicy(prediction);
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

    @Override
    public void onSettingsRequested() {
        dependencies.soundEffects().playUiClick();
        appMenu.hide();
        openSettingsWindow();
    }

    @Override
    public void onHistoryRequested() {
        dependencies.soundEffects().playUiClick();
        appMenu.hide();
        openHistoryWindow();
    }

    @Override
    public void onClearHistoryRequested() {
        dependencies.soundEffects().playUiClick();
        try {
            if (historyService != null) {
                historyService.clear();
            }
            if (historyWindow != null) {
                historyWindow.refresh(messages);
            }
        } catch (RuntimeException exception) {
            AppLog.errorRedacted(AppLog.COMPONENT_HISTORY, "Не удалось очистить историю гаданий", exception);
            throw exception;
        }
    }

    @Override
    public void onExitRequested() {
        dependencies.soundEffects().playUiClick();
        appMenu.hide();
        settingsWindow.close();
        if (historyWindow != null) {
            historyWindow.close();
        }
        dependencies.exitAction().run();
    }

    @Override
    public void onLanguageSelected(InterfaceLanguage selectedLanguage) {
        dependencies.soundEffects().playUiClick();
        changeLanguage(selectedLanguage);
    }

    @Override
    public void onMusicThemeSelected(MusicTheme selectedTheme) {
        dependencies.soundEffects().playUiClick();
        changeMusicTheme(selectedTheme);
    }

    @Override
    public void onMusicVolumeChanged(double volumePercent) {
        changeMusicVolume(volumePercent);
    }

    @Override
    public void onSfxVolumeChanged(double volumePercent) {
        changeSfxVolume(volumePercent);
    }

    @Override
    public void onMuteToggleRequested() {
        dependencies.soundEffects().playUiClick();
        changeMuted(!soundSettings.muted());
    }

    @Override
    public void onOracleSpeechToggleRequested() {
        dependencies.soundEffects().playUiClick();
        changeOracleSpeechEnabled(!soundSettings.oracleSpeechEnabled());
    }

    @Override
    public void onParticlesToggleRequested() {
        dependencies.soundEffects().playUiClick();
        changeParticlesEnabled(!graphicsSettings.particlesEnabled());
    }

    @Override
    public void onCardAnimationsToggleRequested() {
        dependencies.soundEffects().playUiClick();
        changeCardAnimationsEnabled(!graphicsSettings.cardAnimationsEnabled());
    }

    @Override
    public void onOracleAnimationsToggleRequested() {
        dependencies.soundEffects().playUiClick();
        changeOracleAnimationsEnabled(!graphicsSettings.oracleAnimationsEnabled());
    }

    @Override
    public void onMagicButtonFloatToggleRequested() {
        dependencies.soundEffects().playUiClick();
        changeMagicButtonFloatEnabled(!graphicsSettings.magicButtonFloatEnabled());
    }

    @Override
    public void onInteractiveObjectsToggleRequested() {
        dependencies.soundEffects().playUiClick();
        changeInteractiveObjectsEnabled(!graphicsSettings.interactiveObjectsEnabled());
    }

    @Override
    public void onBackgroundEventsToggleRequested() {
        dependencies.soundEffects().playUiClick();
        changeBackgroundEventsEnabled(!graphicsSettings.backgroundEventsEnabled());
    }

    @Override
    public void onOracleVariantSelected(OracleVariant selectedVariant) {
        dependencies.soundEffects().playUiClick();
        changeOracleVariant(selectedVariant);
    }

    @Override
    public void onWindowModeSelected(WindowMode selectedMode) {
        dependencies.soundEffects().playUiClick();
        changeWindowMode(selectedMode);
    }

    @Override
    public void onSmoothScrollToggleRequested() {
        dependencies.soundEffects().playUiClick();
        changeSmoothScrollEnabled(!graphicsSettings.smoothScrollEnabled());
    }

    @Override
    public void onMagicButtonsToggleRequested() {
        dependencies.soundEffects().playUiClick();
        changeMagicButtonsVisible(!graphicsSettings.magicButtonsVisible());
    }

    @Override
    public void onMagicButtonsSizeChanged(double sizePercent) {
        changeMagicButtonsSizePercent(normalizeMagicButtonsSize(sizePercent));
    }

    @Override
    public void onTypingSpeedChanged(double frameMillis) {
        int normalizedFrameMillis = normalizeTypingFrameMillis(frameMillis);
        if (normalizedFrameMillis != applicationSettings.typingFrameMillis()) {
            updateApplicationSettings(applicationSettings.withTypingFrameMillis(normalizedFrameMillis));
            AppLog.info(AppLog.COMPONENT_SETTINGS, "application.typingFrameMillis=" + normalizedFrameMillis);
        }
        settingsWindow.refreshTypingSpeed(messages, applicationSettings.typingFrameMillis());
    }

    @Override
    public void onReadingButtonBindingChanged(int slotIndex, ReadingButtonBinding binding) {
        Objects.requireNonNull(binding, "binding");
        ApplicationSettings updatedSettings = applicationSettings.withButtonBinding(slotIndex, binding);
        if (updatedSettings.equals(applicationSettings)) {
            return;
        }
        applicationSettings = updatedSettings;
        dependencies.applicationPreferences().save(applicationSettings);
        AppLog.info(
                AppLog.COMPONENT_SETTINGS,
                "application.readingButtonBinding[" + slotIndex + "]=" + binding.readingId().code() + "/" + binding.deckKind()
        );
        refreshReadingButtonLabels();
    }

    @Override
    public void onUserNameChanged(String userName) {
        Objects.requireNonNull(userName, "userName");
        String normalized = ApplicationSettings.normalizeUserName(userName);
        if (applicationSettings.userName().filter(normalized::equals).isPresent()) {
            return;
        }
        applyUserName(normalized);
    }

    @Override
    public void onKeyBindingsChanged(KeyBindings updatedKeyBindings) {
        Objects.requireNonNull(updatedKeyBindings, "updatedKeyBindings");
        keyBindings = updatedKeyBindings;
        dependencies.keyBindingsPreferences().save(updatedKeyBindings);
        AppLog.info(AppLog.COMPONENT_SETTINGS, "key.bindings=" + describeKeyBindings(updatedKeyBindings));
        for (Consumer<KeyBindings> listener : List.copyOf(keyBindingsListeners)) {
            listener.accept(updatedKeyBindings);
        }
        refreshMagicOverlay();
    }

    @Override
    public void onLinkSelected(ExternalLink link) {
        dependencies.soundEffects().playUiClick();
        linkOpener.open(link);
    }

    private void openSettingsWindow() {
        MenuButton trigger = menuTrigger();
        Window owner = trigger != null && trigger.getScene() != null ? trigger.getScene().getWindow() : null;
        if (owner == null) {
            return;
        }
        settingsWindow.refresh(messages, language, soundSettings, graphicsSettings, applicationSettings, keyBindings);
        settingsWindow.selectTab(SettingsTab.SOUND);
        settingsWindow.show(owner);
        refreshMagicOverlay();
    }

    private void openHistoryWindow() {
        MenuButton trigger = menuTrigger();
        Window owner = trigger != null && trigger.getScene() != null ? trigger.getScene().getWindow() : null;
        if (owner == null || historyWindow == null) {
            return;
        }
        historyWindow.refresh(messages);
        historyWindow.show(owner);
        refreshMagicOverlay();
    }

    private void changeLanguage(InterfaceLanguage selectedLanguage) {
        if (language == selectedLanguage) {
            settingsWindow.refreshLanguageSelection(language);
            return;
        }
        language = selectedLanguage;
        messages = new Messages(language, applicationSettings.userName());
        dependencies.languagePreferences().save(language);
        AppLog.info(AppLog.COMPONENT_SETTINGS, "language=" + language.code());
        dependencies.tarotService().setLanguage(language);
        if (tarot != null) {
            tarot.setLanguage(language);
        }
        readingFlow.relocalize(messages);
        refreshInterfaceTexts();
        if (userNameSetupWindow != null && userNameSetupWindow.isShowing()) {
            userNameSetupWindow.refresh(messages);
        }
    }

    private void changeMusicTheme(MusicTheme selectedTheme) {
        Objects.requireNonNull(selectedTheme, "selectedTheme");
        if (selectedTheme == soundSettings.musicTheme()) {
            settingsWindow.refreshMusicThemeSelection(soundSettings.musicTheme());
            return;
        }
        updateSoundSettings(soundSettings.withMusicTheme(selectedTheme));
        settingsWindow.refreshMusicThemeSelection(soundSettings.musicTheme());
    }

    private void changeMusicVolume(double sliderValue) {
        int volumePercent = normalizeVolume(sliderValue);
        if (volumePercent != soundSettings.musicVolumePercent()) {
            updateSoundSettings(soundSettings.withMusicVolumePercent(volumePercent));
        }
        settingsWindow.refreshVolumeValueLabels(messages, soundSettings);
    }

    private void changeSfxVolume(double sliderValue) {
        int volumePercent = normalizeVolume(sliderValue);
        if (volumePercent != soundSettings.sfxVolumePercent()) {
            updateSoundSettings(soundSettings.withSfxVolumePercent(volumePercent));
        }
        settingsWindow.refreshVolumeValueLabels(messages, soundSettings);
    }

    private void changeMuted(boolean muted) {
        if (muted == soundSettings.muted()) {
            settingsWindow.refreshMuteSelection(soundSettings.muted());
            return;
        }
        updateSoundSettings(soundSettings.withMuted(muted));
        settingsWindow.refreshMuteSelection(soundSettings.muted());
    }

    private void changeOracleSpeechEnabled(boolean enabled) {
        if (enabled == soundSettings.oracleSpeechEnabled()) {
            settingsWindow.refreshOracleSpeechToggle(soundSettings.oracleSpeechEnabled());
            return;
        }
        updateSoundSettings(soundSettings.withOracleSpeechEnabled(enabled));
        settingsWindow.refreshOracleSpeechToggle(soundSettings.oracleSpeechEnabled());
    }

    private void changeParticlesEnabled(boolean particlesEnabled) {
        if (particlesEnabled != graphicsSettings.particlesEnabled()) {
            updateGraphicsSettings(graphicsSettings.withParticlesEnabled(particlesEnabled));
        }
        settingsWindow.refreshParticlesSelection(graphicsSettings.particlesEnabled());
    }

    private void changeCardAnimationsEnabled(boolean cardAnimationsEnabled) {
        if (cardAnimationsEnabled != graphicsSettings.cardAnimationsEnabled()) {
            updateGraphicsSettings(graphicsSettings.withCardAnimationsEnabled(cardAnimationsEnabled));
        }
        settingsWindow.refreshCardAnimationsSelection(graphicsSettings.cardAnimationsEnabled());
    }

    private void changeOracleAnimationsEnabled(boolean oracleAnimationsEnabled) {
        if (oracleAnimationsEnabled != graphicsSettings.oracleAnimationsEnabled()) {
            updateGraphicsSettings(graphicsSettings.withOracleAnimationsEnabled(oracleAnimationsEnabled));
        }
        settingsWindow.refreshOracleAnimationsSelection(graphicsSettings.oracleAnimationsEnabled());
    }

    private void changeMagicButtonFloatEnabled(boolean magicButtonFloatEnabled) {
        if (magicButtonFloatEnabled != graphicsSettings.magicButtonFloatEnabled()) {
            updateGraphicsSettings(graphicsSettings.withMagicButtonFloatEnabled(magicButtonFloatEnabled));
        }
        settingsWindow.refreshMagicButtonFloatSelection(graphicsSettings.magicButtonFloatEnabled());
    }

    private void changeSmoothScrollEnabled(boolean smoothScrollEnabled) {
        if (smoothScrollEnabled != graphicsSettings.smoothScrollEnabled()) {
            updateGraphicsSettings(graphicsSettings.withSmoothScrollEnabled(smoothScrollEnabled));
        }
        settingsWindow.refreshSmoothScrollSelection(graphicsSettings.smoothScrollEnabled());
    }

    private void changeInteractiveObjectsEnabled(boolean interactiveObjectsEnabled) {
        if (interactiveObjectsEnabled != graphicsSettings.interactiveObjectsEnabled()) {
            updateGraphicsSettings(graphicsSettings.withInteractiveObjectsEnabled(interactiveObjectsEnabled));
        }
        settingsWindow.refreshInteractiveObjectsSelection(graphicsSettings.interactiveObjectsEnabled());
    }

    private void changeBackgroundEventsEnabled(boolean backgroundEventsEnabled) {
        if (backgroundEventsEnabled != graphicsSettings.backgroundEventsEnabled()) {
            updateGraphicsSettings(graphicsSettings.withBackgroundEventsEnabled(backgroundEventsEnabled));
        }
        settingsWindow.refreshBackgroundEventsSelection(graphicsSettings.backgroundEventsEnabled());
    }

    private void changeOracleVariant(OracleVariant oracleVariant) {
        Objects.requireNonNull(oracleVariant, "oracleVariant");
        if (oracleVariant != graphicsSettings.oracleVariant()) {
            updateGraphicsSettings(graphicsSettings.withOracleVariant(oracleVariant));
        }
        settingsWindow.refreshOracleVariantSelection(graphicsSettings.oracleVariant());
    }

    private void changeMagicButtonsVisible(boolean magicButtonsVisible) {
        if (magicButtonsVisible != graphicsSettings.magicButtonsVisible()) {
            updateGraphicsSettings(graphicsSettings.withMagicButtonsVisible(magicButtonsVisible));
        }
        settingsWindow.refreshMagicButtonsSelection(graphicsSettings.magicButtonsVisible());
    }

    private void changeMagicButtonsSizePercent(int sizePercent) {
        if (sizePercent != graphicsSettings.magicButtonsSizePercent()) {
            updateGraphicsSettings(graphicsSettings.withMagicButtonsSizePercent(sizePercent));
        }
        settingsWindow.refreshMagicButtonsSize(messages, graphicsSettings.magicButtonsSizePercent());
    }

    private void changeWindowMode(WindowMode windowMode) {
        Objects.requireNonNull(windowMode, "windowMode");
        if (windowMode != graphicsSettings.windowMode()) {
            updateGraphicsSettings(graphicsSettings.withWindowMode(windowMode));
        }
        settingsWindow.refreshWindowModeSelection(graphicsSettings.windowMode());
    }

    private void toggleFullscreen() {
        WindowModeApplier applier = windowModeApplier();
        if (applier == null) {
            return;
        }
        WindowMode targetMode =
                graphicsSettings.windowMode().isFullscreen() ? applier.previousWindowMode() : WindowMode.FULLSCREEN;
        changeWindowMode(targetMode);
    }

    private int normalizeMagicButtonsSize(double sliderValue) {
        int rounded = (int) Math.round(sliderValue);
        return Math.clamp(
                rounded,
                GraphicsSettings.MIN_MAGIC_BUTTONS_SIZE_PERCENT,
                GraphicsSettings.MAX_MAGIC_BUTTONS_SIZE_PERCENT
        );
    }

    private int normalizeTypingFrameMillis(double sliderValue) {
        int rounded = (int) Math.round(sliderValue);
        return Math.clamp(
                rounded,
                ApplicationSettings.MIN_TYPING_FRAME_MILLIS,
                ApplicationSettings.MAX_TYPING_FRAME_MILLIS
        );
    }

    private void updateApplicationSettings(ApplicationSettings updatedSettings) {
        applicationSettings = updatedSettings;
        dependencies.applicationPreferences().save(updatedSettings);
        if (readingFlow != null) {
            readingFlow.setTypingFrameMillis(updatedSettings.typingFrameMillis());
        }
    }

    private void confirmUserName(String userName) {
        String normalized = ApplicationSettings.normalizeUserName(userName);
        if (applicationSettings.userName().filter(normalized::equals).isEmpty()) {
            applyUserName(normalized);
        }
        // Значение имени пользователя не логируется даже в INFO — только факт изменения.
        if (userNameSetupWindow != null) {
            userNameSetupWindow.hide();
        }
    }

    private void applyUserName(String normalizedUserName) {
        applicationSettings = applicationSettings.withUserName(normalizedUserName);
        dependencies.applicationPreferences().save(applicationSettings);
        AppLog.info(AppLog.COMPONENT_SETTINGS, "application.userName changed");
        messages = new Messages(language, applicationSettings.userName());
        if (readingFlow != null) {
            readingFlow.relocalize(messages);
        }
        refreshInterfaceTexts();
    }

    private void scheduleUserNameSetupIfNeeded() {
        if (applicationSettings.hasUserName() || settingsMenu == null) {
            return;
        }
        Runnable watchCurrentScene =
                () -> {
            Scene controllerScene = settingsMenu.getScene();
            if (controllerScene == null) {
                return;
            }
            if (controllerScene.getWindow() != null) {
                watchWindowForUserNameSetup(controllerScene.getWindow());
            }
            controllerScene
                .windowProperty()
                .addListener((observable, previousWindow, newWindow) -> {
                    if (newWindow != null) {
                        watchWindowForUserNameSetup(newWindow);
                    }
                });
        };
        if (settingsMenu.getScene() != null) {
            watchCurrentScene.run();
        }
        settingsMenu
            .sceneProperty()
            .addListener((observable, previousScene, newScene) -> {
                if (newScene != null) {
                    watchCurrentScene.run();
                }
            });
    }

    private void watchWindowForUserNameSetup(Window window) {
        Runnable showWhenReady = () -> Platform.runLater(this::showUserNameSetupIfNeeded);
        if (window.isShowing()) {
            showWhenReady.run();
            return;
        }
        window
            .showingProperty()
            .addListener((observable, wasShowing, isShowing) -> {
                if (isShowing) {
                    showWhenReady.run();
                }
            });
    }

    private void showUserNameSetupIfNeeded() {
        if (applicationSettings.hasUserName() || userNameSetupWindow == null || userNameSetupWindow.isShowing()) {
            return;
        }
        Scene controllerScene = settingsMenu == null ? null : settingsMenu.getScene();
        Window owner = controllerScene == null ? null : controllerScene.getWindow();
        if (owner == null || !owner.isShowing()) {
            return;
        }
        userNameSetupWindow.refresh(messages);
        userNameSetupWindow.show(owner);
    }

    private void updateGraphicsSettings(GraphicsSettings updatedSettings) {
        WindowMode previousWindowMode = graphicsSettings.windowMode();
        logGraphicsSettingsChanges(graphicsSettings, updatedSettings);
        graphicsSettings = updatedSettings;
        dependencies.graphicsPreferences().save(updatedSettings);
        applyGraphicsSettings(updatedSettings, previousWindowMode != updatedSettings.windowMode());
        refreshMagicOverlay();
    }

    private void applyGraphicsSettings(GraphicsSettings settings, boolean applyWindowMode) {
        if (oracle != null) {
            oracle.setParticlesEnabled(settings.particlesEnabled());
            oracle.setOracleAnimationsEnabled(settings.oracleAnimationsEnabled());
            oracle.setOracleVariant(settings.oracleVariant());
            oracle.setBackgroundEventsEnabled(settings.backgroundEventsEnabled());
        }
        if (chat != null) {
            chat.setAnimationsEnabled(settings.oracleAnimationsEnabled());
            chat.setParticlesEnabled(settings.particlesEnabled());
            chat.setStyleVariant(settings.oracleVariant());
        }
        if (tarot != null) {
            tarot.setParticlesEnabled(settings.particlesEnabled());
            tarot.setCardAnimationsEnabled(settings.cardAnimationsEnabled());
        }
        if (appMenu != null) {
            appMenu.setSmoothScrollEnabled(settings.smoothScrollEnabled());
        }
        if (settingsWindow != null) {
            settingsWindow.setSmoothScrollEnabled(settings.smoothScrollEnabled());
        }
        if (applyWindowMode) {
            WindowModeApplier applier = windowModeApplier();
            if (applier != null) {
                applier.apply(settings.windowMode());
            }
        }
        refreshMagicOverlay();
    }

    private int normalizeVolume(double sliderValue) {
        return (int) Math.round(sliderValue);
    }

    private void updateSoundSettings(SoundSettings updatedSettings) {
        logSoundSettingsChanges(soundSettings, updatedSettings);
        soundSettings = updatedSettings;
        dependencies.soundPreferences().save(updatedSettings);
        dependencies.soundEffects().applySettings(updatedSettings);
        dependencies.musicEngine().applySettings(updatedSettings);
        readingFlow.setOracleSpeechEnabled(updatedSettings.oracleSpeechEnabled());
    }

    private static void logSoundSettingsChanges(SoundSettings previousSettings, SoundSettings updatedSettings) {
        if (previousSettings.musicVolumePercent() != updatedSettings.musicVolumePercent()) {
            logSetting("sound.musicVolumePercent", updatedSettings.musicVolumePercent());
        }
        if (previousSettings.sfxVolumePercent() != updatedSettings.sfxVolumePercent()) {
            logSetting("sound.sfxVolumePercent", updatedSettings.sfxVolumePercent());
        }
        if (previousSettings.muted() != updatedSettings.muted()) {
            logSetting("sound.muted", updatedSettings.muted());
        }
        if (previousSettings.musicTheme() != updatedSettings.musicTheme()) {
            logSetting("sound.musicTheme", updatedSettings.musicTheme().name());
        }
        if (previousSettings.oracleSpeechEnabled() != updatedSettings.oracleSpeechEnabled()) {
            logSetting("sound.oracleSpeechEnabled", updatedSettings.oracleSpeechEnabled());
        }
    }

    private static void logGraphicsSettingsChanges(GraphicsSettings previousSettings, GraphicsSettings updatedSettings) {
        if (previousSettings.particlesEnabled() != updatedSettings.particlesEnabled()) {
            logSetting("graphics.particlesEnabled", updatedSettings.particlesEnabled());
        }
        if (previousSettings.magicButtonsVisible() != updatedSettings.magicButtonsVisible()) {
            logSetting("graphics.magicButtonsVisible", updatedSettings.magicButtonsVisible());
        }
        if (previousSettings.magicButtonsSizePercent() != updatedSettings.magicButtonsSizePercent()) {
            logSetting("graphics.magicButtonsSizePercent", updatedSettings.magicButtonsSizePercent());
        }
        if (previousSettings.cardAnimationsEnabled() != updatedSettings.cardAnimationsEnabled()) {
            logSetting("graphics.cardAnimationsEnabled", updatedSettings.cardAnimationsEnabled());
        }
        if (previousSettings.smoothScrollEnabled() != updatedSettings.smoothScrollEnabled()) {
            logSetting("graphics.smoothScrollEnabled", updatedSettings.smoothScrollEnabled());
        }
        if (previousSettings.oracleAnimationsEnabled() != updatedSettings.oracleAnimationsEnabled()) {
            logSetting("graphics.oracleAnimationsEnabled", updatedSettings.oracleAnimationsEnabled());
        }
        if (previousSettings.magicButtonFloatEnabled() != updatedSettings.magicButtonFloatEnabled()) {
            logSetting("graphics.magicButtonFloatEnabled", updatedSettings.magicButtonFloatEnabled());
        }
        if (previousSettings.oracleVariant() != updatedSettings.oracleVariant()) {
            logSetting("graphics.oracleVariant", updatedSettings.oracleVariant().name());
        }
        if (previousSettings.windowMode() != updatedSettings.windowMode()) {
            logSetting("graphics.windowMode", updatedSettings.windowMode().name());
        }
        if (previousSettings.interactiveObjectsEnabled() != updatedSettings.interactiveObjectsEnabled()) {
            logSetting("graphics.interactiveObjectsEnabled", updatedSettings.interactiveObjectsEnabled());
        }
        if (previousSettings.backgroundEventsEnabled() != updatedSettings.backgroundEventsEnabled()) {
            logSetting("graphics.backgroundEventsEnabled", updatedSettings.backgroundEventsEnabled());
        }
    }

    private static void logSetting(String settingName, Object safeValue) {
        AppLog.info(AppLog.COMPONENT_SETTINGS, settingName + "=" + safeValue);
    }

    private static String describeKeyBindings(KeyBindings keyBindings) {
        StringBuilder description = new StringBuilder();
        for (KeyBindingAction action : KeyBindingAction.values()) {
            if (!description.isEmpty()) {
                description.append(',');
            }
            description.append(action.name()).append('=').append(keyBindings
                .keyFor(action)
                .map(Enum::name)
                .orElse("UNASSIGNED")
            );
        }
        return description.toString();
    }

    private void refreshInterfaceTexts() {
        refreshReadingButtonLabels();
        resetDeckButton.setText(messages.resetDeckLabel());
        if (copyPredictionButton != null) {
            copyPredictionButton.setText(messages.predictionCopyLabel());
        }
        if (exportPredictionButton != null) {
            exportPredictionButton.setText(messages.predictionExportLabel());
        }
        clearPredictionStatus();
        refreshReadingExportAvailability();
        appMenu.refresh(messages);
        refreshDeckCounter();
        settingsWindow.refresh(messages, language, soundSettings, graphicsSettings, applicationSettings, keyBindings);
        if (historyWindow != null) {
            historyWindow.refresh(messages);
        }
        refreshQuestionPrompt();
        refreshMagicOverlay();
    }

    private void refreshReadingButtonLabels() {
        ReadingButtonBindings bindings = applicationSettings.buttonBindings();
        Button[] readingButtons =
                {fullDeckOneButton, majorArcanaOneButton, fullDeckThreeButton, majorArcanaThreeButton};
        for (int slotIndex = 0; slotIndex < readingButtons.length; slotIndex++) {
            readingButtons[slotIndex].setText(messages.readingButtonLabel(bindings.binding(slotIndex)));
        }
        refreshMagicOverlay();
    }

    @Override
    public void refreshDeckCounter(DeckKind activeDeck) {
        deckCounter.setText(messages.deckCounter(
                activeDeck,
                dependencies.tarotService().remainingCardCount(activeDeck),
                dependencies.tarotService().totalCardCount(activeDeck)
        ));
    }

    @Override
    public void onActiveDeckChanged(DeckKind activeDeck) {
        Objects.requireNonNull(activeDeck, "activeDeck");
        if (activeDeck != applicationSettings.activeDeck()) {
            applicationSettings = applicationSettings.withActiveDeck(activeDeck);
            dependencies.applicationPreferences().save(applicationSettings);
            logSetting("application.activeDeck", activeDeck.name());
        }
        refreshDeckCounter(activeDeck);
    }

    private void refreshDeckCounter() {
        refreshDeckCounter(readingFlow.activeDeck());
    }

    @Override
    public void clearQuestionInput() {
        if (questionField != null) {
            questionField.clear();
        }
    }

    @Override
    public void refreshQuestionPrompt() {
        if (questionField == null) {
            return;
        }
        questionField.setPromptText(
                readingFlow.questionPromptAccepted() ? messages.questionPrompt() : messages.questionPlaceholder()
        );
    }

    @Override
    public void refreshReadingExportAvailability() {
        boolean available = readingFlow != null && readingFlow.hasCompletedReading();
        if (copyPredictionButton != null) {
            copyPredictionButton.setDisable(!available);
        }
        if (exportPredictionButton != null) {
            exportPredictionButton.setDisable(!available);
        }
        if (!available) {
            clearPredictionStatus();
        }
    }

    @FXML
    public void copyPrediction() {
        dependencies.soundEffects().playUiClick();
        Optional<String> text = formattedCurrentReading(Instant.now(dependencies.clock()));
        if (text.isEmpty()) {
            return;
        }
        try {
            dependencies.clipboardWriter().accept(text.get());
            showPredictionStatus(messages.predictionCopySuccess(), false);
        } catch (RuntimeException exception) {
            AppLog.errorRedacted(
                    AppLog.COMPONENT_EXPORT,
                    "Не удалось скопировать предсказание в буфер обмена",
                    exception
            );
            showPredictionStatus(messages.predictionCopyError(), true);
        }
    }

    @FXML
    public void exportPrediction() {
        dependencies.soundEffects().playUiClick();
        Clock clock = dependencies.clock();
        Instant timestamp = Instant.now(clock);
        Optional<String> text = formattedCurrentReading(timestamp);
        if (text.isEmpty()) {
            return;
        }
        String suggestedFileName = ReadingExportWriter.defaultFileName(timestamp, clock.getZone());
        Optional<Path> selectedTarget;
        try {
            selectedTarget = dependencies
                .exportFileChooser()
                .chooseSaveTarget(
                        predictionOwnerWindow(),
                        messages.predictionExportDialogTitle(),
                        suggestedFileName,
                        messages.predictionExportFilterLabel()
                );
        } catch (RuntimeException exception) {
            AppLog.errorRedacted(
                    AppLog.COMPONENT_EXPORT,
                    "Не удалось выбрать файл для экспорта предсказания",
                    exception
            );
            showPredictionStatus(messages.predictionExportError(), true);
            return;
        }
        if (selectedTarget.isEmpty()) {
            return;
        }
        Path target = ensureTxtExtension(selectedTarget.get());
        try {
            new ReadingExportWriter().write(target, text.get());
            showPredictionStatus(messages.predictionExportSuccess(), false);
        } catch (IOException | RuntimeException exception) {
            AppLog.errorRedacted(AppLog.COMPONENT_EXPORT, "Не удалось записать предсказание в файл экспорта", exception);
            showPredictionStatus(messages.predictionExportError(), true);
        }
    }

    private Optional<String> formattedCurrentReading(Instant timestamp) {
        if (readingFlow == null) {
            return Optional.empty();
        }
        Optional<Reading> reading = readingFlow.currentReading();
        if (reading.isEmpty()) {
            return Optional.empty();
        }
        ReadingTextFormatter formatter = new ReadingTextFormatter(dependencies.clock().getZone());
        return Optional.of(formatter.format(reading.get(), readingFlow.currentQuestion(), timestamp, messages));
    }

    private Window predictionOwnerWindow() {
        if (prediction != null && prediction.getScene() != null) {
            return prediction.getScene().getWindow();
        }
        if (settingsMenu != null && settingsMenu.getScene() != null) {
            return settingsMenu.getScene().getWindow();
        }
        return null;
    }

    private static Path ensureTxtExtension(Path target) {
        Path fileNamePath = target.getFileName();
        if (fileNamePath == null) {
            return target;
        }
        String fileName = fileNamePath.toString();
        if (fileName.toLowerCase(Locale.ROOT).endsWith(ReadingExportWriter.DEFAULT_FILE_EXTENSION)) {
            return target;
        }
        return target.resolveSibling(fileName + ReadingExportWriter.DEFAULT_FILE_EXTENSION);
    }

    private void showPredictionStatus(String message, boolean error) {
        if (predictionExportStatus == null) {
            return;
        }
        predictionExportStatus.setText(message);
        predictionExportStatus.setVisible(true);
        predictionExportStatus.setManaged(true);
        predictionExportStatus.getStyleClass().remove(PREDICTION_STATUS_ERROR_STYLE_CLASS);
        if (error) {
            predictionExportStatus.getStyleClass().add(PREDICTION_STATUS_ERROR_STYLE_CLASS);
        }
    }

    private void clearPredictionStatus() {
        if (predictionExportStatus == null) {
            return;
        }
        predictionExportStatus.setText("");
        predictionExportStatus.setVisible(false);
        predictionExportStatus.setManaged(false);
        predictionExportStatus.getStyleClass().remove(PREDICTION_STATUS_ERROR_STYLE_CLASS);
    }

    @FXML
    protected void welcome() {
        readingFlow.welcome();
    }

    @FXML
    protected void pressFullOne() {
        pressReadingSlot(0);
    }

    @FXML
    protected void pressMajorArcanaOne() {
        pressReadingSlot(1);
    }

    @FXML
    protected void pressFullThree() {
        pressReadingSlot(2);
    }

    @FXML
    protected void pressMajorArcanaThree() {
        pressReadingSlot(3);
    }

    private void pressReadingSlot(int slotIndex) {
        dependencies.soundEffects().playUiClick();
        readingFlow.launchReading(applicationSettings.buttonBindings().binding(slotIndex));
    }

    @FXML
    protected void pressResetDeck() {
        dependencies.soundEffects().playUiClick();
        readingFlow.resetDeck();
        dependencies.soundEffects().playReset();
    }

    @FXML
    protected void handleSceneClick(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY || event.isConsumed()) {
            return;
        }
        if (appMenu != null && appMenu.isOpen()) {
            return;
        }
        if (!isFreeSpaceClickTarget(event.getTarget())) {
            return;
        }
        if (isModalWindowShowing()) {
            return;
        }
        if (readingFlow == null) {
            return;
        }
        if (readingFlow.isTyping()) {
            readingFlow.skipActiveTypewriters();
            return;
        }
        if (readingFlow.hasActiveReading()) {
            return;
        }
        handleOracleSceneInteraction(event);
    }

    private boolean isModalWindowShowing() {
        return (settingsWindow != null && settingsWindow.isShowing())
                || (historyWindow != null && historyWindow.isShowing())
                || (userNameSetupWindow != null && userNameSetupWindow.isShowing());
    }

    /**
     * Блокирует ambient-события (паука) во время активного гадания, печати,
     * открытого меню и модальных окон, включая окно ввода имени.
     */
    private boolean isAmbientSceneBlocked() {
        if (appMenu != null && appMenu.isOpen()) {
            return true;
        }
        if (isModalWindowShowing()) {
            return true;
        }
        return readingFlow != null && (readingFlow.isTyping() || readingFlow.hasActiveReading());
    }

    private void handleOracleSceneInteraction(MouseEvent event) {
        if (oracle == null || graphicsSettings == null || interactionLogic == null) {
            return;
        }
        Optional<Point2D> logicalPoint = oracleLogicalPoint(event);
        if (logicalPoint.isEmpty()) {
            return;
        }
        Point2D point = logicalPoint.get();
        if (!OracleHitTester.isInsideLogicalScene(point.getX(), point.getY())) {
            return;
        }
        if (oracle.tryRunSpiderAway(point.getX(), point.getY())) {
            return;
        }
        Optional<OracleInteractionSubject> target = OracleHitTester.targetAtLogical(point.getX(), point.getY());
        if (target.isPresent()) {
            showOracleReaction(target.get());
            return;
        }
        if (interactionLogic.tryComet(graphicsSettings.backgroundEventsEnabled())) {
            oracle.launchComet();
        }
    }

    private Optional<Point2D> oracleLogicalPoint(MouseEvent event) {
        Point2D localPoint = oracle.sceneToLocal(event.getSceneX(), event.getSceneY());
        return OracleHitTester.logicalAtLocal(
                localPoint.getX(),
                localPoint.getY(),
                oracle.getWidth(),
                oracle.getHeight()
        );
    }

    private void showOracleReaction(OracleInteractionSubject subject) {
        Optional<OracleReaction> reaction =
                interactionLogic.tryReaction(subject, graphicsSettings.interactiveObjectsEnabled());
        if (reaction.isEmpty()) {
            return;
        }
        OracleReaction chosenReaction = reaction.get();
        String reactionText = messages.interactionReaction(chosenReaction.subject(), chosenReaction.variantIndex());
        readingFlow.showInteractionReaction(chosenReaction, reactionText);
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

    public void handleQuestion(ActionEvent event) {
        QuestionText question = QuestionText.fromInput(questionField.getText());
        if (question.isEmpty()) {
            questionField.requestFocus();
            return;
        }
        dependencies.soundEffects().playUiClick();
        readingFlow.askQuestion(question);
    }
}

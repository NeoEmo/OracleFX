package org.fxstudy.oraclefx.logic.service.i18n;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.ResourceBundle;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.DailyPredictionVariant;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.model.prediction.SpreadSize;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBinding;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBindings;
import org.fxstudy.oraclefx.logic.service.settings.UserName;
import org.fxstudy.oraclefx.logic.service.settings.WindowMode;
import org.fxstudy.oraclefx.resources.ResourcePaths;

/**
 * Пользовательские строки приложения для выбранного языка интерфейса.
 */
public final class Messages {
    private final InterfaceLanguage language;
    private final ResourceBundle bundle;
    private final Optional<String> userName;

    public Messages(InterfaceLanguage language) {
        this(language, Optional.empty());
    }

    public Messages(InterfaceLanguage language, Optional<String> userName) {
        this.language = Objects.requireNonNull(language, "language");
        this.bundle = loadBundle(language);
        this.userName = UserName.normalizeOptional(Objects.requireNonNull(userName, "userName"));
    }

    public InterfaceLanguage language() {
        return language;
    }

    public Optional<String> userName() {
        return userName;
    }

    public Messages withUserName(String updatedUserName) {
        return new Messages(language, Optional.of(updatedUserName));
    }

    /**
     * Подставляет имя пользователя в локализованный шаблон с {@code {name}}.
     */
    public String applyUserName(String template) {
        return UserNamePlaceholder.apply(template, userName);
    }

    public String questionPlaceholder() {
        return text("question.placeholder");
    }

    public String questionPrompt() {
        return text("question.prompt");
    }

    public String questionAnswer(String question, String prediction) {
        return applyUserName(String.format(bundle.getString("question.answer"), question, prediction));
    }

    public String oracleError() {
        return text("oracle.error");
    }

    public String oracleErrorHint() {
        return text("oracle.error.hint");
    }

    public String fullDeckOneLabel() {
        return text("button.fullDeckOne");
    }

    public String majorArcanaOneLabel() {
        return text("button.majorArcanaOne");
    }

    public String fullDeckThreeLabel() {
        return text("button.fullDeckThree");
    }

    public String majorArcanaThreeLabel() {
        return text("button.majorArcanaThree");
    }

    public String resetDeckLabel() {
        return text("button.resetDeck");
    }

    public String readingName(ReadingId readingId) {
        Objects.requireNonNull(readingId, "readingId");
        return text(readingId.nameMessageKey());
    }

    public String readingShortName(ReadingId readingId) {
        Objects.requireNonNull(readingId, "readingId");
        return text(readingId.shortNameMessageKey());
    }

    public String deckShortName(DeckKind kind) {
        Objects.requireNonNull(kind, "kind");
        return text(kind == DeckKind.FULL ? "deck.fullShort" : "deck.majorArcanaShort");
    }

    public String readingButtonLabel(ReadingButtonBinding binding) {
        Objects.requireNonNull(binding, "binding");
        return String.format(
                bundle.getString("button.readingBinding"),
                readingShortName(binding.readingId()),
                deckShortName(binding.deckKind())
        );
    }

    public String readingButtonsLabel() {
        return text("settings.readingButtons");
    }

    public String readingSlotLabel(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= ReadingButtonBindings.SLOT_COUNT) {
            throw new IllegalArgumentException("Недопустимый слот кнопки гадания: " + slotIndex);
        }
        return String.format(bundle.getString("settings.readingSlot"), slotIndex + 1);
    }

    public String readingSlotOccupiedOption(String optionLabel) {
        Objects.requireNonNull(optionLabel, "optionLabel");
        return String.format(bundle.getString("settings.reading.occupiedOption"), optionLabel);
    }

    public String readingSlotNoFreeDeckOption(String optionLabel) {
        Objects.requireNonNull(optionLabel, "optionLabel");
        return String.format(bundle.getString("settings.reading.noFreeDeckOption"), optionLabel);
    }

    public String readingSlotOccupiedHint() {
        return text("settings.reading.occupiedHint");
    }

    public String readingSlotNoFreeDeckHint() {
        return text("settings.reading.noFreeDeckHint");
    }

    public String readingSlotIncompatiblePairHint() {
        return text("settings.reading.incompatiblePairHint");
    }

    public String dailyEnergyLabel() {
        return text("daily.section.energy");
    }

    public String dailyAttentionLabel() {
        return text("daily.section.attention");
    }

    public String dailyAdviceLabel() {
        return text("daily.section.advice");
    }

    public String dailyPossibilitiesLabel() {
        return text("daily.section.possibilities");
    }

    public String dailyLessonLabel() {
        return text("daily.section.lesson");
    }

    /**
     * Собирает пять локализованных секций дневного предсказания из чистых
     * текстов варианта; заголовки берутся из текущего языкового bundle.
     */
    public String dailyPrediction(DailyPredictionVariant variant) {
        Objects.requireNonNull(variant, "variant");
        return String.join(
                "\n\n",
                dailySection(dailyEnergyLabel(), variant.energy()),
                dailySection(dailyAttentionLabel(), variant.attention()),
                dailySection(dailyAdviceLabel(), variant.advice()),
                dailySection(dailyPossibilitiesLabel(), variant.possibilities()),
                dailySection(dailyLessonLabel(), variant.lesson())
        );
    }

    private static String dailySection(String label, String text) {
        return label + ": " + text;
    }

    public String menuButtonLabel() {
        return text("menu.button");
    }

    public String menuSettingsLabel() {
        return text("settings.menu");
    }

    public String menuHistoryLabel() {
        return text("menu.history");
    }

    public String exitLabel() {
        return text("menu.exit");
    }

    public String settingsWindowTitle() {
        return text("settings.window.title");
    }

    public String settingsCloseLabel() {
        return text("settings.close");
    }

    public String historyWindowTitle() {
        return text("history.window.title");
    }

    public String historyCloseLabel() {
        return text("history.close");
    }

    public String historyEmptyLabel() {
        return text("history.empty");
    }

    public String historyDateLabel() {
        return text("history.date");
    }

    public String historyQuestionLabel() {
        return text("history.question");
    }

    public String historyCardsLabel() {
        return text("history.cards");
    }

    public String historyPredictionLabel() {
        return text("history.prediction");
    }

    public String exportQuestionLabel() {
        return text("export.question");
    }

    public String exportCardsLabel() {
        return text("export.cards");
    }

    public String exportPredictionLabel() {
        return text("export.prediction");
    }

    public String predictionCopyLabel() {
        return text("prediction.copy");
    }

    public String predictionExportLabel() {
        return text("prediction.export");
    }

    public String predictionCopySuccess() {
        return text("prediction.copy.success");
    }

    public String predictionCopyError() {
        return text("prediction.copy.error");
    }

    public String predictionExportDialogTitle() {
        return text("prediction.export.title");
    }

    public String predictionExportFilterLabel() {
        return text("prediction.export.filter");
    }

    public String predictionExportSuccess() {
        return text("prediction.export.success");
    }

    public String predictionExportError() {
        return text("prediction.export.error");
    }

    public String spreadSizeLabel(SpreadSize size) {
        Objects.requireNonNull(size, "size");
        return text(size == SpreadSize.THREE ? "history.spread.three" : "history.spread.one");
    }

    public String historySpreadTitle(DeckKind deckKind, SpreadSize spreadSize) {
        Objects.requireNonNull(deckKind, "deckKind");
        Objects.requireNonNull(spreadSize, "spreadSize");
        return String.format(bundle.getString("history.entry.spread"), deckName(deckKind), spreadSizeLabel(spreadSize));
    }

    public String historyReadingTitle(ReadingId readingId, DeckKind deckKind) {
        Objects.requireNonNull(readingId, "readingId");
        Objects.requireNonNull(deckKind, "deckKind");
        return String.format(bundle.getString("history.entry.reading"), readingName(readingId), deckName(deckKind));
    }

    public String clearHistoryLabel() {
        return text("settings.history.clear");
    }

    public String clearHistoryConfirmTitle() {
        return text("settings.history.confirm.title");
    }

    public String clearHistoryConfirmMessage() {
        return text("settings.history.confirm.message");
    }

    public String clearHistoryConfirmAcceptLabel() {
        return text("settings.history.confirm.accept");
    }

    public String clearHistoryConfirmCancelLabel() {
        return text("settings.history.confirm.cancel");
    }

    public String settingsSoundTabLabel() {
        return text("settings.tab.sound");
    }

    public String settingsGraphicsTabLabel() {
        return text("settings.tab.graphics");
    }

    public String settingsControlsTabLabel() {
        return text("settings.tab.controls");
    }

    public String settingsApplicationTabLabel() {
        return text("settings.tab.application");
    }

    public String particlesLabel() {
        return text("settings.graphics.particles");
    }

    public String interactiveObjectsLabel() {
        return text("settings.graphics.interactiveObjects");
    }

    public String backgroundEventsLabel() {
        return text("settings.graphics.backgroundEvents");
    }

    public String interactionReaction(OracleInteractionSubject subject, int variantIndex) {
        Objects.requireNonNull(subject, "subject");
        int validVariantIndex = OracleInteractionSubject.requireValidVariantIndex(variantIndex);
        return text(subject.messageKeyPrefix() + "." + (validVariantIndex + 1));
    }

    public String windowModeLabel(WindowMode mode) {
        Objects.requireNonNull(mode, "mode");
        return text(
                switch (mode) {
                    case MAXIMIZED -> "settings.graphics.windowMode.maximized";
                    case WINDOW_1280x720 -> "settings.graphics.windowMode.window1280x720";
                    case WINDOW_1600x900 -> "settings.graphics.windowMode.window1600x900";
                    case WINDOW_1920x1080 -> "settings.graphics.windowMode.window1920x1080";
                    case FULLSCREEN -> "settings.graphics.windowMode.fullscreen";
                }
        );
    }

    public String magicButtonsLabel() {
        return text("settings.graphics.magicButtons");
    }

    public String magicButtonsSizeLabel() {
        return text("settings.graphics.magicButtonSize");
    }

    public String languageLabel() {
        return text("settings.language");
    }

    public String typingSpeedLabel() {
        return text("settings.typingSpeed");
    }

    public String typingSpeedValue(int frameMillis) {
        return String.format(bundle.getString("settings.typingSpeed.value"), frameMillis);
    }

    public String settingsUserNameLabel() {
        return text("settings.userName");
    }

    public String userNameWindowTitle() {
        return text("userName.window.title");
    }

    public String userNameHeading() {
        return text("userName.heading");
    }

    public String userNameIntro() {
        return text("userName.intro");
    }

    public String userNamePlaceholder() {
        return text("userName.placeholder");
    }

    public String userNameConfirmLabel() {
        return text("userName.confirm");
    }

    public String userNameError() {
        return text("userName.error");
    }

    public String keyBindingActionLabel(KeyBindingAction action) {
        Objects.requireNonNull(action, "action");
        return text(action.messageKey());
    }

    public String keyBindingUnassigned() {
        return text("keyBinding.unassigned");
    }

    public String keyBindingCapturePrompt() {
        return text("keyBinding.capturePrompt");
    }

    public String keyBindingConflictTitle() {
        return text("keyBinding.conflict.title");
    }

    public String keyBindingConflictMessage(String keySymbol, String conflictingActionLabel) {
        Objects.requireNonNull(keySymbol, "keySymbol");
        Objects.requireNonNull(conflictingActionLabel, "conflictingActionLabel");
        return String.format(bundle.getString("keyBinding.conflict.message"), keySymbol, conflictingActionLabel);
    }

    public String keyBindingReplaceLabel() {
        return text("keyBinding.conflict.replace");
    }

    public String keyBindingCancelLabel() {
        return text("keyBinding.conflict.cancel");
    }

    public String keyBindingResetDefaultsLabel() {
        return text("keyBinding.resetDefaults");
    }

    public String musicThemeName(MusicTheme theme) {
        Objects.requireNonNull(theme, "theme");
        return text(theme.messageKey());
    }

    public String musicThemeLabel() {
        return text("sound.musicTheme");
    }

    public String musicVolumeLabel() {
        return text("sound.musicVolume");
    }

    public String sfxVolumeLabel() {
        return text("sound.sfxVolume");
    }

    public String muteLabel() {
        return text("sound.mute");
    }

    public String oracleSpeechLabel() {
        return text("sound.oracleSpeech");
    }

    public String linkLabel(ExternalLink link) {
        Objects.requireNonNull(link, "link");
        return text(link.messageKey());
    }

    public String githubLinkLabel() {
        return linkLabel(ExternalLink.GITHUB);
    }

    public String telegramLinkLabel() {
        return linkLabel(ExternalLink.TELEGRAM);
    }

    public String emailLinkLabel() {
        return linkLabel(ExternalLink.EMAIL);
    }

    public String volumePercent(int percent) {
        return String.format("%d%%", percent);
    }

    public String deckName(DeckKind kind) {
        Objects.requireNonNull(kind, "kind");
        return text(kind == DeckKind.FULL ? "deck.full" : "deck.majorArcana");
    }

    public String deckCounter(DeckKind kind, int remaining, int total) {
        return String.format(bundle.getString("deck.counter"), deckName(kind), remaining, total);
    }

    private static ResourceBundle loadBundle(InterfaceLanguage language) {
        Locale locale = language == InterfaceLanguage.EN ? Locale.ENGLISH : Locale.ROOT;
        return ResourceBundle.getBundle(ResourcePaths.MESSAGES_BUNDLE, locale);
    }

    private String text(String key) {
        return bundle.getString(key);
    }
}

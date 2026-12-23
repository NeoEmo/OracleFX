package org.fxstudy.oraclefx.logic.service.i18n;

import java.util.Locale;
import java.util.Objects;
import java.util.ResourceBundle;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;

/**
 * Пользовательские строки приложения для выбранного языка интерфейса.
 */
public final class Messages {
    private static final String BUNDLE_NAME = "org.fxstudy.oraclefx.messages";
    private final InterfaceLanguage language;
    private final ResourceBundle bundle;

    public Messages(InterfaceLanguage language) {
        this.language = Objects.requireNonNull(language, "language");
        this.bundle = loadBundle(language);
    }

    public InterfaceLanguage language() {
        return language;
    }

    public String questionPlaceholder() {
        return text("question.placeholder");
    }

    public String questionPrompt() {
        return text("question.prompt");
    }

    public String questionAnswer(String question, String prediction) {
        return String.format(bundle.getString("question.answer"), question, prediction);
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

    public String settingsMenuLabel() {
        return text("settings.menu");
    }

    public String musicThemeName(MusicTheme theme) {
        Objects.requireNonNull(theme, "theme");
        return text(theme.messageKey());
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
        return ResourceBundle.getBundle(BUNDLE_NAME, locale);
    }

    private String text(String key) {
        return bundle.getString(key);
    }
}

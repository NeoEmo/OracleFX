package org.fxstudy.oraclefx.logic.service;

import java.util.Locale;
import java.util.Objects;
import java.util.ResourceBundle;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;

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

    public String languageMenuLabel() {
        return text("language.menu");
    }

    public String deckName(DeckKind kind) {
        Objects.requireNonNull(kind, "kind");
        return kind == DeckKind.FULL ? text("deck.full") : text("deck.majorArcana");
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

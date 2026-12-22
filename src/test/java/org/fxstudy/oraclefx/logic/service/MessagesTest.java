package org.fxstudy.oraclefx.logic.service;

import java.util.HashSet;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MessagesTest {
    private static final String BUNDLE_NAME = "org.fxstudy.oraclefx.messages";

    @Test
    void formatsQuestionAnswerForRussian() {
        Messages messages = new Messages(InterfaceLanguage.RU);

        Assertions.assertEquals(
                "На вопрос \"Будет ли успех?\" карты отвечают: ответ",
                messages.questionAnswer("Будет ли успех?", "ответ")
        );
    }

    @Test
    void formatsQuestionAnswerForEnglish() {
        Messages messages = new Messages(InterfaceLanguage.EN);

        Assertions.assertEquals(
                "For the question \"Will it succeed?\" the cards answer: answer",
                messages.questionAnswer("Will it succeed?", "answer")
        );
    }

    @Test
    void exposesNonBlankInterfaceStringsForBothLanguages() {
        for (InterfaceLanguage language : InterfaceLanguage.values()) {
            Messages messages = new Messages(language);
            Assertions.assertEquals(language, messages.language());
            Assertions.assertFalse(messages.questionPlaceholder().isBlank(), "questionPlaceholder: " + language);
            Assertions.assertFalse(messages.questionPrompt().isBlank(), "questionPrompt: " + language);
            Assertions.assertFalse(messages.questionAnswer("q", "p").isBlank(), "questionAnswer: " + language);
            Assertions.assertFalse(messages.oracleError().isBlank(), "oracleError: " + language);
            Assertions.assertFalse(messages.oracleErrorHint().isBlank(), "oracleErrorHint: " + language);
            Assertions.assertFalse(messages.fullDeckOneLabel().isBlank(), "fullDeckOneLabel: " + language);
            Assertions.assertFalse(messages.majorArcanaOneLabel().isBlank(), "majorArcanaOneLabel: " + language);
            Assertions.assertFalse(messages.fullDeckThreeLabel().isBlank(), "fullDeckThreeLabel: " + language);
            Assertions.assertFalse(messages.majorArcanaThreeLabel().isBlank(), "majorArcanaThreeLabel: " + language);
            Assertions.assertFalse(messages.resetDeckLabel().isBlank(), "resetDeckLabel: " + language);
            Assertions.assertFalse(messages.languageMenuLabel().isBlank(), "languageMenuLabel: " + language);
        }
    }

    @Test
    void bundlesContainTheSameNonBlankKeys() {
        ResourceBundle russian = ResourceBundle.getBundle(BUNDLE_NAME, Locale.ROOT);
        ResourceBundle english = ResourceBundle.getBundle(BUNDLE_NAME, Locale.ENGLISH);

        Set<String> russianKeys = new HashSet<>(russian.keySet());
        Set<String> englishKeys = new HashSet<>(english.keySet());
        Assertions.assertEquals(russianKeys, englishKeys);
        Assertions.assertFalse(russianKeys.isEmpty());

        for (String key : russianKeys) {
            Assertions.assertFalse(russian.getString(key).isBlank(), "RU key: " + key);
            Assertions.assertFalse(english.getString(key).isBlank(), "EN key: " + key);
        }
    }
}

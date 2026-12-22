package org.fxstudy.oraclefx.logic.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MessagesTest {
    @Test
    void formatsQuestionAnswerFromBundle() {
        Assertions.assertEquals(
                "На вопрос \"Будет ли успех?\" карты отвечают: ответ",
                Messages.questionAnswer("Будет ли успех?", "ответ")
        );
    }

    @Test
    void exposesPromptAndFallbackTexts() {
        Assertions.assertFalse(Messages.questionPrompt().isBlank());
        Assertions.assertFalse(Messages.oracleError().isBlank());
        Assertions.assertFalse(Messages.oracleErrorHint().isBlank());
    }
}

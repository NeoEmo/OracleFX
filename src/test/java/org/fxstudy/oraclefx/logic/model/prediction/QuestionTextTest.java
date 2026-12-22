package org.fxstudy.oraclefx.logic.model.prediction;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class QuestionTextTest {
    @Test
    void trimsLeadingAndTrailingWhitespace() {
        QuestionText question = QuestionText.fromInput("  Будет ли успех?  ");

        Assertions.assertEquals("Будет ли успех?", question.text());
        Assertions.assertFalse(question.isEmpty());
    }

    @Test
    void treatsEmptyWhitespaceAndNullInputAsEmpty() {
        Assertions.assertTrue(QuestionText.fromInput("").isEmpty());
        Assertions.assertTrue(QuestionText.fromInput("   \t\n  ").isEmpty());
        Assertions.assertTrue(QuestionText.fromInput(null).isEmpty());
    }

    @Test
    void limitsTextToMaximumLengthAfterTrimming() {
        String oversizedQuestion = "  " + "а".repeat(QuestionText.MAX_LENGTH + 50) + "  ";

        QuestionText question = QuestionText.fromInput(oversizedQuestion);

        Assertions.assertEquals(QuestionText.MAX_LENGTH, question.text().length());
        Assertions.assertEquals("а".repeat(QuestionText.MAX_LENGTH), question.text());
    }

    @Test
    void preservesInnerWhitespace() {
        QuestionText question = QuestionText.fromInput("  Будет   ли\nуспех?  ");

        Assertions.assertEquals("Будет   ли\nуспех?", question.text());
    }
}

package org.fxstudy.oraclefx.logic.service;

import java.util.ResourceBundle;

/**
 * Пользовательские строки приложения из properties-ресурса.
 */
public final class Messages {
    private static final ResourceBundle MESSAGE_BUNDLE = ResourceBundle.getBundle("org.fxstudy.oraclefx.messages");

    private Messages() {
    }

    public static String questionPrompt() {
        return MESSAGE_BUNDLE.getString("question.prompt");
    }

    public static String questionAnswer(String question, String prediction) {
        return String.format(MESSAGE_BUNDLE.getString("question.answer"), question, prediction);
    }

    public static String oracleError() {
        return MESSAGE_BUNDLE.getString("oracle.error");
    }

    public static String oracleErrorHint() {
        return MESSAGE_BUNDLE.getString("oracle.error.hint");
    }
}

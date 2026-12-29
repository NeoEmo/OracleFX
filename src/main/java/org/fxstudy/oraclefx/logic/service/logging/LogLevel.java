package org.fxstudy.oraclefx.logic.service.logging;

/**
 * Уровень записи локального лога: отображаемое имя с выравниванием колонки и
 * признак обязательного stacktrace для WARN/ERROR.
 */
enum LogLevel {
    INFO,
    WARN,
    ERROR,;
    private static final int COLUMN_WIDTH = 5;

    String paddedName() {
        String levelName = name();
        return levelName + " ".repeat(Math.max(0, COLUMN_WIDTH - levelName.length()));
    }

    boolean includesStacktrace() {
        return this != INFO;
    }
}

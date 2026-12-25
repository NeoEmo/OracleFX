package org.fxstudy.oraclefx.ui.internal;

import java.util.Objects;
import javafx.scene.input.KeyCode;

/**
 * Короткое символьное представление клавиши для подписей вкладки «Управление»
 * и будущих магических кнопок.
 */
public final class KeySymbol {
    private static final int DIGIT_PREFIX_LENGTH = "DIGIT".length();
    private static final int NUMPAD_PREFIX_LENGTH = "NUMPAD".length();

    private KeySymbol() {
    }

    public static String symbolFor(KeyCode key) {
        Objects.requireNonNull(key, "key");
        String name = key.name();
        if (name.startsWith("DIGIT") && name.length() == DIGIT_PREFIX_LENGTH + 1) {
            return name.substring(DIGIT_PREFIX_LENGTH);
        }
        if (name.startsWith("NUMPAD") && name.length() == NUMPAD_PREFIX_LENGTH + 1) {
            return "NUM " + name.substring(NUMPAD_PREFIX_LENGTH);
        }
        if (name.length() == 1) {
            return name;
        }
        return switch (key) {
            case TAB -> "TAB";
            case ESCAPE -> "ESC";
            case ENTER -> "ENTER";
            case SPACE -> "SPACE";
            case BACK_SPACE -> "BACKSPACE";
            case DELETE -> "DEL";
            case INSERT -> "INS";
            case PAGE_UP -> "PGUP";
            case PAGE_DOWN -> "PGDN";
            case UP -> "UP";
            case DOWN -> "DOWN";
            case LEFT -> "LEFT";
            case RIGHT -> "RIGHT";
            case COMMA -> ",";
            case MINUS -> "-";
            case PERIOD -> ".";
            case SLASH -> "/";
            case SEMICOLON -> ";";
            case EQUALS -> "=";
            case OPEN_BRACKET -> "[";
            case BACK_SLASH -> "\\";
            case CLOSE_BRACKET -> "]";
            case QUOTE -> "'";
            case BACK_QUOTE -> "`";
            case MULTIPLY -> "*";
            case ADD -> "+";
            case SUBTRACT -> "-";
            case DECIMAL -> ".";
            case DIVIDE -> "/";
            default -> name.replace('_', ' ');
        };
    }
}

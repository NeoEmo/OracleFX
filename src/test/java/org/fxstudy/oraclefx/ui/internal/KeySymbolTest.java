package org.fxstudy.oraclefx.ui.internal;

import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class KeySymbolTest {
    @Test
    void formatsDigitsAndLettersAsSingleSymbols() {
        for (int digit = 0; digit <= 9; digit++) {
            KeyCode key = KeyCode.valueOf("DIGIT" + digit);
            Assertions.assertEquals(Integer.toString(digit), KeySymbol.symbolFor(key));
        }
        Assertions.assertEquals("A", KeySymbol.symbolFor(KeyCode.A));
        Assertions.assertEquals("Z", KeySymbol.symbolFor(KeyCode.Z));
    }

    @Test
    void formatsNamedNavigationKeysInUpperCase() {
        Assertions.assertEquals("TAB", KeySymbol.symbolFor(KeyCode.TAB));
        Assertions.assertEquals("ESC", KeySymbol.symbolFor(KeyCode.ESCAPE));
        Assertions.assertEquals("ENTER", KeySymbol.symbolFor(KeyCode.ENTER));
        Assertions.assertEquals("SPACE", KeySymbol.symbolFor(KeyCode.SPACE));
        Assertions.assertEquals("BACKSPACE", KeySymbol.symbolFor(KeyCode.BACK_SPACE));
        Assertions.assertEquals("DEL", KeySymbol.symbolFor(KeyCode.DELETE));
        Assertions.assertEquals("INS", KeySymbol.symbolFor(KeyCode.INSERT));
        Assertions.assertEquals("PGUP", KeySymbol.symbolFor(KeyCode.PAGE_UP));
        Assertions.assertEquals("PGDN", KeySymbol.symbolFor(KeyCode.PAGE_DOWN));
        Assertions.assertEquals("UP", KeySymbol.symbolFor(KeyCode.UP));
        Assertions.assertEquals("DOWN", KeySymbol.symbolFor(KeyCode.DOWN));
        Assertions.assertEquals("LEFT", KeySymbol.symbolFor(KeyCode.LEFT));
        Assertions.assertEquals("RIGHT", KeySymbol.symbolFor(KeyCode.RIGHT));
    }

    @Test
    void formatsFunctionAndKeypadKeys() {
        Assertions.assertEquals("F1", KeySymbol.symbolFor(KeyCode.F1));
        Assertions.assertEquals("F12", KeySymbol.symbolFor(KeyCode.F12));
        Assertions.assertEquals("F24", KeySymbol.symbolFor(KeyCode.F24));
        Assertions.assertEquals("NUM 0", KeySymbol.symbolFor(KeyCode.NUMPAD0));
        Assertions.assertEquals("NUM 5", KeySymbol.symbolFor(KeyCode.NUMPAD5));
    }

    @Test
    void formatsPunctuationAndFallbackNames() {
        Assertions.assertEquals(",", KeySymbol.symbolFor(KeyCode.COMMA));
        Assertions.assertEquals("-", KeySymbol.symbolFor(KeyCode.MINUS));
        Assertions.assertEquals(".", KeySymbol.symbolFor(KeyCode.PERIOD));
        Assertions.assertEquals("/", KeySymbol.symbolFor(KeyCode.SLASH));
        Assertions.assertEquals(";", KeySymbol.symbolFor(KeyCode.SEMICOLON));
        Assertions.assertEquals("=", KeySymbol.symbolFor(KeyCode.EQUALS));
        Assertions.assertEquals("[", KeySymbol.symbolFor(KeyCode.OPEN_BRACKET));
        Assertions.assertEquals("\\", KeySymbol.symbolFor(KeyCode.BACK_SLASH));
        Assertions.assertEquals("]", KeySymbol.symbolFor(KeyCode.CLOSE_BRACKET));
        Assertions.assertEquals("'", KeySymbol.symbolFor(KeyCode.QUOTE));
        Assertions.assertEquals("`", KeySymbol.symbolFor(KeyCode.BACK_QUOTE));
        Assertions.assertEquals("*", KeySymbol.symbolFor(KeyCode.MULTIPLY));
        Assertions.assertEquals("+", KeySymbol.symbolFor(KeyCode.ADD));
        Assertions.assertEquals("NUM LOCK", KeySymbol.symbolFor(KeyCode.NUM_LOCK));
    }

    @Test
    void rejectsNullKey() {
        Assertions.assertThrows(NullPointerException.class, () -> KeySymbol.symbolFor(null));
    }
}

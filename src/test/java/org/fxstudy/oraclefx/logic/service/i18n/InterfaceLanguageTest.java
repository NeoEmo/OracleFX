package org.fxstudy.oraclefx.logic.service.i18n;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class InterfaceLanguageTest {
    @Test
    void exposesNativeLanguageNames() {
        Assertions.assertEquals("Русский", InterfaceLanguage.RU.nativeName());
        Assertions.assertEquals("English", InterfaceLanguage.EN.nativeName());
    }

    @Test
    void parsesKnownStoredCodes() {
        Assertions.assertEquals(InterfaceLanguage.RU, InterfaceLanguage.fromCode("ru"));
        Assertions.assertEquals(InterfaceLanguage.EN, InterfaceLanguage.fromCode("en"));
        Assertions.assertEquals(InterfaceLanguage.EN, InterfaceLanguage.fromCode(" EN "));
    }

    @Test
    void fallsBackToRussianForMissingOrUnknownCodes() {
        Assertions.assertEquals(InterfaceLanguage.RU, InterfaceLanguage.fromCode(null));
        Assertions.assertEquals(InterfaceLanguage.RU, InterfaceLanguage.fromCode(""));
        Assertions.assertEquals(InterfaceLanguage.RU, InterfaceLanguage.fromCode("de"));
    }
}

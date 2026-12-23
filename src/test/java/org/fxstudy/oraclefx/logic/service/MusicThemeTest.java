package org.fxstudy.oraclefx.logic.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MusicThemeTest {
    @Test
    void exposesStableCodes() {
        Assertions.assertEquals("nocturnal-ritual", MusicTheme.NOCTURNAL_RITUAL.code());
        Assertions.assertEquals("fortune-tellers-chamber", MusicTheme.FORTUNE_TELLERS_CHAMBER.code());
    }

    @Test
    void parsesKnownStoredCodes() {
        Assertions.assertEquals(MusicTheme.NOCTURNAL_RITUAL, MusicTheme.fromCode("nocturnal-ritual"));
        Assertions.assertEquals(MusicTheme.FORTUNE_TELLERS_CHAMBER, MusicTheme.fromCode("fortune-tellers-chamber"));
        Assertions.assertEquals(MusicTheme.FORTUNE_TELLERS_CHAMBER, MusicTheme.fromCode(" FORTUNE-TELLERS-CHAMBER "));
    }

    @Test
    void fallsBackToNocturnalRitualForMissingOrUnknownCodes() {
        Assertions.assertEquals(MusicTheme.NOCTURNAL_RITUAL, MusicTheme.fromCode(null));
        Assertions.assertEquals(MusicTheme.NOCTURNAL_RITUAL, MusicTheme.fromCode(""));
        Assertions.assertEquals(MusicTheme.NOCTURNAL_RITUAL, MusicTheme.fromCode("unknown-theme"));
    }
}

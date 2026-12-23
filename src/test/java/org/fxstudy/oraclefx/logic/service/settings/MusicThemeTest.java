package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Arrays;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MusicThemeTest {
    @Test
    void exposesStableCodes() {
        Assertions.assertEquals("nocturnal-ritual", MusicTheme.NOCTURNAL_RITUAL.code());
        Assertions.assertEquals("fortune-tellers-chamber", MusicTheme.FORTUNE_TELLERS_CHAMBER.code());
    }

    @Test
    void exposesLocalizationKeysForEachTheme() {
        Assertions.assertEquals("music.theme.nocturnalRitual", MusicTheme.NOCTURNAL_RITUAL.messageKey());
        Assertions.assertEquals("music.theme.fortuneTellersChamber", MusicTheme.FORTUNE_TELLERS_CHAMBER.messageKey());
        long distinctKeyCount = Arrays.stream(MusicTheme.values()).map(MusicTheme::messageKey).distinct().count();
        Assertions.assertEquals(MusicTheme.values().length, distinctKeyCount);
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

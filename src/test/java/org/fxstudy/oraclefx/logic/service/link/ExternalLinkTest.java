package org.fxstudy.oraclefx.logic.service.link;

import java.util.Arrays;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ExternalLinkTest {
    @Test
    void exposesExactProjectContactUrls() {
        Assertions.assertEquals("https://github.com/NeoEmo/OracleFX", ExternalLink.GITHUB.url());
        Assertions.assertEquals("https://t.me/ImLunev", ExternalLink.TELEGRAM.url());
        Assertions.assertEquals("mailto:ochenash14@gmail.com", ExternalLink.EMAIL.url());
    }

    @Test
    void exposesStableCodesForMenuItems() {
        Assertions.assertEquals("github", ExternalLink.GITHUB.code());
        Assertions.assertEquals("telegram", ExternalLink.TELEGRAM.code());
        Assertions.assertEquals("email", ExternalLink.EMAIL.code());
    }

    @Test
    void exposesLocalizationKeysForEachLink() {
        Assertions.assertEquals("link.github", ExternalLink.GITHUB.messageKey());
        Assertions.assertEquals("link.telegram", ExternalLink.TELEGRAM.messageKey());
        Assertions.assertEquals("link.email", ExternalLink.EMAIL.messageKey());
        long distinctKeyCount = Arrays
            .stream(ExternalLink.values())
            .map(ExternalLink::messageKey)
            .distinct()
            .count();
        Assertions.assertEquals(ExternalLink.values().length, distinctKeyCount);
    }
}

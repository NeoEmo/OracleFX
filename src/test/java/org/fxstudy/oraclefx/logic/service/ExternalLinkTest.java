package org.fxstudy.oraclefx.logic.service;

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
}

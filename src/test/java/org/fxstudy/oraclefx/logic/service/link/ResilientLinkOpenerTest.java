package org.fxstudy.oraclefx.logic.service.link;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ResilientLinkOpenerTest {
    @Test
    void opensExactLinkThroughPrimaryOpener() {
        List<String> openedLinks = new ArrayList<>();
        List<String> fallbackLinks = new ArrayList<>();
        ResilientLinkOpener opener = new ResilientLinkOpener(openedLinks::add, fallbackLinks::add);

        opener.open(ExternalLink.GITHUB);

        Assertions.assertEquals(List.of("https://github.com/NeoEmo/OracleFX"), openedLinks);
        Assertions.assertTrue(fallbackLinks.isEmpty());
    }

    @Test
    void fallsBackWithExactLinkWhenPrimaryOpenerFails() {
        List<String> fallbackLinks = new ArrayList<>();
        LinkOpener failingOpener = location -> {
            throw new IOException("cannot open " + location);
        };
        ResilientLinkOpener opener = new ResilientLinkOpener(failingOpener, fallbackLinks::add);

        Assertions.assertDoesNotThrow(() -> opener.open(ExternalLink.EMAIL));

        Assertions.assertEquals(List.of("mailto:ochenash14@gmail.com"), fallbackLinks);
    }

    @Test
    void rejectsMissingDependencies() {
        Assertions.assertThrows(NullPointerException.class, () -> new ResilientLinkOpener(null, link -> {}));
        Assertions.assertThrows(NullPointerException.class, () -> new ResilientLinkOpener(link -> {}, null));
        ResilientLinkOpener opener = new ResilientLinkOpener(link -> {}, link -> {});
        Assertions.assertThrows(NullPointerException.class, () -> opener.open(null));
    }
}

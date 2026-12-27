package org.fxstudy.oraclefx.logic.service.storage;

import java.nio.file.Path;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ApplicationDataDirectoryTest {
    @Test
    void resolvesOverridePlatformLocationsAndFallback() {
        Assertions.assertEquals(
                Path.of("C:/custom/history.json"),
                ApplicationDataDirectory.resolveFile(
                        "C:/custom/history.json",
                        "history.json",
                        "Windows 11",
                        "C:/Users/test/AppData/Roaming",
                        "/xdg",
                        "C:/Users/test"
                )
        );
        Assertions.assertEquals(
                Path.of("C:/Users/test/AppData/Roaming").resolve("OracleFX").resolve("history.json"),
                ApplicationDataDirectory.resolveFile(
                        null,
                        "history.json",
                        "Windows 11",
                        "C:/Users/test/AppData/Roaming",
                        "/xdg",
                        "C:/Users/test"
                )
        );
        Assertions.assertEquals(
                Path.of("/xdg").resolve("oraclefx").resolve("content.mv.db"),
                ApplicationDataDirectory.resolveFile(" ", "content.mv.db", "Linux", null, "/xdg", "/home/test")
        );
        Assertions.assertEquals(
                Path.of("/home/test").resolve(".local").resolve("share").resolve("oraclefx").resolve("content.mv.db"),
                ApplicationDataDirectory.resolveFile(null, "content.mv.db", "Linux", null, null, "/home/test")
        );
        Assertions.assertEquals(
                Path.of("C:/Users/test").resolve(".oraclefx").resolve("history.json"),
                ApplicationDataDirectory.resolveFile(null, "history.json", "Windows 11", null, null, "C:/Users/test")
        );
        Assertions.assertEquals(
                Path.of(".oraclefx", "history.json"),
                ApplicationDataDirectory.resolveFile(null, "history.json", "Windows 11", null, null, null)
        );
    }
}

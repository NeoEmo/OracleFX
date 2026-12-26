package org.fxstudy.oraclefx.logic.service.settings;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class WindowModeTest {
    @Test
    void exposesAllFiveModesWithStableCodesAndDefaultMaximized() {
        Assertions.assertEquals(5, WindowMode.values().length);
        Assertions.assertEquals(WindowMode.MAXIMIZED, WindowMode.defaultMode());
        Assertions.assertEquals(WindowMode.MAXIMIZED, WindowMode.DEFAULT);

        Assertions.assertEquals("maximized", WindowMode.MAXIMIZED.code());
        Assertions.assertEquals("window-1280x720", WindowMode.WINDOW_1280x720.code());
        Assertions.assertEquals("window-1600x900", WindowMode.WINDOW_1600x900.code());
        Assertions.assertEquals("window-1920x1080", WindowMode.WINDOW_1920x1080.code());
        Assertions.assertEquals("fullscreen", WindowMode.FULLSCREEN.code());

        Set<String> codes = new HashSet<>();
        for (WindowMode mode : WindowMode.values()) {
            Assertions.assertFalse(mode.code().isBlank(), mode.name());
            Assertions.assertEquals(mode.code(), mode.storageValue(), mode.name());
            Assertions.assertTrue(codes.add(mode.code()), "дублирующийся код: " + mode.code());
        }
    }

    @Test
    void describesPresetSizesAndFullscreenFlag() {
        Assertions.assertEquals(0, WindowMode.MAXIMIZED.width());
        Assertions.assertEquals(0, WindowMode.MAXIMIZED.height());
        Assertions.assertFalse(WindowMode.MAXIMIZED.isFullscreen());
        Assertions.assertFalse(WindowMode.MAXIMIZED.hasPresetSize());

        Assertions.assertEquals(1280, WindowMode.WINDOW_1280x720.width());
        Assertions.assertEquals(720, WindowMode.WINDOW_1280x720.height());
        Assertions.assertTrue(WindowMode.WINDOW_1280x720.hasPresetSize());
        Assertions.assertEquals(1600, WindowMode.WINDOW_1600x900.width());
        Assertions.assertEquals(900, WindowMode.WINDOW_1600x900.height());
        Assertions.assertTrue(WindowMode.WINDOW_1600x900.hasPresetSize());
        Assertions.assertEquals(1920, WindowMode.WINDOW_1920x1080.width());
        Assertions.assertEquals(1080, WindowMode.WINDOW_1920x1080.height());
        Assertions.assertTrue(WindowMode.WINDOW_1920x1080.hasPresetSize());

        Assertions.assertEquals(0, WindowMode.FULLSCREEN.width());
        Assertions.assertEquals(0, WindowMode.FULLSCREEN.height());
        Assertions.assertTrue(WindowMode.FULLSCREEN.isFullscreen());
        Assertions.assertFalse(WindowMode.FULLSCREEN.hasPresetSize());
    }

    @Test
    void parsesStoredCodesWithMaximizedFallback() {
        for (WindowMode mode : WindowMode.values()) {
            Assertions.assertEquals(mode, WindowMode.parse(mode.storageValue()), mode.name());
            Assertions.assertEquals(mode, WindowMode.parse("  " + mode.storageValue().toUpperCase() + " "), mode.name());
            Assertions.assertEquals(mode, WindowMode.parse(mode.name().toLowerCase()), mode.name());
        }

        Assertions.assertEquals(WindowMode.MAXIMIZED, WindowMode.parse(null));
        for (String corrupted : new String[] {"", "   ", "maybe", "1", "window-800x600", "full-screen"}) {
            Assertions.assertEquals(WindowMode.MAXIMIZED, WindowMode.parse(corrupted), "значение: '"
                    + corrupted
                    + "'");
        }
    }
}

package org.fxstudy.oraclefx.logic.service.settings;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ApplicationSettingsTest {
    @Test
    void defaultsToFiftyMillisPerCharacter() {
        ApplicationSettings defaults = ApplicationSettings.defaults();

        Assertions.assertEquals(50, defaults.typingFrameMillis());
        Assertions.assertEquals(10, ApplicationSettings.MIN_TYPING_FRAME_MILLIS);
        Assertions.assertEquals(100, ApplicationSettings.MAX_TYPING_FRAME_MILLIS);
        Assertions.assertEquals(50, ApplicationSettings.DEFAULT_TYPING_FRAME_MILLIS);
    }

    @Test
    void acceptsBoundaryAndMiddleValues() {
        Assertions.assertEquals(10, new ApplicationSettings(10).typingFrameMillis());
        Assertions.assertEquals(50, new ApplicationSettings(50).typingFrameMillis());
        Assertions.assertEquals(100, new ApplicationSettings(100).typingFrameMillis());
    }

    @Test
    void rejectsValuesOutsideRange() {
        for (int invalidValue : new int[] {Integer.MIN_VALUE, -1, 0, 9, 101, Integer.MAX_VALUE}) {
            Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> new ApplicationSettings(invalidValue),
                    "значение вне диапазона: " + invalidValue
            );
        }
    }

    @Test
    void withTypingFrameMillisReturnsUpdatedCopy() {
        ApplicationSettings original = ApplicationSettings.defaults();
        ApplicationSettings updated = original.withTypingFrameMillis(75);

        Assertions.assertEquals(50, original.typingFrameMillis());
        Assertions.assertEquals(75, updated.typingFrameMillis());
        Assertions.assertNotEquals(original, updated);
        Assertions.assertEquals(updated, new ApplicationSettings(75));
        Assertions.assertThrows(IllegalArgumentException.class, () -> original.withTypingFrameMillis(101));
    }
}

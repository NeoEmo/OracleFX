package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Optional;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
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
        Assertions.assertEquals(ReadingButtonBindings.defaults(), defaults.buttonBindings());
        Assertions.assertEquals(Optional.empty(), defaults.userName());
        Assertions.assertFalse(defaults.hasUserName());
        Assertions.assertEquals(DeckKind.FULL, defaults.activeDeck());
        Assertions.assertEquals(32, ApplicationSettings.MAX_USER_NAME_LENGTH);
    }

    @Test
    void activeDeckDefaultsToFullForLegacyConstructorsAndParticipatesInEquality() {
        Assertions.assertEquals(DeckKind.FULL, new ApplicationSettings(50).activeDeck());
        Assertions.assertEquals(
                DeckKind.FULL,
                new ApplicationSettings(50, ReadingButtonBindings.defaults()).activeDeck()
        );
        Assertions.assertEquals(
                DeckKind.FULL,
                new ApplicationSettings(50, ReadingButtonBindings.defaults(), Optional.of("Анна")).activeDeck()
        );
        ApplicationSettings full = ApplicationSettings.defaults();
        ApplicationSettings major = full.withActiveDeck(DeckKind.MAJOR_ARCANA);
        Assertions.assertEquals(DeckKind.MAJOR_ARCANA, major.activeDeck());
        Assertions.assertNotEquals(full, major);
        Assertions.assertEquals(
                major,
                new ApplicationSettings(50, ReadingButtonBindings.defaults(), Optional.empty(), DeckKind.MAJOR_ARCANA)
        );
        Assertions.assertThrows(NullPointerException.class, () -> full.withActiveDeck(null));
    }

    @Test
    void activeDeckPreservedAcrossOtherSettingUpdatesAndChangesDoNotResetOtherFields() {
        ApplicationSettings original = ApplicationSettings
            .defaults()
            .withUserName("Анна")
            .withTypingFrameMillis(70)
            .withActiveDeck(DeckKind.MAJOR_ARCANA);

        ApplicationSettings updated = original
            .withTypingFrameMillis(80)
            .withButtonBinding(1, new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA))
            .withUserName("Борис");

        Assertions.assertEquals(DeckKind.MAJOR_ARCANA, updated.activeDeck());
        Assertions.assertEquals(80, updated.typingFrameMillis());
        Assertions.assertEquals(Optional.of("Борис"), updated.userName());
        Assertions.assertEquals(
                DeckKind.MAJOR_ARCANA,
                updated.withActiveDeck(DeckKind.FULL).withActiveDeck(DeckKind.MAJOR_ARCANA).activeDeck()
        );
        ApplicationSettings switched = updated.withActiveDeck(DeckKind.FULL);
        Assertions.assertEquals(DeckKind.FULL, switched.activeDeck());
        Assertions.assertEquals(updated.typingFrameMillis(), switched.typingFrameMillis());
        Assertions.assertEquals(updated.buttonBindings(), switched.buttonBindings());
        Assertions.assertEquals(updated.userName(), switched.userName());
    }

    @Test
    void acceptsBoundaryAndMiddleValues() {
        Assertions.assertEquals(10, new ApplicationSettings(10).typingFrameMillis());
        Assertions.assertEquals(50, new ApplicationSettings(50).typingFrameMillis());
        Assertions.assertEquals(100, new ApplicationSettings(100).typingFrameMillis());
        Assertions.assertEquals(ReadingButtonBindings.defaults(), new ApplicationSettings(50).buttonBindings());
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
        Assertions.assertThrows(NullPointerException.class, () -> new ApplicationSettings(50, null));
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

    @Test
    void withButtonBindingUpdatesBindingsAndPreservesTypingSpeed() {
        ApplicationSettings original = ApplicationSettings.defaults().withTypingFrameMillis(70);
        ReadingButtonBinding unique = new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.FULL);
        ApplicationSettings updated = original.withButtonBinding(0, unique);

        Assertions.assertEquals(
                new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL),
                original.buttonBindings().binding(0)
        );
        Assertions.assertEquals(unique, updated.buttonBindings().binding(0));
        Assertions.assertEquals(70, updated.typingFrameMillis());
        Assertions.assertEquals(50, updated.withTypingFrameMillis(50).typingFrameMillis());
        Assertions.assertEquals(unique, updated.withTypingFrameMillis(50).buttonBindings().binding(0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> original.withButtonBinding(4, unique));
        Assertions.assertThrows(NullPointerException.class, () -> original.withButtonBinding(0, null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> original.withButtonBinding(
                0,
                new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA)
        ));
    }

    @Test
    void normalizesAndValidatesUserName() {
        ApplicationSettings withName = ApplicationSettings.defaults().withUserName("  Анна  ");

        Assertions.assertEquals(Optional.of("Анна"), withName.userName());
        Assertions.assertTrue(withName.hasUserName());
        Assertions.assertEquals(Optional.of("A"), ApplicationSettings.defaults().withUserName(" A ").userName());
        Assertions.assertEquals(
                Optional.of("x".repeat(32)),
                ApplicationSettings.defaults().withUserName(" " + "x".repeat(32) + " ").userName()
        );
        Assertions.assertEquals(
                Optional.of("Анна"),
                new ApplicationSettings(50, ReadingButtonBindings.defaults(), Optional.of("  Анна  ")).userName()
        );
    }

    @Test
    void rejectsBlankTooLongAndNullUserName() {
        for (String invalidName : new String[] {"", "   ", "\t\n"}) {
            Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> ApplicationSettings.defaults().withUserName(invalidName),
                    "пустое имя: '" + invalidName + "'"
            );
        }
        Assertions.assertThrows(IllegalArgumentException.class, () -> ApplicationSettings
            .defaults()
            .withUserName("x".repeat(33)));
        Assertions.assertThrows(NullPointerException.class, () -> ApplicationSettings.defaults().withUserName(null));
        Assertions.assertThrows(NullPointerException.class, () -> new ApplicationSettings(
                50,
                ReadingButtonBindings.defaults(),
                null
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ApplicationSettings(
                50,
                ReadingButtonBindings.defaults(),
                Optional.of("   ")
        ));
    }

    @Test
    void userNamePreservedAcrossOtherSettingUpdates() {
        ApplicationSettings original = ApplicationSettings.defaults().withUserName("  Анна  ");
        ApplicationSettings updated = original
            .withTypingFrameMillis(70)
            .withButtonBinding(1, new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA));

        Assertions.assertEquals(Optional.of("Анна"), updated.userName());
        Assertions.assertEquals(70, updated.typingFrameMillis());
        Assertions.assertEquals(Optional.of("Анна"), updated.withUserName(" Борис ").withUserName("Анна").userName());
    }
}

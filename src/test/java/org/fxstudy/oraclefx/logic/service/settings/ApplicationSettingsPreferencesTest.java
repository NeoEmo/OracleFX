package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Optional;
import java.util.UUID;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javafx.scene.input.KeyCode;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.fxstudy.oraclefx.logic.model.prediction.ReadingId;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ApplicationSettingsPreferencesTest {
    private Preferences node;

    @BeforeEach
    void createIsolatedNode() {
        node = Preferences.userRoot().node("oraclefx-application-preferences-test-" + UUID.randomUUID());
    }

    @AfterEach
    void removeIsolatedNode() throws BackingStoreException {
        node.removeNode();
    }

    @Test
    void defaultsToFiftyMillisWhenNothingIsStored() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);

        Assertions.assertEquals(ApplicationSettings.defaults(), preferences.load());
        Assertions.assertEquals(50, preferences.load().typingFrameMillis());
        Assertions.assertFalse(preferences.isFixed());
    }

    @Test
    void savesAndLoadsTypingSpeedAcrossInstances() {
        ApplicationSettings selected = ApplicationSettings.defaults().withTypingFrameMillis(75);
        ApplicationSettingsPreferences firstLaunch = new ApplicationSettingsPreferences(node);
        firstLaunch.save(selected);

        ApplicationSettingsPreferences nextLaunch = new ApplicationSettingsPreferences(node);
        Assertions.assertEquals(selected, nextLaunch.load());
        Assertions.assertEquals("75", node.get(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, null));
    }

    @Test
    void acceptsBoundaryAndTrimmedStoredValues() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);

        node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, "10");
        Assertions.assertEquals(10, preferences.load().typingFrameMillis());

        node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, "100");
        Assertions.assertEquals(100, preferences.load().typingFrameMillis());

        node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, " 75 ");
        Assertions.assertEquals(75, preferences.load().typingFrameMillis());
    }

    @Test
    void fallsBackToFiftyForCorruptedOrOutOfRangeValues() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);

        for (String corruptedValue :
                new String[] {"", "   ", "not-a-number", "50.5", "null", "0", "-1", "9", "101", "99999999999999999999"}) {
            node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, corruptedValue);
            Assertions.assertEquals(
                    50,
                    preferences.load().typingFrameMillis(),
                    "повреждённое значение: '" + corruptedValue + "'"
            );
        }
    }

    @Test
    void rejectsNullSettingsOnSave() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);

        Assertions.assertThrows(NullPointerException.class, () -> preferences.save(null));
    }

    @Test
    void fallsBackWithoutThrowingWhenPreferencesNodeIsUnavailable() throws Exception {
        Preferences removedNode = node.node("removed");
        removedNode.removeNode();
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(removedNode);

        Assertions.assertEquals(ApplicationSettings.defaults(), preferences.load());
        Assertions.assertDoesNotThrow(() -> preferences.save(ApplicationSettings.defaults().withTypingFrameMillis(80)));
    }

    @Test
    void applicationSettingsDoNotOverwriteOtherPreferenceStores() {
        InterfaceLanguagePreferences languagePreferences = new InterfaceLanguagePreferences(node);
        SoundSettingsPreferences soundPreferences = new SoundSettingsPreferences(node);
        KeyBindingsPreferences keyBindingsPreferences = new KeyBindingsPreferences(node);
        GraphicsSettingsPreferences graphicsPreferences = new GraphicsSettingsPreferences(node);
        ApplicationSettingsPreferences applicationPreferences = new ApplicationSettingsPreferences(node);
        InterfaceLanguage language = InterfaceLanguage.EN;
        SoundSettings sound = new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        KeyBindings keyBindings = KeyBindings.defaults().withKey(KeyBindingAction.MAGIC_SLOT_1, KeyCode.Q);
        GraphicsSettings graphics = GraphicsSettings.defaults().withParticlesEnabled(false);
        ApplicationSettings application = ApplicationSettings.defaults().withTypingFrameMillis(80);

        languagePreferences.save(language);
        soundPreferences.save(sound);
        keyBindingsPreferences.save(keyBindings);
        graphicsPreferences.save(graphics);
        applicationPreferences.save(application);

        Assertions.assertEquals(application, applicationPreferences.load());
        Assertions.assertEquals(language, languagePreferences.load());
        Assertions.assertEquals(sound, soundPreferences.load());
        Assertions.assertEquals(keyBindings, keyBindingsPreferences.load());
        Assertions.assertEquals(graphics, graphicsPreferences.load());

        graphicsPreferences.save(GraphicsSettings.defaults());
        Assertions.assertEquals(application, applicationPreferences.load());
        Assertions.assertEquals("80", node.get(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, null));
    }

    @Test
    void fixedPreferencesDoNotTouchSystemStore() {
        Preferences otherNode = node.node("other");
        ApplicationSettings fixedSettings = ApplicationSettings.defaults().withTypingFrameMillis(30);
        ApplicationSettingsPreferences preferences = ApplicationSettingsPreferences.fixed(fixedSettings);

        Assertions.assertTrue(preferences.isFixed());
        Assertions.assertEquals(fixedSettings, preferences.load());
        preferences.save(ApplicationSettings.defaults().withTypingFrameMillis(90));

        Assertions.assertEquals(fixedSettings, preferences.load());
        Assertions.assertNull(node.get(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, null));
        Assertions.assertNull(otherNode.get(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, null));
    }

    @Test
    void savesAndLoadsReadingButtonBindingsAcrossInstancesIncludingDuplicates() {
        ReadingButtonBinding duplicate = new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.FULL);
        ApplicationSettings selected = ApplicationSettings
            .defaults()
            .withTypingFrameMillis(75)
            .withButtonBinding(0, duplicate)
            .withButtonBinding(2, duplicate);
        ApplicationSettingsPreferences firstLaunch = new ApplicationSettingsPreferences(node);
        firstLaunch.save(selected);

        ApplicationSettingsPreferences nextLaunch = new ApplicationSettingsPreferences(node);
        Assertions.assertEquals(selected, nextLaunch.load());
        Assertions.assertEquals(duplicate, nextLaunch.load().buttonBindings().binding(0));
        Assertions.assertEquals(duplicate, nextLaunch.load().buttonBindings().binding(2));
        Assertions.assertEquals(
                "three_card",
                node.get(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + "0", null)
        );
        Assertions.assertEquals("FULL", node.get(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + "0", null));
        Assertions.assertEquals("daily", node.get(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + "1", null));
        Assertions.assertEquals(
                "MAJOR_ARCANA",
                node.get(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + "1", null)
        );
    }

    @Test
    void missingOrCorruptedReadingBindingsFallBackPerSlot() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);
        Assertions.assertEquals(ReadingButtonBindings.defaults(), preferences.load().buttonBindings());

        node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, "65");
        node.put(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + "0", "three_card");
        node.put(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + "0", " major_arcana ");
        Assertions.assertEquals(
                new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA),
                preferences.load().buttonBindings().binding(0)
        );
        Assertions.assertEquals(65, preferences.load().typingFrameMillis());

        node.put(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + "0", "unknown");
        node.put(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + "1", "not-a-deck");
        node.put(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + "2", "future_reading");
        node.put(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + "2", "FULL");
        ApplicationSettings loaded = preferences.load();
        Assertions.assertEquals(ReadingButtonBindings.defaults(), loaded.buttonBindings());
        Assertions.assertEquals(65, loaded.typingFrameMillis());

        node.put(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + "2", "yes_no");
        node.put(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + "2", "MAJOR_ARCANA");
        Assertions.assertEquals(
                new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA),
                preferences.load().buttonBindings().binding(2)
        );
        node.put(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + "2", "future_reading");

        node.remove(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + "3");
        Assertions.assertEquals(ReadingButtonBindings.defaults(), preferences.load().buttonBindings());
    }

    @Test
    void applicationSettingsDoNotOverwriteReadingBindingsOfOtherStores() {
        SoundSettingsPreferences soundPreferences = new SoundSettingsPreferences(node);
        GraphicsSettingsPreferences graphicsPreferences = new GraphicsSettingsPreferences(node);
        ApplicationSettingsPreferences applicationPreferences = new ApplicationSettingsPreferences(node);
        ApplicationSettings application = ApplicationSettings
            .defaults()
            .withButtonBinding(3, new ReadingButtonBinding(ReadingId.DAILY, DeckKind.FULL));
        SoundSettings sound = SoundSettings.defaults().withMuted(true);

        applicationPreferences.save(application);
        soundPreferences.save(sound);

        Assertions.assertEquals(application, applicationPreferences.load());
        Assertions.assertEquals(sound, soundPreferences.load());
        graphicsPreferences.save(GraphicsSettings.defaults());
        Assertions.assertEquals(application, applicationPreferences.load());
    }

    @Test
    void savesAndLoadsUserNameAcrossInstances() {
        ApplicationSettings selected = ApplicationSettings.defaults().withUserName("  Анна  ");
        ApplicationSettingsPreferences firstLaunch = new ApplicationSettingsPreferences(node);
        firstLaunch.save(selected);

        Assertions.assertEquals("Анна", node.get(ApplicationSettingsPreferences.USER_NAME_KEY, null));
        ApplicationSettingsPreferences nextLaunch = new ApplicationSettingsPreferences(node);
        Assertions.assertEquals(selected, nextLaunch.load());
        Assertions.assertEquals(Optional.of("Анна"), nextLaunch.load().userName());
    }

    @Test
    void missingCorruptedOrBlankUserNameFallsBackToEmptyWithoutAffectingOtherSettings() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);
        node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, "65");
        node.put(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + "0", "three_card");
        node.put(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + "0", "major_arcana");

        Assertions.assertEquals(Optional.empty(), preferences.load().userName());
        Assertions.assertEquals(65, preferences.load().typingFrameMillis());
        Assertions.assertEquals(
                new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA),
                preferences.load().buttonBindings().binding(0)
        );

        for (String corruptedValue : new String[] {"", "   ", "\t", "x".repeat(33)}) {
            node.put(ApplicationSettingsPreferences.USER_NAME_KEY, corruptedValue);
            ApplicationSettings loaded = preferences.load();
            Assertions.assertEquals(Optional.empty(), loaded.userName(), "повреждённое имя: '" + corruptedValue + "'");
            Assertions.assertEquals(65, loaded.typingFrameMillis());
            Assertions.assertEquals(
                    new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA),
                    loaded.buttonBindings().binding(0)
            );
        }

        node.put(ApplicationSettingsPreferences.USER_NAME_KEY, "  Борис  ");
        Assertions.assertEquals(Optional.of("Борис"), preferences.load().userName());
    }

    @Test
    void removingUserNameClearsStoredKey() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);
        preferences.save(ApplicationSettings.defaults().withUserName("Анна"));
        Assertions.assertNotNull(node.get(ApplicationSettingsPreferences.USER_NAME_KEY, null));

        preferences.save(ApplicationSettings.defaults());
        Assertions.assertNull(node.get(ApplicationSettingsPreferences.USER_NAME_KEY, null));
        Assertions.assertEquals(Optional.empty(), preferences.load().userName());
    }

    @Test
    void fixedPreferencesKeepUserNameWithoutTouchingSystemStore() {
        ApplicationSettings fixedSettings = ApplicationSettings.defaults().withUserName("Анна");
        ApplicationSettingsPreferences preferences = ApplicationSettingsPreferences.fixed(fixedSettings);

        Assertions.assertEquals(Optional.of("Анна"), preferences.load().userName());
        preferences.save(ApplicationSettings.defaults().withUserName("Борис"));
        Assertions.assertEquals(Optional.of("Анна"), preferences.load().userName());
        Assertions.assertNull(node.get(ApplicationSettingsPreferences.USER_NAME_KEY, null));
    }

    @Test
    void defaultsToFullActiveDeckWhenNothingIsStored() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);

        Assertions.assertEquals(DeckKind.FULL, preferences.load().activeDeck());
    }

    @Test
    void savesAndLoadsActiveDeckAcrossInstances() {
        ApplicationSettingsPreferences firstLaunch = new ApplicationSettingsPreferences(node);
        firstLaunch.save(ApplicationSettings.defaults().withActiveDeck(DeckKind.MAJOR_ARCANA));

        Assertions.assertEquals("MAJOR_ARCANA", node.get(ApplicationSettingsPreferences.ACTIVE_DECK_KEY, null));
        ApplicationSettingsPreferences nextLaunch = new ApplicationSettingsPreferences(node);
        Assertions.assertEquals(DeckKind.MAJOR_ARCANA, nextLaunch.load().activeDeck());

        nextLaunch.save(nextLaunch.load().withActiveDeck(DeckKind.FULL));
        Assertions.assertEquals("FULL", node.get(ApplicationSettingsPreferences.ACTIVE_DECK_KEY, null));
        Assertions.assertEquals(DeckKind.FULL, new ApplicationSettingsPreferences(node).load().activeDeck());
    }

    @Test
    void activeDeckPreservedAlongsideOtherSettingsAndNormalizedStoredValueLoaded() {
        ApplicationSettings selected = ApplicationSettings
            .defaults()
            .withTypingFrameMillis(75)
            .withUserName("Анна")
            .withActiveDeck(DeckKind.MAJOR_ARCANA);
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);
        preferences.save(selected);

        ApplicationSettings loaded = new ApplicationSettingsPreferences(node).load();
        Assertions.assertEquals(selected, loaded);
        Assertions.assertEquals(DeckKind.MAJOR_ARCANA, loaded.activeDeck());
        Assertions.assertEquals(75, loaded.typingFrameMillis());
        Assertions.assertEquals(Optional.of("Анна"), loaded.userName());

        node.put(ApplicationSettingsPreferences.ACTIVE_DECK_KEY, " major_arcana ");
        Assertions.assertEquals(DeckKind.MAJOR_ARCANA, preferences.load().activeDeck());
    }

    @Test
    void missingOrCorruptedActiveDeckFallsBackToFullWithoutAffectingOtherSettings() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);
        node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, "65");
        node.put(ApplicationSettingsPreferences.USER_NAME_KEY, "Анна");
        node.put(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + "0", "three_card");
        node.put(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + "0", "major_arcana");

        Assertions.assertEquals(DeckKind.FULL, preferences.load().activeDeck());

        for (String corruptedValue : new String[] {"", "   ", "unknown", "ALL", "major", "null"}) {
            node.put(ApplicationSettingsPreferences.ACTIVE_DECK_KEY, corruptedValue);
            ApplicationSettings loaded = preferences.load();
            Assertions.assertEquals(DeckKind.FULL, loaded.activeDeck(), "повреждённая колода: '"
                    + corruptedValue
                    + "'");
            Assertions.assertEquals(65, loaded.typingFrameMillis());
            Assertions.assertEquals(Optional.of("Анна"), loaded.userName());
            Assertions.assertEquals(
                    new ReadingButtonBinding(ReadingId.THREE_CARD, DeckKind.MAJOR_ARCANA),
                    loaded.buttonBindings().binding(0)
            );
        }
    }

    @Test
    void fixedPreferencesKeepActiveDeckWithoutTouchingSystemStore() {
        ApplicationSettings fixedSettings = ApplicationSettings.defaults().withActiveDeck(DeckKind.MAJOR_ARCANA);
        ApplicationSettingsPreferences preferences = ApplicationSettingsPreferences.fixed(fixedSettings);

        Assertions.assertEquals(DeckKind.MAJOR_ARCANA, preferences.load().activeDeck());
        preferences.save(ApplicationSettings.defaults().withActiveDeck(DeckKind.FULL));
        Assertions.assertEquals(DeckKind.MAJOR_ARCANA, preferences.load().activeDeck());
        Assertions.assertNull(node.get(ApplicationSettingsPreferences.ACTIVE_DECK_KEY, null));
    }
}

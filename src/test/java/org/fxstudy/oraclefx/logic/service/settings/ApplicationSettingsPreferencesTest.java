package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Arrays;
import java.util.List;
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
    void savesAndLoadsUniqueReadingButtonBindingsAcrossInstances() {
        ReadingButtonBinding uniqueFirst = new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.FULL);
        ReadingButtonBinding uniqueSecond = new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.MAJOR_ARCANA);
        ApplicationSettings selected = ApplicationSettings
            .defaults()
            .withTypingFrameMillis(75)
            .withButtonBinding(0, uniqueFirst)
            .withButtonBinding(2, uniqueSecond);
        ApplicationSettingsPreferences firstLaunch = new ApplicationSettingsPreferences(node);
        firstLaunch.save(selected);

        ApplicationSettingsPreferences nextLaunch = new ApplicationSettingsPreferences(node);
        Assertions.assertEquals(selected, nextLaunch.load());
        Assertions.assertEquals(uniqueFirst, nextLaunch.load().buttonBindings().binding(0));
        Assertions.assertEquals(uniqueSecond, nextLaunch.load().buttonBindings().binding(2));
        Assertions.assertEquals(
                "yes_no",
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
    void missingKeysUseDefaultsAndValidPartialStoredBindingsArePreserved() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);
        Assertions.assertEquals(ReadingButtonBindings.defaults(), preferences.load().buttonBindings());

        node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, "65");
        node.put(ApplicationSettingsPreferences.USER_NAME_KEY, "Анна");
        node.put(ApplicationSettingsPreferences.ACTIVE_DECK_KEY, "MAJOR_ARCANA");
        node.put(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + "0", "yes_no");
        node.put(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + "0", " full ");

        ApplicationSettings loaded = preferences.load();
        ReadingButtonBindings expected =
                ReadingButtonBindings
            .defaults()
            .withBinding(0, new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.FULL));
        Assertions.assertEquals(expected, loaded.buttonBindings());
        Assertions.assertEquals(65, loaded.typingFrameMillis());
        Assertions.assertEquals(Optional.of("Анна"), loaded.userName());
        Assertions.assertEquals(DeckKind.MAJOR_ARCANA, loaded.activeDeck());
    }

    @Test
    void corruptedOrIncompleteStoredReadingBindingsFallBackToDefaultsPreservingOtherSettings() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);
        node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, "65");
        node.put(ApplicationSettingsPreferences.USER_NAME_KEY, "Анна");
        node.put(ApplicationSettingsPreferences.ACTIVE_DECK_KEY, "MAJOR_ARCANA");

        List<String[]> corruptedCases = List.of(
                new String[] {"unknown", "FULL"},
                new String[] {"three_card", "not-a-deck"},
                new String[] {"future_reading", "FULL"},
                new String[] {"three_card", null},
                new String[] {null, "MAJOR_ARCANA"}
        );
        for (String[] corruptedCase : corruptedCases) {
            clearReadingBindings();
            putStoredBinding(0, corruptedCase[0], corruptedCase[1]);
            putStoredBinding(1, "daily", "MAJOR_ARCANA");
            putStoredBinding(2, "three_card", "FULL");
            putStoredBinding(3, "three_card", "MAJOR_ARCANA");

            ApplicationSettings loaded = preferences.load();
            Assertions.assertEquals(
                    ReadingButtonBindings.defaults(),
                    loaded.buttonBindings(),
                    "повреждённые привязки: " + Arrays.toString(corruptedCase)
            );
            Assertions.assertEquals(65, loaded.typingFrameMillis());
            Assertions.assertEquals(Optional.of("Анна"), loaded.userName());
            Assertions.assertEquals(DeckKind.MAJOR_ARCANA, loaded.activeDeck());
        }
    }

    @Test
    void duplicateStoredReadingBindingsFallBackToDefaultsPreservingOtherSettings() {
        ApplicationSettingsPreferences preferences = new ApplicationSettingsPreferences(node);
        node.put(ApplicationSettingsPreferences.TYPING_FRAME_MILLIS_KEY, "75");
        node.put(ApplicationSettingsPreferences.USER_NAME_KEY, "Мария");
        node.put(ApplicationSettingsPreferences.ACTIVE_DECK_KEY, "MAJOR_ARCANA");

        List<List<String[]>> duplicateCases = List.of(
                List.of(
                        new String[] {"three_card", "FULL"},
                        new String[] {"daily", "MAJOR_ARCANA"},
                        new String[] {"three_card", "FULL"},
                        new String[] {"three_card", "MAJOR_ARCANA"}
                ),
                List.of(
                        new String[] {"yes_no", "FULL"},
                        new String[] {"daily", "MAJOR_ARCANA"},
                        new String[] {"three_card", "FULL"},
                        new String[] {"daily", "MAJOR_ARCANA"}
                )
        );
        for (List<String[]> slots : duplicateCases) {
            clearReadingBindings();
            for (int slotIndex = 0; slotIndex < slots.size(); slotIndex++) {
                putStoredBinding(slotIndex, slots.get(slotIndex)[0], slots.get(slotIndex)[1]);
            }

            ApplicationSettings loaded = preferences.load();
            Assertions.assertEquals(ReadingButtonBindings.defaults(), loaded.buttonBindings());
            Assertions.assertEquals(75, loaded.typingFrameMillis());
            Assertions.assertEquals(Optional.of("Мария"), loaded.userName());
            Assertions.assertEquals(DeckKind.MAJOR_ARCANA, loaded.activeDeck());
        }
    }

    private void clearReadingBindings() {
        for (int slotIndex = 0; slotIndex < ReadingButtonBindings.SLOT_COUNT; slotIndex++) {
            node.remove(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + slotIndex);
            node.remove(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + slotIndex);
        }
    }

    private void putStoredBinding(int slotIndex, String reading, String deck) {
        if (reading == null) {
            node.remove(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + slotIndex);
        } else {
            node.put(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + slotIndex, reading);
        }
        if (deck == null) {
            node.remove(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + slotIndex);
        } else {
            node.put(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + slotIndex, deck);
        }
    }

    @Test
    void applicationSettingsDoNotOverwriteReadingBindingsOfOtherStores() {
        SoundSettingsPreferences soundPreferences = new SoundSettingsPreferences(node);
        GraphicsSettingsPreferences graphicsPreferences = new GraphicsSettingsPreferences(node);
        ApplicationSettingsPreferences applicationPreferences = new ApplicationSettingsPreferences(node);
        ApplicationSettings application = ApplicationSettings
            .defaults()
            .withButtonBinding(3, new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.FULL));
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
        node.put(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + "0", "yes_no");
        node.put(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + "0", "full");

        Assertions.assertEquals(Optional.empty(), preferences.load().userName());
        Assertions.assertEquals(65, preferences.load().typingFrameMillis());
        Assertions.assertEquals(
                new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.FULL),
                preferences.load().buttonBindings().binding(0)
        );

        for (String corruptedValue : new String[] {"", "   ", "\t", "x".repeat(33)}) {
            node.put(ApplicationSettingsPreferences.USER_NAME_KEY, corruptedValue);
            ApplicationSettings loaded = preferences.load();
            Assertions.assertEquals(Optional.empty(), loaded.userName(), "повреждённое имя: '" + corruptedValue + "'");
            Assertions.assertEquals(65, loaded.typingFrameMillis());
            Assertions.assertEquals(
                    new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.FULL),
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
        node.put(ApplicationSettingsPreferences.BUTTON_READING_KEY_PREFIX + "0", "yes_no");
        node.put(ApplicationSettingsPreferences.BUTTON_DECK_KEY_PREFIX + "0", "full");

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
                    new ReadingButtonBinding(ReadingId.YES_NO, DeckKind.FULL),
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

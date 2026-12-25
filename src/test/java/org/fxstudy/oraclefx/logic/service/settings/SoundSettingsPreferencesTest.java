package org.fxstudy.oraclefx.logic.service.settings;

import java.util.UUID;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SoundSettingsPreferencesTest {
    private Preferences node;

    @BeforeEach
    void createIsolatedNode() {
        node = Preferences.userRoot().node("oraclefx-sound-preferences-test-" + UUID.randomUUID());
    }

    @AfterEach
    void removeIsolatedNode() throws BackingStoreException {
        node.removeNode();
    }

    @Test
    void defaultsWhenNothingIsStored() {
        SoundSettingsPreferences preferences = new SoundSettingsPreferences(node);

        Assertions.assertEquals(SoundSettings.defaults(), preferences.load());
    }

    @Test
    void savesAndLoadsSelectedSoundSettings() {
        SoundSettings selected = new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER);
        SoundSettingsPreferences firstLaunch = new SoundSettingsPreferences(node);
        firstLaunch.save(selected);

        SoundSettingsPreferences nextLaunch = new SoundSettingsPreferences(node);
        Assertions.assertEquals(selected, nextLaunch.load());
    }

    @Test
    void savesAndLoadsDisabledOracleSpeech() {
        SoundSettings selected = new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER, false);
        SoundSettingsPreferences firstLaunch = new SoundSettingsPreferences(node);
        firstLaunch.save(selected);

        SoundSettingsPreferences nextLaunch = new SoundSettingsPreferences(node);
        SoundSettings loaded = nextLaunch.load();

        Assertions.assertEquals(selected, loaded);
        Assertions.assertFalse(loaded.oracleSpeechEnabled());
        Assertions.assertEquals("72", node.get(SoundSettingsPreferences.MUSIC_VOLUME_KEY, null));
        Assertions.assertEquals("48", node.get(SoundSettingsPreferences.SFX_VOLUME_KEY, null));
        Assertions.assertEquals("true", node.get(SoundSettingsPreferences.MUTED_KEY, null));
        Assertions.assertEquals(
                MusicTheme.FORTUNE_TELLERS_CHAMBER.code(),
                node.get(SoundSettingsPreferences.MUSIC_THEME_KEY, null)
        );
        Assertions.assertEquals("false", node.get(SoundSettingsPreferences.ORACLE_SPEECH_KEY, null));
    }

    @Test
    void defaultsOracleSpeechToEnabledWhenMissingOrCorrupted() {
        SoundSettingsPreferences missing = new SoundSettingsPreferences(node);

        Assertions.assertTrue(missing.load().oracleSpeechEnabled());
        Assertions.assertEquals(SoundSettings.defaults(), missing.load());

        node.put(SoundSettingsPreferences.MUSIC_VOLUME_KEY, "80");
        node.put(SoundSettingsPreferences.ORACLE_SPEECH_KEY, "maybe");
        SoundSettings corrupted = new SoundSettingsPreferences(node).load();

        Assertions.assertTrue(corrupted.oracleSpeechEnabled());
        Assertions.assertEquals(80, corrupted.musicVolumePercent());
        Assertions.assertEquals(SoundSettings.DEFAULT_SFX_VOLUME_PERCENT, corrupted.sfxVolumePercent());
        Assertions.assertEquals(SoundSettings.DEFAULT_MUTED, corrupted.muted());
        Assertions.assertEquals(SoundSettings.DEFAULT_MUSIC_THEME, corrupted.musicTheme());

        node.put(SoundSettingsPreferences.ORACLE_SPEECH_KEY, " FALSE ");
        Assertions.assertFalse(new SoundSettingsPreferences(node).load().oracleSpeechEnabled());
        node.put(SoundSettingsPreferences.ORACLE_SPEECH_KEY, "TrUe");
        Assertions.assertTrue(new SoundSettingsPreferences(node).load().oracleSpeechEnabled());
    }

    @Test
    void fallsBackToDefaultsForEveryCorruptedStoredValue() {
        node.put(SoundSettingsPreferences.MUSIC_VOLUME_KEY, "not-a-number");
        node.put(SoundSettingsPreferences.SFX_VOLUME_KEY, "150");
        node.put(SoundSettingsPreferences.MUTED_KEY, "maybe");
        node.put(SoundSettingsPreferences.MUSIC_THEME_KEY, "unknown-theme");
        node.put(SoundSettingsPreferences.ORACLE_SPEECH_KEY, "broken");

        SoundSettingsPreferences preferences = new SoundSettingsPreferences(node);
        Assertions.assertEquals(SoundSettings.defaults(), preferences.load());
    }

    @Test
    void keepsValidValuesWhenOnlyOneStoredValueIsCorrupted() {
        node.put(SoundSettingsPreferences.MUSIC_VOLUME_KEY, "80");
        node.put(SoundSettingsPreferences.SFX_VOLUME_KEY, "broken");
        node.put(SoundSettingsPreferences.MUTED_KEY, "true");
        node.put(SoundSettingsPreferences.MUSIC_THEME_KEY, MusicTheme.FORTUNE_TELLERS_CHAMBER.code());

        SoundSettings loaded = new SoundSettingsPreferences(node).load();

        Assertions.assertEquals(80, loaded.musicVolumePercent());
        Assertions.assertEquals(SoundSettings.DEFAULT_SFX_VOLUME_PERCENT, loaded.sfxVolumePercent());
        Assertions.assertTrue(loaded.muted());
        Assertions.assertEquals(MusicTheme.FORTUNE_TELLERS_CHAMBER, loaded.musicTheme());
    }

    @Test
    void fallsBackForNegativeVolumeAndUnknownMutedText() {
        node.put(SoundSettingsPreferences.MUSIC_VOLUME_KEY, "-5");
        node.put(SoundSettingsPreferences.SFX_VOLUME_KEY, " 75 ");
        node.put(SoundSettingsPreferences.MUTED_KEY, "");
        node.put(SoundSettingsPreferences.MUSIC_THEME_KEY, "  " + MusicTheme.NOCTURNAL_RITUAL.code() + "  ");

        SoundSettings loaded = new SoundSettingsPreferences(node).load();

        Assertions.assertEquals(SoundSettings.DEFAULT_MUSIC_VOLUME_PERCENT, loaded.musicVolumePercent());
        Assertions.assertEquals(75, loaded.sfxVolumePercent());
        Assertions.assertEquals(SoundSettings.DEFAULT_MUTED, loaded.muted());
        Assertions.assertEquals(MusicTheme.NOCTURNAL_RITUAL, loaded.musicTheme());
    }

    @Test
    void rejectsNullSettingsOnSave() {
        SoundSettingsPreferences preferences = new SoundSettingsPreferences(node);

        Assertions.assertThrows(NullPointerException.class, () -> preferences.save(null));
    }

    @Test
    void fallsBackWithoutThrowingWhenPreferencesNodeIsUnavailable() throws Exception {
        Preferences removedNode = node.node("removed");
        removedNode.removeNode();
        SoundSettingsPreferences preferences = new SoundSettingsPreferences(removedNode);

        Assertions.assertEquals(SoundSettings.defaults(), preferences.load());
        Assertions.assertDoesNotThrow(() -> preferences.save(
                new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER)
        ));
    }

    @Test
    void soundSettingsAndLanguagePreferencesDoNotOverwriteEachOther() {
        InterfaceLanguagePreferences languagePreferences = new InterfaceLanguagePreferences(node);
        SoundSettingsPreferences soundPreferences = new SoundSettingsPreferences(node);
        languagePreferences.save(InterfaceLanguage.EN);
        SoundSettings selected = new SoundSettings(72, 48, true, MusicTheme.FORTUNE_TELLERS_CHAMBER, false);

        soundPreferences.save(selected);

        Assertions.assertEquals(selected, soundPreferences.load());
        Assertions.assertFalse(soundPreferences.load().oracleSpeechEnabled());
        Assertions.assertEquals(InterfaceLanguage.EN, languagePreferences.load());

        languagePreferences.save(InterfaceLanguage.RU);

        Assertions.assertEquals(selected, soundPreferences.load());
        Assertions.assertEquals(InterfaceLanguage.RU, languagePreferences.load());
    }
}

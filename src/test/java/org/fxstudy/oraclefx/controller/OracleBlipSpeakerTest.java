package org.fxstudy.oraclefx.controller;

import java.util.List;
import org.fxstudy.oraclefx.utils.RecordingSoundEffects;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OracleBlipSpeakerTest {
    private static final int ENOUGH_CHARACTERS_FOR_BLIPS = 60;

    @Test
    void generatesBlipsByDefaultOnTypedCharacters() {
        RecordingSoundEffects soundEffects = new RecordingSoundEffects();
        OracleBlipSpeaker speaker = new OracleBlipSpeaker(soundEffects);

        for (int characterIndex = 0; characterIndex < ENOUGH_CHARACTERS_FOR_BLIPS; characterIndex++) {
            speaker.onTypedCharacter();
        }

        Assertions.assertTrue(countBlips(soundEffects) > 0L, "включённая речь Оракула должна генерировать blip");
    }

    @Test
    void disablingImmediatelyStopsActiveBlipAndSuppressesFurtherBlips() {
        RecordingSoundEffects soundEffects = new RecordingSoundEffects();
        OracleBlipSpeaker speaker = new OracleBlipSpeaker(soundEffects);
        for (int characterIndex = 0; characterIndex < ENOUGH_CHARACTERS_FOR_BLIPS; characterIndex++) {
            speaker.onTypedCharacter();
        }
        long blipsBeforeDisable = countBlips(soundEffects);
        Assertions.assertTrue(blipsBeforeDisable > 0L);

        speaker.setEnabled(false);

        Assertions.assertEquals(
                RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT,
                soundEffects.events().getLast(),
                "выключение речи Оракула должно немедленно остановить blip"
        );
        long blipsAfterDisable = countBlips(soundEffects);
        long stopsAfterDisable = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT);

        for (int characterIndex = 0; characterIndex < ENOUGH_CHARACTERS_FOR_BLIPS * 2; characterIndex++) {
            speaker.onTypedCharacter();
        }

        Assertions.assertEquals(blipsBeforeDisable, blipsAfterDisable, "blip до выключения");
        Assertions.assertEquals(blipsAfterDisable, countBlips(soundEffects), "выключенная речь не генерирует blip");
        Assertions.assertEquals(
                stopsAfterDisable,
                countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT),
                "выключенная речь не вызывает повторную остановку на каждый символ"
        );
        Assertions.assertTrue(
                soundEffects
                    .events()
                    .stream()
                    .allMatch(event -> event.equals(RecordingSoundEffects.ORACLE_BLIP_EVENT)
                    || event.equals(RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT)),
                "вместо blip не должен воспроизводиться другой звук: " + soundEffects.events()
        );
    }

    @Test
    void reenablingAllowsSubsequentCharactersToGenerateBlipsAgain() {
        RecordingSoundEffects soundEffects = new RecordingSoundEffects();
        OracleBlipSpeaker speaker = new OracleBlipSpeaker(soundEffects);
        speaker.setEnabled(false);
        for (int characterIndex = 0; characterIndex < ENOUGH_CHARACTERS_FOR_BLIPS; characterIndex++) {
            speaker.onTypedCharacter();
        }
        Assertions.assertEquals(0L, countBlips(soundEffects));
        long stopsBeforeReenable = countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT);

        speaker.setEnabled(true);
        for (int characterIndex = 0; characterIndex < ENOUGH_CHARACTERS_FOR_BLIPS; characterIndex++) {
            speaker.onTypedCharacter();
        }

        Assertions.assertTrue(countBlips(soundEffects) > 0L, "после включения blip снова генерируются");
        Assertions.assertEquals(
                stopsBeforeReenable,
                countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_STOP_EVENT),
                "включение не останавливает blip"
        );
        List<String> events = soundEffects.events();
        Assertions.assertFalse(events.contains("oracle-voice"), "oracle-voice не используется: " + events);
    }

    private static long countBlips(RecordingSoundEffects soundEffects) {
        return countEvents(soundEffects, RecordingSoundEffects.ORACLE_BLIP_EVENT);
    }

    private static long countEvents(RecordingSoundEffects soundEffects, String eventName) {
        return soundEffects.events().stream().filter(eventName::equals).count();
    }
}

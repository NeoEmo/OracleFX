package org.fxstudy.oraclefx.logic.service.audio;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OracleBlipRhythmTest {
    @Test
    void blipsEveryTwoOrThreeCharactersInSelectedRhythm() {
        SequenceRandom random = new SequenceRandom(new int[] {0, 1, 0});
        OracleBlipRhythm rhythm = new OracleBlipRhythm(random);

        List<Boolean> blips = new ArrayList<>();
        for (int characterIndex = 0; characterIndex < 7; characterIndex++) {
            blips.add(rhythm.onTypedCharacter());
        }

        Assertions.assertEquals(List.of(false, true, false, false, true, false, true), blips);
    }

    @Test
    void resetStartsNewPhraseWithFreshInterval() {
        SequenceRandom random = new SequenceRandom(new int[] {0, 1});
        OracleBlipRhythm rhythm = new OracleBlipRhythm(random);
        Assertions.assertFalse(rhythm.onTypedCharacter());
        Assertions.assertTrue(rhythm.onTypedCharacter());

        rhythm.reset();

        Assertions.assertEquals(false, rhythm.onTypedCharacter());
        Assertions.assertEquals(false, rhythm.onTypedCharacter());
        Assertions.assertEquals(true, rhythm.onTypedCharacter());
    }

    @Test
    void keepsGapsWithinTwoToThreeCharactersForArbitraryRandomness() {
        OracleBlipRhythm rhythm = new OracleBlipRhythm(new Random(42L));
        int previousBlipIndex = -1;
        int observedGapCount = 0;
        boolean sawTwoCharacterGap = false;
        boolean sawThreeCharacterGap = false;

        for (int characterIndex = 0; characterIndex < 200; characterIndex++) {
            if (!rhythm.onTypedCharacter()) {
                continue;
            }
            if (previousBlipIndex >= 0) {
                int gap = characterIndex - previousBlipIndex;
                Assertions.assertTrue(gap == 2 || gap == 3, "Интервал blip должен быть 2 или 3: " + gap);
                observedGapCount++;
                sawTwoCharacterGap |= gap == 2;
                sawThreeCharacterGap |= gap == 3;
            }
            previousBlipIndex = characterIndex;
        }

        Assertions.assertTrue(observedGapCount > 0);
        Assertions.assertTrue(sawTwoCharacterGap, "Ритм должен использовать интервал в 2 символа");
        Assertions.assertTrue(sawThreeCharacterGap, "Ритм должен использовать интервал в 3 символа");
    }
}

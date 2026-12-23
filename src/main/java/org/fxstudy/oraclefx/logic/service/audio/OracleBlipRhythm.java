package org.fxstudy.oraclefx.logic.service.audio;

import java.util.Objects;
import java.util.Random;

/**
 * Ритм blip-речи Оракула: короткий звук срабатывает не на каждый символ, а
 * блоками каждые 2–3 напечатанных символа.
 */
public final class OracleBlipRhythm {
    public static final int MIN_CHARACTERS_PER_BLIP = 2;
    public static final int MAX_CHARACTERS_PER_BLIP = 3;
    private final Random random;
    private int charactersUntilNextBlip;

    public OracleBlipRhythm(Random random) {
        this.random = Objects.requireNonNull(random, "random");
        charactersUntilNextBlip = nextInterval();
    }

    /**
     * Учитывает очередной напечатанный символ и сообщает, пора ли озвучить blip.
     */
    public boolean onTypedCharacter() {
        charactersUntilNextBlip--;
        if (charactersUntilNextBlip > 0) {
            return false;
        }
        charactersUntilNextBlip = nextInterval();
        return true;
    }

    /**
     * Начинает новую реплику Оракула с новым ритмом.
     */
    public void reset() {
        charactersUntilNextBlip = nextInterval();
    }

    private int nextInterval() {
        return MIN_CHARACTERS_PER_BLIP + random.nextInt(MAX_CHARACTERS_PER_BLIP - MIN_CHARACTERS_PER_BLIP + 1);
    }
}

package org.fxstudy.oraclefx.audio;

import java.util.Random;

final class FixedBooleanRandom extends Random {
    private final boolean[] values;
    private int nextIndex;

    FixedBooleanRandom(boolean... values) {
        this.values = values.clone();
    }

    @Override
    public boolean nextBoolean() {
        boolean value = values[Math.min(nextIndex, values.length - 1)];
        nextIndex++;
        return value;
    }
}

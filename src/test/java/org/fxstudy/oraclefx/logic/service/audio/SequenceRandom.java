package org.fxstudy.oraclefx.logic.service.audio;

import java.util.Random;

final class SequenceRandom extends Random {
    private final int[] intValues;
    private final double[] doubleFractions;
    private int intIndex;
    private int doubleIndex;
    private double lastDoubleOrigin;
    private double lastDoubleBound;

    SequenceRandom(int[] intValues, double... doubleFractions) {
        this.intValues = intValues.clone();
        this.doubleFractions = doubleFractions.clone();
    }

    @Override
    public int nextInt(int bound) {
        int value = intValues[Math.min(intIndex, intValues.length - 1)];
        intIndex++;
        return value;
    }

    @Override
    public double nextDouble(double origin, double bound) {
        lastDoubleOrigin = origin;
        lastDoubleBound = bound;
        double fraction = doubleFractions[Math.min(doubleIndex, doubleFractions.length - 1)];
        doubleIndex++;
        return origin + fraction * (bound - origin);
    }

    double lastDoubleOrigin() {
        return lastDoubleOrigin;
    }

    double lastDoubleBound() {
        return lastDoubleBound;
    }
}

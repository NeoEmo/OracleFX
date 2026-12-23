package org.fxstudy.oraclefx.logic.service.audio;

import java.util.Objects;
import java.util.Random;

/**
 * Небольшая вариация громкости и скорости blip-речи Оракула, чтобы соседние
 * звуки не были одинаковыми.
 */
public record OracleBlipVariation(double volumeFactor, double rate) {
    public static final double MIN_VOLUME_FACTOR = 0.85;
    public static final double MAX_VOLUME_FACTOR = 1.0;
    public static final double MIN_RATE = 0.95;
    public static final double MAX_RATE = 1.05;

    public OracleBlipVariation {
        if (!Double.isFinite(volumeFactor) || volumeFactor <= 0.0) {
            throw new IllegalArgumentException("Громкость blip должна быть положительной: " + volumeFactor);
        }
        if (!Double.isFinite(rate) || rate <= 0.0) {
            throw new IllegalArgumentException("Скорость blip должна быть положительной: " + rate);
        }
    }

    public static OracleBlipVariation random(Random random) {
        Objects.requireNonNull(random, "random");
        double volumeFactor = random.nextDouble(MIN_VOLUME_FACTOR, MAX_VOLUME_FACTOR);
        double rate = random.nextDouble(MIN_RATE, MAX_RATE);
        return new OracleBlipVariation(volumeFactor, rate);
    }
}

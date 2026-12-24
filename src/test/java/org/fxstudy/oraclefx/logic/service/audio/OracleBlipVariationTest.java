package org.fxstudy.oraclefx.logic.service.audio;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OracleBlipVariationTest {
    private static final double EPSILON = 1.0e-9;

    @Test
    void randomVariationStaysWithinVolumeAndRateBounds() {
        SequenceRandom random = new SequenceRandom(new int[0], 0.0, 1.0);
        OracleBlipVariation variation = OracleBlipVariation.random(random);

        Assertions.assertEquals(OracleBlipVariation.MIN_VOLUME_FACTOR, variation.volumeFactor(), EPSILON);
        Assertions.assertEquals(OracleBlipVariation.MAX_RATE, variation.rate(), EPSILON);
        Assertions.assertEquals(OracleBlipVariation.MIN_RATE, random.lastDoubleOrigin(), EPSILON);
        Assertions.assertEquals(OracleBlipVariation.MAX_RATE, random.lastDoubleBound(), EPSILON);
    }

    @Test
    void randomVariationUsesBothVolumeAndRateRanges() {
        SequenceRandom random = new SequenceRandom(new int[0], 1.0, 0.0);
        OracleBlipVariation variation = OracleBlipVariation.random(random);

        Assertions.assertEquals(OracleBlipVariation.MAX_VOLUME_FACTOR, variation.volumeFactor(), EPSILON);
        Assertions.assertEquals(OracleBlipVariation.MIN_RATE, variation.rate(), EPSILON);
        Assertions.assertEquals(OracleBlipVariation.MIN_RATE, random.lastDoubleOrigin(), EPSILON);
        Assertions.assertEquals(OracleBlipVariation.MAX_RATE, random.lastDoubleBound(), EPSILON);
    }

    @Test
    void rejectsNonPositiveVolumeOrRate() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new OracleBlipVariation(0.0, 1.0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new OracleBlipVariation(1.0, 0.0));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new OracleBlipVariation(Double.NaN, 1.0));
    }
}

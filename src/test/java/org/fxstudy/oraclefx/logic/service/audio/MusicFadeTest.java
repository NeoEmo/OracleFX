package org.fxstudy.oraclefx.logic.service.audio;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MusicFadeTest {
    private static final double EPSILON = 1.0e-9;
    private final MusicFade fade = new MusicFade();

    @Test
    void startsSilentAndReachesFullVolumeAtEnd() {
        Assertions.assertEquals(2.0, MusicFade.DEFAULT_FADE_SECONDS, EPSILON);
        Assertions.assertEquals(0.0, fade.factor(0.0), EPSILON);
        Assertions.assertEquals(1.0, fade.factor(1.0), EPSILON);
        Assertions.assertEquals(0.5, fade.factor(0.5), EPSILON);
    }

    @Test
    void clampsProgressAndCrossfadeFactorsStayComplementary() {
        Assertions.assertEquals(0.0, fade.incomingFactor(-0.5), EPSILON);
        Assertions.assertEquals(1.0, fade.incomingFactor(1.5), EPSILON);
        for (double progress : new double[] {0.0, 0.25, 0.5, 0.75, 1.0}) {
            double incoming = fade.incomingFactor(progress);
            double outgoing = fade.outgoingFactor(progress);
            Assertions.assertEquals(1.0, incoming + outgoing, EPSILON);
            Assertions.assertEquals(1.0 - incoming, outgoing, EPSILON);
        }
    }

    @Test
    void computesTrackVolumeWithClamping() {
        Assertions.assertEquals(0.35, fade.trackVolume(0.35, 1.0), EPSILON);
        Assertions.assertEquals(0.175, fade.trackVolume(0.35, 0.5), EPSILON);
        Assertions.assertEquals(0.0, fade.trackVolume(0.0, 1.0), EPSILON);
        Assertions.assertEquals(1.0, fade.trackVolume(1.5, 1.5), EPSILON);
        Assertions.assertEquals(0.0, fade.trackVolume(-1.0, 1.0), EPSILON);
    }
}

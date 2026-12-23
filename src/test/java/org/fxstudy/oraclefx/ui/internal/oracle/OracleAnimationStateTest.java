package org.fxstudy.oraclefx.ui.internal.oracle;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class OracleAnimationStateTest {
    @Test
    void resetReturnsOracleToCalmStateWithoutSpeechOrVision() {
        OracleAnimationState state = new OracleAnimationState();
        state.speak(10.0);
        state.vision(10.0);

        OraclePose activePose = state.poseAt(10.1);
        Assertions.assertTrue(activePose.isTalking(), "Оракул говорит до сброса");
        Assertions.assertTrue(activePose.mouthOpenAmount() > 0.0, "рот открыт при речи");
        Assertions.assertTrue(activePose.visionEnvelope() > 0.0, "видение активно до сброса");

        state.reset(10.2);

        OraclePose calmPose = state.poseAt(10.2);
        Assertions.assertFalse(calmPose.isTalking(), "после сброса Оракул молчит");
        Assertions.assertEquals(0.0, calmPose.mouthOpenAmount(), "рот закрыт после сброса");
        Assertions.assertEquals(0.0, calmPose.visionEnvelope(), "видение погашено после сброса");
        Assertions.assertEquals(0.0, calmPose.blinkAmount(), "сброс не запускает моргание");
    }
}

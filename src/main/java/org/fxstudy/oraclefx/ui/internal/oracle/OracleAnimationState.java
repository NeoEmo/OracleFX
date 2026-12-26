package org.fxstudy.oraclefx.ui.internal.oracle;

import java.util.Random;

/**
 * Состояние анимации Оракула: речь, видение, моргание и дыхание.
 */
public final class OracleAnimationState {
    private static final double TALK_DURATION_SECONDS = 0.55;
    private static final double VISION_BURST_DURATION_SECONDS = 0.3;
    private static final double VISION_EFFECT_DURATION_SECONDS = 1.9;
    private static final double BLINK_DURATION_SECONDS = 0.16;
    private static final double INITIAL_BLINK_DELAY_SECONDS = 1.8;
    private static final double BLINK_MIN_DELAY_SECONDS = 2.4;
    private static final double BLINK_DELAY_RANGE_SECONDS = 2.6;
    private final Random random = new Random(1337);
    private double talkingUntilSeconds = -1.0;
    private double visionStartedAtSeconds = -1.0;
    private double nextBlinkAtSeconds = INITIAL_BLINK_DELAY_SECONDS;
    private double blinkStartedAtSeconds = -1.0;

    public void speak(double elapsedSeconds) {
        talkingUntilSeconds = Math.max(talkingUntilSeconds, elapsedSeconds + TALK_DURATION_SECONDS);
    }

    public void vision(double elapsedSeconds) {
        if (visionStartedAtSeconds >= 0 && elapsedSeconds - visionStartedAtSeconds < VISION_BURST_DURATION_SECONDS) {
            return;
        }
        visionStartedAtSeconds = elapsedSeconds;
    }

    /**
     * Возвращает Оракула в спокойное состояние: останавливает речь, видение и моргание.
     */
    public void reset(double elapsedSeconds) {
        talkingUntilSeconds = -1.0;
        visionStartedAtSeconds = -1.0;
        blinkStartedAtSeconds = -1.0;
        nextBlinkAtSeconds = elapsedSeconds + INITIAL_BLINK_DELAY_SECONDS;
    }

    /**
     * Статичная спокойная поза Оракула для режима без анимации: без дыхания,
     * речи, видения, моргания и смещений.
     */
    public static OraclePose staticPose() {
        return new OraclePose(0.0, 0.0, false, VISION_EFFECT_DURATION_SECONDS, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    }

    public OraclePose poseAt(double elapsedSeconds) {
        double blinkAmount = blinkAmountAt(elapsedSeconds);
        double visionElapsed = visionElapsedAt(elapsedSeconds);
        double visionEnvelope = visionEnvelopeFor(visionElapsed);
        boolean isTalking = elapsedSeconds < talkingUntilSeconds;
        double mouthOpenAmount = mouthOpenAmountAt(elapsedSeconds, isTalking, visionEnvelope);
        double breath = Math.sin(elapsedSeconds * 1.45);
        double bodyOffsetX = Math.sin(elapsedSeconds * 0.62) * 3.0;
        double bodyOffsetY = breath * 2.2 - visionEnvelope * 2.0;
        double headOffsetX = bodyOffsetX * 0.55 + Math.sin(elapsedSeconds * 0.87 + 0.6) * 3.2;
        double headOffsetY = bodyOffsetY + Math.sin(elapsedSeconds * 1.26 + 0.3) * 2.0;
        double headTiltDegrees =
                Math.sin(elapsedSeconds * 0.74 + 0.4) * 1.9 + visionEnvelope * Math.sin(elapsedSeconds * 3.0) * 4.0;
        return new OraclePose(
                blinkAmount,
                mouthOpenAmount,
                isTalking,
                visionElapsed,
                visionEnvelope,
                bodyOffsetX,
                bodyOffsetY,
                headOffsetX,
                headOffsetY,
                headTiltDegrees
        );
    }

    private double blinkAmountAt(double elapsedSeconds) {
        double blinkAmount = 0.0;
        if (blinkStartedAtSeconds >= 0) {
            double blinkProgress = (elapsedSeconds - blinkStartedAtSeconds) / BLINK_DURATION_SECONDS;
            if (blinkProgress >= 1.0) {
                blinkStartedAtSeconds = -1;
            } else {
                blinkAmount = Math.sin(Math.PI * blinkProgress);
            }
        } else if (elapsedSeconds >= nextBlinkAtSeconds) {
            blinkStartedAtSeconds = elapsedSeconds;
            nextBlinkAtSeconds = elapsedSeconds
                    + BLINK_MIN_DELAY_SECONDS
                    + random.nextDouble() * BLINK_DELAY_RANGE_SECONDS;
        }
        return blinkAmount;
    }

    private double mouthOpenAmountAt(double elapsedSeconds, boolean isTalking, double visionEnvelope) {
        double mouthOpenAmount = 0.0;
        if (isTalking) {
            double mouthPhase = 0.5 + 0.5 * Math.sin(elapsedSeconds * 18.5);
            mouthOpenAmount = 0.12 + 0.78 * mouthPhase * (0.65 + 0.35 * Math.sin(elapsedSeconds * 7.1 + 0.7));
            double speechFade = Math.min(1.0, Math.max(0.0, (talkingUntilSeconds - elapsedSeconds) / 0.2));
            mouthOpenAmount *= speechFade;
        }
        return Math.max(mouthOpenAmount, visionEnvelope * 0.22);
    }

    private double visionElapsedAt(double elapsedSeconds) {
        return visionStartedAtSeconds >= 0 ? elapsedSeconds - visionStartedAtSeconds : VISION_EFFECT_DURATION_SECONDS;
    }

    private double visionEnvelopeFor(double visionElapsedSeconds) {
        return visionElapsedSeconds < VISION_EFFECT_DURATION_SECONDS
                ? Math.min(1.0, visionElapsedSeconds / 0.14) * Math.exp(-visionElapsedSeconds * 1.9)
                : 0.0;
    }
}

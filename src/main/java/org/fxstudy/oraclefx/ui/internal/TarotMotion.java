package org.fxstudy.oraclefx.ui.internal;

/**
 * Тайминги анимаций и отклика карточной сцены.
 */
public record TarotMotion(
        double dealDurationSeconds,
        double dealStaggerSeconds,
        double dealFinishPaddingSeconds,
        double revealDurationSeconds,
        double hoverRiseSeconds,
        double hoverFallSeconds,
        double pressRiseSeconds,
        double pressFallSeconds,
        double feedbackMaxFrameSeconds,
        double shuffleDurationSeconds,
        long auraIntervalNanos
) {
    public static final double DEFAULT_SHUFFLE_DURATION_SECONDS = 1.05;
    private static final double DEFAULT_DEAL_DURATION_SECONDS = 0.62;
    private static final double DEFAULT_DEAL_STAGGER_SECONDS = 0.11;
    private static final double DEFAULT_DEAL_FINISH_PADDING_SECONDS = 0.12;
    private static final double DEFAULT_REVEAL_DURATION_SECONDS = 0.55;
    private static final double DEFAULT_HOVER_RISE_SECONDS = 0.16;
    private static final double DEFAULT_HOVER_FALL_SECONDS = 0.24;
    private static final double DEFAULT_PRESS_RISE_SECONDS = 0.055;
    private static final double DEFAULT_PRESS_FALL_SECONDS = 0.18;
    private static final double DEFAULT_FEEDBACK_MAX_FRAME_SECONDS = 0.1;
    // ~12 к/с
    private static final long DEFAULT_AURA_INTERVAL_NANOS = 80_000_000L;

    public static TarotMotion defaults() {
        return new TarotMotion(
                DEFAULT_DEAL_DURATION_SECONDS,
                DEFAULT_DEAL_STAGGER_SECONDS,
                DEFAULT_DEAL_FINISH_PADDING_SECONDS,
                DEFAULT_REVEAL_DURATION_SECONDS,
                DEFAULT_HOVER_RISE_SECONDS,
                DEFAULT_HOVER_FALL_SECONDS,
                DEFAULT_PRESS_RISE_SECONDS,
                DEFAULT_PRESS_FALL_SECONDS,
                DEFAULT_FEEDBACK_MAX_FRAME_SECONDS,
                DEFAULT_SHUFFLE_DURATION_SECONDS,
                DEFAULT_AURA_INTERVAL_NANOS
        );
    }

    public double dealTotalSeconds(int cardCount) {
        return dealStaggerSeconds * (cardCount - 1) + dealDurationSeconds + dealFinishPaddingSeconds;
    }
}

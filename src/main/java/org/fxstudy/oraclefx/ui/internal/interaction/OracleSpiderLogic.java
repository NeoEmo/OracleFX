package org.fxstudy.oraclefx.ui.internal.interaction;

import java.util.Objects;
import java.util.function.LongSupplier;
import java.util.random.RandomGenerator;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;

/**
 * Чистая логика ambient-паука детального Оракула: случайный интервал появления
 * 30–90 секунд, не более одного паука одновременно, запрет в FAST-варианте,
 * при выключенных фоновых событиях и в заблокированной сцене (активное гадание,
 * печать, меню, модальные окна), убегание по клику в область паука. Время и
 * случайность внедряются, поэтому тесты управляют интервалами без ожидания.
 */
public final class OracleSpiderLogic {
    public static final long MIN_APPEARANCE_INTERVAL_MILLIS = 30_000L;
    public static final long MAX_APPEARANCE_INTERVAL_MILLIS = 90_000L;
    public static final long RUN_AWAY_DURATION_MILLIS = 900L;
    public static final double HIT_RADIUS_LOGICAL = 36.0;
    private static final long FADE_IN_DURATION_MILLIS = 240L;
    private static final double RUN_AWAY_FADE_FRACTION = 0.35;
    private static final double LOGICAL_WIDTH = 760.0;
    private static final double LEFT_MIN_X = 80.0;
    private static final double LEFT_MAX_X = 145.0;
    private static final double RIGHT_MIN_X = 612.0;
    private static final double RIGHT_MAX_X = 706.0;
    private static final double MIN_Y = 230.0;
    private static final double MAX_Y = 580.0;
    private static final double SIDE_CENTER_X = LOGICAL_WIDTH / 2.0;
    private static final double RUN_AWAY_X_MARGIN = 80.0;
    private static final double RUN_AWAY_MIN_TARGET_Y = -60.0;
    private static final double RUN_AWAY_UPWARD_OFFSET_Y = 110.0;
    private final LongSupplier clockMillis;
    private final RandomGenerator random;
    private long nextAppearanceMillis;
    private long appearanceIntervalMillis;
    private boolean visible;
    private boolean runningAway;
    private long appearedAtMillis;
    private long runAwayStartMillis;
    private double positionX;
    private double positionY;
    private double runAwayTargetX;
    private double runAwayTargetY;

    public OracleSpiderLogic(LongSupplier clockMillis, RandomGenerator random) {
        this.clockMillis = Objects.requireNonNull(clockMillis, "clockMillis");
        this.random = Objects.requireNonNull(random, "random");
        scheduleNext(clockMillis.getAsLong());
    }

    /**
     * Обновляет состояние паука по текущему времени. Паук появляется только в
     * DETAILED-варианте при включённых фоновых событиях и незаблокированной
     * сцене; при нарушении условий видимый паук сразу скрывается, а следующий
     * интервал отсчитывается заново.
     */
    public void update(OracleVariant variant, boolean backgroundEventsEnabled, boolean blocked) {
        Objects.requireNonNull(variant, "variant");
        long nowMillis = clockMillis.getAsLong();
        boolean eligible = variant == OracleVariant.DETAILED && backgroundEventsEnabled;
        if (!eligible || (blocked && !runningAway)) {
            if (visible) {
                hideAndScheduleNext(nowMillis);
            } else if (nowMillis >= nextAppearanceMillis) {
                scheduleNext(nowMillis);
            }
            return;
        }
        if (runningAway) {
            if (nowMillis - runAwayStartMillis >= RUN_AWAY_DURATION_MILLIS) {
                visible = false;
                runningAway = false;
                scheduleNext(nowMillis);
            }
            return;
        }
        if (visible) {
            return;
        }
        if (nowMillis >= nextAppearanceMillis) {
            appear(nowMillis);
        }
    }

    /**
     * Начинает убегание, только если паук видим и клик попал в его область.
     * Клик вне области не перехватывается и не меняет состояние.
     */
    public boolean tryRunAway(double logicalX, double logicalY) {
        if (!visible || runningAway || !Double.isFinite(logicalX) || !Double.isFinite(logicalY)) {
            return false;
        }
        long nowMillis = clockMillis.getAsLong();
        double deltaX = logicalX - xAt(nowMillis);
        double deltaY = logicalY - yAt(nowMillis);
        if (deltaX * deltaX + deltaY * deltaY > HIT_RADIUS_LOGICAL * HIT_RADIUS_LOGICAL) {
            return false;
        }
        runningAway = true;
        runAwayStartMillis = nowMillis;
        runAwayTargetX = positionX < SIDE_CENTER_X ? -RUN_AWAY_X_MARGIN : LOGICAL_WIDTH + RUN_AWAY_X_MARGIN;
        runAwayTargetY = Math.max(RUN_AWAY_MIN_TARGET_Y, positionY - RUN_AWAY_UPWARD_OFFSET_Y);
        return true;
    }

    /**
     * Немедленно скрывает паука и переносит следующий интервал на текущее время.
     */
    public void cancel() {
        long nowMillis = clockMillis.getAsLong();
        visible = false;
        runningAway = false;
        scheduleNext(nowMillis);
    }

    public boolean isVisible() {
        return visible;
    }

    public boolean isRunningAway() {
        return runningAway;
    }

    public double positionX() {
        return xAt(clockMillis.getAsLong());
    }

    public double positionY() {
        return yAt(clockMillis.getAsLong());
    }

    public double opacity() {
        if (!visible) {
            return 0.0;
        }
        long nowMillis = clockMillis.getAsLong();
        if (runningAway) {
            double remaining = 1.0 - runAwayProgressAt(nowMillis);
            return Math.clamp(remaining / RUN_AWAY_FADE_FRACTION, 0.0, 1.0);
        }
        long elapsed = Math.max(0L, nowMillis - appearedAtMillis);
        return Math.clamp(elapsed / (double) FADE_IN_DURATION_MILLIS, 0.0, 1.0);
    }

    public double runAwayProgress() {
        return runAwayProgressAt(clockMillis.getAsLong());
    }

    public long nextAppearanceMillis() {
        return nextAppearanceMillis;
    }

    public long appearanceIntervalMillis() {
        return appearanceIntervalMillis;
    }

    private void appear(long nowMillis) {
        double side = random.nextDouble();
        double xFraction = random.nextDouble();
        double yFraction = random.nextDouble();
        positionX = side < 0.5
                ? LEFT_MIN_X + Math.clamp(xFraction, 0.0, 1.0) * (LEFT_MAX_X - LEFT_MIN_X)
                : RIGHT_MIN_X + Math.clamp(xFraction, 0.0, 1.0) * (RIGHT_MAX_X - RIGHT_MIN_X);
        positionY = MIN_Y + Math.clamp(yFraction, 0.0, 1.0) * (MAX_Y - MIN_Y);
        visible = true;
        runningAway = false;
        appearedAtMillis = nowMillis;
    }

    private void hideAndScheduleNext(long nowMillis) {
        visible = false;
        runningAway = false;
        scheduleNext(nowMillis);
    }

    private void scheduleNext(long nowMillis) {
        double fraction = Math.clamp(random.nextDouble(), 0.0, 1.0);
        appearanceIntervalMillis = MIN_APPEARANCE_INTERVAL_MILLIS
                + Math.round(fraction * (MAX_APPEARANCE_INTERVAL_MILLIS - MIN_APPEARANCE_INTERVAL_MILLIS));
        nextAppearanceMillis = nowMillis + appearanceIntervalMillis;
    }

    private double xAt(long nowMillis) {
        if (!runningAway) {
            return positionX;
        }
        double easedProgress = easeIn(runAwayProgressAt(nowMillis));
        return positionX + (runAwayTargetX - positionX) * easedProgress;
    }

    private double yAt(long nowMillis) {
        if (!runningAway) {
            return positionY;
        }
        double easedProgress = easeIn(runAwayProgressAt(nowMillis));
        return positionY + (runAwayTargetY - positionY) * easedProgress;
    }

    private double runAwayProgressAt(long nowMillis) {
        if (!runningAway) {
            return 0.0;
        }
        double progress = (nowMillis - runAwayStartMillis) / (double) RUN_AWAY_DURATION_MILLIS;
        return Math.clamp(progress, 0.0, 1.0);
    }

    private static double easeIn(double progress) {
        return progress * progress;
    }
}

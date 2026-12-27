package org.fxstudy.oraclefx.ui.internal.interaction;

import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * Чистое состояние кометы на заднем плане: траектория в нормализованных
 * координатах сцены, прогресс, непрозрачность и завершение по времени.
 */
public final class OracleCometAnimation {
    public static final double DEFAULT_DURATION_SECONDS = 1.2;
    private static final double FADE_IN_FRACTION = 0.12;
    private static final double FADE_OUT_FRACTION = 0.30;
    private static final double START_X_MIN_FRACTION = 0.05;
    private static final double START_X_RANGE_FRACTION = 0.30;
    private static final double START_Y_MIN_FRACTION = 0.08;
    private static final double START_Y_RANGE_FRACTION = 0.22;
    private static final double END_X_MAX_FRACTION = 0.96;
    private static final double MIN_X_TRAVEL_FRACTION = 0.45;
    private static final double X_TRAVEL_RANGE_FRACTION = 0.25;
    private static final double END_Y_MAX_FRACTION = 0.80;
    private static final double MIN_Y_TRAVEL_FRACTION = 0.12;
    private static final double Y_TRAVEL_RANGE_FRACTION = 0.18;
    private final double durationSeconds;
    private boolean active;
    private double startSeconds;
    private double startX;
    private double startY;
    private double endX;
    private double endY;

    public OracleCometAnimation() {
        this(DEFAULT_DURATION_SECONDS);
    }

    public OracleCometAnimation(double durationSeconds) {
        if (!Double.isFinite(durationSeconds) || durationSeconds <= 0.0) {
            throw new IllegalArgumentException("Длительность кометы должна быть положительной: " + durationSeconds);
        }
        this.durationSeconds = durationSeconds;
    }

    public void launch(double nowSeconds, RandomGenerator random) {
        Objects.requireNonNull(random, "random");
        double randomStartX = START_X_MIN_FRACTION + random.nextDouble() * START_X_RANGE_FRACTION;
        double randomStartY = START_Y_MIN_FRACTION + random.nextDouble() * START_Y_RANGE_FRACTION;
        double randomEndX = Math.min(
                END_X_MAX_FRACTION,
                randomStartX + MIN_X_TRAVEL_FRACTION + random.nextDouble() * X_TRAVEL_RANGE_FRACTION
        );
        double randomEndY = Math.min(
                END_Y_MAX_FRACTION,
                randomStartY + MIN_Y_TRAVEL_FRACTION + random.nextDouble() * Y_TRAVEL_RANGE_FRACTION
        );
        launch(nowSeconds, randomStartX, randomStartY, randomEndX, randomEndY);
    }

    /**
     * Запускает комету по заданной нормализованной траектории.
     */
    public void launch(double nowSeconds, double startX, double startY, double endX, double endY) {
        if (!Double.isFinite(nowSeconds)
                || !isUnitCoordinate(startX)
                || !isUnitCoordinate(startY)
                || !isUnitCoordinate(endX)
                || !isUnitCoordinate(endY)
                || endX <= startX) {
            throw new IllegalArgumentException(
                    "Недопустимая траектория кометы: (" + startX + ", " + startY + ") -> (" + endX + ", " + endY + ")"
            );
        }
        this.startSeconds = nowSeconds;
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
        active = true;
    }

    public boolean update(double nowSeconds) {
        if (active && nowSeconds - startSeconds >= durationSeconds) {
            active = false;
        }
        return active;
    }

    public void cancel() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }

    public double durationSeconds() {
        return durationSeconds;
    }

    public double startX() {
        return startX;
    }

    public double startY() {
        return startY;
    }

    public double endX() {
        return endX;
    }

    public double endY() {
        return endY;
    }

    public double progress(double nowSeconds) {
        double rawProgress = (nowSeconds - startSeconds) / durationSeconds;
        return Math.clamp(rawProgress, 0.0, 1.0);
    }

    public double positionX(double nowSeconds, double width) {
        double progress = progress(nowSeconds);
        return (startX + (endX - startX) * progress) * width;
    }

    public double positionY(double nowSeconds, double height) {
        double progress = progress(nowSeconds);
        return (startY + (endY - startY) * progress) * height;
    }

    public double opacity(double nowSeconds) {
        if (!active) {
            return 0.0;
        }
        double elapsedSeconds = nowSeconds - startSeconds;
        if (elapsedSeconds < 0.0 || elapsedSeconds > durationSeconds) {
            return 0.0;
        }
        double fadeIn = elapsedSeconds / (durationSeconds * FADE_IN_FRACTION);
        double remaining = durationSeconds - elapsedSeconds;
        double fadeOut = remaining / (durationSeconds * FADE_OUT_FRACTION);
        return Math.clamp(Math.min(fadeIn, fadeOut), 0.0, 1.0);
    }

    private static boolean isUnitCoordinate(double value) {
        return Double.isFinite(value) && value >= 0.0 && value <= 1.0;
    }
}

package org.fxstudy.oraclefx.launcher;

/**
 * Чистая модель правила показа загрузочного экрана: splash показывается,
 * только если подготовка запуска длится дольше 300 мс, и не показывается
 * вовсе, если запуск завершился раньше порога.
 */
public final class StartupSplashPolicy {
    public static final long DEFAULT_THRESHOLD_NANOS = 300_000_000L;
    private final long startedAtNanos;
    private final long thresholdNanos;
    private boolean finished;
    private boolean shown;

    public StartupSplashPolicy(long startedAtNanos) {
        this(startedAtNanos, DEFAULT_THRESHOLD_NANOS);
    }

    StartupSplashPolicy(long startedAtNanos, long thresholdNanos) {
        if (thresholdNanos < 0L) {
            throw new IllegalArgumentException("Порог показа splash не может быть отрицательным: " + thresholdNanos);
        }
        this.startedAtNanos = startedAtNanos;
        this.thresholdNanos = thresholdNanos;
    }

    /**
     * Решение о показе splash в момент {@code nowNanos}. Возвращает true
     * только один раз и только когда подготовка ещё не завершена и прошло
     * строго больше порога.
     */
    public boolean shouldShowNow(long nowNanos) {
        if (finished || shown) {
            return false;
        }
        long elapsedNanos = nowNanos - startedAtNanos;
        if (elapsedNanos <= thresholdNanos) {
            return false;
        }
        shown = true;
        return true;
    }

    /**
     * Сколько наносекунд осталось до момента, когда splash уже должен быть
     * показан, если подготовка ещё идёт. Ноль означает, что порог пройден или
     * решение уже принято.
     */
    public long remainingDelayNanos(long nowNanos) {
        if (finished || shown) {
            return 0L;
        }
        long elapsedNanos = nowNanos - startedAtNanos;
        return Math.max(0L, thresholdNanos + 1L - elapsedNanos);
    }

    /**
     * Подготовка завершена: после этого splash уже не показывается.
     */
    public void markFinished(long nowNanos) {
        finished = true;
    }

    public boolean isShown() {
        return shown;
    }

    public boolean isFinished() {
        return finished;
    }

    public long thresholdNanos() {
        return thresholdNanos;
    }
}

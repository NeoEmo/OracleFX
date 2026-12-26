package org.fxstudy.oraclefx.ui.internal.speech;

import java.util.Objects;

/**
 * Чистая логика видимости речевого облака Оракула: показ по новой реплике,
 * таймер скрытия после окончания печати и немедленное скрытие при сбросе.
 * Время и планировщик внедряются, поэтому поведение тестируется без JavaFX.
 */
public final class SpeechBubbleVisibility {
    public static final long DEFAULT_HIDE_DELAY_MILLIS = 4_000L;
    private final TimerScheduler scheduler;
    private final Listener listener;
    private long hideDelayMillis;
    private TimerHandle pendingHide;
    private long hideGeneration;
    private boolean visible;
    private boolean animationsEnabled = true;

    public SpeechBubbleVisibility(TimerScheduler scheduler, Listener listener) {
        this(scheduler, DEFAULT_HIDE_DELAY_MILLIS, listener);
    }

    public SpeechBubbleVisibility(TimerScheduler scheduler, long hideDelayMillis, Listener listener) {
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.listener = Objects.requireNonNull(listener, "listener");
        validateHideDelay(hideDelayMillis);
        this.hideDelayMillis = hideDelayMillis;
    }

    /**
     * Новая реплика сразу показывает облако и отменяет отложенное скрытие.
     * Пустая или пробельная реплика облако не показывает.
     */
    public void speechStarted(String text) {
        cancelPendingHide();
        if (text == null || text.isBlank()) {
            applyVisibility(false, false);
            return;
        }
        applyVisibility(true, animationsEnabled);
    }

    /**
     * Печать завершена (обычным ходом или пропуском): запускает таймер скрытия.
     */
    public void speechCompleted() {
        if (!visible) {
            return;
        }
        cancelPendingHide();
        long runGeneration = ++hideGeneration;
        pendingHide = scheduler.schedule(hideDelayMillis, () -> onHideTimer(runGeneration));
    }

    /**
     * Немедленно скрывает облако без анимации и отменяет таймер.
     */
    public void hideImmediately() {
        cancelPendingHide();
        applyVisibility(false, false);
    }

    public void setHideDelayMillis(long updatedHideDelayMillis) {
        validateHideDelay(updatedHideDelayMillis);
        this.hideDelayMillis = updatedHideDelayMillis;
    }

    public long hideDelayMillis() {
        return hideDelayMillis;
    }

    public boolean isVisible() {
        return visible;
    }

    public boolean hasPendingHide() {
        return pendingHide != null;
    }

    public void setAnimationsEnabled(boolean enabled) {
        this.animationsEnabled = enabled;
    }

    public boolean isAnimationsEnabled() {
        return animationsEnabled;
    }

    private void onHideTimer(long runGeneration) {
        if (runGeneration != hideGeneration) {
            return;
        }
        pendingHide = null;
        if (!visible) {
            return;
        }
        visible = false;
        listener.onVisibilityChanged(false, animationsEnabled);
    }

    private void applyVisibility(boolean nextVisible, boolean animated) {
        if (visible == nextVisible) {
            return;
        }
        visible = nextVisible;
        listener.onVisibilityChanged(nextVisible, animated);
    }

    private void cancelPendingHide() {
        hideGeneration++;
        if (pendingHide != null) {
            pendingHide.cancel();
            pendingHide = null;
        }
    }

    private static void validateHideDelay(long delayMillis) {
        if (delayMillis <= 0L) {
            throw new IllegalArgumentException("Задержка скрытия должна быть положительной: " + delayMillis);
        }
    }

    @FunctionalInterface
    public interface TimerScheduler {
        TimerHandle schedule(long delayMillis, Runnable action);
    }

    @FunctionalInterface
    public interface TimerHandle {
        void cancel();
    }

    @FunctionalInterface
    public interface Listener {
        void onVisibilityChanged(boolean visible, boolean animated);
    }
}

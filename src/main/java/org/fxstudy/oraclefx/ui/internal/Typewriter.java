package org.fxstudy.oraclefx.ui.internal;

import java.util.Objects;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.TextArea;
import javafx.util.Duration;

/**
 * Независимая печать текста в одной {@link TextArea} или другой текстовой цели
 * ({@link TextTarget}): поддерживает замену текста, дописывание в конец, смену
 * интервала на лету, отмену и мгновенное завершение с единственным вызовом
 * завершения.
 */
public final class Typewriter {
    private static final long DEFAULT_FRAME_MILLIS = 50L;
    private static final FrameScheduler JAVAFX_TIMELINE_SCHEDULER = Typewriter::startJavaFxTimeline;
    private final TextTarget target;
    private final Runnable onTypingTick;
    private final FrameScheduler frameScheduler;
    private long frameMillis;
    private FrameHandle frameHandle;
    private String fullTarget = "";
    private int characterIndex;
    private Runnable completion;
    private boolean isTyping;
    private long generation;

    public Typewriter(TextArea target, Runnable onTypingTick) {
        this(target, onTypingTick, DEFAULT_FRAME_MILLIS);
    }

    public Typewriter(TextArea target, Runnable onTypingTick, long frameMillis) {
        this(
                new TextAreaTarget(Objects.requireNonNull(target, "target")),
                onTypingTick,
                frameMillis,
                JAVAFX_TIMELINE_SCHEDULER
        );
    }

    public Typewriter(TextTarget target, Runnable onTypingTick) {
        this(target, onTypingTick, DEFAULT_FRAME_MILLIS);
    }

    public Typewriter(TextTarget target, Runnable onTypingTick, long frameMillis) {
        this(target, onTypingTick, frameMillis, JAVAFX_TIMELINE_SCHEDULER);
    }

    Typewriter(TextTarget target, Runnable onTypingTick, long frameMillis, FrameScheduler frameScheduler) {
        this.target = Objects.requireNonNull(target, "target");
        this.onTypingTick = onTypingTick;
        this.frameScheduler = Objects.requireNonNull(frameScheduler, "frameScheduler");
        validateFrameMillis(frameMillis);
        this.frameMillis = frameMillis;
    }

    /**
     * Полностью заменяет текст области и печатает его с начала.
     */
    public void type(String text, Runnable onComplete) {
        Objects.requireNonNull(text, "text");
        resetCurrentRun();
        fullTarget = text;
        characterIndex = 0;
        target.clear();
        if (fullTarget.isEmpty()) {
            isTyping = false;
            runCompletion(onComplete);
            return;
        }
        completion = onComplete;
        beginTyping();
    }

    /**
     * Дописывает текст в конец уже видимого содержимого области.
     */
    public void append(String addition, Runnable onComplete) {
        Objects.requireNonNull(addition, "addition");
        String existingText = target.getText() == null ? "" : target.getText();
        resetCurrentRun();
        fullTarget = existingText + addition;
        characterIndex = existingText.length();
        if (characterIndex >= fullTarget.length()) {
            isTyping = false;
            runCompletion(onComplete);
            return;
        }
        completion = onComplete;
        beginTyping();
    }

    /**
     * Мгновенно показывает весь текст текущей печати и один раз вызывает её завершение.
     */
    public void skip() {
        if (!isTyping) {
            return;
        }
        stopFrameHandle();
        isTyping = false;
        generation++;
        target.setText(fullTarget);
        target.scrollToBottom();
        Runnable completionToRun = completion;
        completion = null;
        if (completionToRun != null) {
            completionToRun.run();
        }
    }

    /**
     * Останавливает печать без вызова завершения; уже напечатанный текст остаётся.
     */
    public void cancel() {
        resetCurrentRun();
    }

    /**
     * Отменяет печать и очищает область.
     */
    public void clear() {
        resetCurrentRun();
        fullTarget = "";
        characterIndex = 0;
        target.clear();
    }

    public boolean isTyping() {
        return isTyping;
    }

    public long frameMillis() {
        return frameMillis;
    }

    /**
     * Меняет интервал печати. Идущая печать продолжается с новым интервалом,
     * не сбрасывая напечатанный текст и не теряя завершение.
     */
    public void setFrameMillis(long updatedFrameMillis) {
        validateFrameMillis(updatedFrameMillis);
        if (frameMillis == updatedFrameMillis) {
            return;
        }
        frameMillis = updatedFrameMillis;
        if (!isTyping) {
            return;
        }
        stopFrameHandle();
        long runGeneration = ++generation;
        frameHandle = frameScheduler.schedule(frameMillis, () -> onFrame(runGeneration));
    }

    private void beginTyping() {
        isTyping = true;
        long runGeneration = ++generation;
        frameHandle = frameScheduler.schedule(frameMillis, () -> onFrame(runGeneration));
    }

    private void onFrame(long runGeneration) {
        if (!isTyping || runGeneration != generation) {
            return;
        }
        if (characterIndex < fullTarget.length()) {
            characterIndex++;
            target.setText(fullTarget.substring(0, characterIndex));
            target.scrollToBottom();
            if (onTypingTick != null) {
                onTypingTick.run();
            }
            if (characterIndex >= fullTarget.length()) {
                finishRun(runGeneration);
            }
            return;
        }
        finishRun(runGeneration);
    }

    private void finishRun(long runGeneration) {
        if (!isTyping || runGeneration != generation) {
            return;
        }
        stopFrameHandle();
        isTyping = false;
        generation++;
        Runnable completionToRun = completion;
        completion = null;
        if (completionToRun != null) {
            completionToRun.run();
        }
    }

    private void resetCurrentRun() {
        stopFrameHandle();
        isTyping = false;
        generation++;
        completion = null;
    }

    private void stopFrameHandle() {
        if (frameHandle != null) {
            frameHandle.cancel();
            frameHandle = null;
        }
    }

    private static void validateFrameMillis(long frameMillis) {
        if (frameMillis <= 0L) {
            throw new IllegalArgumentException("Интервал печати должен быть положительным: " + frameMillis);
        }
    }

    private static FrameHandle startJavaFxTimeline(long intervalMillis, Runnable frameAction) {
        Timeline timeline =
                new Timeline(new KeyFrame(Duration.millis((double) intervalMillis), event -> frameAction.run()));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
        return timeline::stop;
    }

    private static void runCompletion(Runnable onComplete) {
        if (onComplete != null) {
            onComplete.run();
        }
    }

    public interface TextTarget {
        String getText();

        void setText(String text);

        void clear();

        void scrollToBottom();
    }

    interface FrameScheduler {
        FrameHandle schedule(long intervalMillis, Runnable frameAction);
    }

    interface FrameHandle {
        void cancel();
    }

    private static final class TextAreaTarget implements TextTarget {
        private final TextArea area;

        private TextAreaTarget(TextArea area) {
            this.area = area;
        }

        @Override
        public String getText() {
            return area.getText();
        }

        @Override
        public void setText(String text) {
            area.setText(text);
        }

        @Override
        public void clear() {
            area.clear();
        }

        @Override
        public void scrollToBottom() {
            area.setScrollTop(Double.MAX_VALUE);
        }
    }
}

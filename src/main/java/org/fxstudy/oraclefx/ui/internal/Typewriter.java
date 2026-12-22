package org.fxstudy.oraclefx.ui.internal;

import java.util.Objects;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.TextArea;
import javafx.util.Duration;

/**
 * Независимая печать текста в одной {@link TextArea}: поддерживает замену текста,
 * дописывание в конец, отмену и мгновенное завершение с единственным вызовом завершения.
 */
public final class Typewriter {
    private static final long DEFAULT_FRAME_MILLIS = 50L;
    private final TextArea target;
    private final Runnable onTypingTick;
    private final long frameMillis;
    private Timeline timeline;
    private String fullTarget = "";
    private int characterIndex;
    private Runnable completion;
    private boolean isTyping;
    private long generation;

    public Typewriter(TextArea target, Runnable onTypingTick) {
        this(target, onTypingTick, DEFAULT_FRAME_MILLIS);
    }

    public Typewriter(TextArea target, Runnable onTypingTick, long frameMillis) {
        this.target = Objects.requireNonNull(target, "target");
        this.onTypingTick = onTypingTick;
        if (frameMillis <= 0L) {
            throw new IllegalArgumentException("Интервал печати должен быть положительным: " + frameMillis);
        }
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
        stopTimeline();
        isTyping = false;
        generation++;
        target.setText(fullTarget);
        target.setScrollTop(Double.MAX_VALUE);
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

    public String fullText() {
        return fullTarget;
    }

    private void beginTyping() {
        isTyping = true;
        long runGeneration = ++generation;
        Timeline typingTimeline =
                new Timeline(new KeyFrame(Duration.millis(frameMillis), event -> onFrame(runGeneration)));
        typingTimeline.setCycleCount(Timeline.INDEFINITE);
        timeline = typingTimeline;
        typingTimeline.play();
    }

    private void onFrame(long runGeneration) {
        if (!isTyping || runGeneration != generation) {
            return;
        }
        if (characterIndex < fullTarget.length()) {
            characterIndex++;
            target.setText(fullTarget.substring(0, characterIndex));
            target.setScrollTop(Double.MAX_VALUE);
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
        stopTimeline();
        isTyping = false;
        generation++;
        Runnable completionToRun = completion;
        completion = null;
        if (completionToRun != null) {
            completionToRun.run();
        }
    }

    private void resetCurrentRun() {
        stopTimeline();
        isTyping = false;
        generation++;
        completion = null;
    }

    private void stopTimeline() {
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
    }

    private static void runCompletion(Runnable onComplete) {
        if (onComplete != null) {
            onComplete.run();
        }
    }
}

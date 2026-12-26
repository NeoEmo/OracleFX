package org.fxstudy.oraclefx.ui.internal;

import java.util.ArrayList;
import java.util.List;
import org.fxstudy.oraclefx.ui.internal.speech.SpeechBubbleVisibility;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SpeechBubbleVisibilityTest {
    @Test
    void showsSpeechAndHidesFourSecondsAfterCompletion() {
        ManualTimerScheduler scheduler = new ManualTimerScheduler();
        List<VisibilityEvent> events = new ArrayList<>();
        SpeechBubbleVisibility visibility = new SpeechBubbleVisibility(scheduler, (visible, animated) -> events.add(
                new VisibilityEvent(visible, animated)
        ));

        Assertions.assertFalse(visibility.isVisible());
        visibility.speechStarted("Здравствуй, странник");
        Assertions.assertTrue(visibility.isVisible());
        Assertions.assertEquals(List.of(new VisibilityEvent(true, true)), events);
        Assertions.assertTrue(scheduler.timers.isEmpty());

        visibility.speechCompleted();
        Assertions.assertTrue(visibility.isVisible());
        Assertions.assertEquals(1, scheduler.timers.size());
        Assertions.assertEquals(
                SpeechBubbleVisibility.DEFAULT_HIDE_DELAY_MILLIS,
                scheduler.timers.getFirst().delayMillis()
        );
        Assertions.assertEquals(4_000L, scheduler.timers.getFirst().delayMillis());

        scheduler.timers.getFirst().fire();
        Assertions.assertFalse(visibility.isVisible());
        Assertions.assertEquals(List.of(new VisibilityEvent(true, true), new VisibilityEvent(false, true)), events);
    }

    @Test
    void newSpeechCancelsPendingHideAndRestartsTimerAfterCompletion() {
        ManualTimerScheduler scheduler = new ManualTimerScheduler();
        List<VisibilityEvent> events = new ArrayList<>();
        SpeechBubbleVisibility visibility = new SpeechBubbleVisibility(scheduler, (visible, animated) -> events.add(
                new VisibilityEvent(visible, animated)
        ));
        visibility.speechStarted("Первая реплика");
        visibility.speechCompleted();
        ScheduledTimer firstTimer = scheduler.timers.getFirst();

        visibility.speechStarted("Новая реплика");

        Assertions.assertTrue(firstTimer.isCancelled());
        Assertions.assertTrue(visibility.isVisible());
        Assertions.assertFalse(visibility.hasPendingHide());
        Assertions.assertEquals(1, scheduler.timers.size());
        firstTimer.forceFire();
        Assertions.assertTrue(visibility.isVisible());
        Assertions.assertEquals(List.of(new VisibilityEvent(true, true)), events);

        visibility.speechCompleted();
        Assertions.assertEquals(2, scheduler.timers.size());
        ScheduledTimer secondTimer = scheduler.timers.getLast();
        Assertions.assertEquals(4_000L, secondTimer.delayMillis());
        secondTimer.fire();
        Assertions.assertFalse(visibility.isVisible());
        Assertions.assertEquals(List.of(new VisibilityEvent(true, true), new VisibilityEvent(false, true)), events);
    }

    @Test
    void immediateHideCancelsTimerAndReportsNoAnimation() {
        ManualTimerScheduler scheduler = new ManualTimerScheduler();
        List<VisibilityEvent> events = new ArrayList<>();
        SpeechBubbleVisibility visibility = new SpeechBubbleVisibility(scheduler, (visible, animated) -> events.add(
                new VisibilityEvent(visible, animated)
        ));
        visibility.speechStarted("Реплика");
        visibility.speechCompleted();
        ScheduledTimer timer = scheduler.timers.getFirst();

        visibility.hideImmediately();

        Assertions.assertTrue(timer.isCancelled());
        Assertions.assertFalse(visibility.isVisible());
        Assertions.assertFalse(visibility.hasPendingHide());
        Assertions.assertEquals(List.of(new VisibilityEvent(true, true), new VisibilityEvent(false, false)), events);

        visibility.hideImmediately();
        Assertions.assertEquals(2, events.size());
    }

    @Test
    void disabledAnimationsShowAndHideWithoutFadeAndCustomDelayIsUsed() {
        ManualTimerScheduler scheduler = new ManualTimerScheduler();
        List<VisibilityEvent> events = new ArrayList<>();
        SpeechBubbleVisibility visibility = new SpeechBubbleVisibility(scheduler, (visible, animated) -> events.add(
                new VisibilityEvent(visible, animated)
        ));
        visibility.setAnimationsEnabled(false);

        visibility.speechStarted("Реплика без анимации");
        Assertions.assertTrue(visibility.isVisible());
        Assertions.assertEquals(List.of(new VisibilityEvent(true, false)), events);

        visibility.speechCompleted();
        Assertions.assertEquals(4_000L, scheduler.timers.getLast().delayMillis());
        visibility.setHideDelayMillis(750L);
        visibility.speechCompleted();
        Assertions.assertEquals(750L, scheduler.timers.getLast().delayMillis());
        scheduler.timers.getLast().fire();

        Assertions.assertFalse(visibility.isVisible());
        Assertions.assertEquals(List.of(new VisibilityEvent(true, false), new VisibilityEvent(false, false)), events);
        Assertions.assertThrows(IllegalArgumentException.class, () -> visibility.setHideDelayMillis(0L));
        Assertions.assertThrows(IllegalArgumentException.class, () -> visibility.setHideDelayMillis(-10L));
    }

    @Test
    void emptyOrBlankSpeechIsNeverShownAndHidesVisibleBubble() {
        ManualTimerScheduler scheduler = new ManualTimerScheduler();
        List<VisibilityEvent> events = new ArrayList<>();
        SpeechBubbleVisibility visibility = new SpeechBubbleVisibility(scheduler, (visible, animated) -> events.add(
                new VisibilityEvent(visible, animated)
        ));

        visibility.speechStarted("");
        visibility.speechStarted("   ");
        visibility.speechStarted(null);
        Assertions.assertFalse(visibility.isVisible());
        Assertions.assertTrue(events.isEmpty());
        Assertions.assertTrue(scheduler.timers.isEmpty());
        visibility.speechCompleted();
        Assertions.assertTrue(scheduler.timers.isEmpty());

        visibility.speechStarted("Текст");
        visibility.speechCompleted();
        visibility.speechStarted(" ");
        Assertions.assertFalse(visibility.isVisible());
        Assertions.assertTrue(scheduler.timers.getFirst().isCancelled());
        Assertions.assertEquals(List.of(new VisibilityEvent(true, true), new VisibilityEvent(false, false)), events);
    }

    @Test
    void skipCompletesTypewriterAndStartsHideTimer() {
        ManualTimerScheduler scheduler = new ManualTimerScheduler();
        List<VisibilityEvent> events = new ArrayList<>();
        SpeechBubbleVisibility visibility = new SpeechBubbleVisibility(scheduler, (visible, animated) -> events.add(
                new VisibilityEvent(visible, animated)
        ));
        RecordingTextTarget target = new RecordingTextTarget();
        ManualFrameScheduler frameScheduler = new ManualFrameScheduler();
        Typewriter typewriter = new Typewriter(target, null, 50L, frameScheduler);

        visibility.speechStarted("abc");
        typewriter.type("abc", visibility::speechCompleted);
        Assertions.assertTrue(typewriter.isTyping());
        Assertions.assertTrue(scheduler.timers.isEmpty());

        typewriter.skip();

        Assertions.assertEquals("abc", target.getText());
        Assertions.assertFalse(typewriter.isTyping());
        Assertions.assertTrue(visibility.isVisible());
        Assertions.assertEquals(1, scheduler.timers.size());
        Assertions.assertEquals(4_000L, scheduler.timers.getFirst().delayMillis());
        scheduler.timers.getFirst().fire();
        Assertions.assertFalse(visibility.isVisible());
        Assertions.assertEquals(List.of(new VisibilityEvent(true, true), new VisibilityEvent(false, true)), events);
    }

    @Test
    void completingTypewriterNormallyStartsSameHideTimer() {
        ManualTimerScheduler scheduler = new ManualTimerScheduler();
        SpeechBubbleVisibility visibility = new SpeechBubbleVisibility(scheduler, (visible, animated) -> {});
        RecordingTextTarget target = new RecordingTextTarget();
        ManualFrameScheduler frameScheduler = new ManualFrameScheduler();
        Typewriter typewriter = new Typewriter(target, null, 50L, frameScheduler);

        visibility.speechStarted("ab");
        typewriter.type("ab", visibility::speechCompleted);
        frameScheduler.lastScheduled().runTick();
        Assertions.assertTrue(scheduler.timers.isEmpty());
        frameScheduler.lastScheduled().runTick();

        Assertions.assertEquals("ab", target.getText());
        Assertions.assertFalse(typewriter.isTyping());
        Assertions.assertEquals(1, scheduler.timers.size());
        Assertions.assertEquals(4_000L, scheduler.timers.getFirst().delayMillis());
        scheduler.timers.getFirst().fire();
        Assertions.assertFalse(visibility.isVisible());
    }

    private record VisibilityEvent(boolean visible, boolean animated) {}

    private static final class ManualTimerScheduler implements SpeechBubbleVisibility.TimerScheduler {
        private final List<ScheduledTimer> timers = new ArrayList<>();

        @Override
        public SpeechBubbleVisibility.TimerHandle schedule(long delayMillis, Runnable action) {
            ScheduledTimer timer = new ScheduledTimer(delayMillis, action);
            timers.add(timer);
            return timer;
        }
    }

    private static final class ScheduledTimer implements SpeechBubbleVisibility.TimerHandle {
        private final long delayMillis;
        private final Runnable action;
        private boolean cancelled;

        private ScheduledTimer(long delayMillis, Runnable action) {
            this.delayMillis = delayMillis;
            this.action = action;
        }

        long delayMillis() {
            return delayMillis;
        }

        boolean isCancelled() {
            return cancelled;
        }

        void fire() {
            if (!cancelled) {
                action.run();
            }
        }

        void forceFire() {
            action.run();
        }

        @Override
        public void cancel() {
            cancelled = true;
        }
    }

    private static final class ManualFrameScheduler implements Typewriter.FrameScheduler {
        private final List<ScheduledFrame> frames = new ArrayList<>();

        @Override
        public Typewriter.FrameHandle schedule(long intervalMillis, Runnable frameAction) {
            ScheduledFrame frame = new ScheduledFrame(frameAction);
            frames.add(frame);
            return frame;
        }

        ScheduledFrame lastScheduled() {
            return frames.getLast();
        }
    }

    private static final class ScheduledFrame implements Typewriter.FrameHandle {
        private final Runnable frameAction;

        private ScheduledFrame(Runnable frameAction) {
            this.frameAction = frameAction;
        }

        void runTick() {
            frameAction.run();
        }

        @Override
        public void cancel() {
            // В тесте отмена важна только как факт остановки печати.
        }
    }

    private static final class RecordingTextTarget implements Typewriter.TextTarget {
        private String text = "";

        @Override
        public String getText() {
            return text;
        }

        @Override
        public void setText(String updatedText) {
            text = updatedText;
        }

        @Override
        public void clear() {
            text = "";
        }

        @Override
        public void scrollToBottom() {
            // В тесте прокрутка не требуется.
        }
    }
}

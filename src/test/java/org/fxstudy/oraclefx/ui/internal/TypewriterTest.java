package org.fxstudy.oraclefx.ui.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TypewriterTest {
    @Test
    void typesCharactersUsingConfiguredIntervalAndCompletesOnce() {
        FakeTarget area = new FakeTarget();
        ManualScheduler scheduler = new ManualScheduler();
        AtomicInteger typingTicks = new AtomicInteger();
        AtomicInteger completions = new AtomicInteger();
        Typewriter typewriter = new Typewriter(area, typingTicks::incrementAndGet, 50L, scheduler);

        typewriter.type("abc", completions::incrementAndGet);

        Assertions.assertTrue(typewriter.isTyping());
        Assertions.assertEquals(1, scheduler.scheduledCount());
        Assertions.assertEquals(50L, scheduler.lastScheduled().intervalMillis());

        scheduler.lastScheduled().runTick();
        Assertions.assertEquals("a", area.getText());
        Assertions.assertEquals(1, typingTicks.get());
        Assertions.assertEquals(0, completions.get());

        scheduler.lastScheduled().runTick();
        scheduler.lastScheduled().runTick();

        Assertions.assertEquals("abc", area.getText());
        Assertions.assertEquals(3, typingTicks.get());
        Assertions.assertEquals(1, completions.get());
        Assertions.assertFalse(typewriter.isTyping());
        Assertions.assertTrue(scheduler.lastScheduled().isCancelled());

        scheduler.lastScheduled().runTick();
        Assertions.assertEquals("abc", area.getText());
        Assertions.assertEquals(1, completions.get());
    }

    @Test
    void changesIntervalDuringTypingWithoutResettingProgressOrCompletion() {
        FakeTarget area = new FakeTarget();
        ManualScheduler scheduler = new ManualScheduler();
        AtomicInteger completions = new AtomicInteger();
        Typewriter typewriter = new Typewriter(area, null, 40L, scheduler);
        typewriter.type("abcdef", completions::incrementAndGet);
        ScheduledFrame initialFrame = scheduler.lastScheduled();

        initialFrame.runTick();
        initialFrame.runTick();
        Assertions.assertEquals("ab", area.getText());
        Assertions.assertFalse(initialFrame.isCancelled());

        typewriter.setFrameMillis(15L);

        Assertions.assertEquals(15L, typewriter.frameMillis());
        Assertions.assertEquals("ab", area.getText());
        Assertions.assertTrue(initialFrame.isCancelled());
        Assertions.assertEquals(2, scheduler.scheduledCount());
        Assertions.assertEquals(15L, scheduler.lastScheduled().intervalMillis());
        Assertions.assertEquals(0, completions.get());

        typewriter.setFrameMillis(20L);
        Assertions.assertEquals(3, scheduler.scheduledCount());
        Assertions.assertEquals(20L, scheduler.lastScheduled().intervalMillis());
        Assertions.assertEquals("ab", area.getText());

        scheduler.lastScheduled().runTick();
        Assertions.assertEquals("abc", area.getText());

        typewriter.skip();
        Assertions.assertEquals("abcdef", area.getText());
        Assertions.assertEquals(1, completions.get());
        Assertions.assertFalse(typewriter.isTyping());
        Assertions.assertTrue(scheduler.lastScheduled().isCancelled());

        scheduler.lastScheduled().runTick();
        Assertions.assertEquals("abcdef", area.getText());
        Assertions.assertEquals(1, completions.get());
    }

    @Test
    void cancelAndSkipKeepPrintedTextAndIgnoreStaleFramesAfterIntervalChange() {
        FakeTarget area = new FakeTarget();
        ManualScheduler scheduler = new ManualScheduler();
        AtomicInteger completions = new AtomicInteger();
        Typewriter typewriter = new Typewriter(area, null, 50L, scheduler);
        typewriter.type("abcd", completions::incrementAndGet);
        ScheduledFrame oldFrame = scheduler.lastScheduled();
        oldFrame.runTick();
        Assertions.assertEquals("a", area.getText());

        typewriter.setFrameMillis(10L);
        ScheduledFrame newFrame = scheduler.lastScheduled();
        Assertions.assertTrue(oldFrame.isCancelled());
        Assertions.assertFalse(newFrame.isCancelled());

        oldFrame.runTick();
        Assertions.assertEquals("a", area.getText(), "старый кадр не должен печатать после смены интервала");

        typewriter.cancel();
        Assertions.assertEquals("a", area.getText());
        Assertions.assertFalse(typewriter.isTyping());
        Assertions.assertEquals(0, completions.get());
        Assertions.assertTrue(newFrame.isCancelled());
        newFrame.runTick();
        Assertions.assertEquals("a", area.getText());
    }

    @Test
    void setFrameMillisWhileIdleAppliesToNextRun() {
        FakeTarget area = new FakeTarget();
        ManualScheduler scheduler = new ManualScheduler();
        Typewriter typewriter = new Typewriter(area, null, 50L, scheduler);

        typewriter.setFrameMillis(25L);
        Assertions.assertEquals(25L, typewriter.frameMillis());
        Assertions.assertEquals(0, scheduler.scheduledCount());

        typewriter.type("xy", null);
        Assertions.assertEquals(25L, scheduler.lastScheduled().intervalMillis());
    }

    @Test
    void appendContinuesWithUpdatedInterval() {
        FakeTarget area = new FakeTarget();
        area.setText("ab");
        ManualScheduler scheduler = new ManualScheduler();
        AtomicInteger completions = new AtomicInteger();
        Typewriter typewriter = new Typewriter(area, null, 50L, scheduler);
        typewriter.setFrameMillis(12L);

        typewriter.append("cd", completions::incrementAndGet);

        Assertions.assertEquals("ab", area.getText());
        Assertions.assertEquals(12L, scheduler.lastScheduled().intervalMillis());
        scheduler.lastScheduled().runTick();
        Assertions.assertEquals("abc", area.getText());
        scheduler.lastScheduled().runTick();
        Assertions.assertEquals("abcd", area.getText());
        Assertions.assertEquals(1, completions.get());
    }

    @Test
    void exposesGeneralTextTargetConstructorForNonTextAreaTargets() {
        FakeTarget target = new FakeTarget();
        target.setText("ab");
        AtomicInteger completions = new AtomicInteger();

        Typewriter defaultIntervalTypewriter = new Typewriter(target, null);
        Assertions.assertEquals(50L, defaultIntervalTypewriter.frameMillis());
        Assertions.assertFalse(defaultIntervalTypewriter.isTyping());
        defaultIntervalTypewriter.append("", completions::incrementAndGet);
        Assertions.assertEquals(1, completions.get());
        Assertions.assertEquals("ab", target.getText());
        Assertions.assertEquals(1, completions.get());

        Typewriter customIntervalTypewriter = new Typewriter(target, null, 25L);
        Assertions.assertEquals(25L, customIntervalTypewriter.frameMillis());
        Assertions.assertFalse(customIntervalTypewriter.isTyping());
        customIntervalTypewriter.clear();
        Assertions.assertEquals("", target.getText());
    }

    @Test
    void rejectsNonPositiveIntervals() {
        FakeTarget area = new FakeTarget();
        ManualScheduler scheduler = new ManualScheduler();

        Assertions.assertThrows(IllegalArgumentException.class, () -> new Typewriter(area, null, 0L, scheduler));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new Typewriter(area, null, -5L, scheduler));

        Typewriter typewriter = new Typewriter(area, null, 50L, scheduler);
        Assertions.assertThrows(IllegalArgumentException.class, () -> typewriter.setFrameMillis(0L));
        Assertions.assertThrows(IllegalArgumentException.class, () -> typewriter.setFrameMillis(-1L));
        Assertions.assertEquals(50L, typewriter.frameMillis());
    }

    private static final class FakeTarget implements Typewriter.TextTarget {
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
            // В тесте не требуется прокрутка.
        }
    }

    private static final class ManualScheduler implements Typewriter.FrameScheduler {
        private final List<ScheduledFrame> scheduledFrames = new ArrayList<>();

        @Override
        public Typewriter.FrameHandle schedule(long intervalMillis, Runnable frameAction) {
            ScheduledFrame frame = new ScheduledFrame(intervalMillis, frameAction);
            scheduledFrames.add(frame);
            return frame;
        }

        int scheduledCount() {
            return scheduledFrames.size();
        }

        ScheduledFrame lastScheduled() {
            return scheduledFrames.getLast();
        }
    }

    private static final class ScheduledFrame implements Typewriter.FrameHandle {
        private final long intervalMillis;
        private final Runnable frameAction;
        private boolean cancelled;

        private ScheduledFrame(long intervalMillis, Runnable frameAction) {
            this.intervalMillis = intervalMillis;
            this.frameAction = frameAction;
        }

        long intervalMillis() {
            return intervalMillis;
        }

        boolean isCancelled() {
            return cancelled;
        }

        @Override
        public void cancel() {
            cancelled = true;
        }

        void runTick() {
            frameAction.run();
        }
    }
}

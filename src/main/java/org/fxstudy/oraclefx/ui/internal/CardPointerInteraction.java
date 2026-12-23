package org.fxstudy.oraclefx.ui.internal;

import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/**
 * Pointer-, hover-, press- и cursor-логика карточной сцены: координаты
 * указателя, интерактивные обложки, залипание hit-test и плавный отклик слотов.
 */
public final class CardPointerInteraction {
    private final Canvas canvas;
    private long lastFeedbackNanos;
    private int hoveredSlotIndex = -1;
    private int pressedSlotIndex = -1;
    private double pointerX;
    private double pointerY;
    private boolean isPointerInside;

    public CardPointerInteraction(Canvas canvas) {
        this.canvas = Objects.requireNonNull(canvas, "canvas");
    }

    public int hoveredSlotIndex() {
        return hoveredSlotIndex;
    }

    public int pressedSlotIndex() {
        return pressedSlotIndex;
    }

    public int hitTest(List<Slot> slots, double pointX, double pointY) {
        return CardHitTester.topmostSlotIndex(slots, pointX, pointY, stickySlotIndex());
    }

    public void handleMouseMoved(MouseEvent event, TarotPhase phase, List<Slot> slots) {
        updatePointer(event, phase, slots);
    }

    public void handleMouseDragged(MouseEvent event, TarotPhase phase, List<Slot> slots) {
        updatePointer(event, phase, slots);
        if (pressedSlotIndex >= 0 && hoveredSlotIndex != pressedSlotIndex) {
            pressedSlotIndex = -1;
        }
    }

    public void handleMouseExited() {
        isPointerInside = false;
        reset();
    }

    public void handleMousePressed(MouseEvent event, TarotPhase phase, List<Slot> slots) {
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        pointerX = event.getX();
        pointerY = event.getY();
        isPointerInside = true;
        int interactiveIndex = interactiveSlotAt(phase, slots, pointerX, pointerY);
        setHoveredSlot(interactiveIndex);
        pressedSlotIndex = interactiveIndex;
    }

    public void handleMouseReleased(MouseEvent event, TarotPhase phase, List<Slot> slots) {
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        pointerX = event.getX();
        pointerY = event.getY();
        isPointerInside = true;
        pressedSlotIndex = -1;
        updatePointerTarget(phase, slots);
    }

    public void handleMouseClicked(
            MouseEvent event,
            TarotPhase phase,
            List<Slot> slots,
            IntConsumer onCoveredCardClicked
    ) {
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        int hitIndex = hitTest(slots, event.getX(), event.getY());
        if (hitIndex < 0) {
            return;
        }
        event.consume();
        if (phase != TarotPhase.AWAITING_CHOICE) {
            return;
        }
        Slot slot = slots.get(hitIndex);
        if (!slot.isCovered()) {
            return;
        }
        pointerX = event.getX();
        pointerY = event.getY();
        isPointerInside = true;
        hoveredSlotIndex = -1;
        pressedSlotIndex = -1;
        updateCursorForHover(-1);
        onCoveredCardClicked.accept(hitIndex);
    }

    public void updatePointerTarget(TarotPhase phase, List<Slot> slots) {
        int interactiveIndex = isPointerInside ? interactiveSlotAt(phase, slots, pointerX, pointerY) : -1;
        setHoveredSlot(interactiveIndex);
    }

    public boolean updateFeedbackFrame(long now, TarotPhase phase, List<Slot> slots, TarotMotion motion) {
        double elapsedSeconds = lastFeedbackNanos == 0L
                ? 0.0
                : Math.clamp((now - lastFeedbackNanos) / 1_000_000_000.0, 0.0, motion.feedbackMaxFrameSeconds());
        lastFeedbackNanos = now;
        boolean isChanged = false;
        for (Slot slot : slots) {
            boolean isSlotInteractive = phase == TarotPhase.AWAITING_CHOICE && slot.isCovered();
            double targetHover = isSlotInteractive && slot.slotIndex() == hoveredSlotIndex ? 1.0 : 0.0;
            double targetPress = isSlotInteractive && slot.slotIndex() == pressedSlotIndex ? 1.0 : 0.0;
            double previousHover = slot.hoverProgress();
            double nextHover = moveProgress(
                    previousHover,
                    targetHover,
                    elapsedSeconds,
                    motion.hoverRiseSeconds(),
                    motion.hoverFallSeconds()
            );
            double previousPress = slot.pressProgress();
            double nextPress = moveProgress(
                    previousPress,
                    targetPress,
                    elapsedSeconds,
                    motion.pressRiseSeconds(),
                    motion.pressFallSeconds()
            );
            slot.setHoverProgress(nextHover);
            slot.setPressProgress(nextPress);
            if (nextHover != previousHover || nextPress != previousPress) {
                isChanged = true;
            }
        }
        return isChanged;
    }

    public void reset() {
        hoveredSlotIndex = -1;
        pressedSlotIndex = -1;
        updateCursorForHover(-1);
    }

    public void resetFeedbackClock() {
        lastFeedbackNanos = 0L;
    }

    private void updatePointer(MouseEvent event, TarotPhase phase, List<Slot> slots) {
        pointerX = event.getX();
        pointerY = event.getY();
        isPointerInside = true;
        updatePointerTarget(phase, slots);
    }

    private int interactiveSlotAt(TarotPhase phase, List<Slot> slots, double pointX, double pointY) {
        if (phase != TarotPhase.AWAITING_CHOICE) {
            return -1;
        }
        int hitIndex = hitTest(slots, pointX, pointY);
        if (hitIndex < 0) {
            return -1;
        }
        Slot slot = slots.get(hitIndex);
        if (!slot.isCovered()) {
            return -1;
        }
        return hitIndex;
    }

    private int stickySlotIndex() {
        return pressedSlotIndex >= 0 ? pressedSlotIndex : hoveredSlotIndex;
    }

    private void setHoveredSlot(int slotIndex) {
        if (slotIndex != hoveredSlotIndex) {
            hoveredSlotIndex = slotIndex;
        }
        updateCursorForHover(slotIndex);
    }

    private void updateCursorForHover(int slotIndex) {
        Cursor targetCursor = slotIndex >= 0 ? AppCursors.interactiveCursor() : AppCursors.defaultCursor();
        if (!Objects.equals(canvas.getCursor(), targetCursor)) {
            canvas.setCursor(targetCursor);
        }
    }

    private static double moveProgress(
            double current,
            double target,
            double elapsedSeconds,
            double riseSeconds,
            double fallSeconds
    ) {
        if (current < target) {
            return Math.min(target, current + elapsedSeconds / riseSeconds);
        }
        if (current > target) {
            return Math.max(target, current - elapsedSeconds / fallSeconds);
        }
        return current;
    }
}

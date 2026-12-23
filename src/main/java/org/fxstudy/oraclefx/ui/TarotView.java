package org.fxstudy.oraclefx.ui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntConsumer;
import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.AppPalette;
import org.fxstudy.oraclefx.ui.internal.CardHitTester;
import org.fxstudy.oraclefx.ui.internal.CardImageCache;
import org.fxstudy.oraclefx.ui.internal.CardSceneLayout;
import org.fxstudy.oraclefx.ui.internal.CardScenePainter;
import org.fxstudy.oraclefx.ui.internal.PositionLabel;
import org.fxstudy.oraclefx.ui.internal.Slot;
import org.fxstudy.oraclefx.ui.internal.SlotPlacement;
import org.fxstudy.oraclefx.ui.internal.SlotRevealState;
import org.fxstudy.oraclefx.ui.internal.TarotMotion;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.ui.internal.art.TarotCardRenderer;

/**
 * Интерактивная сцена карт: обложки появляются из колоды без переворота,
 * клик по любой обложке раскрывает выбранный слот, а над раскрытыми картами
 * появляются парящие подписи позиций.
 */
public class TarotView extends Region {
    private static final int MAX_CARD_COUNT = 3;
    public static final double SHUFFLE_DURATION_SECONDS = TarotMotion.DEFAULT_SHUFFLE_DURATION_SECONDS;
    public static final String CANVAS_ID = "tarotCanvas";
    private final Canvas canvas = new Canvas(900, 700);
    private final TarotMotion motion = TarotMotion.defaults();
    private final CardImageCache imageCache = new CardImageCache();
    private final AnimationTimer timer;
    private final List<Slot> slots = new ArrayList<>();
    private final Map<Integer, PositionLabel> positionLabels = new LinkedHashMap<>();
    private TarotPhase phase = TarotPhase.EMPTY;
    private IntConsumer onCardClicked;
    private IntConsumer onCardDealt;
    private int nextDealSoundSlotIndex;
    private long dealStartNanos;
    private long revealStartNanos;
    private long shuffleStartNanos;
    private long lastPaintNanos;
    private double dealElapsedSeconds;
    private double revealElapsedSeconds;
    private double shuffleElapsedSeconds;
    private double auraSeconds;
    private double dealEndSeconds;
    private long lastFeedbackNanos;
    private int revealingSlotIndex = -1;
    private int hoveredSlotIndex = -1;
    private int pressedSlotIndex = -1;
    private double pointerX;
    private double pointerY;
    private boolean isPointerInside;
    private Runnable flipCompletion;
    private Runnable shuffleCompletion;
    private boolean isFlipCallbackNotified = true;
    private boolean isRunning;

    public TarotView() {
        setMinSize(0, 0);
        setPrefSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setFocusTraversable(false);
        setMouseTransparent(false);
        setPickOnBounds(false);
        canvas.setMouseTransparent(false);
        canvas.setId(CANVAS_ID);
        canvas.setCursor(AppCursors.defaultCursor());
        canvas.setOnMouseMoved(this::handleMouseMoved);
        canvas.setOnMouseDragged(this::handleMouseDragged);
        canvas.setOnMouseExited(this::handleMouseExited);
        canvas.setOnMousePressed(this::handleMousePressed);
        canvas.setOnMouseReleased(this::handleMouseReleased);
        canvas.setOnMouseClicked(this::handleMouseClicked);
        getChildren().add(canvas);

        timer = createAnimationTimer();
        sceneProperty().addListener((observable, oldScene, newScene) -> updateTimer());
    }

    private AnimationTimer createAnimationTimer() {
        return new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (phase == TarotPhase.EMPTY) {
                    updateTimer();
                    return;
                }
                boolean isFeedbackChanged = updateFeedbackFrame(now);
                if (phase == TarotPhase.SHUFFLING) {
                    handleShufflingFrame(now);
                    return;
                }
                if (phase == TarotPhase.DEALING) {
                    handleDealingFrame(now);
                    return;
                }
                if (phase == TarotPhase.REVEALING) {
                    handleRevealingFrame(now, isFeedbackChanged);
                    return;
                }
                paintWhenDue(now, isFeedbackChanged);
            }
        };
    }

    private void handleDealingFrame(long now) {
        if (dealStartNanos == 0L) {
            dealStartNanos = now;
        }
        dealElapsedSeconds = (now - dealStartNanos) / 1_000_000_000.0;
        notifyDealtSlots();
        paintFrame();
        lastPaintNanos = now;
        if (dealElapsedSeconds >= dealEndSeconds) {
            phase = TarotPhase.AWAITING_CHOICE;
            dealElapsedSeconds = 0.0;
            updatePointerTarget();
            paintFrame();
        }
    }

    private void notifyDealtSlots() {
        while (nextDealSoundSlotIndex < slots.size()
                && dealElapsedSeconds >= slots.get(nextDealSoundSlotIndex).delaySeconds()) {
            int dealtSlotIndex = nextDealSoundSlotIndex;
            nextDealSoundSlotIndex++;
            if (onCardDealt != null) {
                onCardDealt.accept(dealtSlotIndex);
            }
        }
    }

    private void paintWhenDue(long now, boolean isFeedbackChanged) {
        if (!isFeedbackChanged && lastPaintNanos != 0L && now - lastPaintNanos < motion.auraIntervalNanos()) {
            return;
        }
        if (lastPaintNanos != 0L) {
            auraSeconds += (now - lastPaintNanos) / 1_000_000_000.0;
        }
        lastPaintNanos = now;
        paintFrame();
    }

    // =====================================================================
    //  Публичный API
    // =====================================================================
    public void setOnCardClicked(IntConsumer onCardClicked) {
        this.onCardClicked = onCardClicked;
    }

    /**
     * Сообщает о начале появления каждой раздаваемой карты, чтобы звук раздачи
     * совпадал с шагом анимации и отменялся вместе с ней.
     */
    public void setOnCardDealt(IntConsumer onCardDealt) {
        this.onCardDealt = onCardDealt;
    }

    public TarotPhase phase() {
        return phase;
    }

    public int slotCount() {
        return slots.size();
    }

    public SlotRevealState slotState(int slotIndex) {
        return slot(slotIndex).revealState();
    }

    public Point2D slotCenter(int slotIndex) {
        Slot slot = slot(slotIndex);
        return new Point2D(slot.centerX(), slot.centerY());
    }

    public int hitTest(double pointX, double pointY) {
        return CardHitTester.topmostSlotIndex(slots, pointX, pointY, stickySlotIndex());
    }

    private int stickySlotIndex() {
        return pressedSlotIndex >= 0 ? pressedSlotIndex : hoveredSlotIndex;
    }

    public int hoveredSlotIndex() {
        return hoveredSlotIndex;
    }

    public int pressedSlotIndex() {
        return pressedSlotIndex;
    }

    /**
     * Проигрывает анимацию перемешивания существующих обложек: делит колоду на
     * пачки, перекладывает их с чередованием и собирает обратно с мягким
     * свечением. Клики и раздача на это время недоступны.
     */
    public void shuffle(Runnable onShuffleFinished) {
        Objects.requireNonNull(onShuffleFinished, "onShuffleFinished");
        clearPositionLabels();
        slots.clear();
        ensureImages();
        phase = TarotPhase.SHUFFLING;
        shuffleStartNanos = 0L;
        shuffleElapsedSeconds = 0.0;
        revealStartNanos = 0L;
        lastPaintNanos = 0L;
        lastFeedbackNanos = 0L;
        auraSeconds = 0.0;
        revealingSlotIndex = -1;
        nextDealSoundSlotIndex = 0;
        resetPointerInteraction();
        flipCompletion = null;
        isFlipCallbackNotified = true;
        shuffleCompletion = onShuffleFinished;
        paintFrame();
        updateTimer();
    }

    /**
     * Раскладывает 1–3 карты обложкой вверх; клики доступны после окончания раздачи.
     */
    public void dealFaceDown(int cardCount) {
        if (cardCount < 1 || cardCount > MAX_CARD_COUNT) {
            throw new IllegalArgumentException("В раскладе должно быть от 1 до " + MAX_CARD_COUNT + " карт");
        }
        clearPositionLabels();
        slots.clear();
        for (int slotIndex = 0; slotIndex < cardCount; slotIndex++) {
            slots.add(new Slot(slotIndex, AppPalette.VIOLET));
        }
        layoutSlots();
        ensureImages();

        phase = TarotPhase.DEALING;
        dealStartNanos = 0L;
        revealStartNanos = 0L;
        shuffleStartNanos = 0L;
        lastPaintNanos = 0L;
        lastFeedbackNanos = 0L;
        dealElapsedSeconds = 0.0;
        revealElapsedSeconds = 0.0;
        shuffleElapsedSeconds = 0.0;
        auraSeconds = 0.0;
        dealEndSeconds = motion.dealTotalSeconds(slots.size());
        revealingSlotIndex = -1;
        nextDealSoundSlotIndex = 0;
        resetPointerInteraction();
        flipCompletion = null;
        shuffleCompletion = null;
        isFlipCallbackNotified = true;

        paintFrame();
        updateTimer();
    }

    /**
     * Назначает выбранному слоту карту и запускает её переворот с лица на обложку и обратно.
     */
    public void revealCard(int slotIndex, Card card, Runnable onFlipFinished) {
        Objects.requireNonNull(card, "card");
        if (phase != TarotPhase.REVEALING || slotIndex != revealingSlotIndex) {
            throw new IllegalStateException("Слот " + slotIndex + " не ожидает переворота");
        }
        Slot slot = slot(slotIndex);
        slot.assignCard(card, TarotCardRenderer.accentColor(card));
        ensureImages();
        revealStartNanos = 0L;
        revealElapsedSeconds = 0.0;
        flipCompletion = onFlipFinished;
        isFlipCallbackNotified = false;
        paintFrame();
        updateTimer();
    }

    /**
     * Завершает раскрытие текущего слота и снова разрешает выбор обложек, если они остались.
     */
    public void finishReveal() {
        if (phase != TarotPhase.REVEALING || revealingSlotIndex < 0) {
            return;
        }
        Slot slot = slot(revealingSlotIndex);
        slot.markRevealed();
        revealingSlotIndex = -1;
        flipCompletion = null;
        isFlipCallbackNotified = true;
        boolean isAllRevealed = slots.stream().allMatch(Slot::isRevealed);
        phase = isAllRevealed ? TarotPhase.COMPLETE : TarotPhase.AWAITING_CHOICE;
        auraSeconds = 0.0;
        updatePointerTarget();
        paintFrame();
        updateTimer();
    }

    /**
     * Добавляет парящую подпись позиции над раскрытой картой до нового расклада или очистки.
     */
    public void showPositionLabel(int slotIndex, String text) {
        Objects.requireNonNull(text, "text");
        Slot slot = slot(slotIndex);
        PositionLabel previousLabel = positionLabels.remove(slotIndex);
        if (previousLabel != null) {
            removePositionLabel(previousLabel);
        }
        PositionLabel positionLabel = new PositionLabel(text);
        positionLabels.put(slotIndex, positionLabel);
        getChildren().add(positionLabel.node());
        positionLabel.play();
        positionLabel.positionAbove(slot);
    }

    /**
     * Убирает карты и подписи, возвращая на сцену закрытую колоду.
     */
    public void clear() {
        clearPositionLabels();
        slots.clear();
        phase = TarotPhase.EMPTY;
        revealingSlotIndex = -1;
        nextDealSoundSlotIndex = 0;
        flipCompletion = null;
        shuffleCompletion = null;
        isFlipCallbackNotified = true;
        dealStartNanos = 0L;
        revealStartNanos = 0L;
        shuffleStartNanos = 0L;
        lastPaintNanos = 0L;
        lastFeedbackNanos = 0L;
        dealElapsedSeconds = 0.0;
        revealElapsedSeconds = 0.0;
        shuffleElapsedSeconds = 0.0;
        auraSeconds = 0.0;
        resetPointerInteraction();
        paintFrame();
        updateTimer();
    }

    // =====================================================================
    //  Взаимодействие с мышью
    // =====================================================================
    private void handleMouseMoved(MouseEvent event) {
        updatePointer(event);
    }

    private void handleMouseDragged(MouseEvent event) {
        updatePointer(event);
        if (pressedSlotIndex >= 0 && hoveredSlotIndex != pressedSlotIndex) {
            pressedSlotIndex = -1;
        }
    }

    private void handleMouseExited(MouseEvent event) {
        isPointerInside = false;
        resetPointerInteraction();
    }

    private void handleMousePressed(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        pointerX = event.getX();
        pointerY = event.getY();
        isPointerInside = true;
        int interactiveIndex = interactiveSlotAt(pointerX, pointerY);
        setHoveredSlot(interactiveIndex);
        pressedSlotIndex = interactiveIndex;
    }

    private void handleMouseReleased(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        pointerX = event.getX();
        pointerY = event.getY();
        isPointerInside = true;
        pressedSlotIndex = -1;
        updatePointerTarget();
    }

    private void handleMouseClicked(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        int hitIndex = hitTest(event.getX(), event.getY());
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
        phase = TarotPhase.REVEALING;
        revealingSlotIndex = hitIndex;
        revealStartNanos = 0L;
        revealElapsedSeconds = 0.0;
        flipCompletion = null;
        isFlipCallbackNotified = true;
        hoveredSlotIndex = -1;
        pressedSlotIndex = -1;
        updateCursorForHover(-1);
        updateTimer();
        if (onCardClicked != null) {
            onCardClicked.accept(hitIndex);
        }
    }

    private void updatePointer(MouseEvent event) {
        pointerX = event.getX();
        pointerY = event.getY();
        isPointerInside = true;
        updatePointerTarget();
    }

    private void updatePointerTarget() {
        int interactiveIndex = isPointerInside ? interactiveSlotAt(pointerX, pointerY) : -1;
        setHoveredSlot(interactiveIndex);
    }

    private int interactiveSlotAt(double pointX, double pointY) {
        if (phase != TarotPhase.AWAITING_CHOICE) {
            return -1;
        }
        int hitIndex = hitTest(pointX, pointY);
        if (hitIndex < 0) {
            return -1;
        }
        Slot slot = slots.get(hitIndex);
        if (!slot.isCovered()) {
            return -1;
        }
        return hitIndex;
    }

    private void setHoveredSlot(int slotIndex) {
        if (slotIndex != hoveredSlotIndex) {
            hoveredSlotIndex = slotIndex;
        }
        updateCursorForHover(slotIndex);
    }

    private void resetPointerInteraction() {
        hoveredSlotIndex = -1;
        pressedSlotIndex = -1;
        updateCursorForHover(-1);
    }

    private void updateCursorForHover(int slotIndex) {
        Cursor targetCursor = slotIndex >= 0 ? AppCursors.interactiveCursor() : AppCursors.defaultCursor();
        if (!Objects.equals(canvas.getCursor(), targetCursor)) {
            canvas.setCursor(targetCursor);
        }
    }

    private boolean updateFeedbackFrame(long now) {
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

    private void handleShufflingFrame(long now) {
        if (shuffleStartNanos == 0L) {
            shuffleStartNanos = now;
        }
        shuffleElapsedSeconds = (now - shuffleStartNanos) / 1_000_000_000.0;
        lastPaintNanos = now;
        if (shuffleElapsedSeconds >= motion.shuffleDurationSeconds()) {
            Runnable completion = shuffleCompletion;
            shuffleCompletion = null;
            shuffleStartNanos = 0L;
            shuffleElapsedSeconds = 0.0;
            phase = TarotPhase.EMPTY;
            resetPointerInteraction();
            paintFrame();
            if (completion != null) {
                completion.run();
            }
            updateTimer();
            return;
        }
        paintFrame();
    }

    private void handleRevealingFrame(long now, boolean isFeedbackChanged) {
        if (revealingSlotIndex < 0) {
            return;
        }
        if (revealStartNanos == 0L) {
            revealStartNanos = now;
        }
        revealElapsedSeconds = (now - revealStartNanos) / 1_000_000_000.0;
        boolean isRevealAnimating = revealElapsedSeconds < motion.revealDurationSeconds() || !isFlipCallbackNotified;
        if (isRevealAnimating
                || isFeedbackChanged
                || lastPaintNanos == 0L
                || now - lastPaintNanos >= motion.auraIntervalNanos()) {
            if (lastPaintNanos != 0L) {
                auraSeconds += (now - lastPaintNanos) / 1_000_000_000.0;
            }
            lastPaintNanos = now;
            paintFrame();
        }
        if (revealElapsedSeconds >= motion.revealDurationSeconds() && !isFlipCallbackNotified) {
            isFlipCallbackNotified = true;
            Runnable callback = flipCompletion;
            flipCompletion = null;
            if (callback != null) {
                callback.run();
            }
        }
    }

    // =====================================================================
    //  Компоновка
    // =====================================================================
    @Override
    protected void layoutChildren() {
        double width = Math.max(1.0, getWidth());
        double height = Math.max(1.0, getHeight());
        if (canvas.getWidth() != width || canvas.getHeight() != height) {
            canvas.setWidth(width);
            canvas.setHeight(height);
            canvas.relocate(0, 0);
        }
        if (!slots.isEmpty()) {
            layoutSlots();
            ensureImages();
            layoutPositionLabels();
        }
        if (phase == TarotPhase.DEALING || phase == TarotPhase.REVEALING || phase == TarotPhase.SHUFFLING) {
            if (!isRunning) {
                updateTimer();
            }
        } else {
            paintFrame();
        }
    }

    private void layoutSlots() {
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        if (width <= 1.0 || height <= 1.0 || slots.isEmpty()) {
            return;
        }
        CardSceneLayout layout = new CardSceneLayout(width, height);
        for (SlotPlacement placement : layout.placements(slots.size(), motion.dealStaggerSeconds())) {
            slots
                .get(placement.slotIndex())
                .place(
                        placement.centerX(),
                        placement.centerY(),
                        placement.width(),
                        placement.height(),
                        placement.rotationDegrees(),
                        placement.zOrder(),
                        placement.delaySeconds()
                );
        }
    }

    private CardSceneLayout currentLayout() {
        return new CardSceneLayout(canvas.getWidth(), canvas.getHeight());
    }

    private void ensureImages() {
        imageCache.ensureImages(slots, currentLayout());
    }

    private void layoutPositionLabels() {
        for (Map.Entry<Integer, PositionLabel> entry : positionLabels.entrySet()) {
            Slot slot = slots.get(entry.getKey());
            entry.getValue().positionAbove(slot);
        }
    }

    private void clearPositionLabels() {
        for (PositionLabel positionLabel : positionLabels.values()) {
            removePositionLabel(positionLabel);
        }
        positionLabels.clear();
    }

    private void removePositionLabel(PositionLabel positionLabel) {
        positionLabel.dispose();
        getChildren().remove(positionLabel.node());
    }

    private Slot slot(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= slots.size()) {
            throw new IndexOutOfBoundsException("Нет слота с индексом " + slotIndex);
        }
        return slots.get(slotIndex);
    }

    // =====================================================================
    //  Отрисовка
    // =====================================================================
    private void paintFrame() {
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        if (width <= 1.0 || height <= 1.0) {
            return;
        }
        CardScenePainter.paint(
                canvas.getGraphicsContext2D(),
                new CardSceneLayout(width, height),
                imageCache,
                motion,
                phase,
                slots,
                dealElapsedSeconds,
                revealElapsedSeconds,
                shuffleElapsedSeconds,
                auraSeconds,
                revealingSlotIndex
        );
    }

    private void updateTimer() {
        boolean shouldRun = getScene() != null && (!slots.isEmpty() || phase == TarotPhase.SHUFFLING);
        if (shouldRun && !isRunning) {
            isRunning = true;
            lastPaintNanos = 0L;
            timer.start();
        } else if (!shouldRun && isRunning) {
            isRunning = false;
            timer.stop();
        }
    }
}

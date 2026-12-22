package org.fxstudy.oraclefx.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntConsumer;
import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.ui.internal.CardHitTester;
import org.fxstudy.oraclefx.ui.internal.MagicCursor;
import org.fxstudy.oraclefx.ui.internal.PositionLabel;
import org.fxstudy.oraclefx.ui.internal.Slot;
import org.fxstudy.oraclefx.ui.internal.SlotRevealState;
import org.fxstudy.oraclefx.ui.internal.TarotPhase;
import org.fxstudy.oraclefx.ui.internal.art.TarotCardRenderer;

/**
 * Интерактивная сцена карт: обложки появляются из колоды без переворота,
 * клик по любой обложке раскрывает выбранный слот, а над раскрытыми картами
 * появляются парящие подписи позиций.
 */
public class TarotView extends Region {
    private static final double CARD_ASPECT_RATIO = TarotCardRenderer.CARD_ASPECT_RATIO;
    private static final double SUPERSAMPLE_FACTOR = 1.5;
    private static final double DEAL_DURATION_SECONDS = 0.62;
    private static final double DEAL_STAGGER_SECONDS = 0.11;
    private static final double DEAL_FINISH_PADDING_SECONDS = 0.12;
    private static final double REVEAL_DURATION_SECONDS = 0.55;
    private static final double HOVER_RISE_SECONDS = 0.16;
    private static final double HOVER_FALL_SECONDS = 0.24;
    private static final double PRESS_RISE_SECONDS = 0.055;
    private static final double PRESS_FALL_SECONDS = 0.18;
    private static final double FEEDBACK_MAX_FRAME_SECONDS = 0.1;
    private static final double HOVER_LIFT_PIXELS = 6.0;
    private static final double HOVER_SCALE_AMOUNT = 0.035;
    private static final double HOVER_GLOW_BOOST = 0.85;
    private static final double PRESS_SINK_PIXELS = 2.6;
    private static final double PRESS_SCALE_AMOUNT = 0.028;
    private static final double PRESS_GLOW_BOOST = 0.35;
    private static final double SHUFFLE_DURATION_SECONDS = 1.05;
    private static final double SHUFFLE_SPLIT_END_PROGRESS = 0.18;
    private static final double SHUFFLE_INTERLEAVE_END_PROGRESS = 0.78;
    private static final double SHUFFLE_SWAP_CYCLES = 2.0;
    private static final double SHUFFLE_PACKET_SCALE = 0.86;
    private static final double SHUFFLE_PACKET_SEPARATION_RATIO = 0.78;
    private static final double SHUFFLE_ARC_HEIGHT_RATIO = 0.22;
    private static final double SHUFFLE_PACKET_ROTATION_DEGREES = 7.0;
    private static final double SHUFFLE_STACK_CARD_OFFSET_X = 2.4;
    private static final double SHUFFLE_STACK_CARD_OFFSET_Y = 1.8;
    private static final double SHUFFLE_FAN_OFFSET_RATIO = 0.16;
    private static final double SHUFFLE_FAN_ROTATION_DEGREES = 4.5;
    private static final int SHUFFLE_PACKET_CARD_COUNT = 4;
    private static final double SHUFFLE_AURA_ALPHA = 0.26;
    // ~12 к/с
    private static final long AURA_INTERVAL_NANOS = 80_000_000L;
    private static final int MAX_CARD_COUNT = 3;
    private static final int IMAGE_CACHE_LIMIT = 12;
    private static final double DEAL_START_OFFSET_Y = 120.0;
    private static final double DEAL_START_ROTATION_OFFSET_DEGREES = 16.0;
    private static final double DEAL_START_SCALE = 0.66;
    private static final double FLIP_MIN_SCALE = 0.045;
    private static final double REVEAL_POP_SCALE_AMOUNT = 0.04;
    private static final double POSITION_LABEL_GAP_PIXELS = 10.0;
    private static final Color COVER_ACCENT = Color.web("#9b7bff");
    public static final String CANVAS_ID = "tarotCanvas";
    private final Canvas canvas = new Canvas(900, 700);
    private final AnimationTimer timer;
    private final List<Slot> slots = new ArrayList<>();
    private final Map<Integer, PositionLabel> positionLabels = new LinkedHashMap<>();
    private final Map<Long, Image> imageCache = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Image> eldest) {
            return size() > IMAGE_CACHE_LIMIT;
        }
    };
    private long backImageKey = -1L;
    private Image backImage;
    private TarotPhase phase = TarotPhase.EMPTY;
    private IntConsumer onCardClicked;
    private long generation;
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
    private Cursor magicCursor;
    private boolean isMagicCursorResolved;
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
        canvas.setCursor(Cursor.DEFAULT);
        canvas.setOnMouseMoved(this::handleMouseMoved);
        canvas.setOnMouseDragged(this::handleMouseDragged);
        canvas.setOnMouseExited(this::handleMouseExited);
        canvas.setOnMousePressed(this::handleMousePressed);
        canvas.setOnMouseReleased(this::handleMouseReleased);
        canvas.setOnMouseClicked(this::handleMouseClicked);
        getChildren().add(canvas);

        timer = new AnimationTimer() {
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
                    if (dealStartNanos == 0L) {
                        dealStartNanos = now;
                    }
                    dealElapsedSeconds = (now - dealStartNanos) / 1_000_000_000.0;
                    paintFrame();
                    lastPaintNanos = now;
                    if (dealElapsedSeconds >= dealEndSeconds) {
                        phase = TarotPhase.AWAITING_CHOICE;
                        dealElapsedSeconds = 0.0;
                        updatePointerTarget();
                        paintFrame();
                    }
                    return;
                }
                if (phase == TarotPhase.REVEALING) {
                    handleRevealingFrame(now, isFeedbackChanged);
                    return;
                }
                if (isFeedbackChanged || lastPaintNanos == 0L || now - lastPaintNanos >= AURA_INTERVAL_NANOS) {
                    if (lastPaintNanos != 0L) {
                        auraSeconds += (now - lastPaintNanos) / 1_000_000_000.0;
                    }
                    lastPaintNanos = now;
                    paintFrame();
                }
            }
        };
        sceneProperty().addListener((observable, oldScene, newScene) -> updateTimer());
    }

    // =====================================================================
    //  Публичный API
    // =====================================================================
    public void setOnCardClicked(IntConsumer onCardClicked) {
        this.onCardClicked = onCardClicked;
    }

    public TarotPhase phase() {
        return phase;
    }

    public int slotCount() {
        return slots.size();
    }

    public boolean isSlotRevealed(int slotIndex) {
        return slot(slotIndex).isRevealed();
    }

    public SlotRevealState slotState(int slotIndex) {
        return slot(slotIndex).revealState();
    }

    public Point2D slotCenter(int slotIndex) {
        Slot slot = slot(slotIndex);
        return new Point2D(slot.centerX(), slot.centerY());
    }

    public int hitTest(double pointX, double pointY) {
        return CardHitTester.topmostSlotIndex(slots, pointX, pointY);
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
        generation++;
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
        resetPointerInteraction();
        flipCompletion = null;
        isFlipCallbackNotified = true;
        shuffleCompletion = onShuffleFinished;
        paintFrame();
        updateTimer();
    }

    /**
     * Отменяет незавершённое перемешивание без вызова завершения.
     */
    public void cancelShuffle() {
        if (phase == TarotPhase.SHUFFLING) {
            clear();
        }
    }

    /**
     * Раскладывает 1–3 карты обложкой вверх; клики доступны после окончания раздачи.
     */
    public void dealFaceDown(int cardCount) {
        if (cardCount < 1 || cardCount > MAX_CARD_COUNT) {
            throw new IllegalArgumentException("В раскладе должно быть от 1 до " + MAX_CARD_COUNT + " карт");
        }
        generation++;
        clearPositionLabels();
        slots.clear();
        for (int slotIndex = 0; slotIndex < cardCount; slotIndex++) {
            slots.add(new Slot(slotIndex, COVER_ACCENT));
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
        dealEndSeconds = DEAL_STAGGER_SECONDS * (slots.size() - 1)
                + DEAL_DURATION_SECONDS
                + DEAL_FINISH_PADDING_SECONDS;
        revealingSlotIndex = -1;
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
        positionPositionLabel(positionLabel, slot);
    }

    /**
     * Убирает карты и подписи, возвращая на сцену закрытую колоду.
     */
    public void clear() {
        generation++;
        clearPositionLabels();
        slots.clear();
        phase = TarotPhase.EMPTY;
        revealingSlotIndex = -1;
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
        Cursor targetCursor = slotIndex >= 0 ? resolveMagicCursor() : Cursor.DEFAULT;
        if (!Objects.equals(canvas.getCursor(), targetCursor)) {
            canvas.setCursor(targetCursor);
        }
    }

    private Cursor resolveMagicCursor() {
        if (!isMagicCursorResolved) {
            magicCursor = MagicCursor.createCursor();
            if (magicCursor == null) {
                magicCursor = Cursor.HAND;
            }
            isMagicCursorResolved = true;
        }
        return magicCursor;
    }

    private boolean updateFeedbackFrame(long now) {
        double elapsedSeconds = lastFeedbackNanos == 0L
                ? 0.0
                : Math.min(FEEDBACK_MAX_FRAME_SECONDS, Math.max(0.0, (now - lastFeedbackNanos) / 1_000_000_000.0));
        lastFeedbackNanos = now;
        boolean isChanged = false;
        for (Slot slot : slots) {
            boolean isSlotInteractive = phase == TarotPhase.AWAITING_CHOICE && slot.isCovered();
            double targetHover = isSlotInteractive && slot.slotIndex() == hoveredSlotIndex ? 1.0 : 0.0;
            double targetPress = isSlotInteractive && slot.slotIndex() == pressedSlotIndex ? 1.0 : 0.0;
            double previousHover = slot.hoverProgress();
            double nextHover =
                    moveProgress(previousHover, targetHover, elapsedSeconds, HOVER_RISE_SECONDS, HOVER_FALL_SECONDS);
            double previousPress = slot.pressProgress();
            double nextPress =
                    moveProgress(previousPress, targetPress, elapsedSeconds, PRESS_RISE_SECONDS, PRESS_FALL_SECONDS);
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
        if (shuffleElapsedSeconds >= SHUFFLE_DURATION_SECONDS) {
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
        boolean isRevealAnimating = revealElapsedSeconds < REVEAL_DURATION_SECONDS || !isFlipCallbackNotified;
        if (isRevealAnimating
                || isFeedbackChanged
                || lastPaintNanos == 0L
                || now - lastPaintNanos >= AURA_INTERVAL_NANOS) {
            if (lastPaintNanos != 0L) {
                auraSeconds += (now - lastPaintNanos) / 1_000_000_000.0;
            }
            lastPaintNanos = now;
            paintFrame();
        }
        if (revealElapsedSeconds >= REVEAL_DURATION_SECONDS && !isFlipCallbackNotified) {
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
        // Слева оставляем место Оракулу, карты живут в оставшейся части окна
        double leftInset = Math.min(470.0, width * 0.44);
        double zoneWidth = Math.max(80.0, width - leftInset - 10.0);
        double zoneCenterX = leftInset + zoneWidth * 0.5;
        double availableHeight = Math.max(140.0, height - 64.0);
        double centerY = height * 0.47;

        int cardCount = slots.size();
        double cardWidth;
        if (cardCount == 1) {
            cardWidth = Math.min(zoneWidth * 0.72, availableHeight * 0.76 * CARD_ASPECT_RATIO);
            cardWidth = Math.max(90.0, Math.min(cardWidth, 330.0));
            slots.get(0).place(zoneCenterX, centerY, cardWidth, cardWidth / CARD_ASPECT_RATIO, -2.5, 1, 0.0);
        } else if (cardCount == 2) {
            cardWidth = Math.min((zoneWidth - 26.0) / 2.16, availableHeight * 0.72 * CARD_ASPECT_RATIO);
            cardWidth = Math.max(80.0, Math.min(cardWidth, 285.0));
            double cardHeight = cardWidth / CARD_ASPECT_RATIO;
            double cardStep = cardWidth * 0.56;
            double[] offsetsX = {-cardStep, cardStep};
            double[] rotations = {-4.5, 4.5};
            for (int slotIndex = 0; slotIndex < 2; slotIndex++) {
                slots
                    .get(slotIndex)
                    .place(
                            zoneCenterX + offsetsX[slotIndex],
                            centerY + 6.0,
                            cardWidth,
                            cardHeight,
                            rotations[slotIndex],
                            slotIndex + 1,
                            slotIndex * DEAL_STAGGER_SECONDS
                    );
            }
        } else {
            cardWidth = Math.min((zoneWidth - 14.0) / 2.84, availableHeight * 0.66 * CARD_ASPECT_RATIO);
            cardWidth = Math.max(74.0, Math.min(cardWidth, 208.0));
            double cardHeight = cardWidth / CARD_ASPECT_RATIO;
            double cardStep = cardWidth * 0.94;
            double[] offsetsX = {-cardStep, 0.0, cardStep};
            double[] offsetsY = {14.0, -10.0, 14.0};
            double[] rotations = {-7.0, 0.0, 7.0};
            int[] zOrders = {1, 3, 2};
            for (int slotIndex = 0; slotIndex < 3; slotIndex++) {
                slots
                    .get(slotIndex)
                    .place(
                            zoneCenterX + offsetsX[slotIndex],
                            centerY + offsetsY[slotIndex],
                            cardWidth,
                            cardHeight,
                            rotations[slotIndex],
                            zOrders[slotIndex],
                            slotIndex * DEAL_STAGGER_SECONDS
                    );
            }
        }
    }

    private void ensureImages() {
        for (Slot slot : slots) {
            if (!slot.hasCard()) {
                continue;
            }
            int pixelWidth = Math.max(8, (int) Math.round(slot.width() * SUPERSAMPLE_FACTOR));
            int pixelHeight = Math.max(8, (int) Math.round(slot.height() * SUPERSAMPLE_FACTOR));
            long imageKey = ((long) slot.card().id() << 42) | ((long) pixelWidth << 21) | pixelHeight;
            Image faceImage = imageCache.computeIfAbsent(imageKey, ignored -> TarotCardRenderer.render(
                    slot.card(),
                    pixelWidth,
                    pixelHeight
            ));
            slot.faceImage(faceImage);
        }
        int pixelWidth = Math.max(8, (int) Math.round(defaultDeckWidth() * SUPERSAMPLE_FACTOR));
        int pixelHeight = Math.max(8, (int) Math.round(defaultDeckWidth() / CARD_ASPECT_RATIO * SUPERSAMPLE_FACTOR));
        long imageKey = ((long) pixelWidth << 21) | pixelHeight;
        if (imageKey != backImageKey || backImage == null) {
            backImageKey = imageKey;
            backImage = TarotCardRenderer.renderBack(pixelWidth, pixelHeight);
        }
    }

    private double defaultDeckWidth() {
        double width = Math.max(1.0, canvas.getWidth());
        double height = Math.max(1.0, canvas.getHeight());
        double zoneWidth = Math.max(80.0, width - Math.min(470.0, width * 0.44) - 10.0);
        double availableHeight = Math.max(140.0, height - 64.0);
        double cardWidth = Math.min(zoneWidth * 0.5, availableHeight * 0.48 * CARD_ASPECT_RATIO);
        return Math.max(84.0, Math.min(cardWidth, 230.0));
    }

    private void layoutPositionLabels() {
        for (Map.Entry<Integer, PositionLabel> entry : positionLabels.entrySet()) {
            Slot slot = slots.get(entry.getKey());
            positionPositionLabel(entry.getValue(), slot);
        }
    }

    private void positionPositionLabel(PositionLabel positionLabel, Slot slot) {
        Label node = positionLabel.node();
        double rotationRadians = Math.toRadians(slot.rotationDegrees());
        double halfHeight = slot.height() * 0.5;
        double topCenterX = slot.centerX() + halfHeight * Math.sin(rotationRadians);
        double topCenterY = slot.centerY() - halfHeight * Math.cos(rotationRadians);
        node.applyCss();
        double labelWidth = node.prefWidth(-1);
        double labelHeight = node.prefHeight(labelWidth);
        if (labelWidth <= 0.0) {
            labelWidth = node.getWidth();
        }
        if (labelHeight <= 0.0) {
            labelHeight = node.getHeight();
        }
        node.resize(labelWidth, labelHeight);
        node.setLayoutX(topCenterX - labelWidth * 0.5);
        node.setLayoutY(topCenterY - POSITION_LABEL_GAP_PIXELS - labelHeight);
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
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.clearRect(0, 0, width, height);

        double leftInset = Math.min(470.0, width * 0.44);
        double zoneWidth = Math.max(80.0, width - leftInset - 10.0);
        double centerX = leftInset + zoneWidth * 0.5;
        double centerY = height * 0.47;
        double pulse;
        double auraAlpha;
        if (phase == TarotPhase.SHUFFLING) {
            double shuffleProgress = clamp(shuffleElapsedSeconds / SHUFFLE_DURATION_SECONDS);
            pulse = 0.65 + 0.35 * Math.sin(Math.PI * shuffleProgress);
            auraAlpha = SHUFFLE_AURA_ALPHA;
        } else if (phase == TarotPhase.DEALING) {
            pulse = Math.min(1.0, 0.35 + dealElapsedSeconds * 1.2);
            auraAlpha = 0.20;
        } else if (phase == TarotPhase.REVEALING) {
            pulse = 1.0;
            auraAlpha = 0.20;
        } else {
            pulse = 0.72 + 0.28 * Math.sin(auraSeconds * 0.55);
            auraAlpha = 0.16;
        }
        drawAura(graphics, centerX, centerY, Math.max(zoneWidth * 0.62, height * 0.42), Math.min(1.0, pulse), auraAlpha);

        if (phase == TarotPhase.SHUFFLING) {
            drawShuffleScene(graphics, centerX, centerY);
            return;
        }
        if (slots.isEmpty()) {
            drawDeck(graphics, centerX, centerY, defaultDeckWidth(), -3.0, 0.62, 0.5);
            return;
        }
        if (phase == TarotPhase.DEALING) {
            drawDeck(
                    graphics,
                    centerX,
                    centerY,
                    defaultDeckWidth(),
                    -3.0,
                    0.8,
                    0.38 * Math.max(0.0, 1.0 - dealElapsedSeconds / 0.35)
            );
        }

        List<Slot> orderedSlots = new ArrayList<>(slots);
        orderedSlots.sort(Comparator.comparingInt(Slot::zOrder).thenComparingInt(Slot::slotIndex));
        for (Slot slot : orderedSlots) {
            if (phase == TarotPhase.DEALING) {
                drawDealingSlot(graphics, slot, centerX, centerY);
            } else if (phase == TarotPhase.REVEALING && slot.slotIndex() == revealingSlotIndex) {
                drawRevealingSlot(graphics, slot);
            } else {
                drawSettledSlot(graphics, slot);
            }
        }
    }

    private void drawShuffleScene(GraphicsContext graphics, double centerX, double centerY) {
        if (backImage == null) {
            ensureImages();
        }
        if (backImage == null) {
            return;
        }
        double progress = clamp(shuffleElapsedSeconds / SHUFFLE_DURATION_SECONDS);
        double cardWidth = defaultDeckWidth() * SHUFFLE_PACKET_SCALE;
        double cardHeight = cardWidth / CARD_ASPECT_RATIO;
        double separation = cardWidth * SHUFFLE_PACKET_SEPARATION_RATIO;
        double arcHeight = cardHeight * SHUFFLE_ARC_HEIGHT_RATIO;
        double splitProgress = smoothStep(0.0, SHUFFLE_SPLIT_END_PROGRESS, progress);
        double gatherProgress = smoothStep(SHUFFLE_INTERLEAVE_END_PROGRESS, 1.0, progress);
        double interleaveProgress = clamp(
                (progress - SHUFFLE_SPLIT_END_PROGRESS) / (SHUFFLE_INTERLEAVE_END_PROGRESS - SHUFFLE_SPLIT_END_PROGRESS)
        );
        double interleaveStrength = Math.sin(Math.PI * interleaveProgress);
        double glowStrength = SHUFFLE_AURA_ALPHA + 0.62 * Math.sin(Math.PI * progress);

        for (int packetIndex = 0; packetIndex < 2; packetIndex++) {
            double stackDirection = packetIndex == 0 ? -1.0 : 1.0;
            double swapWave = Math.cos(interleaveProgress * Math.PI * 2.0 * SHUFFLE_SWAP_CYCLES);
            double crossingArc = Math.abs(Math.sin(interleaveProgress * Math.PI * 2.0 * SHUFFLE_SWAP_CYCLES));
            double packetOffsetX = stackDirection * separation * splitProgress * (1.0 - gatherProgress) * swapWave;
            double packetArcY = (packetIndex == 0 ? -arcHeight * crossingArc : arcHeight * 0.38 * crossingArc) * splitProgress * (1.0 - gatherProgress);
            double packetCenterX = centerX + packetOffsetX;
            double packetCenterY = centerY + packetArcY;
            double packetTilt = stackDirection * SHUFFLE_PACKET_ROTATION_DEGREES * splitProgress * (1.0 - gatherProgress) * (0.35
                    + 0.65 * Math.abs(swapWave));
            double packetGlow = glowStrength * (0.75 + 0.25 * (packetIndex == 0 ? 1.0 : -0.35));

            for (int layerIndex = 0; layerIndex < SHUFFLE_PACKET_CARD_COUNT; layerIndex++) {
                double stackOffsetX = layerIndex * SHUFFLE_STACK_CARD_OFFSET_X * stackDirection;
                double stackOffsetY = layerIndex * SHUFFLE_STACK_CARD_OFFSET_Y;
                double fanDirection = layerIndex % 2 == 0 ? -1.0 : 1.0;
                double fanOffsetX = fanDirection * cardWidth * SHUFFLE_FAN_OFFSET_RATIO * interleaveStrength * stackDirection * (1.0 - gatherProgress);
                double fanOffsetY = fanDirection * cardHeight * 0.045 * interleaveStrength * (1.0 - gatherProgress);
                double cardRotation = packetTilt
                        + stackDirection * SHUFFLE_FAN_ROTATION_DEGREES * interleaveStrength * fanDirection * (1.0 - gatherProgress)
                        + layerIndex * 0.9 * (1.0 - gatherProgress);
                double cardCenterX = packetCenterX + stackOffsetX + fanOffsetX;
                double cardCenterY = packetCenterY + stackOffsetY + fanOffsetY;
                double cardScale = SHUFFLE_PACKET_SCALE
                        + (1.0 - SHUFFLE_PACKET_SCALE) * (0.35 + 0.65 * splitProgress) * (1.0 - 0.35 * gatherProgress);
                drawCardShadow(
                        graphics,
                        cardCenterX,
                        cardCenterY,
                        cardWidth,
                        cardHeight,
                        0.55 + 0.35 * interleaveStrength
                );
                if (layerIndex == SHUFFLE_PACKET_CARD_COUNT - 1) {
                    drawCardGlow(graphics, cardCenterX, cardCenterY, cardWidth, cardHeight, COVER_ACCENT, packetGlow);
                }
                drawBackAt(graphics, cardCenterX, cardCenterY, cardWidth, cardHeight, cardRotation, cardScale);
            }
        }
    }

    private void drawBackAt(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double width,
            double height,
            double rotationDegrees,
            double scale
    ) {
        if (backImage == null) {
            return;
        }
        graphics.save();
        graphics.translate(centerX, centerY);
        graphics.rotate(rotationDegrees);
        graphics.scale(scale, scale);
        graphics.drawImage(backImage, -width * 0.5, -height * 0.5, width, height);
        graphics.restore();
    }

    private static double smoothStep(double edgeStart, double edgeEnd, double value) {
        if (edgeEnd <= edgeStart) {
            return value >= edgeEnd ? 1.0 : 0.0;
        }
        double normalized = clamp((value - edgeStart) / (edgeEnd - edgeStart));
        return normalized * normalized * (3.0 - 2.0 * normalized);
    }

    private void drawDealingSlot(GraphicsContext graphics, Slot slot, double deckCenterX, double deckCenterY) {
        double progress = clamp((dealElapsedSeconds - slot.delaySeconds()) / DEAL_DURATION_SECONDS);
        if (progress <= 0.0) {
            return;
        }
        double eased = 1.0 - Math.pow(1.0 - progress, 3.0);
        double startCenterX = deckCenterX;
        double startCenterY = deckCenterY + DEAL_START_OFFSET_Y;
        double startRotation = slot.rotationDegrees() - DEAL_START_ROTATION_OFFSET_DEGREES;

        double cardCenterX = startCenterX + (slot.centerX() - startCenterX) * eased;
        double cardCenterY = startCenterY + (slot.centerY() - startCenterY) * eased;
        double cardRotation = startRotation + (slot.rotationDegrees() - startRotation) * eased;
        double cardScale = DEAL_START_SCALE + (1.0 - DEAL_START_SCALE) * eased;
        double glowStrength = Math.min(1.0, (0.35 + progress * 0.65) * (1.0 - 0.35 * clamp((progress - 0.80) / 0.20)));

        drawCardShadow(
                graphics,
                cardCenterX,
                cardCenterY,
                slot.width() * cardScale,
                slot.height() * cardScale,
                Math.min(1.0, progress * 1.4)
        );
        drawCardGlow(
                graphics,
                cardCenterX,
                cardCenterY,
                slot.width() * cardScale,
                slot.height() * cardScale,
                slot.accent(),
                glowStrength
        );
        drawCardImage(graphics, cardCenterX, cardCenterY, cardRotation, cardScale, cardScale, slot, backImage);
    }

    private void drawRevealingSlot(GraphicsContext graphics, Slot slot) {
        double progress = clamp(revealElapsedSeconds / REVEAL_DURATION_SECONDS);
        double flipAngle = Math.PI * progress;
        boolean isFaceUp = flipAngle > Math.PI * 0.5;
        double flipScale = Math.max(FLIP_MIN_SCALE, Math.abs(Math.cos(flipAngle)));
        double popScale = 1.0 + REVEAL_POP_SCALE_AMOUNT * Math.sin(Math.PI * progress);
        double burst = Math.exp(-Math.pow((progress - 0.5) / 0.18, 2.0));
        double glowStrength = Math.min(1.3, 0.55 + 0.75 * burst);
        double cardCenterX = slot.centerX();
        double cardCenterY = slot.centerY();

        drawCardShadow(
                graphics,
                cardCenterX,
                cardCenterY,
                slot.width() * popScale,
                slot.height() * popScale,
                Math.min(1.0, 0.4 + progress * 0.6)
        );
        drawCardGlow(
                graphics,
                cardCenterX,
                cardCenterY,
                slot.width() * popScale,
                slot.height() * popScale,
                slot.accent(),
                glowStrength
        );
        Image cardImage = isFaceUp ? slot.faceImage() : backImage;
        drawCardImage(
                graphics,
                cardCenterX,
                cardCenterY,
                slot.rotationDegrees(),
                flipScale * popScale,
                popScale,
                slot,
                cardImage
        );
        if (progress > 0.45 && progress < 0.95) {
            drawSparkles(
                    graphics,
                    cardCenterX,
                    cardCenterY,
                    slot.width() * popScale,
                    slot.height() * popScale,
                    slot.accent(),
                    (progress - 0.45) / 0.5,
                    slot.slotIndex()
            );
        }
    }

    private void drawSettledSlot(GraphicsContext graphics, Slot slot) {
        boolean isRevealed = slot.isRevealed();
        Image cardImage = isRevealed ? slot.faceImage() : backImage;
        double hoverAmount = slot.isCovered() ? smoothStep(0.0, 1.0, slot.hoverProgress()) : 0.0;
        double pressAmount = slot.isCovered() ? smoothStep(0.0, 1.0, slot.pressProgress()) : 0.0;
        double liftPixels = HOVER_LIFT_PIXELS * hoverAmount - PRESS_SINK_PIXELS * pressAmount;
        double cardScale = 1.0 + HOVER_SCALE_AMOUNT * hoverAmount - PRESS_SCALE_AMOUNT * pressAmount;
        double twinkle = 0.55 + 0.35 * Math.sin(auraSeconds * 0.8 + slot.dealOrder() * 1.7);
        double glowStrength =
                twinkle + HOVER_GLOW_BOOST * hoverAmount - 0.12 * hoverAmount * twinkle
                + PRESS_GLOW_BOOST * pressAmount;
        double cardCenterX = slot.centerX();
        double cardCenterY = slot.centerY() - liftPixels;
        double cardWidth = slot.width() * cardScale;
        double cardHeight = slot.height() * cardScale;
        drawCardShadow(graphics, slot.centerX(), slot.centerY(), cardWidth, cardHeight, 1.0 - 0.08 * hoverAmount);
        drawCardGlow(graphics, cardCenterX, cardCenterY, cardWidth, cardHeight, slot.accent(), glowStrength);
        drawCardImage(graphics, cardCenterX, cardCenterY, slot.rotationDegrees(), cardScale, cardScale, slot, cardImage);
    }

    private void drawCardImage(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double rotationDegrees,
            double scaleX,
            double scaleY,
            Slot slot,
            Image image
    ) {
        if (image == null) {
            return;
        }
        graphics.save();
        graphics.translate(centerX, centerY);
        graphics.rotate(rotationDegrees);
        graphics.scale(scaleX, scaleY);
        graphics.drawImage(image, -slot.width() * 0.5, -slot.height() * 0.5, slot.width(), slot.height());
        graphics.restore();
    }

    private void drawAura(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double radius,
            double strength,
            double alphaMax
    ) {
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        centerX,
                        centerY,
                        radius,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.rgb(89, 224, 210, alphaMax * 0.55 * strength)),
                        new Stop(0.45, Color.rgb(110, 80, 210, alphaMax * 0.75 * strength)),
                        new Stop(0.78, Color.rgb(44, 24, 96, alphaMax * 0.45 * strength)),
                        new Stop(1.0, Color.rgb(10, 6, 24, 0.0))
                )
        );
        graphics.fillOval(centerX - radius, centerY - radius * 0.92, radius * 2, radius * 1.84);
    }

    private void drawDeck(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double cardWidth,
            double rotationDegrees,
            double alpha,
            double glowAlpha
    ) {
        if (backImage == null) {
            int pixelWidth = Math.max(8, (int) Math.round(defaultDeckWidth() * SUPERSAMPLE_FACTOR));
            int pixelHeight =
                    Math.max(8, (int) Math.round(defaultDeckWidth() / CARD_ASPECT_RATIO * SUPERSAMPLE_FACTOR));
            backImageKey = ((long) pixelWidth << 21) | pixelHeight;
            backImage = TarotCardRenderer.renderBack(pixelWidth, pixelHeight);
        }
        double cardHeight = cardWidth / CARD_ASPECT_RATIO;
        double previousAlpha = graphics.getGlobalAlpha();
        for (int layerIndex = 2; layerIndex >= 0; layerIndex--) {
            double offset = layerIndex * 5.0;
            double layerAlpha = alpha * (layerIndex == 0 ? 1.0 : 0.55);
            graphics.save();
            graphics.setGlobalAlpha(layerAlpha);
            graphics.translate(centerX + offset * 0.9, centerY + offset * 0.6);
            graphics.rotate(rotationDegrees + layerIndex * 1.2);
            if (layerIndex == 0) {
                drawCardGlow(graphics, 0, 0, cardWidth, cardHeight, COVER_ACCENT, glowAlpha);
            }
            graphics.drawImage(backImage, -cardWidth * 0.5, -cardHeight * 0.5, cardWidth, cardHeight);
            graphics.restore();
        }
        graphics.setGlobalAlpha(previousAlpha);
    }

    private static void drawCardShadow(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double width,
            double height,
            double alphaValue
    ) {
        graphics.setFill(Color.rgb(3, 1, 10, clamp(0.42 * alphaValue)));
        graphics.fillOval(centerX - width * 0.50, centerY + height * 0.36, width * 1.0, height * 0.24);
    }

    private static void drawCardGlow(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double width,
            double height,
            Color accent,
            double glowAlpha
    ) {
        if (glowAlpha <= 0.01) {
            return;
        }
        double radius = Math.max(width, height) * 0.86;
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        centerX,
                        centerY,
                        radius,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0.0, alpha(accent, 0.32 * glowAlpha)),
                        new Stop(0.42, alpha(accent, 0.16 * glowAlpha)),
                        new Stop(0.75, alpha(accent, 0.05 * glowAlpha)),
                        new Stop(1.0, alpha(accent, 0.0))
                )
        );
        graphics.fillOval(centerX - radius, centerY - radius * 0.95, radius * 2, radius * 1.9);
    }

    private static void drawSparkles(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double width,
            double height,
            Color accent,
            double progress,
            int cardOrder
    ) {
        double sparkleFade = Math.sin(Math.PI * clamp(progress));
        if (sparkleFade <= 0.02) {
            return;
        }
        int sparkleCount = 7;
        for (int sparkleIndex = 0; sparkleIndex < sparkleCount; sparkleIndex++) {
            double angle = (sparkleIndex * 51.4 + cardOrder * 37.0) * Math.PI / 180.0;
            double distance =
                    (0.58 + 0.18 * ((sparkleIndex * 7 + cardOrder) % 3)) * Math.max(width, height) * (0.72
                    + 0.28 * progress);
            double sparkX = centerX + Math.cos(angle) * distance * 0.82;
            double sparkY = centerY + Math.sin(angle) * distance;
            double sparkRadius = (2.0 + (sparkleIndex % 3) * 1.3) * (0.6 + 0.6 * sparkleFade);
            graphics.setFill(alpha(accent, 0.85 * sparkleFade));
            graphics.fillOval(sparkX - sparkRadius, sparkY - sparkRadius, sparkRadius * 2, sparkRadius * 2);
            if (sparkleIndex % 2 == 0) {
                graphics.setStroke(alpha(Color.web("#fff3d6"), 0.75 * sparkleFade));
                graphics.setLineWidth(1.2);
                double rayLength = sparkRadius * 3.0;
                graphics.strokeLine(sparkX - rayLength, sparkY, sparkX + rayLength, sparkY);
                graphics.strokeLine(sparkX, sparkY - rayLength, sparkX, sparkY + rayLength);
            }
        }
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

    private static Color alpha(Color color, double alphaValue) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0.0, Math.min(1.0, alphaValue)));
    }

    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}

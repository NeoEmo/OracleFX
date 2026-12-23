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
import javafx.scene.image.Image;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.AppPalette;
import org.fxstudy.oraclefx.ui.internal.CardHitTester;
import org.fxstudy.oraclefx.ui.internal.CardImageCache;
import org.fxstudy.oraclefx.ui.internal.CardSceneLayout;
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
    private static final double HOVER_GLOW_BOOST = 0.85;
    private static final double PRESS_GLOW_BOOST = 0.35;
    public static final double SHUFFLE_DURATION_SECONDS = TarotMotion.DEFAULT_SHUFFLE_DURATION_SECONDS;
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
    private static final int MAX_CARD_COUNT = 3;
    private static final double DEAL_START_OFFSET_Y = 120.0;
    private static final double DEAL_START_ROTATION_OFFSET_DEGREES = 16.0;
    private static final double DEAL_START_SCALE = 0.66;
    private static final double FLIP_MIN_SCALE = 0.045;
    private static final double FLIP_FACE_SWITCH_RATIO = 0.5;
    private static final double REVEAL_POP_SCALE_AMOUNT = 0.04;
    private static final int SHUFFLE_PACKET_COUNT = 2;
    private static final double AURA_CENTER_STOP = 0.0;
    private static final double AURA_MIDDLE_STOP = 0.45;
    private static final double AURA_OUTER_STOP = 0.78;
    private static final double AURA_EDGE_STOP = 1.0;
    private static final double AURA_CENTER_ALPHA = 0.55;
    private static final double AURA_MIDDLE_ALPHA = 0.75;
    private static final double AURA_OUTER_ALPHA = 0.45;
    private static final double SHUFFLE_PULSE_BASE = 0.65;
    private static final double SHUFFLE_PULSE_AMOUNT = 0.35;
    private static final double SHUFFLE_GLOW_SWING_ALPHA = 0.62;
    private static final double SHUFFLE_SECOND_PACKET_ARC_RATIO = 0.38;
    private static final double SHUFFLE_TILT_BASE = 0.35;
    private static final double SHUFFLE_TILT_SWAP_WEIGHT = 0.65;
    private static final double SHUFFLE_PACKET_GLOW_BASE = 0.75;
    private static final double SHUFFLE_PACKET_GLOW_SWING = 0.25;
    private static final double SHUFFLE_SECOND_PACKET_GLOW_BIAS = -0.35;
    private static final double SHUFFLE_FAN_OFFSET_Y_RATIO = 0.045;
    private static final double SHUFFLE_LAYER_ROTATION_DEGREES = 0.9;
    private static final double SHUFFLE_SCALE_SPLIT_BASE = 0.35;
    private static final double SHUFFLE_SCALE_SPLIT_RANGE = 0.65;
    private static final double SHUFFLE_SCALE_GATHER_SHRINK = 0.35;
    private static final double SHUFFLE_SHADOW_BASE_ALPHA = 0.55;
    private static final double SHUFFLE_SHADOW_SWING_ALPHA = 0.35;
    private static final double DEAL_EASE_POWER = 3.0;
    private static final double DEAL_AURA_PULSE_START = 0.35;
    private static final double DEAL_AURA_PULSE_RATE = 1.2;
    private static final double DEAL_AURA_ALPHA = 0.20;
    private static final double DEAL_DECK_ALPHA = 0.8;
    private static final double DEAL_DECK_GLOW_ALPHA = 0.38;
    private static final double DEAL_DECK_GLOW_FADE_SECONDS = 0.35;
    private static final double DEAL_GLOW_BASE = 0.35;
    private static final double DEAL_GLOW_SWING = 0.65;
    private static final double DEAL_GLOW_FADE_START = 0.80;
    private static final double DEAL_GLOW_FADE_RANGE = 0.20;
    private static final double DEAL_GLOW_FADE_STRENGTH = 0.35;
    private static final double DEAL_SHADOW_RAMP = 1.4;
    private static final double REVEAL_AURA_ALPHA = 0.20;
    private static final double REVEAL_BURST_CENTER = 0.5;
    private static final double REVEAL_BURST_WIDTH = 0.18;
    private static final double REVEAL_GLOW_BASE = 0.55;
    private static final double REVEAL_GLOW_SWING = 0.75;
    private static final double REVEAL_GLOW_MAX = 1.3;
    private static final double REVEAL_SHADOW_BASE = 0.4;
    private static final double REVEAL_SHADOW_RAMP = 0.6;
    private static final double REVEAL_SPARKLE_START = 0.45;
    private static final double REVEAL_SPARKLE_END = 0.95;
    private static final double REVEAL_SPARKLE_PROGRESS_SPAN = REVEAL_SPARKLE_END - REVEAL_SPARKLE_START;
    private static final double IDLE_PULSE_BASE = 0.72;
    private static final double IDLE_PULSE_AMOUNT = 0.28;
    private static final double IDLE_PULSE_SPEED = 0.55;
    private static final double IDLE_AURA_ALPHA = 0.16;
    private static final double EMPTY_DECK_ROTATION_DEGREES = -3.0;
    private static final double EMPTY_DECK_ALPHA = 0.62;
    private static final double EMPTY_DECK_GLOW_ALPHA = 0.5;
    private static final double SETTLED_TWINKLE_BASE = 0.55;
    private static final double SETTLED_TWINKLE_AMOUNT = 0.35;
    private static final double SETTLED_TWINKLE_SPEED = 0.8;
    private static final double SETTLED_TWINKLE_PHASE_STEP = 1.7;
    private static final double SETTLED_HOVER_TWINKLE_DAMPING = 0.12;
    private static final double SETTLED_SHADOW_HOVER_DAMPING = 0.08;
    private static final int DECK_LAYER_COUNT = 3;
    private static final double DECK_LAYER_OFFSET_PIXELS = 5.0;
    private static final double DECK_LAYER_OFFSET_X_RATIO = 0.9;
    private static final double DECK_LAYER_OFFSET_Y_RATIO = 0.6;
    private static final double DECK_LAYER_ROTATION_DEGREES = 1.2;
    private static final double DECK_NON_FRONT_LAYER_ALPHA = 0.55;
    private static final double SHADOW_MAX_ALPHA = 0.42;
    private static final double GLOW_MIN_ALPHA = 0.01;
    private static final double GLOW_CENTER_STOP = 0.0;
    private static final double GLOW_MIDDLE_STOP = 0.42;
    private static final double GLOW_OUTER_STOP = 0.75;
    private static final double GLOW_EDGE_STOP = 1.0;
    private static final double GLOW_CENTER_ALPHA = 0.32;
    private static final double GLOW_MIDDLE_ALPHA = 0.16;
    private static final double GLOW_OUTER_ALPHA = 0.05;
    private static final double GLOW_RADIUS_RATIO = 0.86;
    private static final double GLOW_VERTICAL_RADIUS_RATIO = 0.95;
    private static final double GLOW_FILL_HEIGHT_RATIO = 1.9;
    private static final int SPARKLE_COUNT = 7;
    private static final double SPARKLE_ANGLE_STEP_DEGREES = 51.4;
    private static final double SPARKLE_CARD_ORDER_ANGLE_STEP_DEGREES = 37.0;
    private static final int SPARKLE_VARIANT_STRIDE = 7;
    private static final double SPARKLE_INNER_DISTANCE_RATIO = 0.58;
    private static final double SPARKLE_DISTANCE_VARIATION_RATIO = 0.18;
    private static final int SPARKLE_DISTANCE_VARIANTS = 3;
    private static final double SPARKLE_DISTANCE_START = 0.72;
    private static final double SPARKLE_DISTANCE_GROWTH = 0.28;
    private static final double SPARKLE_HORIZONTAL_SQUEEZE = 0.82;
    private static final double SPARKLE_BASE_RADIUS = 2.0;
    private static final double SPARKLE_RADIUS_STEP = 1.3;
    private static final double SPARKLE_RADIUS_BASE_SCALE = 0.6;
    private static final double SPARKLE_RADIUS_FADE_SCALE = 0.6;
    private static final double SPARKLE_MIN_FADE = 0.02;
    private static final double SPARKLE_FILL_ALPHA = 0.85;
    private static final double SPARKLE_RAY_ALPHA = 0.75;
    private static final double SPARKLE_RAY_LINE_WIDTH = 1.2;
    private static final double SPARKLE_RAY_LENGTH_SCALE = 3.0;
    private static final Color SPARKLE_RAY_COLOR = Color.web("#fff3d6");
    private static final Color AURA_CYAN_COLOR = AppPalette.TEAL;
    private static final Color AURA_VIOLET_COLOR = Color.rgb(110, 80, 210);
    private static final Color AURA_DEEP_COLOR = Color.rgb(44, 24, 96);
    private static final Color AURA_EDGE_COLOR = Color.rgb(10, 6, 24);
    private static final Color SHADOW_COLOR = Color.rgb(3, 1, 10);
    private static final Color COVER_ACCENT = AppPalette.VIOLET;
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
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.clearRect(0, 0, width, height);

        CardSceneLayout layout = new CardSceneLayout(width, height);
        double centerX = layout.centerX();
        double centerY = layout.centerY();
        double pulse = switch (phase) {
            case SHUFFLING -> {
                double shuffleProgress = clamp(shuffleElapsedSeconds / motion.shuffleDurationSeconds());
                yield SHUFFLE_PULSE_BASE + SHUFFLE_PULSE_AMOUNT * Math.sin(Math.PI * shuffleProgress);
            }
            case DEALING -> Math.min(1.0, DEAL_AURA_PULSE_START + dealElapsedSeconds * DEAL_AURA_PULSE_RATE);
            case REVEALING -> 1.0;
            default -> IDLE_PULSE_BASE + IDLE_PULSE_AMOUNT * Math.sin(auraSeconds * IDLE_PULSE_SPEED);
        };
        double auraAlpha = switch (phase) {
            case SHUFFLING -> SHUFFLE_AURA_ALPHA;
            case DEALING -> DEAL_AURA_ALPHA;
            case REVEALING -> REVEAL_AURA_ALPHA;
            default -> IDLE_AURA_ALPHA;
        };
        drawAura(graphics, centerX, centerY, layout.auraRadius(), Math.min(1.0, pulse), auraAlpha);

        if (phase == TarotPhase.SHUFFLING) {
            drawShuffleScene(graphics, layout);
            return;
        }
        if (slots.isEmpty()) {
            drawDeck(
                    graphics,
                    centerX,
                    centerY,
                    layout.defaultDeckWidth(),
                    EMPTY_DECK_ROTATION_DEGREES,
                    EMPTY_DECK_ALPHA,
                    EMPTY_DECK_GLOW_ALPHA
            );
            return;
        }
        if (phase == TarotPhase.DEALING) {
            drawDeck(
                    graphics,
                    centerX,
                    centerY,
                    layout.defaultDeckWidth(),
                    EMPTY_DECK_ROTATION_DEGREES,
                    DEAL_DECK_ALPHA,
                    DEAL_DECK_GLOW_ALPHA * Math.max(0.0, 1.0 - dealElapsedSeconds / DEAL_DECK_GLOW_FADE_SECONDS)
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

    private void drawShuffleScene(GraphicsContext graphics, CardSceneLayout layout) {
        Image backImage = imageCache.backImage();
        if (backImage == null) {
            ensureImages();
            backImage = imageCache.backImage();
        }
        if (backImage == null) {
            return;
        }
        double centerX = layout.centerX();
        double centerY = layout.centerY();
        double progress = clamp(shuffleElapsedSeconds / motion.shuffleDurationSeconds());
        double cardWidth = layout.defaultDeckWidth() * SHUFFLE_PACKET_SCALE;
        double cardHeight = cardWidth / CardSceneLayout.CARD_ASPECT_RATIO;
        double separation = cardWidth * SHUFFLE_PACKET_SEPARATION_RATIO;
        double arcHeight = cardHeight * SHUFFLE_ARC_HEIGHT_RATIO;
        double splitProgress = smoothStep(0.0, SHUFFLE_SPLIT_END_PROGRESS, progress);
        double gatherProgress = smoothStep(SHUFFLE_INTERLEAVE_END_PROGRESS, 1.0, progress);
        double interleaveProgress = clamp(
                (progress - SHUFFLE_SPLIT_END_PROGRESS) / (SHUFFLE_INTERLEAVE_END_PROGRESS - SHUFFLE_SPLIT_END_PROGRESS)
        );
        double interleaveStrength = Math.sin(Math.PI * interleaveProgress);
        double glowStrength = SHUFFLE_AURA_ALPHA + SHUFFLE_GLOW_SWING_ALPHA * Math.sin(Math.PI * progress);

        double swapPhase = interleaveProgress * Math.PI * 2.0 * SHUFFLE_SWAP_CYCLES;
        for (int packetIndex = 0; packetIndex < SHUFFLE_PACKET_COUNT; packetIndex++) {
            double stackDirection = packetDirection(packetIndex);
            double swapWave = Math.cos(swapPhase);
            double crossingArc = Math.abs(Math.sin(swapPhase));
            double packetOffsetX = stackDirection * separation * splitProgress * (1.0 - gatherProgress) * swapWave;
            double packetArcY =
                    packetArcOffset(packetIndex, arcHeight, crossingArc) * splitProgress * (1.0 - gatherProgress);
            double packetCenterX = centerX + packetOffsetX;
            double packetCenterY = centerY + packetArcY;
            double packetTilt = stackDirection * SHUFFLE_PACKET_ROTATION_DEGREES * splitProgress * (1.0 - gatherProgress) * (SHUFFLE_TILT_BASE
                    + SHUFFLE_TILT_SWAP_WEIGHT * Math.abs(swapWave));
            double packetGlowStrength = computePacketGlowStrength(packetIndex, glowStrength);

            for (int layerIndex = 0; layerIndex < SHUFFLE_PACKET_CARD_COUNT; layerIndex++) {
                double stackOffsetX = layerIndex * SHUFFLE_STACK_CARD_OFFSET_X * stackDirection;
                double stackOffsetY = layerIndex * SHUFFLE_STACK_CARD_OFFSET_Y;
                double fanDirection = layerFanDirection(layerIndex);
                double fanOffsetX = fanDirection * cardWidth * SHUFFLE_FAN_OFFSET_RATIO * interleaveStrength * stackDirection * (1.0 - gatherProgress);
                double fanOffsetY =
                        fanDirection * cardHeight * SHUFFLE_FAN_OFFSET_Y_RATIO * interleaveStrength * (1.0 - gatherProgress);
                double cardRotation = packetTilt
                        + stackDirection * SHUFFLE_FAN_ROTATION_DEGREES * interleaveStrength * fanDirection * (1.0 - gatherProgress)
                        + layerIndex * SHUFFLE_LAYER_ROTATION_DEGREES * (1.0 - gatherProgress);
                double cardCenterX = packetCenterX + stackOffsetX + fanOffsetX;
                double cardCenterY = packetCenterY + stackOffsetY + fanOffsetY;
                double cardScale = SHUFFLE_PACKET_SCALE
                        + (1.0 - SHUFFLE_PACKET_SCALE) * (SHUFFLE_SCALE_SPLIT_BASE
                        + SHUFFLE_SCALE_SPLIT_RANGE * splitProgress) * (1.0 - SHUFFLE_SCALE_GATHER_SHRINK * gatherProgress);
                drawCardShadow(
                        graphics,
                        cardCenterX,
                        cardCenterY,
                        cardWidth,
                        cardHeight,
                        SHUFFLE_SHADOW_BASE_ALPHA + SHUFFLE_SHADOW_SWING_ALPHA * interleaveStrength
                );
                if (layerIndex == SHUFFLE_PACKET_CARD_COUNT - 1) {
                    drawCardGlow(
                            graphics,
                            cardCenterX,
                            cardCenterY,
                            cardWidth,
                            cardHeight,
                            COVER_ACCENT,
                            packetGlowStrength
                    );
                }
                drawBackAt(
                        graphics,
                        cardCenterX,
                        cardCenterY,
                        cardWidth,
                        cardHeight,
                        cardRotation,
                        cardScale,
                        backImage
                );
            }
        }
    }

    private static double packetDirection(int packetIndex) {
        return packetIndex == 0 ? -1.0 : 1.0;
    }

    private static double packetArcOffset(int packetIndex, double arcHeight, double crossingArc) {
        return packetIndex == 0 ? -arcHeight * crossingArc : arcHeight * SHUFFLE_SECOND_PACKET_ARC_RATIO * crossingArc;
    }

    private static double computePacketGlowStrength(int packetIndex, double glowStrength) {
        return glowStrength * (SHUFFLE_PACKET_GLOW_BASE
                + SHUFFLE_PACKET_GLOW_SWING * (packetIndex == 0 ? 1.0 : SHUFFLE_SECOND_PACKET_GLOW_BIAS));
    }

    private static double layerFanDirection(int layerIndex) {
        return layerIndex % 2 == 0 ? -1.0 : 1.0;
    }

    private void drawBackAt(
            GraphicsContext graphics,
            double centerX,
            double centerY,
            double width,
            double height,
            double rotationDegrees,
            double scale,
            Image backImage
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
        double progress = clamp((dealElapsedSeconds - slot.delaySeconds()) / motion.dealDurationSeconds());
        if (progress <= 0.0) {
            return;
        }
        double eased = 1.0 - Math.pow(1.0 - progress, DEAL_EASE_POWER);
        double startCenterX = deckCenterX;
        double startCenterY = deckCenterY + DEAL_START_OFFSET_Y;
        double startRotation = slot.rotationDegrees() - DEAL_START_ROTATION_OFFSET_DEGREES;

        double cardCenterX = startCenterX + (slot.centerX() - startCenterX) * eased;
        double cardCenterY = startCenterY + (slot.centerY() - startCenterY) * eased;
        double cardRotation = startRotation + (slot.rotationDegrees() - startRotation) * eased;
        double cardScale = DEAL_START_SCALE + (1.0 - DEAL_START_SCALE) * eased;
        double fadeProgress = clamp((progress - DEAL_GLOW_FADE_START) / DEAL_GLOW_FADE_RANGE);
        double glowStrength = Math.min(
                1.0,
                (DEAL_GLOW_BASE + progress * DEAL_GLOW_SWING) * (1.0 - DEAL_GLOW_FADE_STRENGTH * fadeProgress)
        );
        Point2D cardCenter = new Point2D(cardCenterX, cardCenterY);

        drawCardShadow(
                graphics,
                cardCenterX,
                cardCenterY,
                slot.width() * cardScale,
                slot.height() * cardScale,
                Math.min(1.0, progress * DEAL_SHADOW_RAMP)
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
        drawCardImage(graphics, cardCenter, cardRotation, cardScale, cardScale, slot, imageCache.backImage());
    }

    private void drawRevealingSlot(GraphicsContext graphics, Slot slot) {
        double progress = clamp(revealElapsedSeconds / motion.revealDurationSeconds());
        double flipAngle = Math.PI * progress;
        boolean isFaceUp = flipAngle > Math.PI * FLIP_FACE_SWITCH_RATIO;
        double flipScale = Math.max(FLIP_MIN_SCALE, Math.abs(Math.cos(flipAngle)));
        double popScale = 1.0 + REVEAL_POP_SCALE_AMOUNT * Math.sin(Math.PI * progress);
        double burst = Math.exp(-Math.pow((progress - REVEAL_BURST_CENTER) / REVEAL_BURST_WIDTH, 2.0));
        double glowStrength = Math.min(REVEAL_GLOW_MAX, REVEAL_GLOW_BASE + REVEAL_GLOW_SWING * burst);
        double cardCenterX = slot.centerX();
        double cardCenterY = slot.centerY();

        drawCardShadow(
                graphics,
                cardCenterX,
                cardCenterY,
                slot.width() * popScale,
                slot.height() * popScale,
                Math.min(1.0, REVEAL_SHADOW_BASE + progress * REVEAL_SHADOW_RAMP)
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
        Image cardImage = isFaceUp ? slot.faceImage() : imageCache.backImage();
        drawCardImage(
                graphics,
                new Point2D(cardCenterX, cardCenterY),
                slot.rotationDegrees(),
                flipScale * popScale,
                popScale,
                slot,
                cardImage
        );
        if (progress > REVEAL_SPARKLE_START && progress < REVEAL_SPARKLE_END) {
            drawSparkles(
                    graphics,
                    cardCenterX,
                    cardCenterY,
                    slot.width() * popScale,
                    slot.height() * popScale,
                    slot.accent(),
                    (progress - REVEAL_SPARKLE_START) / REVEAL_SPARKLE_PROGRESS_SPAN,
                    slot.slotIndex()
            );
        }
    }

    private void drawSettledSlot(GraphicsContext graphics, Slot slot) {
        boolean isRevealed = slot.isRevealed();
        Image cardImage = isRevealed ? slot.faceImage() : imageCache.backImage();
        double hoverAmount = slot.hoverAmount();
        double pressAmount = slot.pressAmount();
        double cardScale = slot.visualScale();
        double twinkle = SETTLED_TWINKLE_BASE
                + SETTLED_TWINKLE_AMOUNT * Math.sin(
                        auraSeconds * SETTLED_TWINKLE_SPEED + slot.dealOrder() * SETTLED_TWINKLE_PHASE_STEP
        );
        double glowStrength = twinkle + HOVER_GLOW_BOOST * hoverAmount - SETTLED_HOVER_TWINKLE_DAMPING * hoverAmount * twinkle
                + PRESS_GLOW_BOOST * pressAmount;
        double cardCenterX = slot.visualCenterX();
        double cardCenterY = slot.visualCenterY();
        double cardWidth = slot.width() * cardScale;
        double cardHeight = slot.height() * cardScale;
        drawCardShadow(
                graphics,
                slot.centerX(),
                slot.centerY(),
                cardWidth,
                cardHeight,
                1.0 - SETTLED_SHADOW_HOVER_DAMPING * hoverAmount
        );
        drawCardGlow(graphics, cardCenterX, cardCenterY, cardWidth, cardHeight, slot.accent(), glowStrength);
        drawCardImage(
                graphics,
                new Point2D(cardCenterX, cardCenterY),
                slot.rotationDegrees(),
                cardScale,
                cardScale,
                slot,
                cardImage
        );
    }

    private void drawCardImage(
            GraphicsContext graphics,
            Point2D center,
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
        graphics.translate(center.getX(), center.getY());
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
                        new Stop(AURA_CENTER_STOP, alpha(AURA_CYAN_COLOR, alphaMax * AURA_CENTER_ALPHA * strength)),
                        new Stop(AURA_MIDDLE_STOP, alpha(AURA_VIOLET_COLOR, alphaMax * AURA_MIDDLE_ALPHA * strength)),
                        new Stop(AURA_OUTER_STOP, alpha(AURA_DEEP_COLOR, alphaMax * AURA_OUTER_ALPHA * strength)),
                        new Stop(AURA_EDGE_STOP, alpha(AURA_EDGE_COLOR, 0.0))
                )
        );
        double verticalScale = CardSceneLayout.AURA_VERTICAL_SCALE;
        graphics.fillOval(centerX - radius, centerY - radius * verticalScale, radius * 2, radius * 2 * verticalScale);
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
        Image backImage = imageCache.ensureBackImage(currentLayout());
        double cardHeight = cardWidth / CardSceneLayout.CARD_ASPECT_RATIO;
        double previousAlpha = graphics.getGlobalAlpha();
        for (int layerIndex = DECK_LAYER_COUNT - 1; layerIndex >= 0; layerIndex--) {
            double offset = layerIndex * DECK_LAYER_OFFSET_PIXELS;
            double layerAlpha = alpha * (layerIndex == 0 ? 1.0 : DECK_NON_FRONT_LAYER_ALPHA);
            graphics.save();
            graphics.setGlobalAlpha(layerAlpha);
            graphics.translate(
                    centerX + offset * DECK_LAYER_OFFSET_X_RATIO,
                    centerY + offset * DECK_LAYER_OFFSET_Y_RATIO
            );
            graphics.rotate(rotationDegrees + layerIndex * DECK_LAYER_ROTATION_DEGREES);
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
        graphics.setFill(alpha(SHADOW_COLOR, SHADOW_MAX_ALPHA * alphaValue));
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
        if (glowAlpha <= GLOW_MIN_ALPHA) {
            return;
        }
        double radius = Math.max(width, height) * GLOW_RADIUS_RATIO;
        graphics.setFill(
                new RadialGradient(
                        0,
                        0,
                        centerX,
                        centerY,
                        radius,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(GLOW_CENTER_STOP, alpha(accent, GLOW_CENTER_ALPHA * glowAlpha)),
                        new Stop(GLOW_MIDDLE_STOP, alpha(accent, GLOW_MIDDLE_ALPHA * glowAlpha)),
                        new Stop(GLOW_OUTER_STOP, alpha(accent, GLOW_OUTER_ALPHA * glowAlpha)),
                        new Stop(GLOW_EDGE_STOP, alpha(accent, 0.0))
                )
        );
        graphics.fillOval(
                centerX - radius,
                centerY - radius * GLOW_VERTICAL_RADIUS_RATIO,
                radius * 2,
                radius * GLOW_FILL_HEIGHT_RATIO
        );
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
        if (sparkleFade <= SPARKLE_MIN_FADE) {
            return;
        }
        for (int sparkleIndex = 0; sparkleIndex < SPARKLE_COUNT; sparkleIndex++) {
            double angle = (sparkleIndex * SPARKLE_ANGLE_STEP_DEGREES
                    + cardOrder * SPARKLE_CARD_ORDER_ANGLE_STEP_DEGREES) * Math.PI / 180.0;
            int distanceVariant = (sparkleIndex * SPARKLE_VARIANT_STRIDE + cardOrder) % SPARKLE_DISTANCE_VARIANTS;
            double distance = (SPARKLE_INNER_DISTANCE_RATIO + SPARKLE_DISTANCE_VARIATION_RATIO * distanceVariant) * Math.max(
                    width,
                    height
            ) * (SPARKLE_DISTANCE_START + SPARKLE_DISTANCE_GROWTH * progress);
            double sparkX = centerX + Math.cos(angle) * distance * SPARKLE_HORIZONTAL_SQUEEZE;
            double sparkY = centerY + Math.sin(angle) * distance;
            double sparkRadius = (SPARKLE_BASE_RADIUS
                    + (sparkleIndex % SPARKLE_DISTANCE_VARIANTS) * SPARKLE_RADIUS_STEP) * (SPARKLE_RADIUS_BASE_SCALE
                    + SPARKLE_RADIUS_FADE_SCALE * sparkleFade);
            graphics.setFill(alpha(accent, SPARKLE_FILL_ALPHA * sparkleFade));
            graphics.fillOval(sparkX - sparkRadius, sparkY - sparkRadius, sparkRadius * 2, sparkRadius * 2);
            if (sparkleIndex % 2 == 0) {
                graphics.setStroke(alpha(SPARKLE_RAY_COLOR, SPARKLE_RAY_ALPHA * sparkleFade));
                graphics.setLineWidth(SPARKLE_RAY_LINE_WIDTH);
                double rayLength = sparkRadius * SPARKLE_RAY_LENGTH_SCALE;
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
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.clamp(alphaValue, 0.0, 1.0));
    }

    private static double clamp(double value) {
        return Math.clamp(value, 0.0, 1.0);
    }
}

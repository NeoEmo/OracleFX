package org.fxstudy.oraclefx.ui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntConsumer;
import javafx.animation.AnimationTimer;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import org.fxstudy.oraclefx.logic.model.card.Card;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.AppPalette;
import org.fxstudy.oraclefx.ui.internal.CardImageCache;
import org.fxstudy.oraclefx.ui.internal.CardPointerInteraction;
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
    private final CardPointerInteraction pointerInteraction = new CardPointerInteraction(canvas);
    private final TarotMotion motion = TarotMotion.defaults();
    private final CardImageCache imageCache = new CardImageCache();
    private final AnimationTimer timer;
    private InterfaceLanguage language = InterfaceLanguage.RU;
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
    private int revealingSlotIndex = -1;
    private Runnable flipCompletion;
    private Runnable shuffleCompletion;
    private boolean isFlipCallbackNotified = true;
    private boolean isRunning;
    private boolean particlesEnabled = true;
    private boolean cardAnimationsEnabled = true;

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
                boolean isFeedbackChanged = pointerInteraction.updateFeedbackFrame(now, phase, slots, motion);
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
        if (!cardAnimationsEnabled) {
            finishDealImmediately();
            return;
        }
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
            pointerInteraction.updatePointerTarget(phase, slots);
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

    public InterfaceLanguage language() {
        return language;
    }

    /**
     * Включает или отключает декоративные искры-блёстки при перевороте карт.
     * Аура, свечение, тени и основные анимации сцены остаются.
     */
    public void setParticlesEnabled(boolean particlesEnabled) {
        if (this.particlesEnabled == particlesEnabled) {
            return;
        }
        this.particlesEnabled = particlesEnabled;
        paintFrame();
    }

    public boolean isParticlesEnabled() {
        return particlesEnabled;
    }

    /**
     * Включает или отключает анимации раздачи, перемешивания и переворота
     * карт. При отключении эти фазы сразу переходят в конечное состояние,
     * сохраняя колбэки, фазы и звуковое сопровождение.
     */
    public void setCardAnimationsEnabled(boolean cardAnimationsEnabled) {
        if (this.cardAnimationsEnabled == cardAnimationsEnabled) {
            return;
        }
        this.cardAnimationsEnabled = cardAnimationsEnabled;
        if (cardAnimationsEnabled) {
            paintFrame();
            return;
        }
        switch (phase) {
            case SHUFFLING -> finishShuffleImmediately();
            case DEALING -> finishDealImmediately();
            case REVEALING -> finishRevealFlipImmediately();
            default -> paintFrame();
        }
    }

    public boolean isCardAnimationsEnabled() {
        return cardAnimationsEnabled;
    }

    /**
     * Переключает язык подписей на лицах карт без сброса расклада и анимаций:
     * перерисовывает видимые изображения лиц и сохраняет состояние сцены.
     */
    public void setLanguage(InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        if (this.language == language) {
            return;
        }
        this.language = language;
        imageCache.setLanguage(language);
        if (!slots.isEmpty()) {
            ensureImages();
            layoutPositionLabels();
        }
        paintFrame();
    }

    /**
     * Обновляет текст уже показанной подписи позиции, сохраняя её анимацию.
     */
    public void updatePositionLabel(int slotIndex, String text) {
        Objects.requireNonNull(text, "text");
        PositionLabel positionLabel = positionLabels.get(slotIndex);
        if (positionLabel == null) {
            return;
        }
        positionLabel.setText(text);
        if (slotIndex >= 0 && slotIndex < slots.size()) {
            positionLabel.positionAbove(slots.get(slotIndex));
        }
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

    /**
     * Границы слота с учётом его поворота в локальных координатах сцены карт.
     */
    public Bounds slotBounds(int slotIndex) {
        Slot slot = slot(slotIndex);
        double halfWidth = slot.width() * 0.5;
        double halfHeight = slot.height() * 0.5;
        double angleRadians = Math.toRadians(slot.rotationDegrees());
        double cosine = Math.abs(Math.cos(angleRadians));
        double sine = Math.abs(Math.sin(angleRadians));
        double extentX = cosine * halfWidth + sine * halfHeight;
        double extentY = sine * halfWidth + cosine * halfHeight;
        return new BoundingBox(slot.centerX() - extentX, slot.centerY() - extentY, extentX * 2.0, extentY * 2.0);
    }

    /**
     * Границы слота в координатах сцены главного окна для привязки магических кнопок.
     */
    public Bounds slotBoundsInScene(int slotIndex) {
        Bounds localBounds = slotBounds(slotIndex);
        if (getScene() == null) {
            return localBounds;
        }
        Bounds sceneBounds = localToScene(localBounds);
        return sceneBounds == null ? localBounds : sceneBounds;
    }

    /**
     * Выбирает закрытую карту тем же сценарием, что и клик мышью по обложке:
     * доступно только в фазе ожидания выбора для ещё не раскрытого слота.
     */
    public boolean selectCoveredSlot(int slotIndex) {
        if (phase != TarotPhase.AWAITING_CHOICE || slotIndex < 0 || slotIndex >= slots.size()) {
            return false;
        }
        if (!slots.get(slotIndex).isCovered()) {
            return false;
        }
        pointerInteraction.reset();
        beginCoveredCardSelection(slotIndex);
        return true;
    }

    public int hitTest(double pointX, double pointY) {
        return pointerInteraction.hitTest(slots, pointX, pointY);
    }

    public int hoveredSlotIndex() {
        return pointerInteraction.hoveredSlotIndex();
    }

    public int pressedSlotIndex() {
        return pointerInteraction.pressedSlotIndex();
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
        shuffleStartNanos = 0L;
        shuffleElapsedSeconds = 0.0;
        revealStartNanos = 0L;
        lastPaintNanos = 0L;
        pointerInteraction.resetFeedbackClock();
        auraSeconds = 0.0;
        revealingSlotIndex = -1;
        nextDealSoundSlotIndex = 0;
        pointerInteraction.reset();
        flipCompletion = null;
        isFlipCallbackNotified = true;
        shuffleCompletion = onShuffleFinished;
        if (!cardAnimationsEnabled) {
            finishShuffleImmediately();
            return;
        }
        phase = TarotPhase.SHUFFLING;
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
        pointerInteraction.resetFeedbackClock();
        dealElapsedSeconds = 0.0;
        revealElapsedSeconds = 0.0;
        shuffleElapsedSeconds = 0.0;
        auraSeconds = 0.0;
        dealEndSeconds = motion.dealTotalSeconds(slots.size());
        revealingSlotIndex = -1;
        nextDealSoundSlotIndex = 0;
        pointerInteraction.reset();
        flipCompletion = null;
        shuffleCompletion = null;
        isFlipCallbackNotified = true;

        if (!cardAnimationsEnabled) {
            finishDealImmediately();
            return;
        }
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
        if (!cardAnimationsEnabled) {
            finishRevealFlipImmediately();
            return;
        }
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
        pointerInteraction.updatePointerTarget(phase, slots);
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
        pointerInteraction.resetFeedbackClock();
        dealElapsedSeconds = 0.0;
        revealElapsedSeconds = 0.0;
        shuffleElapsedSeconds = 0.0;
        auraSeconds = 0.0;
        pointerInteraction.reset();
        paintFrame();
        updateTimer();
    }

    // =====================================================================
    //  Взаимодействие с мышью
    // =====================================================================
    private void handleMouseMoved(MouseEvent event) {
        pointerInteraction.handleMouseMoved(event, phase, slots);
    }

    private void handleMouseDragged(MouseEvent event) {
        pointerInteraction.handleMouseDragged(event, phase, slots);
    }

    private void handleMouseExited(MouseEvent event) {
        pointerInteraction.handleMouseExited();
    }

    private void handleMousePressed(MouseEvent event) {
        pointerInteraction.handleMousePressed(event, phase, slots);
    }

    private void handleMouseReleased(MouseEvent event) {
        pointerInteraction.handleMouseReleased(event, phase, slots);
    }

    private void handleMouseClicked(MouseEvent event) {
        pointerInteraction.handleMouseClicked(event, phase, slots, this::handleCoveredCardClick);
    }

    private void handleCoveredCardClick(int hitIndex) {
        beginCoveredCardSelection(hitIndex);
    }

    private void beginCoveredCardSelection(int hitIndex) {
        phase = TarotPhase.REVEALING;
        revealingSlotIndex = hitIndex;
        revealStartNanos = 0L;
        revealElapsedSeconds = 0.0;
        flipCompletion = null;
        isFlipCallbackNotified = true;
        updateTimer();
        if (onCardClicked != null) {
            onCardClicked.accept(hitIndex);
        }
    }

    private void handleShufflingFrame(long now) {
        if (shuffleStartNanos == 0L) {
            shuffleStartNanos = now;
        }
        shuffleElapsedSeconds = (now - shuffleStartNanos) / 1_000_000_000.0;
        lastPaintNanos = now;
        if (!cardAnimationsEnabled || shuffleElapsedSeconds >= motion.shuffleDurationSeconds()) {
            finishShuffleImmediately();
            return;
        }
        paintFrame();
    }

    private void finishShuffleImmediately() {
        Runnable completion = shuffleCompletion;
        shuffleCompletion = null;
        shuffleStartNanos = 0L;
        shuffleElapsedSeconds = 0.0;
        phase = TarotPhase.EMPTY;
        pointerInteraction.reset();
        paintFrame();
        if (completion != null) {
            completion.run();
        }
        updateTimer();
    }

    private void finishDealImmediately() {
        dealElapsedSeconds = dealEndSeconds;
        notifyDealtSlots();
        phase = TarotPhase.AWAITING_CHOICE;
        dealElapsedSeconds = 0.0;
        pointerInteraction.updatePointerTarget(phase, slots);
        paintFrame();
        updateTimer();
    }

    private void finishRevealFlipImmediately() {
        if (revealingSlotIndex < 0) {
            return;
        }
        revealElapsedSeconds = motion.revealDurationSeconds();
        notifyFlipCompletionIfNeeded();
        paintFrame();
        updateTimer();
    }

    private void notifyFlipCompletionIfNeeded() {
        if (isFlipCallbackNotified) {
            return;
        }
        isFlipCallbackNotified = true;
        Runnable callback = flipCompletion;
        flipCompletion = null;
        if (callback != null) {
            callback.run();
        }
    }

    private void handleRevealingFrame(long now, boolean isFeedbackChanged) {
        if (revealingSlotIndex < 0) {
            return;
        }
        if (!cardAnimationsEnabled) {
            revealElapsedSeconds = motion.revealDurationSeconds();
            notifyFlipCompletionIfNeeded();
            paintWhenDue(now, isFeedbackChanged);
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
            notifyFlipCompletionIfNeeded();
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
                revealingSlotIndex,
                particlesEnabled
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

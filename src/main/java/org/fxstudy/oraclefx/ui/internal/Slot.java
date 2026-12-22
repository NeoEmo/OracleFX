package org.fxstudy.oraclefx.ui.internal;

import java.util.Objects;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.logic.model.card.Card;

/**
 * Слот одной карты на сцене расклада: положение, размер, поворот, состояние
 * раскрытия и изображение лица после назначения карты.
 */
public final class Slot {
    private static final double HOVER_LIFT_PIXELS = 6.0;
    private static final double HOVER_SCALE_AMOUNT = 0.035;
    private static final double PRESS_SINK_PIXELS = 2.6;
    private static final double PRESS_SCALE_AMOUNT = 0.028;
    private final int slotIndex;
    private Card card;
    private Color accent;
    private Image faceImage;
    private SlotRevealState revealState = SlotRevealState.COVERED;
    private double centerX;
    private double centerY;
    private double width;
    private double height;
    private double rotationDegrees;
    private double delaySeconds;
    private double hoverProgress;
    private double pressProgress;
    private int zOrder;

    public Slot(int slotIndex, Color accent) {
        if (slotIndex < 0) {
            throw new IllegalArgumentException("Индекс слота не может быть отрицательным: " + slotIndex);
        }
        this.slotIndex = slotIndex;
        this.accent = Objects.requireNonNull(accent, "accent");
    }

    public int slotIndex() {
        return slotIndex;
    }

    public int dealOrder() {
        return slotIndex;
    }

    public boolean hasCard() {
        return card != null;
    }

    public Card card() {
        if (card == null) {
            throw new IllegalStateException("Слот " + slotIndex + " ещё не содержит карту");
        }
        return card;
    }

    /**
     * Назначает вытянутую карту слоту и переводит его в состояние переворота.
     */
    public void assignCard(Card card, Color accent) {
        this.card = Objects.requireNonNull(card, "card");
        this.accent = Objects.requireNonNull(accent, "accent");
        this.revealState = SlotRevealState.REVEALING;
    }

    public void markRevealed() {
        if (revealState != SlotRevealState.REVEALING) {
            throw new IllegalStateException("Слот " + slotIndex + " не находится в перевороте");
        }
        revealState = SlotRevealState.REVEALED;
    }

    public SlotRevealState revealState() {
        return revealState;
    }

    public boolean isCovered() {
        return revealState == SlotRevealState.COVERED;
    }

    public boolean isRevealed() {
        return revealState == SlotRevealState.REVEALED;
    }

    public Color accent() {
        return accent;
    }

    public Image faceImage() {
        return faceImage;
    }

    public void faceImage(Image faceImage) {
        this.faceImage = faceImage;
    }

    public double centerX() {
        return centerX;
    }

    public double centerY() {
        return centerY;
    }

    public double width() {
        return width;
    }

    public double height() {
        return height;
    }

    public double rotationDegrees() {
        return rotationDegrees;
    }

    public double delaySeconds() {
        return delaySeconds;
    }

    public int zOrder() {
        return zOrder;
    }

    public double hoverProgress() {
        return hoverProgress;
    }

    /**
     * Плавно сглаженная доля hover-отклика; у раскрытой карты отклик отсутствует.
     */
    public double hoverAmount() {
        return isCovered() ? smoothStep(hoverProgress) : 0.0;
    }

    public void setHoverProgress(double hoverProgress) {
        this.hoverProgress = hoverProgress;
    }

    public double pressProgress() {
        return pressProgress;
    }

    /**
     * Плавно сглаженная доля press-отклика; у раскрытой карты отклик отсутствует.
     */
    public double pressAmount() {
        return isCovered() ? smoothStep(pressProgress) : 0.0;
    }

    public void setPressProgress(double pressProgress) {
        this.pressProgress = pressProgress;
    }

    /**
     * Визуальный масштаб карты с учётом текущего hover/press-отклика.
     */
    public double visualScale() {
        return 1.0 + HOVER_SCALE_AMOUNT * hoverAmount() - PRESS_SCALE_AMOUNT * pressAmount();
    }

    /**
     * Визуальное смещение центра карты по вертикали: подъём при наведении и
     * короткое погружение при нажатии.
     */
    public double visualCenterY() {
        return centerY - HOVER_LIFT_PIXELS * hoverAmount() + PRESS_SINK_PIXELS * pressAmount();
    }

    /**
     * Визуальный центр карты по горизонтали совпадает с базовым.
     */
    public double visualCenterX() {
        return centerX;
    }

    public void place(
            double centerX,
            double centerY,
            double width,
            double height,
            double rotationDegrees,
            int zOrder,
            double delaySeconds
    ) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.width = width;
        this.height = height;
        this.rotationDegrees = rotationDegrees;
        this.zOrder = zOrder;
        this.delaySeconds = delaySeconds;
    }

    private static double smoothStep(double progress) {
        double clamped = Math.max(0.0, Math.min(1.0, progress));
        return clamped * clamped * (3.0 - 2.0 * clamped);
    }
}

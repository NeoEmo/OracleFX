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

    public void setHoverProgress(double hoverProgress) {
        this.hoverProgress = hoverProgress;
    }

    public double pressProgress() {
        return pressProgress;
    }

    public void setPressProgress(double pressProgress) {
        this.pressProgress = pressProgress;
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
}

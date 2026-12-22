package org.fxstudy.oraclefx.ui.internal;

import java.util.Objects;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.logic.model.card.Card;

/**
 * Слот одной карты на сцене расклада: положение, размер, поворот и изображение лицевой стороны.
 */
public final class Slot {
    private final Card card;
    private final int dealOrder;
    private final Color accent;
    private Image faceImage;
    private double centerX;
    private double centerY;
    private double width;
    private double height;
    private double rotationDegrees;
    private double delaySeconds;
    private int zOrder;

    public Slot(Card card, int dealOrder, Color accent) {
        this.card = Objects.requireNonNull(card, "card");
        this.dealOrder = dealOrder;
        this.accent = Objects.requireNonNull(accent, "accent");
    }

    public Card card() {
        return card;
    }

    public int dealOrder() {
        return dealOrder;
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

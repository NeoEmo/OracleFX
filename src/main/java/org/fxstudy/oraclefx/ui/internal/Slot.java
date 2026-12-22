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
    private final int order;
    private final Color accent;
    private Image face;
    private double cx;
    private double cy;
    private double w;
    private double h;
    private double rot;
    private double delay;
    private int z;

    public Slot(Card card, int order, Color accent) {
        this.card = Objects.requireNonNull(card, "card");
        this.order = order;
        this.accent = Objects.requireNonNull(accent, "accent");
    }

    public Card card() {
        return card;
    }

    public int order() {
        return order;
    }

    public Color accent() {
        return accent;
    }

    public Image face() {
        return face;
    }

    public void face(Image face) {
        this.face = face;
    }

    public double cx() {
        return cx;
    }

    public double cy() {
        return cy;
    }

    public double w() {
        return w;
    }

    public double h() {
        return h;
    }

    public double rot() {
        return rot;
    }

    public double delay() {
        return delay;
    }

    public int z() {
        return z;
    }

    public void place(double cx, double cy, double w, double h, double rot, int z, double delay) {
        this.cx = cx;
        this.cy = cy;
        this.w = w;
        this.h = h;
        this.rot = rot;
        this.z = z;
        this.delay = delay;
    }
}

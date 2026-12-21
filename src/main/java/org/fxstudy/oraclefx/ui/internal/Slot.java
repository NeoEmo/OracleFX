package org.fxstudy.oraclefx.ui.internal;

import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.logic.model.Card;

/**
 * Слот одной карты на сцене расклада: положение, размер, поворот и изображение лицевой стороны.
 */
public final class Slot {
	public final Card card;
	public final Color accent;
	public final int order;
	public Image face;
	public double cx;
	public double cy;
	public double w;
	public double h;
	public double rot;
	public double delay;
	public int z;

	public Slot(Card card, int order, Color accent) {
		this.card = card;
		this.order = order;
		this.accent = accent;
	}
}

package org.fxstudy.oraclefx.ui.internal;

import javafx.scene.paint.Color;

/**
 * Палитра придворной карты: кожа, глаза, губы, волосы, борода и украшения.
 */
public record CourtColors(
		Color skin,
		Color iris,
		Color lips,
		Color hair,
		Color beard,
		Color earring,
		Color crownJewel
) {}

package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.paint.Color;

/**
 * Палитра придворной карты: кожа, глаза, губы, волосы, борода и украшения.
 */
@Deprecated(forRemoval = true)
public record CourtColors(
        Color skinColor,
        Color irisColor,
        Color lipsColor,
        Color hairColor,
        Color beardColor,
        Color earringColor,
        Color crownJewelColor
) {}

package org.fxstudy.oraclefx.ui.internal.magic;

import java.util.Objects;
import javafx.geometry.Point2D;

/**
 * Отрисованный в текущем кадре магический значок: слот, центр, символ клавиши
 * и масштаб относительно базового размера.
 */
record MagicButtonVisual(int slotIndex, Point2D center, String symbol, boolean pressed, double scale) {
    MagicButtonVisual {
        Objects.requireNonNull(center, "center");
        Objects.requireNonNull(symbol, "symbol");
        if (scale <= 0.0) {
            throw new IllegalArgumentException("Масштаб магической кнопки должен быть положительным: " + scale);
        }
    }
}

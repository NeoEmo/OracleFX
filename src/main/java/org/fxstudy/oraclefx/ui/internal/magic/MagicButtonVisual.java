package org.fxstudy.oraclefx.ui.internal.magic;

import java.util.Objects;
import javafx.geometry.Point2D;

/**
 * Отрисованный в текущем кадре магический значок: слот, центр и символ клавиши.
 */
record MagicButtonVisual(int slotIndex, Point2D center, String symbol, boolean pressed) {
    MagicButtonVisual {
        Objects.requireNonNull(center, "center");
        Objects.requireNonNull(symbol, "symbol");
    }
}

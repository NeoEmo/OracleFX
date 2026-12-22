package org.fxstudy.oraclefx.ui.internal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Проверяет попадание точки в слот карты с учётом поворота и базовых размеров,
 * а также выбирает видимый верхний слот по z-порядку.
 */
public final class CardHitTester {
    private CardHitTester() {
    }

    public static boolean contains(Slot slot, double pointX, double pointY) {
        double offsetX = pointX - slot.centerX();
        double offsetY = pointY - slot.centerY();
        double rotationRadians = Math.toRadians(slot.rotationDegrees());
        double cosine = Math.cos(rotationRadians);
        double sine = Math.sin(rotationRadians);
        double localX = offsetX * cosine + offsetY * sine;
        double localY = -offsetX * sine + offsetY * cosine;
        return Math.abs(localX) <= slot.width() * 0.5 && Math.abs(localY) <= slot.height() * 0.5;
    }

    /**
     * Возвращает индекс верхнего слота под точкой или -1, если точка вне карт.
     * Проверяется базовое положение и размер слота, без визуального подъёма при наведении.
     */
    public static int topmostSlotIndex(List<Slot> slots, double pointX, double pointY) {
        List<Slot> orderedSlots = new ArrayList<>(slots);
        orderedSlots.sort(Comparator.comparingInt(Slot::zOrder).thenComparingInt(Slot::slotIndex).reversed());
        for (Slot slot : orderedSlots) {
            if (contains(slot, pointX, pointY)) {
                return slot.slotIndex();
            }
        }
        return -1;
    }
}

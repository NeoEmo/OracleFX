package org.fxstudy.oraclefx.ui.internal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Проверяет попадание точки в слот карты с учётом поворота, текущего
 * визуального масштаба и смещения (hover-подъём и press-погружение), а также
 * выбирает видимый верхний слот по z-порядку.
 */
public final class CardHitTester {
    private CardHitTester() {
    }

    /**
     * Проверяет попадание в видимую геометрию слота.
     */
    public static boolean contains(Slot slot, double pointX, double pointY) {
        return containsGeometry(
                slot,
                slot.visualCenterX(),
                slot.visualCenterY(),
                slot.width() * slot.visualScale(),
                slot.height() * slot.visualScale(),
                pointX,
                pointY
        );
    }

    /**
     * Возвращает индекс верхнего слота под точкой или -1, если точка вне карт.
     * Проверяется видимая геометрия слота с учётом текущего отклика наведения и
     * нажатия.
     */
    public static int topmostSlotIndex(List<Slot> slots, double pointX, double pointY) {
        return topmostSlotIndex(slots, pointX, pointY, -1);
    }

    /**
     * Возвращает индекс верхнего слота под точкой; для удерживаемого слота
     * ({@code stickySlotIndex}) дополнительно принимается его базовый контур,
     * чтобы карта не теряла наведение и нажатие при подъёме или сжатии у края.
     */
    public static int topmostSlotIndex(List<Slot> slots, double pointX, double pointY, int stickySlotIndex) {
        List<Slot> orderedSlots = new ArrayList<>(slots);
        orderedSlots.sort(Comparator.comparingInt(Slot::zOrder).thenComparingInt(Slot::slotIndex).reversed());
        for (Slot slot : orderedSlots) {
            boolean isHit = slot.slotIndex() == stickySlotIndex
                    ? containsBaseGeometry(slot, pointX, pointY) || contains(slot, pointX, pointY)
                    : contains(slot, pointX, pointY);
            if (isHit) {
                return slot.slotIndex();
            }
        }
        return -1;
    }

    private static boolean containsBaseGeometry(Slot slot, double pointX, double pointY) {
        return containsGeometry(slot, slot.centerX(), slot.centerY(), slot.width(), slot.height(), pointX, pointY);
    }

    private static boolean containsGeometry(
            Slot slot,
            double centerX,
            double centerY,
            double width,
            double height,
            double pointX,
            double pointY
    ) {
        double offsetX = pointX - centerX;
        double offsetY = pointY - centerY;
        double rotationRadians = Math.toRadians(slot.rotationDegrees());
        double cosine = Math.cos(rotationRadians);
        double sine = Math.sin(rotationRadians);
        double localX = offsetX * cosine + offsetY * sine;
        double localY = -offsetX * sine + offsetY * cosine;
        return Math.abs(localX) <= width * 0.5 && Math.abs(localY) <= height * 0.5;
    }
}

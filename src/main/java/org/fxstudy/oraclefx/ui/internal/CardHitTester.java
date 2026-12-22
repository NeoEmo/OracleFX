package org.fxstudy.oraclefx.ui.internal;

/**
 * Проверяет попадание точки в слот карты с учётом поворота и базовых размеров.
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
}

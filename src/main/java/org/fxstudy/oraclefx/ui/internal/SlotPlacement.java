package org.fxstudy.oraclefx.ui.internal;

/**
 * Геометрия размещения одного слота на карточной сцене.
 */
public record SlotPlacement(
        int slotIndex,
        double centerX,
        double centerY,
        double width,
        double height,
        double rotationDegrees,
        int zOrder,
        double delaySeconds
) {}

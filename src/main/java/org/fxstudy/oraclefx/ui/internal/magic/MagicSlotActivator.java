package org.fxstudy.oraclefx.ui.internal.magic;

/**
 * Активирует текущую цель магического слота по её позиционному индексу.
 */
@FunctionalInterface
public interface MagicSlotActivator {
    boolean activateMagicSlot(int slotIndex);
}

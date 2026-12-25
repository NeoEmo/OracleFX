package org.fxstudy.oraclefx.controller;

import org.fxstudy.oraclefx.logic.model.spread.SpreadSession;

/**
 * Незавершённое раскрытие вытянутой карты: контекст барьера переворота и
 * печати названия, который переживает перепечатывание имени при смене языка.
 */
record PendingCardReveal(
        SpreadSession session,
        long sessionGeneration,
        int slotIndex,
        int positionIndex,
        RevealCoordinator revealCoordinator
) {}

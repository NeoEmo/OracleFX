package org.fxstudy.oraclefx.logic.model.card;

/**
 * Карта таро из колоды: старший или младший аркан.
 */
public sealed interface Card permits MajorArcana, MinorArcana {
    /**
     * Идентификатор карты в фикстурах (0–77), общий для всех данных гадания.
     */
    int id();
}

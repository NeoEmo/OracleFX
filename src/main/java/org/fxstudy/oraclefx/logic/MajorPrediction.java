package org.fxstudy.oraclefx.logic;

/**
 * Предсказание для одной карты колоды старших арканов: энергия дня и совет.
 */
public record MajorPrediction(int id, String energy, String action) {}

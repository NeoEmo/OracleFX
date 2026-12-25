package org.fxstudy.oraclefx.logic.model.prediction;

/**
 * Согласованная пара «энергия дня + совет» одного варианта предсказания
 * старшего аркана.
 */
public record MajorPredictionVariant(String energy, String action) {}

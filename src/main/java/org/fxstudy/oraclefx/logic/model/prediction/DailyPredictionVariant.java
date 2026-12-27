package org.fxstudy.oraclefx.logic.model.prediction;

/**
 * Согласованный вариант дневного предсказания: пять смысловых секций без
 * служебных префиксов; заголовки секций локализуются отдельно.
 */
public record DailyPredictionVariant(
        String energy,
        String attention,
        String advice,
        String possibilities,
        String lesson
) {}

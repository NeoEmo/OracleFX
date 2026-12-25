package org.fxstudy.oraclefx.controller;

import org.fxstudy.oraclefx.logic.model.prediction.SpreadPosition;

/**
 * Выбранная реплика Оракула: вид, позиция расклада при необходимости и
 * индекс сохранённого варианта текста.
 */
record SpeechPart(SpeechKind kind, SpreadPosition position, int variantIndex) {}

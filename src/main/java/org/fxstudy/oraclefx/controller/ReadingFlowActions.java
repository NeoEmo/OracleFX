package org.fxstudy.oraclefx.controller;

import org.fxstudy.oraclefx.logic.model.deck.DeckKind;

/**
 * Обновления интерфейса, которые сценарий гадания запрашивает у контроллера.
 */
interface ReadingFlowActions {
    void refreshDeckCounter(DeckKind activeDeck);

    void clearQuestionInput();

    void refreshQuestionPrompt();
}

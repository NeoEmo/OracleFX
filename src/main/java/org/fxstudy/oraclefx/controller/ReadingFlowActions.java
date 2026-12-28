package org.fxstudy.oraclefx.controller;

import org.fxstudy.oraclefx.logic.model.deck.DeckKind;

/**
 * Обновления интерфейса, которые сценарий гадания запрашивает у контроллера.
 */
interface ReadingFlowActions {
    void refreshDeckCounter(DeckKind activeDeck);

    /**
     * Активная колода изменилась при запуске гадания или вопросе: интерфейс
     * обновляет счётчик и сохраняет новый выбор в настройках приложения.
     */
    void onActiveDeckChanged(DeckKind activeDeck);

    void clearQuestionInput();

    void refreshQuestionPrompt();

    /**
     * Обновляет доступность действий копирования и экспорта текущего
     * завершённого гадания.
     */
    void refreshReadingExportAvailability();
}

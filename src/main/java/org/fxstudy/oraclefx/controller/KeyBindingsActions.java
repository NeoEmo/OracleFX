package org.fxstudy.oraclefx.controller;

import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;

/**
 * Изменения раскладки клавиш, которые вкладка «Управление» сообщает контроллеру.
 */
interface KeyBindingsActions {
    void onKeyBindingsChanged(KeyBindings keyBindings);
}

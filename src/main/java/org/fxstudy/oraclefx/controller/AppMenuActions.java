package org.fxstudy.oraclefx.controller;

import org.fxstudy.oraclefx.logic.service.link.ExternalLink;

/**
 * Действия, которые выпадающее меню приложения сообщает контроллеру.
 */
interface AppMenuActions {
    void onSettingsRequested();

    void onHistoryRequested();

    void onExitRequested();

    void onLinkSelected(ExternalLink link);
}

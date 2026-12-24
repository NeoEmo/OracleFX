package org.fxstudy.oraclefx.controller;

import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;

/**
 * Действия, которые меню настроек сообщает контроллеру.
 */
interface SettingsMenuActions {
    void onLanguageSelected(InterfaceLanguage selectedLanguage);

    void onMusicThemeSelected(MusicTheme selectedTheme);

    void onMusicVolumeChanged(double volumePercent);

    void onSfxVolumeChanged(double volumePercent);

    void onMuteToggleRequested();

    void onLinkSelected(ExternalLink link);
}

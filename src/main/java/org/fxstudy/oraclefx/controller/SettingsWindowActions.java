package org.fxstudy.oraclefx.controller;

import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;
import org.fxstudy.oraclefx.logic.service.settings.ReadingButtonBinding;
import org.fxstudy.oraclefx.logic.service.settings.WindowMode;

/**
 * Действия, которые окно настроек сообщает контроллеру.
 */
interface SettingsWindowActions extends KeyBindingsActions {
    void onLanguageSelected(InterfaceLanguage selectedLanguage);

    void onMusicThemeSelected(MusicTheme selectedTheme);

    void onMusicVolumeChanged(double volumePercent);

    void onSfxVolumeChanged(double volumePercent);

    void onMuteToggleRequested();

    void onOracleSpeechToggleRequested();

    void onParticlesToggleRequested();

    void onCardAnimationsToggleRequested();

    void onSmoothScrollToggleRequested();

    void onMagicButtonsToggleRequested();

    void onMagicButtonsSizeChanged(double sizePercent);

    void onOracleAnimationsToggleRequested();

    void onMagicButtonFloatToggleRequested();

    void onInteractiveObjectsToggleRequested();

    void onBackgroundEventsToggleRequested();

    void onOracleVariantSelected(OracleVariant selectedVariant);

    void onWindowModeSelected(WindowMode selectedMode);

    void onTypingSpeedChanged(double frameMillis);

    void onReadingButtonBindingChanged(int slotIndex, ReadingButtonBinding binding);

    void onUserNameChanged(String userName);

    void onClearHistoryRequested();

    void onExitRequested();
}

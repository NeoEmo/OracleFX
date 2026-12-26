package org.fxstudy.oraclefx.controller;

/**
 * Вкладки окна настроек в порядке отображения слева направо.
 */
public enum SettingsTab {
    SOUND("sound"),
    GRAPHICS("graphics"),
    CONTROLS("controls"),
    APPLICATION("application"),;
    private final String code;

    SettingsTab(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}

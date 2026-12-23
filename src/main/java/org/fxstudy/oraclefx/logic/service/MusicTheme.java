package org.fxstudy.oraclefx.logic.service;

/**
 * Музыкальная тема приложения. Коды используются для хранения в настройках.
 */
public enum MusicTheme {
    NOCTURNAL_RITUAL("nocturnal-ritual"),
    FORTUNE_TELLERS_CHAMBER("fortune-tellers-chamber"),;
    private final String code;

    MusicTheme(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    /**
     * Восстанавливает тему по сохранённому коду; неизвестное значение откатывается к первой теме.
     */
    public static MusicTheme fromCode(String storedCode) {
        if (storedCode == null) {
            return NOCTURNAL_RITUAL;
        }
        String normalizedCode = storedCode.trim();
        for (MusicTheme theme : values()) {
            if (theme.code.equalsIgnoreCase(normalizedCode)) {
                return theme;
            }
        }
        return NOCTURNAL_RITUAL;
    }
}

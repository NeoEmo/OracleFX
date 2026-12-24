package org.fxstudy.oraclefx.logic.service.settings;

/**
 * Музыкальная тема приложения. Коды используются для хранения в настройках.
 */
public enum MusicTheme {
    NOCTURNAL_RITUAL("nocturnal-ritual", "music.theme.nocturnalRitual"),
    FORTUNE_TELLERS_CHAMBER("fortune-tellers-chamber", "music.theme.fortuneTellersChamber"),;
    private final String code;
    private final String messageKey;

    MusicTheme(String code, String messageKey) {
        this.code = code;
        this.messageKey = messageKey;
    }

    public String code() {
        return code;
    }

    public String messageKey() {
        return messageKey;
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

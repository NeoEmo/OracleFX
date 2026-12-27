package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.Objects;

/**
 * Стабильный идентификатор гадания в реестре и настройках привязок кнопок.
 */
public enum ReadingId {
    DAILY("daily", "reading.daily.name", "reading.daily.short"),
    THREE_CARD("three_card", "reading.threeCard.name", "reading.threeCard.short"),
    YES_NO("yes_no", "reading.yesNo.name", "reading.yesNo.short"),;
    private final String code;
    private final String nameMessageKey;
    private final String shortNameMessageKey;

    ReadingId(String code, String nameMessageKey, String shortNameMessageKey) {
        this.code = code;
        this.nameMessageKey = nameMessageKey;
        this.shortNameMessageKey = shortNameMessageKey;
    }

    public String code() {
        return code;
    }

    public String nameMessageKey() {
        return nameMessageKey;
    }

    public String shortNameMessageKey() {
        return shortNameMessageKey;
    }

    /**
     * Ищет гадание по сохранённому коду без учёта регистра и пробелов по краям.
     */
    public static ReadingId fromCode(String storedCode) {
        Objects.requireNonNull(storedCode, "storedCode");
        String normalizedCode = storedCode.trim();
        for (ReadingId readingId : values()) {
            if (readingId.code.equalsIgnoreCase(normalizedCode)) {
                return readingId;
            }
        }
        throw new IllegalArgumentException("Неизвестный код гадания: " + storedCode);
    }
}

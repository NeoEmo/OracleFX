package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.Objects;

/**
 * Позиция карты в гадании «Да или Нет» по порядку кликов: первая карта — «Да»,
 * вторая — «Нет», третья — «Рекомендация». Заменяет «магические» целочисленные
 * индексы позиций доменным типом.
 */
public enum YesNoPosition {
    YES(0),
    NO(1),
    RECOMMENDATION(2),;
    public static final int COUNT = 3;
    private final int index;

    YesNoPosition(int index) {
        this.index = index;
    }

    public int index() {
        return index;
    }

    public static YesNoPosition fromIndex(int positionIndex) {
        for (YesNoPosition position : values()) {
            if (position.index == positionIndex) {
                return position;
            }
        }
        throw new IllegalArgumentException("Неизвестная позиция «Да или Нет»: " + positionIndex);
    }

    public String label(YesNoLabels labels) {
        Objects.requireNonNull(labels, "labels");
        return switch (this) {
            case YES -> labels.yesLabel();
            case NO -> labels.noLabel();
            case RECOMMENDATION -> labels.recommendation();
        };
    }
}

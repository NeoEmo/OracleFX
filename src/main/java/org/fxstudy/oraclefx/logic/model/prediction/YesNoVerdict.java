package org.fxstudy.oraclefx.logic.model.prediction;

import java.util.Objects;

/**
 * Итоговый класс гадания «Да или Нет», вычисляемый по сумме полярностей трёх карт.
 */
public enum YesNoVerdict {
    YES("yes"),
    PROBABLY_YES("probably_yes"),
    UNCLEAR("unclear"),
    PROBABLY_NO("probably_no"),
    NO("no"),;
    public static final int PROBABLY_YES_SUM = 1;
    public static final int UNCLEAR_SUM = 0;
    public static final int PROBABLY_NO_SUM = -1;
    public static final int STRONG_YES_SUM = 2;
    public static final int STRONG_NO_SUM = -2;
    private final String code;

    YesNoVerdict(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    /**
     * Относит сумму полярностей трёх карт к одному из пяти классов итога.
     */
    public static YesNoVerdict fromPolaritySum(int polaritySum) {
        if (polaritySum >= STRONG_YES_SUM) {
            return YES;
        }
        if (polaritySum == PROBABLY_YES_SUM) {
            return PROBABLY_YES;
        }
        if (polaritySum == UNCLEAR_SUM) {
            return UNCLEAR;
        }
        if (polaritySum == PROBABLY_NO_SUM) {
            return PROBABLY_NO;
        }
        return NO;
    }

    public static YesNoVerdict fromCode(String code) {
        Objects.requireNonNull(code, "code");
        String normalized = code.trim();
        for (YesNoVerdict verdict : values()) {
            if (verdict.code.equalsIgnoreCase(normalized)) {
                return verdict;
            }
        }
        throw new IllegalArgumentException("Неизвестный класс итога «Да или Нет»: " + code);
    }
}

package org.fxstudy.oraclefx.engine.sdk;

import java.util.List;
import java.util.Objects;

/**
 * Ошибка валидации описания колоды или гадания. Содержит полный список
 * найденных нарушений контракта.
 */
public final class DescriptorValidationException extends IllegalArgumentException {
    private final List<String> errors;

    DescriptorValidationException(List<String> errors) {
        super(formatMessage(errors));
        this.errors = List.copyOf(errors);
    }

    public List<String> errors() {
        return errors;
    }

    private static String formatMessage(List<String> errors) {
        Objects.requireNonNull(errors, "errors");
        return "Некорректное описание: " + String.join("; ", errors);
    }
}

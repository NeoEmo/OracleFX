package org.fxstudy.oraclefx.logic.service.settings;

import java.util.Objects;
import java.util.Optional;

/**
 * Правила пользовательского имени: имя обязательно, обрезается по краям и
 * содержит от 1 до 32 символов.
 */
public final class UserName {
    public static final int MAX_LENGTH = 32;
    public static final int MIN_LENGTH = 1;

    private UserName() {
    }

    public static String normalize(String value) {
        Objects.requireNonNull(value, "userName");
        String trimmed = value.strip();
        if (trimmed.length() < MIN_LENGTH || trimmed.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "Имя пользователя должно содержать от " + MIN_LENGTH + " до " + MAX_LENGTH + " символов после обрезки пробелов"
            );
        }
        return trimmed;
    }

    public static Optional<String> normalizeOptional(Optional<String> value) {
        Objects.requireNonNull(value, "userName");
        return value.map(UserName::normalize);
    }
}

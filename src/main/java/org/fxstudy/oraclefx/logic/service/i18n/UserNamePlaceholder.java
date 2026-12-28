package org.fxstudy.oraclefx.logic.service.i18n;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Подстановка плейсхолдера {@code {name}} в локализованные шаблоны.
 * Если имя не задано, плейсхолдер и соседние с ним знаки препинания аккуратно
 * удаляются в начале и в середине предложения без видимых артефактов.
 */
public final class UserNamePlaceholder {
    public static final String PLACEHOLDER = "{name}";
    private static final Pattern LEADING_PLACEHOLDER = Pattern.compile("^\\s*\\{name\\}\\s*[,;:—–-]?\\s*");
    private static final Pattern MID_SENTENCE_PLACEHOLDER = Pattern.compile("\\s*[,;:—–-]?\\s*\\{name\\}");
    private static final Pattern SPACE_BEFORE_PUNCTUATION = Pattern.compile("\\s+([,.;:!?…])");
    private static final Pattern REPEATED_SPACES = Pattern.compile("\\s{2,}");

    private UserNamePlaceholder() {
    }

    public static String apply(String template, Optional<String> userName) {
        Objects.requireNonNull(template, "template");
        Objects.requireNonNull(userName, "userName");
        if (!template.contains(PLACEHOLDER)) {
            return template;
        }
        if (userName.isPresent()) {
            return template.replace(PLACEHOLDER, userName.get());
        }
        boolean leadingPlaceholder = template.stripLeading().startsWith(PLACEHOLDER);
        String withoutName = leadingPlaceholder
                ? LEADING_PLACEHOLDER.matcher(template).replaceFirst("")
                : MID_SENTENCE_PLACEHOLDER.matcher(template).replaceAll("");
        withoutName = withoutName.replace(PLACEHOLDER, "");
        withoutName = SPACE_BEFORE_PUNCTUATION.matcher(withoutName).replaceAll("$1");
        withoutName = REPEATED_SPACES.matcher(withoutName).replaceAll(" ").strip();
        if (leadingPlaceholder && !withoutName.isEmpty()) {
            withoutName = Character.toUpperCase(withoutName.charAt(0)) + withoutName.substring(1);
        }
        return withoutName;
    }
}

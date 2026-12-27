package org.fxstudy.oraclefx.logic.service.i18n;

import java.util.Objects;
import java.util.Optional;

/**
 * Подстановка плейсхолдера {@code {name}} в локализованные шаблоны.
 * Если имя не задано, плейсхолдер аккуратно удаляется без видимых артефактов.
 */
public final class UserNamePlaceholder {
    public static final String PLACEHOLDER = "{name}";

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
        String withoutName = template.replace(PLACEHOLDER, "").stripLeading();
        while (!withoutName.isEmpty() && ",;:—–-".indexOf(withoutName.charAt(0)) >= 0) {
            withoutName = withoutName.substring(1).stripLeading();
        }
        withoutName = withoutName.replaceAll("\\s{2,}", " ");
        if (template.startsWith(PLACEHOLDER) && !withoutName.isEmpty()) {
            withoutName = Character.toUpperCase(withoutName.charAt(0)) + withoutName.substring(1);
        }
        return withoutName;
    }
}

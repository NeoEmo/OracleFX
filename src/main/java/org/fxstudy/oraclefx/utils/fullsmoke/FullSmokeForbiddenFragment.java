package org.fxstudy.oraclefx.utils.fullsmoke;

import java.util.Objects;

/**
 * Запрещённый к попаданию в лог фрагмент пользовательских данных: метка для
 * понятного сообщения об ошибке и само значение (в сообщение не выводится).
 */
public record FullSmokeForbiddenFragment(String label, String value) {
    public FullSmokeForbiddenFragment {
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(value, "value");
    }
}

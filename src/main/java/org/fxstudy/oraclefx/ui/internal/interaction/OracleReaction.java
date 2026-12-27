package org.fxstudy.oraclefx.ui.internal.interaction;

import java.util.Objects;
import org.fxstudy.oraclefx.logic.service.i18n.OracleInteractionSubject;

/**
 * Выбранная реакция объекта сцены: объект и индекс локализованного варианта.
 */
public record OracleReaction(OracleInteractionSubject subject, int variantIndex) {
    public OracleReaction {
        Objects.requireNonNull(subject, "subject");
        if (variantIndex < 0) {
            throw new IllegalArgumentException("Индекс варианта реакции не может быть отрицательным: " + variantIndex);
        }
    }
}

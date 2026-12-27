package org.fxstudy.oraclefx.logic.service.content;

import java.nio.file.Path;
import org.fxstudy.oraclefx.logic.model.prediction.YesNoContent;
import org.fxstudy.oraclefx.logic.service.content.internal.H2YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;

/**
 * Репозиторий контента «Да или Нет». Скрывает способ хранения от
 * потребителей: сервис гаданий работает только с валидированным
 * локализованным глоссарием.
 */
public interface YesNoContentRepository {
    String FILE_OVERRIDE_PROPERTY = "oraclefx.content.file";

    YesNoContent content(InterfaceLanguage language);

    default void initialize() {
        content(InterfaceLanguage.RU);
    }

    static YesNoContentRepository applicationDefaults() {
        return new H2YesNoContentRepository(H2YesNoContentRepository.defaultDatabaseFile());
    }

    static YesNoContentRepository embedded(Path databaseFile) {
        return new H2YesNoContentRepository(databaseFile);
    }

    static Path defaultDatabaseFile() {
        return H2YesNoContentRepository.defaultDatabaseFile();
    }
}

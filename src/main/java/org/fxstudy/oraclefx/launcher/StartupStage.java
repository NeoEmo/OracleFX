package org.fxstudy.oraclefx.launcher;

import java.util.List;

/**
 * Этапы подготовки запуска в порядке выполнения: настройки и язык,
 * каталоги контента, история гаданий, шрифты и курсоры, кеши карт,
 * статические слои выбранного варианта Оракула.
 */
public enum StartupStage {
    SETTINGS_AND_LANGUAGE,
    CONTENT_CATALOGS,
    READING_HISTORY,
    FONTS_AND_CURSORS,
    CARD_CACHES,
    ORACLE_STATIC_LAYERS,;
    /**
     * Этапы в порядке выполнения конвейера запуска.
     */
    public static List<StartupStage> orderedStages() {
        return List.of(values());
    }
}

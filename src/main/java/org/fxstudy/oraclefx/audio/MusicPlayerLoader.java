package org.fxstudy.oraclefx.audio;

/**
 * Загружает музыкальный плеер по пути ресурса; ошибка загрузки обрабатывается
 * движком как деградация в тишину.
 */
@FunctionalInterface
interface MusicPlayerLoader {
    MusicPlayerHandle load(String trackResourcePath) throws Exception;
}

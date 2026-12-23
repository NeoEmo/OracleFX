package org.fxstudy.oraclefx.audio.internal;

/**
 * Загружает музыкальный плеер по пути ресурса; ошибка загрузки обрабатывается
 * движком как деградация в тишину.
 */
@FunctionalInterface
public interface MusicPlayerLoader {
    MusicPlayerHandle load(String trackResourcePath) throws Exception;
}

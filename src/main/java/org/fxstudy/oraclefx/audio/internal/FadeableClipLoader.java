package org.fxstudy.oraclefx.audio.internal;

/**
 * Загружает затухающий звук из ресурса; в тестах подменяется фальшивой
 * реализацией без JavaFX и аудиоустройства.
 */
public interface FadeableClipLoader {
    FadeableClipHandle load(String source) throws Exception;
}

package org.fxstudy.oraclefx.audio;

/**
 * Загружает затухающий звук из ресурса; в тестах подменяется фальшивой
 * реализацией без JavaFX и аудиоустройства.
 */
interface FadeableClipLoader {
    FadeableClipHandle load(String source) throws Exception;
}

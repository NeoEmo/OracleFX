package org.fxstudy.oraclefx.audio;

/**
 * Загружает звуковой клип по URL ресурса; ошибка загрузки обрабатывается движком
 * как деградация в тишину.
 */
@FunctionalInterface
interface AudioClipLoader {
    AudioClipHandle load(String source) throws Exception;
}

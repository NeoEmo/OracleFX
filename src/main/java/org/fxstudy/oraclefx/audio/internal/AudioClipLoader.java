package org.fxstudy.oraclefx.audio.internal;

/**
 * Загружает звуковой клип по URL ресурса; ошибка загрузки обрабатывается движком
 * как деградация в тишину.
 */
@FunctionalInterface
public interface AudioClipLoader {
    AudioClipHandle load(String source) throws Exception;
}

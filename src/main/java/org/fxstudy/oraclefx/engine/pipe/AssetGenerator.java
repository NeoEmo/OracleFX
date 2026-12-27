package org.fxstudy.oraclefx.engine.pipe;

import java.nio.file.Path;

/**
 * Единый контракт генератора ассетов: записывает результат в заданный каталог.
 */
public interface AssetGenerator {
    /**
     * Идентификатор генератора для выбора в CLI и логах.
     */
    String id();

    /**
     * Генерирует ассеты в {@code outputDirectory}, создавая каталог при необходимости.
     */
    void generate(Path outputDirectory) throws Exception;
}

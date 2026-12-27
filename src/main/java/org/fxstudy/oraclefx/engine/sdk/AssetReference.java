package org.fxstudy.oraclefx.engine.sdk;

import java.util.Objects;

/**
 * Ссылка на ассет описания колоды или карты. Путь задаётся относительно
 * корня ассетов колоды; корректность пути проверяет {@link DescriptorValidator}.
 */
public record AssetReference(String path) {
    public AssetReference {
        Objects.requireNonNull(path, "path");
    }
}

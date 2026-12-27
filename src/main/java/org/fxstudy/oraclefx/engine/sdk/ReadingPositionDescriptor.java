package org.fxstudy.oraclefx.engine.sdk;

import java.util.Objects;

/**
 * Неизменяемое описание позиции карты в раскладе: порядковый индекс,
 * идентификатор и отображаемое название.
 */
public record ReadingPositionDescriptor(int index, String id, String name) {
    public ReadingPositionDescriptor {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
    }
}

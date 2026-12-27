package org.fxstudy.oraclefx.engine.sdk;

import java.util.List;
import java.util.Objects;

/**
 * Неизменяемое описание гадания: идентификатор, название, версии контента и
 * раскладки, поддерживаемые колоды и позиции карт. Количество карт определяется
 * числом позиций.
 */
public record ReadingDescriptor(
        String id,
        String name,
        String contentVersion,
        String layoutVersion,
        List<String> supportedDeckIds,
        List<ReadingPositionDescriptor> positions
) {
    public ReadingDescriptor {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(contentVersion, "contentVersion");
        Objects.requireNonNull(layoutVersion, "layoutVersion");
        Objects.requireNonNull(supportedDeckIds, "supportedDeckIds");
        Objects.requireNonNull(positions, "positions");
        supportedDeckIds = List.copyOf(supportedDeckIds);
        positions = List.copyOf(positions);
    }

    public int cardCount() {
        return positions.size();
    }
}

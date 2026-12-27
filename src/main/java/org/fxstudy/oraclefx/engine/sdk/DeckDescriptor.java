package org.fxstudy.oraclefx.engine.sdk;

import java.util.List;
import java.util.Objects;

/**
 * Неизменяемое описание колоды: идентификатор, название, версия контента,
 * ссылка на обложку и список карт.
 */
public record DeckDescriptor(
        String id,
        String name,
        String contentVersion,
        AssetReference backAsset,
        List<CardDescriptor> cards
) {
    public DeckDescriptor {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(contentVersion, "contentVersion");
        Objects.requireNonNull(backAsset, "backAsset");
        Objects.requireNonNull(cards, "cards");
        cards = List.copyOf(cards);
    }
}

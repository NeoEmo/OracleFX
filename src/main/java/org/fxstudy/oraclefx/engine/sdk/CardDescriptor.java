package org.fxstudy.oraclefx.engine.sdk;

import java.util.Objects;

/**
 * Неизменяемое описание карты в колоде: идентификатор, название и ссылка на лицо.
 */
public record CardDescriptor(String id, String name, AssetReference faceAsset) {
    public CardDescriptor {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(faceAsset, "faceAsset");
    }
}

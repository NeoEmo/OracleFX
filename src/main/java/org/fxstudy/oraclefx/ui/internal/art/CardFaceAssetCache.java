package org.fxstudy.oraclefx.ui.internal.art;

import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import javafx.scene.image.Image;
import org.fxstudy.oraclefx.resources.ResourcePaths;

/**
 * Ограниченный LRU-кэш декодированных полноразмерных PNG-лиц карт.
 */
public final class CardFaceAssetCache {
    private static final int CACHE_LIMIT = 6;
    private static final int INITIAL_CAPACITY = 8;
    private static final float LOAD_FACTOR = 0.75f;
    private static final Map<Integer, Image> CACHE = new LinkedHashMap<>(INITIAL_CAPACITY, LOAD_FACTOR, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, Image> eldestEntry) {
            return size() > CACHE_LIMIT;
        }
    };

    private CardFaceAssetCache() {
    }

    /**
     * Прогревает кэш PNG-лиц указанных карт до первого расклада, чтобы
     * декодирование ассетов не задерживало интерфейс.
     */
    public static synchronized void warmUp(Iterable<Integer> cardIds) {
        Objects.requireNonNull(cardIds, "cardIds");
        for (Integer cardId : cardIds) {
            if (cardId != null) {
                load(cardId);
            }
        }
    }

    static synchronized Image load(int cardId) {
        Image cachedImage = CACHE.get(cardId);
        if (cachedImage != null) {
            return cachedImage;
        }
        Image loadedImage = loadUncached(cardId);
        CACHE.put(cardId, loadedImage);
        return loadedImage;
    }

    private static Image loadUncached(int cardId) {
        String resourcePath = ResourcePaths.cardFace(cardId);
        URL resource = CardFaceAssetCache.class.getResource(resourcePath);
        if (resource == null) {
            throw new IllegalStateException("Не найден PNG-ассет карты: " + resourcePath);
        }
        Image image = new Image(resource.toExternalForm());
        if (image.isError() || image.getWidth() <= 0.0 || image.getHeight() <= 0.0) {
            throw new IllegalStateException("Не удалось загрузить PNG-ассет карты: " + resourcePath);
        }
        return image;
    }
}

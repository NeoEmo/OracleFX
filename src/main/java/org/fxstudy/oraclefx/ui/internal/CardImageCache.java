package org.fxstudy.oraclefx.ui.internal;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.scene.image.Image;
import org.fxstudy.oraclefx.ui.internal.art.TarotCardRenderer;

/**
 * LRU-кэш изображений лиц карт и кэш обложки для карточной сцены.
 */
public final class CardImageCache {
    private static final int IMAGE_CACHE_LIMIT = 12;
    private static final int IMAGE_CACHE_INITIAL_CAPACITY = 16;
    private static final float IMAGE_CACHE_LOAD_FACTOR = 0.75f;
    private static final double SUPERSAMPLE_FACTOR = 1.5;
    private static final int MIN_IMAGE_SIZE_PIXELS = 8;
    private static final int SIZE_KEY_BITS = 21;
    private static final int CARD_KEY_SHIFT_BITS = 42;
    private final Map<Long, Image> faceImageCache =
            new LinkedHashMap<>(IMAGE_CACHE_INITIAL_CAPACITY, IMAGE_CACHE_LOAD_FACTOR, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Image> eldestEntry) {
            return size() > IMAGE_CACHE_LIMIT;
        }
    };
    private long cachedBackImageKey = -1L;
    private Image backImage;

    public void ensureImages(List<Slot> slots, CardSceneLayout layout) {
        for (Slot slot : slots) {
            if (!slot.hasCard()) {
                continue;
            }
            int pixelWidth = scaledPixelSize(slot.width());
            int pixelHeight = scaledPixelSize(slot.height());
            long imageKey = computeFaceImageKey(slot.card().id(), pixelWidth, pixelHeight);
            Image faceImage = faceImageCache.computeIfAbsent(imageKey, ignored -> TarotCardRenderer.render(
                    slot.card(),
                    pixelWidth,
                    pixelHeight
            ));
            slot.faceImage(faceImage);
        }
        refreshBackImageIfNeeded(layout);
    }

    public Image ensureBackImage(CardSceneLayout layout) {
        refreshBackImageIfNeeded(layout);
        return backImage;
    }

    public Image backImage() {
        return backImage;
    }

    private void refreshBackImageIfNeeded(CardSceneLayout layout) {
        double deckWidth = layout.defaultDeckWidth();
        int pixelWidth = scaledPixelSize(deckWidth);
        int pixelHeight = scaledPixelSize(deckWidth / CardSceneLayout.CARD_ASPECT_RATIO);
        long imageKey = computeBackImageKey(pixelWidth, pixelHeight);
        if (imageKey != cachedBackImageKey || backImage == null) {
            cachedBackImageKey = imageKey;
            backImage = TarotCardRenderer.renderBack(pixelWidth, pixelHeight);
        }
    }

    private static int scaledPixelSize(double logicalSize) {
        return Math.max(MIN_IMAGE_SIZE_PIXELS, (int) Math.round(logicalSize * SUPERSAMPLE_FACTOR));
    }

    private static long computeFaceImageKey(int cardId, int pixelWidth, int pixelHeight) {
        return ((long) cardId << CARD_KEY_SHIFT_BITS) | ((long) pixelWidth << SIZE_KEY_BITS) | pixelHeight;
    }

    private static long computeBackImageKey(int pixelWidth, int pixelHeight) {
        return ((long) pixelWidth << SIZE_KEY_BITS) | pixelHeight;
    }
}

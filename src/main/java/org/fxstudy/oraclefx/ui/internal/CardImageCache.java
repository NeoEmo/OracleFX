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
    private static final double SUPERSAMPLE_FACTOR = 1.5;
    private static final int MIN_IMAGE_SIZE_PIXELS = 8;
    private static final int SIZE_KEY_BITS = 21;
    private static final int CARD_KEY_SHIFT_BITS = 42;
    private final Map<Long, Image> faceImageCache = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Image> eldestEntry) {
            return size() > IMAGE_CACHE_LIMIT;
        }
    };
    private long backImageKey = -1L;
    private Image backImage;

    public void ensureImages(List<Slot> slots, CardSceneLayout layout) {
        for (Slot slot : slots) {
            if (!slot.hasCard()) {
                continue;
            }
            int pixelWidth = Math.max(MIN_IMAGE_SIZE_PIXELS, (int) Math.round(slot.width() * SUPERSAMPLE_FACTOR));
            int pixelHeight = Math.max(MIN_IMAGE_SIZE_PIXELS, (int) Math.round(slot.height() * SUPERSAMPLE_FACTOR));
            long imageKey = faceImageKey(slot.card().id(), pixelWidth, pixelHeight);
            Image faceImage = faceImageCache.computeIfAbsent(imageKey, ignored -> TarotCardRenderer.render(
                    slot.card(),
                    pixelWidth,
                    pixelHeight
            ));
            slot.faceImage(faceImage);
        }
        double deckWidth = layout.defaultDeckWidth();
        int pixelWidth = Math.max(MIN_IMAGE_SIZE_PIXELS, (int) Math.round(deckWidth * SUPERSAMPLE_FACTOR));
        int pixelHeight = Math.max(
                MIN_IMAGE_SIZE_PIXELS,
                (int) Math.round(deckWidth / CardSceneLayout.CARD_ASPECT_RATIO * SUPERSAMPLE_FACTOR)
        );
        long imageKey = backImageKey(pixelWidth, pixelHeight);
        if (imageKey != backImageKey || backImage == null) {
            backImageKey = imageKey;
            backImage = TarotCardRenderer.renderBack(pixelWidth, pixelHeight);
        }
    }

    public Image ensureBackImage(CardSceneLayout layout) {
        if (backImage == null) {
            double deckWidth = layout.defaultDeckWidth();
            int pixelWidth = Math.max(MIN_IMAGE_SIZE_PIXELS, (int) Math.round(deckWidth * SUPERSAMPLE_FACTOR));
            int pixelHeight = Math.max(
                    MIN_IMAGE_SIZE_PIXELS,
                    (int) Math.round(deckWidth / CardSceneLayout.CARD_ASPECT_RATIO * SUPERSAMPLE_FACTOR)
            );
            backImageKey = backImageKey(pixelWidth, pixelHeight);
            backImage = TarotCardRenderer.renderBack(pixelWidth, pixelHeight);
        }
        return backImage;
    }

    public Image backImage() {
        return backImage;
    }

    private static long faceImageKey(int cardId, int pixelWidth, int pixelHeight) {
        return ((long) cardId << CARD_KEY_SHIFT_BITS) | ((long) pixelWidth << SIZE_KEY_BITS) | pixelHeight;
    }

    private static long backImageKey(int pixelWidth, int pixelHeight) {
        return ((long) pixelWidth << SIZE_KEY_BITS) | pixelHeight;
    }
}

package org.fxstudy.oraclefx.ui.internal;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import javafx.scene.image.Image;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.fxstudy.oraclefx.ui.internal.art.TarotCardRenderer;

/**
 * LRU-кэш изображений лиц карт и кэш обложки для карточной сцены.
 * Ключ лица учитывает язык, а смена языка сбрасывает накопленные лица.
 */
public final class CardImageCache {
    private static final int IMAGE_CACHE_LIMIT = 12;
    private static final int IMAGE_CACHE_INITIAL_CAPACITY = 16;
    private static final float IMAGE_CACHE_LOAD_FACTOR = 0.75f;
    private static final double SUPERSAMPLE_FACTOR = 1.5;
    private static final int MIN_IMAGE_SIZE_PIXELS = 8;
    private static final int SIZE_KEY_BITS = 21;
    private static final int CARD_KEY_SHIFT_BITS = 42;
    private static final int LANGUAGE_KEY_SHIFT_BITS = 49;
    private final Map<Long, Image> faceImageCache =
            new LinkedHashMap<>(IMAGE_CACHE_INITIAL_CAPACITY, IMAGE_CACHE_LOAD_FACTOR, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Image> eldestEntry) {
            return size() > IMAGE_CACHE_LIMIT;
        }
    };
    private InterfaceLanguage language = InterfaceLanguage.RU;
    private final Function<Slot, Image> faceImageRenderer;
    private final BiFunction<Integer, Integer, Image> backImageRenderer;
    private long cachedBackImageKey = -1L;
    private Image backImage;

    public CardImageCache() {
        this.faceImageRenderer = slot -> TarotCardRenderer.render(
                slot.card(),
                scaledPixelSize(slot.width()),
                scaledPixelSize(slot.height()),
                language
        );
        this.backImageRenderer = TarotCardRenderer::renderBack;
    }

    CardImageCache(Function<Slot, Image> faceImageRenderer, BiFunction<Integer, Integer, Image> backImageRenderer) {
        this.faceImageRenderer = Objects.requireNonNull(faceImageRenderer, "faceImageRenderer");
        this.backImageRenderer = Objects.requireNonNull(backImageRenderer, "backImageRenderer");
    }

    public InterfaceLanguage language() {
        return language;
    }

    /**
     * Переключает язык подписей на лицах; накопленные лица другого языка сбрасываются.
     */
    public void setLanguage(InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        if (this.language == language) {
            return;
        }
        this.language = language;
        faceImageCache.clear();
    }

    public void ensureImages(List<Slot> slots, CardSceneLayout layout) {
        for (Slot slot : slots) {
            if (!slot.hasCard()) {
                continue;
            }
            int pixelWidth = scaledPixelSize(slot.width());
            int pixelHeight = scaledPixelSize(slot.height());
            long imageKey = computeFaceImageKey(slot.card().id(), pixelWidth, pixelHeight, language);
            Image faceImage = faceImageCache.computeIfAbsent(imageKey, ignored -> faceImageRenderer.apply(slot));
            slot.faceImage(faceImage);
        }
        refreshBackImageIfNeeded(layout);
    }

    /**
     * Прогревает кеш изображений карт: запоминает язык подписей и готовит
     * изображение рубашки для переданной раскладки.
     */
    public Image warmUp(InterfaceLanguage language, CardSceneLayout layout) {
        Objects.requireNonNull(language, "language");
        Objects.requireNonNull(layout, "layout");
        setLanguage(language);
        return ensureBackImage(layout);
    }

    public Image ensureBackImage(CardSceneLayout layout) {
        refreshBackImageIfNeeded(layout);
        return backImage;
    }

    public Image backImage() {
        return backImage;
    }

    int cachedFaceImageCount() {
        return faceImageCache.size();
    }

    private void refreshBackImageIfNeeded(CardSceneLayout layout) {
        double deckWidth = layout.defaultDeckWidth();
        int pixelWidth = scaledPixelSize(deckWidth);
        int pixelHeight = scaledPixelSize(deckWidth / CardSceneLayout.CARD_ASPECT_RATIO);
        long imageKey = computeBackImageKey(pixelWidth, pixelHeight);
        if (imageKey != cachedBackImageKey || backImage == null) {
            cachedBackImageKey = imageKey;
            backImage = backImageRenderer.apply(pixelWidth, pixelHeight);
        }
    }

    private static int scaledPixelSize(double logicalSize) {
        return Math.max(MIN_IMAGE_SIZE_PIXELS, (int) Math.round(logicalSize * SUPERSAMPLE_FACTOR));
    }

    static long computeFaceImageKey(int cardId, int pixelWidth, int pixelHeight, InterfaceLanguage language) {
        Objects.requireNonNull(language, "language");
        return ((long) language.ordinal() << LANGUAGE_KEY_SHIFT_BITS)
                | ((long) cardId << CARD_KEY_SHIFT_BITS)
                | ((long) pixelWidth << SIZE_KEY_BITS)
                | pixelHeight;
    }

    private static long computeBackImageKey(int pixelWidth, int pixelHeight) {
        return ((long) pixelWidth << SIZE_KEY_BITS) | pixelHeight;
    }
}

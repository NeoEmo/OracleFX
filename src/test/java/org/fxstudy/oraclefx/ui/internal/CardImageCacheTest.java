package org.fxstudy.oraclefx.ui.internal;

import java.util.List;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.logic.model.card.MajorArcana;
import org.fxstudy.oraclefx.logic.service.i18n.InterfaceLanguage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CardImageCacheTest {
    @Test
    void faceImageKeyIncludesLanguage() {
        long russianKey = CardImageCache.computeFaceImageKey(22, 300, 520, InterfaceLanguage.RU);
        long englishKey = CardImageCache.computeFaceImageKey(22, 300, 520, InterfaceLanguage.EN);

        Assertions.assertNotEquals(russianKey, englishKey);
        Assertions.assertEquals(russianKey, CardImageCache.computeFaceImageKey(22, 300, 520, InterfaceLanguage.RU));
        Assertions.assertEquals(englishKey, CardImageCache.computeFaceImageKey(22, 300, 520, InterfaceLanguage.EN));
    }

    @Test
    void faceImageKeyKeepsCardAndSizeDistinctWithinSameLanguage() {
        long base = CardImageCache.computeFaceImageKey(22, 300, 520, InterfaceLanguage.EN);

        Assertions.assertNotEquals(base, CardImageCache.computeFaceImageKey(23, 300, 520, InterfaceLanguage.EN));
        Assertions.assertNotEquals(base, CardImageCache.computeFaceImageKey(22, 301, 520, InterfaceLanguage.EN));
        Assertions.assertNotEquals(base, CardImageCache.computeFaceImageKey(22, 300, 521, InterfaceLanguage.EN));
    }

    @Test
    void setLanguageClearsPopulatedFaceCache() {
        CardImageCache cache = new CardImageCache(slot -> new WritableImage(1, 1), (pixelWidth, pixelHeight) -> new WritableImage(
                pixelWidth,
                pixelHeight
        ));
        Slot slot = new Slot(0, Color.BLACK);
        slot.assignCard(new MajorArcana(0), Color.BLACK);
        slot.place(100.0, 100.0, 200.0, 300.0, 0.0, 1, 0.0);
        CardSceneLayout layout = new CardSceneLayout(1000.0, 700.0);

        cache.ensureImages(List.of(slot), layout);
        Assertions.assertEquals(1, cache.cachedFaceImageCount());
        var russianImage = slot.faceImage();
        Assertions.assertNotNull(russianImage);

        cache.setLanguage(InterfaceLanguage.EN);
        Assertions.assertEquals(0, cache.cachedFaceImageCount());
        Assertions.assertNotNull(cache.ensureBackImage(layout));

        cache.ensureImages(List.of(slot), layout);
        Assertions.assertEquals(1, cache.cachedFaceImageCount());
        Assertions.assertNotNull(slot.faceImage());
        Assertions.assertNotSame(russianImage, slot.faceImage());

        cache.setLanguage(InterfaceLanguage.EN);
        Assertions.assertEquals(1, cache.cachedFaceImageCount());

        cache.setLanguage(InterfaceLanguage.RU);
        Assertions.assertEquals(0, cache.cachedFaceImageCount());
    }

    @Test
    void setLanguageSwitchesLanguageAndRejectsNull() {
        CardImageCache cache = new CardImageCache();
        Assertions.assertEquals(InterfaceLanguage.RU, cache.language());
        Assertions.assertEquals(0, cache.cachedFaceImageCount());

        cache.setLanguage(InterfaceLanguage.EN);
        Assertions.assertEquals(InterfaceLanguage.EN, cache.language());
        Assertions.assertEquals(0, cache.cachedFaceImageCount());

        cache.setLanguage(InterfaceLanguage.EN);
        Assertions.assertEquals(InterfaceLanguage.EN, cache.language());
        Assertions.assertThrows(NullPointerException.class, () -> cache.setLanguage(null));
        Assertions.assertThrows(NullPointerException.class, () -> CardImageCache.computeFaceImageKey(22, 300, 520, null));
    }
}

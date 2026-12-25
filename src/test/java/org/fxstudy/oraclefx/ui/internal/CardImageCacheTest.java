package org.fxstudy.oraclefx.ui.internal;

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

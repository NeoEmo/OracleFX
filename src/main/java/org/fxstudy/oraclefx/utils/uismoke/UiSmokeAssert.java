package org.fxstudy.oraclefx.utils.uismoke;

import java.util.Objects;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;

/**
 * Общие assert-хелперы UI-smoke для кадров и доменных значений.
 */
public final class UiSmokeAssert {
    private static final int PIXEL_SAMPLE_STEP = 4;
    private static final int MIN_DISTINCT_PIXEL_COUNT = 200;
    private static final int MIN_CHANGED_PIXEL_COUNT = 20;

    private UiSmokeAssert() {
    }

    public static void assertHasContent(WritableImage image, String frameName) {
        PixelReader pixelReader = image.getPixelReader();
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        int referencePixel = pixelReader.getArgb(0, 0);
        int distinctPixelCount = 0;
        for (int rowIndex = 0; rowIndex < height; rowIndex += PIXEL_SAMPLE_STEP) {
            for (int columnIndex = 0; columnIndex < width; columnIndex += PIXEL_SAMPLE_STEP) {
                int pixel = pixelReader.getArgb(columnIndex, rowIndex);
                if (pixel != referencePixel && pixel != 0) {
                    distinctPixelCount++;
                    if (distinctPixelCount > MIN_DISTINCT_PIXEL_COUNT) {
                        return;
                    }
                }
            }
        }
        throw new IllegalStateException("Пустое изображение кадра: " + frameName);
    }

    public static void assertFramesDiffer(WritableImage first, WritableImage second, String frameName) {
        if (first.getWidth() != second.getWidth() || first.getHeight() != second.getHeight()) {
            throw new IllegalStateException("Размеры кадров не совпадают: " + frameName);
        }
        PixelReader firstReader = first.getPixelReader();
        PixelReader secondReader = second.getPixelReader();
        int changedPixelCount = 0;
        for (int rowIndex = 0; rowIndex < (int) first.getHeight(); rowIndex += PIXEL_SAMPLE_STEP) {
            for (int columnIndex = 0; columnIndex < (int) first.getWidth(); columnIndex += PIXEL_SAMPLE_STEP) {
                if (firstReader.getArgb(columnIndex, rowIndex) != secondReader.getArgb(columnIndex, rowIndex)) {
                    changedPixelCount++;
                    if (changedPixelCount > MIN_CHANGED_PIXEL_COUNT) {
                        return;
                    }
                }
            }
        }
        throw new IllegalStateException("Кадры не отличаются: " + frameName);
    }

    public static void assertNonBlank(String text, String description) {
        if (text == null || text.isBlank()) {
            throw new IllegalStateException("Пустой обязательный текст: " + description);
        }
    }

    public static void assertEquals(Object expected, Object actual, String description) {
        if (!Objects.equals(expected, actual)) {
            throw new IllegalStateException(description + ": ожидалось " + expected + ", получено " + actual);
        }
    }
}

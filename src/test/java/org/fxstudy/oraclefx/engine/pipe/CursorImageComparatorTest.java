package org.fxstudy.oraclefx.engine.pipe;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CursorImageComparatorTest {
    private static final int IMAGE_SIZE = 32;
    private static final int OPAQUE_MAGENTA = 0xFFFF00FF;

    @Test
    void acceptsSmallRasterizationAndColorVariations() {
        RgbaPngImage reference = syntheticCursor();
        RgbaPngImage blurred = RgbaPngImage.of(IMAGE_SIZE, IMAGE_SIZE, blur(syntheticCursor().toArgbArray()));
        RgbaPngImage colorJittered =
                RgbaPngImage.of(IMAGE_SIZE, IMAGE_SIZE, shiftChannels(syntheticCursor().toArgbArray(), 5, -5, 5));

        Assertions.assertDoesNotThrow(() -> CursorImageComparator.assertMatchesReference("blur", reference, blurred));
        Assertions.assertDoesNotThrow(() -> CursorImageComparator.assertMatchesReference(
                "color",
                reference,
                colorJittered
        ));
    }

    @Test
    void rejectsDifferentDimensionsAndInvalidInvariants() {
        RgbaPngImage reference = syntheticCursor();
        RgbaPngImage smaller = RgbaPngImage.of(16, 16, new int[16 * 16]);
        RgbaPngImage blank = RgbaPngImage.of(IMAGE_SIZE, IMAGE_SIZE, new int[IMAGE_SIZE * IMAGE_SIZE]);
        RgbaPngImage opaque =
                RgbaPngImage.of(IMAGE_SIZE, IMAGE_SIZE, fill(new int[IMAGE_SIZE * IMAGE_SIZE], 0xFF000000));

        Assertions.assertThrows(AssertionError.class, () -> CursorImageComparator.assertValidCursor("small", smaller));
        Assertions.assertThrows(AssertionError.class, () -> CursorImageComparator.assertMatchesReference(
                "small",
                reference,
                smaller
        ));
        Assertions.assertThrows(AssertionError.class, () -> CursorImageComparator.assertMatchesReference(
                "blank",
                reference,
                blank
        ));
        Assertions.assertThrows(AssertionError.class, () -> CursorImageComparator.assertMatchesReference(
                "opaque",
                reference,
                opaque
        ));
    }

    @Test
    void rejectsMaterialTransparencyAndColorChanges() {
        RgbaPngImage reference = syntheticCursor();
        RgbaPngImage faded = RgbaPngImage.of(IMAGE_SIZE, IMAGE_SIZE, scaleAlpha(syntheticCursor().toArgbArray(), 0.5));
        RgbaPngImage recolored =
                RgbaPngImage.of(IMAGE_SIZE, IMAGE_SIZE, shiftChannels(syntheticCursor().toArgbArray(), 70, -60, -40));

        Assertions.assertThrows(AssertionError.class, () -> CursorImageComparator.assertMatchesReference(
                "faded",
                reference,
                faded
        ));
        Assertions.assertThrows(AssertionError.class, () -> CursorImageComparator.assertMatchesReference(
                "recolored",
                reference,
                recolored
        ));
    }

    @Test
    void rejectsShapeAndLocalDetailChanges() {
        RgbaPngImage reference = syntheticCursor();
        RgbaPngImage shifted =
                RgbaPngImage.of(IMAGE_SIZE, IMAGE_SIZE, shiftImage(syntheticCursor().toArgbArray(), 4, 0));
        RgbaPngImage erased =
                RgbaPngImage.of(IMAGE_SIZE, IMAGE_SIZE, eraseRectangle(syntheticCursor().toArgbArray(), 12, 12, 19, 19));
        RgbaPngImage opaquePatch = RgbaPngImage.of(
                IMAGE_SIZE,
                IMAGE_SIZE,
                paintRectangle(syntheticCursor().toArgbArray(), 2, 2, 9, 9, OPAQUE_MAGENTA)
        );

        Assertions.assertThrows(AssertionError.class, () -> CursorImageComparator.assertMatchesReference(
                "shifted",
                reference,
                shifted
        ));
        Assertions.assertThrows(AssertionError.class, () -> CursorImageComparator.assertMatchesReference(
                "erased",
                reference,
                erased
        ));
        Assertions.assertThrows(AssertionError.class, () -> CursorImageComparator.assertMatchesReference(
                "patch",
                reference,
                opaquePatch
        ));
    }

    @Test
    void decodesRgbaPngWrittenByPipelineWriter(@TempDir Path tempDir) throws Exception {
        int[] expectedPixels = {0xFF102030, 0xFF112233, 0x00000000, 0xFFFFFFFF};
        WritableImage image = new WritableImage(2, 2);
        PixelWriter pixelWriter = image.getPixelWriter();
        for (int rowIndex = 0; rowIndex < 2; rowIndex++) {
            for (int columnIndex = 0; columnIndex < 2; columnIndex++) {
                pixelWriter.setArgb(columnIndex, rowIndex, expectedPixels[rowIndex * 2 + columnIndex]);
            }
        }
        Path output = tempDir.resolve("sample.png");
        PngWriter.write(output, image);

        RgbaPngImage decoded = RgbaPngImage.decode(Files.readAllBytes(output), output.toString());

        Assertions.assertEquals(2, decoded.width());
        Assertions.assertEquals(2, decoded.height());
        Assertions.assertArrayEquals(expectedPixels, decoded.toArgbArray());
    }

    @Test
    void rejectsPngWithBrokenSignature() {
        Assertions.assertThrows(AssertionError.class, () -> RgbaPngImage.decode(new byte[32], "broken.png"));
    }

    private static RgbaPngImage syntheticCursor() {
        int[] pixels = new int[IMAGE_SIZE * IMAGE_SIZE];
        for (int rowIndex = 0; rowIndex < IMAGE_SIZE; rowIndex++) {
            for (int columnIndex = 0; columnIndex < IMAGE_SIZE; columnIndex++) {
                double distance = Math.hypot(columnIndex - 15.5, rowIndex - 15.5);
                if (distance <= 11.0) {
                    int alpha = distance > 10.0 ? (int) Math.round((11.0 - distance) * 255.0) : 255;
                    alpha = clamp(alpha);
                    int red = clamp(40 + columnIndex * 5);
                    int green = clamp(90 + rowIndex * 4);
                    int blue = 170;
                    pixels[rowIndex * IMAGE_SIZE + columnIndex] = (alpha << 24)
                            | (red << 16)
                            | (green << 8)
                            | blue;
                }
            }
        }
        return RgbaPngImage.of(IMAGE_SIZE, IMAGE_SIZE, pixels);
    }

    private static int[] blur(int[] pixels) {
        double[] kernel = {1.0, 2.0, 1.0, 2.0, 4.0, 2.0, 1.0, 2.0, 1.0};
        int[] result = new int[pixels.length];
        for (int rowIndex = 0; rowIndex < IMAGE_SIZE; rowIndex++) {
            for (int columnIndex = 0; columnIndex < IMAGE_SIZE; columnIndex++) {
                double alphaSum = 0.0;
                double alphaWeightSum = 0.0;
                double redWeightedSum = 0.0;
                double greenWeightedSum = 0.0;
                double blueWeightedSum = 0.0;
                for (int deltaRow = -1; deltaRow <= 1; deltaRow++) {
                    for (int deltaColumn = -1; deltaColumn <= 1; deltaColumn++) {
                        int sampleColumn = columnIndex + deltaColumn;
                        int sampleRow = rowIndex + deltaRow;
                        if (sampleColumn < 0
                                || sampleColumn >= IMAGE_SIZE
                                || sampleRow < 0
                                || sampleRow >= IMAGE_SIZE) {
                            continue;
                        }
                        double weight = kernel[(deltaRow + 1) * 3 + (deltaColumn + 1)];
                        int argb = pixels[sampleRow * IMAGE_SIZE + sampleColumn];
                        int alpha = argb >>> 24;
                        alphaSum += alpha * weight;
                        alphaWeightSum += weight;
                        redWeightedSum += ((argb >> 16) & 0xFF) * alpha * weight;
                        greenWeightedSum += ((argb >> 8) & 0xFF) * alpha * weight;
                        blueWeightedSum += (argb & 0xFF) * alpha * weight;
                    }
                }
                int alpha = clamp((int) Math.round(alphaSum / alphaWeightSum));
                if (alpha == 0) {
                    result[rowIndex * IMAGE_SIZE + columnIndex] = 0;
                    continue;
                }
                int red = clamp((int) Math.round(redWeightedSum / alphaSum));
                int green = clamp((int) Math.round(greenWeightedSum / alphaSum));
                int blue = clamp((int) Math.round(blueWeightedSum / alphaSum));
                result[rowIndex * IMAGE_SIZE + columnIndex] = (alpha << 24) | (red << 16) | (green << 8) | blue;
            }
        }
        return result;
    }

    private static int[] shiftChannels(int[] pixels, int redDelta, int greenDelta, int blueDelta) {
        int[] result = pixels.clone();
        for (int pixelIndex = 0; pixelIndex < result.length; pixelIndex++) {
            int argb = result[pixelIndex];
            int alpha = argb >>> 24;
            if (alpha == 0) {
                result[pixelIndex] = 0;
                continue;
            }
            int red = clamp(((argb >> 16) & 0xFF) + redDelta);
            int green = clamp(((argb >> 8) & 0xFF) + greenDelta);
            int blue = clamp((argb & 0xFF) + blueDelta);
            result[pixelIndex] = (alpha << 24) | (red << 16) | (green << 8) | blue;
        }
        return result;
    }

    private static int[] scaleAlpha(int[] pixels, double factor) {
        int[] result = pixels.clone();
        for (int pixelIndex = 0; pixelIndex < result.length; pixelIndex++) {
            int argb = result[pixelIndex];
            int alpha = clamp((int) Math.round((argb >>> 24) * factor));
            result[pixelIndex] = (alpha << 24) | (argb & 0x00FFFFFF);
        }
        return result;
    }

    private static int[] shiftImage(int[] pixels, int shiftX, int shiftY) {
        int[] result = new int[pixels.length];
        for (int rowIndex = 0; rowIndex < IMAGE_SIZE; rowIndex++) {
            for (int columnIndex = 0; columnIndex < IMAGE_SIZE; columnIndex++) {
                int sourceColumn = columnIndex - shiftX;
                int sourceRow = rowIndex - shiftY;
                if (sourceColumn >= 0 && sourceColumn < IMAGE_SIZE && sourceRow >= 0 && sourceRow < IMAGE_SIZE) {
                    result[rowIndex * IMAGE_SIZE + columnIndex] = pixels[sourceRow * IMAGE_SIZE + sourceColumn];
                }
            }
        }
        return result;
    }

    private static int[] eraseRectangle(int[] pixels, int minX, int minY, int maxX, int maxY) {
        int[] result = pixels.clone();
        for (int rowIndex = minY; rowIndex <= maxY; rowIndex++) {
            for (int columnIndex = minX; columnIndex <= maxX; columnIndex++) {
                result[rowIndex * IMAGE_SIZE + columnIndex] = 0;
            }
        }
        return result;
    }

    private static int[] paintRectangle(int[] pixels, int minX, int minY, int maxX, int maxY, int argb) {
        int[] result = pixels.clone();
        for (int rowIndex = minY; rowIndex <= maxY; rowIndex++) {
            for (int columnIndex = minX; columnIndex <= maxX; columnIndex++) {
                result[rowIndex * IMAGE_SIZE + columnIndex] = argb;
            }
        }
        return result;
    }

    private static int[] fill(int[] pixels, int argb) {
        Arrays.fill(pixels, argb);
        return pixels;
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}

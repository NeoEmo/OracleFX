package org.fxstudy.oraclefx.engine.pipe;

import java.util.Locale;

/**
 * Сравнивает декодированные изображения курсоров с допуском на небольшие
 * различия растеризации/сглаживания между ОС и графическими pipeline.
 */
final class CursorImageComparator {
    static final int EXPECTED_SIZE_PIXELS = 32;
    private static final int PIXEL_COUNT = EXPECTED_SIZE_PIXELS * EXPECTED_SIZE_PIXELS;
    private static final int MIN_TRANSPARENT_PIXELS = (int) Math.ceil(PIXEL_COUNT * 0.15);
    private static final int MIN_VISIBLE_PIXELS = 128;
    private static final int BLOCK_SIZE_PIXELS = 4;
    private static final int BLOCK_GRID_SIZE = EXPECTED_SIZE_PIXELS / BLOCK_SIZE_PIXELS;
    private static final double MAX_MAX_BLOCK_DIFF = 45.0;
    private static final double MAX_MEAN_BLOCK_DIFF = 8.0;
    private static final double MAX_AVERAGE_COLOR_DIFF = 15.0;
    private static final double MAX_ALPHA_COVERAGE_RELATIVE_DIFF = 0.08;
    private static final double PIXEL_MISMATCH_THRESHOLD = 64.0;
    private static final double MAX_PIXEL_MISMATCH_FRACTION = 0.05;
    private static final int BOUNDS_ALPHA_THRESHOLD = 64;
    private static final int BOUNDS_TOLERANCE_PIXELS = 2;
    private static final int CHANNEL_COUNT = 4;
    private static final int CHANNEL_ALPHA = 0;
    private static final int CHANNEL_RED = 1;
    private static final int CHANNEL_GREEN = 2;
    private static final int CHANNEL_BLUE = 3;

    private CursorImageComparator() {
    }

    static void assertValidCursor(String name, RgbaPngImage image) {
        check(
                image.width() == EXPECTED_SIZE_PIXELS && image.height() == EXPECTED_SIZE_PIXELS,
                name
                + ": ожидается PNG "
                + EXPECTED_SIZE_PIXELS
                + "x"
                + EXPECTED_SIZE_PIXELS
                + ", получено "
                + image.width()
                + "x"
                + image.height()
        );
        int transparentPixels = 0;
        int visiblePixels = 0;
        for (int rowIndex = 0; rowIndex < EXPECTED_SIZE_PIXELS; rowIndex++) {
            for (int columnIndex = 0; columnIndex < EXPECTED_SIZE_PIXELS; columnIndex++) {
                if ((image.argbAt(columnIndex, rowIndex) >>> 24) == 0) {
                    transparentPixels++;
                } else {
                    visiblePixels++;
                }
            }
        }
        check(
                transparentPixels >= MIN_TRANSPARENT_PIXELS,
                name + ": должно быть не менее " + MIN_TRANSPARENT_PIXELS + " прозрачных пикселей фона, найдено " + transparentPixels
        );
        check(
                visiblePixels >= MIN_VISIBLE_PIXELS,
                name + ": должно быть не менее " + MIN_VISIBLE_PIXELS + " видимых пикселей, найдено " + visiblePixels
        );
        checkTransparentCorner(name, image, 0, 0, "левый верхний");
        checkTransparentCorner(name, image, EXPECTED_SIZE_PIXELS - 1, 0, "правый верхний");
        checkTransparentCorner(name, image, 0, EXPECTED_SIZE_PIXELS - 1, "левый нижний");
        checkTransparentCorner(name, image, EXPECTED_SIZE_PIXELS - 1, EXPECTED_SIZE_PIXELS - 1, "правый нижний");
    }

    static void assertMatchesReference(String name, RgbaPngImage reference, RgbaPngImage actual) {
        assertValidCursor(name + " (эталон)", reference);
        assertValidCursor(name + " (сгенерированный)", actual);
        check(
                reference.width() == actual.width() && reference.height() == actual.height(),
                name + ": размеры эталона и сгенерированного PNG различаются"
        );
        double[][] referencePixels = premultipliedPixels(reference);
        double[][] actualPixels = premultipliedPixels(actual);
        BlockComparison blockComparison = compareBlocks(referencePixels, actualPixels);
        check(
                blockComparison.maxDelta() <= MAX_MAX_BLOCK_DIFF,
                format(
                        name + ": локальное отличие блоков %.2f превышает допуск %.2f",
                        blockComparison.maxDelta(),
                        MAX_MAX_BLOCK_DIFF
                )
        );
        check(
                blockComparison.meanDelta() <= MAX_MEAN_BLOCK_DIFF,
                format(
                        name + ": среднее отличие блоков %.2f превышает допуск %.2f",
                        blockComparison.meanDelta(),
                        MAX_MEAN_BLOCK_DIFF
                )
        );
        double averageColorDifference = averageColorDifference(referencePixels, actualPixels);
        check(
                averageColorDifference <= MAX_AVERAGE_COLOR_DIFF,
                format(
                        name + ": средний цвет отличается на %.2f, допуск %.2f",
                        averageColorDifference,
                        MAX_AVERAGE_COLOR_DIFF
                )
        );
        double alphaCoverageDifference = relativeAlphaCoverageDifference(referencePixels, actualPixels);
        check(
                alphaCoverageDifference <= MAX_ALPHA_COVERAGE_RELATIVE_DIFF,
                format(
                        name + ": прозрачность/покрытие отличаются на %.3f, допуск %.3f",
                        alphaCoverageDifference,
                        MAX_ALPHA_COVERAGE_RELATIVE_DIFF
                )
        );
        int unmatchedPixels = Math.max(
                countUnmatchedPixels(actualPixels, referencePixels),
                countUnmatchedPixels(referencePixels, actualPixels)
        );
        double unmatchedFraction = unmatchedPixels / (double) PIXEL_COUNT;
        check(
                unmatchedFraction <= MAX_PIXEL_MISMATCH_FRACTION,
                format(
                        name + ": доля несовпавших пикселей %.3f превышает допуск %.3f",
                        unmatchedFraction,
                        MAX_PIXEL_MISMATCH_FRACTION
                )
        );
        ImageBounds referenceBounds = bounds(reference, BOUNDS_ALPHA_THRESHOLD);
        ImageBounds actualBounds = bounds(actual, BOUNDS_ALPHA_THRESHOLD);
        check(
                referenceBounds != null && actualBounds != null,
                name + ": не найдены непрозрачные пиксели формы (alpha >= " + BOUNDS_ALPHA_THRESHOLD + ")"
        );
        checkBoundsMatch(name, referenceBounds, actualBounds);
    }

    private static void checkTransparentCorner(
            String name,
            RgbaPngImage image,
            int columnIndex,
            int rowIndex,
            String corner
    ) {
        check((image.argbAt(columnIndex, rowIndex) >>> 24) == 0, name
                + ": "
                + corner
                + " угол должен быть прозрачным");
    }

    private static void checkBoundsMatch(String name, ImageBounds referenceBounds, ImageBounds actualBounds) {
        int maxDelta = Math.max(
                Math.abs(referenceBounds.minX() - actualBounds.minX()),
                Math.max(
                        Math.abs(referenceBounds.minY() - actualBounds.minY()),
                        Math.max(
                                Math.abs(referenceBounds.maxX() - actualBounds.maxX()),
                                Math.abs(referenceBounds.maxY() - actualBounds.maxY())
                        )
                )
        );
        check(
                maxDelta <= BOUNDS_TOLERANCE_PIXELS,
                format(
                        name + ": границы формы отличаются на %d px, допуск %d px (эталон %s, сгенерировано %s)",
                        maxDelta,
                        BOUNDS_TOLERANCE_PIXELS,
                        referenceBounds,
                        actualBounds
                )
        );
    }

    private static double[][] premultipliedPixels(RgbaPngImage image) {
        double[][] pixels = new double[PIXEL_COUNT][CHANNEL_COUNT];
        for (int rowIndex = 0; rowIndex < EXPECTED_SIZE_PIXELS; rowIndex++) {
            for (int columnIndex = 0; columnIndex < EXPECTED_SIZE_PIXELS; columnIndex++) {
                int argb = image.argbAt(columnIndex, rowIndex);
                int alpha = argb >>> 24;
                int pixelIndex = rowIndex * EXPECTED_SIZE_PIXELS + columnIndex;
                pixels[pixelIndex][CHANNEL_ALPHA] = alpha;
                pixels[pixelIndex][CHANNEL_RED] = ((argb >> 16) & 0xFF) * alpha / 255.0;
                pixels[pixelIndex][CHANNEL_GREEN] = ((argb >> 8) & 0xFF) * alpha / 255.0;
                pixels[pixelIndex][CHANNEL_BLUE] = (argb & 0xFF) * alpha / 255.0;
            }
        }
        return pixels;
    }

    private static BlockComparison compareBlocks(double[][] referencePixels, double[][] actualPixels) {
        double maxDelta = 0.0;
        double deltaSum = 0.0;
        int deltaCount = 0;
        for (int blockRow = 0; blockRow < BLOCK_GRID_SIZE; blockRow++) {
            for (int blockColumn = 0; blockColumn < BLOCK_GRID_SIZE; blockColumn++) {
                double[] referenceBlock = new double[CHANNEL_COUNT];
                double[] actualBlock = new double[CHANNEL_COUNT];
                for (int rowIndex = blockRow * BLOCK_SIZE_PIXELS; rowIndex < (blockRow + 1) * BLOCK_SIZE_PIXELS; rowIndex++) {
                    for (
                            int columnIndex = blockColumn * BLOCK_SIZE_PIXELS;
                            columnIndex < (blockColumn + 1) * BLOCK_SIZE_PIXELS;
                            columnIndex++) {
                        int pixelIndex = rowIndex * EXPECTED_SIZE_PIXELS + columnIndex;
                        for (int channelIndex = 0; channelIndex < CHANNEL_COUNT; channelIndex++) {
                            referenceBlock[channelIndex] += referencePixels[pixelIndex][channelIndex] / (BLOCK_SIZE_PIXELS * BLOCK_SIZE_PIXELS);
                            actualBlock[channelIndex] += actualPixels[pixelIndex][channelIndex] / (BLOCK_SIZE_PIXELS * BLOCK_SIZE_PIXELS);
                        }
                    }
                }
                for (int channelIndex = 0; channelIndex < CHANNEL_COUNT; channelIndex++) {
                    double delta = Math.abs(referenceBlock[channelIndex] - actualBlock[channelIndex]);
                    maxDelta = Math.max(maxDelta, delta);
                    deltaSum += delta;
                    deltaCount++;
                }
            }
        }
        return new BlockComparison(maxDelta, deltaSum / deltaCount);
    }

    private static double averageColorDifference(double[][] referencePixels, double[][] actualPixels) {
        double[] referenceSums = channelSums(referencePixels);
        double[] actualSums = channelSums(actualPixels);
        if (referenceSums[CHANNEL_ALPHA] == 0.0 || actualSums[CHANNEL_ALPHA] == 0.0) {
            return Double.POSITIVE_INFINITY;
        }
        double maxDifference = 0.0;
        for (int channelIndex = CHANNEL_RED; channelIndex < CHANNEL_COUNT; channelIndex++) {
            double referenceAverage = referenceSums[channelIndex] * 255.0 / referenceSums[CHANNEL_ALPHA];
            double actualAverage = actualSums[channelIndex] * 255.0 / actualSums[CHANNEL_ALPHA];
            maxDifference = Math.max(maxDifference, Math.abs(referenceAverage - actualAverage));
        }
        return maxDifference;
    }

    private static double relativeAlphaCoverageDifference(double[][] referencePixels, double[][] actualPixels) {
        double referenceAlpha = channelSums(referencePixels)[CHANNEL_ALPHA];
        double actualAlpha = channelSums(actualPixels)[CHANNEL_ALPHA];
        if (referenceAlpha == 0.0) {
            return Double.POSITIVE_INFINITY;
        }
        return Math.abs(referenceAlpha - actualAlpha) / referenceAlpha;
    }

    private static double[] channelSums(double[][] pixels) {
        double[] sums = new double[CHANNEL_COUNT];
        for (double[] pixel : pixels) {
            for (int channelIndex = 0; channelIndex < CHANNEL_COUNT; channelIndex++) {
                sums[channelIndex] += pixel[channelIndex];
            }
        }
        return sums;
    }

    private static int countUnmatchedPixels(double[][] sourcePixels, double[][] targetPixels) {
        int unmatchedPixels = 0;
        for (int rowIndex = 0; rowIndex < EXPECTED_SIZE_PIXELS; rowIndex++) {
            for (int columnIndex = 0; columnIndex < EXPECTED_SIZE_PIXELS; columnIndex++) {
                double[] sourcePixel = sourcePixels[rowIndex * EXPECTED_SIZE_PIXELS + columnIndex];
                double minDelta = Double.POSITIVE_INFINITY;
                for (int deltaRow = -1; deltaRow <= 1; deltaRow++) {
                    for (int deltaColumn = -1; deltaColumn <= 1; deltaColumn++) {
                        int targetColumn = columnIndex + deltaColumn;
                        int targetRow = rowIndex + deltaRow;
                        if (targetColumn < 0
                                || targetColumn >= EXPECTED_SIZE_PIXELS
                                || targetRow < 0
                                || targetRow >= EXPECTED_SIZE_PIXELS) {
                            continue;
                        }
                        double[] targetPixel = targetPixels[targetRow * EXPECTED_SIZE_PIXELS + targetColumn];
                        double pixelDelta = 0.0;
                        for (int channelIndex = 0; channelIndex < CHANNEL_COUNT; channelIndex++) {
                            pixelDelta = Math.max(
                                    pixelDelta,
                                    Math.abs(sourcePixel[channelIndex] - targetPixel[channelIndex])
                            );
                        }
                        minDelta = Math.min(minDelta, pixelDelta);
                    }
                }
                if (minDelta > PIXEL_MISMATCH_THRESHOLD) {
                    unmatchedPixels++;
                }
            }
        }
        return unmatchedPixels;
    }

    private static ImageBounds bounds(RgbaPngImage image, int minAlpha) {
        int minX = EXPECTED_SIZE_PIXELS;
        int minY = EXPECTED_SIZE_PIXELS;
        int maxX = -1;
        int maxY = -1;
        for (int rowIndex = 0; rowIndex < EXPECTED_SIZE_PIXELS; rowIndex++) {
            for (int columnIndex = 0; columnIndex < EXPECTED_SIZE_PIXELS; columnIndex++) {
                if ((image.argbAt(columnIndex, rowIndex) >>> 24) >= minAlpha) {
                    minX = Math.min(minX, columnIndex);
                    minY = Math.min(minY, rowIndex);
                    maxX = Math.max(maxX, columnIndex);
                    maxY = Math.max(maxY, rowIndex);
                }
            }
        }
        return maxX < 0 ? null : new ImageBounds(minX, minY, maxX, maxY);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static String format(String pattern, Object... arguments) {
        return String.format(Locale.ROOT, pattern, arguments);
    }

    private record BlockComparison(double maxDelta, double meanDelta) {}

    private record ImageBounds(int minX, int minY, int maxX, int maxY) {}
}

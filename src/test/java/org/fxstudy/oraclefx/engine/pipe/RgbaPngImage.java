package org.fxstudy.oraclefx.engine.pipe;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/**
 * Тестовый декодер PNG в ARGB без AWT/JavaFX Toolkit.
 */
final class RgbaPngImage {
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final int CHUNK_HEADER_BYTES = 8;
    private static final int CHUNK_CRC_BYTES = 4;
    private static final int BYTES_PER_PIXEL = 4;
    private static final int IHDR_DATA_LENGTH = 13;
    private static final int BIT_DEPTH_8 = 8;
    private static final int COLOR_TYPE_RGBA = 6;
    private final int width;
    private final int height;
    private final int[] argbPixels;

    private RgbaPngImage(int width, int height, int[] argbPixels) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Некорректный размер изображения: " + width + "x" + height);
        }
        if (argbPixels.length != width * height) {
            throw new IllegalArgumentException("Число пикселей не совпадает с размером " + width + "x" + height);
        }
        this.width = width;
        this.height = height;
        this.argbPixels = argbPixels;
    }

    static RgbaPngImage of(int width, int height, int[] argbPixels) {
        return new RgbaPngImage(width, height, argbPixels.clone());
    }

    int width() {
        return width;
    }

    int height() {
        return height;
    }

    int argbAt(int columnIndex, int rowIndex) {
        return argbPixels[rowIndex * width + columnIndex];
    }

    int[] toArgbArray() {
        return argbPixels.clone();
    }

    static RgbaPngImage decode(byte[] bytes, String source) {
        if (bytes.length < PNG_SIGNATURE.length
                || !Arrays.equals(PNG_SIGNATURE, Arrays.copyOf(bytes, PNG_SIGNATURE.length))) {
            throw pngError(source, "неверная сигнатура PNG");
        }
        int offset = PNG_SIGNATURE.length;
        int width = -1;
        int height = -1;
        boolean sawHeader = false;
        boolean sawEnd = false;
        ByteArrayOutputStream compressedData = new ByteArrayOutputStream();
        while (offset < bytes.length) {
            if (offset + CHUNK_HEADER_BYTES + CHUNK_CRC_BYTES > bytes.length) {
                throw pngError(source, "обрезанный PNG-чанк на смещении " + offset);
            }
            int chunkLength = readBigEndianInt(bytes, offset);
            if (chunkLength < 0 || offset + CHUNK_HEADER_BYTES + chunkLength + CHUNK_CRC_BYTES > bytes.length) {
                throw pngError(source, "некорректная длина PNG-чанка на смещении " + offset);
            }
            offset += 4;
            String chunkType = new String(bytes, offset, 4, StandardCharsets.US_ASCII);
            offset += 4;
            byte[] chunkData = Arrays.copyOfRange(bytes, offset, offset + chunkLength);
            offset += chunkLength;
            int storedCrc = readBigEndianInt(bytes, offset);
            offset += CHUNK_CRC_BYTES;
            CRC32 crc = new CRC32();
            crc.update(chunkType.getBytes(StandardCharsets.US_ASCII));
            crc.update(chunkData);
            if ((int) crc.getValue() != storedCrc) {
                throw pngError(source, "неверная CRC чанка " + chunkType);
            }
            switch (chunkType) {
                case "IHDR" -> {
                    if (sawHeader) {
                        throw pngError(source, "повторный IHDR");
                    }
                    sawHeader = true;
                    if (chunkLength != IHDR_DATA_LENGTH) {
                        throw pngError(source, "некорректная длина IHDR: " + chunkLength);
                    }
                    width = readBigEndianInt(chunkData, 0);
                    height = readBigEndianInt(chunkData, 4);
                    int bitDepth = chunkData[8] & 0xFF;
                    int colorType = chunkData[9] & 0xFF;
                    int compressionMethod = chunkData[10] & 0xFF;
                    int filterMethod = chunkData[11] & 0xFF;
                    int interlaceMethod = chunkData[12] & 0xFF;
                    if (width <= 0 || height <= 0) {
                        throw pngError(source, "некорректный размер IHDR: " + width + "x" + height);
                    }
                    if (bitDepth != BIT_DEPTH_8) {
                        throw pngError(source, "ожидается 8-битный PNG, получено " + bitDepth);
                    }
                    if (colorType != COLOR_TYPE_RGBA) {
                        throw pngError(source, "ожидается RGBA PNG, получено colorType=" + colorType);
                    }
                    if (compressionMethod != 0 || filterMethod != 0 || interlaceMethod != 0) {
                        throw pngError(source, "неподдерживаемые параметры PNG");
                    }
                }
                case "IDAT" -> {
                    if (!sawHeader) {
                        throw pngError(source, "IDAT до IHDR");
                    }
                    compressedData.writeBytes(chunkData);
                }
                case "IEND" -> {
                    if (!sawHeader) {
                        throw pngError(source, "IEND до IHDR");
                    }
                    if (chunkLength != 0) {
                        throw pngError(source, "непустой IEND");
                    }
                    sawEnd = true;
                    if (offset != bytes.length) {
                        throw pngError(source, "лишние байты после IEND");
                    }
                }
                default -> throw pngError(source, "неожиданный PNG-чанк: " + chunkType);
            }
        }
        if (!sawHeader) {
            throw pngError(source, "нет IHDR");
        }
        if (!sawEnd) {
            throw pngError(source, "нет IEND");
        }
        return new RgbaPngImage(width, height, decodePixels(compressedData.toByteArray(), width, height, source));
    }

    private static int[] decodePixels(byte[] compressedData, int width, int height, String source) {
        int stride = width * BYTES_PER_PIXEL;
        int expectedLength = height * (stride + 1);
        byte[] scanlines = new byte[expectedLength];
        Inflater inflater = new Inflater();
        try {
            inflater.setInput(compressedData);
            int inflatedLength = inflater.inflate(scanlines);
            if (inflatedLength != expectedLength || !inflater.finished()) {
                throw pngError(source, "некорректный поток IDAT");
            }
        } catch (DataFormatException exception) {
            throw new AssertionError(source + ": повреждённый поток IDAT", exception);
        } finally {
            inflater.end();
        }
        int[] pixels = new int[width * height];
        byte[] previousRow = new byte[stride];
        for (int rowIndex = 0; rowIndex < height; rowIndex++) {
            int rowStart = rowIndex * (stride + 1);
            int filterType = scanlines[rowStart] & 0xFF;
            int currentStart = rowStart + 1;
            for (int columnIndex = 0; columnIndex < stride; columnIndex++) {
                int raw = scanlines[currentStart + columnIndex] & 0xFF;
                int left =
                        columnIndex >= BYTES_PER_PIXEL
                        ? scanlines[currentStart + columnIndex - BYTES_PER_PIXEL] & 0xFF
                        : 0;
                int up = previousRow[columnIndex] & 0xFF;
                int upLeft = columnIndex >= BYTES_PER_PIXEL ? previousRow[columnIndex - BYTES_PER_PIXEL] & 0xFF : 0;
                int reconstructed = switch (filterType) {
                    case 0 -> raw;
                    case 1 -> raw + left;
                    case 2 -> raw + up;
                    case 3 -> raw + (left + up) / 2;
                    case 4 -> raw + paeth(left, up, upLeft);
                    default -> throw pngError(source, "неподдерживаемый фильтр PNG: " + filterType);
                };
                scanlines[currentStart + columnIndex] = (byte) reconstructed;
            }
            for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                int pixelOffset = currentStart + columnIndex * BYTES_PER_PIXEL;
                int red = scanlines[pixelOffset] & 0xFF;
                int green = scanlines[pixelOffset + 1] & 0xFF;
                int blue = scanlines[pixelOffset + 2] & 0xFF;
                int alpha = scanlines[pixelOffset + 3] & 0xFF;
                pixels[rowIndex * width + columnIndex] = (alpha << 24) | (red << 16) | (green << 8) | blue;
            }
            System.arraycopy(scanlines, currentStart, previousRow, 0, stride);
        }
        return pixels;
    }

    private static int paeth(int left, int up, int upLeft) {
        int predictor = left + up - upLeft;
        int leftDistance = Math.abs(predictor - left);
        int upDistance = Math.abs(predictor - up);
        int upLeftDistance = Math.abs(predictor - upLeft);
        if (leftDistance <= upDistance && leftDistance <= upLeftDistance) {
            return left;
        }
        if (upDistance <= upLeftDistance) {
            return up;
        }
        return upLeft;
    }

    private static int readBigEndianInt(byte[] bytes, int offset) {
        return ((bytes[offset] & 0xFF) << 24)
                | ((bytes[offset + 1] & 0xFF) << 16)
                | ((bytes[offset + 2] & 0xFF) << 8)
                | (bytes[offset + 3] & 0xFF);
    }

    private static AssertionError pngError(String source, String message) {
        return new AssertionError(source + ": " + message);
    }
}

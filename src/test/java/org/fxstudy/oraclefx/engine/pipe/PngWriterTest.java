package org.fxstudy.oraclefx.engine.pipe;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PngWriterTest {
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final int CHUNK_HEADER_BYTES = 8;
    private static final int CHUNK_CRC_BYTES = 4;
    private static final int COLOR_TYPE_RGBA = 6;
    private static final int BIT_DEPTH = 8;

    @Test
    void writesValidRgbaPngWithExpectedPixels(@TempDir Path tempDir) throws Exception {
        int imageWidth = 2;
        int imageHeight = 2;
        int[] expectedArgbPixels = {0xFF102030, 0xFF112233, 0x00000000, 0xFFFFFFFF};
        WritableImage image = new WritableImage(imageWidth, imageHeight);
        PixelWriter pixelWriter = image.getPixelWriter();
        for (int rowIndex = 0; rowIndex < imageHeight; rowIndex++) {
            for (int columnIndex = 0; columnIndex < imageWidth; columnIndex++) {
                int pixelIndex = rowIndex * imageWidth + columnIndex;
                pixelWriter.setArgb(columnIndex, rowIndex, expectedArgbPixels[pixelIndex]);
            }
        }
        Path output = tempDir.resolve("sample.png");

        PngWriter.write(output, image);

        byte[] bytes = Files.readAllBytes(output);
        Assertions.assertArrayEquals(PNG_SIGNATURE, Arrays.copyOf(bytes, PNG_SIGNATURE.length));
        ParsedPng parsedPng = parsePng(bytes);
        Assertions.assertEquals(imageWidth, parsedPng.width());
        Assertions.assertEquals(imageHeight, parsedPng.height());
        Assertions.assertEquals(BIT_DEPTH, parsedPng.bitDepth());
        Assertions.assertEquals(COLOR_TYPE_RGBA, parsedPng.colorType());
        Assertions.assertEquals(0, parsedPng.compressionMethod());
        Assertions.assertEquals(0, parsedPng.filterMethod());
        Assertions.assertEquals(0, parsedPng.interlaceMethod());
        Assertions.assertTrue(parsedPng.sawEndChunk());
        Assertions.assertArrayEquals(
                expectedScanlines(expectedArgbPixels, imageWidth, imageHeight),
                inflate(parsedPng.compressedData(), imageHeight * (1 + imageWidth * 4))
        );
    }

    private static ParsedPng parsePng(byte[] bytes) throws IOException {
        int offset = PNG_SIGNATURE.length;
        int width = -1;
        int height = -1;
        int bitDepth = -1;
        int colorType = -1;
        int compressionMethod = -1;
        int filterMethod = -1;
        int interlaceMethod = -1;
        boolean sawHeader = false;
        boolean sawEndChunk = false;
        ByteArrayOutputStream compressedData = new ByteArrayOutputStream();
        while (offset < bytes.length) {
            Assertions.assertTrue(
                    offset + CHUNK_HEADER_BYTES + CHUNK_CRC_BYTES <= bytes.length,
                    "Обрезанный PNG-чанк на смещении " + offset
            );
            int chunkLength = readBigEndianInt(bytes, offset);
            offset += 4;
            String chunkType = new String(bytes, offset, 4, StandardCharsets.US_ASCII);
            offset += 4;
            Assertions.assertTrue(offset + chunkLength + CHUNK_CRC_BYTES <= bytes.length, chunkType);
            byte[] chunkData = Arrays.copyOfRange(bytes, offset, offset + chunkLength);
            offset += chunkLength;
            int storedCrc = readBigEndianInt(bytes, offset);
            offset += CHUNK_CRC_BYTES;
            CRC32 crc = new CRC32();
            crc.update(chunkType.getBytes(StandardCharsets.US_ASCII));
            crc.update(chunkData);
            Assertions.assertEquals((int) crc.getValue(), storedCrc, "CRC чанка " + chunkType);
            switch (chunkType) {
                case "IHDR" -> {
                    sawHeader = true;
                    Assertions.assertEquals(13, chunkLength);
                    width = readBigEndianInt(chunkData, 0);
                    height = readBigEndianInt(chunkData, 4);
                    bitDepth = chunkData[8] & 0xFF;
                    colorType = chunkData[9] & 0xFF;
                    compressionMethod = chunkData[10] & 0xFF;
                    filterMethod = chunkData[11] & 0xFF;
                    interlaceMethod = chunkData[12] & 0xFF;
                }
                case "IDAT" -> compressedData.writeBytes(chunkData);
                case "IEND" -> {
                    Assertions.assertEquals(0, chunkLength);
                    sawEndChunk = true;
                }
                default -> Assertions.fail("Неожиданный PNG-чанк: " + chunkType);
            }
        }
        Assertions.assertTrue(sawHeader, "Нет IHDR");
        Assertions.assertEquals(bytes.length, offset, "Лишние байты после PNG");
        return new ParsedPng(
                width,
                height,
                bitDepth,
                colorType,
                compressionMethod,
                filterMethod,
                interlaceMethod,
                compressedData.toByteArray(),
                sawEndChunk
        );
    }

    private static byte[] expectedScanlines(int[] argbPixels, int imageWidth, int imageHeight) {
        ByteArrayOutputStream scanlines = new ByteArrayOutputStream();
        for (int rowIndex = 0; rowIndex < imageHeight; rowIndex++) {
            scanlines.write(0);
            for (int columnIndex = 0; columnIndex < imageWidth; columnIndex++) {
                int argb = argbPixels[rowIndex * imageWidth + columnIndex];
                scanlines.write((argb >>> 16) & 0xFF);
                scanlines.write((argb >>> 8) & 0xFF);
                scanlines.write(argb & 0xFF);
                scanlines.write((argb >>> 24) & 0xFF);
            }
        }
        return scanlines.toByteArray();
    }

    private static byte[] inflate(byte[] compressedData, int expectedLength) throws IOException {
        Inflater inflater = new Inflater();
        inflater.setInput(compressedData);
        byte[] inflated = new byte[expectedLength];
        try {
            int inflatedLength = inflater.inflate(inflated);
            Assertions.assertEquals(expectedLength, inflatedLength);
            Assertions.assertTrue(inflater.finished(), "Поток IDAT не завершён");
            return inflated;
        } catch (DataFormatException exception) {
            throw new IOException("Повреждённый поток IDAT", exception);
        } finally {
            inflater.end();
        }
    }

    private static int readBigEndianInt(byte[] bytes, int offset) {
        return ((bytes[offset] & 0xFF) << 24)
                | ((bytes[offset + 1] & 0xFF) << 16)
                | ((bytes[offset + 2] & 0xFF) << 8)
                | (bytes[offset + 3] & 0xFF);
    }

    private record ParsedPng(
            int width,
            int height,
            int bitDepth,
            int colorType,
            int compressionMethod,
            int filterMethod,
            int interlaceMethod,
            byte[] compressedData,
            boolean sawEndChunk
    ) {}
}

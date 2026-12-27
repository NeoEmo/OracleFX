package org.fxstudy.oraclefx.engine.pipe;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;

/**
 * Записывает изображение JavaFX в PNG без зависимости от java.desktop.
 */
public final class PngWriter {
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final int BYTES_PER_PIXEL = 4;
    private static final int PNG_BIT_DEPTH = 8;
    private static final int PNG_COLOR_TYPE_RGBA = 6;
    private static final int PNG_FILTER_NONE = 0;
    private static final int IHDR_DATA_LENGTH = 13;

    private PngWriter() {
    }

    public static void write(Path outputPath, Image image) throws IOException {
        int imageWidth = (int) image.getWidth();
        int imageHeight = (int) image.getHeight();
        PixelReader pixelReader = image.getPixelReader();
        ByteArrayOutputStream compressedData = new ByteArrayOutputStream();
        try (DeflaterOutputStream compressor =
                new DeflaterOutputStream(compressedData, new Deflater(Deflater.DEFAULT_COMPRESSION))) {
            byte[] scanline = new byte[imageWidth * BYTES_PER_PIXEL + 1];
            for (int rowIndex = 0; rowIndex < imageHeight; rowIndex++) {
                scanline[0] = PNG_FILTER_NONE;
                int offset = 1;
                for (int columnIndex = 0; columnIndex < imageWidth; columnIndex++) {
                    int pixelColor = pixelReader.getArgb(columnIndex, rowIndex);
                    scanline[offset++] = (byte) (pixelColor >>> 16);
                    scanline[offset++] = (byte) (pixelColor >>> 8);
                    scanline[offset++] = (byte) pixelColor;
                    scanline[offset++] = (byte) (pixelColor >>> 24);
                }
                compressor.write(scanline);
            }
        }
        try (DataOutputStream output = new DataOutputStream(Files.newOutputStream(outputPath))) {
            output.write(PNG_SIGNATURE);
            writeChunk(output, "IHDR", imageHeader(imageWidth, imageHeight));
            writeChunk(output, "IDAT", compressedData.toByteArray());
            writeChunk(output, "IEND", new byte[0]);
        }
    }

    private static byte[] imageHeader(int width, int height) throws IOException {
        ByteArrayOutputStream headerBytes = new ByteArrayOutputStream(IHDR_DATA_LENGTH);
        DataOutputStream headerOutput = new DataOutputStream(headerBytes);
        headerOutput.writeInt(width);
        headerOutput.writeInt(height);
        headerOutput.writeByte(PNG_BIT_DEPTH);
        headerOutput.writeByte(PNG_COLOR_TYPE_RGBA);
        headerOutput.writeByte(0);
        headerOutput.writeByte(0);
        headerOutput.writeByte(0);
        return headerBytes.toByteArray();
    }

    private static void writeChunk(OutputStream output, String chunkType, byte[] chunkData) throws IOException {
        byte[] chunkTypeBytes = chunkType.getBytes(StandardCharsets.US_ASCII);
        DataOutputStream chunkOutput = new DataOutputStream(output);
        chunkOutput.writeInt(chunkData.length);
        chunkOutput.write(chunkTypeBytes);
        chunkOutput.write(chunkData);
        CRC32 checksum = new CRC32();
        checksum.update(chunkTypeBytes);
        checksum.update(chunkData);
        chunkOutput.writeInt((int) checksum.getValue());
        chunkOutput.flush();
    }
}

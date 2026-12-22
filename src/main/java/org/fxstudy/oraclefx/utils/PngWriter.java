package org.fxstudy.oraclefx.utils;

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
final class PngWriter {
    private static final byte[] SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    private PngWriter() {
    }

    static void write(Path target, Image image) throws IOException {
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        PixelReader reader = image.getPixelReader();
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        try (DeflaterOutputStream deflater =
                new DeflaterOutputStream(compressed, new Deflater(Deflater.DEFAULT_COMPRESSION))) {
            byte[] row = new byte[width * 4 + 1];
            for (int y = 0; y < height; y++) {
                row[0] = 0;
                int offset = 1;
                for (int x = 0; x < width; x++) {
                    int argb = reader.getArgb(x, y);
                    row[offset++] = (byte) (argb >>> 16);
                    row[offset++] = (byte) (argb >>> 8);
                    row[offset++] = (byte) argb;
                    row[offset++] = (byte) (argb >>> 24);
                }
                deflater.write(row);
            }
        }
        try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(target))) {
            out.write(SIGNATURE);
            writeChunk(out, "IHDR", ihdr(width, height));
            writeChunk(out, "IDAT", compressed.toByteArray());
            writeChunk(out, "IEND", new byte[0]);
        }
    }

    private static byte[] ihdr(int width, int height) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(13);
        DataOutputStream data = new DataOutputStream(bytes);
        data.writeInt(width);
        data.writeInt(height);
        data.writeByte(8);
        data.writeByte(6);
        data.writeByte(0);
        data.writeByte(0);
        data.writeByte(0);
        return bytes.toByteArray();
    }

    private static void writeChunk(OutputStream output, String type, byte[] data) throws IOException {
        byte[] typeBytes = type.getBytes(StandardCharsets.US_ASCII);
        DataOutputStream out = new DataOutputStream(output);
        out.writeInt(data.length);
        out.write(typeBytes);
        out.write(data);
        CRC32 crc = new CRC32();
        crc.update(typeBytes);
        crc.update(data);
        out.writeInt((int) crc.getValue());
        out.flush();
    }
}

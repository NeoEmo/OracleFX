package org.fxstudy.oraclefx.ui.internal;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class AppCursorsTest {
    private static final long TOOLKIT_START_TIMEOUT_SECONDS = 5L;
    private static boolean isFxToolkitStarted;

    @BeforeAll
    static void startFxToolkit() throws InterruptedException {
        try {
            CountDownLatch startupLatch = new CountDownLatch(1);
            Platform.startup(startupLatch::countDown);
            isFxToolkitStarted = startupLatch.await(TOOLKIT_START_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (RuntimeException | LinkageError exception) {
            isFxToolkitStarted = false;
        }
        Assumptions.assumeTrue(isFxToolkitStarted, "JavaFX toolkit недоступен в headless-окружении");
    }

    @AfterAll
    static void stopFxToolkit() {
        if (isFxToolkitStarted) {
            Platform.exit();
        }
    }

    @Test
    void loadsDefaultAndInteractivePngCursorsWithSharedHotspot() {
        Cursor defaultCursor = AppCursors.defaultCursor();
        Cursor interactiveCursor = AppCursors.interactiveCursor();

        Assertions.assertInstanceOf(ImageCursor.class, defaultCursor);
        Assertions.assertInstanceOf(ImageCursor.class, interactiveCursor);
        Assertions.assertNotSame(defaultCursor, interactiveCursor);
        Assertions.assertSame(defaultCursor, AppCursors.defaultCursor());
        Assertions.assertSame(interactiveCursor, AppCursors.interactiveCursor());
        Image defaultImage = assertCursorImage((ImageCursor) defaultCursor);
        Image interactiveImage = assertCursorImage((ImageCursor) interactiveCursor);
        Assertions.assertNotSame(defaultImage, interactiveImage);
        Assertions.assertTrue(cursorImagesDiffer(defaultImage, interactiveImage), "PNG курсоров различаются");
    }

    @Test
    void fallsBackToSystemCursorsWhenPngIsMissing() {
        Assertions.assertSame(
                Cursor.DEFAULT,
                AppCursors.loadCursor(ResourcePaths.cursor("missing-default.png"), Cursor.DEFAULT)
        );
        Assertions.assertSame(
                Cursor.HAND,
                AppCursors.loadCursor(ResourcePaths.cursor("missing-interactive.png"), Cursor.HAND)
        );
    }

    private static Image assertCursorImage(ImageCursor imageCursor) {
        Image image = imageCursor.getImage();
        Assertions.assertNotNull(image);
        Assertions.assertFalse(image.isError());
        Assertions.assertEquals(AppCursors.IMAGE_SIZE_PIXELS, image.getWidth(), 0.5);
        Assertions.assertEquals(AppCursors.IMAGE_SIZE_PIXELS, image.getHeight(), 0.5);
        Assertions.assertEquals(AppCursors.HOTSPOT_X_PIXELS, imageCursor.getHotspotX(), 0.001);
        Assertions.assertEquals(AppCursors.HOTSPOT_Y_PIXELS, imageCursor.getHotspotY(), 0.001);
        PixelReader pixels = image.getPixelReader();
        Assertions.assertNotNull(pixels);
        int imageSize = (int) image.getWidth();
        Assertions.assertEquals(0, pixels.getArgb(0, 0) >>> 24, "прозрачный левый верхний угол PNG");
        Assertions.assertEquals(0, pixels.getArgb(imageSize - 1, 0) >>> 24, "прозрачный правый верхний угол PNG");
        Assertions.assertEquals(0, pixels.getArgb(0, imageSize - 1) >>> 24, "прозрачный левый нижний угол PNG");
        Assertions.assertEquals(
                0,
                pixels.getArgb(imageSize - 1, imageSize - 1) >>> 24,
                "прозрачный правый нижний угол PNG"
        );
        Assertions.assertTrue(countOpaquePixels(pixels, imageSize) > 0, "в PNG есть непрозрачные пиксели курсора");
        return image;
    }

    private static int countOpaquePixels(PixelReader pixels, int imageSize) {
        int opaquePixelCount = 0;
        for (int rowIndex = 0; rowIndex < imageSize; rowIndex++) {
            for (int columnIndex = 0; columnIndex < imageSize; columnIndex++) {
                if ((pixels.getArgb(columnIndex, rowIndex) >>> 24) > 0) {
                    opaquePixelCount++;
                }
            }
        }
        return opaquePixelCount;
    }

    private static boolean cursorImagesDiffer(Image defaultImage, Image interactiveImage) {
        PixelReader defaultPixels = defaultImage.getPixelReader();
        PixelReader interactivePixels = interactiveImage.getPixelReader();
        int width = (int) defaultImage.getWidth();
        int height = (int) defaultImage.getHeight();
        for (int rowIndex = 0; rowIndex < height; rowIndex++) {
            for (int columnIndex = 0; columnIndex < width; columnIndex++) {
                if (defaultPixels.getArgb(columnIndex, rowIndex) != interactivePixels.getArgb(columnIndex, rowIndex)) {
                    return true;
                }
            }
        }
        return false;
    }
}

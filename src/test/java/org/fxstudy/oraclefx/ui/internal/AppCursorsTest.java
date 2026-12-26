package org.fxstudy.oraclefx.ui.internal;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.control.TextArea;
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
        Image defaultImage =
                assertCursorImage(
                        (ImageCursor) defaultCursor,
                        AppCursors.HOTSPOT_X_PIXELS,
                        AppCursors.HOTSPOT_Y_PIXELS
        );
        Image interactiveImage = assertCursorImage(
                (ImageCursor) interactiveCursor,
                AppCursors.HOTSPOT_X_PIXELS,
                AppCursors.HOTSPOT_Y_PIXELS
        );
        Assertions.assertNotSame(defaultImage, interactiveImage);
        Assertions.assertTrue(cursorImagesDiffer(defaultImage, interactiveImage), "PNG курсоров различаются");
    }

    @Test
    void loadsTextPngCursorWithOwnHotspotAndDistinctImage() {
        Cursor defaultCursor = AppCursors.defaultCursor();
        Cursor interactiveCursor = AppCursors.interactiveCursor();
        Cursor textCursor = AppCursors.textCursor();

        Assertions.assertInstanceOf(ImageCursor.class, textCursor);
        Assertions.assertSame(textCursor, AppCursors.textCursor());
        Assertions.assertNotSame(defaultCursor, textCursor);
        Assertions.assertNotSame(interactiveCursor, textCursor);
        Image textImage = assertCursorImage(
                (ImageCursor) textCursor,
                AppCursors.TEXT_HOTSPOT_X_PIXELS,
                AppCursors.TEXT_HOTSPOT_Y_PIXELS
        );
        Image defaultImage = ((ImageCursor) defaultCursor).getImage();
        Image interactiveImage = ((ImageCursor) interactiveCursor).getImage();
        Assertions.assertNotSame(defaultImage, textImage);
        Assertions.assertNotSame(interactiveImage, textImage);
        Assertions.assertTrue(cursorImagesDiffer(defaultImage, textImage), "text-курсор отличается от default");
        Assertions.assertTrue(cursorImagesDiffer(interactiveImage, textImage), "text-курсор отличается от interactive");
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
        Assertions.assertSame(Cursor.TEXT, AppCursors.loadCursor(ResourcePaths.cursor("missing-text.png"), Cursor.TEXT));
        Assertions.assertSame(
                Cursor.TEXT,
                AppCursors.loadCursor(
                        ResourcePaths.cursor("missing-text.png"),
                        Cursor.TEXT,
                        AppCursors.TEXT_HOTSPOT_X_PIXELS,
                        AppCursors.TEXT_HOTSPOT_Y_PIXELS
                )
        );
    }

    @Test
    void readOnlyTextAreaGetsMagicCursorAndRejectsSelection() throws Exception {
        AtomicReference<Throwable> failure = new AtomicReference<>();
        CountDownLatch completionLatch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                String content = "магический текст предсказания";
                TextArea textArea = new TextArea(content);
                AppCursors.applyReadOnlyTextAreaPolicy(textArea);

                Assertions.assertFalse(textArea.isEditable(), "read-only область не редактируется");
                Assertions.assertSame(AppCursors.defaultCursor(), textArea.getCursor());
                textArea.selectAll();
                Assertions.assertTrue(textArea.getSelectedText().isEmpty(), "выделение всей области сбрасывается");
                textArea.selectRange(0, 5);
                Assertions.assertTrue(textArea.getSelectedText().isEmpty(), "выделение диапазона сбрасывается");
                Assertions.assertEquals(content, textArea.getText(), "текст области не меняется");
            } catch (Throwable throwable) {
                failure.set(throwable);
            } finally {
                completionLatch.countDown();
            }
        });
        Assertions.assertTrue(
                completionLatch.await(TOOLKIT_START_TIMEOUT_SECONDS, TimeUnit.SECONDS),
                "проверка read-only политики не завершилась вовремя"
        );
        if (failure.get() != null) {
            throw new AssertionError(failure.get());
        }
    }

    private static Image assertCursorImage(ImageCursor imageCursor, double hotspotX, double hotspotY) {
        Image image = imageCursor.getImage();
        Assertions.assertNotNull(image);
        Assertions.assertFalse(image.isError());
        Assertions.assertEquals(AppCursors.IMAGE_SIZE_PIXELS, image.getWidth(), 0.5);
        Assertions.assertEquals(AppCursors.IMAGE_SIZE_PIXELS, image.getHeight(), 0.5);
        Assertions.assertEquals(hotspotX, imageCursor.getHotspotX(), 0.001);
        Assertions.assertEquals(hotspotY, imageCursor.getHotspotY(), 0.001);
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

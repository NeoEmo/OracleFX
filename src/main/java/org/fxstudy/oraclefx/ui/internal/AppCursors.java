package org.fxstudy.oraclefx.ui.internal;

import java.net.URL;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import org.fxstudy.oraclefx.resources.ResourcePaths;

/**
 * Лениво загружает PNG-курсоры приложения и применяет единый визуальный
 * контракт: спокойный магический курсор по умолчанию, выразительный
 * интерактивный для кликабельных элементов и системный текстовый в полях ввода.
 * При недоступности PNG безопасно откатывается к системным курсорам.
 */
public final class AppCursors {
    public static final double IMAGE_SIZE_PIXELS = 32.0;
    public static final double HOTSPOT_X_PIXELS = 4.0;
    public static final double HOTSPOT_Y_PIXELS = 4.0;
    private static final String DEFAULT_CURSOR_FILE_NAME = "default.png";
    private static final String INTERACTIVE_CURSOR_FILE_NAME = "interactive.png";
    private static Cursor defaultCursor;
    private static Cursor interactiveCursor;

    private AppCursors() {
    }

    /**
     * Возвращает кэшированный спокойный магический курсор или {@link Cursor#DEFAULT}.
     */
    public static Cursor defaultCursor() {
        if (defaultCursor == null) {
            defaultCursor = loadCursor(ResourcePaths.cursor(DEFAULT_CURSOR_FILE_NAME), Cursor.DEFAULT);
        }
        return defaultCursor;
    }

    /**
     * Возвращает кэшированный выразительный интерактивный курсор или {@link Cursor#HAND}.
     */
    public static Cursor interactiveCursor() {
        if (interactiveCursor == null) {
            interactiveCursor = loadCursor(ResourcePaths.cursor(INTERACTIVE_CURSOR_FILE_NAME), Cursor.HAND);
        }
        return interactiveCursor;
    }

    /**
     * Применяет спокойный магический курсор к сцене и корневому узлу, чтобы его
     * наследовали все элементы без собственного курсора.
     */
    public static void applyDefaultCursor(Scene scene) {
        if (scene == null) {
            return;
        }
        Cursor cursor = defaultCursor();
        scene.setCursor(cursor);
        Parent root = scene.getRoot();
        if (root != null) {
            root.setCursor(cursor);
        }
    }

    public static void applyInteractiveCursor(Node node) {
        if (node == null) {
            return;
        }
        Cursor cursor = interactiveCursor();
        if (!cursor.equals(node.getCursor())) {
            node.setCursor(cursor);
        }
    }

    public static void applyTextCursor(Node node) {
        if (node == null) {
            return;
        }
        if (!Cursor.TEXT.equals(node.getCursor())) {
            node.setCursor(Cursor.TEXT);
        }
    }

    static Cursor loadCursor(String resourcePath, Cursor fallback) {
        try {
            URL cursorUrl = AppCursors.class.getResource(resourcePath);
            if (cursorUrl == null) {
                return fallback;
            }
            Image cursorImage = new Image(cursorUrl.toExternalForm());
            if (cursorImage.isError() || cursorImage.getWidth() <= 0.0 || cursorImage.getHeight() <= 0.0) {
                return fallback;
            }
            return new ImageCursor(cursorImage, HOTSPOT_X_PIXELS, HOTSPOT_Y_PIXELS);
        } catch (RuntimeException | LinkageError _) {
            return fallback;
        }
    }
}

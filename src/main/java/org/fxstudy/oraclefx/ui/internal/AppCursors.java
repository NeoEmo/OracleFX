package org.fxstudy.oraclefx.ui.internal;

import java.net.URL;
import java.util.EnumSet;
import java.util.Set;
import javafx.scene.Cursor;
import javafx.scene.ImageCursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import org.fxstudy.oraclefx.resources.ResourcePaths;

/**
 * Лениво загружает PNG-курсоры приложения и применяет единый визуальный
 * контракт: спокойный магический курсор по умолчанию, выразительный
 * интерактивный для кликабельных элементов и кастомный курсор выделения
 * в полях ввода. Read-only области получают спокойный магический курсор и
 * запрет выделения текста без потери прокрутки. При недоступности PNG
 * безопасно откатывается к системным курсорам.
 */
public final class AppCursors {
    public static final double IMAGE_SIZE_PIXELS = 32.0;
    public static final double HOTSPOT_X_PIXELS = 4.0;
    public static final double HOTSPOT_Y_PIXELS = 4.0;
    public static final double TEXT_HOTSPOT_X_PIXELS = 16.0;
    public static final double TEXT_HOTSPOT_Y_PIXELS = 16.0;
    private static final String READ_ONLY_POLICY_PROPERTY = "oraclefx.readOnlyTextAreaPolicy";
    private static final Set<KeyCode> SELECTION_NAVIGATION_KEYS = EnumSet.of(
            KeyCode.LEFT,
            KeyCode.RIGHT,
            KeyCode.UP,
            KeyCode.DOWN,
            KeyCode.HOME,
            KeyCode.END,
            KeyCode.PAGE_UP,
            KeyCode.PAGE_DOWN
    );
    private static Cursor defaultCursor;
    private static Cursor interactiveCursor;
    private static Cursor textCursor;

    private AppCursors() {
    }

    /**
     * Возвращает кэшированный спокойный магический курсор или {@link Cursor#DEFAULT}.
     */
    public static Cursor defaultCursor() {
        if (defaultCursor == null) {
            defaultCursor = loadCursor(ResourcePaths.DEFAULT_CURSOR, Cursor.DEFAULT);
        }
        return defaultCursor;
    }

    /**
     * Возвращает кэшированный выразительный интерактивный курсор или {@link Cursor#HAND}.
     */
    public static Cursor interactiveCursor() {
        if (interactiveCursor == null) {
            interactiveCursor = loadCursor(ResourcePaths.INTERACTIVE_CURSOR, Cursor.HAND);
        }
        return interactiveCursor;
    }

    /**
     * Возвращает кэшированный магический курсор выделения или {@link Cursor#TEXT}.
     */
    public static Cursor textCursor() {
        if (textCursor == null) {
            textCursor = loadCursor(
                    ResourcePaths.TEXT_CURSOR,
                    Cursor.TEXT,
                    TEXT_HOTSPOT_X_PIXELS,
                    TEXT_HOTSPOT_Y_PIXELS
            );
        }
        return textCursor;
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
        Cursor cursor = textCursor();
        if (!cursor.equals(node.getCursor())) {
            node.setCursor(cursor);
        }
    }

    /**
     * Переводит {@link TextArea} в read-only режим с спокойным магическим курсором:
     * выделение текста мышью и клавиатурой подавляется, но прокрутка колесом,
     * скроллбарами и клавишами навигации продолжает работать.
     */
    public static void applyReadOnlyTextAreaPolicy(TextArea textArea) {
        if (textArea == null) {
            return;
        }
        textArea.setEditable(false);
        Cursor cursor = defaultCursor();
        if (!cursor.equals(textArea.getCursor())) {
            textArea.setCursor(cursor);
        }
        if (Boolean.TRUE.equals(textArea.getProperties().put(READ_ONLY_POLICY_PROPERTY, Boolean.TRUE))) {
            return;
        }
        textArea
            .selectionProperty()
            .addListener((observable, oldSelection, newSelection) -> {
                if (newSelection != null && newSelection.getLength() > 0) {
                    textArea.deselect();
                }
            });
        textArea.addEventFilter(MouseEvent.MOUSE_DRAGGED, event -> {
            if (event.isPrimaryButtonDown() && !isScrollBarTarget(textArea, event.getTarget())) {
                event.consume();
            }
        });
        textArea.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (isSelectionShortcut(event)) {
                event.consume();
            }
        });
    }

    static Cursor loadCursor(String resourcePath, Cursor fallback) {
        return loadCursor(resourcePath, fallback, HOTSPOT_X_PIXELS, HOTSPOT_Y_PIXELS);
    }

    static Cursor loadCursor(String resourcePath, Cursor fallback, double hotspotX, double hotspotY) {
        try {
            URL cursorUrl = AppCursors.class.getResource(resourcePath);
            if (cursorUrl == null) {
                return fallback;
            }
            Image cursorImage = new Image(cursorUrl.toExternalForm());
            if (cursorImage.isError() || cursorImage.getWidth() <= 0.0 || cursorImage.getHeight() <= 0.0) {
                return fallback;
            }
            return new ImageCursor(cursorImage, hotspotX, hotspotY);
        } catch (RuntimeException | LinkageError _) {
            return fallback;
        }
    }

    private static boolean isSelectionShortcut(KeyEvent event) {
        if (event.isShortcutDown()) {
            return event.getCode() == KeyCode.A || event.getCode() == KeyCode.C || event.getCode() == KeyCode.X;
        }
        return event.isShiftDown() && SELECTION_NAVIGATION_KEYS.contains(event.getCode());
    }

    private static boolean isScrollBarTarget(TextArea textArea, Object target) {
        if (!(target instanceof Node node)) {
            return false;
        }
        Node current = node;
        while (current != null && current != textArea) {
            if (current instanceof ScrollBar) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }
}

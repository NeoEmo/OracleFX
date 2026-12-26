package org.fxstudy.oraclefx.launcher;

import java.util.List;
import java.util.Objects;
import javafx.geometry.Rectangle2D;
import javafx.scene.input.KeyCombination;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.logic.service.settings.WindowMode;

/**
 * Применяет режим окна к главному {@link Stage}: максимизацию, оконные пресеты
 * с клампингом к рабочей области экрана и центрированием, а также полноэкранный
 * режим без встроенного выхода по ESC. Помнит последний оконный режим, чтобы
 * выход из полного экрана возвращал именно его.
 */
public final class WindowModeApplier {
    /**
     * Вычисленные границы окна в координатах экрана.
     */
    public record WindowBounds(double x, double y, double width, double height) {}

    private final Stage stage;
    private WindowMode currentMode = WindowMode.defaultMode();
    private WindowMode previousWindowMode = WindowMode.defaultMode();

    public WindowModeApplier(Stage stage) {
        this.stage = Objects.requireNonNull(stage, "stage");
    }

    public WindowMode currentMode() {
        return currentMode;
    }

    /**
     * Последний не полноэкранный режим; по умолчанию {@link WindowMode#MAXIMIZED}.
     */
    public WindowMode previousWindowMode() {
        return previousWindowMode;
    }

    /**
     * Применяет режим к окну сразу. Повторное применение того же полноэкранного
     * режима не сбрасывает запомненный предыдущий оконный режим.
     */
    public void apply(WindowMode mode) {
        Objects.requireNonNull(mode, "mode");
        if (mode.isFullscreen()) {
            if (!currentMode.isFullscreen()) {
                previousWindowMode = currentMode;
            }
            enterFullscreen();
        } else {
            leaveFullscreen();
            applyWindowedMode(mode);
            previousWindowMode = mode;
        }
        currentMode = mode;
    }

    /**
     * Вычисляет размер и позицию оконного пресета: ширина и высота клампятся к
     * видимой рабочей области и минимальным размерам окна, затем окно
     * центрируется по рабочей области.
     */
    public static WindowBounds computeWindowBounds(
            double desiredWidth,
            double desiredHeight,
            double minWidth,
            double minHeight,
            double visualMinX,
            double visualMinY,
            double visualWidth,
            double visualHeight
    ) {
        double effectiveVisualWidth = Math.max(visualWidth, 0.0);
        double effectiveVisualHeight = Math.max(visualHeight, 0.0);
        double effectiveMinWidth = Math.min(Math.max(minWidth, 0.0), effectiveVisualWidth);
        double effectiveMinHeight = Math.min(Math.max(minHeight, 0.0), effectiveVisualHeight);
        double width = Math.clamp(desiredWidth, effectiveMinWidth, effectiveVisualWidth);
        double height = Math.clamp(desiredHeight, effectiveMinHeight, effectiveVisualHeight);
        double x = visualMinX + (effectiveVisualWidth - width) / 2.0;
        double y = visualMinY + (effectiveVisualHeight - height) / 2.0;
        return new WindowBounds(x, y, width, height);
    }

    private void enterFullscreen() {
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");
        stage.setFullScreen(true);
    }

    private void leaveFullscreen() {
        if (stage.isFullScreen() || currentMode.isFullscreen()) {
            stage.setFullScreen(false);
        }
    }

    private void applyWindowedMode(WindowMode mode) {
        if (mode == WindowMode.MAXIMIZED) {
            stage.setMaximized(true);
            return;
        }
        stage.setMaximized(false);
        Rectangle2D visualBounds = visualBounds(stage);
        WindowBounds bounds = computeWindowBounds(
                mode.width(),
                mode.height(),
                stage.getMinWidth(),
                stage.getMinHeight(),
                visualBounds.getMinX(),
                visualBounds.getMinY(),
                visualBounds.getWidth(),
                visualBounds.getHeight()
        );
        stage.setX(bounds.x());
        stage.setY(bounds.y());
        stage.setWidth(bounds.width());
        stage.setHeight(bounds.height());
    }

    private static Rectangle2D visualBounds(Stage stage) {
        double width = Math.max(stage.getWidth(), 1.0);
        double height = Math.max(stage.getHeight(), 1.0);
        List<Screen> screens = Screen.getScreensForRectangle(stage.getX(), stage.getY(), width, height);
        if (!screens.isEmpty()) {
            return screens.getFirst().getVisualBounds();
        }
        return Screen.getPrimary().getVisualBounds();
    }
}

package org.fxstudy.oraclefx.utils.uismoke;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.event.EventType;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.PickResult;
import org.fxstudy.oraclefx.controller.SettingsWindow;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.ui.TarotView;
import org.fxstudy.oraclefx.utils.UiSmoke;

/**
 * Драйвер JavaFX для UI-smoke: выполняет действия на FX-потоке, ждёт нужные состояния,
 * эмулирует события мыши и клавиатуры, принудительно раскладывает сцены и сохраняет кадры.
 */
public final class FxDriver {
    public static final long STARTUP_TIMEOUT_MS = 15_000L;
    public static final long SCENARIO_TIMEOUT_MS = 60_000L;
    public static final long POLL_INTERVAL_MS = 25L;
    public static final long TEXT_STABLE_DURATION_MS = 250L;
    private static final AtomicReference<Throwable> UNCAUGHT_ERROR = new AtomicReference<>();

    private FxDriver() {
    }

    public static void recordUncaughtError(Throwable uncaughtError) {
        UNCAUGHT_ERROR.compareAndSet(null, uncaughtError);
    }

    public static Throwable uncaughtError() {
        return UNCAUGHT_ERROR.get();
    }

    public static void checkUncaughtError() {
        Throwable uncaughtError = UNCAUGHT_ERROR.get();
        if (uncaughtError != null) {
            throw new IllegalStateException("Необработанное исключение FX", uncaughtError);
        }
    }

    public static void waitUntil(String description, Callable<Boolean> condition, long timeoutMs) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            checkUncaughtError();
            if (Boolean.TRUE.equals(condition.call())) {
                return;
            }
            Thread.sleep(POLL_INTERVAL_MS);
        }
        throw new IllegalStateException("Не дождались: " + description);
    }

    public static void waitUntilTextStable(
            TarotController controller,
            Function<TarotController, String> textGetter,
            String previousText,
            long timeoutMs
    ) throws Exception {
        long deadline = System.currentTimeMillis() + timeoutMs;
        String lastText = previousText;
        long stableSince = System.currentTimeMillis();
        while (System.currentTimeMillis() < deadline) {
            checkUncaughtError();
            String currentText = onFxThread(() -> textGetter.apply(controller));
            if (!currentText.equals(lastText)) {
                lastText = currentText;
                stableSince = System.currentTimeMillis();
            } else if (!currentText.isBlank()
                    && !currentText.equals(previousText)
                    && System.currentTimeMillis() - stableSince >= TEXT_STABLE_DURATION_MS) {
                return;
            }
            Thread.sleep(POLL_INTERVAL_MS);
        }
        throw new IllegalStateException("Текст не стабилизировался за " + timeoutMs + " мс");
    }

    public static void waitForFocus(Scene scene, Node expectedFocusOwner, String description) throws Exception {
        waitUntil(
                description,
                () -> onFxThread(() -> scene.getFocusOwner() == expectedFocusOwner || expectedFocusOwner.isFocused()),
                SCENARIO_TIMEOUT_MS
        );
    }

    public static <T> T onFxThread(Callable<T> action) throws Exception {
        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Exception> capturedException = new AtomicReference<>();
        CountDownLatch completionLatch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                result.set(action.call());
            } catch (Exception exception) {
                capturedException.set(exception);
            } finally {
                completionLatch.countDown();
            }
        });
        completionLatch.await();
        if (capturedException.get() != null) {
            throw capturedException.get();
        }
        return result.get();
    }

    public static WritableImage snapshot(Scene scene) throws Exception {
        return onFxThread(() -> scene.snapshot(null));
    }

    public static void save(WritableImage image, Path path) throws IOException {
        UiSmoke.writeFrame(image, path);
    }

    public static void forceLayout(Scene scene) throws Exception {
        onFxThread(() -> {
            scene.getRoot().applyCss();
            scene.getRoot().layout();
            scene.getRoot().layout();
            return null;
        });
    }

    public static void forceSettingsLayoutInFx(SettingsWindow settingsWindow) {
        settingsWindow.scene().getRoot().applyCss();
        settingsWindow.scene().getRoot().layout();
        settingsWindow.scene().getRoot().layout();
    }

    public static void fireSceneKey(Scene scene, KeyCode keyCode, boolean shiftDown) throws Exception {
        fireKeyPressAt(scene.getRoot(), keyCode, shiftDown);
    }

    public static KeyEvent fireKeyPressAt(Node target, KeyCode keyCode, boolean shiftDown) throws Exception {
        return onFxThread(() -> {
            KeyEvent keyEvent = new KeyEvent(KeyEvent.KEY_PRESSED, "", "", keyCode, shiftDown, false, false, false);
            Event.fireEvent(target, keyEvent);
            return keyEvent;
        });
    }

    public static void fireSettingsKey(TarotController controller, KeyCode keyCode, boolean shiftDown) throws Exception {
        onFxThread(() -> {
            Event.fireEvent(
                    controller.settingsWindow().scene().getRoot(),
                    new KeyEvent(KeyEvent.KEY_PRESSED, "", "", keyCode, shiftDown, false, false, false)
            );
            return null;
        });
    }

    public static void fireSlotClick(Scene scene, TarotController controller, int slotIndex) throws Exception {
        onFxThread(() -> {
            fireSlotClickInFx(scene, controller, slotIndex);
            return null;
        });
    }

    public static void fireSlotClickInFx(Scene scene, TarotController controller, int slotIndex) {
        Node canvasNode = canvasNodeInFx(scene);
        if (!(canvasNode instanceof Canvas canvas)) {
            throw new IllegalStateException("Не найдено полотно сцены карт #" + TarotView.CANVAS_ID);
        }
        Point2D center = controller.tarot.slotCenter(slotIndex);
        Event.fireEvent(canvas, createMouseClick(canvas, center.getX(), center.getY()));
    }

    public static Node canvasNode(Scene scene) throws Exception {
        return onFxThread(() -> canvasNodeInFx(scene));
    }

    public static Node canvasNodeInFx(Scene scene) {
        Node canvasNode = scene.lookup("#" + TarotView.CANVAS_ID);
        if (canvasNode == null) {
            throw new IllegalStateException("Не найдено полотно сцены карт #" + TarotView.CANVAS_ID);
        }
        return canvasNode;
    }

    public static void movePointerTo(Scene scene, double localX, double localY) throws Exception {
        fireCanvasMouseEvent(scene, MouseEvent.MOUSE_MOVED, localX, localY, MouseButton.NONE, false);
    }

    public static void fireCanvasMouseEvent(
            Scene scene,
            EventType<MouseEvent> eventType,
            double localX,
            double localY,
            MouseButton button,
            boolean primaryButtonDown
    ) throws Exception {
        onFxThread(() -> {
            Node canvasNode = canvasNodeInFx(scene);
            Event.fireEvent(
                    canvasNode,
                    createMouseEvent(canvasNode, eventType, localX, localY, button, primaryButtonDown)
            );
            return null;
        });
    }

    public static MouseEvent createMouseEvent(
            Node target,
            EventType<MouseEvent> eventType,
            double localX,
            double localY,
            MouseButton button,
            boolean primaryButtonDown
    ) {
        return new MouseEvent(
                eventType,
                localX,
                localY,
                localX,
                localY,
                button,
                1,
                false,
                false,
                false,
                false,
                primaryButtonDown,
                false,
                false,
                false,
                false,
                false,
                false,
                false,
                new PickResult(target, localX, localY)
        );
    }

    public static MouseEvent createMouseClick(Node target, double localX, double localY) {
        return createMouseEvent(target, MouseEvent.MOUSE_CLICKED, localX, localY, MouseButton.PRIMARY, false);
    }
}

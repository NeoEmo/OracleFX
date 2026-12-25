package org.fxstudy.oraclefx.ui.internal.magic;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;
import org.fxstudy.oraclefx.ui.internal.KeySymbol;

/**
 * Canvas-слой магических кнопок поверх сцены: рисует круглые золотые значки
 * с назначенными клавишами, анимирует левитацию, обновляет координаты и
 * перехватывает только клики внутри хитбоксов кнопок.
 */
public final class MagicButtonOverlay {
    public static final String CANVAS_ID = "magicButtonCanvas";
    private static final long FRAME_INTERVAL_NANOS = 33_000_000L;
    private static final double BOB_PERIOD_SECONDS = 2.2;
    private static final double BOB_PHASE_STEP = 0.37;
    private static final double FULL_TURN_RADIANS = Math.PI * 2.0;
    private final Scene scene;
    private final MagicTargetProvider targetProvider;
    private final Supplier<KeyBindings> keyBindingsSupplier;
    private final Canvas canvas = new Canvas();
    private final AnimationTimer animationTimer;
    private final EventHandler<MouseEvent> mousePressedFilter = this::handleMousePressed;
    private final EventHandler<MouseEvent> mouseReleasedFilter = this::handleMouseReleased;
    private final EventHandler<MouseEvent> mouseClickedFilter = this::handleMouseClicked;
    private final long startNanos = System.nanoTime();
    private Map<Integer, MagicTarget> currentTargets = Map.of();
    private Map<Integer, Point2D> currentCenters = Map.of();
    private Map<Integer, String> currentSymbols = Map.of();
    private int pressedSlotIndex = -1;
    private boolean wasBadgePress;
    private long lastFrameNanos;

    public MagicButtonOverlay(
            Scene scene,
            MagicTargetProvider targetProvider,
            Supplier<KeyBindings> keyBindingsSupplier
    ) {
        this.scene = Objects.requireNonNull(scene, "scene");
        this.targetProvider = Objects.requireNonNull(targetProvider, "targetProvider");
        this.keyBindingsSupplier = Objects.requireNonNull(keyBindingsSupplier, "keyBindingsSupplier");
        canvas.setId(CANVAS_ID);
        canvas.setMouseTransparent(true);
        canvas.setPickOnBounds(false);
        canvas.setFocusTraversable(false);
        canvas.setManaged(false);
        attachCanvas();
        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, mousePressedFilter);
        scene.addEventFilter(MouseEvent.MOUSE_RELEASED, mouseReleasedFilter);
        scene.addEventFilter(MouseEvent.MOUSE_CLICKED, mouseClickedFilter);
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastFrameNanos != 0L && now - lastFrameNanos < FRAME_INTERVAL_NANOS) {
                    return;
                }
                lastFrameNanos = now;
                refreshNow();
            }
        };
        animationTimer.start();
        refreshNow();
    }

    public Canvas canvas() {
        return canvas;
    }

    public int buttonCount() {
        return currentCenters.size();
    }

    public List<Integer> visibleSlotIndices() {
        return List.copyOf(currentCenters.keySet());
    }

    public Optional<Point2D> buttonCenter(int slotIndex) {
        return Optional.ofNullable(currentCenters.get(slotIndex));
    }

    public Optional<String> buttonSymbol(int slotIndex) {
        return Optional.ofNullable(currentSymbols.get(slotIndex));
    }

    /**
     * Активирует видимую цель слота по позиционному индексу; используется
     * клавиатурной службой и общим действием магической кнопки.
     */
    public boolean activateSlot(int slotIndex) {
        refreshNow();
        MagicTarget target = currentTargets.get(slotIndex);
        if (target == null) {
            return false;
        }
        target.action().run();
        refreshNow();
        return true;
    }

    public void refreshNow() {
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(this::refreshNow);
            return;
        }
        attachCanvas();
        double sceneWidth = scene.getWidth();
        double sceneHeight = scene.getHeight();
        if (canvas.getWidth() != sceneWidth) {
            canvas.setWidth(sceneWidth);
        }
        if (canvas.getHeight() != sceneHeight) {
            canvas.setHeight(sceneHeight);
        }
        if (canvas.getLayoutX() != 0.0 || canvas.getLayoutY() != 0.0) {
            canvas.relocate(0.0, 0.0);
        }
        bringCanvasToFront();
        KeyBindings keyBindings = keyBindingsSupplier.get();
        if (keyBindings == null) {
            renderEmpty(sceneWidth, sceneHeight);
            return;
        }
        List<MagicTarget> targets = targetProvider.targets();
        if (targets == null || targets.isEmpty()) {
            renderEmpty(sceneWidth, sceneHeight);
            return;
        }
        Map<Integer, MagicTarget> nextTargets = new LinkedHashMap<>();
        Map<Integer, Point2D> nextCenters = new LinkedHashMap<>();
        Map<Integer, String> nextSymbols = new LinkedHashMap<>();
        List<MagicButtonVisual> visuals = new ArrayList<>();
        long now = System.nanoTime();
        double elapsedSeconds = (now - startNanos) / 1_000_000_000.0;
        for (MagicTarget target : targets) {
            if (target == null) {
                continue;
            }
            int slotIndex = target.slotIndex();
            if (nextTargets.containsKey(slotIndex)) {
                continue;
            }
            Optional<KeyCode> keyCode = KeyBindingAction.forMagicSlotIndex(slotIndex).flatMap(keyBindings::keyFor);
            if (keyCode.isEmpty()) {
                continue;
            }
            Bounds bounds = target.sceneBounds();
            Point2D baseCenter = MagicButtonLayout.centerFor(bounds, target.placement(), sceneWidth, sceneHeight);
            double bobOffset = Math.sin(
                    elapsedSeconds * FULL_TURN_RADIANS / BOB_PERIOD_SECONDS + slotIndex * BOB_PHASE_STEP
            ) * MagicButtonLayout.BOB_AMPLITUDE;
            Point2D center =
                    MagicButtonLayout.clampCenter(
                            baseCenter.getX(),
                            baseCenter.getY() + bobOffset,
                            sceneWidth,
                            sceneHeight
            );
            String symbol = KeySymbol.symbolFor(keyCode.get());
            nextTargets.put(slotIndex, target);
            nextCenters.put(slotIndex, center);
            nextSymbols.put(slotIndex, symbol);
            visuals.add(new MagicButtonVisual(slotIndex, center, symbol, slotIndex == pressedSlotIndex));
        }
        currentTargets = nextTargets;
        currentCenters = nextCenters;
        currentSymbols = nextSymbols;
        MagicButtonRenderer.paint(canvas.getGraphicsContext2D(), sceneWidth, sceneHeight, visuals);
    }

    /**
     * Проверяет, находится ли событие мыши внутри хитбокса магической кнопки.
     */
    public boolean isClickOnBadge(MouseEvent event) {
        Objects.requireNonNull(event, "event");
        return findHitSlot(scenePoint(event)) >= 0;
    }

    public boolean isInsideBadge(double sceneX, double sceneY) {
        return findHitSlot(new Point2D(sceneX, sceneY)) >= 0;
    }

    private void renderEmpty(double sceneWidth, double sceneHeight) {
        currentTargets = Map.of();
        currentCenters = Map.of();
        currentSymbols = Map.of();
        MagicButtonRenderer.paint(canvas.getGraphicsContext2D(), sceneWidth, sceneHeight, List.of());
    }

    private void attachCanvas() {
        if (!(scene.getRoot() instanceof Pane rootPane)) {
            return;
        }
        if (canvas.getParent() != rootPane) {
            rootPane.getChildren().add(canvas);
        }
    }

    private void bringCanvasToFront() {
        if (canvas.getParent() instanceof Pane rootPane
                && !rootPane.getChildren().isEmpty()
                && rootPane.getChildren().getLast() != canvas) {
            canvas.toFront();
        }
    }

    private void handleMousePressed(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        refreshNow();
        int hitSlot = findHitSlot(scenePoint(event));
        if (hitSlot >= 0) {
            pressedSlotIndex = hitSlot;
            wasBadgePress = true;
            event.consume();
        } else {
            pressedSlotIndex = -1;
            wasBadgePress = false;
        }
    }

    private void handleMouseReleased(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY && pressedSlotIndex >= 0) {
            pressedSlotIndex = -1;
            event.consume();
        }
    }

    private void handleMouseClicked(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY) {
            wasBadgePress = false;
            return;
        }
        refreshNow();
        int hitSlot = findHitSlot(scenePoint(event));
        if (hitSlot >= 0) {
            event.consume();
            wasBadgePress = false;
            pressedSlotIndex = -1;
            MagicTarget target = currentTargets.get(hitSlot);
            if (target != null) {
                target.action().run();
                refreshNow();
            }
            return;
        }
        if (wasBadgePress) {
            wasBadgePress = false;
            event.consume();
        }
    }

    private int findHitSlot(Point2D scenePoint) {
        for (Map.Entry<Integer, Point2D> entry : currentCenters.entrySet()) {
            if (MagicButtonLayout.contains(entry.getValue(), scenePoint.getX(), scenePoint.getY())) {
                return entry.getKey();
            }
        }
        return -1;
    }

    private Point2D scenePoint(MouseEvent event) {
        if (event.getTarget() instanceof Node targetNode && targetNode.getScene() == scene) {
            Point2D converted = targetNode.localToScene(event.getX(), event.getY());
            if (converted != null) {
                return converted;
            }
        }
        return new Point2D(event.getSceneX(), event.getSceneY());
    }
}

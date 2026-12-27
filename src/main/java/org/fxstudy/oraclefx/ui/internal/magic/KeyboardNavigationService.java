package org.fxstudy.oraclefx.ui.internal.magic;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Slider;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;

/**
 * Единая клавиатурная служба сцены: магические клавиши, переход фокуса,
 * подтверждение и иерархия «назад». Работает с текущей раскладкой через
 * поставщика и не привязана к конкретным ESC/TAB/ENTER.
 */
public final class KeyboardNavigationService {
    private final Scene scene;
    private final Supplier<KeyBindings> keyBindingsSupplier;
    private final MagicSlotActivator magicSlotActivator;
    private final Supplier<List<Node>> focusTargetsSupplier;
    private final BooleanSupplier backHandler;
    private final Predicate<Node> confirmOverride;
    private final Predicate<KeyEvent> ignoredEventPredicate;
    private final Runnable fullscreenToggleHandler;
    private final EventHandler<KeyEvent> keyPressedFilter = this::handleKeyPressed;

    /**
     * Создаёт службу с предикатом игнорируемых событий: окно настроек может
     * временно отключать обычную навигацию на время захвата клавиши или
     * подтверждения конфликта.
     */
    public KeyboardNavigationService(
            Scene scene,
            Supplier<KeyBindings> keyBindingsSupplier,
            MagicSlotActivator magicSlotActivator,
            Supplier<List<Node>> focusTargetsSupplier,
            BooleanSupplier backHandler,
            Predicate<Node> confirmOverride,
            Predicate<KeyEvent> ignoredEventPredicate
    ) {
        this(scene, keyBindingsSupplier, magicSlotActivator, focusTargetsSupplier, backHandler, confirmOverride, ignoredEventPredicate, () -> {});
    }

    /**
     * Создаёт службу с дополнительным обработчиком переключения полного экрана:
     * действие {@link KeyBindingAction#TOGGLE_FULLSCREEN} срабатывает даже при
     * фокусе в поле ввода.
     */
    public KeyboardNavigationService(
            Scene scene,
            Supplier<KeyBindings> keyBindingsSupplier,
            MagicSlotActivator magicSlotActivator,
            Supplier<List<Node>> focusTargetsSupplier,
            BooleanSupplier backHandler,
            Predicate<Node> confirmOverride,
            Predicate<KeyEvent> ignoredEventPredicate,
            Runnable fullscreenToggleHandler
    ) {
        this.scene = Objects.requireNonNull(scene, "scene");
        this.keyBindingsSupplier = Objects.requireNonNull(keyBindingsSupplier, "keyBindingsSupplier");
        this.magicSlotActivator = Objects.requireNonNull(magicSlotActivator, "magicSlotActivator");
        this.focusTargetsSupplier = Objects.requireNonNull(focusTargetsSupplier, "focusTargetsSupplier");
        this.backHandler = Objects.requireNonNull(backHandler, "backHandler");
        this.confirmOverride = Objects.requireNonNull(confirmOverride, "confirmOverride");
        this.ignoredEventPredicate = Objects.requireNonNull(ignoredEventPredicate, "ignoredEventPredicate");
        this.fullscreenToggleHandler = Objects.requireNonNull(fullscreenToggleHandler, "fullscreenToggleHandler");
        scene.addEventFilter(KeyEvent.KEY_PRESSED, keyPressedFilter);
    }

    public void dispose() {
        scene.removeEventFilter(KeyEvent.KEY_PRESSED, keyPressedFilter);
    }

    private void handleKeyPressed(KeyEvent event) {
        if (event.isConsumed() || ignoredEventPredicate.test(event)) {
            return;
        }
        KeyCode code = event.getCode();
        if (code == null) {
            return;
        }
        KeyBindings keyBindings = keyBindingsSupplier.get();
        if (keyBindings == null) {
            return;
        }
        Optional<KeyBindingAction> actionOptional = keyBindings.actionFor(code);
        if (actionOptional.isEmpty()) {
            consumeInactiveDefaultKey(event, code);
            return;
        }
        KeyBindingAction action = actionOptional.get();
        if (action == KeyBindingAction.TOGGLE_FULLSCREEN) {
            fullscreenToggleHandler.run();
            event.consume();
            return;
        }
        if (action.isMagicSlot()) {
            if (isTypingInTextInput(event)) {
                return;
            }
            magicSlotActivator.activateMagicSlot(action.magicSlotIndex());
            event.consume();
            return;
        }
        if (action == KeyBindingAction.FOCUS_TRAVERSAL) {
            moveFocus(event.isShiftDown());
            event.consume();
            return;
        }
        if (action == KeyBindingAction.CONFIRM) {
            if (handleConfirm()) {
                event.consume();
            }
            return;
        }
        if (action == KeyBindingAction.BACK) {
            if (backHandler.getAsBoolean()) {
                event.consume();
            }
        }
    }

    private boolean handleConfirm() {
        Node focusOwner = scene.getFocusOwner();
        if (isEditableTextInput(focusOwner)) {
            return false;
        }
        if (focusOwner != null && confirmOverride.test(focusOwner)) {
            return true;
        }
        if (focusOwner == null) {
            return false;
        }
        if (focusOwner instanceof Slider) {
            return true;
        }
        if (focusOwner instanceof ComboBoxBase<?>) {
            return false;
        }
        if (focusOwner instanceof ButtonBase buttonBase) {
            buttonBase.fire();
            return true;
        }
        return true;
    }

    /**
     * Старые клавиши по умолчанию не должны продолжать нативную навигацию или
     * активацию кнопки по умолчанию после переназначения действия на другую клавишу.
     */
    private void consumeInactiveDefaultKey(KeyEvent event, KeyCode code) {
        if (code != KeyCode.TAB && code != KeyCode.ENTER) {
            return;
        }
        if (isTypingInTextInput(event)) {
            return;
        }
        event.consume();
    }

    private boolean isTypingInTextInput(KeyEvent event) {
        if (isEditableTextInput(scene.getFocusOwner())) {
            return true;
        }
        if (event.getTarget() instanceof Node targetNode) {
            for (Node currentNode = targetNode; currentNode != null; currentNode = currentNode.getParent()) {
                if (isEditableTextInput(currentNode)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isEditableTextInput(Object candidate) {
        if (candidate instanceof TextInputControl textInput) {
            return textInput.isEditable();
        }
        if (candidate instanceof Node node) {
            for (Node currentNode = node; currentNode != null; currentNode = currentNode.getParent()) {
                if (currentNode instanceof TextInputControl textInput) {
                    return textInput.isEditable();
                }
            }
        }
        return false;
    }

    private void moveFocus(boolean reverse) {
        List<Node> focusTargets = focusTargetsSupplier.get();
        if (focusTargets == null || focusTargets.isEmpty()) {
            return;
        }
        List<Node> availableTargets = new ArrayList<>();
        for (Node focusTarget : focusTargets) {
            if (isAvailableFocusTarget(focusTarget)) {
                availableTargets.add(focusTarget);
            }
        }
        if (availableTargets.isEmpty()) {
            return;
        }
        Node focusOwner = scene.getFocusOwner();
        int currentIndex = availableTargets.indexOf(focusOwner);
        int nextIndex;
        if (currentIndex < 0) {
            nextIndex = reverse ? availableTargets.size() - 1 : 0;
        } else {
            int step = reverse ? -1 : 1;
            nextIndex = Math.floorMod(currentIndex + step, availableTargets.size());
        }
        availableTargets.get(nextIndex).requestFocus();
    }

    private boolean isAvailableFocusTarget(Node focusTarget) {
        if (focusTarget == null
                || focusTarget.getScene() != scene
                || !focusTarget.isVisible()
                || focusTarget.isDisabled()
                || !focusTarget.isFocusTraversable()) {
            return false;
        }
        for (Node ancestor = focusTarget.getParent(); ancestor != null; ancestor = ancestor.getParent()) {
            if (!ancestor.isVisible()) {
                return false;
            }
        }
        return true;
    }
}

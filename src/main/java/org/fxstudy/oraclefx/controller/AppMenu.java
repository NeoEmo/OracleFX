package org.fxstudy.oraclefx.controller;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.event.EventHandler;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.MenuButton;
import javafx.scene.control.Separator;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.ui.internal.AppCursors;

/**
 * Управляемое выпадающее меню приложения внутри сцены главного окна.
 * Верхняя {@link MenuButton} остаётся визуальным триггером, а её стандартный
 * popup заменяется панелью в корне сцены, поэтому все пункты доступны
 * Canvas-слою магических кнопок и клавиатурной навигации в одном дереве узлов.
 */
public final class AppMenu {
    public static final String PANEL_ID = "app-menu-panel";
    private static final String PANEL_STYLE_CLASS = "app-menu-panel";
    private static final String ITEM_STYLE_CLASS = "app-menu-item";
    private static final String SETTINGS_ITEM_ID = "menu-settings";
    private static final String EXIT_ITEM_ID = "menu-exit";
    private static final String SEPARATOR_ID = "menu-separator";
    private static final String LINK_ITEM_ID_PREFIX = "link-";
    private static final double MENU_GAP_PIXELS = 6.0;
    private static final PseudoClass SHOWING_PSEUDO_CLASS = PseudoClass.getPseudoClass("showing");
    private final MenuButton trigger;
    private final AppMenuActions actions;
    private final VBox panel;
    private final Button settingsItem;
    private final Button exitItem;
    private final Map<ExternalLink, Button> linkItems = new EnumMap<>(ExternalLink.class);
    private final List<Button> itemButtons = new ArrayList<>();
    private Scene attachedScene;
    private boolean isOpen;
    private boolean isUpdatingTriggerShowing;
    private Predicate<MouseEvent> magicButtonClickTester = event -> false;
    private Runnable onVisibilityChanged = () -> {};
    private final EventHandler<MouseEvent> outsideClickFilter = this::handleSceneMousePressed;

    AppMenu(MenuButton trigger, AppMenuActions actions) {
        this.trigger = Objects.requireNonNull(trigger, "trigger");
        this.actions = Objects.requireNonNull(actions, "actions");
        trigger.getItems().clear();
        panel = new VBox();
        panel.setId(PANEL_ID);
        panel.getStyleClass().add(PANEL_STYLE_CLASS);
        panel.setVisible(false);
        panel.setManaged(false);
        panel.setFillWidth(true);
        panel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        settingsItem = createMenuItem(SETTINGS_ITEM_ID, actions::onSettingsRequested);
        exitItem = createMenuItem(EXIT_ITEM_ID, actions::onExitRequested);
        itemButtons.add(settingsItem);
        itemButtons.add(exitItem);
        Separator separator = new Separator();
        separator.setId(SEPARATOR_ID);
        panel.getChildren().addAll(settingsItem, exitItem, separator);
        for (ExternalLink link : ExternalLink.values()) {
            Button linkItem = createMenuItem(LINK_ITEM_ID_PREFIX + link.code(), () -> actions.onLinkSelected(link));
            linkItems.put(link, linkItem);
            itemButtons.add(linkItem);
            panel.getChildren().add(linkItem);
        }
        installTriggerInterception();
        trigger
            .sceneProperty()
            .addListener((observable, oldScene, newScene) -> {
                if (newScene != null) {
                    attachToScene(newScene);
                }
            });
        if (trigger.getScene() != null) {
            attachToScene(trigger.getScene());
        }
    }

    public void show() {
        if (isOpen) {
            return;
        }
        if (attachedScene == null && trigger.getScene() != null) {
            attachToScene(trigger.getScene());
        }
        if (panel.getParent() == null) {
            return;
        }
        isOpen = true;
        panel.setManaged(true);
        panel.setVisible(true);
        panel.setMouseTransparent(false);
        panel.applyCss();
        positionPanel();
        if (attachedScene != null && attachedScene.getRoot() != null) {
            attachedScene.getRoot().applyCss();
            attachedScene.getRoot().layout();
        }
        panel.toFront();
        trigger.pseudoClassStateChanged(SHOWING_PSEUDO_CLASS, true);
        focusFirstItem();
        notifyVisibilityChanged();
    }

    public void hide() {
        if (!isOpen) {
            return;
        }
        isOpen = false;
        panel.setVisible(false);
        panel.setManaged(false);
        trigger.pseudoClassStateChanged(SHOWING_PSEUDO_CLASS, false);
        notifyVisibilityChanged();
    }

    public void toggle() {
        if (isOpen) {
            hide();
        } else {
            show();
        }
    }

    public boolean isOpen() {
        return isOpen;
    }

    public VBox panel() {
        return panel;
    }

    /**
     * Пункты меню сверху вниз в порядке отображения, без разделителя.
     */
    public List<Button> itemButtons() {
        return List.copyOf(itemButtons);
    }

    public void focusTrigger() {
        if (trigger.getScene() != null) {
            trigger.requestFocus();
        }
    }

    void setMagicButtonClickTester(Predicate<MouseEvent> tester) {
        magicButtonClickTester = Objects.requireNonNull(tester, "tester");
    }

    void setOnVisibilityChanged(Runnable listener) {
        onVisibilityChanged = Objects.requireNonNull(listener, "listener");
    }

    public void refresh(Messages messages) {
        Objects.requireNonNull(messages, "messages");
        trigger.setText(messages.menuButtonLabel());
        settingsItem.setText(messages.menuSettingsLabel());
        exitItem.setText(messages.exitLabel());
        for (Map.Entry<ExternalLink, Button> entry : linkItems.entrySet()) {
            entry.getValue().setText(messages.linkLabel(entry.getKey()));
        }
    }

    private Button createMenuItem(String itemId, Runnable action) {
        Button item = new Button();
        item.setId(itemId);
        item.getStyleClass().add(ITEM_STYLE_CLASS);
        item.setAlignment(Pos.CENTER_LEFT);
        item.setMaxWidth(Double.MAX_VALUE);
        AppCursors.applyInteractiveCursor(item);
        item.setOnAction(event -> {
            closeAndFocusTrigger();
            action.run();
        });
        return item;
    }

    private void installTriggerInterception() {
        trigger.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                event.consume();
                toggle();
            }
        });
        trigger.addEventFilter(MouseEvent.MOUSE_RELEASED, event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                event.consume();
            }
        });
        trigger.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                event.consume();
            }
        });
        trigger
            .showingProperty()
            .addListener((observable, wasShowing, isShowing) -> {
                if (!isShowing || isUpdatingTriggerShowing) {
                    return;
                }
                isUpdatingTriggerShowing = true;
                try {
                    trigger.hide();
                } finally {
                    isUpdatingTriggerShowing = false;
                }
                toggle();
            });
    }

    private void attachToScene(Scene scene) {
        if (attachedScene == scene) {
            return;
        }
        attachedScene = scene;
        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, outsideClickFilter);
        if (scene.getRoot() != null) {
            attachPanelToRoot();
        } else {
            Platform.runLater(this::attachPanelToRoot);
        }
    }

    private void attachPanelToRoot() {
        if (attachedScene == null || panel.getParent() != null) {
            return;
        }
        if (!(attachedScene.getRoot() instanceof Pane rootPane)) {
            return;
        }
        if (rootPane instanceof StackPane) {
            StackPane.setAlignment(panel, Pos.TOP_RIGHT);
        }
        rootPane.getChildren().add(panel);
    }

    private void positionPanel() {
        if (attachedScene == null || panel.getParent() == null) {
            return;
        }
        Bounds triggerBounds = trigger.localToScene(trigger.getBoundsInLocal());
        if (panel.getParent() instanceof StackPane) {
            Bounds rootBounds = panel.getParent().localToScene(panel.getParent().getBoundsInLocal());
            double topInset = Math.max(0.0, triggerBounds.getMaxY() - rootBounds.getMinY() + MENU_GAP_PIXELS);
            double rightInset = Math.max(0.0, rootBounds.getMaxX() - triggerBounds.getMaxX());
            StackPane.setMargin(panel, new Insets(topInset, rightInset, 0.0, 0.0));
            return;
        }
        if (panel.getParent() instanceof Pane rootPane) {
            Point2D triggerBottomRight = rootPane.sceneToLocal(triggerBounds.getMaxX(), triggerBounds.getMaxY());
            double panelWidth = panel.prefWidth(-1);
            panel.setLayoutX(Math.max(0.0, triggerBottomRight.getX() - panelWidth));
            panel.setLayoutY(triggerBottomRight.getY() + MENU_GAP_PIXELS);
        }
    }

    private void handleSceneMousePressed(MouseEvent event) {
        if (!isOpen) {
            return;
        }
        if (magicButtonClickTester.test(event)) {
            return;
        }
        if (!(event.getTarget() instanceof Node target)) {
            closeAndFocusTrigger();
            event.consume();
            return;
        }
        if (isDescendantOf(target, panel) || isDescendantOf(target, trigger)) {
            return;
        }
        closeAndFocusTrigger();
        event.consume();
    }

    private void closeAndFocusTrigger() {
        hide();
        focusTrigger();
    }

    private void focusFirstItem() {
        settingsItem.requestFocus();
        Platform.runLater(() -> {
            if (!isOpen || attachedScene == null) {
                return;
            }
            Node focusOwner = attachedScene.getFocusOwner();
            if (focusOwner == null || !isDescendantOf(focusOwner, panel)) {
                settingsItem.requestFocus();
            }
        });
    }

    private void notifyVisibilityChanged() {
        onVisibilityChanged.run();
    }

    private static boolean isDescendantOf(Node node, Node ancestor) {
        for (Node currentNode = node; currentNode != null; currentNode = currentNode.getParent()) {
            if (currentNode == ancestor) {
                return true;
            }
        }
        return false;
    }
}

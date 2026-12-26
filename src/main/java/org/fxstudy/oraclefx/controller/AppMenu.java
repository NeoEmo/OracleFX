package org.fxstudy.oraclefx.controller;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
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
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.link.ExternalLink;
import org.fxstudy.oraclefx.ui.internal.AppCursors;

/**
 * Управляемое выпадающее меню приложения внутри сцены главного окна.
 * Верхняя {@link MenuButton} остаётся визуальным триггером, а её стандартный
 * popup заменяется прокручиваемой панелью в корне сцены: клавиатурная
 * навигация по пунктам и плавная прокрутка страницами работают в одном дереве
 * узлов без магических кнопок.
 */
public final class AppMenu {
    public static final String PANEL_ID = "app-menu-panel";
    public static final String SCROLL_ID = "app-menu-scroll";
    public static final String CONTENT_ID = "app-menu-content";
    private static final String PANEL_STYLE_CLASS = "app-menu-panel";
    private static final String SCROLL_STYLE_CLASS = "app-menu-scroll";
    private static final String CONTENT_STYLE_CLASS = "app-menu-content";
    private static final String ITEM_STYLE_CLASS = "app-menu-item";
    private static final String SETTINGS_ITEM_ID = "menu-settings";
    private static final String EXIT_ITEM_ID = "menu-exit";
    private static final String SEPARATOR_ID = "menu-separator";
    private static final String LINK_ITEM_ID_PREFIX = "link-";
    private static final double MENU_GAP_PIXELS = 6.0;
    private static final double MENU_WINDOW_MARGIN_PIXELS = 12.0;
    private static final double MENU_PANEL_VERTICAL_PADDING_PIXELS = 12.0;
    private static final double MENU_MIN_VIEWPORT_HEIGHT_PIXELS = 72.0;
    private static final double MENU_PAGE_OVERLAP_RATIO = 0.15;
    private static final Duration MENU_SCROLL_DURATION = Duration.millis(180.0);
    private static final PseudoClass SHOWING_PSEUDO_CLASS = PseudoClass.getPseudoClass("showing");
    private final MenuButton trigger;
    private final AppMenuActions actions;
    private final VBox panel;
    private final ScrollPane scrollPane;
    private final VBox content;
    private final Button settingsItem;
    private final Button exitItem;
    private final Map<ExternalLink, Button> linkItems = new EnumMap<>(ExternalLink.class);
    private final List<Button> itemButtons = new ArrayList<>();
    private Scene attachedScene;
    private boolean isOpen;
    private boolean isUpdatingTriggerShowing;
    private Timeline scrollTimeline;
    private Runnable onVisibilityChanged = () -> {};
    private final EventHandler<MouseEvent> outsideClickFilter = this::handleSceneMousePressed;
    private final EventHandler<KeyEvent> menuKeyFilter = this::handleSceneKeyPressed;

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
        content = new VBox();
        content.setId(CONTENT_ID);
        content.getStyleClass().add(CONTENT_STYLE_CLASS);
        content.setFillWidth(true);
        scrollPane = new ScrollPane(content);
        scrollPane.setId(SCROLL_ID);
        scrollPane.getStyleClass().add(SCROLL_STYLE_CLASS);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setPannable(false);
        scrollPane.setFocusTraversable(false);
        panel.getChildren().add(scrollPane);
        settingsItem = createMenuItem(SETTINGS_ITEM_ID, actions::onSettingsRequested);
        exitItem = createMenuItem(EXIT_ITEM_ID, actions::onExitRequested);
        itemButtons.add(settingsItem);
        itemButtons.add(exitItem);
        Separator separator = new Separator();
        separator.setId(SEPARATOR_ID);
        content.getChildren().addAll(settingsItem, exitItem, separator);
        for (ExternalLink link : ExternalLink.values()) {
            Button linkItem = createMenuItem(LINK_ITEM_ID_PREFIX + link.code(), () -> actions.onLinkSelected(link));
            linkItems.put(link, linkItem);
            itemButtons.add(linkItem);
            content.getChildren().add(linkItem);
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
        stopScrollAnimation();
        scrollPane.setVvalue(0.0);
        panel.setManaged(true);
        panel.setVisible(true);
        panel.setMouseTransparent(false);
        panel.applyCss();
        positionPanel();
        if (attachedScene != null && attachedScene.getRoot() != null) {
            attachedScene.getRoot().applyCss();
            attachedScene.getRoot().layout();
        }
        positionPanel();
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
        stopScrollAnimation();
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

    public ScrollPane scrollPane() {
        return scrollPane;
    }

    public VBox content() {
        return content;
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
        scene.addEventFilter(KeyEvent.KEY_PRESSED, menuKeyFilter);
        scene
            .widthProperty()
            .addListener((observable, oldWidth, newWidth) -> repositionIfOpen());
        scene
            .heightProperty()
            .addListener((observable, oldHeight, newHeight) -> repositionIfOpen());
        if (scene.getRoot() != null) {
            attachPanelToRoot();
        } else {
            Platform.runLater(this::attachPanelToRoot);
        }
    }

    private void repositionIfOpen() {
        if (isOpen) {
            positionPanel();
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
            double availableViewportHeight = Math.max(
                    MENU_MIN_VIEWPORT_HEIGHT_PIXELS,
                    rootBounds.getMaxY() - triggerBounds.getMaxY() - MENU_GAP_PIXELS - MENU_WINDOW_MARGIN_PIXELS - MENU_PANEL_VERTICAL_PADDING_PIXELS
            );
            double contentHeight = content.prefHeight(-1);
            scrollPane.setPrefViewportHeight(Math.min(contentHeight, availableViewportHeight));
            scrollPane.setMaxHeight(availableViewportHeight);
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

    private void handleSceneKeyPressed(KeyEvent event) {
        if (!isOpen || event.isConsumed() || event.getCode() == null) {
            return;
        }
        KeyCode code = event.getCode();
        if (code == KeyCode.UP) {
            moveItemFocus(-1);
            event.consume();
        } else if (code == KeyCode.DOWN) {
            moveItemFocus(1);
            event.consume();
        } else if (code == KeyCode.PAGE_UP) {
            scrollByPage(-1);
            event.consume();
        } else if (code == KeyCode.PAGE_DOWN) {
            scrollByPage(1);
            event.consume();
        }
    }

    private void moveItemFocus(int direction) {
        if (itemButtons.isEmpty()) {
            return;
        }
        Node focusOwner = attachedScene == null ? null : attachedScene.getFocusOwner();
        int currentIndex = itemButtons.indexOf(focusOwner);
        int nextIndex;
        if (currentIndex < 0) {
            nextIndex = direction > 0 ? 0 : itemButtons.size() - 1;
        } else {
            nextIndex = Math.floorMod(currentIndex + direction, itemButtons.size());
        }
        itemButtons.get(nextIndex).requestFocus();
    }

    public void scrollByPage(int pageDirection) {
        if (pageDirection == 0) {
            return;
        }
        Bounds viewportBounds = scrollPane.getViewportBounds();
        double viewportHeight = viewportBounds == null ? 0.0 : viewportBounds.getHeight();
        double contentHeight = content.getBoundsInLocal().getHeight();
        double scrollableHeight = contentHeight - viewportHeight;
        if (viewportHeight <= 0.0 || scrollableHeight <= 1.0) {
            return;
        }
        double pagePixels = viewportHeight * (1.0 - MENU_PAGE_OVERLAP_RATIO);
        double currentValue = scrollPane.getVvalue();
        double deltaValue = Math.signum(pageDirection) * pagePixels / scrollableHeight;
        double targetValue = Math.clamp(currentValue + deltaValue, 0.0, 1.0);
        animateScrollTo(targetValue);
    }

    private void animateScrollTo(double targetValue) {
        stopScrollAnimation();
        if (Math.abs(scrollPane.getVvalue() - targetValue) < 0.0001) {
            return;
        }
        scrollTimeline = new Timeline(
                new KeyFrame(
                        MENU_SCROLL_DURATION,
                        new KeyValue(scrollPane.vvalueProperty(), targetValue, Interpolator.EASE_BOTH)
                )
        );
        scrollTimeline.setOnFinished(event -> scrollTimeline = null);
        scrollTimeline.play();
    }

    private void stopScrollAnimation() {
        if (scrollTimeline != null) {
            scrollTimeline.stop();
            scrollTimeline = null;
        }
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

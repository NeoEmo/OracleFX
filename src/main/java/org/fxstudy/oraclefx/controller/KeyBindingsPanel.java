package org.fxstudy.oraclefx.controller;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindingAction;
import org.fxstudy.oraclefx.logic.service.settings.KeyBindings;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.KeySymbol;

/**
 * Вкладка «Управление»: список всех действий с текущими клавишами, захват новой
 * клавиши, встроенное подтверждение конфликта и сброс к раскладке по умолчанию.
 */
final class KeyBindingsPanel {
    private static final String CONTROLS_PANEL_STYLE_CLASS = "keybinding-controls-panel";
    private static final String CONTROLS_CONTENT_STYLE_CLASS = "keybinding-controls-content";
    private static final String ACTION_LIST_STYLE_CLASS = "keybinding-action-list";
    private static final String ROW_STYLE_CLASS = "keybinding-row";
    private static final String ROW_CAPTURING_STYLE_CLASS = "keybinding-capturing";
    private static final String ACTION_LABEL_STYLE_CLASS = "keybinding-action-label";
    private static final String KEY_BUTTON_STYLE_CLASS = "keybinding-key-button";
    private static final String KEY_BUTTON_CAPTURING_STYLE_CLASS = "capturing";
    private static final String KEY_BUTTON_UNASSIGNED_STYLE_CLASS = "unassigned";
    private static final String SCROLL_STYLE_CLASS = "keybinding-scroll";
    private static final String STATUS_STYLE_CLASS = "keybinding-status";
    private static final String RESET_ROW_STYLE_CLASS = "keybinding-reset-row";
    private static final String CONFLICT_BACKDROP_STYLE_CLASS = "keybinding-conflict-backdrop";
    private static final String CONFLICT_CARD_STYLE_CLASS = "keybinding-conflict-card";
    private static final String CONFLICT_TITLE_STYLE_CLASS = "keybinding-conflict-title";
    private static final String CONFLICT_MESSAGE_STYLE_CLASS = "keybinding-conflict-message";
    private static final String CONFLICT_BUTTONS_STYLE_CLASS = "keybinding-conflict-buttons";
    private static final double KEY_BUTTON_MIN_WIDTH = 150.0;
    private static final double CONFLICT_CARD_MAX_WIDTH = 440.0;
    private static final double CONFLICT_MESSAGE_MAX_WIDTH = 380.0;
    private final KeyBindingsActions actions;
    private final StackPane root;
    private final VBox actionList;
    private final ScrollPane scrollPane;
    private final Label captureStatusLabel;
    private final Button resetButton;
    private final StackPane conflictOverlay;
    private Label conflictTitleLabel;
    private Label conflictMessageLabel;
    private Button replaceButton;
    private Button cancelButton;
    private final Map<KeyBindingAction, HBox> actionRows = new EnumMap<>(KeyBindingAction.class);
    private final Map<KeyBindingAction, Label> actionLabels = new EnumMap<>(KeyBindingAction.class);
    private final Map<KeyBindingAction, Button> keyButtons = new EnumMap<>(KeyBindingAction.class);
    private final Map<String, Node> nodesById = new HashMap<>();
    private Messages messages;
    private KeyBindings keyBindings;
    private KeyBindingAction capturingAction;
    private KeyBindingAction pendingAction;
    private KeyCode pendingKey;
    private KeyBindingAction pendingConflictingAction;
    private KeyCode swallowedReleaseKey;
    private Runnable onStateChanged = () -> {};

    KeyBindingsPanel(KeyBindingsActions actions, Messages initialMessages, KeyBindings initialKeyBindings) {
        this.actions = Objects.requireNonNull(actions, "actions");
        this.messages = Objects.requireNonNull(initialMessages, "initialMessages");
        this.keyBindings = Objects.requireNonNull(initialKeyBindings, "initialKeyBindings");
        root = new StackPane();
        root.setId(SettingsWindow.CONTROLS_PANEL_ID);
        root.getStyleClass().add(CONTROLS_PANEL_STYLE_CLASS);
        registerNode(root);
        VBox content = new VBox();
        content.getStyleClass().add(CONTROLS_CONTENT_STYLE_CLASS);
        actionList = new VBox();
        actionList.setId(SettingsWindow.CONTROLS_ACTION_LIST_ID);
        actionList.getStyleClass().add(ACTION_LIST_STYLE_CLASS);
        registerNode(actionList);
        for (KeyBindingAction action : KeyBindingAction.values()) {
            createActionRow(action, actionList);
        }
        scrollPane = new ScrollPane(actionList);
        scrollPane.setId(SettingsWindow.CONTROLS_SCROLL_ID);
        scrollPane.getStyleClass().add(SCROLL_STYLE_CLASS);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        registerNode(scrollPane);
        captureStatusLabel = new Label();
        captureStatusLabel.setId(SettingsWindow.CONTROLS_CAPTURE_STATUS_ID);
        captureStatusLabel.getStyleClass().add(STATUS_STYLE_CLASS);
        captureStatusLabel.setMaxWidth(Double.MAX_VALUE);
        captureStatusLabel.setWrapText(true);
        registerNode(captureStatusLabel);
        HBox resetRow = new HBox();
        resetRow.getStyleClass().add(RESET_ROW_STYLE_CLASS);
        resetRow.setAlignment(Pos.CENTER_RIGHT);
        resetButton = new Button();
        resetButton.setId(SettingsWindow.CONTROLS_RESET_BUTTON_ID);
        resetButton.getStyleClass().add("keybinding-reset-button");
        resetButton.setOnAction(event -> resetToDefaults());
        AppCursors.applyInteractiveCursor(resetButton);
        registerNode(resetButton);
        resetRow.getChildren().add(resetButton);
        content.getChildren().addAll(scrollPane, captureStatusLabel, resetRow);
        conflictOverlay = buildConflictOverlay();
        root.getChildren().addAll(content, conflictOverlay);
        refresh(initialMessages, initialKeyBindings);
    }

    Node view() {
        return root;
    }

    Node nodeById(String nodeId) {
        Objects.requireNonNull(nodeId, "nodeId");
        return nodesById.get(nodeId);
    }

    void setOnStateChanged(Runnable listener) {
        onStateChanged = Objects.requireNonNull(listener, "listener");
    }

    List<SettingsMagicControl> magicControls() {
        List<SettingsMagicControl> controls = new ArrayList<>();
        for (KeyBindingAction action : KeyBindingAction.values()) {
            HBox row = actionRows.get(action);
            Button keyButton = keyButtons.get(action);
            controls.add(new SettingsMagicControl(row, keyButton::fire, keyButton));
        }
        controls.add(new SettingsMagicControl(resetButton, resetButton::fire, resetButton));
        return List.copyOf(controls);
    }

    List<Node> focusTargets() {
        List<Node> targets = new ArrayList<>();
        for (SettingsMagicControl control : magicControls()) {
            if (control.focusNode() != null) {
                targets.add(control.focusNode());
            }
        }
        return List.copyOf(targets);
    }

    KeyBindings keyBindings() {
        return keyBindings;
    }

    List<Node> conflictFocusTargets() {
        return List.of(replaceButton, cancelButton);
    }

    void resetScrollPosition() {
        scrollPane.setVvalue(0.0);
    }

    Bounds visibleViewportBoundsInScene() {
        if (scrollPane.getScene() == null) {
            return null;
        }
        Node viewportNode = scrollPane.lookup(".viewport");
        Node boundsNode = viewportNode != null ? viewportNode : scrollPane;
        Bounds bounds = boundsNode.localToScene(boundsNode.getBoundsInLocal());
        if (bounds == null || bounds.getWidth() <= 0.0 || bounds.getHeight() <= 0.0) {
            return null;
        }
        return bounds;
    }

    void refresh(Messages updatedMessages, KeyBindings updatedKeyBindings) {
        messages = Objects.requireNonNull(updatedMessages, "updatedMessages");
        keyBindings = Objects.requireNonNull(updatedKeyBindings, "updatedKeyBindings");
        refreshView();
    }

    void beginCapture(KeyBindingAction action) {
        Objects.requireNonNull(action, "action");
        clearConflictState();
        capturingAction = action;
        refreshView();
    }

    boolean handleKeyPressed(KeyEvent event) {
        Objects.requireNonNull(event, "event");
        if (event.isConsumed()) {
            return false;
        }
        KeyCode code = event.getCode();
        if (pendingConflictingAction != null) {
            if (isBackKey(code)) {
                swallowedReleaseKey = code;
                cancelConflict();
                return true;
            }
            return false;
        }
        if (capturingAction == null) {
            return false;
        }
        swallowedReleaseKey = code;
        if (isBackKey(code)) {
            cancelCapture();
            return true;
        }
        if (code == null || !KeyBindings.isBindableKey(code)) {
            return true;
        }
        completeCapture(code);
        return true;
    }

    boolean handleKeyReleased(KeyEvent event) {
        Objects.requireNonNull(event, "event");
        boolean consume = capturingAction != null;
        if (swallowedReleaseKey != null && swallowedReleaseKey == event.getCode()) {
            swallowedReleaseKey = null;
            consume = true;
        }
        return consume;
    }

    boolean isCapturing() {
        return capturingAction != null;
    }

    Optional<KeyBindingAction> capturingAction() {
        return Optional.ofNullable(capturingAction);
    }

    boolean isConfirmingConflict() {
        return pendingConflictingAction != null;
    }

    void cancelPendingInteraction() {
        boolean changed = false;
        if (capturingAction != null) {
            capturingAction = null;
            changed = true;
        }
        if (pendingConflictingAction != null) {
            clearConflictState();
            changed = true;
        }
        swallowedReleaseKey = null;
        if (changed) {
            refreshView();
        }
    }

    void cancelCapture() {
        KeyBindingAction cancelledAction = capturingAction;
        if (cancelledAction == null) {
            return;
        }
        capturingAction = null;
        refreshView();
        focusKeyButton(cancelledAction);
    }

    void cancelConflict() {
        if (pendingConflictingAction == null) {
            return;
        }
        KeyBindingAction sourceAction = pendingAction;
        clearConflictState();
        refreshView();
        focusKeyButton(sourceAction);
    }

    void resetToDefaults() {
        capturingAction = null;
        clearConflictState();
        applyBindings(keyBindings.withDefaults());
    }

    private void createActionRow(KeyBindingAction action, VBox actionList) {
        HBox row = new HBox();
        row.setId(SettingsWindow.CONTROLS_ROW_ID_PREFIX + action.code());
        row.getStyleClass().add(ROW_STYLE_CLASS);
        row.setAlignment(Pos.CENTER_LEFT);
        Label actionLabel = new Label();
        actionLabel.setId(SettingsWindow.CONTROLS_ACTION_LABEL_ID_PREFIX + action.code());
        actionLabel.getStyleClass().add(ACTION_LABEL_STYLE_CLASS);
        actionLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(actionLabel, Priority.ALWAYS);
        Button keyButton = new Button();
        keyButton.setId(SettingsWindow.CONTROLS_KEY_BUTTON_ID_PREFIX + action.code());
        keyButton.getStyleClass().add(KEY_BUTTON_STYLE_CLASS);
        keyButton.setMinWidth(KEY_BUTTON_MIN_WIDTH);
        keyButton.setAlignment(Pos.CENTER);
        keyButton.setOnAction(event -> beginCapture(action));
        keyButton
            .focusedProperty()
            .addListener((observable, wasFocused, isFocused) -> {
                if (isFocused) {
                    scrollIntoView(keyButton);
                }
            });
        AppCursors.applyInteractiveCursor(keyButton);
        row.getChildren().addAll(actionLabel, keyButton);
        actionRows.put(action, row);
        actionLabels.put(action, actionLabel);
        keyButtons.put(action, keyButton);
        registerNode(row);
        registerNode(actionLabel);
        registerNode(keyButton);
        actionList.getChildren().add(row);
    }

    private StackPane buildConflictOverlay() {
        StackPane overlay = new StackPane();
        overlay.setId(SettingsWindow.CONTROLS_CONFLICT_OVERLAY_ID);
        overlay.getStyleClass().add(CONFLICT_BACKDROP_STYLE_CLASS);
        overlay.setVisible(false);
        overlay.setManaged(false);
        registerNode(overlay);
        VBox card = new VBox();
        card.getStyleClass().add(CONFLICT_CARD_STYLE_CLASS);
        card.setMaxWidth(CONFLICT_CARD_MAX_WIDTH);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        conflictTitleLabel = new Label();
        conflictTitleLabel.setId(SettingsWindow.CONTROLS_CONFLICT_TITLE_ID);
        conflictTitleLabel.getStyleClass().add(CONFLICT_TITLE_STYLE_CLASS);
        conflictTitleLabel.setMaxWidth(Double.MAX_VALUE);
        registerNode(conflictTitleLabel);
        conflictMessageLabel = new Label();
        conflictMessageLabel.setId(SettingsWindow.CONTROLS_CONFLICT_MESSAGE_ID);
        conflictMessageLabel.getStyleClass().add(CONFLICT_MESSAGE_STYLE_CLASS);
        conflictMessageLabel.setWrapText(true);
        conflictMessageLabel.setMaxWidth(CONFLICT_MESSAGE_MAX_WIDTH);
        registerNode(conflictMessageLabel);
        HBox buttonRow = new HBox();
        buttonRow.getStyleClass().add(CONFLICT_BUTTONS_STYLE_CLASS);
        buttonRow.setAlignment(Pos.CENTER_RIGHT);
        cancelButton = new Button();
        cancelButton.setId(SettingsWindow.CONTROLS_CONFLICT_CANCEL_ID);
        cancelButton.getStyleClass().add("keybinding-conflict-cancel");
        cancelButton.setOnAction(event -> cancelConflict());
        AppCursors.applyInteractiveCursor(cancelButton);
        registerNode(cancelButton);
        replaceButton = new Button();
        replaceButton.setId(SettingsWindow.CONTROLS_CONFLICT_REPLACE_ID);
        replaceButton.getStyleClass().add("keybinding-conflict-replace");
        replaceButton.setOnAction(event -> confirmConflictReplacement());
        AppCursors.applyInteractiveCursor(replaceButton);
        registerNode(replaceButton);
        buttonRow.getChildren().addAll(cancelButton, replaceButton);
        card.getChildren().addAll(conflictTitleLabel, conflictMessageLabel, buttonRow);
        StackPane.setAlignment(card, Pos.CENTER);
        overlay.getChildren().add(card);
        return overlay;
    }

    private void completeCapture(KeyCode key) {
        KeyBindingAction action = capturingAction;
        capturingAction = null;
        Optional<KeyBindingAction> conflictingAction = keyBindings.conflictingAction(action, key);
        if (conflictingAction.isPresent()) {
            pendingAction = action;
            pendingKey = key;
            pendingConflictingAction = conflictingAction.get();
            refreshView();
            focusReplaceButton();
            return;
        }
        applyBindings(keyBindings.withKey(action, key));
    }

    private void confirmConflictReplacement() {
        if (pendingConflictingAction == null) {
            return;
        }
        KeyBindingAction action = pendingAction;
        KeyCode key = pendingKey;
        clearConflictState();
        applyBindings(keyBindings.withReplacedKey(action, key));
        focusKeyButton(action);
    }

    private void applyBindings(KeyBindings updatedKeyBindings) {
        keyBindings = updatedKeyBindings;
        actions.onKeyBindingsChanged(updatedKeyBindings);
        refreshView();
    }

    private void clearConflictState() {
        pendingAction = null;
        pendingKey = null;
        pendingConflictingAction = null;
    }

    private void refreshView() {
        for (KeyBindingAction action : KeyBindingAction.values()) {
            actionLabels.get(action).setText(messages.keyBindingActionLabel(action));
            Button keyButton = keyButtons.get(action);
            boolean isCapturingAction = action == capturingAction;
            keyButton.setText(
                    isCapturingAction ? messages.keyBindingCapturePrompt() : keyText(keyBindings.keyFor(action))
            );
            toggleStyleClass(keyButton, KEY_BUTTON_CAPTURING_STYLE_CLASS, isCapturingAction);
            toggleStyleClass(
                    keyButton,
                    KEY_BUTTON_UNASSIGNED_STYLE_CLASS,
                    !isCapturingAction && keyBindings.keyFor(action).isEmpty()
            );
            toggleStyleClass(actionRows.get(action), ROW_CAPTURING_STYLE_CLASS, isCapturingAction);
        }
        boolean isCapturing = capturingAction != null;
        captureStatusLabel.setText(isCapturing ? messages.keyBindingCapturePrompt() : "");
        setVisibleAndManaged(captureStatusLabel, isCapturing);
        resetButton.setText(messages.keyBindingResetDefaultsLabel());
        boolean isConfirmingConflict = pendingConflictingAction != null;
        if (isConfirmingConflict) {
            conflictTitleLabel.setText(messages.keyBindingConflictTitle());
            conflictMessageLabel.setText(messages.keyBindingConflictMessage(
                    KeySymbol.symbolFor(pendingKey),
                    messages.keyBindingActionLabel(pendingConflictingAction)
            ));
            replaceButton.setText(messages.keyBindingReplaceLabel());
            cancelButton.setText(messages.keyBindingCancelLabel());
        }
        replaceButton.setDefaultButton(isConfirmingConflict);
        setVisibleAndManaged(conflictOverlay, isConfirmingConflict);
        onStateChanged.run();
    }

    private String keyText(Optional<KeyCode> key) {
        return key.map(KeySymbol::symbolFor).orElse(messages.keyBindingUnassigned());
    }

    private void focusReplaceButton() {
        if (replaceButton.getScene() == null) {
            return;
        }
        replaceButton.requestFocus();
        Platform.runLater(() -> {
            if (pendingConflictingAction != null && replaceButton.getScene() != null) {
                replaceButton.requestFocus();
            }
        });
    }

    private void focusKeyButton(KeyBindingAction action) {
        Button keyButton = keyButtons.get(action);
        if (keyButton != null && keyButton.getScene() != null) {
            keyButton.requestFocus();
        }
    }

    private boolean isBackKey(KeyCode keyCode) {
        return keyCode != null && keyBindings.keyFor(KeyBindingAction.BACK).filter(keyCode::equals).isPresent();
    }

    private void scrollIntoView(Node targetNode) {
        if (scrollPane.getScene() == null) {
            return;
        }
        Node viewportNode = scrollPane.lookup(".viewport");
        if (viewportNode == null) {
            return;
        }
        Bounds viewportBounds = viewportNode.localToScene(viewportNode.getBoundsInLocal());
        Bounds nodeBounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        Bounds contentBounds = actionList.localToScene(actionList.getBoundsInLocal());
        if (viewportBounds == null || nodeBounds == null || contentBounds == null) {
            return;
        }
        double scrollableHeight = contentBounds.getHeight() - viewportBounds.getHeight();
        if (scrollableHeight <= 0.0) {
            return;
        }
        if (nodeBounds.getMinY() < viewportBounds.getMinY()) {
            double targetOffset = nodeBounds.getMinY() - contentBounds.getMinY();
            scrollPane.setVvalue(Math.clamp(targetOffset / scrollableHeight, 0.0, 1.0));
            scrollPane.layout();
        } else if (nodeBounds.getMaxY() > viewportBounds.getMaxY()) {
            double targetOffset = nodeBounds.getMaxY() - contentBounds.getMinY() - viewportBounds.getHeight();
            scrollPane.setVvalue(Math.clamp(targetOffset / scrollableHeight, 0.0, 1.0));
            scrollPane.layout();
        }
    }

    private void registerNode(Node node) {
        String nodeId = node.getId();
        if (nodeId != null) {
            nodesById.put(nodeId, node);
        }
    }

    private static void setVisibleAndManaged(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private static void toggleStyleClass(Node node, String styleClass, boolean enabled) {
        boolean present = node.getStyleClass().contains(styleClass);
        if (enabled && !present) {
            node.getStyleClass().add(styleClass);
        } else if (!enabled && present) {
            node.getStyleClass().remove(styleClass);
        }
    }
}

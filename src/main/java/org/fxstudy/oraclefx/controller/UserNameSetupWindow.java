package org.fxstudy.oraclefx.controller;

import java.util.Objects;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.UserName;
import org.fxstudy.oraclefx.ui.internal.AppCursors;

/**
 * Обязательное модальное окно знакомства при первом запуске и у пользователей
 * без сохранённого имени. Закрывается только после ввода корректного имени;
 * кнопки пропуска и закрытия отсутствуют, закрытие окна ОС блокируется.
 */
public final class UserNameSetupWindow {
    public static final String ROOT_ID = "user-name-setup-root";
    public static final String HEADER_ID = "user-name-setup-title";
    public static final String HEADING_ID = "user-name-setup-heading";
    public static final String INTRO_ID = "user-name-setup-intro";
    public static final String FIELD_ID = "userNameField";
    public static final String ERROR_ID = "user-name-setup-error";
    public static final String CONFIRM_BUTTON_ID = "user-name-setup-confirm";
    private static final String WINDOW_STYLE_CLASS = "settings-window-root";
    private static final String SETUP_STYLE_CLASS = "user-name-setup-root";
    private static final String HEADER_BAR_STYLE_CLASS = "settings-window-header-bar";
    private static final String HEADER_STYLE_CLASS = "settings-window-header";
    private static final String CARD_STYLE_CLASS = "user-name-setup-card";
    private static final String HEADING_STYLE_CLASS = "user-name-setup-heading";
    private static final String INTRO_STYLE_CLASS = "user-name-setup-intro";
    private static final String CAPTION_STYLE_CLASS = "settings-section-caption";
    private static final String ERROR_STYLE_CLASS = "user-name-setup-error";
    private static final String CONFIRM_STYLE_CLASS = "user-name-setup-confirm-button";
    private static final double WINDOW_WIDTH = 560.0;
    private static final double WINDOW_HEIGHT = 410.0;
    private static final double MIN_WINDOW_WIDTH = 460.0;
    private static final double MIN_WINDOW_HEIGHT = 360.0;
    private static final double CARD_SPACING = 12.0;
    private final Consumer<String> onConfirmed;
    private final TransparentModalWindow modalWindow;
    private final Scene scene;
    private final VBox root;
    private final Label headerLabel;
    private final Label headingLabel;
    private final Label introLabel;
    private final Label fieldCaptionLabel;
    private final TextField userNameField;
    private final Label errorLabel;
    private final Button confirmButton;
    private Messages messages;

    public UserNameSetupWindow(Messages initialMessages, Consumer<String> onConfirmed) {
        this.messages = Objects.requireNonNull(initialMessages, "initialMessages");
        this.onConfirmed = Objects.requireNonNull(onConfirmed, "onConfirmed");
        root = new VBox();
        root.setId(ROOT_ID);
        root.getStyleClass().addAll(WINDOW_STYLE_CLASS, SETUP_STYLE_CLASS);
        headerLabel = new Label();
        headerLabel.setId(HEADER_ID);
        headerLabel.getStyleClass().add(HEADER_STYLE_CLASS);
        headerLabel.setMaxWidth(Double.MAX_VALUE);
        headerLabel.setAlignment(Pos.CENTER);
        StackPane headerBar = new StackPane(headerLabel);
        headerBar.getStyleClass().add(HEADER_BAR_STYLE_CLASS);
        headerBar.setAlignment(Pos.CENTER);
        headingLabel = new Label();
        headingLabel.setId(HEADING_ID);
        headingLabel.getStyleClass().add(HEADING_STYLE_CLASS);
        headingLabel.setWrapText(true);
        headingLabel.setMaxWidth(Double.MAX_VALUE);
        introLabel = new Label();
        introLabel.setId(INTRO_ID);
        introLabel.getStyleClass().add(INTRO_STYLE_CLASS);
        introLabel.setWrapText(true);
        introLabel.setMaxWidth(Double.MAX_VALUE);
        fieldCaptionLabel = new Label();
        fieldCaptionLabel.setId("userNameCaption");
        fieldCaptionLabel.getStyleClass().add(CAPTION_STYLE_CLASS);
        userNameField = new TextField();
        userNameField.setId(FIELD_ID);
        userNameField.setMaxWidth(Double.MAX_VALUE);
        userNameField.setFocusTraversable(true);
        AppCursors.applyTextCursor(userNameField);
        userNameField.setOnAction(event -> {
            submit();
            event.consume();
        });
        errorLabel = new Label();
        errorLabel.setId(ERROR_ID);
        errorLabel.getStyleClass().add(ERROR_STYLE_CLASS);
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(Double.MAX_VALUE);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        confirmButton = new Button();
        confirmButton.setId(CONFIRM_BUTTON_ID);
        confirmButton.getStyleClass().add(CONFIRM_STYLE_CLASS);
        confirmButton.setDefaultButton(true);
        confirmButton.setMaxWidth(Double.MAX_VALUE);
        confirmButton.setFocusTraversable(true);
        confirmButton.setOnAction(event -> submit());
        AppCursors.applyInteractiveCursor(confirmButton);
        VBox card = new VBox(
                CARD_SPACING,
                headingLabel,
                introLabel,
                fieldCaptionLabel,
                userNameField,
                errorLabel,
                confirmButton
        );
        card.getStyleClass().add(CARD_STYLE_CLASS);
        VBox.setVgrow(card, Priority.ALWAYS);
        root.getChildren().addAll(headerBar, card);
        scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        AppCursors.applyDefaultCursor(scene);
        modalWindow = new TransparentModalWindow(scene, WINDOW_WIDTH, WINDOW_HEIGHT, MIN_WINDOW_WIDTH, MIN_WINDOW_HEIGHT, event -> event.consume());
        modalWindow.installHeaderDrag(headerBar, null);
        refresh(messages);
    }

    public void show(Window owner) {
        Objects.requireNonNull(owner, "owner");
        boolean wasShowing = modalWindow.isShowing();
        modalWindow.show(owner);
        if (!wasShowing) {
            root.applyCss();
            root.layout();
        }
        Platform.runLater(() -> {
            if (modalWindow.isShowing()) {
                userNameField.requestFocus();
                userNameField.selectAll();
            }
        });
    }

    public void hide() {
        modalWindow.hide();
    }

    public boolean isShowing() {
        return modalWindow.isShowing();
    }

    public Stage stage() {
        return modalWindow.stage();
    }

    public Scene scene() {
        return scene;
    }

    public TextField userNameField() {
        return userNameField;
    }

    public Button confirmButton() {
        return confirmButton;
    }

    public Label errorLabel() {
        return errorLabel;
    }

    public Node findNodeById(String nodeId) {
        Objects.requireNonNull(nodeId, "nodeId");
        return root.lookup("#" + nodeId);
    }

    public void refresh(Messages messages) {
        this.messages = Objects.requireNonNull(messages, "messages");
        stage().setTitle(messages.userNameWindowTitle());
        headerLabel.setText(messages.userNameWindowTitle());
        headingLabel.setText(messages.userNameHeading());
        introLabel.setText(messages.userNameIntro());
        fieldCaptionLabel.setText(messages.settingsUserNameLabel());
        userNameField.setPromptText(messages.userNamePlaceholder());
        confirmButton.setText(messages.userNameConfirmLabel());
        if (errorLabel.isVisible()) {
            errorLabel.setText(messages.userNameError());
        }
        if (modalWindow.isShowing()) {
            root.applyCss();
            root.layout();
        }
    }

    private void submit() {
        String normalizedName;
        try {
            normalizedName = UserName.normalize(userNameField.getText());
        } catch (IllegalArgumentException exception) {
            showError();
            return;
        }
        userNameField.setText(normalizedName);
        hideError();
        onConfirmed.accept(normalizedName);
        hide();
    }

    private void showError() {
        errorLabel.setText(messages.userNameError());
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        if (modalWindow.isShowing()) {
            root.applyCss();
            root.layout();
        }
        userNameField.requestFocus();
        userNameField.selectAll();
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}

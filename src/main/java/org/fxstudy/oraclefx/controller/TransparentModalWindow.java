package org.fxstudy.oraclefx.controller;

import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.stage.WindowEvent;

/**
 * Общая обвязка модальных окон без системной обёртки: прозрачная сцена,
 * модальность относительно владельца, копирование стилей владельца,
 * однократное центрирование и перетаскивание за внутренний заголовок.
 */
final class TransparentModalWindow {
    private final Scene scene;
    private final Stage stage;
    private boolean ownerInitialized;
    private boolean positionInitialized;
    private double dragOffsetX;
    private double dragOffsetY;

    TransparentModalWindow(
            Scene scene,
            double width,
            double height,
            double minWidth,
            double minHeight,
            EventHandler<WindowEvent> closeRequestHandler
    ) {
        this.scene = scene;
        stage = new Stage(StageStyle.TRANSPARENT);
        stage.setScene(scene);
        stage.setWidth(width);
        stage.setHeight(height);
        stage.setMinWidth(minWidth);
        stage.setMinHeight(minHeight);
        stage.setOnCloseRequest(closeRequestHandler);
    }

    Stage stage() {
        return stage;
    }

    boolean isShowing() {
        return stage.isShowing();
    }

    void show(Window owner) {
        initializeOwner(owner);
        if (!stage.isShowing()) {
            if (!positionInitialized) {
                centerOnOwner(owner);
                positionInitialized = true;
            }
            stage.show();
            stage.toFront();
        } else {
            stage.toFront();
        }
    }

    void hide() {
        if (stage.isShowing()) {
            stage.hide();
        }
    }

    void installHeaderDrag(Node headerBar, Node excludedTarget) {
        headerBar.setOnMousePressed(event -> handleHeaderMousePressed(event, excludedTarget));
        headerBar.setOnMouseDragged(this::handleHeaderMouseDragged);
    }

    private void initializeOwner(Window owner) {
        if (!ownerInitialized) {
            stage.initOwner(owner);
            stage.initModality(Modality.WINDOW_MODAL);
            ownerInitialized = true;
        }
        copyOwnerStylesheets(owner);
    }

    private void copyOwnerStylesheets(Window owner) {
        if (owner.getScene() == null) {
            return;
        }
        for (String stylesheet : owner.getScene().getStylesheets()) {
            if (!scene.getStylesheets().contains(stylesheet)) {
                scene.getStylesheets().add(stylesheet);
            }
        }
    }

    private void centerOnOwner(Window owner) {
        double ownerX = owner.getX();
        double ownerY = owner.getY();
        double ownerWidth = owner.getWidth();
        double ownerHeight = owner.getHeight();
        if (ownerWidth <= 0.0 || ownerHeight <= 0.0) {
            stage.centerOnScreen();
            return;
        }
        stage.setX(ownerX + (ownerWidth - stage.getWidth()) * 0.5);
        stage.setY(ownerY + (ownerHeight - stage.getHeight()) * 0.5);
    }

    private void handleHeaderMousePressed(MouseEvent event, Node excludedTarget) {
        if (event.getButton() != MouseButton.PRIMARY
                || (excludedTarget != null && event.getTarget() == excludedTarget)) {
            return;
        }
        dragOffsetX = stage.getX() - event.getScreenX();
        dragOffsetY = stage.getY() - event.getScreenY();
    }

    private void handleHeaderMouseDragged(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY || !stage.isShowing()) {
            return;
        }
        stage.setX(event.getScreenX() + dragOffsetX);
        stage.setY(event.getScreenY() + dragOffsetY);
    }
}

package org.fxstudy.oraclefx.launcher;

import java.util.List;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Отдельное окно загрузки с иконкой и названием OracleFX и прогресс-баром
 * реальных этапов подготовки. Показывается только после порога 300 мс;
 * стили заданы программно и не зависят от Theme.css.
 */
final class StartupSplashWindow {
    private static final double WIDTH = 420.0;
    private static final double HEIGHT = 240.0;
    private static final double PROGRESS_BAR_WIDTH = 300.0;
    private static final double PROGRESS_BAR_HEIGHT = 14.0;
    private static final double ICON_SIZE = 96.0;
    private final Stage stage = new Stage();
    private final ProgressBar progressBar = new ProgressBar(0.0);

    StartupSplashWindow(Stage owner, List<Image> icons) {
        stage.initOwner(owner);
        stage.initModality(Modality.NONE);
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setResizable(false);
        stage.setTitle("OracleFX");
        List<Image> safeIcons = icons == null ? List.of() : icons;
        if (!safeIcons.isEmpty()) {
            stage.getIcons().addAll(safeIcons);
        }

        VBox root = new VBox(18.0);
        root.setId("startup-splash");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(28.0));
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #1a0f40, #0a061a);"
                + "-fx-border-color: #d4a94f;"
                + "-fx-border-width: 2;"
                + "-fx-border-radius: 14;"
                + "-fx-background-radius: 14;"
        );

        Image splashIcon = selectSplashIcon(safeIcons);
        if (splashIcon != null) {
            ImageView iconView = new ImageView(splashIcon);
            iconView.setFitWidth(ICON_SIZE);
            iconView.setFitHeight(ICON_SIZE);
            iconView.setPreserveRatio(true);
            iconView.setSmooth(true);
            root.getChildren().add(iconView);
        }

        Label title = new Label("OracleFX");
        title.setStyle(
                "-fx-font-family: 'PT Serif', 'Times New Roman', serif;"
                + "-fx-font-size: 30px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #f0cf7a;"
        );
        root.getChildren().add(title);

        progressBar.setId("startup-splash-progress");
        progressBar.setPrefWidth(PROGRESS_BAR_WIDTH);
        progressBar.setMinWidth(PROGRESS_BAR_WIDTH);
        progressBar.setMaxWidth(PROGRESS_BAR_WIDTH);
        progressBar.setPrefHeight(PROGRESS_BAR_HEIGHT);
        progressBar.setMinHeight(PROGRESS_BAR_HEIGHT);
        progressBar.setMaxHeight(PROGRESS_BAR_HEIGHT);
        progressBar.setProgress(0.0);
        progressBar.setStyle(
                "-fx-accent: #4fd1c5;" + "-fx-background-color: #241750;" + "-fx-background-radius: 7;" + "-fx-padding: 0;"
        );
        root.getChildren().add(progressBar);

        Scene scene = new Scene(root, WIDTH, HEIGHT);
        stage.setScene(scene);
    }

    void update(StartupProgress progress) {
        Objects.requireNonNull(progress, "progress");
        progressBar.setProgress(Math.clamp(progress.fraction(), 0.0, 1.0));
    }

    void show() {
        stage.show();
        stage.centerOnScreen();
    }

    void close() {
        stage.hide();
    }

    private static Image selectSplashIcon(List<Image> icons) {
        if (icons.isEmpty()) {
            return null;
        }
        return icons.getLast();
    }
}
